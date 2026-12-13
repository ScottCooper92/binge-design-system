package com.binge.designsystem.tv.nav

import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.unit.dp
import com.binge.designsystem.testing.createTakeDownKeyboardComposeRule
import com.binge.designsystem.tv.focus.tvEntryFocusGroup
import com.binge.designsystem.tv.testing.pressFocused
import com.binge.designsystem.tv.theme.BingeTvTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

private const val OVERLAY_ITEM = "overlay-item"
private const val PAGE_CARD = "page-card"
private const val PAGE_ROW = "page-row"

/**
 * The page a [TvPageWithOverlay] covers takes no focus, even when it has a focus group of its own, such as the entry group a card row has:
 * the D-pad on an overlay that does not trap focus does not reach a card it hides, whichever way it moves.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = android.app.Application::class, qualifiers = "w960dp-h540dp-television-xhdpi")
class TvPageWithOverlayFocusTest {
    @get:Rule
    val composeTestRule = createTakeDownKeyboardComposeRule()

    private var overlayUp by mutableStateOf(true)

    private fun setContent() {
        composeTestRule.setContent {
            BingeTvTheme(reduceMotion = true) {
                val entry = remember { FocusRequester() }
                TvPageWithOverlay(
                    overlay = if (overlayUp) {
                        // An overlay that does not trap focus: one item, with the covered page's card geometrically in every direction.
                        { Box(Modifier.size(60.dp).testTag(OVERLAY_ITEM).focusable()) }
                    } else {
                        null
                    },
                ) {
                    // The covered page: a row with its own entry group, as a card row has, in the middle of the screen.
                    Column(Modifier.fillMaxSize()) {
                        Spacer(Modifier.height(200.dp))
                        Box(Modifier.size(200.dp).testTag(PAGE_ROW).tvEntryFocusGroup(entry)) {
                            Box(
                                Modifier
                                    .size(100.dp)
                                    .testTag(PAGE_CARD)
                                    .focusRequester(entry)
                                    .focusable(),
                            )
                        }
                    }
                }
            }
        }
        composeTestRule.waitForIdle()
    }

    private fun focusedTags(): Int = composeTestRule.onAllNodes(isFocused()).fetchSemanticsNodes().size

    @Test
    fun `no move from the overlay reaches a card on the page it covers`() {
        setContent()
        composeTestRule.onNodeWithTag(OVERLAY_ITEM).requestFocus()
        composeTestRule.onNodeWithTag(OVERLAY_ITEM).assertIsFocused()

        listOf(Key.DirectionDown, Key.DirectionRight, Key.DirectionUp, Key.DirectionLeft).forEach { key ->
            composeTestRule.pressFocused(key)
            composeTestRule.onNodeWithTag(PAGE_CARD).let { card ->
                assertEquals(
                    "$key reached a card the overlay covers",
                    0,
                    composeTestRule
                        .onAllNodes(
                            isFocused() and androidx.compose.ui.test
                                .hasTestTag(PAGE_CARD),
                        ).fetchSemanticsNodes()
                        .size,
                )
                card.assertExists()
            }
        }
        assertEquals(1, focusedTags())
        composeTestRule.onNodeWithTag(OVERLAY_ITEM).assertIsFocused()
    }
}
