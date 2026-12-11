package com.binge.designsystem.tv.template

import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.dp
import com.binge.designsystem.component.HeroItem
import com.binge.designsystem.testing.createTakeDownKeyboardComposeRule
import com.binge.designsystem.tv.testing.LeanbackRule
import com.binge.designsystem.tv.testing.MainThreadImageLoaderRule
import com.binge.designsystem.tv.theme.BingeTvTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * The hub draws the extras the app hands it and asks, by key, for the ones it lacks: when a row is open on a title or the hero is on a
 * slide. It never asks again for a key that has extras, and it keeps none of its own.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = android.app.Application::class, qualifiers = "w960dp-h540dp-television-xhdpi")
class TvExpandingExtrasRequestTest {
    @get:Rule
    val composeTestRule = createTakeDownKeyboardComposeRule()

    @get:Rule
    val imageLoaderRule = MainThreadImageLoaderRule()

    @get:Rule
    val leanback = LeanbackRule()

    private val held = mutableStateMapOf<String, TvTitleExtras>()
    private val requested = mutableListOf<String>()

    private fun setRows() {
        composeTestRule.setContent {
            BingeTvTheme {
                Column {
                    Row(Modifier.size(BAR_SIZE).focusable()) {}
                    TvExpandingRowsHub(
                        rows = listOf(TvHubRow(key = "row", title = "Row", items = List(COUNT) { title(FIRST + it) })),
                        item = { it },
                        onItemClick = {},
                        onRowItemClick = { _, _ -> },
                        extras = { held[it] },
                        onNeedExtras = { requested += it },
                    )
                }
            }
        }
        composeTestRule.waitForIdle()
    }

    private fun setHero() {
        composeTestRule.setContent {
            BingeTvTheme {
                TvExpandingRowsHub(
                    rows = emptyList<TvHubRow<TvHubItem>>(),
                    item = { it },
                    onItemClick = {},
                    onRowItemClick = { _, _ -> },
                    extras = { held[it] },
                    onNeedExtras = { requested += it },
                    heroItems = listOf(
                        HeroItem(id = 1, imageUrl = null, title = "First", rating = 7f),
                        HeroItem(id = 2, imageUrl = null, title = "Second", rating = 7f),
                        HeroItem(id = 3, imageUrl = null, title = "Third", rating = 7f),
                    ),
                )
            }
        }
        composeTestRule.waitForIdle()
    }

    @Test
    fun `a row asks for the open title and the next two when the app has none`() {
        setRows()
        assertEquals(listOf("movie_1", "movie_2", "movie_3"), requested)
    }

    @Test
    fun `a title the app already has extras for is never asked for`() {
        held["movie_1"] = TvTitleExtras(logoUrl = null, certification = "PG-13")
        held["movie_2"] = TvTitleExtras(logoUrl = null, certification = "R")
        setRows()
        assertEquals(listOf("movie_3"), requested)
    }

    @Test
    fun `a row draws the extras the app provides for the open title`() {
        held["movie_1"] = TvTitleExtras(logoUrl = null, certification = "PG-13")
        setRows()
        composeTestRule.onNodeWithText("PG-13").assertExists()
    }

    @Test
    fun `extras that land later are drawn and not asked for again`() {
        setRows()
        val before = requested.toList()

        held["movie_1"] = TvTitleExtras(logoUrl = null, certification = "NC-17")
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("NC-17").assertExists()
        assertEquals(before, requested)
    }

    @Test
    fun `the hero asks for its slide and the next by key, and draws what it is given`() {
        held["hero_1"] = TvTitleExtras(logoUrl = null, certification = null, overview = "First copy")
        setHero()
        composeTestRule.onNodeWithText("First copy").assertExists()
        assertEquals(listOf("hero_2"), requested)
    }

    @Test
    fun `the hero asks for both when the app has neither`() {
        setHero()
        assertEquals(listOf("hero_1", "hero_2"), requested)
    }

    private companion object {
        val BAR_SIZE = 20.dp
        const val FIRST = 1
        const val COUNT = 5

        fun title(id: Int) = TvHubItem(key = "movie_$id", posterUrl = null, title = "Title $id", rating = 7.5f, year = "2024")
    }
}
