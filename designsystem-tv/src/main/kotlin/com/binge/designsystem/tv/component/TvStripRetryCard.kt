package com.binge.designsystem.tv.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.tv.material3.Icon
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.binge.designsystem.theme.BingeShapes
import com.binge.designsystem.tv.focus.tvFocusIndicator
import com.binge.designsystem.R as DesR
import com.binge.designsystem.tv.R as TvR

private const val MESSAGE_LINES = 3
private const val ACTION_LINES = 2

// Above this the card is too short for the icon and both strings whole, so the icon goes and both strings step down a size.
private const val ICON_MAX_FONT_SCALE = 1.5f

/**
 * The retry card that ends a strip whose next page failed to load, as the last cell of a row that is the one focus target: [message]
 * says what happened and [actionLabel] what the press does, over a Refresh icon. The cell is [width] by [height] like the cards it
 * follows, and the card sits inside it by the focus ring's reach, as [TvStripSeeAllCard] does. Not a focus stop and not a node of its
 * own for accessibility: the row owns the key, the click and the announcement, and [isFocused] says it is on the card.
 */
@Composable
internal fun TvStripRetryCard(
    message: String,
    actionLabel: String,
    isFocused: Boolean,
    width: Dp,
    height: Dp,
) {
    val compact = LocalDensity.current.fontScale > ICON_MAX_FONT_SCALE
    val ring = dimensionResource(TvR.dimen.tv_focus_ring_offset) + dimensionResource(TvR.dimen.tv_focus_ring_width)
    Box(Modifier.size(width, height).clearAndSetSemantics {}.padding(ring)) {
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    // Ring before clip: it draws outside the bounds, so an earlier clip cuts it off.
                    .tvFocusIndicator(isFocused = isFocused, shape = BingeShapes.MediaCard)
                    .clip(BingeShapes.MediaCard)
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(dimensionResource(DesR.dimen.padding_m)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(DesR.dimen.padding_s), Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            if (!compact) {
                Icon(
                    imageVector = Icons.Filled.Refresh,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(dimensionResource(TvR.dimen.tv_see_all_icon)),
                )
            }
            Text(
                text = message,
                style = if (compact) MaterialTheme.typography.bodySmall else MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                maxLines = MESSAGE_LINES,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = actionLabel,
                style = if (compact) MaterialTheme.typography.labelLarge else MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
                maxLines = ACTION_LINES,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
