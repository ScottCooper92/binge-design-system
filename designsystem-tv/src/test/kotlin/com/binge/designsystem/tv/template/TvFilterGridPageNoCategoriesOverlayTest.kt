package com.binge.designsystem.tv.template

import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.dp
import androidx.navigationevent.NavigationEventDispatcher
import androidx.navigationevent.NavigationEventDispatcherOwner
import androidx.navigationevent.compose.LocalNavigationEventDispatcherOwner
import com.binge.designsystem.ErrorKind
import com.binge.designsystem.testing.createTakeDownKeyboardComposeRule
import com.binge.designsystem.tv.catalog.SamplePaneCopy
import com.binge.designsystem.tv.component.TvPosterCell
import com.binge.designsystem.tv.focus.TvUserMovesHost
import com.binge.designsystem.tv.nav.LocalTvHostedAsOverlay
import com.binge.designsystem.tv.testing.LeanbackRule
import com.binge.designsystem.tv.testing.pressFocused
import com.binge.designsystem.tv.theme.BingeTvTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

private const val TITLES = 12
private const val ELSEWHERE = "elsewhere"

private fun items(count: Int = TITLES): TvGridResults<Int> = TvGridResults.Items(count = count, key = { it }, at = { it })

/**
 * [TvFilterGridPage] with no categories, opened as a full-screen overlay above the shell: no [LocalTvShellArrival] there, so the page claims
 * first focus itself, once, after the results land. With the shell's arrival it is the destination tests' job.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w960dp-h540dp-television-xhdpi", application = android.app.Application::class)
class TvFilterGridPageNoCategoriesOverlayTest {
    @get:Rule
    val composeTestRule = createTakeDownKeyboardComposeRule()

    @get:Rule
    val leanback = LeanbackRule()

    private val dispatcher = NavigationEventDispatcher()
    private var shown by mutableStateOf(true)
    private var results by mutableStateOf<TvGridResults<Int>>(items())
    private val elsewhere = FocusRequester()

    @Test
    fun `results already in land focus on the first card`() {
        setScreen()

        text("Title 1").assertIsFocused()
    }

    @Test
    fun `results that arrive later land focus on the first card`() {
        results = TvGridResults.Loading
        setScreen()
        composeTestRule.onAllNodes(isFocused()).assertCountEquals(0)

        results = items()
        composeTestRule.waitForIdle()

        text("Title 1").assertIsFocused()
    }

    @Test
    fun `a failure lands focus on Try again`() {
        results = TvGridResults.Error(ErrorKind.Network)
        setScreen()

        composeTestRule.onNode(isFocused()).assertExists()
        composeTestRule.onNode(isFocused() and hasText("Title 1")).assertDoesNotExist()
    }

    @Test
    fun `loading leaves focus where it was`() {
        results = TvGridResults.Loading
        setScreen(focusElsewhere = true)

        composeTestRule.onNodeWithTag(ELSEWHERE).assertIsFocused()
    }

    @Test
    fun `an empty result leaves focus where it was`() {
        results = TvGridResults.Empty
        setScreen(focusElsewhere = true)

        composeTestRule.onNodeWithTag(ELSEWHERE).assertIsFocused()
    }

    @Test
    fun `back from a card returns to that card`() {
        setScreen()
        composeTestRule.pressFocused(Key.DirectionRight)
        composeTestRule.pressFocused(Key.DirectionDown)
        val before = focusedTitle()
        composeTestRule.pressFocused(Key.DirectionCenter)

        shown = false
        composeTestRule.waitForIdle()
        shown = true
        composeTestRule.waitForIdle()

        assertEquals(before, focusedTitle())
    }

    @Test
    fun `a failure or new results later in the visit do not pull focus back`() {
        setScreen()
        composeTestRule.pressFocused(Key.DirectionRight)
        text("Title 2").assertIsFocused()

        results = items(TITLES - 1)
        composeTestRule.waitForIdle()
        results = TvGridResults.Error(ErrorKind.Network)
        composeTestRule.waitForIdle()
        results = items()
        composeTestRule.waitForIdle()

        composeTestRule.onAllNodes(isFocused() and hasText("Title 1")).assertCountEquals(0)
    }

    @Test
    fun `a move made before the results arrive is respected`() {
        results = TvGridResults.Loading
        setScreen(focusElsewhere = true)
        composeTestRule.pressFocused(Key.DirectionRight)

        results = items()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag(ELSEWHERE).assertIsFocused()
    }

    private fun focusedTitle(): String =
        composeTestRule
            .onNode(isFocused())
            .fetchSemanticsNode()
            .config[SemanticsProperties.Text]
            .first()
            .text

    private fun text(label: String): SemanticsNodeInteraction = composeTestRule.onNodeWithText(label)

    private fun setScreen(focusElsewhere: Boolean = false) {
        val owner = object : NavigationEventDispatcherOwner {
            override val navigationEventDispatcher: NavigationEventDispatcher = dispatcher
        }
        composeTestRule.setContent {
            CompositionLocalProvider(LocalNavigationEventDispatcherOwner provides owner, LocalTvHostedAsOverlay provides true) {
                BingeTvTheme {
                    TvUserMovesHost {
                        val states = rememberSaveableStateHolder()
                        Box(
                            Modifier
                                .size(24.dp)
                                .testTag(ELSEWHERE)
                                .focusRequester(elsewhere)
                                .focusable(),
                        )
                        if (shown) {
                            states.SaveableStateProvider("filter-page") {
                                TvFilterGridPage(
                                    categories = emptyList(),
                                    paneCopy = SamplePaneCopy,
                                    gridCopy = TvFilterGridCopy(empty = "Nothing here", stale = "Stale", retry = "Try again"),
                                    filterCount = 0,
                                    results = results,
                                    cell = { _, id -> TvPosterCell(null, "Title ${id + 1}", onClick = {}) },
                                    listKey = null,
                                    onClearAll = {},
                                    onToggle = { _, _ -> },
                                    onClearCategory = {},
                                    onRetry = {},
                                    heading = "Your watchlist",
                                )
                            }
                        }
                    }
                }
            }
        }
        composeTestRule.waitForIdle()
        if (focusElsewhere) composeTestRule.runOnIdle { elsewhere.requestFocus() }
        composeTestRule.waitForIdle()
    }
}
