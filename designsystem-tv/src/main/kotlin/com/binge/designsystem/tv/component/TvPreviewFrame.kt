package com.binge.designsystem.tv.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.tv.material3.MaterialTheme
import com.binge.designsystem.tv.theme.BingeTvCorners

/** A TV screen's own shape, so a picture of one reads as a screen. */
private const val SCREEN_ASPECT = 16f / 9f

/**
 * A picture of what a choice leads to, as wide as its container at a screen's 16:9, with the small TV corner, on the
 * surface variant: the demo's home above its Start button, say. [content] draws the picture, an image or a small
 * composition of the screen it shows; it is not focusable and is read as one thing, [contentDescription], or not at all
 * when that is null.
 *
 * @need show a picture of where an action leads, above the action, on a tv card
 * @group tv
 * @replaces a hand-built Box clipped to a 16:9 rounded rectangle
 */
@Composable
fun TvPreviewFrame(
    contentDescription: String?,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    Box(
        modifier =
            modifier
                .fillMaxWidth()
                .aspectRatio(SCREEN_ASPECT)
                .clip(BingeTvCorners.Small)
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .clearAndSetSemantics { contentDescription?.let { this.contentDescription = it } },
        content = content,
    )
}
