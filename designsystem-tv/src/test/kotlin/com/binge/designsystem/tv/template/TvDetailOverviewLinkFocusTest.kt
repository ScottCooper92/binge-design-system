package com.binge.designsystem.tv.template

import android.app.Application
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isFocusable
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import com.binge.designsystem.testing.createTakeDownKeyboardComposeRule
import com.binge.designsystem.tv.catalog.DetailSampleTitle
import com.binge.designsystem.tv.component.TvInfoGroup
import com.binge.designsystem.tv.testing.LeanbackRule
import com.binge.designsystem.tv.theme.BingeTvTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * A group with an [TvInfoGroup.onClick] on the Details tab: it takes focus in reading order, Select runs the click, and a
 * group without one is skipped.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = Application::class, qualifiers = "w960dp-h540dp-television-xhdpi")
class TvDetailOverviewLinkFocusTest {
    @get:Rule(order = 0)
    val leanback = LeanbackRule()

    @get:Rule(order = 1)
    val composeTestRule = createTakeDownKeyboardComposeRule()

    private companion object {
        const val MAX_DOWN_PRESSES = 6
    }

    private val clicks = mutableListOf<String>()

    @Test
    fun `a clickable group takes focus and Select fires it`() {
        setTab()

        composeTestRule.onNode(hasText("Long Way Pictures")).requestFocus()
        composeTestRule.waitForIdle()
        composeTestRule.onNode(isFocused() and hasText("Long Way Pictures")).assertExists()
        press(Key.DirectionCenter)

        assertEquals(listOf("studio"), clicks)
    }

    @Test
    fun `down from the tab's own stop reaches the first linked group`() {
        setTab()
        composeTestRule.onAllNodes(isFocusable())[0].requestFocus()
        composeTestRule.waitForIdle()

        // The tab scrolls on Down while it can; once it cannot, Down moves on to the first linked group.
        repeat(MAX_DOWN_PRESSES) {
            press(Key.DirectionDown)
        }
        composeTestRule.onNode(isFocused() and hasText("Long Way Pictures")).assertExists()
        press(Key.DirectionCenter)

        assertEquals(listOf("studio"), clicks)
    }

    @Test
    fun `up from the first line of linked groups returns to the tab's own stop`() {
        setTab()
        composeTestRule.onNode(hasText("Long Way Pictures")).requestFocus()
        composeTestRule.waitForIdle()

        press(Key.DirectionUp)

        composeTestRule.onNode(isFocused() and hasText("Long Way Pictures")).assertDoesNotExist()
        composeTestRule.onNode(isFocused() and hasText("Road trip")).assertDoesNotExist()
        composeTestRule.onAllNodes(isFocusable())[0].assertIsFocused()
    }

    @Test
    fun `a plain group is skipped, so the next stop is the next clickable one`() {
        setTab()
        composeTestRule.onNode(hasText("Long Way Pictures")).requestFocus()
        composeTestRule.waitForIdle()

        press(Key.DirectionRight)
        composeTestRule.onNode(isFocused() and hasText("Road trip")).assertExists()
        press(Key.DirectionCenter)

        assertEquals(listOf("keywords"), clicks)
        composeTestRule.onNode(hasText("Released") and isFocusable()).assertDoesNotExist()
    }

    private fun press(key: Key) {
        composeTestRule.onRoot().performKeyInput { pressKey(key) }
        composeTestRule.waitForIdle()
    }

    private fun setTab() {
        composeTestRule.setContent {
            BingeTvTheme(reduceMotion = true) {
                TvDetailOverview(
                    title = DetailSampleTitle,
                    infoGroups = listOf(
                        TvInfoGroup("Studio", "Long Way Pictures", onClick = { clicks += "studio" }),
                        TvInfoGroup("Status", "Released"),
                        TvInfoGroup("Tags", "Road trip", onClick = { clicks += "keywords" }),
                    ),
                )
            }
        }
        composeTestRule.waitForIdle()
    }
}
