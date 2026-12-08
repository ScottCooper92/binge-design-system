package com.binge.designsystem.tv.component

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.tv.material3.MaterialTheme
import com.binge.designsystem.theme.BingeShapes

/**
 * One line of copy, as a loading skeleton draws it: a [TvSkeletonBlock] of [widthFraction] × [height]. [color] is for a plate on a card.
 *
 * @need stand in for one line of copy while a tv screen loads, as a shimmering plate of a given width and height
 * @group tv
 * @replaces a hand-built flat plate in a tv loading skeleton
 */
@Composable
fun TvSkeletonPlate(
    widthFraction: Float,
    height: Dp,
    modifier: Modifier = Modifier,
    shape: Shape = BingeShapes.Tag,
    color: Color = MaterialTheme.colorScheme.surfaceVariant,
) {
    TvSkeletonBlock(modifier = modifier.fillMaxWidth(widthFraction).height(height), shape = shape, color = color)
}
