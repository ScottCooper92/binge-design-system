package com.binge.designsystem.tv.nav

import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Tv
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.navigationevent.DirectNavigationEventInput
import androidx.navigationevent.NavigationEvent
import androidx.navigationevent.NavigationEventDispatcher
import androidx.navigationevent.NavigationEventDispatcherOwner
import androidx.navigationevent.OnBackCompletedFallback
import androidx.navigationevent.compose.LocalNavigationEventDispatcherOwner
import com.binge.designsystem.testing.createTakeDownKeyboardComposeRule
import com.binge.designsystem.tv.focus.tvShellArrivalTarget
import com.binge.designsystem.tv.testing.pressFocused
import com.binge.designsystem.tv.theme.BingeTvTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

private const val HOME = "Home"
private const val OTHER = "Other"

/**
 * Tabs whose pages lay the bar out differently: one page sits below the bar, the other has the bar drawn over it. Moving between them
 * swaps the bar for a new one, so a request made on the old bar would be lost; Back to the home tab and OK on a tab must still end
 * with focus where the user put it, through the real [TvTopBarScaffold].
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = android.app.Application::class, qualifiers = "w960dp-h540dp-television-xhdpi")
class TvTopBarScaffoldLayoutSwitchTest {
    @get:Rule
    val composeTestRule = createTakeDownKeyboardComposeRule()

    private val selected = mutableStateOf<Any>(HOME)
    private val dispatcher = NavigationEventDispatcher(OnBackCompletedFallback {})
    private val backInput = DirectNavigationEventInput().also { dispatcher.addInput(it) }

    @Test
    fun `back to a home below the bar from a tab behind it leaves the home tab focused`() {
        setShell(behindBarKey = OTHER)
        chooseOther()
        composeTestRule.onNodeWithTag(OTHER).assertIsFocused()

        pressBack()
        composeTestRule.onNodeWithContentDescription(OTHER).assertIsFocused()
        pressBack()

        composeTestRule.onNodeWithContentDescription(HOME).assertIsFocused()
    }

    @Test
    fun `back to a home behind the bar from a tab below it leaves the home tab focused`() {
        setShell(behindBarKey = HOME)
        chooseOther()
        composeTestRule.onNodeWithTag(OTHER).assertIsFocused()

        pressBack()
        composeTestRule.onNodeWithContentDescription(OTHER).assertIsFocused()
        pressBack()

        composeTestRule.onNodeWithContentDescription(HOME).assertIsFocused()
    }

    @Test
    fun `OK on a tab across the two layouts focuses its page`() {
        setShell(behindBarKey = OTHER)
        chooseOther()
        composeTestRule.onNodeWithTag(OTHER).assertIsFocused()
        pressBack()
        pressBack()
        composeTestRule.onNodeWithContentDescription(HOME).assertIsFocused()

        composeTestRule.pressFocused(Key.DirectionRight)
        composeTestRule.pressFocused(Key.DirectionCenter)
        composeTestRule.onNodeWithTag(OTHER).assertIsFocused()
    }

    private fun chooseOther() {
        pressBack()
        composeTestRule.onNodeWithContentDescription(HOME).assertIsFocused()
        composeTestRule.pressFocused(Key.DirectionRight)
        composeTestRule.onNodeWithContentDescription(OTHER).assertIsFocused()
        composeTestRule.pressFocused(Key.DirectionCenter)
        composeTestRule.waitForIdle()
    }

    private fun pressBack() {
        composeTestRule.runOnUiThread {
            backInput.backStarted(NavigationEvent(touchX = 0f, touchY = 0f, progress = 0f, swipeEdge = NavigationEvent.EDGE_NONE))
            backInput.backCompleted()
        }
        composeTestRule.waitForIdle()
    }

    private fun setShell(behindBarKey: String) {
        val owner = object : NavigationEventDispatcherOwner {
            override val navigationEventDispatcher = dispatcher
        }
        composeTestRule.setContent {
            CompositionLocalProvider(LocalNavigationEventDispatcherOwner provides owner) {
                BingeTvTheme {
                    val content = remember { FocusRequester() }
                    var selectedKey by selected
                    TvTopBarScaffold(
                        slots = TvTopBarSlots(
                            header = TvNavItem("account", "Account", Icons.Filled.Person),
                            items = listOf(
                                TvNavItem(HOME, HOME, Icons.Filled.Movie),
                                TvNavItem(OTHER, OTHER, Icons.Filled.Tv),
                            ),
                            footer = TvNavItem("settings", "Settings", Icons.Filled.Settings),
                        ),
                        selectedKey = selectedKey,
                        homeKey = HOME,
                        onSelect = { selectedKey = it },
                        contentDepth = 1,
                        onGoHome = { selectedKey = HOME },
                        overlayOpen = false,
                        contentFocusRequester = content,
                        contentBehindBar = selectedKey == behindBarKey,
                    ) {
                        val target = remember { FocusRequester() }
                        Box(
                            Modifier
                                .fillMaxSize()
                                .testTag(selectedKey.toString())
                                .tvShellArrivalTarget(target)
                                .focusable(),
                        )
                    }
                }
            }
        }
        composeTestRule.waitForIdle()
    }
}
