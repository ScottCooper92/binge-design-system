package com.binge.designsystem.tv.template

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotFocused
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.navigationevent.NavigationEventDispatcher
import androidx.navigationevent.NavigationEventDispatcherOwner
import androidx.navigationevent.compose.LocalNavigationEventDispatcherOwner
import com.binge.designsystem.ErrorKind
import com.binge.designsystem.testing.createTakeDownKeyboardComposeRule
import com.binge.designsystem.tv.catalog.SamplePaneCopy
import com.binge.designsystem.tv.component.TvPosterCell
import com.binge.designsystem.tv.focus.LocalTvShellArrival
import com.binge.designsystem.tv.focus.TvShellArrival
import com.binge.designsystem.tv.layout.TvLayoutAnchors
import com.binge.designsystem.tv.testing.LeanbackRule
import com.binge.designsystem.tv.testing.pressFocused
import com.binge.designsystem.tv.theme.BingeTvTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

private const val TITLES = 12
private const val HEADING = "Your watchlist"

private fun items(count: Int = TITLES): TvGridResults<Int> = TvGridResults.Items(count = count, key = { it }, at = { it })

/**
 * [TvFilterGridPage] with no categories: no pane, a heading over the grid, and first focus on the first card when the results arrive or on
 * Try again when they failed, once per visit. The shell's arrival is what hands it over, so it may wait for the results; nothing here polls.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w960dp-h540dp-television-xhdpi", application = android.app.Application::class)
class TvFilterGridPageNoCategoriesFocusTest {
    @get:Rule
    val composeTestRule = createTakeDownKeyboardComposeRule()

    @get:Rule
    val leanback = LeanbackRule()

    private val dispatcher = NavigationEventDispatcher()
    private var shown by mutableStateOf(true)
    private var results by mutableStateOf<TvGridResults<Int>>(items())
    private val visits = mutableListOf<Int?>()
    private val opened = mutableListOf<Int>()

    @Test
    fun `the heading is drawn and there is no pane`() {
        setScreen(TvShellArrival())

        composeTestRule.onNodeWithText(HEADING).assertExists()
        composeTestRule.onNodeWithText("No filters").assertDoesNotExist()
        composeTestRule.onNodeWithTag(TvLayoutAnchors.entry(TV_FILTER_ANCHOR_FIRST_CATEGORY)).assertDoesNotExist()
    }

    @Test
    fun `arrival with the results in lands on the first card`() {
        val arrival = TvShellArrival().also { it.arm() }
        setScreen(arrival)

        text("Title 1").assertIsFocused()
        assertFalse(arrival.isPending)
    }

    @Test
    fun `arrival waits for the results and lands on the first card when they come`() {
        val arrival = TvShellArrival().also { it.arm() }
        results = TvGridResults.Loading
        setScreen(arrival)
        composeTestRule.onAllNodes(isFocused()).assertCountEquals(0)

        results = items()
        composeTestRule.waitForIdle()

        text("Title 1").assertIsFocused()
    }

    @Test
    fun `arrival on a failure lands on Try again`() {
        val arrival = TvShellArrival().also { it.arm() }
        results = TvGridResults.Error(ErrorKind.Network)
        setScreen(arrival)

        composeTestRule.onNode(isFocused()).assertExists()
        composeTestRule.onNode(isFocused() and hasText("Title 1")).assertDoesNotExist()
        assertFalse(arrival.isPending)
    }

    @Test
    fun `while the results load nothing takes focus`() {
        val arrival = TvShellArrival().also { it.arm() }
        results = TvGridResults.Loading
        setScreen(arrival)

        composeTestRule.onAllNodes(isFocused()).assertCountEquals(0)
    }

    @Test
    fun `when there are no results nothing takes focus and the arrival is settled`() {
        val arrival = TvShellArrival().also { it.arm() }
        results = TvGridResults.Empty
        setScreen(arrival)

        composeTestRule.onAllNodes(isFocused()).assertCountEquals(0)
        assertFalse(arrival.isPending)
    }

    @Test
    fun `a source that hands over no items settles the arrival like an empty result`() {
        val arrival = TvShellArrival().also { it.arm() }
        results = items(0)
        setScreen(arrival)

        composeTestRule.onAllNodes(isFocused()).assertCountEquals(0)
        assertFalse(arrival.isPending)
    }

    @Test
    fun `a screen with no arrival armed leaves focus where it was`() {
        setScreen(TvShellArrival())

        text("Title 1").assertIsNotFocused()
    }

    @Test
    fun `arrival is once per visit, so new results do not pull focus back to the first card`() {
        val arrival = TvShellArrival().also { it.arm() }
        setScreen(arrival)
        text("Title 1").assertIsFocused()
        composeTestRule.pressFocused(Key.DirectionRight)
        text("Title 2").assertIsFocused()

        results = items(TITLES - 1)
        composeTestRule.waitForIdle()
        results = items()
        composeTestRule.waitForIdle()

        composeTestRule.onAllNodes(isFocused() and hasText("Title 1")).assertCountEquals(0)
        assertFalse(arrival.isPending)
    }

    @Test
    fun `coming back from a card returns to that card`() {
        val arrival = TvShellArrival().also { it.arm() }
        setScreen(arrival)
        composeTestRule.pressFocused(Key.DirectionRight)
        composeTestRule.pressFocused(Key.DirectionDown)
        val before = focusedTitle()
        composeTestRule.pressFocused(Key.DirectionCenter)
        assertEquals(1, opened.size)

        shown = false
        composeTestRule.waitForIdle()
        arrival.arm()
        shown = true
        composeTestRule.waitForIdle()

        val back = focusedTitle()
        assertEquals(before, back)
    }

    @Test
    fun `leaving reports the deepest cell focus reached`() {
        setScreen(TvShellArrival().also { it.arm() })
        composeTestRule.pressFocused(Key.DirectionRight)

        shown = false
        composeTestRule.waitForIdle()

        assertEquals(listOf<Int?>(1), visits)
    }

    private fun focusedTitle(): String =
        composeTestRule
            .onNode(isFocused())
            .fetchSemanticsNode()
            .config[SemanticsProperties.Text]
            .first()
            .text

    private fun text(label: String): SemanticsNodeInteraction = composeTestRule.onNodeWithText(label)

    private fun setScreen(arrival: TvShellArrival) {
        val owner = object : NavigationEventDispatcherOwner {
            override val navigationEventDispatcher: NavigationEventDispatcher = dispatcher
        }
        composeTestRule.setContent {
            CompositionLocalProvider(LocalNavigationEventDispatcherOwner provides owner, LocalTvShellArrival provides arrival) {
                BingeTvTheme {
                    val states = rememberSaveableStateHolder()
                    if (shown) {
                        states.SaveableStateProvider("filter-page") {
                            TvFilterGridPage(
                                categories = emptyList(),
                                paneCopy = SamplePaneCopy,
                                gridCopy = TvFilterGridCopy(empty = "Nothing here", stale = "Stale", retry = "Try again"),
                                filterCount = 0,
                                results = results,
                                cell = { index, id -> TvPosterCell(null, "Title ${id + 1}", onClick = { opened += index }) },
                                listKey = null,
                                onClearAll = {},
                                onToggle = { _, _ -> },
                                onClearCategory = {},
                                onRetry = {},
                                onVisitEnded = { visits += it },
                                heading = HEADING,
                            )
                        }
                    }
                }
            }
        }
        composeTestRule.waitForIdle()
    }
}
