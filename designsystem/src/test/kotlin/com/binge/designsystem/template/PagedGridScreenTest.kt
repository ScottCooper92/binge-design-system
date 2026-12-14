package com.binge.designsystem.template

import androidx.compose.foundation.clickable
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeDown
import androidx.compose.ui.test.swipeUp
import androidx.compose.ui.unit.Density
import com.binge.designsystem.ErrorKind
import com.binge.designsystem.layout.LayoutAnchors
import com.binge.designsystem.testing.TestTheme
import com.binge.designsystem.testing.assertNoTextClipped
import com.binge.designsystem.testing.createTakeDownComposeRule
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

private const val ITEMS = 12

private const val SWIPES = 3
private const val SHORT_DRAG_START = 300f
private const val SHORT_DRAG_END = 700f

/** A first page far longer than the window, so the end of the list is nowhere near the screen. */
private const val LONG = 60

/** Few enough that the grid's end is on screen, so the load-more trigger is already within its look-ahead. */
private const val SHORT = 4

private const val SCROLLED_TO = 8
private const val SCROLLED_OFFSET = 40

private fun items(count: Int = ITEMS) = List(count) { GridItem(key = "k$it", posterUrl = null, title = "Title $it", rating = 7f) }

private val bar =
    GridFilterBar(
        activeCount = 2,
        pillLabel = "Filters",
        pillDescription = "Filters, 2 applied",
        chips = listOf(GridFilterChip("a", "Drama"), GridFilterChip("b", "2020s")),
    )

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = android.app.Application::class, qualifiers = "w412dp-h900dp")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class PagedGridScreenTest {
    @get:Rule
    val rule = createTakeDownComposeRule()

    /** What the screen draws; a second [show] in one test changes it in place, so the same screen is measured in each state. */
    private var shown by mutableStateOf<PagedGridState>(PagedGridState.Loading)
    private var shownChips by mutableStateOf<GridChipRow?>(null)
    private var composed = false

    private fun show(
        state: PagedGridState,
        callbacks: PagedGridCallbacks = PagedGridCallbacks(onOpenItem = {}, onLoadMore = {}, onRetry = {}),
        filterBar: GridFilterBar? = bar,
        fontScale: Float = 1f,
        screenBar: ScreenBar = ScreenBar.Large,
        failedContent: (@androidx.compose.runtime.Composable (androidx.compose.ui.Modifier) -> Unit)? = null,
        chipRow: GridChipRow? = null,
    ) {
        shown = state
        shownChips = chipRow
        if (composed) {
            rule.waitForIdle()
            return
        }
        composed = true
        rule.setContent {
            val density = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(density.density, fontScale = fontScale)) {
                TestTheme {
                    PagedGridScreen(
                        title = "Discover",
                        state = shown,
                        callbacks = callbacks,
                        filterBar = filterBar,
                        bar = screenBar,
                        failedContent = failedContent,
                        chipRow = shownChips,
                    )
                }
            }
        }
        rule.waitForIdle()
    }

    @Test
    fun `the near-end rule fires within the look-ahead and not before`() {
        assertTrue(isNearEnd(lastVisibleIndex = 6, totalCount = 12))
        assertFalse(isNearEnd(lastVisibleIndex = 5, totalCount = 12))
    }

    @Test
    fun `a grid that has not been laid out is not near its end`() {
        assertFalse(isNearEnd(lastVisibleIndex = 0, totalCount = 0))
    }

    @Test
    fun `a full first page with more to come does not ask for the next before a scroll`() {
        var asked = 0
        show(
            PagedGridState.Ready(items(LONG), hasMore = true),
            PagedGridCallbacks(onOpenItem = {}, onLoadMore = { asked++ }, onRetry = {}),
        )
        assertEquals(0, asked)
    }

    @Test
    fun `the footer shows only while appending or after a failed append`() {
        assertFalse(showsGridFooter(PagedGridState.Ready(items(), hasMore = true)))
        assertTrue(showsGridFooter(PagedGridState.Ready(items(), hasMore = true, appending = true)))
        assertTrue(showsGridFooter(PagedGridState.Ready(items(), hasMore = true, appendFailed = true)))
    }

    @Test
    fun `a short list that has more asks for the next page once`() {
        var asked = 0
        show(
            PagedGridState.Ready(items(SHORT), hasMore = true),
            PagedGridCallbacks(onOpenItem = {}, onLoadMore = { asked++ }, onRetry = {}),
        )
        assertEquals(1, asked)
    }

    @Test
    fun `a list with nothing more never asks`() {
        var asked = 0
        show(
            PagedGridState.Ready(items(), hasMore = false),
            PagedGridCallbacks(onOpenItem = {}, onLoadMore = { asked++ }, onRetry = {}),
        )
        assertEquals(0, asked)
    }

    @Test
    fun `a count and accessor state opens the tapped item by its key`() {
        var opened: String? = null
        val loaded = items(SHORT)
        show(
            PagedGridState.Ready(count = loaded.size, loadedAt = { loaded[it] }, hasMore = false),
            PagedGridCallbacks(onOpenItem = { opened = it }, onLoadMore = {}, onRetry = {}),
        )
        rule.onNodeWithText("Title 2").performClick()
        assertEquals("k2", opened)
    }

    @Test
    fun `an item that has not loaded draws a plate and the loaded ones still show`() {
        val loaded = items(SHORT)
        show(PagedGridState.Ready(count = loaded.size, loadedAt = { loaded[it].takeIf { _ -> it < 2 } }, hasMore = false))
        rule.onNodeWithText("Title 1").assertExists()
        rule.onNodeWithText("Title 3").assertDoesNotExist()
    }

    @Test
    fun `a count and accessor state that is short and has more asks for the next page once`() {
        var asked = 0
        val loaded = items(SHORT)
        show(
            PagedGridState.Ready(count = loaded.size, loadedAt = { loaded[it] }, hasMore = true),
            PagedGridCallbacks(onOpenItem = {}, onLoadMore = { asked++ }, onRetry = {}),
        )
        assertEquals(1, asked)
    }

    @Test
    fun `tapping a filter chip hands back its key to clear it`() {
        var cleared: String? = null
        show(
            PagedGridState.Ready(items(), hasMore = false),
            PagedGridCallbacks(onOpenItem = {}, onLoadMore = {}, onRetry = {}, onClearChip = { cleared = it }),
        )
        rule.onNodeWithText("Drama").performClick()
        assertEquals("a", cleared)
    }

    @Test
    fun `the first poster carries the layout anchor`() {
        show(PagedGridState.Ready(items(), hasMore = false))
        rule.onNode(hasTestTag(LayoutAnchors.section(LayoutAnchors.Collection.FIRST_ITEM))).assertIsDisplayed()
    }

    @Test
    fun `the skeleton's first plate carries the same anchor`() {
        show(PagedGridState.Loading)
        rule.onNode(hasTestTag(LayoutAnchors.section(LayoutAnchors.Collection.FIRST_ITEM))).assertIsDisplayed()
    }

    @Test
    fun `a failure that cannot be retried draws no Try again`() {
        show(PagedGridState.Failed(ErrorKind.Network, retryable = false))
        rule.onNodeWithText("Try again").assertDoesNotExist()
        rule.onNodeWithText("Discover").assertIsDisplayed()
    }

    @Test
    fun `a failedContent slot replaces the failure plate`() {
        show(
            PagedGridState.Failed(ErrorKind.Network),
            failedContent = { Text("Custom failure") },
        )
        rule.onNodeWithText("Custom failure").assertIsDisplayed()
        rule.onNodeWithText("Try again").assertDoesNotExist()
    }

    @Test
    fun `no filter bar draws no pill`() {
        show(PagedGridState.Ready(items(), hasMore = false), filterBar = null)
        rule.onNodeWithText("Filters").assertDoesNotExist()
    }

    private fun clipping(fontScale: Float) {
        show(PagedGridState.Ready(items(), hasMore = false), fontScale = fontScale)
        val checked = rule.assertNoTextClipped()
        assertTrue("only $checked text nodes were checked", checked >= 2)
    }

    @Test fun `bar, pill and chips are not clipped at 1_3`() = clipping(1.3f)

    @Test fun `bar, pill and chips are not clipped at 2_0`() = clipping(2.0f)

    @Test
    fun `a failed page draws its secondary action and a tap reports it`() {
        var allowed = 0
        show(PagedGridState.Failed(ErrorKind.Network, secondary = ScreenAction("Allow", { allowed++ })))
        rule.onNodeWithText("Try again").assertExists()
        rule.onNodeWithText("Allow").performClick()
        assertEquals(1, allowed)
    }

    @Test
    fun `a page that added nothing asks again while the grid still has more`() {
        var asked = 0
        var state by mutableStateOf<PagedGridState>(PagedGridState.Ready(items(SHORT), hasMore = true))
        rule.setContent {
            TestTheme {
                PagedGridScreen(
                    title = "Discover",
                    state = state,
                    callbacks = PagedGridCallbacks(onOpenItem = {}, onLoadMore = { asked++ }, onRetry = {}),
                )
            }
        }
        rule.waitForIdle()
        assertEquals(1, asked)
        state = PagedGridState.Ready(items(SHORT), hasMore = true, appending = true)
        rule.waitForIdle()
        assertEquals(1, asked)
        state = PagedGridState.Ready(items(SHORT), hasMore = true)
        rule.waitForIdle()
        assertEquals(2, asked)
    }

    @Test
    fun `an item keyed like the footer still renders beside it`() {
        val odd = GridItem(key = "paged-grid-footer", posterUrl = null, title = "Odd key", rating = 7f)
        show(PagedGridState.Ready(listOf(odd) + items(SHORT), hasMore = true, appending = true))
        rule.onNodeWithText("Odd key").assertIsDisplayed()
    }

    private fun titleTop() = rule.onNodeWithText("Discover").getUnclippedBoundsInRoot().top

    @Test
    fun `the small bar hides as the grid scrolls down and returns as it scrolls up`() {
        show(PagedGridState.Ready(items(LONG), hasMore = true), screenBar = ScreenBar.Small)
        val shown = titleTop()

        repeat(SWIPES) { rule.onRoot().performTouchInput { swipeUp() } }
        rule.waitForIdle()
        assertTrue("scrolling down slides the bar away", titleTop() < shown)

        rule.onRoot().performTouchInput { swipeDown(startY = SHORT_DRAG_START, endY = SHORT_DRAG_END) }
        rule.waitForIdle()
        assertEquals("scrolling up brings the bar back", shown, titleTop())
    }

    @Test
    fun `the small bar shows the filter action in place of the pill, and it opens the filters`() {
        var opened = 0
        show(
            PagedGridState.Ready(items(), hasMore = false),
            PagedGridCallbacks(onOpenItem = {}, onLoadMore = {}, onRetry = {}, onOpenFilters = { opened++ }),
            screenBar = ScreenBar.Small,
        )
        rule.onAllNodesWithContentDescription("Filters, 2 applied").assertCountEquals(1)
        rule
            .onNodeWithContentDescription("Filters, 2 applied")
            .assertIsDisplayed()
            .assertIsEnabled()
            .performClick()
        assertEquals(1, opened)
    }

    @Test
    fun `stale rows draw the line with Try again above them, and Try again asks for the stale retry`() {
        var stale = 0
        var plain = 0
        show(
            PagedGridState.Ready(items(SHORT), hasMore = false, stale = true),
            PagedGridCallbacks(onOpenItem = {}, onLoadMore = {}, onRetry = { plain++ }, onRetryStale = { stale++ }),
        )
        rule.onNodeWithText("Couldn't update these results.").assertIsDisplayed()
        rule.onNodeWithText("Title 0").assertIsDisplayed()
        rule.onNodeWithText("Try again").performClick()
        assertEquals(1, stale)
        assertEquals(0, plain)
    }

    @Test
    fun `the stale retry defaults to the plain retry`() {
        var plain = 0
        show(
            PagedGridState.Ready(items(SHORT), hasMore = false, stale = true),
            PagedGridCallbacks(onOpenItem = {}, onLoadMore = {}, onRetry = { plain++ }),
        )
        rule.onNodeWithText("Try again").performClick()
        assertEquals(1, plain)
    }

    @Test
    fun `rows that are not stale draw no line`() {
        show(PagedGridState.Ready(items(SHORT), hasMore = false))
        rule.onNodeWithText("Couldn't update these results.").assertDoesNotExist()
    }

    @Test
    fun `a grid that turns stale in place shows the line`() {
        var stale by mutableStateOf(false)
        rule.setContent {
            TestTheme {
                PagedGridScreen(
                    title = "Discover",
                    state = PagedGridState.Ready(items(SHORT), hasMore = false, stale = stale),
                    callbacks = PagedGridCallbacks(onOpenItem = {}, onLoadMore = {}, onRetry = {}),
                    filterBar = bar,
                )
            }
        }
        rule.onNodeWithText("Couldn't update these results.").assertDoesNotExist()
        stale = true
        rule.waitForIdle()
        rule.onNodeWithText("Couldn't update these results.").assertIsDisplayed()
    }

    @Test
    fun `a hoisted grid state keeps the offset it was given`() {
        val state = LazyGridState(firstVisibleItemIndex = SCROLLED_TO, firstVisibleItemScrollOffset = SCROLLED_OFFSET)
        rule.setContent {
            TestTheme {
                PagedGridScreen(
                    title = "Discover",
                    state = PagedGridState.Ready(items(LONG), hasMore = false),
                    callbacks = PagedGridCallbacks(onOpenItem = {}, onLoadMore = {}, onRetry = {}),
                    gridState = state,
                )
            }
        }
        rule.waitForIdle()
        assertEquals(SCROLLED_TO, state.firstVisibleItemIndex)
        assertEquals(SCROLLED_OFFSET, state.firstVisibleItemScrollOffset)
    }

    private fun gridWithSheet(filtersOpen: MutableState<Boolean>? = null) {
        rule.setContent {
            TestTheme {
                val sheet: @Composable (() -> Unit) -> Unit = { dismiss ->
                    Text(
                        "SHEET",
                        Modifier.testTag("sheet").clickable(onClick = dismiss),
                    )
                }
                val filterBar = GridFilterBar(1, "Filters", "Filters, 1 applied", pillTestTag = "open-filters")
                val callbacks = PagedGridCallbacks(onOpenItem = {}, onLoadMore = {}, onRetry = {})
                val state = PagedGridState.Ready(items(SHORT), hasMore = false)
                if (filtersOpen == null) {
                    PagedGridScreen("Discover", state, callbacks, filterBar = filterBar, filterSheet = sheet)
                } else {
                    PagedGridScreen("Discover", state, callbacks, filterBar = filterBar, filterSheet = sheet, filtersOpen = filtersOpen)
                }
            }
        }
    }

    @Test
    fun `without a hoisted state the pill opens the sheet and the sheet closes itself`() {
        gridWithSheet()

        rule.onNodeWithTag("sheet").assertDoesNotExist()
        rule.onNodeWithTag("open-filters").performClick()
        rule.onNodeWithTag("sheet").assertIsDisplayed()
        rule.onNodeWithTag("sheet").performClick()
        rule.onNodeWithTag("sheet").assertDoesNotExist()
    }

    @Test
    fun `a hoisted open state shows the sheet and follows its opening and closing`() {
        val open = mutableStateOf(true)
        gridWithSheet(open)

        rule.onNodeWithTag("sheet").assertIsDisplayed()
        rule.onNodeWithTag("sheet").performClick()
        assertEquals("the screen closed it in the state it was given", false, open.value)
        rule.onNodeWithTag("sheet").assertDoesNotExist()
        rule.onNodeWithTag("open-filters").performClick()
        assertEquals("the pill opened it in the state it was given", true, open.value)
    }

    private fun gridAt(state: LazyGridState?) {
        rule.setContent {
            TestTheme {
                PagedGridScreen(
                    title = "Discover",
                    state = PagedGridState.Ready(items(LONG), hasMore = false),
                    callbacks = PagedGridCallbacks(onOpenItem = {}, onLoadMore = {}, onRetry = {}),
                    filterBar = GridFilterBar(1, "Filters", "Filters, 1 applied", pillTestTag = "open-filters"),
                    gridState = state,
                )
            }
        }
        rule.waitForIdle()
    }

    @Test
    fun `a grid that opens at the top has its large bar expanded, so the pill under the title can be used`() {
        gridAt(LazyGridState())

        rule.onNodeWithTag("open-filters", useUnmergedTree = true).assertIsEnabled()
    }

    @Test
    fun `a grid whose state starts past the first row opens with its large bar collapsed`() {
        gridAt(LazyGridState(firstVisibleItemIndex = SCROLLED_TO))

        rule.onNodeWithTag("open-filters", useUnmergedTree = true).assertIsNotEnabled()
    }

    @Test
    fun `the pill carries the tag the filter bar names`() {
        rule.setContent {
            TestTheme {
                PagedGridScreen(
                    title = "Discover",
                    state = PagedGridState.Ready(items(SHORT), hasMore = false),
                    callbacks = PagedGridCallbacks(onOpenItem = {}, onLoadMore = {}, onRetry = {}),
                    filterBar = GridFilterBar(1, "Filters", "Filters, 1 applied", pillTestTag = "open-filters"),
                )
            }
        }
        rule.onNodeWithTag("open-filters").assertHasClickAction()
    }

    private val kinds =
        GridChipRow(
            chips = listOf(GridChoiceChip("all", "All"), GridChoiceChip("movies", "Movies"), GridChoiceChip("shows", "Shows")),
            selectedKey = "movies",
        )

    private fun bounds(text: String) = rule.onNodeWithText(text).getUnclippedBoundsInRoot()

    private fun firstCell() = rule.onNode(hasTestTag(LayoutAnchors.section(LayoutAnchors.Collection.FIRST_ITEM))).getUnclippedBoundsInRoot()

    @Test
    fun `the chip row sits under the bar and the first cell sits under the chip row`() {
        show(PagedGridState.Ready(items(), hasMore = false), filterBar = null, chipRow = kinds)
        val all = bounds("All")
        val shows = bounds("Shows")
        assertTrue("the chips are under the title", all.top >= bounds("Discover").bottom)
        assertTrue("the chips are one line", all.top == shows.top && all.bottom == shows.bottom)
        assertTrue("the chips read left to right", all.right <= bounds("Movies").left && bounds("Movies").right <= shows.left)
        assertTrue("the first cell starts below the chips", firstCell().top >= all.bottom)
    }

    @Test
    fun `tapping a chip hands back its key`() {
        var selected: String? = null
        show(
            PagedGridState.Ready(items(), hasMore = false),
            PagedGridCallbacks(onOpenItem = {}, onLoadMore = {}, onRetry = {}, onSelectChip = { selected = it }),
            chipRow = kinds,
        )
        rule.onNodeWithText("Shows").performClick()
        assertEquals("shows", selected)
    }

    @Test
    fun `the selected chip is drawn selected and the others are not`() {
        show(PagedGridState.Ready(items(), hasMore = false), chipRow = kinds)
        rule.onNodeWithText("Movies").assertIsSelected()
        rule.onNodeWithText("All").assertIsNotSelected()
        rule.onNodeWithText("Shows").assertIsNotSelected()
    }

    @Test
    fun `a selected key that matches no chip selects none`() {
        show(PagedGridState.Ready(items(), hasMore = false), chipRow = GridChipRow(kinds.chips, selectedKey = null))
        kinds.chips.forEach { rule.onNodeWithText(it.label).assertIsNotSelected() }
    }

    private fun skeletonMatchesGrid(fontScale: Float) {
        show(PagedGridState.Ready(items(), hasMore = false), filterBar = null, fontScale = fontScale, chipRow = kinds)
        val readyChips = bounds("All")
        val readyCell = firstCell()
        show(PagedGridState.Loading, filterBar = null, fontScale = fontScale, chipRow = kinds)
        assertEquals("the chips do not move between ready and loading", readyChips, bounds("All"))
        assertEquals("the first plate sits where the first poster does", readyCell.top, firstCell().top)
    }

    @Test fun `the skeleton reserves the chip row's geometry at 1x font`() = skeletonMatchesGrid(1f)

    @Test fun `the skeleton reserves the chip row's geometry at 2x font`() = skeletonMatchesGrid(2f)

    @Test
    fun `empty and failed states keep the chip row where the grid has it`() {
        show(PagedGridState.Ready(items(), hasMore = false), filterBar = null, chipRow = kinds)
        val ready = bounds("All")
        show(PagedGridState.Empty("Nothing here"), filterBar = null, chipRow = kinds)
        assertEquals(ready, bounds("All"))
        show(PagedGridState.Failed(ErrorKind.Network), filterBar = null, chipRow = kinds)
        assertEquals(ready, bounds("All"))
    }

    @Test
    fun `no chip row leaves the grid where it was`() {
        show(PagedGridState.Ready(items(), hasMore = false), filterBar = null)
        val without = firstCell().top
        show(PagedGridState.Ready(items(), hasMore = false), filterBar = null, chipRow = kinds)
        assertTrue("the chip row pushes the first cell down", firstCell().top > without)
        rule.onNodeWithText("All").assertIsDisplayed()
    }

    @Test
    fun `the chip row and the filters in force stack, the chip row first, and both answer taps`() {
        var selected: String? = null
        var cleared: String? = null
        show(
            PagedGridState.Ready(items(), hasMore = false),
            PagedGridCallbacks(
                onOpenItem = {},
                onLoadMore = {},
                onRetry = {},
                onClearChip = { cleared = it },
                onSelectChip = { selected = it },
            ),
            chipRow = kinds,
        )
        val all = bounds("All")
        val drama = bounds("Drama")
        assertTrue("the quick-clear chips sit under the chip row", drama.top >= all.bottom)
        assertTrue("the first cell sits under both", firstCell().top >= drama.bottom)
        rule.onNodeWithText("Shows").performClick()
        rule.onNodeWithText("Drama").performClick()
        assertEquals("shows", selected)
        assertEquals("a", cleared)
    }
}
