package com.binge.designsystem.tv.component

import android.app.Application
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsFocused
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

/** OK on the method showing does what Right does: focus moves into what the method shows, to its first control, or stays with none. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = Application::class, qualifiers = "w960dp-h540dp-television-xhdpi")
class TvMethodListEnterTest {
    @get:Rule
    val composeTestRule = createTakeDownKeyboardComposeRule()

    private val methods =
        listOf(
            TvMethodUi("code", "Scan a code", Icons.Filled.Settings),
            TvMethodUi("address", "Type an address", Icons.Filled.Settings),
        )

    @Test
    fun `OK on the selected method moves focus to the first control of its panel`() {
        setList(panelHasControl = true)
        composeTestRule.onNodeWithText("Scan a code").requestFocus()
        composeTestRule.waitForIdle()

        composeTestRule.pressFocused(Key.DirectionCenter)

        composeTestRule.onNodeWithTag(PANEL).assertIsFocused()
    }

    @Test
    fun `OK on a method whose panel has nothing to focus leaves focus on the method`() {
        setList(panelHasControl = false)
        composeTestRule.onNodeWithText("Scan a code").requestFocus()
        composeTestRule.waitForIdle()

        composeTestRule.pressFocused(Key.DirectionCenter)

        composeTestRule.onNodeWithText("Scan a code").assertIsFocused()
    }

    private fun setList(panelHasControl: Boolean) {
        composeTestRule.setContent {
            BingeTvTheme {
                var selected by remember { mutableStateOf<String?>("code") }
                Row {
                    TvMethodList(methods = methods, selectedKey = selected, onSelect = {
                        selected = it
                    }, modifier = Modifier.size(width = 320.dp, height = 200.dp))
                    if (panelHasControl) Box(Modifier.size(48.dp).testTag(PANEL).focusable())
                }
            }
        }
        composeTestRule.waitForIdle()
    }

    private companion object {
        const val PANEL = "panel"
    }
}
