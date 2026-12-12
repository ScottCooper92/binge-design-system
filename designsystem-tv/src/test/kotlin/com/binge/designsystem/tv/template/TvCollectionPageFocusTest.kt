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

private const val NAME = "Sample Collection"
private const val OVERVIEW = "A short overview of the sample collection."
private const val NO_PARTS = "No titles are listed."

private fun part(index: Int) = TvHubItem(key = "part$index", title = "Part $index", posterUrl = null, rating = null)

/**
 * The collection page as the app hosts it, driven with real keys: entry on the overview, or on the row when there is none, the
 * overview's reader and Back out of it, stepping through the titles in the order given, a collection of one, and Back closing the
 * page with focus returned to the card that opened it.
 */
@RunWith(RobolectricTestRunner::class)
@Config(
    sdk = [34],
    application = android.app.Application::class,
    qualifiers = "w960dp-h540dp-television-xhdpi",
    // The hero draws its backdrop wash through MeshSpecification, which Robolectric has no native for.
    shadows = [ShadowMeshSpecification::class],
)
class TvCollectionPageFocusTest {
    @get:Rule
    val composeTestRule = createTakeDownKeyboardComposeRule()

    @get:Rule
    val imageLoaderRule = MainThreadImageLoaderRule()

    @get:Rule
    val leanback = LeanbackRule()

    private val harness = TvHeaderRowsPageHarness(composeTestRule)
    private val clicked = mutableListOf<Pair<Int, String>>()
    private var retries = 0

    @Test
    fun `entry lands on the overview and down reaches the row`() {
        setPage()
        composeTestRule.onNode(hasText(OVERVIEW) and isFocused()).assertExists()
        composeTestRule.pressFocused(Key.DirectionDown)
        composeTestRule.pressFocused(Key.DirectionCenter)
        assertEquals(listOf(0 to "part0"), clicked)
    }

    @Test
    fun `with no overview entry lands on the row`() {
        setPage(overview = null)
        composeTestRule.onNode(hasText(OVERVIEW)).assertDoesNotExist()
        composeTestRule.pressFocused(Key.DirectionCenter)
        assertEquals(listOf(0 to "part0"), clicked)
    }

    @Test
    fun `right steps through the titles in the order given`() {
        setPage(overview = null, parts = 3)
        composeTestRule.pressFocused(Key.DirectionRight)
        composeTestRule.pressFocused(Key.DirectionRight)
        composeTestRule.pressFocused(Key.DirectionCenter)
        assertEquals(listOf(2 to "part2"), clicked)
    }

    @Test
    fun `a collection of one has a title to open and nowhere to step`() {
        setPage(overview = null, parts = 1)
        composeTestRule.pressFocused(Key.DirectionRight)
        composeTestRule.pressFocused(Key.DirectionLeft)
        composeTestRule.pressFocused(Key.DirectionCenter)
        assertEquals(listOf(0 to "part0"), clicked)
    }

    @Test
    fun `OK on the overview opens the reader and Back closes only the reader`() {
        setPage()
        assertEquals(1, composeTestRule.onAllNodesWithText(NAME).fetchSemanticsNodes().size)
        composeTestRule.pressFocused(Key.DirectionCenter)
        assertEquals(2, composeTestRule.onAllNodesWithText(NAME).fetchSemanticsNodes().size)

        harness.pressBack()

        assertEquals(1, composeTestRule.onAllNodesWithText(NAME).fetchSemanticsNodes().size)
        assertTrue(harness.open)
        composeTestRule.onNode(hasText(OVERVIEW) and isFocused()).assertExists()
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
    fun `a collection with no titles shows the message and closes on Back`() {
        setPage(parts = 0)
        composeTestRule.onNodeWithText(NO_PARTS).assertExists()
        composeTestRule.onNode(hasText(OVERVIEW) and isFocused()).assertExists()

        harness.pressBack()

        assertFalse(harness.open)
        composeTestRule.onNodeWithTag(OPENER).assertIsFocused()
    }

    @Test
    fun `a failed page focuses its retry, OK retries and Back closes`() {
        harness.setPage { closer ->
            TvCollectionPage(
                state = TvCollectionPageState.Failed(TvFailure(ErrorKind.Network)) { retries++ },
                closer = closer,
                extras = { null },
                onNeedExtras = {},
                onPartClick = { _, _ -> },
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
            TvCollectionPage(
                state = TvCollectionPageState.Loading,
                closer = closer,
                onPartClick = { _, _ -> },
                extras = { null },
                onNeedExtras = {},
            )
        }

        harness.pressBack()

        assertFalse(harness.open)
        composeTestRule.onNodeWithTag(OPENER).assertIsFocused()
        assertEquals(0, harness.systemBacks)
    }

    private fun setPage(overview: String? = OVERVIEW, parts: Int = 3) {
        harness.setPage { closer ->
            TvCollectionPage(
                state = TvCollectionPageState.Ready(
                    TvCollectionDetail(name = NAME, overview = overview, partsHeading = "Parts", parts = List(parts) { part(it) }),
                    noPartsMessage = NO_PARTS,
                ),
                closer = closer,
                extras = { null },
                onNeedExtras = {},
                onPartClick = { index, item -> clicked += index to item.key },
            )
        }
    }
}
