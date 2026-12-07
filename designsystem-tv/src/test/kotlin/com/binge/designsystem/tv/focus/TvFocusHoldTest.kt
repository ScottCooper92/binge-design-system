package com.binge.designsystem.tv.focus

import android.app.Application
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.unit.dp
import com.binge.designsystem.testing.createTakeDownKeyboardComposeRule
import com.binge.designsystem.tv.testing.pressFocused
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

private const val OTHER = "other"

/** The shared hold node: always composed, focusable only while active, and it reports focus and takes keys when asked. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = Application::class, qualifiers = "w960dp-h540dp-television-xhdpi")
class TvFocusHoldTest {
    @get:Rule
    val composeTestRule = createTakeDownKeyboardComposeRule()

    private val hold = FocusRequester()
    private var active by mutableStateOf(false)
    private val focusChanges = mutableListOf<Boolean>()
    private val keys = mutableListOf<Key>()

    @Composable
    private fun Fixture() {
        remember { 0 }
        Box {
            Box(Modifier.testTag(OTHER).size(40.dp).focusable())
            TvFocusHold(
                requester = hold,
                active = { active },
                onFocusChanged = { focusChanges += it },
                onKey = { event ->
                    if (event.type == KeyEventType.KeyDown) keys += event.key
                    true
                },
            )
        }
    }

    @Test
    fun `an inactive hold takes no focus`() {
        composeTestRule.setContent { Fixture() }
        composeTestRule.onNodeWithTag(OTHER).requestFocus()
        composeTestRule.waitForIdle()

        val granted = composeTestRule.runOnUiThread { hold.tryRequestFocus() }

        assertFalse(granted)
    }

    @Test
    fun `a hold turned on and asked for in the same step takes focus before any frame`() {
        composeTestRule.setContent { Fixture() }
        composeTestRule.onNodeWithTag(OTHER).requestFocus()
        composeTestRule.waitForIdle()

        val granted = composeTestRule.runOnUiThread {
            active = true
            hold.tryRequestFocus()
        }

        assertTrue(granted)
    }

    @Test
    fun `an active hold takes focus, reports it and takes the first key`() {
        composeTestRule.setContent { Fixture() }
        composeTestRule.onNodeWithTag(OTHER).requestFocus()
        composeTestRule.runOnUiThread { active = true }
        composeTestRule.waitForIdle()

        val granted = composeTestRule.runOnUiThread { hold.tryRequestFocus() }
        composeTestRule.waitForIdle()
        composeTestRule.pressFocused(Key.DirectionDown)

        assertTrue(granted)
        assertTrue(focusChanges.last())
        assertEquals(listOf(Key.DirectionDown), keys)
    }
}
