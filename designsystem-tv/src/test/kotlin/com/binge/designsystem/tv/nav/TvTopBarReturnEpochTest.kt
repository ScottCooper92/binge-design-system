package com.binge.designsystem.tv.nav

import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotFocused
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.isFocusable
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.requestFocus
import com.binge.designsystem.testing.InMemoryStateRestorationTester
import com.binge.designsystem.testing.createTakeDownKeyboardComposeRule
import com.binge.designsystem.tv.theme.BingeTvTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

private const val CONTENT = "content"

/**
 * [TvTopBarScaffold]'s return epochs: moving [accountReturnEpoch] puts focus on the avatar, and [gearReturnEpoch] on the gear, once
 * per move. Each is for a page or sheet that took focus away and has closed.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], application = android.app.Application::class, qualifiers = "w960dp-h540dp-television-xhdpi")
class TvTopBarReturnEpochTest {
    @get:Rule
    val composeTestRule = createTakeDownKeyboardComposeRule()

    private var accountEpoch by mutableIntStateOf(0)
    private var gearEpoch by mutableIntStateOf(0)
    private var unrelated by mutableIntStateOf(0)

    @Test
    fun `moving the account epoch focuses the avatar`() {
        setBar()
        focusContent()

        accountEpoch++
        composeTestRule.waitForIdle()

        avatar().assertIsFocused()
    }

    @Test
    fun `the avatar is focused once per move, not again on recomposition`() {
        setBar()
        focusContent()
        accountEpoch++
        composeTestRule.waitForIdle()
        avatar().assertIsFocused()

        focusContent()
        unrelated++
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag(CONTENT).assertIsFocused()

        accountEpoch++
        composeTestRule.waitForIdle()
        avatar().assertIsFocused()
    }

    @Test
    fun `a restored state does not focus the avatar again`() {
        val restoration = InMemoryStateRestorationTester(composeTestRule)
        restoration.setContent { Bar() }
        composeTestRule.waitForIdle()
        focusContent()
        accountEpoch++
        composeTestRule.waitForIdle()
        avatar().assertIsFocused()

        restoration.emulateSavedInstanceStateRestore()
        composeTestRule.waitForIdle()
        focusContent()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag(CONTENT).assertIsFocused()
        avatar().assertIsNotFocused()
    }

    @Test
    fun `the gear's return still works, and leaves the avatar alone`() {
        setBar()
        focusContent()

        gearEpoch++
        composeTestRule.waitForIdle()

        gear().assertIsFocused()
        avatar().assertIsNotFocused()
    }

    @Test
    fun `a signed-out header is a plain tab and takes the return too`() {
        setBar(displayName = null)
        focusContent()

        accountEpoch++
        composeTestRule.waitForIdle()

        avatar().assertIsFocused()
    }

    @Test
    fun `a pending header takes no focus and nothing breaks`() {
        setBar(pendingKeys = setOf("account"))
        focusContent()

        accountEpoch++
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag(CONTENT).assertIsFocused()
    }

    private fun avatar() = composeTestRule.onNode(hasContentDescription("Account") and isFocusable())

    private fun gear() = composeTestRule.onNode(hasContentDescription("Settings") and isFocusable())

    private fun focusContent() {
        composeTestRule.onNodeWithTag(CONTENT).requestFocus()
        composeTestRule.waitForIdle()
    }

    private fun setBar(displayName: String? = "Glurt", pendingKeys: Set<Any> = emptySet()) {
        composeTestRule.setContent { Bar(displayName, pendingKeys) }
        composeTestRule.waitForIdle()
    }

    @Composable
    private fun Bar(displayName: String? = "Glurt", pendingKeys: Set<Any> = emptySet()) {
        val content = remember { FocusRequester() }

        // Read here so a change to it recomposes the scaffold without touching either epoch.
        @Suppress("UNUSED_VARIABLE")
        val tick = unrelated
        BingeTvTheme(reduceMotion = true) {
            TvTopBarScaffold(
                slots = TvTopBarSlots(
                    header = TvNavItem("account", "Account", Icons.Filled.Person, displayName = displayName),
                    items = listOf(TvNavItem("movies", "Movies", Icons.Filled.Movie)),
                    footer = TvNavItem("settings", "Settings", Icons.Filled.Settings),
                ),
                selectedKey = "movies",
                homeKey = "movies",
                onSelect = {},
                contentDepth = 0,
                onGoHome = {},
                overlayOpen = false,
                contentFocusRequester = content,
                pendingKeys = pendingKeys,
                gearReturnEpoch = gearEpoch,
                accountReturnEpoch = accountEpoch,
            ) {
                Box(
                    Modifier
                        .fillMaxSize()
                        .testTag(CONTENT)
                        .focusRequester(content)
                        .focusable(),
                )
            }
        }
    }
}
