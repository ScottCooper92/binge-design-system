package com.binge.designsystem.tv.template

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import coil3.compose.AsyncImage
import com.binge.designsystem.formatRuntime
import com.binge.designsystem.theme.BingeShapes
import com.binge.designsystem.theme.BingeTheme
import com.binge.designsystem.theme.LocalReduceMotion
import com.binge.designsystem.tv.component.TvExpandingMeta
import com.binge.designsystem.tv.component.TvSkeletonMetaLine
import com.binge.designsystem.tv.component.TvSkeletonParagraph
import com.binge.designsystem.tv.component.TvStatusMark
import com.binge.designsystem.tv.layout.tvLayoutAnchor
import com.binge.designsystem.tv.nav.tvContentGutterStart
import com.binge.designsystem.R as DesR
import com.binge.designsystem.tv.R as TvR

private const val SLOT_CROSSFADE_MILLIS = 200
private const val SCRIM_START = 0.5f
private const val SCRIM_ALPHA = 0.85f
private const val LOGO_MAX_WIDTH = 0.55f
private const val LOGO_MAX_HEIGHT = 0.35f
private const val SYNOPSIS_LINES = 3
private const val PLATE_META_FRACTION = 0.7f
private const val PLATE_LAST_LINE_FRACTION = 0.6f

/** How wide the plate's role bar is, the one line under the meta line on a row of credits. */
private const val PLATE_ROLE_FRACTION = 0.35f
private const val PROGRESS_TRACK_ALPHA = 0.35f

/** A poster in a row's strip, sized to the row. */
@Composable
internal fun TvExpandingPoster(
    item: TvHubItem,
    width: Dp,
    height: Dp,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .size(width, height)
            .clip(MaterialTheme.shapes.medium)
            .background(MaterialTheme.colorScheme.surfaceVariant),
    ) {
        TvHubPosterImage(item.posterUrl, item.posterKind, item.title, contentDescription = item.title)
        item.progress?.let { TvExpandingProgress(it, Modifier.align(Alignment.BottomCenter)) }
        item.status?.let { TvStatusMark(it, Modifier.align(Alignment.TopEnd)) }
    }
}

/** A cell of a row's strip: a poster, or a tile when the row's titles are tiles. */
@Composable
internal fun TvExpandingCell(
    item: TvHubItem,
    tile: Boolean,
    width: Dp,
    height: Dp,
    modifier: Modifier = Modifier,
) {
    if (tile) {
        TvExpandingTile(item, width, height, MaterialTheme.typography.titleMedium, modifier)
    } else {
        TvExpandingPoster(item, width, height, modifier)
    }
}

/** The name's style on a tile [height] tall: the display size on a title page's large tiles, a headline on the hub's smaller ones. */
@Composable
private fun tileNameStyle(height: Dp): TextStyle =
    if (height >= dimensionResource(TvR.dimen.tv_expanding_tile_large_height)) {
        MaterialTheme.typography.displaySmall
    } else {
        MaterialTheme.typography.headlineSmall
    }

/**
 * A tile of a tile row: the name over the backdrop, in [nameStyle], or the logo whole on a plate when the item has one. With neither image the plate
 * carries the name alone, so a missing image leaves a tile that still reads and keeps the row's height.
 */
@Composable
internal fun TvExpandingTile(
    item: TvHubItem,
    width: Dp,
    height: Dp,
    nameStyle: TextStyle,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .size(width, height)
            .clip(MaterialTheme.shapes.medium)
            .background(MaterialTheme.colorScheme.surfaceVariant),
    ) {
        val logo = item.tileLogoUrl
        if (logo != null) {
            AsyncImage(
                model = logo,
                contentDescription = item.title,
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize().padding(dimensionResource(TvR.dimen.tv_expanding_tile_logo_inset)),
            )
        } else {
            val backdrop = item.backdropUrl
            if (backdrop != null) {
                AsyncImage(model = backdrop, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                Box(
                    Modifier
                        .fillMaxSize()
                        .background(Brush.verticalGradient(SCRIM_START to Color.Transparent, 1f to Color.Black.copy(alpha = SCRIM_ALPHA))),
                )
            }
            val inset = dimensionResource(TvR.dimen.tv_expanding_tile_logo_inset)
            if (backdrop != null) {
                Text(
                    text = item.title,
                    style = nameStyle,
                    color = BingeTheme.colors.onScrim,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.align(Alignment.BottomStart).padding(inset),
                )
            } else {
                // Sized for the plate so the name carries the weight a logo does, the same open or not.
                Text(
                    text = item.title,
                    style = tileNameStyle(height),
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.align(Alignment.Center).fillMaxWidth().padding(inset),
                )
            }
        }
    }
}

/**
 * How far into the title the user is, a pill along the bottom of a "Continue watching" poster or slot, inset clear of the
 * rounded corners. [progress] is clamped to 0..1, and reads as a progress bar to a screen reader, as the phone card's does.
 */
@Composable
internal fun TvExpandingProgress(progress: Float, modifier: Modifier = Modifier) {
    val fraction = progress.coerceIn(0f, 1f)
    Box(
        modifier = modifier
            .padding(dimensionResource(TvR.dimen.tv_expanding_progress_inset))
            .fillMaxWidth()
            .height(dimensionResource(DesR.dimen.card_progress_height))
            .clip(BingeShapes.Pill)
            .background(BingeTheme.colors.onScrim.copy(alpha = PROGRESS_TRACK_ALPHA))
            .semantics { progressBarRangeInfo = ProgressBarRangeInfo(fraction, 0f..1f) },
    ) {
        Box(Modifier.fillMaxWidth(fraction).fillMaxHeight().background(MaterialTheme.colorScheme.primary))
    }
}

/**
 * The focused row's fixed slot: the title's backdrop and name, crossfading as ←/→ change the title. The name is its logo when
 * [extras] has one, its text once [extras] says there is none, and nothing while they load, so a name never flashes ahead of a logo.
 *
 * The picture follows the same rule. A backdrop the item carries is drawn at once. With none, the plain plate stays while [extras] is
 * still loading (null), and the poster, whole, is drawn only once [extras] has answered: a failed read counts as an answer, so a title
 * with no backdrop ends on its poster. When the details of the open title arrive, the item changes but its key does not, and the slot
 * updates in place without a crossfade. The slot cannot tell which of the two, the extras or the item's new backdrop, lands first, so
 * a caller that fills a backdrop in from the details should publish it with the extras, or before them: extras first would show the
 * poster for the frames between.
 */
@Composable
internal fun TvExpandingSlot(
    item: TvHubItem?,
    extras: (String) -> TvTitleExtras?,
    isFocused: Boolean,
    width: Dp,
    height: Dp,
    modifier: Modifier = Modifier,
    tile: Boolean = false,
) {
    val ring = dimensionResource(TvR.dimen.tv_focus_ring_width)
    Box(
        modifier = modifier
            .size(width, height)
            .clip(MaterialTheme.shapes.medium)
            .background(MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Crossfade(
            targetState = item,
            animationSpec = if (LocalReduceMotion.current) snap() else tween(SLOT_CROSSFADE_MILLIS),
            label = "tvExpandingSlot",
        ) { shown ->
            if (shown == null) {
                Unit
            } else if (tile) {
                TvExpandingTile(shown, width, height, MaterialTheme.typography.headlineSmall)
            } else {
                // The same title with new details is the same card: the outgoing layer draws the current item, so the fade between the
                // two is invisible and the old, backdrop-less one cannot show a poster the extras have since allowed.
                val face = item?.takeIf { it.key == shown.key } ?: shown
                TvExpandingSlotFace(face, extras(face.key), width, height)
            }
        }
        item?.progress?.let { TvExpandingProgress(it, Modifier.align(Alignment.BottomCenter)) }
        item?.status?.let { TvStatusMark(it, Modifier.align(Alignment.TopEnd)) }
        if (isFocused) Box(Modifier.fillMaxSize().border(ring, MaterialTheme.colorScheme.onSurface, MaterialTheme.shapes.medium))
    }
}

@Composable
private fun TvExpandingSlotFace(
    shown: TvHubItem,
    extras: TvTitleExtras?,
    width: Dp,
    height: Dp,
) {
    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surfaceVariant)) {
        AsyncImage(
            // The poster stands in for a missing backdrop only once the extras have answered, so a backdrop on its way does not
            // meet a poster first; until then the plate behind shows.
            model = shown.backdropUrl ?: shown.posterUrl.takeIf { extras != null },
            contentDescription = shown.title,
            // A poster is portrait, so cropped to the wide slot it is a fragment; with no backdrop it is shown whole.
            contentScale = if (shown.backdropUrl != null) ContentScale.Crop else ContentScale.Fit,
            modifier = Modifier.fillMaxSize(),
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(SCRIM_START to Color.Transparent, 1f to Color.Black.copy(alpha = SCRIM_ALPHA))),
        )
        val barRoom = dimensionResource(DesR.dimen.card_progress_height) + dimensionResource(TvR.dimen.tv_expanding_progress_inset)
        val inset = Modifier
            .align(Alignment.BottomStart)
            .padding(dimensionResource(TvR.dimen.tv_overscan_vertical) / 2)
            // Over a progress bar the name sits just above it rather than on it.
            .then(if (shown.progress != null) Modifier.padding(bottom = barRoom) else Modifier)
        val logo = extras?.logoUrl
        when {
            logo != null -> AsyncImage(
                model = logo,
                contentDescription = shown.title,
                contentScale = ContentScale.Fit,
                alignment = Alignment.BottomStart,
                modifier = inset.size(width * LOGO_MAX_WIDTH, height * LOGO_MAX_HEIGHT),
            )
            extras == null -> Unit
            else -> Text(
                text = shown.title,
                style = MaterialTheme.typography.headlineSmall,
                color = BingeTheme.colors.onScrim,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = inset,
            )
        }
    }
}

/**
 * What sits under the slot: the meta line held to the slot's width, then a synopsis that is always three lines tall. A card with a role,
 * or any card of a row of credits ([roles]), shows the role line in the synopsis's place: the open card is as tall for a role as for a
 * blank one, and the synopsis is not drawn or read.
 */
@Composable
internal fun TvExpandingDetails(
    item: TvHubItem,
    certification: String?,
    metaWidth: Dp,
    roles: Boolean = false,
) {
    Column(
        modifier = Modifier
            .padding(start = tvContentGutterStart())
            .width(dimensionResource(TvR.dimen.tv_expanding_row_details_width)),
        verticalArrangement = Arrangement.spacedBy(dimensionResource(DesR.dimen.padding_s)),
    ) {
        TvExpandingMeta(
            genres = item.genres,
            // A series card that opens one episode names it where a title's year would be.
            trailingFacts = listOfNotNull(item.year, item.runtimeMinutes?.let { formatRuntime(it) }),
            rating = item.rating,
            certification = certification,
            modifier = Modifier.width(metaWidth),
            failure = item.failure,
        )
        // A blank role, and a title with none on a row of credits ([roles]), hold the line empty.
        val role = item.role ?: "".takeIf { roles }
        if (role == null) {
            TvExpandingSynopsis(item)
        } else {
            Text(
                text = role,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                minLines = 1,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

/** The synopsis held to three lines whatever the text, so a short one does not pull the rows below up. */
@Composable
private fun TvExpandingSynopsis(item: TvHubItem) {
    Text(
        text = item.overview.orEmpty(),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        minLines = SYNOPSIS_LINES,
        maxLines = SYNOPSIS_LINES,
        overflow = TextOverflow.Ellipsis,
    )
}

/** A poster of a row whose titles have not arrived, the footprint [TvExpandingPoster] draws. */
@Composable
internal fun TvExpandingPosterPlate(
    width: Dp,
    height: Dp,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier
            .size(width, height)
            .clip(MaterialTheme.shapes.medium)
            .background(MaterialTheme.colorScheme.surfaceVariant),
    )
}

/**
 * What [TvExpandingDetails] reserves under the slot before there is a title: the meta line and the synopsis's three lines. On a row of
 * credits ([roles]) the three lines are one, a short bar for the role, so the plate is the height the open details are.
 */
@Composable
internal fun TvExpandingDetailsPlate(metaWidth: Dp, roles: Boolean = false) {
    Column(
        modifier = Modifier
            .padding(start = tvContentGutterStart())
            .width(dimensionResource(TvR.dimen.tv_expanding_row_details_width)),
        verticalArrangement = Arrangement.spacedBy(dimensionResource(DesR.dimen.padding_s)),
    ) {
        TvSkeletonMetaLine(PLATE_META_FRACTION, Modifier.width(metaWidth))
        if (roles) {
            TvSkeletonParagraph(MaterialTheme.typography.bodyMedium, 1, PLATE_ROLE_FRACTION)
        } else {
            TvSkeletonParagraph(MaterialTheme.typography.bodyMedium, SYNOPSIS_LINES, PLATE_LAST_LINE_FRACTION)
        }
    }
}

/**
 * A row whose titles are still loading: its heading over placeholder posters (or tiles, for a row of [tiles]) at the row's resting height, holding its place.
 * A blank [title] is a row that has no name yet, drawn as the heading plate the skeleton uses at [rowIndex].
 */
@Composable
internal fun TvExpandingPendingRow(
    title: String,
    rowIndex: Int = 0,
    tiles: Boolean = false,
) {
    Column(verticalArrangement = Arrangement.spacedBy(dimensionResource(TvR.dimen.tv_media_row_header_gap))) {
        if (title.isBlank()) {
            RowHeadingPlate(MaterialTheme.typography.titleLarge, rowIndex)
        } else {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier
                    .padding(start = tvContentGutterStart(), end = dimensionResource(TvR.dimen.tv_overscan_horizontal))
                    .tvLayoutAnchor(TvExpandingAnchors.heading(rowIndex)),
            )
        }
        TvExpandingPosterStrip(tiles = tiles)
    }
}
