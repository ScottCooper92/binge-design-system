package com.binge.designsystem.tv.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.binge.designsystem.tv.focus.TvOverlayArrivalFocusEffect
import com.binge.designsystem.tv.theme.BingeTvCorners
import com.binge.designsystem.tv.theme.TvButtonStyle
import com.binge.designsystem.tv.theme.tvStyle
import com.binge.designsystem.R as DesR
import com.binge.designsystem.tv.R as TvR

/**
 * A centred confirm dialog for the 10-foot screen: a title, a message, and a dismiss and confirm pair. Focus arrives
 * on dismiss, so a stray OK does nothing. Both answers are text buttons, and [destructive] draws the confirm one in the
 * error colour.
 *
 * [confirmEnabled] false greys the confirm out until the user has chosen what it applies to, so a stray OK cannot commit a choice
 * never made.
 *
 * [extraContent] sits between the message and the buttons, as on the phone's confirm dialog: an option the confirm
 * applies, say. Focus still arrives on dismiss, whatever the slot holds.
 *
 * For an action already inside a [TvSideSheetStack], its own confirm step reads better: see `TvSideSheetConfirm`.
 *
 * @need ask a TV viewer to confirm or cancel an action
 * @group tv
 * @replaces a hand-built TV dialog with two buttons
 */
@Composable
fun TvConfirmDialog(
    title: String,
    message: String,
    confirmLabel: String,
    onConfirm: () -> Unit,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    dismissLabel: String = stringResource(DesR.string.action_cancel),
    destructive: Boolean = false,
    confirmEnabled: Boolean = true,
    extraContent: (@Composable () -> Unit)? = null,
) {
    Dialog(onDismissRequest = onDismissRequest, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        TvConfirmDialogContent(
            title = title,
            message = message,
            confirmLabel = confirmLabel,
            dismissLabel = dismissLabel,
            destructive = destructive,
            confirmEnabled = confirmEnabled,
            onConfirm = onConfirm,
            onDismissRequest = onDismissRequest,
            modifier = modifier,
            extraContent = extraContent,
        )
    }
}

/**
 * The dialog's visible card, apart from the modal window, so a screenshot can render it. [initiallyDismissFocused]
 * draws the dismiss button focused, the frame the user sees first: a static preview runs no arrival effect.
 *
 * The content runs the arrival effect itself, so rendered inline, outside a dialog window, it pulls focus to dismiss
 * when it mounts.
 *
 * @need preview the card of a TV confirm dialog without its window
 * @group tv
 */
@Composable
fun TvConfirmDialogContent(
    title: String,
    message: String,
    confirmLabel: String,
    dismissLabel: String,
    destructive: Boolean,
    onConfirm: () -> Unit,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    confirmEnabled: Boolean = true,
    initiallyDismissFocused: Boolean = false,
    extraContent: (@Composable () -> Unit)? = null,
) {
    val dismissFocus = remember { FocusRequester() }
    TvOverlayArrivalFocusEffect(dismissFocus)
    TvDialogCard(modifier) {
        Text(text = title, style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.onSurface)
        Text(text = message, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        extraContent?.invoke()
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = dimensionResource(DesR.dimen.padding_s)),
            horizontalArrangement = Arrangement.spacedBy(dimensionResource(DesR.dimen.padding_m), Alignment.End),
        ) {
            TvCompactButton(
                label = dismissLabel,
                onClick = onDismissRequest,
                style = TvButtonStyle.Text,
                initiallyFocused = initiallyDismissFocused,
                modifier = Modifier.focusRequester(dismissFocus),
            )
            TvCompactButton(
                label = confirmLabel,
                onClick = onConfirm,
                enabled = confirmEnabled,
                style = if (destructive) TvButtonStyle.TextDestructive else TvButtonStyle.Text,
            )
        }
    }
}

/** The card both TV dialogs draw: the confirm dialog's width, panel, border and padding, with [content] stacked in it. */
@Composable
internal fun TvDialogCard(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier =
            modifier
                .width(dimensionResource(TvR.dimen.tv_confirm_dialog_width))
                .clip(BingeTvCorners.Small)
                .background(MaterialTheme.tvStyle.panel)
                .border(dimensionResource(TvR.dimen.tv_button_border_width), MaterialTheme.colorScheme.border, BingeTvCorners.Small)
                .padding(dimensionResource(DesR.dimen.padding_l)),
        verticalArrangement = Arrangement.spacedBy(dimensionResource(DesR.dimen.padding_m)),
        content = content,
    )
}
