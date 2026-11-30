package com.binge.designsystem.tv.focus

import android.app.Application
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.binge.designsystem.testing.createTakeDownKeyboardComposeRule
import com.binge.designsystem.tv.component.tvExpandingStepKeys
import com.binge.designsystem.tv.template.tvFilterLeftGoesBack
import com.binge.designsystem.tv.testing.pressFocused
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

private const val TARGET = "target"

/**
 * The key handlers that travel along a row, or back to a list, follow the layout's start and end edges, not the physical keys:
 * under RTL the end edge is ←, so the row steps forward on ← and a start-edge back is →.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = Application::class, qualifiers = "w960dp-h540dp-television-xhdpi")
class TvStartEndKeysTest {
    @get:Rule
    val composeTestRule = createTakeDownKeyboardComposeRule()

    private val steps = mutableListOf<Int>()
    private var backs = 0

    private fun showStepRow(direction: LayoutDirection) {
        composeTestRule.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides direction) {
                Box(Modifier.tvExpandingStepKeys(enabled = true, canStepRight = true, canStepLeft = true, onStep = { steps += it })) {
                    Box(Modifier.testTag(TARGET).size(40.dp).focusable())
                }
            }
        }
        composeTestRule.onNodeWithTag(TARGET).requestFocus()
        composeTestRule.waitForIdle()
    }

    private fun showBackRow(direction: LayoutDirection) {
        composeTestRule.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides direction) {
                Box(Modifier.tvFilterLeftGoesBack { backs++ }) {
                    Box(Modifier.testTag(TARGET).size(40.dp).focusable())
                }
            }
        }
        composeTestRule.onNodeWithTag(TARGET).requestFocus()
        composeTestRule.waitForIdle()
    }

    @Test
    fun `an expanding row steps forward on the right key under LTR`() {
        showStepRow(LayoutDirection.Ltr)

        composeTestRule.pressFocused(Key.DirectionRight)
        composeTestRule.pressFocused(Key.DirectionLeft)

        assertEquals(listOf(1, -1), steps)
    }

    @Test
    fun `an expanding row steps forward on the left key under RTL`() {
        showStepRow(LayoutDirection.Rtl)

        composeTestRule.pressFocused(Key.DirectionLeft)
        composeTestRule.pressFocused(Key.DirectionRight)

        assertEquals(listOf(1, -1), steps)
    }

    @Test
    fun `the filter pane goes back on the left key under LTR and ignores the right`() {
        showBackRow(LayoutDirection.Ltr)

        composeTestRule.pressFocused(Key.DirectionRight)
        assertEquals(0, backs)
        composeTestRule.pressFocused(Key.DirectionLeft)

        assertEquals(1, backs)
    }

    @Test
    fun `the filter pane goes back on the right key under RTL and ignores the left`() {
        showBackRow(LayoutDirection.Rtl)

        composeTestRule.pressFocused(Key.DirectionLeft)
        assertEquals(0, backs)
        composeTestRule.pressFocused(Key.DirectionRight)

        assertEquals(1, backs)
    }
}
