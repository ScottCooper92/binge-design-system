package com.binge.designsystem.tv.template

import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.unit.dp
import com.binge.designsystem.component.HeroItem
import com.binge.designsystem.testing.createTakeDownKeyboardComposeRule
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

private const val BAR = "bar"

/**
 * Rows (and the hero) that arrive above the row focus is on, with the user's first key already pressed: the first Up goes to the row
 * directly above, not past the list to the top bar. A title is observed by what OK opens.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = android.app.Application::class, qualifiers = "w960dp-h540dp-television-xhdpi")
class TvExpandingHubInsertAboveUpTest {
    @get:Rule
    val composeTestRule = createTakeDownKeyboardComposeRule()

    @get:Rule
    val imageLoaderRule = MainThreadImageLoaderRule()

    @get:Rule
    val leanback = LeanbackRule()

    private val opened = mutableListOf<Int>()
    private val rows = mutableStateOf(listOf(row("heist", HEIST_FIRST), row("last", LAST_FIRST)))
    private val hero = mutableStateOf(emptyList<HeroItem>())
    private val loading = mutableStateOf(false)

    @Test
    fun `a hero and three rows inserted above the focused row, then one Up, lands on the row directly above`() {
        setHub()
        enterFromBar()
        composeTestRule.pressFocused(Key.DirectionRight)
        composeTestRule.pressFocused(Key.DirectionLeft)
        hero.value = listOf(HeroItem(id = 9, imageUrl = null, title = "The hero", rating = 7f))
        rows.value = listOf(row("a", A_FIRST), row("b", B_FIRST), row("c", C_FIRST)) + rows.value
        composeTestRule.waitForIdle()

        composeTestRule.pressFocused(Key.DirectionUp)
        composeTestRule.pressFocused(Key.DirectionCenter)

        assertEquals(listOf(C_FIRST), opened)
    }

    @Test
    fun `three rows inserted above, with no hero, then one Up`() {
        setHub()
        enterFromBar()
        composeTestRule.pressFocused(Key.DirectionRight)
        rows.value = listOf(row("a", A_FIRST), row("b", B_FIRST), row("c", C_FIRST)) + rows.value
        composeTestRule.waitForIdle()

        composeTestRule.pressFocused(Key.DirectionUp)
        composeTestRule.pressFocused(Key.DirectionCenter)

        assertEquals(listOf(C_FIRST), opened)
    }

    @Test
    fun `rows arriving in two waves above the focused row, then one Up`() {
        setHub()
        enterFromBar()
        composeTestRule.pressFocused(Key.DirectionRight)
        rows.value = listOf(row("c", C_FIRST)) + rows.value
        composeTestRule.waitForIdle()
        hero.value = listOf(HeroItem(id = 9, imageUrl = null, title = "The hero", rating = 7f))
        rows.value = listOf(row("a", A_FIRST), row("b", B_FIRST)) + rows.value
        composeTestRule.waitForIdle()

        composeTestRule.pressFocused(Key.DirectionUp)
        composeTestRule.pressFocused(Key.DirectionCenter)

        assertEquals(listOf(C_FIRST), opened)
    }

    @Test
    fun `a hero and two rows inserted above, with focus pressed Down onto the second row first`() {
        setHub()
        enterFromBar()
        composeTestRule.pressFocused(Key.DirectionDown)
        hero.value = listOf(HeroItem(id = 9, imageUrl = null, title = "The hero", rating = 7f))
        rows.value = listOf(row("a", A_FIRST), row("b", B_FIRST)) + rows.value
        composeTestRule.waitForIdle()

        composeTestRule.pressFocused(Key.DirectionUp)
        composeTestRule.pressFocused(Key.DirectionCenter)

        assertEquals(listOf(HEIST_FIRST), opened)
    }

    @Test
    fun `focus handed to the first row after the hero and rows left, then they return in waves, then one Up`() {
        loading.value = true
        setHub()
        enterFromBar()
        // A key on the hero plate, so the user has moved.
        composeTestRule.pressFocused(Key.DirectionRight)
        composeTestRule.pressFocused(Key.DirectionRight)
        // The server went away: the hero slot and the rows above are gone, and focus is handed to the first row left.
        loading.value = false
        composeTestRule.waitForIdle()
        composeTestRule.pressFocused(Key.DirectionCenter)
        assertEquals("focus was handed to the heist row", listOf(HEIST_FIRST), opened)
        opened.clear()

        // The server came back: rows then the hero return above, at different moments.
        rows.value = listOf(row("c", C_FIRST)) + rows.value
        composeTestRule.waitForIdle()
        rows.value = listOf(row("b", B_FIRST)) + rows.value
        composeTestRule.waitForIdle()
        hero.value = listOf(HeroItem(id = 9, imageUrl = null, title = "The hero", rating = 7f))
        composeTestRule.waitForIdle()
        rows.value = listOf(row("a", A_FIRST)) + rows.value
        composeTestRule.waitForIdle()

        composeTestRule.pressFocused(Key.DirectionUp)
        composeTestRule.pressFocused(Key.DirectionCenter)

        assertEquals(listOf(C_FIRST), opened)
    }

    private fun enterFromBar() {
        composeTestRule.onNodeWithTag(BAR).requestFocus()
        composeTestRule.waitForIdle()
        composeTestRule.pressFocused(Key.DirectionDown)
    }

    private fun setHub() {
        composeTestRule.setContent {
            BingeTvTheme {
                Column {
                    Row(Modifier.testTag(BAR).size(BAR_SIZE).focusable()) {}
                    TvExpandingRowsHub(rows = rows.value, onItemClick = { opened += it }, heroItems = hero.value, loading = loading.value)
                }
            }
        }
        composeTestRule.waitForIdle()
    }

    private companion object {
        val BAR_SIZE = 20.dp
        const val A_FIRST = 1
        const val B_FIRST = 10
        const val C_FIRST = 20
        const val HEIST_FIRST = 100
        const val LAST_FIRST = 200
        const val TITLES_PER_ROW = 3

        fun title(id: Int) = TvHubItem(key = "movie_$id", posterUrl = null, title = "Title $id", rating = 7.5f, year = "2024")

        fun row(key: String, first: Int) = TvHubRow(key = key, title = key, items = List(TITLES_PER_ROW) { title(first + it) })
    }
}
