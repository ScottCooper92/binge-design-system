package com.binge.designsystem.tv.component

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.binge.designsystem.theme.BingeTheme
import com.binge.designsystem.tv.R

/** How a [TvFormNote] reads: a hint under a field, or the reason the form could not go on. */
enum class TvFormNoteTone {
    /** A hint or a status: what to type, or that something is being checked. Announced politely. */
    Neutral,

    /** What went wrong, in the error colour. Announced at once, since the user is waiting on it. */
    Error,

    /** That the step worked, in the success colour. Announced politely. */
    Success,
}

/**
 * One note under a form's field: a hint, a status or the reason a step failed. A TV result shows in place, not in a
 * snackbar, so this is where a form says what happened.
 *
 * The note is a live region, so a screen reader reads a new [text] when it appears: politely for [TvFormNoteTone.Neutral],
 * at once for [TvFormNoteTone.Error]. With no [text] it draws nothing, but it still takes [reservedLines] lines of height,
 * so a note that appears after a press does not push the buttons below it down. Text longer than [maxLines] ellipsizes.
 *
 * With [centered] the note is one text-field wide with its text centred, for a note under a centred field; the parent places it.
 * It is off by default, which fills the parent's width with the text at the start.
 *
 * @need say what a form step is doing or why it failed, under a field
 * @group tv
 * @replaces a hand-built Text under a field with a zero-height placeholder
 */
@Composable
fun TvFormNote(
    text: String?,
    modifier: Modifier = Modifier,
    tone: TvFormNoteTone = TvFormNoteTone.Neutral,
    reservedLines: Int = 0,
    maxLines: Int = 2,
    centered: Boolean = false,
) {
    if (text.isNullOrEmpty() && reservedLines <= 0) return
    Text(
        text = text.orEmpty(),
        style = MaterialTheme.typography.bodyMedium,
        color =
            when (tone) {
                TvFormNoteTone.Error -> MaterialTheme.colorScheme.error
                TvFormNoteTone.Success -> BingeTheme.colors.onSuccessContainer
                TvFormNoteTone.Neutral -> MaterialTheme.colorScheme.onSurfaceVariant
            },
        textAlign = if (centered) TextAlign.Center else null,
        minLines = reservedLines.coerceAtLeast(1),
        maxLines = maxOf(maxLines, reservedLines),
        overflow = TextOverflow.Ellipsis,
        modifier =
            modifier
                .then(if (centered) Modifier.width(dimensionResource(R.dimen.tv_text_field_width)) else Modifier.fillMaxWidth())
                .semantics {
                    liveRegion = if (tone == TvFormNoteTone.Error) LiveRegionMode.Assertive else LiveRegionMode.Polite
                },
    )
}
