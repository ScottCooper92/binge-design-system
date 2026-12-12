package com.binge.designsystem.tv.template

import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import com.binge.designsystem.ErrorKind
import com.binge.designsystem.testing.ShadowMeshSpecification
import com.binge.designsystem.testing.createTakeDownKeyboardComposeRule
import com.binge.designsystem.tv.component.TvFailure
import com.binge.designsystem.tv.testing.LeanbackRule
import com.binge.designsystem.tv.testing.MainThreadImageLoaderRule
import com.binge.designsystem.tv.testing.pressFocused
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

private const val NAME = "Sample Person"
private const val BIOGRAPHY = "A short biography of the sample person."
private const val NO_CREDITS = "No credits are listed."
private val MOVIES = TvHubRow("movies", "Movies", List(3) { credit("movie$it") })
private val SERIES = TvHubRow("series", "Series", List(2) { credit("series$it") })

private fun credit(key: String) = TvHubItem(key = key, title = "Title $key", posterUrl = null, rating = null)

/**
 * The person page as the app hosts it, driven with real keys: entry on the biography, or on the first row when there is none, the
 * biography's reader and Back out of it, ↓ and ↑ between the rows, OK on a credit, and Back closing the page with focus returned to
 * the card that opened it. A person with no credits and a page that failed are held to the same Back.
 */
@RunWith(RobolectricTestRunner::class)
@Config(
    sdk = [34],
    application = android.app.Application::class,
    qualifiers = "w960dp-h540dp-television-xhdpi",
    // The hero draws its backdrop wash through MeshSpecification, which Robolectric has no native for.
    shadows = [ShadowMeshSpecification::class],
)
class TvPersonPageFocusTest {
    @get:Rule
    val composeTestRule = createTakeDownKeyboardComposeRule()

    @get:Rule
    val imageLoaderRule = MainThreadImageLoaderRule()

    @get:Rule
    val leanback = LeanbackRule()

    private val harness = TvHeaderRowsPageHarness(composeTestRule)
    private val clicked = mutableListOf<Triple<String, Int, String>>()
    private var retries = 0

    @Test
    fun `entry lands on the biography`() {
        setPage()
        composeTestRule.onNode(hasText(BIOGRAPHY) and isFocused()).assertExists()
    }

    @Test
    fun `with no biography entry lands on the first row`() {
        setPage(biography = null)
        composeTestRule.onNode(hasText(BIOGRAPHY)).assertDoesNotExist()
        composeTestRule.onNode(isFocused()).assertExists()
        composeTestRule.pressFocused(Key.DirectionCenter)
        assertEquals(listOf(Triple("movies", 0, "movie0")), clicked)
    }

    @Test
    fun `down and up move between the biography and the rows`() {
        setPage()
        composeTestRule.pressFocused(Key.DirectionDown)
        composeTestRule.onNode(hasText(BIOGRAPHY) and isFocused()).assertDoesNotExist()
        composeTestRule.pressFocused(Key.DirectionCenter)
        assertEquals("movies", clicked.single().first)

        composeTestRule.pressFocused(Key.DirectionDown)
        composeTestRule.pressFocused(Key.DirectionCenter)
        assertEquals("series", clicked.last().first)

        composeTestRule.pressFocused(Key.DirectionUp)
        composeTestRule.pressFocused(Key.DirectionUp)
        composeTestRule.onNode(hasText(BIOGRAPHY) and isFocused()).assertExists()
    }

    @Test
    fun `right steps through the credits of a row and OK opens the one it is on`() {
        setPage()
        composeTestRule.pressFocused(Key.DirectionDown)
        composeTestRule.pressFocused(Key.DirectionRight)
        composeTestRule.pressFocused(Key.DirectionCenter)
        assertEquals(Triple("movies", 1, "movie1"), clicked.single())
    }

    @Test
    fun `OK on the biography opens the reader and Back closes only the reader`() {
        setPage()
        assertEquals(1, composeTestRule.onAllNodesWithText(NAME).fetchSemanticsNodes().size)
        composeTestRule.pressFocused(Key.DirectionCenter)
        assertEquals(2, composeTestRule.onAllNodesWithText(NAME).fetchSemanticsNodes().size)

        harness.pressBack()

        assertEquals(1, composeTestRule.onAllNodesWithText(NAME).fetchSemanticsNodes().size)
        assertTrue(harness.open)
        composeTestRule.onNode(hasText(BIOGRAPHY) and isFocused()).assertExists()
    }

    @Test
    fun `Back closes the page and returns focus to the card that opened it`() {
        setPage()
        composeTestRule.pressFocused(Key.DirectionDown)

        harness.pressBack()

        assertFalse(harness.open)
        composeTestRule.onNodeWithTag(OPENER).assertIsFocused()
        assertEquals(0, harness.systemBacks)
    }

    @Test
    fun `a person with no credits keeps the biography focused, shows the message and closes on Back`() {
        setPage(credits = emptyList())
        composeTestRule.onNodeWithText(NO_CREDITS).assertExists()
        composeTestRule.onNode(hasText(BIOGRAPHY) and isFocused()).assertExists()
        composeTestRule.pressFocused(Key.DirectionDown)
        composeTestRule.onNode(hasText(BIOGRAPHY) and isFocused()).assertExists()

        harness.pressBack()

        assertFalse(harness.open)
        composeTestRule.onNodeWithTag(OPENER).assertIsFocused()
    }

    @Test
    fun `a person with no credits and no biography is a page with Back alone`() {
        setPage(biography = null, credits = emptyList())
        composeTestRule.onNodeWithText(NO_CREDITS).assertExists()

        harness.pressBack()

        assertFalse(harness.open)
        composeTestRule.onNodeWithTag(OPENER).assertIsFocused()
    }

    @Test
    fun `a failed page focuses its retry, OK retries and Back closes`() {
        harness.setPage { closer ->
            TvPersonPage(
                state = TvPersonPageState.Failed(TvFailure(ErrorKind.Network)) { retries++ },
                closer = closer,
                extras = { null },
                onNeedExtras = {},
                onCreditClick = { _, _, _ -> },
            )
        }
        composeTestRule.onNode(isFocused()).assertExists()
        composeTestRule.pressFocused(Key.DirectionCenter)
        assertEquals(1, retries)

        harness.pressBack()

        assertFalse(harness.open)
        composeTestRule.onNodeWithTag(OPENER).assertIsFocused()
    }

    @Test
    fun `Back while the page loads closes it and returns focus to the card that opened it`() {
        harness.setPage { closer ->
            TvPersonPage(
                state = TvPersonPageState.Loading,
                closer = closer,
                onCreditClick = { _, _, _ -> },
                extras = { null },
                onNeedExtras = {},
            )
        }

        harness.pressBack()

        assertFalse(harness.open)
        composeTestRule.onNodeWithTag(OPENER).assertIsFocused()
        assertEquals(0, harness.systemBacks)
    }

    private fun setPage(biography: String? = BIOGRAPHY, credits: List<TvHubRow<TvHubItem>> = listOf(MOVIES, SERIES)) {
        harness.setPage { closer ->
            TvPersonPage(
                state = TvPersonPageState.Ready(TvPersonProfile(NAME, biography = biography), credits, NO_CREDITS),
                closer = closer,
                extras = { null },
                onNeedExtras = {},
                onCreditClick = { row, index, item -> clicked += Triple(row, index, item.key) },
            )
        }
    }
}
