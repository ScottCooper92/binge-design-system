package com.binge.designsystem.tv.template

import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import com.binge.designsystem.testing.assertSkeletonReservesGeometry
import com.binge.designsystem.testing.createTakeDownKeyboardComposeRule
import com.binge.designsystem.tv.testing.LeanbackRule
import com.binge.designsystem.tv.theme.BingeTvTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * The tab strip while its title loads: each tab is a shimmer plate in the place and size of the tab that replaces it, and it still
 * takes and holds focus.
 *
 * `NATIVE` graphics because the tabs hold text.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = android.app.Application::class, qualifiers = "w960dp-h540dp-television-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class TvDetailTabStripLoadingTest {
    @get:Rule
    val composeTestRule = createTakeDownKeyboardComposeRule()

    @get:Rule
    val leanback = LeanbackRule()

    private val requesters = listOf("details", "cast", "videos").associateWith { FocusRequester() }

    @Test
    fun `a loading tab is where the loaded tab is, and the same size`() {
        composeTestRule.assertSkeletonReservesGeometry(
            anchors = listOf(TvDetailAnchors.tab(0), TvDetailAnchors.tab(1), TvDetailAnchors.tab(2)),
            checkStartEdge = true,
            checkSize = true,
        ) { resolved -> Strip(loading = !resolved) }
    }

    @Test
    fun `a loading tab takes focus and the d-pad moves it along the tabs`() {
        composeTestRule.setContent { Strip(loading = true) }
        composeTestRule.waitForIdle()

        composeTestRule.runOnIdle { requesters.getValue("details").requestFocus() }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Details").assertIsFocused()

        composeTestRule.onRoot().performKeyInput { pressKey(Key.DirectionRight) }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("Cast").assertIsFocused()
    }

    @androidx.compose.runtime.Composable
    private fun Strip(loading: Boolean) {
        BingeTvTheme(reduceMotion = true) {
            val tabs = tvDetailLoadingTabs("details" to "Details", "cast" to "Cast", "videos" to "Videos")
            TvDetailTabStrip(
                tabs = tabs,
                selectedKey = "details",
                expanded = false,
                requesters = requesters,
                onExpand = {},
                onFocusTab = {},
                onUpFromTop = {},
                loading = loading,
            )
        }
    }
}
