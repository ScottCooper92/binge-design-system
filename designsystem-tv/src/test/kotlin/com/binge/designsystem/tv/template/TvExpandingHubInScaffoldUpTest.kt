package com.binge.designsystem.tv.template

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.isFocusable
import androidx.compose.ui.test.requestFocus
import com.binge.designsystem.component.HeroItem
import com.binge.designsystem.testing.createTakeDownKeyboardComposeRule
import com.binge.designsystem.tv.nav.TvNavItem
import com.binge.designsystem.tv.nav.TvTopBarScaffold
import com.binge.designsystem.tv.nav.TvTopBarSlots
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
 * The expanding hub inside the real top-bar shell, where Up from the first row has something to reach: rows and the hero that
 * return above the row focus was handed to must be found by Up, not skipped to the bar. A title is observed by what OK opens.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = android.app.Application::class, qualifiers = "w960dp-h540dp-television-xhdpi")
class TvExpandingHubInScaffoldUpTest {
    @get:Rule
    val composeTestRule = createTakeDownKeyboardComposeRule()

    @get:Rule
    val imageLoaderRule = MainThreadImageLoaderRule()

    @get:Rule
    val leanback = LeanbackRule()

    private val opened = mutableListOf<Int>()
    private val rows = mutableStateOf(listOf(row("recent", RECENT_FIRST)))
    private val hero = mutableStateOf(emptyList<HeroItem>())
    private val loading = mutableStateOf(true)

    @Test
    fun `rows and the hero returning above the row focus was handed to, then one Up, reaches the row above`() {
        setHub()
        enterFromBar()
        // Right then Left on the hero plate, as in the report.
        composeTestRule.pressFocused(Key.DirectionRight)
        composeTestRule.pressFocused(Key.DirectionLeft)
        // The hero and the rows above are gone; focus is handed to the last row left.
        loading.value = false
        composeTestRule.waitForIdle()
        composeTestRule.pressFocused(Key.DirectionCenter)
        assertEquals("focus was handed to the remaining row", listOf(RECENT_FIRST), opened)
        opened.clear()

        // They return above it, in waves.
        rows.value = listOf(row("c", C_FIRST)) + rows.value
        composeTestRule.waitForIdle()
        rows.value = listOf(row("b", B_FIRST)) + rows.value
        composeTestRule.waitForIdle()
        hero.value = listOf(HeroItem(id = 9, imageUrl = null, title = "The hero", rating = 7f))
        rows.value = listOf(row("a", A_FIRST)) + rows.value
        composeTestRule.waitForIdle()

        composeTestRule.pressFocused(Key.DirectionUp)
        composeTestRule.pressFocused(Key.DirectionCenter)

        assertEquals(listOf(C_FIRST), opened)
    }

    private fun enterFromBar() {
        composeTestRule.onNode(hasContentDescription("Movies") and isFocusable()).requestFocus()
        composeTestRule.waitForIdle()
        composeTestRule.pressFocused(Key.DirectionDown)
    }

    private fun setHub() {
        val content = FocusRequester()
        composeTestRule.setContent {
            BingeTvTheme() {
                TvTopBarScaffold(
                    slots = TvTopBarSlots(
                        header = TvNavItem("account", "Account", Icons.Filled.Person),
                        items = listOf(TvNavItem("movies", "Movies", Icons.Filled.Movie)),
                        footer = TvNavItem("settings", "Settings", Icons.Filled.Settings),
                    ),
                    selectedKey = "movies",
                    homeKey = "movies",
                    onSelect = {},
                    contentDepth = 0,
                    onGoHome = {},
                    overlayOpen = false,
                    contentFocusRequester = content,
                ) {
                    TvExpandingRowsHub(
                        rows = rows.value,
                        onItemClick = { opened += it },
                        heroItems = hero.value,
                        loading = loading.value,
                    )
                }
            }
        }
        composeTestRule.waitForIdle()
    }

    private companion object {
        const val A_FIRST = 1
        const val B_FIRST = 10
        const val C_FIRST = 20
        const val RECENT_FIRST = 100
        const val TITLES_PER_ROW = 3

        fun title(id: Int) = TvHubItem(key = "movie_$id", posterUrl = null, title = "Title $id", rating = 7.5f, year = "2024")

        fun row(key: String, first: Int) = TvHubRow(key = key, title = key, items = List(TITLES_PER_ROW) { title(first + it) })
    }
}
