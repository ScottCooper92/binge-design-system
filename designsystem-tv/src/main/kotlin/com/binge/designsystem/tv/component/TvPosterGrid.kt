package com.binge.designsystem.tv.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.FocusManager
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import coil3.compose.SubcomposeAsyncImage
import com.binge.designsystem.CARD_ASPECT_RATIO
import com.binge.designsystem.theme.BingeShapes
import com.binge.designsystem.tv.focus.TvStableFocusScroll
import com.binge.designsystem.tv.focus.tryRequestFocus
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import com.binge.designsystem.R as DesR
import com.binge.designsystem.tv.R as TvR

/** Posters across the poster grid. */
const val TV_POSTER_GRID_COLUMNS = 4

/** The footprint a [TvPosterCell] is drawn in: [Poster] is the card's 2:3, [Square] suits art that is not a poster, such as a logo. */
enum class TvPosterShape(
    internal val aspect: Float,
) {
    Poster(CARD_ASPECT_RATIO),
    Square(1f),
}

/**
 * One poster of a [TvPosterGrid]: its art, the name that stands in for it when there is none, and what OK does.
 *
 * A [subtitle] adds a caption under the art, the [title] and then the subtitle, each on one line; null leaves the cell as
 * the art alone. [shape] gives the art its footprint.
 *
 * The marks are for a grid of titles the viewer has a relationship with, and each draws nothing by default: [watched] a tick,
 * [unwatchedCount] a count badge for a show with episodes left (zero or less draws none; a [watched] cell shows the tick instead), [favourite] a heart, and [progress]
 * a bar along the foot for how far through it they are, a fraction from 0 to 1 (null draws none).
 * A [rating] draws as a small badge in the bottom start corner, above the [progress] bar when there is one (null or zero draws none), and a screen reader
 * hears it on the card's name, after the [subtitle].
 */
class TvPosterCell(
    val imageUrl: String?,
    val title: String,
    val onClick: () -> Unit,
    val watched: Boolean = false,
    val unwatchedCount: Int = 0,
    val favourite: Boolean = false,
    val progress: Float? = null,
    val subtitle: String? = null,
    val shape: TvPosterShape = TvPosterShape.Poster,
    val rating: Float? = null,
)

/**
 * A grid of posters: [count] cells in [TV_POSTER_GRID_COLUMNS] columns, or a fixed block of plates (whatever [count] is) while
 * [loading]. Cells are read through [posterAt] by index; a null poster draws as a plate. [keyOf]
 * is each cell's key (default: its index). [entryIndex] is the cell that takes [entry]; [listKey] resets the scroll.
 * With [stablePlates] a plate takes focus (ring, OK does nothing) and a cell keeps its node as its poster arrives, so a grid
 * that loads in place keeps focus where it was, even if the results end before the focused plate; plates and posters are then positional, never keyed by [keyOf].
 * [headings] puts a full-width heading above the cell at each key (a cell index): the run that follows it starts in column 0, and the grid's
 * entry, pin and focus indices stay **cell** indices, mapped to grid items inside. Headings are ignored while [loading]. Empty by default,
 * and a grid with none draws exactly as it always has.
 * [seededIndex] draws that cell's ring before it holds focus, on a skeleton plate too, so focus is visible while a hold in
 * front of the grid has it.
 *
 * This is the bare grid: it owns its scroll state, draws the poster and its focus ring itself, and has a keyed mode a screen
 * that re-orders its results can use. A grid inside the immersive hub's template, whose parent owns the scroll and the focus
 * and whose cell is the caller's own, is `TvImmersiveGridInPlace` instead. Both share the cell-count rule in `TvPlateGrid.kt`.
 *
 * For cells that are not posters, which the caller draws, use [TvCardGrid].
 *
 * @need show a grid of posters, with their art, marks and loading plates, on tv
 * @group tv
 * @replaces a hand-built LazyVerticalGrid of poster cards
 */
@Composable
fun TvPosterGrid(
    count: Int,
    posterAt: (Int) -> TvPosterCell?,
    loading: Boolean,
    entry: FocusRequester,
    entryIndex: Int,
    listKey: Any?,
    onCellFocused: (Int) -> Unit,
    modifier: Modifier = Modifier,
    keyOf: ((Int) -> Any)? = null,
    seededIndex: Int? = null,
    cellModifier: (Int) -> Modifier = { Modifier },
    stablePlates: Boolean = false,
    headings: Map<Int, String> = emptyMap(),
) {
    // Saved, so the grid comes back where it was when the screen is disposed under a page and restored (the retained entry).
    val state = rememberSaveable(listKey, saver = LazyGridState.Saver) { LazyGridState() }
    val scope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current
    val gap = dimensionResource(DesR.dimen.padding_m)
    val cells = if (loading) tvGridPlateCells(TV_POSTER_GRID_COLUMNS) else count
    // The focused cell, for a stable-plate grid: it stays composed (as a plate) when the results end before it.
    var focusedIndex by remember(listKey) { mutableIntStateOf(TV_GRID_NO_CELL) }
    val drawn = if (stablePlates) tvGridCellsDrawn(cells, focusedIndex) else cells
    val entryCell = entryIndex.coerceIn(0, (cells - 1).coerceAtLeast(0))
    val headingsShown = if (loading) emptyMap() else headings
    val layout = remember(headingsShown.keys, drawn) { TvPosterGridItems(headingsShown.keys, drawn) }
    // Every cell is nameable: ↑ is routed by cell on every grid, and ↓ on a grid with headings, whose part-filled rows the search misses.
    val requesters = remember(layout) { List(drawn) { FocusRequester() } }
    TvStableFocusScroll {
        LazyVerticalGrid(
            columns = GridCells.Fixed(TV_POSTER_GRID_COLUMNS),
            state = state,
            // No top padding: the pinned row sits at the grid's top edge, so the rows above it are clipped clean away.
            contentPadding = PaddingValues(
                end = dimensionResource(TvR.dimen.tv_overscan_horizontal),
                bottom = dimensionResource(TvR.dimen.tv_overscan_vertical),
            ),
            horizontalArrangement = Arrangement.spacedBy(gap),
            verticalArrangement = Arrangement.spacedBy(gap),
            modifier = modifier.fillMaxSize(),
        ) {
            val cellKey = cellKeys(stablePlates, loading, keyOf)
            items(
                count = layout.itemCount,
                key = { item ->
                    layout.cellAt(item)?.let { cell -> cellKey?.invoke(cell) ?: cell } ?: "$HEADING_KEY_PREFIX${layout.headingCellAt(item)}"
                },
                span = { item -> if (layout.isHeading(item)) GridItemSpan(maxLineSpan) else GridItemSpan(1) },
            ) { item ->
                val index = layout.cellAt(item)
                if (index == null) {
                    TvPosterGridHeading(headingsShown.getValue(layout.headingCellAt(item)))
                    return@items
                }
                val poster = if (loading || index >= count) null else posterAt(index)
                TvPosterGridCell(
                    poster = poster,
                    initiallyFocused = index == seededIndex,
                    focusablePlate = stablePlates,
                    onBlurred = { if (focusedIndex == index) focusedIndex = TV_GRID_NO_CELL },
                    onFocused = {
                        focusedIndex = index
                        if (reportsFocus(poster != null, stablePlates)) onCellFocused(index)
                        scope.launch { state.animateScrollToItem(layout.pinItem(index)) }
                    },
                    modifier = cellModifier(index)
                        .then(entryModifier(entry, index == entryCell && (stablePlates || !loading)))
                        .then(verticalRouting(layout, requesters, index, headingsShown.isNotEmpty()))
                        .then(
                            upRouting(layout, requesters, index, state, scope, stablePlates, focusManager) {
                                it < count &&
                                    !loading &&
                                    posterAt(it) != null
                            },
                        ),
                )
            }
        }
    }
}

/** Routes ↓ from [index] to the last cell of a part-filled row it would otherwise miss; nothing for a grid without headings. */
private fun verticalRouting(
    layout: TvPosterGridItems,
    requesters: List<FocusRequester>,
    index: Int,
    hasHeadings: Boolean,
): Modifier {
    val down = if (hasHeadings) layout.verticalTarget(index, 1) else null
    return Modifier.focusRequester(requesters[index]).focusProperties {
        down?.let { this.down = requesters[it] }
    }
}

/**
 * ↑ from [index] goes to the cell one row above in the same column. The grid pins the focused row to its top edge, so the row above is
 * never composed, and the grid's own search would step back one item in index order (the last cell of that row) and keep the wrong column.
 * So the row is scrolled in first, and focus follows once the target is composed. Nothing on the first row: ↑ leaves the grid as usual.
 * A target that cannot take focus (a plate on a grid without stable plates, per [targetHoldsFocus]) is left to the grid's own search, as is a
 * request that fails. The scroll snaps because focus must wait for the row to be composed.
 */
private fun upRouting(
    layout: TvPosterGridItems,
    requesters: List<FocusRequester>,
    index: Int,
    state: LazyGridState,
    scope: CoroutineScope,
    stablePlates: Boolean,
    focusManager: FocusManager,
    targetHoldsFocus: (Int) -> Boolean,
): Modifier =
    Modifier.onPreviewKeyEvent { event ->
        if (event.key != Key.DirectionUp) return@onPreviewKeyEvent false
        val target = layout.upTarget(index) ?: return@onPreviewKeyEvent false
        if (!stablePlates && !targetHoldsFocus(target)) return@onPreviewKeyEvent false
        // A key-down moves focus; the key-up of the same press is swallowed with it so nothing else acts on half a press.
        if (event.type == KeyEventType.KeyDown) {
            scope.launch {
                state.scrollToItem(layout.pinItem(target))
                val item = layout.itemOfCell(target)
                snapshotFlow { state.layoutInfo.visibleItemsInfo.any { it.index == item } }.first { it }
                if (!requesters[target].tryRequestFocus()) focusManager.moveFocus(FocusDirection.Up)
            }
        }
        true
    }

/** The reserved key prefix of a heading item: an app's cell keys are its own and must not collide with it. */
private const val HEADING_KEY_PREFIX = "binge:tv-poster-grid-heading:"

/** A section heading over a run of cells: one line, full width, not a focus stop. */
@Composable
private fun TvPosterGridHeading(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.fillMaxWidth().semantics { heading() },
    )
}

/** Keyed cells keep their node across a refresh; plates and the stable-plate grid are positional, so a poster arriving is the same node. */
private fun cellKeys(
    stablePlates: Boolean,
    loading: Boolean,
    keyOf: ((Int) -> Any)?,
): ((Int) -> Any)? = keyOf.takeUnless { stablePlates || loading }

/** A plate without a poster is not a result: it reports focus only on a stable-plate-less grid. */
private fun reportsFocus(hasPoster: Boolean, stablePlates: Boolean): Boolean = hasPoster || !stablePlates

private fun entryModifier(entry: FocusRequester, isEntry: Boolean): Modifier = if (isEntry) Modifier.focusRequester(entry) else Modifier

/**
 * One poster's footprint, drawn by a resolved cell and by its loading plate alike, so the two cannot drift apart. A
 * resolved cell passes its art as [content] and its focus handling as [interaction]; the plate passes neither.
 */
@Composable
internal fun TvPosterPlate(
    modifier: Modifier = Modifier,
    interaction: Modifier = Modifier,
    aspect: Float = CARD_ASPECT_RATIO,
    content: @Composable BoxScope.() -> Unit = {},
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(aspect)
            .clip(BingeShapes.MediaCard)
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .then(interaction),
        content = content,
    )
}

@Composable
private fun TvPosterGridCell(
    poster: TvPosterCell?,
    initiallyFocused: Boolean,
    focusablePlate: Boolean,
    onFocused: () -> Unit,
    onBlurred: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (poster == null && !focusablePlate) {
        // A skeleton takes no focus itself, but may stand in front of a node that has it, so it can draw the ring.
        TvPosterPlate(modifier = modifier) { if (initiallyFocused) PosterFocusRing() }
        return
    }
    // One node chain for the plate and the poster, so focus on a plate stays on it when the poster arrives.
    var focused by remember { mutableStateOf(initiallyFocused) }
    // Focus does not change when the poster arrives in the cell it is on, so the cell is reported once it has one.
    val hasPoster = poster != null
    val reportFocused by rememberUpdatedState(onFocused)
    LaunchedEffect(hasPoster) { if (focusablePlate && focused && hasPoster) reportFocused() }
    // The caption sits beside the plate in a column that is always there, so a plate keeps its node (and focus) when a poster arrives.
    Column {
        // The card is the one poster; the grid keeps the caption, the marks and a ring inside the art (the top row sits at the clip edge).
        TvPosterCard(
            title = poster.cardName(),
            posterUrl = null,
            isFocused = focused,
            onFocusChanged = {
                focused = it
                if (it) onFocused() else onBlurred()
            },
            enabled = true,
            onClick = { poster?.onClick?.invoke() },
            modifier = modifier.fillMaxWidth(),
            aspect = poster?.shape?.aspect ?: CARD_ASPECT_RATIO,
            ringInside = true,
            badge = poster?.let { { TvPosterMarks(it) } },
            art = poster?.let { { PosterArt(it) } },
        )
        poster?.subtitle?.let { TvPosterCaption(title = poster.title, subtitle = it) }
    }
}

/**
 * A captioned poster is named on the card itself, title then subtitle, because the visible caption is hidden from a screen reader
 * so it is not heard twice. A poster without a caption is named by its image, or by its title when it has no art. A plate has no name.
 */
@Composable
private fun TvPosterCell?.cardName(): String {
    if (this == null) return ""
    val rated = tvRatingValue(rating)?.let { stringResource(DesR.string.cd_rating_out_of_ten, it) }
    return listOfNotNull(title, subtitle, rated).joinToString(", ")
}

private const val NO_ART_TITLE_LINES = 4

/** A resolved cell's art: the image, or the name standing in for it when there is none (a caption already names it). */
@Composable
private fun PosterArt(poster: TvPosterCell) {
    SubcomposeAsyncImage(
        model = poster.imageUrl,
        contentDescription = null,
        contentScale = ContentScale.Crop,
        modifier = Modifier.fillMaxSize(),
        loading = { Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surfaceVariant)) },
        error = {
            Box(Modifier.fillMaxSize().padding(dimensionResource(DesR.dimen.padding_s)), contentAlignment = Alignment.Center) {
                if (poster.subtitle == null) {
                    Text(
                        text = poster.title,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center,
                        maxLines = NO_ART_TITLE_LINES,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        },
    )
}

/** The caption under a poster: its title, then the [subtitle] in the quieter colour, each held to one line. Its words are on the poster's own description. */
@Composable
private fun TvPosterCaption(title: String, subtitle: String) {
    Column(Modifier.clearAndSetSemantics {}.padding(top = dimensionResource(DesR.dimen.padding_s))) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/** A white ring over the art, as the hub's rows draw it, not the yellow indicator. */
@Composable
internal fun PosterFocusRing() {
    Box(Modifier.fillMaxSize().posterFocusRing())
}

/** The poster ring as a modifier, for a node that cannot hold it as content. */
@Composable
internal fun Modifier.posterFocusRing(): Modifier =
    border(dimensionResource(TvR.dimen.tv_focus_ring_width), MaterialTheme.colorScheme.onSurface, BingeShapes.MediaCard)
