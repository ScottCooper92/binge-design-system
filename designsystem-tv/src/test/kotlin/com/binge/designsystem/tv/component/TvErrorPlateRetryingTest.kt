package com.binge.designsystem.tv.component

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import com.binge.designsystem.ErrorKind
import com.binge.designsystem.testing.createTakeDownKeyboardComposeRule
import com.binge.designsystem.tv.theme.BingeTvTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** A failure plate's Try again while [retrying]: the same control, still focused, and OK on it does nothing. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = android.app.Application::class, qualifiers = "w960dp-h540dp-television-xhdpi")
class TvErrorPlateRetryingTest {
    @get:Rule
    val composeTestRule = createTakeDownKeyboardComposeRule()

    private var retrying by mutableStateOf(false)
    private var retries = 0

    @Test
    fun `Try again keeps focus when it turns busy, and ignores OK while it is`() {
        val focus = FocusRequester()
        composeTestRule.setContent {
            BingeTvTheme(reduceMotion = true) {
                TvErrorPlate(kind = ErrorKind.Server, onRetry = { retries++ }, retrying = retrying, retryFocusRequester = focus)
            }
        }
        composeTestRule.runOnIdle { focus.requestFocus() }
        composeTestRule.onNode(hasText("Try again")).assertIsFocused()
        composeTestRule.onNode(isFocused()).performKeyInput { pressKey(Key.DirectionCenter) }
        assertEquals(1, retries)

        retrying = true
        composeTestRule.waitForIdle()
        composeTestRule.onNode(isFocused()).performKeyInput { pressKey(Key.DirectionCenter) }

        assertEquals("a press while busy is dropped", 1, retries)
        composeTestRule.onNode(hasText("Try again")).assertIsFocused()
    }
}
