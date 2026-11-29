package com.binge.designsystem.tv.focus

import android.app.Application
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.unit.dp
import com.binge.designsystem.testing.createTakeDownKeyboardComposeRule
import com.binge.designsystem.tv.theme.BingeTvTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

private const val OUTSIDE = "outside"
private const val GRID = "grid"
private const val OVERLAY = "overlay"
private const val FRAMES = 20

/**
 * The contract for [rememberTvOverlayCloser], the one closer the thirteen hand-copied `closing*` latches fold
 * into: [TvOverlayCloser.close] disposes the overlay and returns focus to the entry, and the latch resets so the
 * overlay can be opened and closed again; a latch left set is what breaks the second open.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = Application::class, qualifiers = "w960dp-h540dp-television-xhdpi")
class TvOverlayCloserTest {
    @get:Rule
    val composeTestRule = createTakeDownKeyboardComposeRule()

    @Test
    fun `close disposes the overlay and restores focus to the entry`() {
        val fixture = fixture()
        fixture.openAndFocusOverlay()

        composeTestRule.runOnIdle { fixture.closer.close() }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag(OVERLAY).assertDoesNotExist()
        composeTestRule.onNodeWithTag(GRID).assertIsFocused()
    }

    /**
     * The latch resets after a close, so a re-opened overlay closes and restores again. Removing the `closing =
     * false` reset leaves the latch armed: the second close never fires and focus stays off the grid.
     */
    @Test
    fun `the closer re-arms across opens`() {
        val fixture = fixture()
        fixture.openAndFocusOverlay()
        composeTestRule.runOnIdle { fixture.closer.close() }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag(GRID).assertIsFocused()

        fixture.openAndFocusOverlay()
        composeTestRule.runOnIdle { fixture.closer.close() }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag(OVERLAY).assertDoesNotExist()
        composeTestRule.onNodeWithTag(GRID).assertIsFocused()
    }

    /** Two `close()`s before the latch settles dispose the overlay once — a dismissal path cannot double-fire. */
    @Test
    fun `a second close before the latch settles is a no-op`() {
        val fixture = fixture()
        fixture.openAndFocusOverlay()

        composeTestRule.runOnIdle {
            fixture.closer.close()
            fixture.closer.close()
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag(GRID).assertIsFocused()
        assertEquals("onClose must run exactly once for a double close", 1, fixture.closeCount)
    }

    /**
     * An overlay that reports its disposal gets its one request in the frame it is gone, where an offer that retried could land a
     * frame or more later. Stepped a frame at a time, with the outside node the nearest node focus can park on, the grid holds focus from
     * the first frame without the overlay and never leaves it.
     */
    @Test
    fun `a reporting overlay's close puts focus on the entry in the frame the overlay is gone`() {
        val fixture = fixture(reports = true, grouped = true)
        fixture.openAndFocusOverlay()
        composeTestRule.mainClock.autoAdvance = false

        composeTestRule.runOnUiThread { fixture.closer.close() }
        var gone = false
        repeat(FRAMES) {
            composeTestRule.mainClock.advanceTimeByFrame()
            val overlay = composeTestRule.onAllNodesWithTag(OVERLAY).fetchSemanticsNodes().size
            if (overlay == 0) gone = true
            if (gone) composeTestRule.onNodeWithTag(GRID).assertIsFocused()
        }

        assertEquals(true, gone)
        assertEquals(1, fixture.closeCount)
    }

    @Test
    fun `a reporting focus-trapped overlay restores focus too`() {
        val fixture = fixture(trapped = true, reports = true)
        fixture.openAndFocusOverlay()

        composeTestRule.runOnIdle { fixture.closer.close() }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag(OVERLAY).assertDoesNotExist()
        composeTestRule.onNodeWithTag(GRID).assertIsFocused()
    }

    @Test
    fun `a reporting overlay closes and restores again on the next open`() {
        val fixture = fixture(reports = true)
        repeat(2) {
            fixture.openAndFocusOverlay()
            composeTestRule.runOnIdle { fixture.closer.close() }
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithTag(OVERLAY).assertDoesNotExist()
            composeTestRule.onNodeWithTag(GRID).assertIsFocused()
        }
    }

    /**
     * With no `restoreTo` the close still releases the trap for the whole exit, runs `onClose` once, takes the overlay down
     * and re-arms, but asks for no focus: the outside node, where the test parks focus before the close, keeps it.
     */
    @Test
    fun `a close with no restore target releases the trap and requests no focus`() {
        val fixture = fixture(trapped = true, reports = true, restore = false)
        fixture.openAndFocusOverlay()
        composeTestRule.runOnIdle { composeTestRule.onNodeWithTag(OUTSIDE).requestFocus() }
        composeTestRule.waitForIdle()

        composeTestRule.runOnIdle {
            fixture.closer.close()
            assertEquals("the trap is released as the close starts", false, fixture.closer.trapping)
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag(OVERLAY).assertDoesNotExist()
        composeTestRule.onNodeWithTag(OUTSIDE).assertIsFocused()
        assertEquals(1, fixture.closeCount)
        assertEquals("the trap is back once the overlay is gone", true, fixture.closer.trapping)
    }

    @Test
    fun `a close with no restore target re-arms across opens`() {
        val fixture = fixture(reports = true, restore = false)
        repeat(2) {
            fixture.openAndFocusOverlay()
            composeTestRule.runOnIdle { fixture.closer.close() }
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithTag(OVERLAY).assertDoesNotExist()
        }
        assertEquals(2, fixture.closeCount)
    }

    private fun fixture(
        trapped: Boolean = false,
        reports: Boolean = false,
        grouped: Boolean = false,
        restore: Boolean = true,
    ): Fixture {
        val fixture = Fixture()
        composeTestRule.setContent {
            BingeTvTheme {
                val entry = remember { FocusRequester() }
                fixture.closer = rememberTvOverlayCloser(restoreTo = entry.takeIf { restore }) {
                    fixture.closeCount++
                    fixture.overlayOpen = false
                }
                Row {
                    // The outside stand-in: a focusable elsewhere, so a failed restore has somewhere for focus to be
                    // other than the grid — otherwise Compose recovers onto the grid unaided and the test passes
                    // for the wrong reason.
                    Box(Modifier.testTag(OUTSIDE).size(80.dp).focusable())
                    val decoy = remember { FocusRequester() }
                    val grid = Modifier
                        .testTag(GRID)
                        .size(80.dp)
                        .focusRequester(entry)
                        .focusable()
                    if (grouped) {
                        // A request from outside the group is routed to the decoy, as a card list's entry routes it to card 1.
                        Row(Modifier.tvEntryFocusGroup(decoy)) {
                            Box(Modifier.size(80.dp).focusRequester(decoy).focusable())
                            Box(grid)
                        }
                    } else {
                        Box(grid)
                    }
                    if (fixture.overlayOpen) {
                        if (reports) fixture.closer.ReportDisposal()
                        if (trapped) {
                            Box(Modifier.size(80.dp).tvExitFocusGroup()) {
                                Box(Modifier.testTag(OVERLAY).size(40.dp).focusable())
                            }
                        } else {
                            Box(Modifier.testTag(OVERLAY).size(80.dp).focusable())
                        }
                    }
                }
            }
        }
        composeTestRule.waitForIdle()
        return fixture
    }

    private inner class Fixture {
        var overlayOpen by mutableStateOf(false)
        var closeCount = 0
        lateinit var closer: TvOverlayCloser

        /** Show the overlay without touching focus. */
        fun openOverlay() {
            composeTestRule.runOnIdle { overlayOpen = true }
            composeTestRule.waitForIdle()
        }

        /** Show the overlay and plant focus on it — the state a dismissal starts from. */
        fun openAndFocusOverlay() {
            openOverlay()
            composeTestRule.onNodeWithTag(OVERLAY).requestFocus()
            composeTestRule.onNodeWithTag(OVERLAY).assertIsFocused()
        }
    }
}
