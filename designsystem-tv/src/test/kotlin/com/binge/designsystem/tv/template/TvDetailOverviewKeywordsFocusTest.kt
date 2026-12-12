package com.binge.designsystem.tv.template

import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.unit.dp
import androidx.navigationevent.NavigationEventDispatcher
import androidx.navigationevent.NavigationEventDispatcherOwner
import androidx.navigationevent.compose.LocalNavigationEventDispatcherOwner
import com.binge.designsystem.testing.createTakeDownKeyboardComposeRule
import com.binge.designsystem.tv.component.TvInfoGroup
import com.binge.designsystem.tv.testing.LeanbackRule
import com.binge.designsystem.tv.testing.MainThreadImageLoaderRule
import com.binge.designsystem.tv.testing.pressFocused
import com.binge.designsystem.tv.theme.BingeTvTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * The keyword chips under the Details tab's info grid: ↓ from the grid's last line enters them, ←/→ move between them, ↑ returns
 * to the grid, and a return from the titles a chip opened lands on that chip rather than on the last linked group. A saveable
 * state holder stands in for the nav entry decorator, as in [TvDetailOverviewEntryFocusTest].
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = android.app.Application::class, qualifiers = "w960dp-h540dp-television-xhdpi")
class TvDetailOverviewKeywordsFocusTest {
    @get:Rule
    val composeTestRule = createTakeDownKeyboardComposeRule()

    @get:Rule
    val imageLoaderRule = MainThreadImageLoaderRule()

    @get:Rule
    val leanback = LeanbackRule()

    private val dispatcher = NavigationEventDispatcher()
    private var shown by mutableStateOf(true)
    private val opened = mutableListOf<String>()

    @Test
    fun `down from the grid's last line enters the chips and the d-pad moves along them`() {
        setPage()
        repeat(DOWNS_TO_TAB + 1) { composeTestRule.pressFocused(Key.DirectionDown) }
        composeTestRule.onNode(isFocused() and hasText("Studio A")).assertExists()

        composeTestRule.pressFocused(Key.DirectionDown)
        composeTestRule.onNode(isFocused() and hasText("Road trip")).assertExists()
        composeTestRule.pressFocused(Key.DirectionRight)
        composeTestRule.onNode(isFocused() and hasText("Heist")).assertExists()
        composeTestRule.pressFocused(Key.DirectionLeft)
        composeTestRule.onNode(isFocused() and hasText("Road trip")).assertExists()

        // Nothing is below the row, so ↓ leaves focus where it is; ↑ goes back to the grid.
        composeTestRule.pressFocused(Key.DirectionDown)
        composeTestRule.onNode(isFocused() and hasText("Road trip")).assertExists()
        composeTestRule.pressFocused(Key.DirectionUp)
        composeTestRule.onNode(isFocused() and hasText("Studio B")).assertExists()
    }

    @Test
    fun `back from the titles a chip opened lands on that chip`() {
        setPage()
        repeat(DOWNS_TO_TAB + 2) { composeTestRule.pressFocused(Key.DirectionDown) }
        composeTestRule.pressFocused(Key.DirectionRight)
        composeTestRule.pressFocused(Key.DirectionRight)
        composeTestRule.onNode(isFocused() and hasText("Neo-noir")).assertExists()
        composeTestRule.pressFocused(Key.DirectionCenter)
        assertEquals(listOf("Neo-noir"), opened)

        shown = false
        composeTestRule.waitForIdle()
        shown = true
        composeTestRule.waitForIdle()

        composeTestRule.onNode(isFocused() and hasText("Neo-noir")).assertExists()
    }

    @Test
    fun `a linked group focused after a chip takes the entry back`() {
        setPage()
        repeat(DOWNS_TO_TAB + 2) { composeTestRule.pressFocused(Key.DirectionDown) }
        composeTestRule.pressFocused(Key.DirectionUp)
        composeTestRule.onNode(isFocused() and hasText("Studio B")).assertExists()
        composeTestRule.pressFocused(Key.DirectionCenter)

        shown = false
        composeTestRule.waitForIdle()
        shown = true
        composeTestRule.waitForIdle()

        composeTestRule.onNode(isFocused() and hasText("Studio B")).assertExists()
    }

    @Test
    fun `down from the grid reaches the first clickable chip when the first keyword is plain`() {
        setPage(listOf(TvKeyword("Plain"), TvKeyword("Heist") { opened += "Heist" }))
        repeat(DOWNS_TO_TAB + 1) { composeTestRule.pressFocused(Key.DirectionDown) }
        composeTestRule.onNode(isFocused() and hasText("Studio A")).assertExists()

        composeTestRule.pressFocused(Key.DirectionDown)

        composeTestRule.onNode(isFocused() and hasText("Heist")).assertExists()
    }

    @Test
    fun `down from the grid still enters the row after it has scrolled past the first chip`() {
        setPage((1..30).map { n -> TvKeyword("Keyword $n") { opened += "Keyword $n" } })
        repeat(DOWNS_TO_TAB + 2) { composeTestRule.pressFocused(Key.DirectionDown) }
        composeTestRule.onNode(isFocused() and hasText("Keyword 1")).assertExists()
        repeat(SCROLLED_CHIPS) { composeTestRule.pressFocused(Key.DirectionRight) }
        composeTestRule.pressFocused(Key.DirectionUp)
        composeTestRule.onNode(isFocused() and hasText("Studio B")).assertExists()

        composeTestRule.pressFocused(Key.DirectionDown)

        composeTestRule.onNode(isFocused() and hasText("Keyword", substring = true)).assertExists()
    }

    private fun setPage(
        keywords: List<TvKeyword> = listOf("Road trip", "Heist", "Neo-noir", "Chase").map { word -> TvKeyword(word) { opened += word } },
    ) {
        val owner = object : NavigationEventDispatcherOwner {
            override val navigationEventDispatcher: NavigationEventDispatcher = dispatcher
        }
        val groups = listOf(
            TvInfoGroup("Studio", "Studio A", onClick = { opened += "Studio A" }),
            TvInfoGroup("Status", "Released"),
            TvInfoGroup("Studio", "Studio B", onClick = { opened += "Studio B" }),
        )
        composeTestRule.setContent {
            CompositionLocalProvider(LocalNavigationEventDispatcherOwner provides owner) {
                BingeTvTheme(reduceMotion = true) {
                    val holder = rememberSaveableStateHolder()
                    if (shown) {
                        holder.SaveableStateProvider(PAGE) {
                            val actionsFocus = remember { FocusRequester() }
                            TvTitleDetailPage(
                                title = TITLE,
                                tabs = listOf(
                                    TvDetailTab(DETAILS, DETAILS) {
                                        TvDetailOverview(TITLE, groups, keywordsLabel = "Keywords", keywords = keywords)
                                    },
                                ),
                                actionsFocus = actionsFocus,
                                hasActions = true,
                            ) {
                                Box(
                                    Modifier
                                        .size(SLOT)
                                        .testTag(ACTIONS)
                                        .focusRequester(actionsFocus)
                                        .focusable(),
                                )
                            }
                        }
                    }
                }
            }
        }
        composeTestRule.waitForIdle()
    }

    private companion object {
        const val PAGE = "page"
        const val ACTIONS = "actions"
        const val DETAILS = "Details"

        /** Actions to the tabs, then the tab expands the page onto it and keeps focus. */
        const val DOWNS_TO_TAB = 2
        const val SCROLLED_CHIPS = 25
        val SLOT = 80.dp
        val TITLE = TvDetailTitle(
            title = "The Long Way Home",
            logoUrl = null,
            backdropUrl = null,
            overview = "A washed-up bounty hunter takes one last job.",
            genres = listOf("Drama"),
            facts = listOf("2024"),
            rating = 8.1f,
            certification = "12A",
        )
    }
}
