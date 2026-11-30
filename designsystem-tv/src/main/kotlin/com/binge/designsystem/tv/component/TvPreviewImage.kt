package com.binge.designsystem.tv.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.ContentScale
import com.binge.designsystem.tv.theme.BingeTvCorners

/** A TV screen's own shape, so a picture of one reads as a screen. */
private const val SCREEN_ASPECT = 16f / 9f

/**
 * A picture of what a choice leads to, as wide as its container at a screen's 16:9 and with the small TV corner: the
 * demo's home above its Start button, say. The caller supplies the [painter] and says what it shows in
 * [contentDescription], or passes null for a picture that only decorates.
 *
 * @need show a picture of where an action leads, above the action, on a tv card
 * @group tv
 * @replaces a hand-built Image clipped to a 16:9 rounded rectangle
 */
@Composable
fun TvPreviewImage(
    painter: Painter,
    contentDescription: String?,
    modifier: Modifier = Modifier,
) {
    Image(
        painter = painter,
        contentDescription = contentDescription,
        contentScale = ContentScale.Crop,
        modifier = modifier.fillMaxWidth().aspectRatio(SCREEN_ASPECT).clip(BingeTvCorners.Small),
    )
}
