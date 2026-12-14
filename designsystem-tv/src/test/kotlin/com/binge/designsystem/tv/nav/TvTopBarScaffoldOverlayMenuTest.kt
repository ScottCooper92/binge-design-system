package com.binge.designsystem.tv.nav

import android.app.Application
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.isFocusable
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.requestFocus
import com.binge.designsystem.testing.createTakeDownKeyboardComposeRule
import com.binge.designsystem.tv.theme.BingeTvTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** The account menu stays shut while the scaffold's [overlayOpen] is true, whoever has focus, and opens again once it is not. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = Application::class, qualifiers = "w960dp-h540dp-television-xhdpi")
class TvTopBarScaffoldOverlayMenuTest {
    @get:Rule
    val composeTestRule = createTakeDownKeyboardComposeRule()

    private var overlayOpen by mutableStateOf(true)
    private val openChanges = mutableListOf<Boolean>()

    @Test
    fun `focus on the avatar opens no menu under an open overlay`() {
        setBar()

        focusAvatar()

        composeTestRule.onAllNodesWithText("Sign out").assertCountEquals(0)
        composeTestRule.onAllNodesWithText("Your settings").assertCountEquals(0)
        assertEquals(emptyList<Boolean>(), openChanges)
    }

    @Test
    fun `the menu opens once the overlay is gone, with focus still on the avatar`() {
        setBar()
        focusAvatar()

        overlayOpen = false
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("Your settings").assertExists()
    }

    /** Entering the bar from outside lands on the selected tab, so the first request enters it and the second picks the avatar. */
    private fun focusAvatar() {
        repeat(2) {
            composeTestRule.onNode(hasContentDescription("Account") and isFocusable()).requestFocus()
            composeTestRule.waitForIdle()
        }
    }

    private fun setBar() {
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
                    overlayOpen = overlayOpen,
                    contentFocusRequester = content,
                    accountRows =
                        listOf(
                            TvAccountMenuRow("settings", "Your settings", Icons.Filled.Settings, {}),
                            TvAccountMenuRow("out", "Sign out", Icons.Filled.Person, {}),
                        ),
                    onAccountOpenChange = { openChanges += it },
                ) {
                    Box(Modifier.fillMaxSize().focusRequester(content).focusable())
                }
            }
        }
        composeTestRule.waitForIdle()
    }
}
