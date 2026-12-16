package com.binge.designsystem.tv.component

import android.app.Application
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.height
import androidx.compose.ui.unit.width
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

    private fun setNoArt(
        title: String,
        fontScale: Float = 1f,
        url: String? = null,
    ) {
        rule.setContent {
            BingeTvTheme {
                CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, fontScale)) {
                    TvPosterCard(
                        title = title,
                        posterUrl = url,
                        isFocused = false,
                        onFocusChanged = {},
                        enabled = true,
                        onClick = {},
                        modifier = Modifier.width(CARD_WIDTH.dp),
                    )
                }
            }
        }
        rule.waitForIdle()
    }

    @Test
    fun `a closed card with no poster shows its title`() {
        setNoArt("Ashfall")

        rule.onNodeWithText("Ashfall", useUnmergedTree = true).assertIsDisplayed()
    }

    private fun assertLongTitleInside(scale: Float) {
        val name = "The Lord of the Rings: The Fellowship of the Ring"
        setNoArt(name, scale)

        val card = rule.onRoot().getUnclippedBoundsInRoot()
        val text = rule.onNodeWithText(name, useUnmergedTree = true).getUnclippedBoundsInRoot()
        assertTrue("text $text inside card $card at $scale", text.width <= card.width && text.height <= card.height)
    }

    @Test
    fun `a long title stays inside the card at 1_3x font scale`() = assertLongTitleInside(1.3f)

    @Test
    fun `a long title stays inside the card at 2x font scale`() = assertLongTitleInside(2f)

    @Test
    fun `a card with a poster url does not show its title`() {
        setNoArt("Ashfall", url = "https://example.invalid/poster.jpg")

        rule.onNodeWithText("Ashfall", useUnmergedTree = true).assertDoesNotExist()
    }

    private companion object {
        const val CARD_WIDTH = 120
    }
}
