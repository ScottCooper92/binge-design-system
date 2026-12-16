package com.binge.designsystem.tv.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.tv.material3.Icon
import androidx.tv.material3.MaterialTheme
import coil3.compose.SubcomposeAsyncImage
import com.binge.designsystem.theme.BingeShapes
import com.binge.designsystem.theme.BingeTheme
import com.binge.designsystem.tv.focus.tvClickable
import com.binge.designsystem.tv.focus.tvFocusIndicator
import com.binge.designsystem.tv.R as TvR

private const val POSTER_ASPECT_RATIO = 2f / 3f
private const val CHIP_SCRIM_ALPHA = 0.7f

/**
 * A poster as a focusable card for an immersive hub or grid; the backdrop names it, so there is no caption. [title] is the card's
 * description for a screen reader, [isFocused] and [onFocusChanged] let the host draw the ring and learn which card holds focus,
 * and [badge] draws over the poster, as [TvPosterIconChip] does for a state.
 *
 * [aspect] is the card's width over its height, a poster's 2:3 by default. [art] draws in place of the [posterUrl] image when a caller
 * needs its own fallback for a missing one. With no [art] a card whose poster is missing or fails to load shows its [title] on the plate. [ringInside] draws the white ring inside the art, as [TvPosterGrid] does, instead of the
 * indicator outside it: a grid's top row sits at its clip edge, where an outside ring would be cut off.
 *
 * @need draw a poster card for an immersive hub row or grid on tv
 * @group tv
 * @replaces a hand-built focusable poster with a focus ring
 */
@Composable
fun TvPosterCard(
    title: String,
    posterUrl: String?,
    isFocused: Boolean,
    onFocusChanged: (Boolean) -> Unit,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    badge: (@Composable BoxScope.() -> Unit)? = null,
    aspect: Float = POSTER_ASPECT_RATIO,
    art: (@Composable BoxScope.() -> Unit)? = null,
    ringInside: Boolean = false,
) {
    Box(
        modifier =
            modifier
                .aspectRatio(aspect)
                .then(if (ringInside) Modifier else Modifier.tvFocusIndicator(isFocused = isFocused, shape = BingeShapes.MediaCard))
                .clip(BingeShapes.MediaCard)
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .semantics { contentDescription = title }
                .tvClickable(onFocusChanged = onFocusChanged, enabled = enabled, onClick = onClick),
    ) {
        if (art != null) {
            art()
        } else {
            SubcomposeAsyncImage(
                model = posterUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
                loading = {},
                // Coil routes a null model here too, so a title with no poster shows its name; a poster still loading stays plain,
                // and a loading plate, which has no name yet, stays a bare plate.
                error = { if (title.isNotBlank()) TvImagePlaceholder(kind = TvImageKind.Photo, title = title) },
            )
        }
        badge?.invoke(this)
        if (ringInside && isFocused) PosterFocusRing()
    }
}

/**
 * A small round icon chip for the corner of a poster: a state in a glyph, over a scrim so it reads on any artwork.
 * Place it in [TvPosterCard]'s `badge` slot.
 *
 * @need mark a poster card's state with a glyph in its corner on tv
 * @group tv
 * @replaces a hand-built round badge over a poster
 */
@Composable
fun BoxScope.TvPosterIconChip(
    icon: ImageVector,
    tint: Color,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier =
            modifier
                .align(Alignment.TopEnd)
                .padding(dimensionResource(TvR.dimen.tv_poster_chip_inset))
                .size(dimensionResource(TvR.dimen.tv_poster_chip_size))
                .clip(CircleShape)
                .background(BingeTheme.colors.scrim.copy(alpha = CHIP_SCRIM_ALPHA)),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(dimensionResource(TvR.dimen.tv_poster_chip_icon)),
        )
    }
}
