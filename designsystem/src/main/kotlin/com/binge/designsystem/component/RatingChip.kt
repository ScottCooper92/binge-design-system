package com.binge.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import com.binge.designsystem.R
import com.binge.designsystem.formatRatingForPage
import com.binge.designsystem.theme.BingeExpressiveTheme
import com.binge.designsystem.theme.BingeShapes
import com.binge.designsystem.theme.BingeTheme

enum class RatingChipSize {
    Sm,
    Md,
    Lg,
}

enum class RatingChipTone {
    Glass,
    Surface,
    Accent,
}

/**
 * A small chip showing a score to one decimal beside a star, in a glass, surface or accent tone.
 *
 * @need show a score as a small star chip
 * @group cards
 * @replaces a hand-built Row of a star icon and score text
 */
@Composable
fun RatingChip(
    rating: Float,
    modifier: Modifier = Modifier,
    size: RatingChipSize = RatingChipSize.Sm,
    tone: RatingChipTone = RatingChipTone.Glass,
) {
    val paddingH = when (size) {
        RatingChipSize.Sm -> dimensionResource(R.dimen.rating_chip_padding_h)
        RatingChipSize.Md -> dimensionResource(R.dimen.rating_chip_padding_h_md)
        RatingChipSize.Lg -> dimensionResource(R.dimen.rating_chip_padding_h_lg)
    }
    val paddingV = when (size) {
        RatingChipSize.Sm -> dimensionResource(R.dimen.rating_chip_padding_v)
        RatingChipSize.Md -> dimensionResource(R.dimen.rating_chip_padding_v_md)
        RatingChipSize.Lg -> dimensionResource(R.dimen.rating_chip_padding_v_lg)
    }
    val starSize = when (size) {
        RatingChipSize.Sm -> dimensionResource(R.dimen.rating_chip_star_size)
        RatingChipSize.Md -> dimensionResource(R.dimen.rating_chip_star_size_md)
        RatingChipSize.Lg -> dimensionResource(R.dimen.rating_chip_star_size_lg)
    }
    val textStyle = when (size) {
        RatingChipSize.Sm -> MaterialTheme.typography.labelSmall
        RatingChipSize.Md -> MaterialTheme.typography.labelMedium
        RatingChipSize.Lg -> MaterialTheme.typography.labelLarge
    }
    val background = when (tone) {
        RatingChipTone.Glass -> glassChipBackground()
        RatingChipTone.Surface -> MaterialTheme.colorScheme.surfaceContainer
        RatingChipTone.Accent -> MaterialTheme.colorScheme.secondaryContainer
    }
    val foreground = when (tone) {
        RatingChipTone.Glass -> BingeTheme.colors.onScrim
        RatingChipTone.Surface -> MaterialTheme.colorScheme.onSurface
        RatingChipTone.Accent -> MaterialTheme.colorScheme.onSecondaryContainer
    }

    ChipShell(
        icon = Icons.Filled.Star,
        iconTint = BingeTheme.colors.ratingStar,
        text = rating.formatRatingForPage(),
        background = background,
        foreground = foreground,
        paddingH = paddingH,
        paddingV = paddingV,
        iconSize = starSize,
        textStyle = textStyle,
        modifier = modifier,
    )
}

/** The glass chip's background: the scrim at the alpha a poster's chip and the person portrait's badge share. */
@Composable
internal fun glassChipBackground(): Color = BingeTheme.colors.scrim.copy(alpha = GLASS_CHIP_ALPHA)

private const val GLASS_CHIP_ALPHA = 0.65f

/** The pill every chip here is drawn in: an icon, a gap, then a line of text on a filled background. */
@Composable
internal fun ChipShell(
    icon: ImageVector,
    iconTint: Color,
    text: String,
    background: Color,
    foreground: Color,
    paddingH: Dp,
    paddingV: Dp,
    iconSize: Dp,
    textStyle: TextStyle,
    modifier: Modifier = Modifier,
    maxLines: Int = Int.MAX_VALUE,
) {
    Row(
        modifier = modifier
            .clip(BingeShapes.Pill)
            .background(background)
            .padding(horizontal = paddingH, vertical = paddingV),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.size(iconSize),
        )
        Spacer(Modifier.width(dimensionResource(R.dimen.rating_chip_star_spacing)))
        Text(
            text = text,
            style = textStyle,
            color = foreground,
            maxLines = maxLines,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun PreviewRatingChip() {
    BingeExpressiveTheme {
        RatingChip(rating = 8.5f)
    }
}

@Preview(showBackground = true)
@Composable
private fun PreviewRatingChipLarge() {
    BingeExpressiveTheme {
        RatingChip(rating = 9.0f, size = RatingChipSize.Lg)
    }
}

@Preview(showBackground = true)
@Composable
private fun PreviewRatingChipMedium() {
    BingeExpressiveTheme {
        RatingChip(rating = 7.4f, size = RatingChipSize.Md)
    }
}

@Preview(showBackground = true)
@Composable
private fun PreviewRatingChipSurfaceTone() {
    BingeExpressiveTheme {
        RatingChip(rating = 8.5f, tone = RatingChipTone.Surface)
    }
}

@Preview(showBackground = true)
@Composable
private fun PreviewRatingChipAccentTone() {
    BingeExpressiveTheme {
        RatingChip(rating = 8.5f, tone = RatingChipTone.Accent)
    }
}
