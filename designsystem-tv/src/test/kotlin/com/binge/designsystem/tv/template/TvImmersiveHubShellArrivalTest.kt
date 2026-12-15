package com.binge.designsystem.tv.template

import android.app.Application
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Tv
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotFocused
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.unit.dp
import androidx.navigationevent.DirectNavigationEventInput
import androidx.navigationevent.NavigationEvent
import androidx.navigationevent.NavigationEventDispatcher
import androidx.navigationevent.NavigationEventDispatcherOwner
import androidx.navigationevent.OnBackCompletedFallback
import androidx.navigationevent.compose.LocalNavigationEventDispatcherOwner
import com.binge.designsystem.testing.createTakeDownKeyboardComposeRule
import com.binge.designsystem.tv.focus.TvOverlayArrivalFocusEffect
import com.binge.designsystem.tv.focus.tvClickable
import com.binge.designsystem.tv.nav.TvNavItem
import com.binge.designsystem.tv.nav.TvTopBarScaffold
import com.binge.designsystem.tv.nav.TvTopBarSlots
import com.binge.designsystem.tv.testing.LeanbackRule
import com.binge.designsystem.tv.testing.pressFocused
import com.binge.designsystem.tv.theme.BingeTvTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

private const val REQUESTS = "Requests"
private const val ISSUES = "Issues"
private const val RETRY = "Try again"
private const val ITEMS_PER_ROW = 3
private val CARD_WIDTH = 48.dp

/**
 * A tab whose page is [TvImmersiveHub] takes focus when the tab is chosen, through the real [TvTopBarScaffold]: the hub's entry target
 * claims the arrival the shell owes, whether its rows are there at once or land later, a Down then goes on into the page, coming back
 * to the tab lands on the card it was left on, and a failed first row lands on its retry.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = Application::class, qualifiers = "w960dp-h540dp-television-xhdpi")
class TvImmersiveHubShellArrivalTest {
    @get:Rule(order = 0)
    val leanback = LeanbackRule()

    @get:Rule(order = 1)
    val composeTestRule = createTakeDownKeyboardComposeRule()

    private val selected = mutableStateOf<Any>(REQUESTS)
    private val issuesRows = mutableStateOf(listOf(row("a", 0), row("b", 10)))
    private var retries = 0
    private val overlay = mutableStateOf(false)
    private val dispatcher = NavigationEventDispatcher(OnBackCompletedFallback {})
    private val backInput = DirectNavigationEventInput().also { dispatcher.addInput(it) }

    private fun pressBack() {
        composeTestRule.runOnUiThread {
            backInput.backStarted(NavigationEvent(touchX = 0f, touchY = 0f, progress = 0f, swipeEdge = NavigationEvent.EDGE_NONE))
            backInput.backCompleted()
        }
        composeTestRule.waitForIdle()
    }

    private fun row(key: String, firstId: Int) = TvHubRow(key = key, title = key, items = List(ITEMS_PER_ROW) { firstId + it })

    private fun pending(key: String) = TvHubRow<Int>(key = key, title = key, items = emptyList(), isLoading = true)

    private fun failed(key: String) =
        TvHubRow<Int>(key = key, title = key, items = emptyList(), failure = TvHubRowFailure("Could not load.", RETRY) { retries++ })

    @Test
    fun `OK on a tab whose rows are there focuses the first card, and one Down goes to the next row`() {
        setShell()
        chooseIssues()
        composeTestRule.onNodeWithTag("card-0").assertIsFocused()
        composeTestRule.pressFocused(Key.DirectionDown)
        composeTestRule.onNodeWithTag("card-10").assertIsFocused()
    }

    @Test
    fun `OK on the tab selected at launch, before any switch, focuses its first card`() {
        setShell()
        composeTestRule.onNodeWithTag("requests-card-100").assertIsFocused()
        composeTestRule.pressFocused(Key.DirectionUp)
        composeTestRule.onNodeWithContentDescription(REQUESTS).assertIsFocused()
        composeTestRule.pressFocused(Key.DirectionCenter)
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("requests-card-100").assertIsFocused()
    }

    @Test
    fun `OK on the selected tab after a switch focuses its content again`() {
        setShell()
        chooseIssues()
        composeTestRule.pressFocused(Key.DirectionUp)
        composeTestRule.onNodeWithContentDescription(ISSUES).assertIsFocused()
        composeTestRule.pressFocused(Key.DirectionCenter)
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("card-0").assertIsFocused()
    }

    @Test
    fun `OK on a tab whose rows land later focuses the first card when it arrives`() {
        issuesRows.value = listOf(pending("a"), pending("b"))
        setShell()
        chooseIssues()

        issuesRows.value = listOf(row("a", 0), pending("b"))
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("card-0").assertIsFocused()

        issuesRows.value = listOf(row("a", 0), row("b", 10))
        composeTestRule.waitForIdle()
        composeTestRule.pressFocused(Key.DirectionDown)
        composeTestRule.onNodeWithTag("card-10").assertIsFocused()
    }

    @Test
    fun `a direction key pressed before the rows land is the user's choice and keeps focus where it is`() {
        issuesRows.value = listOf(pending("a"))
        setShell()
        chooseIssues()
        composeTestRule.pressFocused(Key.DirectionRight)

        issuesRows.value = listOf(row("a", 0))
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("card-0").assertIsNotFocused()
    }

    @Test
    fun `coming back to the tab lands on the card it was left on`() {
        setShell()
        chooseIssues()
        composeTestRule.pressFocused(Key.DirectionDown)
        composeTestRule.pressFocused(Key.DirectionRight)
        composeTestRule.onNodeWithTag("card-11").assertIsFocused()

        // Bar entry lands on the selected tab, which is Issues: Left then OK goes to Requests, Right then OK comes back.
        composeTestRule.onNodeWithContentDescription(ISSUES).requestFocus()
        composeTestRule.pressFocused(Key.DirectionLeft)
        composeTestRule.pressFocused(Key.DirectionCenter)
        composeTestRule.onNodeWithTag("requests-card-100").assertIsFocused()

        composeTestRule.onNodeWithContentDescription(REQUESTS).requestFocus()
        composeTestRule.pressFocused(Key.DirectionRight)
        composeTestRule.pressFocused(Key.DirectionCenter)
        composeTestRule.onNodeWithTag("card-11").assertIsFocused()
    }

    @Test
    fun `a failed first row lands on its retry`() {
        issuesRows.value = listOf(failed("a"), row("b", 10))
        setShell()
        chooseIssues()

        composeTestRule.onNodeWithText(RETRY).assertIsFocused()
    }

    @Test
    fun `back from a title opened over the shell lands on the card it was opened from`() {
        setShell()
        chooseIssues()
        composeTestRule.pressFocused(Key.DirectionDown)
        composeTestRule.onNodeWithTag("card-10").assertIsFocused()

        // The caller opens a page over the whole shell: it takes focus, and the hub is told it is up.
        composeTestRule.runOnUiThread { overlay.value = true }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("title-page").assertIsFocused()

        composeTestRule.runOnUiThread { overlay.value = false }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("card-10").assertIsFocused()
    }

    @Test
    fun `back on a tab off home goes home and leaves the home tab focused`() {
        setShell()
        chooseIssues()
        composeTestRule.onNodeWithTag("card-0").assertIsFocused()

        pressBack()
        composeTestRule.onNodeWithContentDescription(ISSUES).assertIsFocused()
        pressBack()

        composeTestRule.onNodeWithContentDescription(REQUESTS).assertIsFocused()
    }

    private fun chooseIssues() {
        // The bar routes entry to the tab last left, so a request on Issues would land on Requests: arrive on Requests, then move.
        composeTestRule.onNodeWithContentDescription(REQUESTS).requestFocus()
        composeTestRule.waitForIdle()
        composeTestRule.pressFocused(Key.DirectionRight)
        composeTestRule.onNodeWithContentDescription(ISSUES).assertIsFocused()
        composeTestRule.pressFocused(Key.DirectionCenter)
        composeTestRule.waitForIdle()
    }

    private fun setShell() {
        val owner = object : NavigationEventDispatcherOwner {
            override val navigationEventDispatcher = dispatcher
        }
        composeTestRule.setContent {
            CompositionLocalProvider(LocalNavigationEventDispatcherOwner provides owner) {
                BingeTvTheme {
                    val content = remember { FocusRequester() }
                    val holder = rememberSaveableStateHolder()
                    var selectedKey by selected
                    val titleFocus = remember { FocusRequester() }
                    Box(Modifier.fillMaxSize()) {
                        TvTopBarScaffold(
                            slots =
                                TvTopBarSlots(
                                    header = TvNavItem("account", "Account", Icons.Filled.Person),
                                    items =
                                        listOf(
                                            TvNavItem(REQUESTS, REQUESTS, Icons.Filled.Movie),
                                            TvNavItem(ISSUES, ISSUES, Icons.Filled.Tv),
                                        ),
                                    footer = TvNavItem("settings", "Settings", Icons.Filled.Settings),
                                ),
                            selectedKey = selectedKey,
                            homeKey = REQUESTS,
                            onSelect = { selectedKey = it },
                            contentDepth = 1,
                            onGoHome = { selectedKey = REQUESTS },
                            overlayOpen = overlay.value,
                            contentFocusRequester = content,
                        ) {
                            holder.SaveableStateProvider(selectedKey) {
                                if (selectedKey == REQUESTS) {
                                    Hub(listOf(row("r", 100)), idPrefix = "requests-")
                                } else {
                                    Hub(issuesRows.value, idPrefix = "")
                                }
                            }
                        }
                        if (overlay.value) {
                            TvOverlayArrivalFocusEffect(titleFocus)
                            Box(
                                Modifier
                                    .fillMaxSize()
                                    .focusRequester(titleFocus)
                                    .testTag("title-page")
                                    .focusable(),
                            )
                        }
                    }
                }
            }
        }
        composeTestRule.waitForIdle()
    }

    @Composable
    private fun Hub(rows: List<TvHubRow<Int>>, idPrefix: String) {
        TvImmersiveHub(
            rows = rows,
            itemId = { it },
            cardWidth = CARD_WIDTH,
            onItemClick = {},
            artwork = { Box(Modifier.fillMaxSize()) },
            copy = {},
            hosting = TvPageHosting.Destination,
            overlayOpen = overlay.value,
        ) { item, _, onFocusChanged, onClick, cellModifier ->
            val tag = if (idPrefix.isEmpty()) "card-$item" else "${idPrefix}card-$item"
            Box(cellModifier.aspectRatio(2f / 3f).testTag(tag).tvClickable(onFocusChanged = onFocusChanged, onClick = onClick))
        }
    }
}
