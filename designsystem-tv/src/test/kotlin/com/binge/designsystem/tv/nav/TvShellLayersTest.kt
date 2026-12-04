package com.binge.designsystem.tv.nav

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.navigationevent.DirectNavigationEventInput
import androidx.navigationevent.NavigationEvent
import androidx.navigationevent.NavigationEventDispatcher
import androidx.navigationevent.NavigationEventDispatcherOwner
import androidx.navigationevent.OnBackCompletedFallback
import androidx.navigationevent.compose.LocalNavigationEventDispatcherOwner
import com.binge.designsystem.testing.createTakeDownKeyboardComposeRule
import com.binge.designsystem.tv.focus.rememberTvOverlayCloser
import com.binge.designsystem.tv.focus.tvEntryFocusGroup
import com.binge.designsystem.tv.testing.pressOnRoot
import com.binge.designsystem.tv.theme.BingeTvTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

private const val CARD = "card"
private const val LOWER_CARD = "lower-card"
private const val GRID_CELL = "grid-cell"
private const val PAGE = "page"
private const val SHEET_ROW = "sheet-row"
private const val HOME = "home"
private const val SETTINGS = "settings"

/** Frames enough for the shell's hand-off out of its focus sink, which is frame-paced, to land. */
private const val HAND_OFF_FRAMES = 30

/**
 * The shell layering, lifted from binge-seerr: a title's own page sits over everything, the bar included. It reads no top inset, while the board
 * beneath, whose backdrop runs behind the bar, reads the bar's height; it keeps focus inside itself; and when it closes focus goes back to what
 * opened it: a card on the board, or a cell of the see-all page it was opened from. A sheet closes on Back, and a page above it takes Back first.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = android.app.Application::class, qualifiers = "w960dp-h540dp-television-xhdpi")
class TvShellLayersTest {
    @get:Rule
    val composeTestRule = createTakeDownKeyboardComposeRule()

    private val dispatcher = NavigationEventDispatcher(OnBackCompletedFallback {})
    private val backInput = DirectNavigationEventInput().also { dispatcher.addInput(it) }

    private var pageOpen by mutableStateOf(false)
    private var seeAllOpen by mutableStateOf(false)
    private var sheetOpen by mutableStateOf(false)
    private var accountAnchor = TvAccountMenuAnchor.Start
    private val lowerEntry = FocusRequester()
    private var pageEntersLower = false
    private var boardInset = Dp.Unspecified
    private var pageInset = Dp.Unspecified

    @Test
    fun `the page over the bar reads no top inset and the board beneath it reads the bar's height`() {
        setShell()
        pageOpen = true
        composeTestRule.waitForIdle()

        assertEquals(0.dp, pageInset)
        assertTrue("the board runs behind the bar, so it reads its height", boardInset > 0.dp)
    }

    @Test
    fun `the page keeps focus, so no move out of it reaches the board or the bar beneath`() {
        setShell()
        pageOpen = true
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag(PAGE).assertIsFocused()

        listOf(Key.DirectionDown, Key.DirectionUp, Key.DirectionLeft, Key.DirectionRight).forEach { key ->
            composeTestRule.pressOnRoot(key)
            composeTestRule.onNodeWithTag(PAGE).assertIsFocused()
        }
    }

    @Test
    fun `Back closes the page and focus returns to the card that opened it`() {
        setShell()
        composeTestRule.onNodeWithTag(CARD).requestFocus()
        pageOpen = true
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag(PAGE).assertIsFocused()

        pressBack()
        settleHandOff()

        assertFalse(pageOpen)
        composeTestRule.onNodeWithTag(CARD).assertIsFocused()
    }

    /** Opened from a see-all page, closing returns to that page, not to the board under it. */
    @Test
    fun `a page opened over a see-all page hands focus back to the see-all page`() {
        setShell()
        seeAllOpen = true
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag(GRID_CELL).assertIsFocused()
        pageOpen = true
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag(PAGE).assertIsFocused()

        pressBack()
        settleHandOff()

        composeTestRule.onNodeWithTag(GRID_CELL).assertIsFocused()
    }

    @Test
    fun `Back closes the sheet and focus returns to the card the user left`() {
        setShell()
        composeTestRule.onNodeWithTag(CARD).requestFocus()
        sheetOpen = true
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag(SHEET_ROW).assertIsFocused()

        pressBack()
        settleHandOff()

        assertFalse(sheetOpen)
        composeTestRule.onNodeWithTag(CARD).assertIsFocused()
    }

    /**
     * With the avatar at the end nothing focusable sits at the bar's start, so the see-all's focus, parked as it leaves, lands in the page by
     * the page's own entry. The hand-back must keep it there: a request into the page, which then holds focus, would skip that entry and
     * land on the page's first item by geometry.
     */
    @Test
    fun `closing a see-all page keeps focus where the page's own entry parked it, with the avatar at the end`() {
        accountAnchor = TvAccountMenuAnchor.End
        pageEntersLower = true
        setShell()
        composeTestRule.onNodeWithTag(LOWER_CARD).requestFocus()
        seeAllOpen = true
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag(GRID_CELL).assertIsFocused()

        seeAllOpen = false
        settleHandOff()

        composeTestRule.onNodeWithTag(LOWER_CARD).assertIsFocused()
    }

    private fun pressBack() {
        composeTestRule.runOnUiThread {
            backInput.backStarted(NavigationEvent(touchX = 0f, touchY = 0f, progress = 0f, swipeEdge = NavigationEvent.EDGE_NONE))
            backInput.backCompleted()
        }
        composeTestRule.waitForIdle()
    }

    private fun settleHandOff() {
        repeat(HAND_OFF_FRAMES) { composeTestRule.mainClock.advanceTimeByFrame() }
        composeTestRule.waitForIdle()
    }

    private fun setShell() {
        val owner = object : NavigationEventDispatcherOwner {
            override val navigationEventDispatcher: NavigationEventDispatcher = dispatcher
        }
        composeTestRule.setContent {
            CompositionLocalProvider(LocalNavigationEventDispatcherOwner provides owner) {
                BingeTvTheme {
                    LayeredShell()
                }
            }
        }
        composeTestRule.waitForIdle()
    }

    @Composable
    private fun LayeredShell() {
        val content = remember { FocusRequester() }
        val pageCloser = rememberTvOverlayCloser(restoreTo = null, onClose = { pageOpen = false })
        val sheetCloser = rememberTvOverlayCloser(restoreTo = null, onClose = { sheetOpen = false })
        var pageHasFocus by remember { mutableStateOf(false) }
        TvPageTakesFocusBack(topLayerUp = pageOpen, overlayUp = seeAllOpen, contentRequester = content, pageHasFocus = { pageHasFocus })
        Box(Modifier.fillMaxSize()) {
            TvTopBarScaffold(
                slots = Slots,
                selectedKey = HOME,
                homeKey = HOME,
                onSelect = {},
                contentDepth = 0,
                onGoHome = {},
                overlayOpen = pageOpen || sheetOpen || seeAllOpen,
                contentFocusRequester = content,
                contentBehindBar = true,
                accountAnchor = accountAnchor,
            ) {
                TvHandBackHost(
                    entry = remember { FocusRequester() },
                    active = !sheetOpen,
                    covered = pageOpen || seeAllOpen,
                    sinkOnlyWhileCovered = true,
                    modifier = Modifier.onFocusChanged { pageHasFocus = it.hasFocus },
                ) {
                    TvPageWithOverlay(overlay = if (seeAllOpen) ({ Focusable(GRID_CELL, focusOnArrival = true) }) else null) {
                        boardInset = LocalTvTopInset.current
                        Column(if (pageEntersLower) Modifier.tvEntryFocusGroup(lowerEntry) else Modifier) {
                            Focusable(CARD)
                            // Below the page's own item, so a move Down out of the page has somewhere beneath it to land.
                            Box(Modifier.padding(top = 360.dp)) { Focusable(LOWER_CARD, requester = lowerEntry) }
                        }
                    }
                }
            }
            if (pageOpen) {
                TvShellTopLayer(pageCloser) { closer ->
                    pageInset = LocalTvTopInset.current
                    BackHandler(onBack = closer::close)
                    // Below the bar, so a move Up has the bar's items above it to find.
                    Box(Modifier.padding(top = 240.dp)) { Focusable(PAGE, focusOnArrival = true) }
                }
            }
            if (sheetOpen) {
                TvShellSheet(overlayOpen = pageOpen, closer = sheetCloser) { Focusable(SHEET_ROW, focusOnArrival = true) }
            }
        }
    }
}

private val Slots = TvTopBarSlots(
    header = TvNavItem(key = "account", label = "Account", icon = Icons.Filled.Person),
    items = listOf(TvNavItem(key = HOME, label = "Home", icon = Icons.Filled.Movie)),
    footer = TvNavItem(key = SETTINGS, label = "Settings", icon = Icons.Filled.Settings),
)

@Composable
private fun Focusable(
    tag: String,
    focusOnArrival: Boolean = false,
    requester: FocusRequester = remember { FocusRequester() },
) {
    Box(
        Modifier
            .size(48.dp)
            .testTag(tag)
            .focusRequester(requester)
            .focusable(),
    )
    if (focusOnArrival) LaunchedEffect(Unit) { requester.requestFocus() }
}
