package com.binge.designsystem.tv.component

import android.app.Application
import android.view.View
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.isFocusable
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.unit.dp
import androidx.core.graphics.Insets
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.binge.designsystem.testing.createTakeDownKeyboardComposeRule
import com.binge.designsystem.tv.testing.pressFocused
import com.binge.designsystem.tv.theme.BingeTvTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

private const val LABEL = "Search"
private const val RIGHT = "right"

/** Right at the end of the text moves focus on once the keyboard is closed, and stays the input's while the keyboard is open. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = Application::class, qualifiers = "w960dp-h540dp-television-xhdpi")
class TvTextFieldRightTest {
    @get:Rule
    val composeTestRule = createTakeDownKeyboardComposeRule()

    private lateinit var view: View

    @Test
    fun `Right at the end of the text with the keyboard closed moves focus to what is on the right`() {
        setField()
        startEditing()

        composeTestRule.pressFocused(Key.DirectionRight)

        composeTestRule.onNodeWithTag(RIGHT).assertIsFocused()
    }

    @Test
    fun `Right with the keyboard open stays in the input`() {
        setField()
        startEditing()
        composeTestRule.runOnUiThread {
            val insets =
                WindowInsetsCompat
                    .Builder()
                    .setInsets(WindowInsetsCompat.Type.ime(), Insets.of(0, 0, 0, KEYBOARD_HEIGHT))
                    .setVisible(WindowInsetsCompat.Type.ime(), true)
                    .build()
            ViewCompat.dispatchApplyWindowInsets(view, insets)
        }
        composeTestRule.waitForIdle()

        composeTestRule.pressFocused(Key.DirectionRight)

        input().assertIsFocused()
    }

    private fun startEditing() {
        composeTestRule.onNode(hasContentDescription(LABEL) and isFocusable() and !hasSetTextAction()).requestFocus()
        composeTestRule.waitForIdle()
        composeTestRule.pressFocused(Key.DirectionCenter)
        input().assertIsFocused()
    }

    private fun input() = composeTestRule.onNode(hasContentDescription(LABEL) and hasSetTextAction())

    private fun setField() {
        composeTestRule.setContent {
            BingeTvTheme {
                view = LocalView.current
                var value by remember { mutableStateOf("dune") }
                Row {
                    TvTextField(value = value, onValueChange = { value = it }, label = LABEL)
                    Box(Modifier.size(48.dp).testTag(RIGHT).focusable())
                }
            }
        }
        composeTestRule.waitForIdle()
    }

    private companion object {
        const val KEYBOARD_HEIGHT = 300
    }
}
