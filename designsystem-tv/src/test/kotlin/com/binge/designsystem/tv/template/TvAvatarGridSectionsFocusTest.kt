package com.binge.designsystem.tv.template

import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.isFocusable
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.unit.dp
import com.binge.designsystem.testing.createTakeDownKeyboardComposeRule
import com.binge.designsystem.tv.testing.LeanbackRule
import com.binge.designsystem.tv.testing.MainThreadImageLoaderRule
import com.binge.designsystem.tv.theme.BingeTvTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

private const val ENTRY = "entry"

/**
 * A sectioned avatar grid: headings are not focus stops, so the D-pad walks the cells in reading order across them, and entry still
 * lands on the cell last focused when headings come before it. What is focused is read through the click callback, since the cells'
 * faces are not text.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = android.app.Application::class, qualifiers = "w960dp-h540dp-television-xhdpi")
class TvAvatarGridSectionsFocusTest {
    @get:Rule
    val composeTestRule = createTakeDownKeyboardComposeRule()

    @get:Rule
    val imageLoaderRule = MainThreadImageLoaderRule()

    @get:Rule
    val leanback = LeanbackRule()

    private val opened = mutableListOf<Int>()

    // Six columns. Keys run 0..12: Directing 0-1 (one row of two), Writing 2-9 (a row of six, then a short row of two, 8-9),
    // Camera 10-12 (one row of three).
    private val items = List(TOTAL) { key ->
        val section = when {
            key < WRITING_START -> "Directing"
            key < CAMERA_START -> "Writing"
            else -> "Camera"
        }
        TvAvatarGridItem(key = key, name = "Person $key", role = null, imageUrl = null, section = section)
    }

    @Test
    fun `each section's heading is drawn once`() {
        setContent()

        composeTestRule.onNodeWithText("Directing").assertIsDisplayed()
        composeTestRule.onNodeWithText("Writing").assertIsDisplayed()
        // Camera is below the fold until focus gets there.
        enter()
        repeat(3) { press(Key.DirectionDown) }
        composeTestRule.onNodeWithText("Camera").assertExists()
    }

    @Test
    fun `entry lands on the first cell below the first heading`() {
        setContent()
        enter()

        assertEquals(0, focusedKey())
    }

    @Test
    fun `Down steps across a heading into the next section, and Up comes back`() {
        setContent()
        enter()
        press(Key.DirectionRight)
        press(Key.DirectionDown)

        assertEquals(WRITING_START + 1, focusedKey())
        press(Key.DirectionUp)
        assertEquals(1, focusedKey())
    }

    @Test
    fun `Down from a short last row steps into the next section`() {
        setContent()
        enter()
        press(Key.DirectionRight)
        press(Key.DirectionDown)
        // Writing's first row, then its short second row, whose second cell is key 9.
        press(Key.DirectionDown)
        assertEquals(SHORT_ROW_SECOND, focusedKey())

        press(Key.DirectionDown)
        assertEquals(CAMERA_START + 1, focusedKey())
        press(Key.DirectionUp)
        assertEquals(SHORT_ROW_SECOND, focusedKey())
    }

    @Test
    fun `Down from a first-row cell with nothing under it lands on the short row, not past it`() {
        setContent()
        enter()
        press(Key.DirectionDown)
        repeat(FIRST_ROW_LAST - WRITING_START) { press(Key.DirectionRight) }
        assertEquals(FIRST_ROW_LAST, focusedKey())

        press(Key.DirectionDown)

        val landed = focusedKey()
        assert(landed in SHORT_ROW_FIRST..SHORT_ROW_SECOND) { "Expected the short row, was $landed" }
    }

    @Test
    fun `re-entry lands on the remembered cell with headings before it`() {
        setContent()
        enter()
        press(Key.DirectionRight)
        press(Key.DirectionDown)
        press(Key.DirectionDown)
        press(Key.DirectionDown)
        assertEquals(CAMERA_START + 1, focusedKey())

        composeTestRule.onNodeWithTag(ENTRY).requestFocus()
        composeTestRule.waitForIdle()
        press(Key.DirectionDown)

        assertEquals(CAMERA_START + 1, focusedKey())
    }

    private fun focusedKey(): Int {
        val before = opened.size
        press(Key.DirectionCenter)
        check(opened.size == before + 1) { "OK did not open the focused cell" }
        return opened.last()
    }

    private fun setContent() {
        composeTestRule.setContent {
            BingeTvTheme {
                Column {
                    Box(Modifier.testTag(ENTRY).size(20.dp).focusable())
                    Grid()
                }
            }
        }
        composeTestRule.waitForIdle()
    }

    @Composable
    private fun Grid() {
        TvAvatarGridPage(
            heading = "Crew",
            state = TvAvatarGridState.Ready(items),
            onItemClick = { opened += it },
        )
    }

    private fun enter() {
        composeTestRule.onNodeWithTag(ENTRY).requestFocus()
        composeTestRule.waitForIdle()
        press(Key.DirectionDown)
    }

    private fun press(key: Key) {
        composeTestRule.onNode(isFocusable() and isFocused()).performKeyInput { pressKey(key) }
        composeTestRule.waitForIdle()
    }

    private companion object {
        const val TOTAL = 13
        const val WRITING_START = 2
        const val FIRST_ROW_LAST = 7
        const val SHORT_ROW_FIRST = 8
        const val SHORT_ROW_SECOND = 9
        const val CAMERA_START = 10
    }
}
