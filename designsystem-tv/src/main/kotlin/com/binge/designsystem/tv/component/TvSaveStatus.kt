package com.binge.designsystem.tv.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.tv.material3.Icon
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.binge.designsystem.SaveStatus
import com.binge.designsystem.R as DesR
import com.binge.designsystem.tv.R as TvR

/**
 * The inline status line of a TV page that saves each change as it is made: "Saving…", then "Saved", a failure
 * with a Retry button, or a refusal with its reason. Such a page has no Save button.
 *
 * [SaveStatus.Idle] draws nothing and takes no space, so place the line where its arrival moves nothing that
 * matters, such as under a top-aligned copy column. The other three states share one height, the compact button's, so
 * the line does not jump between them. A failure keeps the change on screen and puts Retry, calling [onRetry],
 * in the line itself. This is the TV form of the phone's permanent Retry snackbar, since the TV module has no
 * snackbar. Retry is reachable on the D-pad but does not take focus, so a failure never pulls the user out of
 * the field they are on. Pressing Retry moves focus up and away from it before calling [onRetry], so the button
 * leaving the line when the status moves on does not send focus to the top of the page. The line is a polite live region, so each change of state is announced.
 * In a narrow panel the failure's words wrap before Retry gives up its width.
 *
 * A page that sends rather than saves as it goes, such as a report form whose pinned Send row is the retry, passes
 * [failedText] for its own heading and sets [showRetry] to false. The failure is then the heading alone, in the error tone,
 * and the line has nothing to focus. The defaults keep the save-as-made wording and the Retry button.
 *
 * @param failedText the failure's heading; the default is the save-as-made "Couldn't save your change".
 * @param showRetry whether a failure carries the Retry button; false when the page's own action is the retry.
 *
 * A [SaveStatus.Refused] change was put back by the page, and asking again would be refused again, so the line is the
 * reason in the error tone with no Retry. The TV has no snackbar and no timed message, so the reason stays in place until
 * the page moves the status on, which is when the row is next changed or the page is left. The reason wraps in a narrow panel.
 *
 * @need show saving, saved and failed status on a page that saves as you go
 * @group tv
 * @replaces a hand-built Row of status text and retry button
 */
@Composable
fun TvSaveStatus(
    status: SaveStatus,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
    failedText: String = stringResource(DesR.string.save_status_failed),
    showRetry: Boolean = true,
) {
    if (status == SaveStatus.Idle) return
    Row(
        modifier = modifier
            .heightIn(min = dimensionResource(TvR.dimen.tv_compact_button_height))
            .semantics { liveRegion = LiveRegionMode.Polite },
        horizontalArrangement = Arrangement.spacedBy(dimensionResource(DesR.dimen.padding_sm)),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        when (status) {
            SaveStatus.Idle -> Unit
            SaveStatus.Saving -> StatusText(stringResource(DesR.string.save_status_saving))
            SaveStatus.Saved -> {
                StatusGlyph(Icons.Filled.Check, MaterialTheme.colorScheme.onSurfaceVariant)
                StatusText(stringResource(DesR.string.save_status_saved))
            }
            is SaveStatus.Refused -> {
                StatusGlyph(Icons.Filled.ErrorOutline, MaterialTheme.colorScheme.error)
                StatusText(status.reason, MaterialTheme.colorScheme.error, Modifier.weight(1f, fill = false))
            }
            SaveStatus.Failed -> {
                StatusGlyph(Icons.Filled.ErrorOutline, MaterialTheme.colorScheme.error)
                // The words give way before Retry, so a narrow panel wraps them rather than squeezing the button to dots.
                StatusText(
                    failedText,
                    MaterialTheme.colorScheme.error,
                    Modifier.weight(1f, fill = false),
                )
                if (!showRetry) return@Row
                val focusManager = LocalFocusManager.current
                TvCompactButton(
                    label = stringResource(DesR.string.save_status_retry),
                    onClick = {
                        // Retry leaves the line once the status moves on, and a focused node that leaves sends
                        // focus to the page's first item. Step off it first, back towards the content.
                        if (!focusManager.moveFocus(FocusDirection.Up)) focusManager.moveFocus(FocusDirection.Previous)
                        onRetry()
                    },
                )
            }
        }
    }
}

@Composable
private fun StatusGlyph(icon: ImageVector, tint: Color) {
    Icon(
        imageVector = icon,
        contentDescription = null,
        tint = tint,
        modifier = Modifier.size(dimensionResource(TvR.dimen.tv_save_status_icon)),
    )
}

@Composable
private fun StatusText(
    text: String,
    color: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    modifier: Modifier = Modifier,
) {
    Text(text = text, style = MaterialTheme.typography.titleMedium, color = color, modifier = modifier)
}
