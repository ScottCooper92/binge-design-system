package com.binge.designsystem.template

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import com.binge.designsystem.ErrorKind
import com.binge.designsystem.R
import com.binge.designsystem.component.BingeFilterChipRow
import com.binge.designsystem.component.BingePullToRefresh
import com.binge.designsystem.component.CollapsedFilterAction
import com.binge.designsystem.component.DiscoverQuickClearChip
import com.binge.designsystem.component.FilterChipItem
import com.binge.designsystem.component.FilterPill
import com.binge.designsystem.component.MediaCard
import com.binge.designsystem.component.MediaCardSkeleton
import com.binge.designsystem.component.MediaCardStatus
import com.binge.designsystem.component.QuickClearTone
import com.binge.designsystem.component.ScrollDepthEffect
import com.binge.designsystem.component.ScrollToTopOnTabReselect
import com.binge.designsystem.component.rememberPaneTopBarScrollBehavior
import com.binge.designsystem.layout.LayoutAnchors
import com.binge.designsystem.layout.layoutAnchorIf
import com.binge.designsystem.mediaGridColumns
import com.binge.designsystem.navOverlayPadding
import kotlinx.coroutines.flow.first

/** How many cells from the end the grid asks for the next page. */
const val PAGED_GRID_LOAD_MORE_AHEAD: Int = 6

/** The lazy key of the append footer. An app's own keys are text too, so it carries the reserved `binge:` prefix and cannot collide with them. */
private const val FOOTER_KEY = "binge:paged-grid-footer"
private const val PLACEHOLDER_KEY_PREFIX = "binge:paged-grid-placeholder:"

/** How many rows of plates the loading skeleton draws. */
const val PAGED_GRID_SKELETON_ROWS: Int = 8

/**
 * One poster in a [PagedGridScreen]. [key] is the app's identity for it, text so a lazy grid can save it; a list that mixes kinds (movies and series)
 * encodes the kind in the key, since the screen hands the key back to `onOpenItem` and knows nothing else about the item. [watched] draws a tick and
 * [unwatchedCount] a count badge on the card, as [favourite] draws a heart.
 */
@Immutable
class GridItem(
    val key: String,
    val posterUrl: String?,
    val title: String,
    val rating: Float? = null,
    val status: MediaCardStatus? = null,
    val favourite: Boolean = false,
    val progress: Float? = null,
    val subtitle: String? = null,
    val watched: Boolean = false,
    val unwatchedCount: Int? = null,
)

/** One filter in force, shown as a chip the user can tap to remove. [key] is handed back to `onClearChip`. */
@Immutable
class GridFilterChip(
    val key: String,
    val label: String,
    /** The chip's tone: [QuickClearTone.Exclude] for a filter that leaves titles out. */
    val tone: QuickClearTone = QuickClearTone.Include,
)

/**
 * The filter pill and the chips under it. [activeCount] is the app's own number (it may count a non-default sort
 * that has no chip), so it is never worked out from [chips]. No chips means no chip row. [pillTestTag] is the pill's test tag, for an
 * app whose device tests open the filters by it.
 */
@Immutable
class GridFilterBar(
    val activeCount: Int,
    val pillLabel: String,
    val pillDescription: String,
    val chips: List<GridFilterChip> = emptyList(),
    val pillTestTag: String? = null,
)

/** One option in a [GridChipRow]. [key] is handed back to `onSelectChip`; [icon] is drawn ahead of the label and [count] after it. */
@Immutable
class GridChoiceChip(
    val key: String,
    val label: String,
    val icon: ImageVector? = null,
    val count: Int? = null,
    val contentDescription: String? = null,
)

/**
 * A permanent row of chips under the bar that narrows the grid to one option, such as All, Movies, Shows. [selectedKey] is the [GridChoiceChip.key]
 * drawn selected; a key that matches no chip draws none selected. The row is one scrolling line and never wraps. Unlike [GridFilterBar]'s chips,
 * which exist only while a filter is in force and clear it, these are always there and each one selects.
 */
@Immutable
class GridChipRow(
    val chips: List<GridChoiceChip>,
    val selectedKey: String?,
)

/** What a [PagedGridScreen] draws. */
@Immutable
sealed interface PagedGridState {
    /** The first page is on its way. */
    data object Loading : PagedGridState

    /**
     * Posters. The footer shows while [appending] a page, or when the last page [appendFailed].
     *
     * Built from a list of items, or from a [count] and an accessor for an app whose rows come from a paging source: `itemAt` returns the
     * item at an index, or null where it has not loaded, which draws a skeleton cell so the grid does not reflow as pages land.
     */
    class Ready(
        val count: Int,
        private val loadedAt: (Int) -> GridItem?,
        val hasMore: Boolean,
        val appending: Boolean = false,
        val appendFailed: Boolean = false,
        val stale: Boolean = false,
    ) : PagedGridState {
        constructor(
            items: List<GridItem>,
            hasMore: Boolean,
            appending: Boolean = false,
            appendFailed: Boolean = false,
            stale: Boolean = false,
        ) : this(items.size, { items.getOrNull(it) }, hasMore, appending, appendFailed, stale)

        /** The item at [index], or null where it has not loaded. */
        fun itemAt(index: Int): GridItem? = loadedAt(index)

        /** The loaded items in order, skipping any that have not loaded. */
        val items: List<GridItem> get() = (0 until count).mapNotNull { itemAt(it) }
    }

    /** Nothing to list, said under its [icon] with an optional [action]. [title] null says "Nothing here yet". */
    class Empty(
        val message: String,
        val title: String? = null,
        val icon: ImageVector = Icons.Filled.SearchOff,
        val action: ScreenAction? = null,
    ) : PagedGridState

    /** The load failed. [title] and [message] default to [kind]'s own words; Try again shows only when [retryable], and [secondary] is a second action beside it. */
    class Failed(
        val kind: ErrorKind,
        val title: String? = null,
        val message: String? = null,
        val retryable: Boolean = true,
        val secondary: ScreenAction? = null,
    ) : PagedGridState
}

/**
 * What the screen reports. [onOpenItem] gets the opened [GridItem.key], so a mixed list encodes the kind in the key. [onSelectChip] gets the tapped
 * [GridChoiceChip.key] of the [GridChipRow]. [onBack] null draws no back control; [onRefresh] null draws no pull-to-refresh.
 */
@Immutable
class PagedGridCallbacks(
    val onOpenItem: (key: String) -> Unit,
    val onLoadMore: () -> Unit,
    val onRetry: () -> Unit,
    val onClearChip: (key: String) -> Unit = {},
    val onOpenFilters: () -> Unit = {},
    val onBack: (() -> Unit)? = null,
    val onRefresh: (() -> Unit)? = null,
    val onRetryStale: () -> Unit = onRetry,
    val onSelectChip: (key: String) -> Unit = {},
)

/**
 * Whether the last visible cell is within [ahead] of the end. With nothing laid out yet ([totalCount] 0) it is not: a grid that has not been
 * measured is not near anything, and asking for the next page then would load one before the user has scrolled.
 */
fun isNearEnd(
    lastVisibleIndex: Int,
    totalCount: Int,
    ahead: Int = PAGED_GRID_LOAD_MORE_AHEAD,
): Boolean = totalCount > 0 && lastVisibleIndex >= totalCount - ahead

/** Whether the grid's footer (a spinner, or Retry) is drawn. */
fun showsGridFooter(ready: PagedGridState.Ready): Boolean = ready.appending || ready.appendFailed

/**
 * A paged grid of posters on the large collapsing bar: an optional filter pill that hands over to a bar action as the bar collapses,
 * the filters in force as quick-clear chips in the bar's header, then a skeleton, an empty or failed plate, or the grid, which asks for
 * more near its end and ends in a spinner or Retry. The bar and back control stay put across all four states.
 *
 * Nothing here is an app's type: items are [GridItem]s with a text key, the sheet behind the pill is the [filterSheet] slot, and
 * the app owns its paging, sorting and filter state. [filterBar] null shows neither the pill nor the bar action; pass it in every state,
 * loading and failed included, so the pill and chip row do not appear or vanish as the page changes. [titleTrailing]
 * sits after the pill and is told whether the title row is still interactive; [barActions] is told the same and how far the bar has
 * collapsed (both change at [BAR_HANDOVER_COLLAPSE]). [failedContent] replaces the default failure plate.
 *
 * @param chipRow a permanent, selectable row of chips between the bar and the grid ([GridChipRow]; taps arrive at [PagedGridCallbacks.onSelectChip]). It
 *   is part of the bar's header, so it collapses and scrims with it, and it is drawn in the loading, empty and failed states too, so pass it in every
 *   state. Null, the default, draws none. With a [filterBar] that has chips in force, the two stack: the selectable row first, the quick-clear chips
 *   under it. It is a plain-data input like [filterBar], rather than a slot, so the template owns the one [BingeFilterChipRow] layout every app shares.
 * @param refreshing whether a pull-to-refresh is in flight; used only when [PagedGridCallbacks.onRefresh] is set.
 * @param reselectKey the tab this grid is the root of, as the shell emits it on the reselect signal (compared by equality, so
 *   pass the same value); tapping it again scrolls to the top. Null for a grid with no tab.
 * @param loadingLabel what a screen reader says of the first loading plate; the app words it ("Loading titles").
 * @param firstVisibleIndex scrolls the grid to a cell, for a frame of the grid mid-list. Unused when [gridState] is given. A grid that opens past
 *   its first row, by this or by a [gridState] that starts there, opens with its large bar collapsed, as it is after a scroll.
 * @param gridState the grid's scroll state, for an app that restores the place itself (index and offset, e.g. across a process kill);
 *   null, the default, keeps the grid's own saved state.
 * @param filtersOpen whether the sheet behind the pill is open, for an app that keeps it with the grid's other state, as it does [gridState],
 *   so a second screen on the same grid shows the sheet open or closed as the first left it. The default is the grid's own, saved across a recreate.
 * @param filterSheet the sheet the pill opens, given a dismiss callback; the screen keeps whether it is open in [filtersOpen].
 * @param bar the top bar: the large collapsing one by default, or `Small`, which hides on scroll down and returns on scroll up. A small bar has no room under its
 *   title for the pill, so the bar's filter action is always shown instead, and [titleTrailing] and [subtitle] are not drawn. Use the large bar for a
 *   screen with a subtitle.
 * @param fastScrollbar draws a [com.binge.designsystem.component.BingeFastScrollbar] over the grid, at the end edge and inside the bar's and the
 *   navigation bar's room, with the options' bubble text. Null, the default, draws none.
 * @param staleMessage the line above the rows when [PagedGridState.Ready.stale] says they are the earlier query's because the new one failed, with Try again
 *   ([PagedGridCallbacks.onRetryStale]) beside it; [staleRetrying] shows that retry busy.
 * @param onVisitEnded how far down the grid the visit got, as the index of the deepest cell laid out, once as the screen leaves
 *   composition (see [ScrollDepthEffect]). One visit spans the screen, so a grid that reloads through [PagedGridState.Loading] does not
 *   end it, and a visit that never showed a grid reports null. Null, the default, tracks nothing.
 *
 * @need list posters in a paged grid with filters, load more, empty and failed states
 * @group screens
 * @replaces a hand-built scaffold with a pill, filter chips and a lazy poster grid
 * @sample PagedGridReadySample
 */
@Composable
fun PagedGridScreen(
    title: String,
    state: PagedGridState,
    callbacks: PagedGridCallbacks,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    filterBar: GridFilterBar? = null,
    refreshing: Boolean = false,
    reselectKey: Any? = null,
    firstVisibleIndex: Int = 0,
    gridState: LazyGridState? = null,
    filtersOpen: MutableState<Boolean> = rememberSaveable { mutableStateOf(false) },
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
    moreFailedLabel: String = stringResource(R.string.list_more_failed),
    loadingLabel: String = stringResource(R.string.paged_grid_loading),
    titleTrailing: (@Composable (pillInteractive: Boolean) -> Unit)? = null,
    barActions: @Composable RowScope.(handedOver: Boolean, collapsedFraction: Float) -> Unit = { _, _ -> },
    failedContent: (@Composable (Modifier) -> Unit)? = null,
    filterSheet: (@Composable (onDismiss: () -> Unit) -> Unit)? = null,
    fastScrollbar: FastScrollbarOptions? = null,
    bar: ScreenBar = ScreenBar.Large,
    overlays: @Composable () -> Unit = {},
    onVisitEnded: ((deepestIndex: Int?) -> Unit)? = null,
    staleMessage: String = stringResource(R.string.paged_grid_stale),
    staleRetrying: Boolean = false,
    chipRow: GridChipRow? = null,
) {
    val small = bar == ScreenBar.Small
    // The grid's state lives only while it is Ready; the visit spans the whole screen, so the depth reads whichever grid is up.
    var readyGrid by remember { mutableStateOf<LazyGridState?>(null) }
    if (onVisitEnded != null) {
        ScrollDepthEffect(onVisitEnded) {
            readyGrid
                ?.layoutInfo
                ?.visibleItemsInfo
                ?.lastOrNull()
                ?.index
        }
    }
    // A small bar's scrim ramps with the drag; a grid that is already part way down, as when it is restored, has no drag to ramp it.
    var pastFirstRow by remember { mutableStateOf(state is PagedGridState.Ready && firstVisibleIndex > 0) }
    val paneBehavior = rememberPaneTopBarScrollBehavior()
    // A grid that opens away from the top has had no drag to collapse its large bar, so the bar would open over the posters: start it collapsed.
    val opensPastTop = remember {
        (gridState?.let { it.firstVisibleItemIndex > 0 || it.firstVisibleItemScrollOffset > 0 } ?: false) ||
            firstVisibleIndex > 0
    }
    if (opensPastTop && !small) {
        LaunchedEffect(paneBehavior) {
            val limit = snapshotFlow { paneBehavior.state.heightOffsetLimit }.first { it < 0f }
            paneBehavior.state.heightOffset = limit
        }
    }
    val collapsed = if (small) 1f else paneBehavior.state.collapsedFraction
    val pillInteractive = collapsed < BAR_HANDOVER_COLLAPSE
    val openFilters = {
        filtersOpen.value = true
        callbacks.onOpenFilters()
    }
    BingeScreenScaffold(
        title = title,
        modifier = modifier,
        onBack = callbacks.onBack,
        bar = bar,
        snackbarHostState = snackbarHostState,
        scrollBehavior = paneBehavior.takeUnless { small },
        scrimFloor = if (small && pastFirstRow) 1f else 0f,
        subtitle = subtitle,
        titleTrailing =
            if (!small && (filterBar != null || titleTrailing != null)) {
                {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_s)),
                    ) {
                        if (filterBar != null) {
                            FilterPill(
                                activeCount = filterBar.activeCount,
                                enabled = pillInteractive,
                                onClick = openFilters,
                                label = filterBar.pillLabel,
                                contentDescription = filterBar.pillDescription,
                                modifier = filterBar.pillTestTag?.let { Modifier.testTag(it) } ?: Modifier,
                            )
                        }
                        titleTrailing?.invoke(pillInteractive)
                    }
                }
            } else {
                null
            },
        actions = {
            if (filterBar != null) {
                CollapsedFilterAction(
                    activeCount = filterBar.activeCount,
                    enabled = !pillInteractive,
                    collapsedFraction = collapsed,
                    contentDescription = filterBar.pillDescription,
                    onClick = openFilters,
                )
            }
            barActions(!pillInteractive, collapsed)
        },
        header = gridHeader(chipRow, filterBar?.chips.orEmpty(), callbacks),
    ) { padding ->
        // The bar's height and the navigation bar go inside the grid's own scroll, so posters pass under the one and run down to the
        // window's edge under the other; only the sides stay outside it.
        ScreenBody(padding) { body ->
            val inner =
                navOverlayPadding(
                    PaddingValues(
                        start = dimensionResource(R.dimen.screen_content_inset),
                        top = body.calculateTopPadding() + dimensionResource(R.dimen.padding_s),
                        end = dimensionResource(R.dimen.screen_content_inset),
                        bottom = body.calculateBottomPadding() + dimensionResource(R.dimen.padding_m),
                    ),
                )
            when (state) {
                PagedGridState.Loading -> PagedGridSkeleton(inner, loadingLabel)
                is PagedGridState.Empty ->
                    EmptyScreen(
                        message = state.message,
                        modifier = Modifier.padding(inner),
                        title = state.title ?: stringResource(R.string.empty_screen_title),
                        icon = state.icon,
                        action = state.action,
                    )
                is PagedGridState.Failed ->
                    if (failedContent != null) {
                        failedContent(Modifier.padding(inner))
                    } else {
                        ErrorScreen(
                            kind = state.kind,
                            onRetry = callbacks.onRetry.takeIf { state.retryable },
                            modifier = Modifier.padding(inner),
                            title = state.title,
                            message = state.message,
                            secondary = state.secondary,
                        )
                    }
                is PagedGridState.Ready ->
                    ReadyGrid(
                        state = state,
                        contentPadding = inner,
                        callbacks = callbacks,
                        refreshing = refreshing,
                        indicatorTopInset = body.calculateTopPadding(),
                        reselectKey = reselectKey,
                        firstVisibleIndex = firstVisibleIndex,
                        hoistedGridState = gridState,
                        onPastFirstRow = { pastFirstRow = it },
                        onGridState = { readyGrid = it },
                        moreFailedLabel = moreFailedLabel,
                        staleMessage = staleMessage,
                        staleRetrying = staleRetrying,
                        fastScrollbar = fastScrollbar,
                    )
            }
        }
    }
    if (filtersOpen.value && filterSheet != null) filterSheet { filtersOpen.value = false }
    overlays()
}

/** The header under the bar: the selectable chip row, then the filters in force. Null when there is neither, so the grid reaches the bar. */
private fun gridHeader(
    chipRow: GridChipRow?,
    activeChips: List<GridFilterChip>,
    callbacks: PagedGridCallbacks,
): (@Composable () -> Unit)? {
    if (chipRow == null && activeChips.isEmpty()) return null
    return {
        Column(Modifier.fillMaxWidth()) {
            if (chipRow != null) SelectableChipRow(chipRow, callbacks.onSelectChip)
            if (activeChips.isNotEmpty()) ActiveFilterChips(activeChips, callbacks.onClearChip)
        }
    }
}

@Composable
private fun SelectableChipRow(row: GridChipRow, onSelect: (String) -> Unit) {
    val items =
        remember(row.chips) {
            row.chips.map { FilterChipItem(label = it.label, count = it.count, icon = it.icon, contentDescription = it.contentDescription) }
        }
    BingeFilterChipRow(
        items = items,
        selectedIndex = row.chips.indexOfFirst { it.key == row.selectedKey },
        onSelect = { index -> row.chips.getOrNull(index)?.let { onSelect(it.key) } },
        modifier = Modifier.fillMaxWidth(),
    )
}

/** The filters in force, each removable, in one scrolling row under the bar. */
@Composable
private fun ActiveFilterChips(chips: List<GridFilterChip>, onClear: (String) -> Unit) {
    LazyRow(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = dimensionResource(R.dimen.screen_content_inset)),
        horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_s)),
    ) {
        items(chips, key = { it.key }) { chip ->
            DiscoverQuickClearChip(label = chip.label, tone = chip.tone, onClick = { onClear(chip.key) })
        }
    }
}

/** The grid's frame, shared by the loaded grid and its skeleton so the columns, gaps and padding are one thing. */
@Composable
private fun GridFrame(
    contentPadding: PaddingValues,
    state: LazyGridState = rememberLazyGridState(),
    content: LazyGridScope.() -> Unit,
) {
    LazyVerticalGrid(
        state = state,
        columns = GridCells.Fixed(mediaGridColumns()),
        modifier = Modifier.fillMaxSize(),
        contentPadding = contentPadding,
        horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.media_grid_gap)),
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.media_grid_gap)),
        content = content,
    )
}

private fun firstCellAnchor(index: Int): Modifier =
    Modifier.layoutAnchorIf(index == 0, LayoutAnchors.section(LayoutAnchors.Collection.FIRST_ITEM))

/** How many plates the skeleton draws at the current width: the grid's columns times [PAGED_GRID_SKELETON_ROWS]. */
@Composable
fun pagedGridSkeletonCells(): Int = mediaGridColumns() * PAGED_GRID_SKELETON_ROWS

@Composable
private fun PagedGridSkeleton(contentPadding: PaddingValues, loading: String) {
    val cells = pagedGridSkeletonCells()
    GridFrame(contentPadding) {
        items(cells) { index ->
            MediaCardSkeleton(firstCellAnchor(index), description = if (index == 0) loading else null)
        }
    }
}

@Composable
private fun ReadyGrid(
    state: PagedGridState.Ready,
    contentPadding: PaddingValues,
    callbacks: PagedGridCallbacks,
    refreshing: Boolean,
    indicatorTopInset: Dp,
    reselectKey: Any?,
    firstVisibleIndex: Int,
    hoistedGridState: LazyGridState?,
    onPastFirstRow: (Boolean) -> Unit,
    onGridState: (LazyGridState?) -> Unit,
    moreFailedLabel: String,
    staleMessage: String,
    staleRetrying: Boolean,
    fastScrollbar: FastScrollbarOptions?,
) {
    val gridState = hoistedGridState ?: rememberLazyGridState(initialFirstVisibleItemIndex = firstVisibleIndex)
    val latestOnPast by rememberUpdatedState(onPastFirstRow)
    LaunchedEffect(gridState) { snapshotFlow { gridState.firstVisibleItemIndex > 0 }.collect { latestOnPast(it) } }
    DisposableEffect(gridState) { onDispose { latestOnPast(false) } }
    val latestOnGridState by rememberUpdatedState(onGridState)
    DisposableEffect(gridState) {
        latestOnGridState(gridState)
        onDispose { latestOnGridState(null) }
    }
    if (reselectKey != null) ScrollToTopOnTabReselect(reselectKey, gridState)
    LoadMoreEffect(
        key = gridState,
        itemCount = state.count,
        hasMore = state.hasMore,
        appending = state.appending,
        appendFailed = state.appendFailed,
        ahead = PAGED_GRID_LOAD_MORE_AHEAD,
        lastVisibleIndex = {
            gridState.layoutInfo.visibleItemsInfo
                .lastOrNull()
                ?.index ?: 0
        },
        totalCount = { gridState.layoutInfo.totalItemsCount },
        onLoadMore = callbacks.onLoadMore,
    )
    val direction = LocalLayoutDirection.current
    val gap = dimensionResource(R.dimen.media_grid_gap)
    // The stale line sits above the grid, not in it, so a grid that turns stale in place shows it at once and every lazy index is a cell.
    val gridPadding = if (state.stale) {
        PaddingValues(
            start = contentPadding.calculateStartPadding(direction),
            top = gap,
            end = contentPadding.calculateEndPadding(direction),
            bottom = contentPadding.calculateBottomPadding(),
        )
    } else {
        contentPadding
    }
    val grid: @Composable () -> Unit = {
        Column(Modifier.fillMaxSize()) {
            if (state.stale) {
                StaleResultsLine(
                    message = staleMessage,
                    retrying = staleRetrying,
                    onRetry = callbacks.onRetryStale,
                    modifier = Modifier.padding(
                        start = contentPadding.calculateStartPadding(direction),
                        top = contentPadding.calculateTopPadding(),
                        end = contentPadding.calculateEndPadding(direction),
                    ),
                )
            }
            Box(Modifier.weight(1f)) {
                FastScrollbarOverlay(fastScrollbar, gridState, gridPadding) {
                    GridFrame(gridPadding, gridState) {
                        items(
                            count = state.count,
                            key = { index -> state.itemAt(index)?.key ?: "$PLACEHOLDER_KEY_PREFIX$index" },
                        ) { index ->
                            val item = state.itemAt(index)
                            if (item == null) {
                                MediaCardSkeleton(firstCellAnchor(index))
                            } else {
                                MediaCard(
                                    posterUrl = item.posterUrl,
                                    title = item.title,
                                    rating = item.rating,
                                    onClick = { callbacks.onOpenItem(item.key) },
                                    modifier = firstCellAnchor(index),
                                    status = item.status,
                                    progress = item.progress,
                                    subtitle = item.subtitle,
                                    favourite = item.favourite,
                                    watched = item.watched,
                                    unwatchedCount = item.unwatchedCount,
                                )
                            }
                        }
                        if (showsGridFooter(state)) {
                            item(key = FOOTER_KEY, span = { GridItemSpan(maxLineSpan) }) {
                                AppendFooter(state.appendFailed, moreFailedLabel, callbacks.onLoadMore)
                            }
                        }
                    }
                }
            }
        }
    }
    val onRefresh = callbacks.onRefresh
    if (onRefresh != null) {
        BingePullToRefresh(isRefreshing = refreshing, onRefresh = onRefresh, indicatorTopInset = indicatorTopInset) { grid() }
    } else {
        grid()
    }
}
