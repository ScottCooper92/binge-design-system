package com.binge.designsystem.component

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PlainTooltip
import androidx.compose.material3.Text
import androidx.compose.material3.TooltipBox
import androidx.compose.material3.TooltipDefaults
import androidx.compose.material3.TooltipState
import androidx.compose.material3.rememberTooltipState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import com.binge.designsystem.R
import com.binge.designsystem.theme.BingeShapes

/**
 * Names an icon-only action. A long press (touch) or a hover (pointer) over [content] shows [text] in a small plain
 * bubble above or below it, in the inverse surface colours. It wraps Material 3's `TooltipBox`, `PlainTooltip` and
 * `rememberTooltipState()`, so a caller writes the label and nothing else.
 *
 * The tooltip is for sighted pointer and touch users. Keep a content description on the icon too: [text] is not read
 * for the anchor.
 *
 * @need name an icon-only action with a tooltip on long press or hover
 * @group feedback
 * @sample BingeTooltipSample
 * @replaces a hand-built TooltipBox with a PlainTooltip and its own spacing and colours
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BingeTooltip(
    text: String,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    BingeTooltipBox(text = text, state = rememberTooltipState(), modifier = modifier, content = content)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BingeTooltipBox(
    text: String,
    state: TooltipState,
    modifier: Modifier,
    content: @Composable () -> Unit,
) {
    TooltipBox(
        positionProvider = TooltipDefaults.rememberTooltipPositionProvider(
            spacingBetweenTooltipAndAnchor = dimensionResource(R.dimen.tooltip_anchor_gap),
        ),
        tooltip = {
            PlainTooltip(
                shape = BingeShapes.ElementSmall,
                containerColor = MaterialTheme.colorScheme.inverseSurface,
                contentColor = MaterialTheme.colorScheme.inverseOnSurface,
            ) {
                Text(
                    text = text,
                    style = MaterialTheme.typography.labelMedium,
                    modifier = Modifier.padding(
                        horizontal = dimensionResource(R.dimen.tooltip_padding_h),
                        vertical = dimensionResource(R.dimen.tooltip_padding_v),
                    ),
                )
            }
        },
        state = state,
        modifier = modifier,
        content = content,
    )
}
