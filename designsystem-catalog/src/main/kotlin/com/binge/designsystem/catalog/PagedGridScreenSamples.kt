@file:OnePerScreen(fullScreen = true)
@file:SelfDescribing

package com.binge.designsystem.catalog

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FilterAltOff
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Tv
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.binge.designsystem.ErrorKind
import com.binge.designsystem.component.BingeMessageDialog
import com.binge.designsystem.component.MediaCardStatus
import com.binge.designsystem.preview.ScreenshotTheme
import com.binge.designsystem.template.FastScrollbarOptions
import com.binge.designsystem.template.GridChipRow
import com.binge.designsystem.template.GridChoiceChip
import com.binge.designsystem.template.GridFilterBar
import com.binge.designsystem.template.GridFilterChip
import com.binge.designsystem.template.GridItem
import com.binge.designsystem.template.PagedGridCallbacks
import com.binge.designsystem.template.PagedGridScreen
import com.binge.designsystem.template.PagedGridState
import com.binge.designsystem.template.ScreenAction
import com.binge.designsystem.template.ScreenBar
import com.binge.designsystem.theme.BingeSentiment
import kotlinx.coroutines.delay

private const val SAMPLE_ITEMS = 18
private const val PAGE_ITEMS = 12
private const val LOADED_BEFORE_PLACEHOLDERS = 2

/** Past the last cell, so the grid clamps to its end and a frame that starts there shows the footer. */
private const val SCROLLED_TO_END = 100
private const val LOAD_MILLIS = 900L

private val SampleTitles =
    listOf("Arrival", "Past Lives", "The Dark Knight", "Heat", "Paddington 2", "Drive", "Aliens", "Her", "Tár")

private fun sampleItems(count: Int = SAMPLE_ITEMS, from: Int = 0): List<GridItem> =
    List(count) { i ->
        val n = from + i
        GridItem(
            key = "movie-$n",
            posterUrl = null,
            title = SampleTitles[n % SampleTitles.size],
            rating = if (n % 4 == 3) null else 6f + (n % 4),
            status = if (n % 3 == 0) MediaCardStatus("Available", BingeSentiment.Positive) else null,
            favourite = n % 5 == 1,
            progress = if (n % 6 == 2) 0.4f else null,
            subtitle = if (n % 2 == 0) (1990 + n).toString() else null,
            watched = n % 4 == 3,
            unwatchedCount = if (n % 3 == 1) 1 + n % 5 else null,
        )
    }

private val SampleChips = listOf(GridFilterChip("genre", "Drama"), GridFilterChip("year", "2020s"))

private fun sampleBar(chips: List<GridFilterChip> = SampleChips) =
    GridFilterBar(
        activeCount = chips.size,
        pillLabel = "Filters",
        pillDescription = "Filters, ${chips.size} applied",
        chips = chips,
    )

private val KindChips =
    listOf(
        GridChoiceChip("all", "All", Icons.Filled.Favorite),
        GridChoiceChip("movies", "Movies", Icons.Filled.Movie),
        GridChoiceChip("shows", "Shows", Icons.Filled.Tv),
        GridChoiceChip("episodes", "Episodes", Icons.Filled.PlayCircle),
    )

@Composable
private fun SampleGrid(
    state: PagedGridState,
    modifier: Modifier = Modifier,
    withFilters: Boolean = true,
    onBack: (() -> Unit)? = LocalDemoBack.current,
    firstVisibleIndex: Int = 0,
    bar: ScreenBar = ScreenBar.Large,
    subtitle: String? = "Popular movies, by rating",
    withKinds: Boolean = false,
) {
    var chips by remember { mutableStateOf(SampleChips) }
    var kind by remember { mutableStateOf("all") }
    var info by remember { mutableStateOf<String?>(null) }
    ScreenshotTheme(modifier = Modifier.fillMaxSize()) {
        PagedGridScreen(
            title = "Discover",
            subtitle = subtitle,
            state = state,
            bar = bar,
            modifier = modifier,
            filterBar = if (withFilters) sampleBar(chips) else null,
            chipRow = if (withKinds) GridChipRow(KindChips, selectedKey = kind) else null,
            firstVisibleIndex = firstVisibleIndex,
            callbacks =
                PagedGridCallbacks(
                    onOpenItem = { info = it },
                    onLoadMore = {},
                    onRetry = {},
                    onClearChip = { key -> chips = chips.filterNot { it.key == key } },
                    onBack = onBack,
                    onSelectChip = { kind = it },
                ),
            filterSheet = { dismiss ->
                BingeMessageDialog(title = "Filters", message = "The app's own filter sheet goes here.", onDismiss = dismiss)
            },
        )
        info?.let { BingeMessageDialog(title = "Opened", message = it, onDismiss = { info = null }) }
    }
}

/** Posters in a grid under the large bar: the filter pill with two filters in force, each a chip that clears when tapped. */
@Composable
fun PagedGridReadySample() = SampleGrid(PagedGridState.Ready(sampleItems(), hasMore = true))

/** Rows from a paging source: the first two cells are loaded and the rest are plates until their page lands, so the grid does not reflow. */
@Composable
fun PagedGridPlaceholdersSample() {
    val loaded = sampleItems()
    val loadedCount = LOADED_BEFORE_PLACEHOLDERS
    SampleGrid(
        PagedGridState.Ready(count = loaded.size, loadedAt = { index -> loaded[index].takeIf { index < loadedCount } }, hasMore = true),
    )
}

/** The first page on its way: plates at the grid's column count, with the bar, pill and chips already in place. */
@Composable
fun PagedGridLoadingSample() = SampleGrid(PagedGridState.Loading)

/** The next page loading: the list scrolled to its end, with a spinner under the last row. */
@Composable
fun PagedGridAppendingSample() =
    SampleGrid(PagedGridState.Ready(sampleItems(), hasMore = true, appending = true), firstVisibleIndex = SCROLLED_TO_END)

/** The next page failed: the list scrolled to its end, where the footer is a Retry button. */
@Composable
fun PagedGridAppendFailedSample() =
    SampleGrid(PagedGridState.Ready(sampleItems(), hasMore = true, appendFailed = true), firstVisibleIndex = SCROLLED_TO_END)

/** A new query failed while the earlier results are still on screen: a line above the rows with Try again in place, and the rows kept. */
@Composable
fun PagedGridStaleSample() = SampleGrid(PagedGridState.Ready(sampleItems(), hasMore = false, stale = true))

/** Nothing matched the filters: an empty plate with its own icon and an action. */
@Composable
fun PagedGridEmptySample() =
    SampleGrid(
        PagedGridState.Empty(
            title = "No matches",
            message = "Nothing fits these filters.",
            icon = Icons.Filled.FilterAltOff,
            action = ScreenAction("Clear filters", onClick = {}),
        ),
    )

/** The load failed: the default failure plate with Try again, under the same bar. */
@Composable
fun PagedGridFailedSample() = SampleGrid(PagedGridState.Failed(ErrorKind.Network))

/** A permanent row of kind chips under the bar, with no filter pill: one chip is selected and tapping another moves the selection. */
@Composable
fun PagedGridChipRowSample() = SampleGrid(PagedGridState.Ready(sampleItems(), hasMore = true), withFilters = false, withKinds = true)

/** The chip row while the first page loads: the row is already in place, so the plates sit exactly where the posters will. */
@Composable
fun PagedGridChipRowLoadingSample() = SampleGrid(PagedGridState.Loading, withFilters = false, withKinds = true)

/** The chip row and the filter pill together: the selectable row first, then the filters in force as quick-clear chips under it. */
@Composable
fun PagedGridChipRowWithFiltersSample() = SampleGrid(PagedGridState.Ready(sampleItems(), hasMore = true), withKinds = true)

/** A grid with no filters and no back control, as a tab root: no pill, no bar action, and no chip row. */
@Composable
fun PagedGridPlainSample() = SampleGrid(PagedGridState.Ready(sampleItems(), hasMore = false), withFilters = false, onBack = null)

/**
 * The grid live: it pages in more as it nears the end, pulls to refresh, and clears a chip. The pill opens a stand-in sheet. Posters open
 * a message. Scroll and a fast scrollbar appears at the end edge; hold its thumb and drag, and a bubble names the item you are over.
 */
@Composable
fun PagedGridDemo() {
    var items by remember { mutableStateOf(sampleItems(PAGE_ITEMS)) }
    var appending by remember { mutableStateOf(false) }
    var refreshing by remember { mutableStateOf(false) }
    var chips by remember { mutableStateOf(SampleChips) }
    var opened by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(appending) {
        if (appending) {
            delay(LOAD_MILLIS)
            items = items + sampleItems(PAGE_ITEMS, items.size)
            appending = false
        }
    }
    LaunchedEffect(refreshing) {
        if (refreshing) {
            delay(LOAD_MILLIS)
            items = sampleItems(PAGE_ITEMS)
            refreshing = false
        }
    }
    ScreenshotTheme(modifier = Modifier.fillMaxSize()) {
        PagedGridScreen(
            title = "Discover",
            subtitle = "Popular movies, by rating",
            state = PagedGridState.Ready(items, hasMore = items.size < PAGE_ITEMS * 4, appending = appending),
            filterBar = sampleBar(chips),
            refreshing = refreshing,
            callbacks =
                PagedGridCallbacks(
                    onOpenItem = { opened = it },
                    onLoadMore = { appending = true },
                    onRetry = {},
                    onClearChip = { key -> chips = chips.filterNot { it.key == key } },
                    onBack = LocalDemoBack.current,
                    onRefresh = { refreshing = true },
                ),
            filterSheet = { dismiss ->
                BingeMessageDialog(title = "Filters", message = "The app's own filter sheet goes here.", onDismiss = dismiss)
            },
            fastScrollbar = FastScrollbarOptions(bubbleText = { index -> "Item ${index + 1}" }),
        )
        opened?.let { BingeMessageDialog(title = "Opened", message = it, onDismiss = { opened = null }) }
    }
}

/** Posters under the small bar, for a screen with no subtitle: the filter action sits in the bar, where the large bar would have its pill. */
@Composable
fun PagedGridSmallBarSample() = SampleGrid(PagedGridState.Ready(sampleItems(), hasMore = true), bar = ScreenBar.Small, subtitle = null)

/** The small bar over a grid that is part way down. The bar hides as the grid is dragged, which a frame does not show. */
@Composable
fun PagedGridSmallBarScrolledSample() =
    SampleGrid(
        PagedGridState.Ready(sampleItems(), hasMore = true),
        firstVisibleIndex = SMALL_BAR_SCROLLED_TO,
        bar = ScreenBar.Small,
        subtitle = null,
    )

private const val SMALL_BAR_SCROLLED_TO = 12
