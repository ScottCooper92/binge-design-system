package com.binge.designsystem.tv.component

import android.app.Application
import android.view.KeyEvent
import androidx.activity.ComponentActivity
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotFocused
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.isFocusable
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.unit.dp
import com.binge.designsystem.testing.createTakeDownKeyboardAndroidComposeRule
import com.binge.designsystem.tv.focus.rememberTvOverlayCloser
import com.binge.designsystem.tv.nav.TvAccountMenuRow
import com.binge.designsystem.tv.nav.TvNavItem
import com.binge.designsystem.tv.nav.TvTopBarScaffold
import com.binge.designsystem.tv.nav.TvTopBarSlots
import com.binge.designsystem.tv.testing.pressFocused
import com.binge.designsystem.tv.theme.BingeTvTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

private const val BEHIND = "behind"

/**
 * A side sheet that opens with no rows yet, a page still loading, takes focus all the same: the remote drives the sheet and
 * nothing behind it, the account menu that opened it does not come back, Back and the start-direction key close it, and the rows
 * take focus once when they arrive, however many times the page goes from rows to none and back.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = Application::class, qualifiers = "w960dp-h540dp-television-xhdpi")
class TvSideSheetLoadingFocusTest {
    @get:Rule
    val composeTestRule = createTakeDownKeyboardAndroidComposeRule<ComponentActivity>()

    private var sheetOpen by mutableStateOf(false)
    private var rowsLoaded by mutableStateOf(false)
    private val dismissed = mutableIntStateOf(0)
    private var behindClicks = 0
    private var signedOut = 0
    private val rowFocus = mutableListOf<String>()

    @androidx.compose.runtime.Composable
    private fun SheetPage(nav: TvSideSheetNav, scope: androidx.compose.foundation.layout.ColumnScope) =
        with(scope) {
            TvSideSheetTitle("Your settings")
            if (rowsLoaded) {
                (1..3).forEach { index ->
                    val key = "row-$index"
                    TvSideSheetRow(
                        label = "Row $index",
                        onClick = {},
                        modifier = nav.row(key).onFocusChanged { if (it.isFocused) rowFocus += key },
                    )
                }
            } else {
                androidx.tv.material3.Text("Loading…")
            }
        }

    private fun setSheetOverControl() {
        composeTestRule.setContent {
            BingeTvTheme(reduceMotion = true) {
                val behind = remember { FocusRequester() }
                val closer = rememberTvOverlayCloser(restoreTo = behind) { sheetOpen = false }
                Box(Modifier.fillMaxSize()) {
                    Box(
                        Modifier
                            .size(200.dp)
                            .testTag(BEHIND)
                            .focusRequester(behind)
                            .clickable { behindClicks++ }
                            .focusable(),
                    )
                    if (sheetOpen) {
                        TvSideSheetStack(root = "root", closer = closer, onDismissRequest = {
                            dismissed.intValue++
                            closer.close()
                        }) { nav -> SheetPage(nav, this) }
                    }
                }
            }
        }
        composeTestRule.waitForIdle()
    }

    private fun openSheet() {
        composeTestRule.onNodeWithTag(BEHIND).requestFocus()
        composeTestRule.waitForIdle()
        sheetOpen = true
        composeTestRule.waitForIdle()
    }

    private fun focusedNodes() = composeTestRule.onAllNodes(isFocused())

    private fun pressBack() {
        composeTestRule.runOnIdle {
            val decor = composeTestRule.activity.window.decorView
            decor.dispatchKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_BACK))
            decor.dispatchKeyEvent(KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_BACK))
        }
        composeTestRule.waitForIdle()
    }

    @Test
    fun `a sheet with no rows takes focus from the control it opened over`() {
        setSheetOverControl()
        openSheet()

        composeTestRule.onNodeWithTag(BEHIND).assertIsNotFocused()
        focusedNodes().assertCountEquals(1)
    }

    @Test
    fun `Down, Up and OK on a sheet with no rows reach nothing behind it`() {
        setSheetOverControl()
        openSheet()

        listOf(Key.DirectionDown, Key.DirectionUp, Key.DirectionRight, Key.DirectionCenter).forEach { key ->
            composeTestRule.pressFocused(key)
            composeTestRule.onNodeWithTag(BEHIND).assertIsNotFocused()
        }
        assertEquals(0, behindClicks)
        assertEquals(0, dismissed.intValue)
    }

    @Test
    fun `Back closes a sheet with no rows`() {
        setSheetOverControl()
        openSheet()

        pressBack()

        assertEquals(1, dismissed.intValue)
        // As a loaded sheet does, it hands focus back to what opened it.
        composeTestRule.onNodeWithTag(BEHIND).assertIsFocused()
    }

    @Test
    fun `the start-direction key closes a sheet with no rows`() {
        setSheetOverControl()
        openSheet()

        composeTestRule.pressFocused(Key.DirectionLeft)

        assertEquals(1, dismissed.intValue)
    }

    @Test
    fun `rows that arrive later take focus once, the first row`() {
        setSheetOverControl()
        openSheet()

        rowsLoaded = true
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("Row 1").assertIsFocused()
        assertEquals(listOf("row-1"), rowFocus)
    }

    @Test
    fun `a page that fails, retries and loads keeps focus in the sheet throughout`() {
        setSheetOverControl()
        rowsLoaded = true
        openSheet()
        composeTestRule.onNodeWithText("Row 1").assertIsFocused()

        // The page goes back to loading, as Try again does: the focused row leaves, and focus stays in the sheet.
        rowsLoaded = false
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag(BEHIND).assertIsNotFocused()
        focusedNodes().assertCountEquals(1)
        composeTestRule.pressFocused(Key.DirectionDown)
        composeTestRule.pressFocused(Key.DirectionCenter)
        assertEquals(0, behindClicks)

        rowFocus.clear()
        rowsLoaded = true
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Row 1").assertIsFocused()
        assertEquals(listOf("row-1"), rowFocus)
    }

    private fun setShell() {
        val content = FocusRequester()
        composeTestRule.setContent {
            BingeTvTheme(reduceMotion = true) {
                TvTopBarScaffold(
                    slots = TvTopBarSlots(
                        header = TvNavItem("account", "Account", Icons.Filled.Person, displayName = "Glurt"),
                        items = listOf(TvNavItem("movies", "Movies", Icons.Filled.Movie)),
                        footer = TvNavItem("settings", "Settings", Icons.Filled.Settings),
                    ),
                    selectedKey = "movies",
                    homeKey = "movies",
                    onSelect = {},
                    contentDepth = 0,
                    onGoHome = {},
                    overlayOpen = sheetOpen,
                    contentFocusRequester = content,
                    accountRows = listOf(
                        TvAccountMenuRow("settings", "Your settings", Icons.Filled.Settings, { sheetOpen = true }),
                        TvAccountMenuRow("out", "Sign out", Icons.Filled.Person, { signedOut++ }),
                    ),
                ) {
                    Box(Modifier.fillMaxSize()) {
                        Box(
                            Modifier
                                .size(100.dp)
                                .focusRequester(content)
                                .testTag(BEHIND)
                                .clickable { behindClicks++ }
                                .focusable(),
                        )
                        if (sheetOpen) {
                            TvSideSheetStack(root = "root", onDismissRequest = { sheetOpen = false }) { nav -> SheetPage(nav, this) }
                        }
                    }
                }
            }
        }
        composeTestRule.waitForIdle()
    }

    @Test
    fun `a loading sheet opened from the account menu leaves the menu closed and Sign out out of reach`() {
        setShell()
        repeat(2) {
            composeTestRule.onNode(hasContentDescription("Account") and isFocusable()).requestFocus()
            composeTestRule.waitForIdle()
        }
        composeTestRule.onNodeWithText("Your settings").assertIsFocused()

        composeTestRule.onNodeWithText("Your settings").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onAllNodesWithText("Sign out").assertCountEquals(0)
        composeTestRule.onAllNodesWithText("Your settings").assertCountEquals(1)
        listOf(Key.DirectionDown, Key.DirectionCenter, Key.DirectionDown, Key.DirectionCenter).forEach { composeTestRule.pressFocused(it) }
        assertEquals(0, signedOut)
        composeTestRule.onAllNodesWithText("Sign out").assertCountEquals(0)

        rowsLoaded = true
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Row 1").assertIsFocused()
        assertEquals(listOf("row-1"), rowFocus)
    }

    @Test
    fun `a row swapped under the same key still takes focus from focusEntry`() {
        var answered by mutableStateOf(false)
        var captured: TvSideSheetNav? = null
        composeTestRule.setContent {
            BingeTvTheme(reduceMotion = true) {
                val closer = rememberTvOverlayCloser(restoreTo = remember { FocusRequester() }) {}
                TvSideSheetStack(root = "root", closer = closer, onDismissRequest = {}) { nav ->
                    captured = nav
                    TvSideSheetTitle("Your settings")
                    if (answered) {
                        TvSideSheetRow("Answered", {}, modifier = nav.row("a"))
                    } else {
                        TvSideSheetRow("Ask", {}, modifier = nav.row("a"))
                    }
                    TvSideSheetRow("Other", {}, modifier = nav.row("b"))
                }
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Ask").assertIsFocused()

        answered = true
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Other").requestFocus()
        composeTestRule.waitForIdle()
        var took = false
        composeTestRule.runOnIdle { took = captured!!.focusEntry() }
        composeTestRule.waitForIdle()

        assertEquals(true, took)
        composeTestRule.onNodeWithText("Answered").assertIsFocused()
    }
}
