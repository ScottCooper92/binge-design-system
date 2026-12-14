package com.binge.designsystem.tv.nav

import android.app.Application
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.unit.dp
import com.binge.designsystem.testing.createTakeDownKeyboardComposeRule
import com.binge.designsystem.tv.testing.pressFocused
import com.binge.designsystem.tv.theme.BingeTvTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** The menu comes back on the row that opened a page; a fresh opening still starts on the first row. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = Application::class, qualifiers = "w960dp-h540dp-television-xhdpi")
class TvAccountMenuReturnTest {
    @get:Rule
    val composeTestRule = createTakeDownKeyboardComposeRule()

    private val avatar = FocusRequester()
    private val pageOpen = mutableStateOf(false)
    private val pageFocus = FocusRequester()
    private val secondRowListed = mutableStateOf(true)

    @Test
    fun `back from the page behind the second row lands on the second row`() {
        setMenu()
        openSecondRowsPage()

        closePage()

        composeTestRule.onNodeWithText("Second").assertIsFocused()
    }

    @Test
    fun `a fresh opening starts on the first row`() {
        setMenu()
        openSecondRowsPage()
        closePage()
        composeTestRule.onNodeWithText("Second").assertIsFocused()

        // Leave the menu, then come back to the avatar: nothing opened a page this time.
        composeTestRule.pressFocused(Key.DirectionUp)
        composeTestRule.onNodeWithContentDescription("Previous").requestFocus()
        composeTestRule.waitForIdle()
        composeTestRule.runOnIdle { avatar.requestFocus() }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("First").assertIsFocused()
    }

    @Test
    fun `back from a page whose row has since gone lands on the first row`() {
        setMenu()
        openSecondRowsPage()
        composeTestRule.runOnUiThread { secondRowListed.value = false }

        closePage()

        composeTestRule.onNodeWithText("First").assertIsFocused()
    }

    private fun openSecondRowsPage() {
        composeTestRule.runOnIdle { avatar.requestFocus() }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("First").assertIsFocused()
        composeTestRule.pressFocused(Key.DirectionDown)
        composeTestRule.onNodeWithText("Second").assertIsFocused()
        composeTestRule.pressFocused(Key.DirectionCenter)
        composeTestRule.onNodeWithTag("page").assertIsFocused()
    }

    private fun closePage() {
        composeTestRule.runOnUiThread { pageOpen.value = false }
        composeTestRule.waitForIdle()
        composeTestRule.runOnIdle { avatar.requestFocus() }
        composeTestRule.waitForIdle()
    }

    private fun setMenu() {
        composeTestRule.setContent {
            BingeTvTheme {
                Column(verticalArrangement = Arrangement.spacedBy(48.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(400.dp)) {
                        Box(Modifier.size(48.dp).semantics { contentDescription = "Previous" }.focusable())
                        TvAccountMenu(
                            avatarLabel = "Account",
                            name = "Alexander Hamilton",
                            detail = "Administrator",
                            down = remember { FocusRequester() },
                            avatarFocusRequester = avatar,
                            rows = listOf("first", "second", "third").filter { it != "second" || secondRowListed.value }.map { key ->
                                TvAccountMenuRow(key, key.replaceFirstChar { it.uppercase() }, Icons.Filled.Settings, {
                                    if (key == "second") {
                                        pageOpen.value = true
                                    }
                                })
                            },
                        )
                    }
                    if (pageOpen.value) {
                        LaunchedEffect(Unit) { pageFocus.requestFocus() }
                        Box(
                            Modifier
                                .size(48.dp)
                                .testTag("page")
                                .focusRequester(pageFocus)
                                .focusable(),
                        )
                    }
                }
            }
        }
        composeTestRule.waitForIdle()
    }
}
