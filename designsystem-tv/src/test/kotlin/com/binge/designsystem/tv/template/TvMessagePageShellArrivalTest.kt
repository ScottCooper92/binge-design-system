package com.binge.designsystem.tv.template

import android.app.Application
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.onNodeWithTag
import com.binge.designsystem.template.ScreenAction
import com.binge.designsystem.testing.createTakeDownKeyboardComposeRule
import com.binge.designsystem.tv.focus.LocalTvShellArrival
import com.binge.designsystem.tv.focus.TV_FOCUS_SINK_TAG
import com.binge.designsystem.tv.focus.TvShellArrival
import com.binge.designsystem.tv.theme.BingeTvTheme
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * What a message page does with the focus its shell owes it. An action-less page under a top bar has nothing to land that
 * focus on, so it settles the arrival: the bar keeps focus, and nothing is left armed to be claimed later by whatever is placed next.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = Application::class, qualifiers = "w960dp-h540dp-television-xhdpi")
class TvMessagePageShellArrivalTest {
    @get:Rule
    val rule = createTakeDownKeyboardComposeRule()

    private fun show(
        arrival: TvShellArrival,
        hosting: TvPageHosting,
        primary: ScreenAction? = null,
        loading: Boolean = false,
    ) {
        rule.setContent {
            BingeTvTheme {
                CompositionLocalProvider(LocalTvShellArrival provides arrival) {
                    TvMessagePage(body = "Nothing here", hosting = hosting, primary = primary, loading = loading)
                }
            }
        }
        rule.waitForIdle()
    }

    @Test
    fun `an action-less page under a top bar settles the shell's arrival`() {
        val arrival = TvShellArrival().also { it.arm() }

        show(arrival, TvPageHosting.Destination)

        assertFalse("the arrival was left armed for the sink to take", arrival.isPending)
    }

    @Test
    fun `a page with an action leaves the arrival for the shell's own target`() {
        val arrival = TvShellArrival().also { it.arm() }

        show(arrival, TvPageHosting.Destination, primary = ScreenAction(label = "Retry", onClick = {}))

        assertTrue(arrival.isPending)
    }

    @Test
    fun `an action-less page above the shell does not touch the arrival`() {
        val arrival = TvShellArrival().also { it.arm() }

        show(arrival, TvPageHosting.Overlay)

        assertTrue(arrival.isPending)
    }

    @Test
    fun `a loading page under a top bar leaves the arrival for the content`() {
        val arrival = TvShellArrival().also { it.arm() }

        show(arrival, TvPageHosting.Destination, loading = true)

        assertTrue(arrival.isPending)
    }

    @Test
    fun `an action-less page under a top bar draws no sink`() {
        show(TvShellArrival(), TvPageHosting.Destination)

        rule.onNodeWithTag(TV_FOCUS_SINK_TAG).assertDoesNotExist()
    }

    @Test
    fun `a loading page under a top bar keeps its sink`() {
        show(TvShellArrival(), TvPageHosting.Destination, loading = true)

        rule.onNodeWithTag(TV_FOCUS_SINK_TAG).assertExists()
    }

    @Test
    fun `an action-less page above the shell keeps its sink`() {
        show(TvShellArrival(), TvPageHosting.Overlay)

        rule.onNodeWithTag(TV_FOCUS_SINK_TAG).assertExists()
    }

    @Test
    fun `a page with an action draws no sink`() {
        show(TvShellArrival(), TvPageHosting.Destination, primary = ScreenAction(label = "Retry", onClick = {}))

        rule.onNodeWithTag(TV_FOCUS_SINK_TAG).assertDoesNotExist()
    }
}
