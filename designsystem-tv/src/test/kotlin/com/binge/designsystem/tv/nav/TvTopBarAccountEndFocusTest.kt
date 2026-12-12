package com.binge.designsystem.tv.nav

import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Tv
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.isFocusable
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import com.binge.designsystem.testing.createTakeDownKeyboardComposeRule
import com.binge.designsystem.tv.theme.BingeTvTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * The avatar at the end of the bar ([TvAccountMenuAnchor.End]): Left and Right run the tabs, then the avatar, then the gear,
 * and the open menu's panel ends at the avatar's right edge. The default anchor is covered by [TvTopBarScaffoldFocusTest].
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], application = android.app.Application::class, qualifiers = "w960dp-h540dp-television-xhdpi")
class TvTopBarAccountEndFocusTest {
    @get:Rule
    val composeTestRule = createTakeDownKeyboardComposeRule()

    @Test
    fun `right runs tabs then avatar then gear, and left runs back`() {
        setBar()
        focusInBar("TV shows")

        // The avatar is not a stop: arriving on it lands on the menu's first row.
        press(Key.DirectionRight)
        composeTestRule.onNodeWithText("My lists").assertIsFocused()
        press(Key.DirectionRight)
        composeTestRule.onNodeWithContentDescription("Settings").assertIsFocused()
        press(Key.DirectionLeft)
        composeTestRule.onNodeWithText("My lists").assertIsFocused()
        press(Key.DirectionLeft)
        composeTestRule.onNodeWithContentDescription("TV shows").assertIsFocused()
    }

    @Test
    fun `the avatar sits left of the gear at the end, and the tabs stay clear of it`() {
        setBar()

        val avatar = composeTestRule.onNodeWithContentDescription("Account").getBoundsInRoot()
        val gear = composeTestRule.onNodeWithContentDescription("Settings").getBoundsInRoot()
        val lastTab = composeTestRule.onNodeWithContentDescription("TV shows").getBoundsInRoot()
        assertTrue("avatar ${avatar.right} is left of the gear ${gear.left}", avatar.right <= gear.left)
        assertTrue("the last tab ${lastTab.right} ends clear of the avatar ${avatar.left}", lastTab.right <= avatar.left)
    }

    @Test
    fun `the menu opens anchored to the avatar's right edge`() {
        setBar()
        focusInBar("Account")

        val avatar = avatar().getBoundsInRoot()
        val gear = composeTestRule.onNodeWithContentDescription("Settings").getBoundsInRoot()
        val panel = composeTestRule.onNodeWithText("Glurt").getBoundsInRoot()
        assertTrue("the panel grows to the left of the avatar: ${panel.left} vs ${avatar.left}", panel.left < avatar.left)
        assertTrue("the panel stays inside the bar's end: ${panel.right} vs ${gear.right}", panel.right <= gear.right)
    }

    /** The focusable avatar: with its menu open, the panel's header carries the account's name too, so match the focus stop. */
    private fun avatar() = composeTestRule.onNode(hasContentDescription("Account") and isFocusable())

    /** Entering the bar from outside lands on the selected tab, so the first request enters it and the second picks the stop. */
    private fun focusInBar(description: String) {
        repeat(2) {
            composeTestRule.onNode(hasContentDescription(description) and isFocusable()).requestFocus()
            composeTestRule.waitForIdle()
        }
    }

    private fun press(key: Key) {
        composeTestRule.onRoot().performKeyInput { pressKey(key) }
        composeTestRule.waitForIdle()
    }

    private fun setBar() {
        val content = FocusRequester()
        composeTestRule.setContent {
            BingeTvTheme(reduceMotion = true) {
                TvTopBarScaffold(
                    slots = TvTopBarSlots(
                        header = TvNavItem("account", "Account", Icons.Filled.Person, displayName = "Glurt"),
                        items = listOf(
                            TvNavItem("search", "Search", Icons.Filled.Search),
                            TvNavItem("movies", "Movies", Icons.Filled.Movie),
                            TvNavItem("tv", "TV shows", Icons.Filled.Tv),
                        ),
                        footer = TvNavItem("settings", "Settings", Icons.Filled.Settings),
                    ),
                    selectedKey = "movies",
                    homeKey = "movies",
                    onSelect = {},
                    contentDepth = 0,
                    onGoHome = {},
                    overlayOpen = false,
                    contentFocusRequester = content,
                    accountRows = listOf(TvAccountMenuRow("lists", "My lists", Icons.Filled.Person, {})),
                    iconOnlyKeys = setOf("search"),
                    accountAnchor = TvAccountMenuAnchor.End,
                ) {
                    Box(Modifier.fillMaxSize().focusRequester(content).focusable())
                }
            }
        }
        composeTestRule.waitForIdle()
    }
}
