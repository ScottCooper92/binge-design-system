package com.binge.designsystem.tv.component

import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.isFocusable
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.unit.dp
import com.binge.designsystem.component.WatchProviderUi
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
 * Where to watch: entry lands on the first logo, the logos step along and report each focus, the chips switch the tier's row, and a
 * new set of tiers starts back on the first. The logos have no OK action, so focus is read from the reported ids and the focus state.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = android.app.Application::class, qualifiers = "w960dp-h540dp-television-xhdpi")
class TvDetailProvidersSectionFocusTest {
    @get:Rule
    val composeTestRule = createTakeDownKeyboardComposeRule()

    @get:Rule
    val imageLoaderRule = MainThreadImageLoaderRule()

    @get:Rule
    val leanback = LeanbackRule()

    private val focused = mutableListOf<Any>()

    private fun provider(id: Int, name: String) = WatchProviderUi(id, name, "")

    private val tiers = listOf(
        TvDetailProviderFilter("stream", "Stream", listOf(provider(1, "Netflix"), provider(2, "Disney"), provider(3, "Prime"))),
        TvDetailProviderFilter("rent", "Rent", listOf(provider(10, "Apple TV"))),
    )

    @Test
    fun `the chips and the logos are focus stops, and the logos step along reporting each`() {
        setContent { TvDetailProvidersSection(header = "Where to watch", filters = tiers, onItemFocused = { focused += it }) }
        enter()
        composeTestRule.onNodeWithText("Stream").assertIsFocused()

        press(Key.DirectionDown)
        press(Key.DirectionRight)
        press(Key.DirectionRight)

        assertEquals(listOf<Any>(1, 2, 3), focused)
    }

    @Test
    fun `a chip switches the row to its tier, with its logos`() {
        setContent { TvDetailProvidersSection(header = null, filters = tiers) }
        enter()
        press(Key.DirectionRight)
        press(Key.DirectionCenter)

        composeTestRule.onNodeWithText("Apple TV").assertExists()
        composeTestRule.onNodeWithText("Netflix").assertDoesNotExist()
    }

    @Test
    fun `a single tier draws no chips and entry lands on its first logo`() {
        setContent { TvDetailProvidersSection(header = "Where to watch", filters = tiers.take(1), onItemFocused = { focused += it }) }
        enter()

        assertEquals(listOf<Any>(1), focused)
        composeTestRule.onNodeWithText("Stream").assertDoesNotExist()
    }

    @Test
    fun `no tiers draws nothing`() {
        setContent { TvDetailProvidersSection(header = "Where to watch", filters = emptyList()) }

        composeTestRule.onNodeWithText("Where to watch").assertDoesNotExist()
    }

    @Test
    fun `the credit and the header draw only when given`() {
        setContent { TvDetailProvidersSection(header = null, filters = tiers, credit = "Data provided by JustWatch") }

        composeTestRule.onNodeWithText("Data provided by JustWatch").assertExists()
        composeTestRule.onNodeWithText("Where to watch").assertDoesNotExist()
    }

    private fun setContent(content: @Composable () -> Unit) {
        composeTestRule.setContent {
            BingeTvTheme {
                Column {
                    Box(Modifier.testTag(ENTRY).size(20.dp).focusable())
                    content()
                }
            }
        }
        composeTestRule.waitForIdle()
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
}
