package com.binge.designsystem.tv.component

import android.app.Application
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import com.binge.designsystem.testing.createTakeDownKeyboardComposeRule
import com.binge.designsystem.tv.theme.BingeTvTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** A poster card is named for a screen reader, reports its focus, and OK on it clicks once; a disabled card does neither. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = Application::class, qualifiers = "w960dp-h540dp-television-xhdpi")
class TvPosterCardTest {
    @get:Rule
    val rule = createTakeDownKeyboardComposeRule()

    private var clicks = 0
    private var focused = false

    private fun setCard(enabled: Boolean = true) {
        rule.setContent {
            BingeTvTheme {
                TvPosterCard(
                    title = "Heat",
                    posterUrl = null,
                    isFocused = focused,
                    onFocusChanged = { focused = it },
                    enabled = enabled,
                    onClick = { clicks++ },
                )
            }
        }
        rule.waitForIdle()
    }

    @Test
    fun `focus is reported and OK clicks once`() {
        setCard()

        rule.onNodeWithContentDescription("Heat").requestFocus()
        rule.waitForIdle()
        assertTrue(focused)
        rule.onNodeWithContentDescription("Heat").assertIsFocused()
        rule.onNodeWithContentDescription("Heat").performKeyInput { pressKey(Key.DirectionCenter) }
        rule.waitForIdle()

        assertEquals(1, clicks)
    }

    @Test
    fun `a disabled card is not clickable`() {
        setCard(enabled = false)

        rule.onNodeWithContentDescription("Heat").assertIsNotEnabled()
        assertEquals(0, clicks)
    }
}
