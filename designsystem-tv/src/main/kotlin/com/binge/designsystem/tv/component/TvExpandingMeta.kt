package com.binge.designsystem.tv.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.SubcomposeLayout
import androidx.compose.ui.layout.SubcomposeMeasureScope
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.tv.material3.Icon
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.binge.designsystem.component.ExternalScore
import com.binge.designsystem.tv.template.TvHeroScore
import com.binge.designsystem.tv.R as TvR

/** The genres then the trailing facts (year, runtime), as one line: the first [genreCount] genres, dropped from the end. */
internal fun tvExpandingFacts(
    genres: List<String>,
    trailing: List<String>,
    genreCount: Int,
): String = (genres.take(genreCount) + trailing).filter { it.isNotBlank() }.joinToString(META_SEPARATOR)

/**
 * Genres and trailing facts, then the rating and certification badges, held to the width it is given. The badges are measured
 * first and always show; genres drop from the end until the rest fits, and the facts alone ellipsize if even they do not.
 *
 * [scores] follow the badges, each as the hero draws it. They never wrap: the ones that do not fit beside the badges are dropped
 * whole from the end, and they take no height of their own, so a line whose scores arrive late is as tall as it was.
 */
@Composable
internal fun TvExpandingMeta(
    genres: List<String>,
    trailingFacts: List<String>,
    rating: Float?,
    certification: String?,
    modifier: Modifier = Modifier,
    failure: String? = null,
    scores: List<ExternalScore> = emptyList(),
) {
    val style = MaterialTheme.typography.titleMedium
    val color = MaterialTheme.colorScheme.onSurface
    val gap = dimensionResource(TvR.dimen.tv_detail_meta_gap)
    val measurer = rememberTextMeasurer()
    val shownGenres = genres.take(MAX_META_GENRES)
    SubcomposeLayout(modifier) { constraints ->
        if (failure != null) return@SubcomposeLayout placeFailure(failure, style, measurer, constraints)
        val gapPx = gap.roundToPx()
        val badges = subcompose("badges") {
            Row(horizontalArrangement = Arrangement.spacedBy(gap), verticalAlignment = Alignment.CenterVertically) {
                TvRatingBadge(rating = rating)
                certification?.let { TvMetaCertification(it) }
            }
        }.map { it.measure(Constraints()) }
        val badgesWidth = badges.maxOfOrNull { it.width } ?: 0
        // Each score measured alone, kept while the row of them still fits beside the badges and the trailing facts: the line's own
        // facts win over the scores, which are dropped from the end before the year or runtime would be cut.
        val scoreGapPx = gapPx * 2
        val trailingWidth = tvExpandingFacts(emptyList(), trailingFacts, 0)
            .takeIf { it.isNotEmpty() }
            ?.let { measurer.measure(it, style).size.width + gapPx } ?: 0
        val scoreRoom = (constraints.maxWidth - badgesWidth - trailingWidth - if (badgesWidth > 0) gapPx else 0).coerceAtLeast(0)
        val scoreWidths = scores.indices.map { index ->
            subcompose("score$index") { TvHeroScore(scores[index]) }.maxOfOrNull { it.measure(Constraints()).width } ?: 0
        }
        var scoreCount = scoreWidths.size
        while (scoreCount > 0 && scoreWidths.take(scoreCount).sum() + scoreGapPx * scoreCount > scoreRoom) scoreCount--
        val shownScores = (0 until scoreCount).flatMap { index ->
            subcompose("shownScore$index") { TvHeroScore(scores[index]) }.map { it.measure(Constraints()) }
        }
        // One gap before each score, so the first has its gap whether it follows facts or badges: an upper bound placement stays within.
        val scoresWidth = shownScores.sumOf { it.width } + scoreGapPx * shownScores.size
        val available = (constraints.maxWidth - badgesWidth - scoresWidth - if (badgesWidth > 0) gapPx else 0).coerceAtLeast(0)
        var genreCount = shownGenres.size
        while (genreCount > 0 && measurer.measure(tvExpandingFacts(shownGenres, trailingFacts, genreCount), style).size.width > available) {
            genreCount--
        }
        val text = tvExpandingFacts(shownGenres, trailingFacts, genreCount)
        val facts = if (text.isEmpty()) {
            emptyList()
        } else {
            subcompose("facts") {
                Text(text = text, style = style, color = color, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }.map { it.measure(Constraints(maxWidth = available)) }
        }
        // The badge is the line's tallest part, so its height is held even when a title has no rating: otherwise the line
        // shrinks and whatever sits below it moves as focus crosses rated and unrated titles.
        val reserved =
            subcompose("reserve") { TvRatingBadge(rating = RESERVE_RATING) }.maxOfOrNull { it.measure(Constraints()).height } ?: 0
        val factsWidth = facts.maxOfOrNull { it.width } ?: 0
        val height = maxOf(reserved, (facts + badges).maxOfOrNull { it.height } ?: 0)
        layout(constraints.maxWidth, height) {
            facts.forEach { it.placeRelative(0, (height - it.height) / 2) }
            val badgesX = if (factsWidth > 0) factsWidth + gapPx else 0
            badges.forEach { it.placeRelative(badgesX, (height - it.height) / 2) }
            // From the end of whatever was placed last, with no gap for badges that are not there: placement agrees with measuring.
            val priorEnd = if (badgesWidth > 0) badgesX + badgesWidth else factsWidth
            var scoreX = if (priorEnd > 0) priorEnd + scoreGapPx else 0
            shownScores.forEach {
                it.placeRelative(scoreX, (height - it.height) / 2)
                scoreX += it.width + scoreGapPx
            }
        }
    }
}

/**
 * The line a marked card shows in place of its facts: an alert and the failure, in the error colour. It takes the height the
 * badge line holds, so a marked card is no taller than an unmarked one at any font size.
 */
private fun SubcomposeMeasureScope.placeFailure(
    failure: String,
    style: TextStyle,
    measurer: TextMeasurer,
    constraints: Constraints,
): MeasureResult {
    val line = subcompose(
        "failure",
    ) { TvDecisionFailureLine(failure, style) }.map { it.measure(constraints.copy(minWidth = 0, minHeight = 0)) }
    val reserved = subcompose("reserve") { TvRatingBadge(rating = RESERVE_RATING) }.maxOfOrNull { it.measure(Constraints()).height } ?: 0
    val text = measurer.measure(failure, style).size.height
    val height = maxOf(reserved, text)
    return layout(constraints.maxWidth, height) { line.forEach { it.placeRelative(0, (height - it.height) / 2) } }
}

@Composable
private fun TvDecisionFailureLine(failure: String, style: TextStyle) {
    val color = MaterialTheme.colorScheme.error
    Row(
        horizontalArrangement = Arrangement.spacedBy(dimensionResource(TvR.dimen.tv_detail_meta_gap)),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = Icons.Filled.ErrorOutline,
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(with(LocalDensity.current) { style.fontSize.toDp() }),
        )
        Text(text = failure, style = style, color = color, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

/** Any rating the badge would draw; only its height is used, to reserve the badge's room on an unrated title. */
private const val RESERVE_RATING = 9.9f
