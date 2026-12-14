package com.binge.designsystem.component

import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.isSpecified
import coil3.compose.SubcomposeAsyncImage
import com.binge.designsystem.BACKDROP_ASPECT_RATIO
import com.binge.designsystem.LocalPaneWidth
import com.binge.designsystem.R
import com.binge.designsystem.modifier.skeleton
import com.binge.designsystem.searchResultColumns
import com.binge.designsystem.theme.BingeShapes

/**
 * A result as a card with its picture on top: a full-bleed 16:9 backdrop, then the name (two lines), one wrapping status line of the
 * [trailing] status, the rating and the [MediaResult.meta] text, and the blurb (four lines). The picture is [MediaResult.backdropUrl], or the
 * poster ([MediaResult.imageUrl]) cropped when there is no backdrop; with neither, while it loads and when it fails, the image placeholder
 * stands in. The card is one tap target and one accessibility item, and scales a little while pressed, as the other cards do. Given a
 * height to fill, as a grid row does, its text stays at the top, so the cards in a row share one height.
 *
 * @param trailing the result's status, drawn first on the status line (an availability chip).
 *
 * @need show a title as a card with its backdrop on top, its status and its synopsis, in a grid
 * @group media
 * @replaces a hand-built Card with a backdrop, a title and a blurb
 * @sample BackdropResultCardSample
 */
@Composable
fun BackdropResultCard(
    result: MediaResult,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    trailing: (@Composable () -> Unit)? = null,
) {
    val interactionSource = remember { MutableInteractionSource() }
    Card(
        modifier = modifier
            .pressScale(interactionSource)
            .clickable(interactionSource = interactionSource, indication = LocalIndication.current, role = Role.Button, onClick = onClick),
        shape = BingeShapes.MediaCard,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        elevation = CardDefaults.cardElevation(defaultElevation = dimensionResource(R.dimen.card_elevation)),
    ) {
        SubcomposeAsyncImage(
            model = result.backdropUrl ?: result.imageUrl,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxWidth().aspectRatio(BACKDROP_ASPECT_RATIO),
            loading = { ImagePlaceholder(Modifier.fillMaxSize()) },
            error = { ImagePlaceholder(Modifier.fillMaxSize()) },
        )
        val gap = dimensionResource(R.dimen.padding_s)
        Column(
            Modifier.fillMaxWidth().padding(dimensionResource(R.dimen.padding_m)),
            verticalArrangement = Arrangement.spacedBy(gap),
        ) {
            Text(
                text = result.name,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                maxLines = NAME_MAX_LINES,
                overflow = TextOverflow.Ellipsis,
            )
            if (trailing != null || result.rating != null || result.meta != null) {
                WrappingRow(horizontalSpacing = gap, verticalSpacing = gap) {
                    trailing?.invoke()
                    result.rating?.let {
                        // First on its line the chip draws no plate, so its inner padding would only set the star in from the name.
                        if (trailing == null) RatingChipFlush(rating = it) else RatingChip(rating = it, tone = RatingChipTone.Surface)
                    }
                    result.meta?.let {
                        Text(
                            text = it,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
            result.blurb?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = BLURB_MAX_LINES,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

/**
 * What a [BackdropResultCard] draws while it loads: the card's chrome, a plate for the picture at the card's 16:9, a plate for [nameLines] lines of the
 * name, one for the status line at a status chip's height, and [blurbLines] lines of the blurb, each in the line height of its text, so the swap to the
 * loaded card does not jump. What the name and the blurb take depends on their words, which a loading state does not have, so these are the caller's hints:
 * one line of name, and the blurb's four, are what a typical card runs to. The status is the app's own, so a card with none is that much shorter.
 */
@Composable
internal fun BackdropResultCardSkeleton(
    modifier: Modifier = Modifier,
    nameLines: Int = 1,
    blurbLines: Int = BLURB_MAX_LINES,
) {
    Card(
        modifier = modifier,
        shape = BingeShapes.MediaCard,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        elevation = CardDefaults.cardElevation(defaultElevation = dimensionResource(R.dimen.card_elevation)),
    ) {
        SkeletonPlate(Modifier.fillMaxWidth().aspectRatio(BACKDROP_ASPECT_RATIO), shape = RectangleShape)
        val gap = dimensionResource(R.dimen.padding_s)
        Column(
            Modifier.fillMaxWidth().padding(dimensionResource(R.dimen.padding_m)),
            verticalArrangement = Arrangement.spacedBy(gap),
        ) {
            val chipPadding = dimensionResource(R.dimen.status_chip_padding_v)
            TextPlate(MaterialTheme.typography.titleMedium, nameLines, NAME_FRACTION)
            // A status chip's height: its label and its padding. A card with only a rating is no taller than this.
            TextPlate(MaterialTheme.typography.labelMedium, 1, STATUS_FRACTION, verticalPadding = chipPadding)
            TextPlate(MaterialTheme.typography.bodyMedium, blurbLines, 1f)
        }
    }
}

/**
 * A plate [lines] lines of [style] tall, measured by an invisible text of that many lines in the same style, so its height is the loaded text's own
 * at every font size and scale, rounding included.
 */
@Composable
private fun TextPlate(
    style: TextStyle,
    lines: Int,
    fraction: Float,
    verticalPadding: Dp = Dp.Unspecified,
) {
    if (lines <= 0) return
    val pad = if (verticalPadding.isSpecified) Modifier.padding(vertical = verticalPadding) else Modifier
    Box(Modifier.fillMaxWidth(fraction).skeleton(visible = true, shape = BingeShapes.ElementSmall)) {
        Text(text = "\n".repeat(lines - 1) + " ", style = style, maxLines = lines, modifier = pad.alpha(0f))
    }
}

/**
 * The columns backdrop cards go in: one on a phone, two from 600dp, three from 1240dp, the counts [searchResultColumns] gives the window. Counted by
 * the width of the pane the page sits in when a list-detail scene provides it, not the window's.
 */
@Composable
internal fun backdropCardColumns(): Int {
    val paneWidth = LocalPaneWidth.current ?: return searchResultColumns()
    return when {
        paneWidth >= dimensionResource(R.dimen.backdrop_cards_three_columns_from) -> THREE
        paneWidth >= dimensionResource(R.dimen.backdrop_cards_two_columns_from) -> TWO
        else -> 1
    }
}

/**
 * [count] cards in [backdropCardColumns] columns: each row's cards share one height, the shortest rows are as tall as their tallest card, and an
 * unfinished last row leaves its empty cells empty. [card] draws the card at an index, and is handed the modifier that sizes it into its cell.
 * The caller pads the grid.
 *
 */
@Composable
internal fun BackdropCardGrid(
    count: Int,
    modifier: Modifier = Modifier,
    card: @Composable (index: Int, modifier: Modifier) -> Unit,
) {
    val columns = backdropCardColumns()
    val gap = dimensionResource(R.dimen.padding_m)
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(gap)) {
        (0 until count).chunked(columns).forEach { row ->
            Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(gap)) {
                row.forEach { index -> card(index, Modifier.weight(1f).fillMaxHeight()) }
                repeat(columns - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

private const val NAME_MAX_LINES = 2
private const val BLURB_MAX_LINES = 4
private const val TWO = 2
private const val THREE = 3
private const val NAME_FRACTION = 0.7f
private const val STATUS_FRACTION = 0.4f
