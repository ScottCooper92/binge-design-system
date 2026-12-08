package com.binge.designsystem.tv.component

import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.res.stringResource
import com.binge.designsystem.ErrorKind
import com.binge.designsystem.tv.theme.TvButtonStyle
import com.binge.designsystem.R as DesR

/**
 * A failure as a [TvMessagePlate]: the [kind]'s glyph and copy, and Try again when [onRetry] is set.
 *
 * Try again is a [TvCompactButton], the same size as the [extraActions] beside it.
 *
 * The plate is announced as a whole, as the phone's `ErrorScreen` is. A failure the caller cannot retry renders no
 * button, because a dead button is worse than none on a remote.
 * [retrying] shows Try again busy: the same control, still focusable and inert, so focus is never lost to a swap and a
 * press is ignored.
 * [retryInitiallyFocused] and [retryFocusRequester] take focus as parameters, so the focused state can be
 * screenshotted. [title] and [message] override the kind's copy, for a failure only the caller can name (a missing
 * API key is not "Not allowed"), and [extraActions] follow Try again in the same row.
 *
 * @need show a failure with Try again on a TV screen
 * @group tv
 * @replaces a hand-built TV error message with a retry button
 */
@Composable
fun TvErrorPlate(
    kind: ErrorKind,
    onRetry: (() -> Unit)?,
    modifier: Modifier = Modifier,
    message: String? = null,
    title: String? = null,
    alignment: Alignment = Alignment.TopStart,
    retryFocusRequester: FocusRequester? = null,
    retryInitiallyFocused: Boolean = false,
    retrying: Boolean = false,
    extraActions: @Composable (() -> Unit)? = null,
) {
    TvMessagePlate(
        body = message ?: stringResource(kind.messageRes),
        headline = title ?: stringResource(kind.titleRes),
        icon = kind.icon,
        modifier = modifier,
        alignment = alignment,
        announce = true,
        actions =
            if (onRetry == null && extraActions == null) {
                null
            } else {
                {
                    onRetry?.let { retry ->
                        TvCompactButton(
                            label = stringResource(DesR.string.error_kind_retry),
                            onClick = retry,
                            style = TvButtonStyle.Primary,
                            loading = retrying,
                            initiallyFocused = retryInitiallyFocused,
                            modifier = retryFocusRequester?.let { Modifier.focusRequester(it) } ?: Modifier,
                        )
                    }
                    extraActions?.invoke()
                }
            },
    )
}

/**
 * A [TvFailure] as a [TvMessagePlate]: [TvErrorPlate] with the failure's kind, title and message in one value.
 *
 * @need show a failure with Try again on a TV screen
 * @group tv
 * @replaces a hand-built TV error message with a retry button
 */
@Composable
fun TvErrorPlate(
    failure: TvFailure,
    onRetry: (() -> Unit)?,
    modifier: Modifier = Modifier,
    alignment: Alignment = Alignment.TopStart,
    retryFocusRequester: FocusRequester? = null,
    retryInitiallyFocused: Boolean = false,
    retrying: Boolean = false,
    extraActions: @Composable (() -> Unit)? = null,
) {
    TvErrorPlate(
        kind = failure.kind,
        onRetry = onRetry,
        modifier = modifier,
        message = failure.message,
        title = failure.title,
        alignment = alignment,
        retryFocusRequester = retryFocusRequester,
        retryInitiallyFocused = retryInitiallyFocused,
        retrying = retrying,
        extraActions = extraActions,
    )
}
