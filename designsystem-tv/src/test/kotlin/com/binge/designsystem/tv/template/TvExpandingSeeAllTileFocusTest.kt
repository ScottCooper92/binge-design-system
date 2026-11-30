package com.binge.designsystem.tv.template

import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.unit.dp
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
 * A hub row that ends in See all, and a row of tiles, driven with real keys: each is entered, stepped, scrolled and re-entered like a
 * row of posters. OK on a title is observed by the number the hub reports, OK on the card by the count of See-all openings.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = android.app.Application::class, qualifiers = "w960dp-h540dp-television-xhdpi")
class TvExpandingSeeAllTileFocusTest {
    @get:Rule
    val composeTestRule = createTakeDownKeyboardComposeRule()

    @get:Rule
    val imageLoaderRule = MainThreadImageLoaderRule()

    @get:Rule
    val leanback = LeanbackRule()

    private val opened = mutableListOf<Int>()
    private val visits = mutableListOf<Int?>()
    private val seeAllOpened = mutableListOf<String>()
    private val shown = mutableStateOf(true)

    @Test
    fun `a step right from the last title reaches See all, and OK opens it rather than a title`() {
        setHub(listOf(posterRow("posters", FIRST, SHORT_COUNT, seeAll = true)))
        enterFromBar()
        repeat(SHORT_COUNT) { composeTestRule.pressFocused(Key.DirectionRight) }
        composeTestRule.pressFocused(Key.DirectionCenter)
        assertEquals(listOf("posters"), seeAllOpened)
        assertEquals(emptyList<Int>(), opened)
    }

    @Test
    fun `a row with See all never wraps past it`() {
        setHub(listOf(posterRow("posters", FIRST, LONG_COUNT, seeAll = true)))
        enterFromBar()
        repeat(LONG_COUNT + 3) { composeTestRule.pressFocused(Key.DirectionRight) }
        composeTestRule.pressFocused(Key.DirectionCenter)
        assertEquals(listOf("posters"), seeAllOpened)
    }

    @Test
    fun `stepping back from See all lands on the last title`() {
        setHub(listOf(posterRow("posters", FIRST, SHORT_COUNT, seeAll = true)))
        enterFromBar()
        repeat(SHORT_COUNT) { composeTestRule.pressFocused(Key.DirectionRight) }
        composeTestRule.pressFocused(Key.DirectionLeft)
        composeTestRule.pressFocused(Key.DirectionCenter)
        assertEquals(listOf(FIRST + SHORT_COUNT - 1), opened)
    }

    @Test
    fun `a row of one title with See all opens the title, then the card one step on`() {
        setHub(listOf(posterRow("posters", FIRST, 1, seeAll = true)))
        enterFromBar()
        composeTestRule.pressFocused(Key.DirectionCenter)
        composeTestRule.pressFocused(Key.DirectionRight)
        composeTestRule.pressFocused(Key.DirectionCenter)
        assertEquals(listOf(FIRST), opened)
        assertEquals(listOf("posters"), seeAllOpened)
    }

    @Test
    fun `back from the page See all opened re-enters the card`() {
        setHub(listOf(posterRow("posters", FIRST, SHORT_COUNT, seeAll = true)))
        enterFromBar()
        repeat(SHORT_COUNT) { composeTestRule.pressFocused(Key.DirectionRight) }
        composeTestRule.pressFocused(Key.DirectionCenter)

        shown.value = false
        composeTestRule.waitForIdle()
        shown.value = true
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag(BAR).requestFocus()
        composeTestRule.waitForIdle()
        composeTestRule.pressFocused(Key.DirectionDown)
        composeTestRule.pressFocused(Key.DirectionCenter)
        assertEquals(listOf("posters", "posters"), seeAllOpened)
    }

    @Test
    fun `a row with See all reports its depth as a row without one does`() {
        setHub(
            listOf(
                posterRow("posters", FIRST, SHORT_COUNT, seeAll = true),
                posterRow("more", FIRST + LONG_COUNT, SHORT_COUNT, seeAll = true),
            ),
        )
        enterFromBar()
        repeat(SHORT_COUNT) { composeTestRule.pressFocused(Key.DirectionRight) }
        composeTestRule.pressFocused(Key.DirectionDown)
        shown.value = false
        composeTestRule.waitForIdle()
        assertEquals(listOf<Int?>(1), visits)
    }

    @Test
    fun `a tile row is entered on its first tile and OK opens it`() {
        setHub(listOf(tileRow("tiles", FIRST, SHORT_COUNT)))
        enterFromBar()
        composeTestRule.pressFocused(Key.DirectionCenter)
        assertEquals(listOf(FIRST), opened)
    }

    @Test
    fun `right and left step a tile row, which stops at its last tile`() {
        setHub(listOf(tileRow("tiles", FIRST, SHORT_COUNT)))
        enterFromBar()
        repeat(SHORT_COUNT + 2) { composeTestRule.pressFocused(Key.DirectionRight) }
        composeTestRule.pressFocused(Key.DirectionCenter)
        composeTestRule.pressFocused(Key.DirectionLeft)
        composeTestRule.pressFocused(Key.DirectionCenter)
        assertEquals(listOf(FIRST + SHORT_COUNT - 1, FIRST + SHORT_COUNT - 2), opened)
    }

    @Test
    fun `a long tile row scrolls to its last tile and a row of one tile stays on it`() {
        setHub(listOf(tileRow("long", FIRST, LONG_COUNT, seeAll = true), tileRow("one", FIRST + LONG_COUNT, 1)))
        enterFromBar()
        repeat(LONG_COUNT - 1) { composeTestRule.pressFocused(Key.DirectionRight) }
        composeTestRule.pressFocused(Key.DirectionCenter)
        composeTestRule.pressFocused(Key.DirectionRight)
        composeTestRule.pressFocused(Key.DirectionCenter)
        composeTestRule.pressFocused(Key.DirectionDown)
        composeTestRule.pressFocused(Key.DirectionRight)
        composeTestRule.pressFocused(Key.DirectionCenter)
        assertEquals(listOf(FIRST + LONG_COUNT - 1, FIRST + LONG_COUNT), opened)
        assertEquals(listOf("long"), seeAllOpened)
    }

    @Test
    fun `a tile row remembers its tile when focus leaves it and returns`() {
        setHub(listOf(tileRow("tiles", FIRST, SHORT_COUNT), posterRow("posters", FIRST + LONG_COUNT, SHORT_COUNT)))
        enterFromBar()
        composeTestRule.pressFocused(Key.DirectionRight)
        composeTestRule.pressFocused(Key.DirectionDown)
        composeTestRule.pressFocused(Key.DirectionUp)
        composeTestRule.pressFocused(Key.DirectionCenter)
        assertEquals(listOf(FIRST + 1), opened)
    }

    private fun enterFromBar() {
        composeTestRule.onNodeWithTag(BAR).requestFocus()
        composeTestRule.waitForIdle()
        composeTestRule.pressFocused(Key.DirectionDown)
    }

    private fun setHub(rows: List<TvHubRow<TvHubItem>>) {
        composeTestRule.setContent {
            BingeTvTheme {
                Column {
                    Row(Modifier.testTag(BAR).size(BAR_SIZE).focusable()) {}
                    val holder = rememberSaveableStateHolder()
                    if (shown.value) {
                        holder.SaveableStateProvider("hub") {
                            TvExpandingRowsHub(
                                rows = rows,
                                onItemClick = { opened += it },
                                onVisitEnded = { visits += it },
                            )
                        }
                    }
                }
            }
        }
        composeTestRule.waitForIdle()
    }

    private fun posterRow(
        key: String,
        first: Int,
        count: Int,
        seeAll: Boolean = false,
    ) = TvHubRow(
        key = key,
        title = key,
        items = List(count) { title(first + it) },
        onSeeAll = { seeAllOpened += key }.takeIf { seeAll },
    )

    private fun tileRow(
        key: String,
        first: Int,
        count: Int,
        seeAll: Boolean = false,
    ) = posterRow(key, first, count, seeAll).copy(tiles = true)

    private companion object {
        val BAR_SIZE = 20.dp
        const val FIRST = 1
        const val SHORT_COUNT = 3
        const val LONG_COUNT = 12

        fun title(id: Int) = TvHubItem(key = "movie_$id", posterUrl = null, title = "Title $id", rating = null)
    }
}
