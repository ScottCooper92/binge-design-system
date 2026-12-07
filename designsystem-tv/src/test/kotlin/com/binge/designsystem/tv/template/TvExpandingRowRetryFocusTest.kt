package com.binge.designsystem.tv.template

import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.hasContentDescription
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
private const val LOADED = 3
private const val MORE = 5

/**
 * A hub row whose next page failed ends in a retry card, in place: a step right from the last loaded title reaches it, OK asks the caller to
 * retry, and when the caller answers with more titles the row carries on from where it was. Driven with real keys. A row that has not failed
 * ends where it always did.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = android.app.Application::class, qualifiers = "w960dp-h540dp-television-xhdpi")
class TvExpandingRowRetryFocusTest {
    @get:Rule
    val composeTestRule = createTakeDownKeyboardComposeRule()

    @get:Rule
    val imageLoaderRule = MainThreadImageLoaderRule()

    @get:Rule
    val leanback = LeanbackRule()

    private val opened = mutableListOf<Int>()
    private var retries = 0
    private val loaded = mutableStateOf(LOADED)
    private val failed = mutableStateOf(true)

    @Test
    fun `a step right from the last loaded title reaches the retry card, and OK retries once rather than opening a title`() {
        setHub()
        enterFromBar()
        repeat(LOADED) { composeTestRule.pressFocused(Key.DirectionRight) }
        composeTestRule.onNode(hasContentDescription("Couldn't load more. Try again")).assertExists()
        composeTestRule.pressFocused(Key.DirectionCenter)

        assertEquals(1, retries)
        assertEquals(emptyList<Int>(), opened)
    }

    @Test
    fun `the row stops at the card, and stepping back from it lands on the last loaded title`() {
        setHub()
        enterFromBar()
        repeat(LOADED + 3) { composeTestRule.pressFocused(Key.DirectionRight) }
        composeTestRule.pressFocused(Key.DirectionLeft)
        composeTestRule.pressFocused(Key.DirectionCenter)

        assertEquals(listOf(FIRST + LOADED - 1), opened)
        assertEquals(0, retries)
    }

    @Test
    fun `once the caller answers with more titles the row resumes from the last loaded one`() {
        setHub()
        enterFromBar()
        repeat(LOADED) { composeTestRule.pressFocused(Key.DirectionRight) }
        composeTestRule.pressFocused(Key.DirectionCenter)

        // The caller loads the page again, and it arrives.
        loaded.value = MORE
        failed.value = false
        composeTestRule.waitForIdle()
        composeTestRule.pressFocused(Key.DirectionRight)
        composeTestRule.pressFocused(Key.DirectionCenter)

        assertEquals(1, retries)
        assertEquals(listOf(FIRST + LOADED), opened)
    }

    @Test
    fun `when the retry is answered with no more titles the row is back on its last title`() {
        setHub()
        enterFromBar()
        repeat(LOADED) { composeTestRule.pressFocused(Key.DirectionRight) }
        composeTestRule.pressFocused(Key.DirectionCenter)

        failed.value = false
        composeTestRule.waitForIdle()
        composeTestRule.pressFocused(Key.DirectionCenter)

        assertEquals(listOf(FIRST + LOADED - 1), opened)
    }

    @Test
    fun `a row that has not failed ends at its last title, as it always did`() {
        failed.value = false
        setHub()
        enterFromBar()
        repeat(LOADED + 3) { composeTestRule.pressFocused(Key.DirectionRight) }
        composeTestRule.pressFocused(Key.DirectionCenter)

        assertEquals(listOf(FIRST + LOADED - 1), opened)
        assertEquals(0, retries)
        composeTestRule.onNode(hasContentDescription("Couldn't load more. Try again")).assertDoesNotExist()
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
                    Row(Modifier.testTag(BAR).size(20.dp).focusable()) {}
                    TvExpandingRowsHub(
                        rows =
                            listOf(
                                TvHubRow(key = "popular", title = "Popular", items = List(LOADED) { title(FIRST + it) }),
                            ),
                        onItemClick = { opened += it },
                        rowPages = { key ->
                            if (key != "popular") return@TvExpandingRowsHub null
                            val count = loaded.value
                            TvRowPages(
                                count = count,
                                endReached = false,
                                failure = if (failed.value) TvRowPagesFailure(onRetry = { retries++ }) else null,
                            ) { index -> if (index < count) title(FIRST + index) else null }
                        },
                    )
                }
            }
        }
        composeTestRule.waitForIdle()
    }

    private companion object {
        const val FIRST = 1

        fun title(id: Int) = TvHubItem(key = "movie_$id", posterUrl = null, title = "Title $id", rating = null)
    }
}
