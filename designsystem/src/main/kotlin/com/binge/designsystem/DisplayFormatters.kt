package com.binge.designsystem

import android.icu.text.CompactDecimalFormat
import android.icu.text.RelativeDateTimeFormatter
import android.text.format.DateFormat
import android.text.format.DateUtils
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.Month
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.time.format.TextStyle
import java.time.temporal.ChronoUnit
import java.util.Locale

/**
 * The display formatting the shared components render: a score, a vote count, a name's initials, a
 * badge count. They live with the components rather than with any consumer's data layer so that a
 * rating reads the same in every app that shows one.
 */
private const val VOTE_COUNT_THOUSAND = 1_000
private const val VOTE_COUNT_STEP = 1_000.0
private const val MAX_BADGE_COUNT = 99
private const val MIN_COLLAPSED_RUN = 3

/** Instants within this window of "now" read as a relative span ("6 days ago"); older ones as an absolute date. */
private const val RELATIVE_DATE_WINDOW_MILLIS = 30L * 24 * 60 * 60 * 1000

/**
 * Abbreviated English units for [formatVoteCount] in ascending order, each [VOTE_COUNT_STEP]× the previous.
 * A Kotlin constant, not a string resource: other languages take their units from ICU instead.
 */
private val VOTE_COUNT_UNITS = listOf("", "k", "M", "B")

/**
 * A vote count in short form for [locale]. English reads "9.0k", "3.1k", "1.0M"; every other language follows ICU's
 * compact short format, so the separator and the unit are the language's own ("24 mil" in Spanish, "1,2 M"). Below
 * 1,000 the count is shown as it is.
 */
fun Int.formatVoteCount(locale: Locale = Locale.getDefault()): String {
    if (this < VOTE_COUNT_THOUSAND) return toString()
    if (locale.language != Locale.ENGLISH.language) {
        return CompactDecimalFormat.getInstance(locale, CompactDecimalFormat.CompactStyle.SHORT).format(this.toLong())
    }
    var value = this / VOTE_COUNT_STEP
    var unitIndex = 1
    // Choose the unit after rounding: 999_950 rounds to 1000.0k, which should read as 1.0M.
    while (roundsToStep(value, VOTE_COUNT_STEP) && unitIndex < VOTE_COUNT_UNITS.lastIndex) {
        value /= VOTE_COUNT_STEP
        unitIndex++
    }
    return "%.1f%s".format(locale, value, VOTE_COUNT_UNITS[unitIndex])
}

/**
 * Locale-aware separator (e.g. "7,3" under de), passed explicitly to satisfy Lint's DefaultLocale.
 * [roundsToStep] stays locale-invariant to avoid a parse crash.
 */
fun Float.formatRating(locale: Locale = Locale.getDefault()): String = "%.1f".format(locale, this)

/**
 * [formatRating] for the locale the library's string resources resolved to ([resourceLocale]), so a rating agrees with
 * the words beside it, such as "Rating: 7.5 out of 10", and with the vote count under it. A language the library does
 * not ship reads "7.5" whatever the configuration's separator is; a shipped one, such as `es`, reads "7,5" even when the
 * device default is English.
 */
@Composable
internal fun Float.formatRatingForPage(): String = formatRating(resourceLocale())

private fun roundsToStep(value: Double, step: Double): Boolean = BigDecimal(value).setScale(1, RoundingMode.HALF_UP).toDouble() >= step

/**
 * Up to two initials from a display name, split on whitespace and the separators commonly found in
 * usernames (".", "_", "-"). Returns [fallback] when no initials can be derived (empty or
 * delimiter-only strings), which defaults to the first two characters.
 *
 * Cased by [locale], so a Turkish "ilker" gives "İ" and not "I". A composable passes the locale it shows,
 * as [uppercaseLocalised] does; the default is the process locale.
 */
fun String.toInitials(fallback: String? = null, locale: Locale = Locale.getDefault()): String =
    split(" ", ".", "_", "-")
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") {
            it
                .first()
                .toString()
                .uppercase(locale)
                .take(1)
        }.ifBlank { fallback ?: take(2).uppercase(locale) }

/** Caps a badge count at "99+" so the pill stays compact. Shared by nav, tab and row badges. */
fun badgeCountLabel(count: Int): String = if (count > MAX_BADGE_COUNT) "$MAX_BADGE_COUNT+" else count.toString()

/**
 * A conversational date for [timeMillis]: a relative span ("now", "6 days ago", "in 3 hours") for an
 * instant within the relative window either side of [now], falling back to the absolute long date
 * ("12 June 2026") beyond it. `null` when [timeMillis] is `null` so callers can drop the
 * line entirely. [now] is a parameter so frames pass a fixed instant rather than the drifting clock.
 * [locale] and [zone] govern the absolute date only: the relative span is the platform's own copy
 * (`DateUtils` for the past, ICU's `RelativeDateTimeFormatter` for "now" and the whole future), which
 * always follows the device locale and zone.
 */
fun formatRelativeOrAbsolute(
    timeMillis: Long?,
    now: Long = System.currentTimeMillis(),
    locale: Locale = Locale.getDefault(),
    zone: ZoneId = ZoneId.systemDefault(),
): String? {
    if (timeMillis == null) return null
    val age = now - timeMillis
    // The future reads the same way as the past ("in 3 hours", "tomorrow"), so a scheduled time sits beside a past one.
    if (age < 0 && -age <= RELATIVE_DATE_WINDOW_MILLIS) return relativeFuture(now, -age)
    return if (age in 0 until DateUtils.MINUTE_IN_MILLIS) {
        // DateUtils counts whole minutes, so under one it says "0 minutes ago".
        RelativeDateTimeFormatter.getInstance().format(
            RelativeDateTimeFormatter.Direction.PLAIN,
            RelativeDateTimeFormatter.AbsoluteUnit.NOW,
        )
    } else if (age in 0..RELATIVE_DATE_WINDOW_MILLIS) {
        // DateUtils stops counting at a week unless asked for weeks: at minute resolution it falls back
        // to its own short absolute date, a second date style beside the long one below.
        val resolution = if (age < DateUtils.WEEK_IN_MILLIS) DateUtils.MINUTE_IN_MILLIS else DateUtils.WEEK_IN_MILLIS
        DateUtils.getRelativeTimeSpanString(timeMillis, now, resolution).toString()
    } else {
        Instant
            .ofEpochMilli(timeMillis)
            .atZone(zone)
            .toLocalDate()
            .format(DateTimeFormatter.ofLocalizedDate(FormatStyle.LONG).withLocale(locale))
    }
}

/**
 * [distance] ahead, inside the window: "now" under a minute, then "in 20 minutes", "in 3 hours", "tomorrow", "in 5
 * days", "in 2 weeks". ICU's formatter rather than `DateUtils`, which capitalises a future span for standing alone
 * ("In 3 hours") and so reads wrong inside a sentence ("Next run In 3 hours").
 */
private fun relativeFuture(now: Long, distance: Long): String {
    val formatter = RelativeDateTimeFormatter.getInstance()
    val next = RelativeDateTimeFormatter.Direction.NEXT
    return when {
        distance < DateUtils.MINUTE_IN_MILLIS ->
            formatter.format(RelativeDateTimeFormatter.Direction.PLAIN, RelativeDateTimeFormatter.AbsoluteUnit.NOW)
        distance < DateUtils.HOUR_IN_MILLIS ->
            formatter.format((distance / DateUtils.MINUTE_IN_MILLIS).toDouble(), next, RelativeDateTimeFormatter.RelativeUnit.MINUTES)
        distance < DateUtils.DAY_IN_MILLIS ->
            formatter.format((distance / DateUtils.HOUR_IN_MILLIS).toDouble(), next, RelativeDateTimeFormatter.RelativeUnit.HOURS)
        distance < DateUtils.WEEK_IN_MILLIS -> {
            // Calendar days in the device zone, as DateUtils counts the past: 26 hours ahead can be two days out.
            val zone = ZoneId.systemDefault()
            val today = Instant.ofEpochMilli(now).atZone(zone).toLocalDate()
            val days = ChronoUnit.DAYS.between(today, Instant.ofEpochMilli(now + distance).atZone(zone).toLocalDate())
            if (days <= 1) {
                formatter.format(next, RelativeDateTimeFormatter.AbsoluteUnit.DAY)
            } else {
                formatter.format(days.toDouble(), next, RelativeDateTimeFormatter.RelativeUnit.DAYS)
            }
        }
        else -> formatter.format((distance / DateUtils.WEEK_IN_MILLIS).toDouble(), next, RelativeDateTimeFormatter.RelativeUnit.WEEKS)
    }
}

/** A month's short name in [locale] ("Jan", "ene"), in the standalone form a picker cell shows. */
internal fun shortMonthName(month: Month, locale: Locale): String = month.getDisplayName(TextStyle.SHORT_STANDALONE, locale)

/** A date's month and year in [locale], in that locale's own order and abbreviation: "Mar 2018", "mars 2018", "2018年3月". */
internal fun LocalDate.formatMonthYear(locale: Locale = Locale.getDefault()): String =
    DateTimeFormatter.ofPattern(DateFormat.getBestDateTimePattern(locale, "yMMM"), locale).format(this)

/** A month's full name in [locale] ("March", "marzo"), in the standalone form a picker headline shows. */
internal fun fullMonthName(month: Month, locale: Locale): String = month.getDisplayName(TextStyle.FULL_STANDALONE, locale)

/**
 * The numbers joined for display, with each run of [MIN_COLLAPSED_RUN] or more consecutive values
 * collapsed to a range with an en dash, as every other range in the app: `1, 2, 3, 5, 6` reads "1–3, 5, 6". Sorted and de-duplicated first, so order
 * and repeats do not matter; empty input gives "". The numbers only, with no label, so the caller
 * keeps its own plural resource around the text. Zero is an ordinary number.
 *
 * Items are joined with [separator], which a caller takes from a translatable string so a language with its own
 * list punctuation can set it. The default is the English comma and space.
 */
fun Collection<Int>.formatRanges(separator: String = ", "): String {
    val runs = sorted().distinct().fold(mutableListOf<IntRange>()) { acc, n ->
        val last = acc.lastOrNull()
        if (last != null && last.last + 1 == n) acc[acc.lastIndex] = last.first..n else acc += n..n
        acc
    }
    return runs.joinToString(separator) { run ->
        val size = run.last - run.first + 1
        if (size >= MIN_COLLAPSED_RUN) "${run.first}\u2013${run.last}" else run.joinToString(separator)
    }
}

private const val MINUTES_PER_HOUR = 60
private const val HALF_HOUR_MINUTES = 30

/**
 * A download's time left: "About 12 min left", then whole hours ("About 2 hr left") from an hour up, rounded to the
 * nearest hour. In this module's strings, with their Spanish, so every app phrases it the same.
 */
@Composable
fun downloadEtaLabel(etaMinutes: Int): String {
    val hours = downloadEtaHours(etaMinutes)
    return if (hours != null) {
        pluralStringResource(R.plurals.download_eta_hours, hours, hours)
    } else {
        pluralStringResource(R.plurals.download_eta_minutes, etaMinutes, etaMinutes)
    }
}

/** The whole hours [downloadEtaLabel] shows for [etaMinutes], to the nearest hour, or null below an hour. */
internal fun downloadEtaHours(etaMinutes: Int): Int? =
    if (etaMinutes >= MINUTES_PER_HOUR) (etaMinutes + HALF_HOUR_MINUTES) / MINUTES_PER_HOUR else null

/**
 * A runtime as hours and minutes in the shown language ("2h 15m", "2 h 15 min"). The one place the split into
 * hours and minutes happens, so every screen and companion app that shows a runtime reads it the same way.
 * A runtime under an hour drops the hours and reads "45m" ("45 min" in Spanish). [minutes] is not negative: a caller with an
 * unknown runtime shows nothing rather than passing a sentinel. [formatRuntimeMinutes] is the other form, for a dense
 * row that reads a runtime as minutes alone.
 */
@Composable
fun formatRuntime(minutes: Int): String =
    if (minutes < MINUTES_PER_HOUR) {
        stringResource(R.string.hero_meta_runtime_short, minutes)
    } else {
        stringResource(R.string.hero_meta_runtime, minutes / MINUTES_PER_HOUR, minutes % MINUTES_PER_HOUR)
    }

/**
 * A runtime as minutes alone in the shown language ("73 min"), for a dense row such as an episode's eyebrow, where
 * "1h 13m" would read as a different figure from the hero's. The one place this form is built, as [formatRuntime] is for
 * hours and minutes. [minutes] is not negative.
 */
@Composable
fun formatRuntimeMinutes(minutes: Int): String = stringResource(R.string.detail_runtime_minutes, minutes)

private const val CLOCK_MINUTES_PER_DAY = 1440

/**
 * [minutes] since midnight in the phone's own clock format: `21:30` on a 24-hour phone, `9:30 PM` on a 12-hour one, each in
 * the locale's own style. A whole day (24:00) reads as midnight, and a negative value wraps to the day before.
 */
fun clockTimeText(
    minutes: Int,
    is24Hour: Boolean,
    locale: Locale,
): String {
    val pattern = DateFormat.getBestDateTimePattern(locale, if (is24Hour) "Hm" else "hm")
    val ofDay = Math.floorMod(minutes, CLOCK_MINUTES_PER_DAY)
    return LocalTime.of(ofDay / MINUTES_PER_HOUR, ofDay % MINUTES_PER_HOUR).format(DateTimeFormatter.ofPattern(pattern, locale))
}

/** [clockTimeText] for an hour of the day that may carry minutes (8.5 is half past eight), as the server writes a schedule. */
fun clockHoursText(
    hour: Double,
    is24Hour: Boolean,
    locale: Locale,
): String = clockTimeText(Math.round(hour * MINUTES_PER_HOUR).toInt(), is24Hour, locale)

/**
 * The locale the library's string resources resolve to for the current configuration, which is the language of the
 * words they supply: the device's language when the library ships it, the default (English) when it does not. A number
 * is formatted in this locale beside a word from the resources, so the two agree: a device in a language the library
 * does not ship reads "1.3k votes", where the device's own locale would put its own digits and unit beside an English
 * word. It reads the language tag from a resource, [R.string.resource_locale_tag], which resolves exactly as the
 * strings beside it do, so a language added with its own `values-xx` folder follows with no code change.
 */
@Composable
internal fun resourceLocale(): Locale = Locale.forLanguageTag(stringResource(R.string.resource_locale_tag))
