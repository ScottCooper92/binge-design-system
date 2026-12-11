package com.binge.designsystem.component

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import com.binge.designsystem.LocalNavOverlayInsets
import com.binge.designsystem.R

private const val SNACKBAR_MAX_LINES = 2

/**
 * Binge's snackbar visual: a floating rounded-pill bar with an accent action. It follows the theme —
 * a light pill in light mode, a dark pill in dark mode — sitting a step above the background on the
 * raised surface-container tone. [actionLabel] (when non-null) renders an accent text button;
 * otherwise [showDismissAction] renders a trailing close icon. One style for every snackbar — kind
 * only drives duration upstream.
 */
@Composable
@DesignSystemInternalApi
fun BingeSnackbar(
    message: String,
    actionLabel: String?,
    onActionClick: () -> Unit,
    showDismissAction: Boolean,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val hasTrailing = actionLabel != null || showDismissAction
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.surfaceContainerHighest,
        contentColor = MaterialTheme.colorScheme.onSurface,
        shadowElevation = dimensionResource(R.dimen.snackbar_elevation),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .heightIn(min = dimensionResource(R.dimen.snackbar_min_height))
                .padding(start = dimensionResource(R.dimen.padding_m)),
        ) {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = SNACKBAR_MAX_LINES,
                overflow = TextOverflow.Ellipsis,
                // A trailing button supplies the end gap; with none, the message needs its own so it
                // doesn't run into the rounded corner.
                modifier = Modifier
                    .weight(1f)
                    .padding(vertical = dimensionResource(R.dimen.snackbar_padding_vertical))
                    .then(
                        if (hasTrailing) {
                            Modifier
                        } else {
                            Modifier.padding(end = dimensionResource(R.dimen.padding_m))
                        },
                    ),
            )
            when {
                actionLabel != null ->
                    TextButton(onClick = onActionClick) {
                        Text(
                            text = actionLabel,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }

                showDismissAction -> {
                    val dismissLabel = stringResource(R.string.binge_snackbar_dismiss)
                    BingeTooltip(text = dismissLabel) {
                        IconButton(onClick = onDismissRequest) {
                            Icon(imageVector = Icons.Filled.Close, contentDescription = dismissLabel)
                        }
                    }
                }
            }
        }
    }
}

/**
 * Drop-in replacement for M3 `SnackbarHost` that renders [BingeSnackbar]. Its bottom offset adds
 * [LocalNavOverlayInsets]'s bottom inset on top of the fixed gap, so it clears a floating nav bar the
 * same way a scrollable does via `navOverlayPadding()`; composed outside a nav shell, that local
 * defaults to zero and the offset is unchanged.
 *
 * @need show snackbar messages above a floating navigation bar
 * @group feedback
 * @replaces a raw SnackbarHost with the bottom offset worked out by hand
 */
@Composable
fun BingeSnackbarHost(hostState: SnackbarHostState, modifier: Modifier = Modifier) {
    val navOverlayBottom = LocalNavOverlayInsets.current.calculateBottomPadding()
    SnackbarHost(hostState, modifier) { data ->
        BingeSnackbar(
            message = data.visuals.message,
            actionLabel = data.visuals.actionLabel,
            onActionClick = { data.performAction() },
            showDismissAction = data.visuals.withDismissAction,
            onDismissRequest = { data.dismiss() },
            modifier = Modifier.padding(
                start = dimensionResource(R.dimen.padding_m),
                end = dimensionResource(R.dimen.padding_m),
                bottom = dimensionResource(R.dimen.padding_s) + navOverlayBottom,
            ),
        )
    }
}
