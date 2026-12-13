package com.binge.designsystem.tv.template

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.requestFocus
import com.binge.designsystem.template.ScreenAction
import com.binge.designsystem.testing.createTakeDownKeyboardComposeRule
import com.binge.designsystem.tv.theme.BingeTvTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * A message page claims focus once per visit: when it opens, when its primary first appears, and when the button holding
 * focus leaves. A relabelled primary is none of those, so focus stays on whichever button holds it.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = Application::class, qualifiers = "w960dp-h540dp-television-xhdpi")
class TvMessagePageArrivalFocusTest {
    @get:Rule
    val rule = createTakeDownKeyboardComposeRule()

    private var primaryLabel by mutableStateOf<String?>("Try again")
    private var secondaryLabel by mutableStateOf<String?>("Not now")
    private var loading by mutableStateOf(false)

    private fun show(hosting: TvPageHosting) {
        primaryLabel = "Try again"
        secondaryLabel = "Not now"
        loading = false
        rule.setContent {
            BingeTvTheme {
                TvMessagePage(
                    body = "The server did not answer",
                    hosting = hosting,
                    primary = primaryLabel?.let { ScreenAction(label = it, onClick = {}) },
                    secondary = secondaryLabel?.let { ScreenAction(label = it, onClick = {}) },
                    loading = loading,
                )
            }
        }
        rule.waitForIdle()
    }

    private fun focusStaysOnSecondaryWhenPrimaryRelabels(hosting: TvPageHosting) {
        show(hosting)
        rule.onNodeWithText("Not now").requestFocus()
        rule.waitForIdle()

        primaryLabel = "Checking the server…"
        rule.waitForIdle()

        rule.onNodeWithText("Not now").assertIsFocused()
    }

    private fun focusStaysOnPrimaryWhenPrimaryRelabels(hosting: TvPageHosting) {
        show(hosting)
        rule.onNodeWithText("Try again").assertIsFocused()

        primaryLabel = "Checking the server…"
        rule.waitForIdle()

        rule.onNodeWithText("Checking the server…").assertIsFocused()
    }

    private fun focusLandsOnPrimaryWhenFocusedSecondaryLeaves(hosting: TvPageHosting) {
        show(hosting)
        rule.onNodeWithText("Not now").requestFocus()
        rule.waitForIdle()

        secondaryLabel = null
        rule.waitForIdle()

        rule.onNodeWithText("Try again").assertIsFocused()
    }

    private fun primaryTakesFocusWhenLoadingBecomesAnAction(hosting: TvPageHosting) {
        show(hosting)
        loading = true
        rule.waitForIdle()

        loading = false
        rule.waitForIdle()

        rule.onNodeWithText("Try again").assertIsFocused()
    }

    @Test
    fun `pre-shell keeps focus on the secondary when the primary relabels`() =
        focusStaysOnSecondaryWhenPrimaryRelabels(TvPageHosting.PreShell)

    @Test
    fun `overlay keeps focus on the secondary when the primary relabels`() = focusStaysOnSecondaryWhenPrimaryRelabels(TvPageHosting.Overlay)

    @Test
    fun `pre-shell keeps focus on the primary when it relabels`() = focusStaysOnPrimaryWhenPrimaryRelabels(TvPageHosting.PreShell)

    @Test
    fun `overlay keeps focus on the primary when it relabels`() = focusStaysOnPrimaryWhenPrimaryRelabels(TvPageHosting.Overlay)

    @Test
    fun `pre-shell lands on the primary when the focused secondary leaves`() =
        focusLandsOnPrimaryWhenFocusedSecondaryLeaves(TvPageHosting.PreShell)

    @Test
    fun `overlay lands on the primary when the focused secondary leaves`() =
        focusLandsOnPrimaryWhenFocusedSecondaryLeaves(TvPageHosting.Overlay)

    @Test
    fun `pre-shell gives the primary focus when loading becomes an action`() =
        primaryTakesFocusWhenLoadingBecomesAnAction(TvPageHosting.PreShell)

    @Test
    fun `overlay gives the primary focus when loading becomes an action`() =
        primaryTakesFocusWhenLoadingBecomesAnAction(TvPageHosting.Overlay)
}
