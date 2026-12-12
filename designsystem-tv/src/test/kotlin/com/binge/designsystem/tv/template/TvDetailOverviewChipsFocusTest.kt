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
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isFocusable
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
 * The Details tab in [TvDetailOverviewLayout.Chips]: focus enters on the first chip, ↓ goes from the genre row to the keyword row,
 * ↓ from the last row scrolls the facts into view on the tab's own stop and ↑ returns to the chip that left, Back from the titles a
 * chip opened lands on that chip, and the facts are plain text with no focus. A saveable state holder stands in for the nav entry
 * decorator, as in [TvDetailOverviewKeywordsFocusTest].
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = android.app.Application::class, qualifiers = "w960dp-h540dp-television-xhdpi")
class TvDetailOverviewChipsFocusTest {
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
    fun `focus enters on the first chip and down goes from the genre row to the keyword row`() {
        setPage()
        repeat(DOWNS_TO_TAB + 1) { composeTestRule.pressFocused(Key.DirectionDown) }
        composeTestRule.onNode(isFocused() and hasText("Drama")).assertExists()

        composeTestRule.pressFocused(Key.DirectionRight)
        composeTestRule.onNode(isFocused() and hasText("Thriller")).assertExists()
        composeTestRule.pressFocused(Key.DirectionLeft)
        composeTestRule.pressFocused(Key.DirectionDown)
        composeTestRule.onNode(isFocused() and hasText("Road trip")).assertExists()
        composeTestRule.pressFocused(Key.DirectionRight)
        composeTestRule.onNode(isFocused() and hasText("Heist")).assertExists()
        composeTestRule.pressFocused(Key.DirectionLeft)
        composeTestRule.pressFocused(Key.DirectionUp)
        composeTestRule.onNode(isFocused() and hasText("Drama")).assertExists()
    }

    @Test
    fun `down from the last chip row scrolls the facts and up returns to the chip that left`() {
        setPage()
        repeat(DOWNS_TO_TAB + 2) { composeTestRule.pressFocused(Key.DirectionDown) }
        composeTestRule.pressFocused(Key.DirectionRight)
        composeTestRule.onNode(isFocused() and hasText("Heist")).assertExists()

        composeTestRule.pressFocused(Key.DirectionDown)
        composeTestRule.onNode(isFocused() and hasText("Heist")).assertDoesNotExist()
        composeTestRule.pressFocused(Key.DirectionDown)

        composeTestRule.pressFocused(Key.DirectionUp)
        composeTestRule.pressFocused(Key.DirectionUp)
        composeTestRule.pressFocused(Key.DirectionUp)
        composeTestRule.onNode(isFocused() and hasText("Heist")).assertExists()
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
    fun `the facts are plain text with no focus, whatever their click`() {
        setPage()
        repeat(DOWNS_TO_TAB) { composeTestRule.pressFocused(Key.DirectionDown) }

        composeTestRule.onAllNodes(hasText("Fact 0 value") and isFocusable()).assertCountEquals(0)
        composeTestRule.onAllNodes(hasText("Fact 0 value")).assertCountEquals(1)
    }

    private fun setPage() {
        val owner = object : NavigationEventDispatcherOwner {
            override val navigationEventDispatcher: NavigationEventDispatcher = dispatcher
        }
        val facts = List(FACTS) { TvInfoGroup("Fact $it", "Fact $it value", onClick = { opened += "fact" }) }
        val genres = listOf("Drama", "Thriller").map { word -> TvKeyword(word) { opened += word } }
        val keywords = listOf("Road trip", "Heist", "Neo-noir", "Chase").map { word -> TvKeyword(word) { opened += word } }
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
                                        TvDetailOverview(
                                            title = TITLE,
                                            infoGroups = facts,
                                            layout = TvDetailOverviewLayout.Chips,
                                            genresLabel = "Genres",
                                            genres = genres,
                                            keywordsLabel = "Keywords",
                                            keywords = keywords,
                                        )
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
        const val FACTS = 40

        /** Actions to the tabs, then the tab expands the page onto it and keeps focus. */
        const val DOWNS_TO_TAB = 2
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
