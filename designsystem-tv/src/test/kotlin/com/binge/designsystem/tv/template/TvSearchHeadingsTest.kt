package com.binge.designsystem.tv.template

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotDisplayed
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isFocusable
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.onLast
import androidx.compose.ui.test.requestFocus
import com.binge.designsystem.testing.createTakeDownKeyboardComposeRule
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
 * The search grid's focus with section headings between runs: ↑ and ↓ across a heading, the entry on the cell last held, and the
 * pinning scroll. A heading is a full-width item and each run starts in column 0, so none of it can be read as `index / columns`.
 *
 * `television` qualifier, as the other search focus tests: a 2D focus search resolves nothing like a TV panel's geometry otherwise.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w960dp-h1600dp-television-xhdpi", application = android.app.Application::class)
class TvSearchHeadingsTest {
    @get:Rule
    val composeTestRule = createTakeDownKeyboardComposeRule()

    @get:Rule
    val imageLoaderRule = MainThreadImageLoaderRule()

    /** Movies M1-M6 (a part-filled second row), then Shows S1-S3, then People P1-P2. */
    private val cells =
        headedCells("Movies", "M", 6) + headedCells("Shows", "S", 3) + headedCells("People", "P", 2)

    @Test
    fun aHeadingIsReadAndIsNotAFocusStop() {
        setScreen(cells)

        composeTestRule.onNode(hasText("Shows")).assertIsDisplayed()
        composeTestRule.onAllNodes(hasText("Shows") and isFocusable()).assertCountEquals(0)
    }

    @Test
    fun downFromTheFirstColumnOfAShortRowLandsOnTheFirstCellOfTheNextRun() {
        setScreen(cells)
        focus("M5")

        composeTestRule.pressFocused(Key.DirectionDown)

        assertFocusedOn("S1")
    }

    @Test
    fun downFromAColumnTheNextRowDoesNotReachLandsOnItsLastCell() {
        setScreen(cells)
        focus("M4")

        composeTestRule.pressFocused(Key.DirectionDown)

        assertFocusedOn("M6")
    }

    @Test
    fun upFromTheFirstCellOfARunLandsOnTheRowAboveTheHeading() {
        setScreen(cells)
        focus("S1")

        composeTestRule.pressFocused(Key.DirectionUp)

        assertFocusedOn("M5")
    }

    @Test
    fun downFromAShortRowLandsOnTheCellBelowItsColumnInTheNextRun() {
        setScreen(cells)
        focus("M6")

        composeTestRule.pressFocused(Key.DirectionDown)

        assertFocusedOn("S2")
    }

    @Test
    fun upFromAColumnTheRowAboveDoesNotReachLandsOnItsLastCell() {
        setScreen(cells)
        focus("S3")

        composeTestRule.pressFocused(Key.DirectionUp)

        assertFocusedOn("M6")
    }

    /** The grid pins the focused row to its top, and a row that opens a run takes its heading with it. */
    @Test
    @Config(sdk = [34], qualifiers = "w960dp-h540dp-television-xhdpi", application = android.app.Application::class)
    fun focusingTheFirstRowOfARunScrollsItsHeadingIntoView() {
        setScreen(headedCells("Movies", "M", 12) + headedCells("Shows", "S", 4))
        focus("M1")

        repeat(3) { composeTestRule.pressFocused(Key.DirectionDown) }
        composeTestRule.waitForIdle()

        assertFocusedOn("S1")

        composeTestRule.onNode(hasText("Shows")).assertIsDisplayed()
        poster("S1").assertIsDisplayed()
        composeTestRule.onAllNodes(hasText("M1")).onLast().assertIsNotDisplayed()
    }

    /** The shell is disposed under the page a result opens: coming back lands on the cell that was opened, past the headings. */
    @Test
    fun comingBackFromAPageLandsOnTheCellThatWasOpened() {
        var shown by mutableStateOf(true)
        val handOff = FocusRequester()
        val ui = tvResultsUiState().copy(cells = cells)
        composeTestRule.setContent {
            BingeTvTheme(reduceMotion = true) {
                val states = rememberSaveableStateHolder()
                if (shown) {
                    states.SaveableStateProvider("search") {
                        TvSearchContent(uiState = ui, modifier = Modifier.fillMaxSize().focusRequester(handOff))
                    }
                }
            }
        }
        composeTestRule.waitForIdle()
        focus("S2")

        composeTestRule.runOnUiThread { shown = false }
        composeTestRule.waitForIdle()
        composeTestRule.runOnUiThread { shown = true }
        composeTestRule.waitForIdle()
        composeTestRule.runOnUiThread { runCatching { handOff.requestFocus() } }
        composeTestRule.waitForIdle()

        assertFocusedOn("S2")
    }

    private fun setScreen(cells: List<TvSearchCell>) {
        val ui = tvResultsUiState().copy(cells = cells)
        composeTestRule.setContent {
            BingeTvTheme(reduceMotion = true) {
                TvSearchContent(uiState = ui, modifier = Modifier.fillMaxSize())
            }
        }
        composeTestRule.waitForIdle()
    }

    /** Through the field first, as a user arrives: a request on a cell of a page nothing holds focus on does not take. */
    private fun focus(title: String) {
        composeTestRule.onNode(hasContentDescription("Search") and !hasSetTextAction()).requestFocus()
        composeTestRule.waitForIdle()
        poster(title).requestFocus()
        composeTestRule.waitForIdle()
        poster(title).assertIsFocused()
    }

    /** Names where focus is when it is not on [title], so a miss says which cell took it. */
    private fun assertFocusedOn(title: String) {
        val focused = composeTestRule.onAllNodes(isFocused()).fetchSemanticsNodes().map { node ->
            node.config.getOrNull(androidx.compose.ui.semantics.SemanticsProperties.Text)?.joinToString { text -> text.text }
        }
        assertEquals("focused: $focused", listOf<String?>(title), focused)
    }

    private fun poster(title: String): SemanticsNodeInteraction = composeTestRule.onAllNodes(hasText(title) and isFocusable()).onLast()

    private fun headedCells(
        heading: String,
        prefix: String,
        count: Int,
    ): List<TvSearchCell> =
        List(count) { index ->
            TvSearchCell(
                key = "$prefix${index + 1}",
                imageUrl = null,
                title = "$prefix${index + 1}",
                onClick = {},
                heading = heading.takeIf { index == 0 },
            )
        }
}
