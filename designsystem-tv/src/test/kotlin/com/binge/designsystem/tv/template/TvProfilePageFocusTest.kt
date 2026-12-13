package com.binge.designsystem.tv.template

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import com.binge.designsystem.ErrorKind
import com.binge.designsystem.testing.InMemoryStateRestorationTester
import com.binge.designsystem.testing.createTakeDownKeyboardComposeRule
import com.binge.designsystem.tv.component.TvFailure
import com.binge.designsystem.tv.focus.rememberTvOverlayCloser
import com.binge.designsystem.tv.nav.LocalTvHostedAsOverlay
import com.binge.designsystem.tv.testing.LeanbackRule
import com.binge.designsystem.tv.testing.MainThreadImageLoaderRule
import com.binge.designsystem.tv.testing.pressFocused
import com.binge.designsystem.tv.theme.BingeTvTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

private const val NAME = "Sample User"
private const val SETTINGS = "Your settings"
private const val SWITCH = "Switch user"
private const val NO_ROWS = "Nothing to show here."
private val REQUESTS = TvHubRow("requests", "Requests", List(3) { item("request$it") })
private val WATCHED = TvHubRow("watched", "Watched", List(2) { item("watched$it") })

private fun item(key: String) = TvHubItem(key = key, title = "Title $key", posterUrl = null, rating = null)

/**
 * The profile page as the app hosts it, driven with real keys: the first arrival on the first button, or on the first row when there is
 * none, or nowhere when there is neither; ↑ from the first row to the button; meters and stats that are never a stop and read as one
 * item each; Back closing the page with focus returned to what opened it; and a page rebuilt after something opened over it returning
 * to the button or the title that opened it.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = android.app.Application::class, qualifiers = "w960dp-h540dp-television-xhdpi")
class TvProfilePageFocusTest {
    @get:Rule
    val composeTestRule = createTakeDownKeyboardComposeRule()

    @get:Rule
    val imageLoaderRule = MainThreadImageLoaderRule()

    @get:Rule
    val leanback = LeanbackRule()

    private val harness = TvHeaderRowsPageHarness(composeTestRule)
    private val clicked = mutableListOf<Triple<String, Int, String>>()
    private val actionClicks = mutableListOf<String>()
    private var retries = 0
    private var meterValue by mutableStateOf("3 of 10 left this week")

    private val actions = listOf(
        TvProfileAction(SETTINGS, Icons.Filled.Settings) { actionClicks += SETTINGS },
        TvProfileAction(SWITCH, Icons.Filled.Person) { actionClicks += SWITCH },
    )

    private fun profile(actions: List<TvProfileAction> = this.actions) =
        TvProfile(
            name = NAME,
            lines = listOf("Administrator", "sample@example.com"),
            meters = listOf(
                TvProfileMeter("Movie requests", meterValue, fraction = 0.7f),
                TvProfileMeter("Series requests", "Unlimited"),
            ),
            stats = listOf(TvProfileStat("48", "Requests"), TvProfileStat("1.5k", "Watched")),
            actions = actions,
        )

    private fun setPage(actions: List<TvProfileAction> = this.actions, rows: List<TvHubRow<TvHubItem>> = listOf(REQUESTS, WATCHED)) {
        harness.setPage { closer ->
            TvProfilePage(
                state = TvProfilePageState.Ready(profile(actions), rows, NO_ROWS),
                closer = closer,
                extras = { null },
                onNeedExtras = {},
                onItemClick = { row, index, item -> clicked += Triple(row, index, item.key) },
            )
        }
    }

    private fun assertActionFocused(label: String) {
        composeTestRule.onNode(hasText(label) and isFocused()).assertExists()
    }

    @Test
    fun `arrival is the first button`() {
        setPage()
        assertActionFocused(SETTINGS)
        composeTestRule.pressFocused(Key.DirectionCenter)
        assertEquals(listOf(SETTINGS), actionClicks)
    }

    @Test
    fun `with no buttons arrival is the first row`() {
        setPage(actions = emptyList())
        composeTestRule.onNode(isFocused()).assertExists()
        composeTestRule.pressFocused(Key.DirectionCenter)
        assertEquals(listOf(Triple("requests", 0, "request0")), clicked)
    }

    @Test
    fun `with neither a button nor a row nothing takes focus and Back closes the page`() {
        setPage(actions = emptyList(), rows = emptyList())
        composeTestRule.onNodeWithText(NO_ROWS).assertExists()
        composeTestRule.onAllNodes(isFocused()).assertCountEquals(0)

        harness.pressBack()

        assertFalse(harness.open)
        composeTestRule.onNodeWithTag(OPENER).assertIsFocused()
    }

    @Test
    fun `right steps between the buttons and down reaches the first row`() {
        setPage()
        composeTestRule.pressFocused(Key.DirectionRight)
        assertActionFocused(SWITCH)
        composeTestRule.pressFocused(Key.DirectionDown)
        composeTestRule.pressFocused(Key.DirectionCenter)
        assertEquals(listOf(Triple("requests", 0, "request0")), clicked)
    }

    @Test
    fun `up from the first row goes to the first button`() {
        setPage()
        composeTestRule.pressFocused(Key.DirectionDown)
        composeTestRule.onNode(hasText(SETTINGS) and isFocused()).assertDoesNotExist()

        composeTestRule.pressFocused(Key.DirectionUp)

        assertActionFocused(SETTINGS)
    }

    @Test
    fun `up from the first row with no button stays on the row`() {
        setPage(actions = emptyList())

        composeTestRule.pressFocused(Key.DirectionUp)

        composeTestRule.onNode(isFocused()).assertExists()
        composeTestRule.pressFocused(Key.DirectionCenter)
        assertEquals(listOf(Triple("requests", 0, "request0")), clicked)
    }

    @Test
    fun `up from the first row lands on the button last held`() {
        setPage()
        composeTestRule.pressFocused(Key.DirectionRight)
        composeTestRule.pressFocused(Key.DirectionDown)

        composeTestRule.pressFocused(Key.DirectionUp)

        assertActionFocused(SWITCH)
    }

    @Test
    fun `a change to the profile does not take focus back to the first button`() {
        setPage()
        composeTestRule.pressFocused(Key.DirectionRight)
        assertActionFocused(SWITCH)

        meterValue = "2 of 10 left this week"
        composeTestRule.waitForIdle()

        assertActionFocused(SWITCH)
    }

    @Test
    fun `meters and stats are not focus stops and each reads as one item`() {
        setPage()
        composeTestRule.onAllNodes(hasText("Movie requests") and hasText("3 of 10 left this week")).assertCountEquals(1)
        composeTestRule.onAllNodes(hasText("Series requests") and hasText("Unlimited")).assertCountEquals(1)
        composeTestRule.onAllNodes(hasText("48") and hasText("Requests")).assertCountEquals(1)
        composeTestRule.onAllNodes(hasText("1.5k") and hasText("Watched")).assertCountEquals(1)
        composeTestRule.onAllNodes(hasText("Movie requests") and hasClickAction()).assertCountEquals(0)
        composeTestRule.onAllNodes(hasText("48") and SemanticsMatcher.keyIsDefined(SemanticsProperties.Focused)).assertCountEquals(0)
        composeTestRule
            .onAllNodes(hasText("Movie requests") and SemanticsMatcher.keyIsDefined(SemanticsProperties.Focused))
            .assertCountEquals(0)
    }

    @Test
    fun `Back closes the page and returns focus to what opened it`() {
        setPage()
        composeTestRule.pressFocused(Key.DirectionDown)

        harness.pressBack()

        assertFalse(harness.open)
        composeTestRule.onNodeWithTag(OPENER).assertIsFocused()
        assertEquals(0, harness.systemBacks)
    }

    @Test
    fun `a page rebuilt after something opened over it returns to the button that opened it`() {
        val tester = InMemoryStateRestorationTester(composeTestRule)
        tester.setContent { HostedPage() }
        composeTestRule.waitForIdle()
        composeTestRule.pressFocused(Key.DirectionRight)
        assertActionFocused(SWITCH)

        tester.emulateSavedInstanceStateRestore()
        composeTestRule.waitForIdle()

        assertActionFocused(SWITCH)
    }

    @Test
    fun `a page rebuilt after something opened over it returns to the title that opened it`() {
        val tester = InMemoryStateRestorationTester(composeTestRule)
        tester.setContent { HostedPage() }
        composeTestRule.waitForIdle()
        composeTestRule.pressFocused(Key.DirectionDown)
        composeTestRule.pressFocused(Key.DirectionRight)

        tester.emulateSavedInstanceStateRestore()
        composeTestRule.waitForIdle()
        composeTestRule.pressFocused(Key.DirectionCenter)

        assertEquals(listOf(Triple("requests", 1, "request1")), clicked)
    }

    @Test
    fun `a failed page focuses its retry, OK retries and Back closes`() {
        harness.setPage { closer ->
            TvProfilePage(
                state = TvProfilePageState.Failed(TvFailure(ErrorKind.Network)) { retries++ },
                closer = closer,
                extras = { null },
                onNeedExtras = {},
                onItemClick = { _, _, _ -> },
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
    fun `Back while the page loads closes it and returns focus to what opened it`() {
        harness.setPage { closer ->
            TvProfilePage(
                state = TvProfilePageState.Loading(),
                closer = closer,
                extras = { null },
                onNeedExtras = {},
                onItemClick = { _, _, _ -> },
            )
        }
        composeTestRule.onAllNodes(isFocused()).assertCountEquals(0)

        harness.pressBack()

        assertFalse(harness.open)
        composeTestRule.onNodeWithTag(OPENER).assertIsFocused()
        assertEquals(0, harness.systemBacks)
    }

    @androidx.compose.runtime.Composable
    private fun HostedPage() {
        CompositionLocalProvider(LocalTvHostedAsOverlay provides true) {
            BingeTvTheme(reduceMotion = true) {
                val closer = rememberTvOverlayCloser(restoreTo = null) {}
                TvProfilePage(
                    state = TvProfilePageState.Ready(profile(), listOf(REQUESTS, WATCHED), NO_ROWS),
                    closer = closer,
                    extras = { null },
                    onNeedExtras = {},
                    onItemClick = { row, index, item -> clicked += Triple(row, index, item.key) },
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }
    }
}
