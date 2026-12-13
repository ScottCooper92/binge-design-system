package com.binge.designsystem.tv.template

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import com.binge.designsystem.testing.createTakeDownKeyboardComposeRule
import com.binge.designsystem.tv.component.TvSideSheetRow
import com.binge.designsystem.tv.component.TvSideSheetStack
import com.binge.designsystem.tv.component.TvSideSheetTitle
import com.binge.designsystem.tv.focus.TvOverlayCloser
import com.binge.designsystem.tv.focus.rememberTvOverlayCloser
import com.binge.designsystem.tv.nav.LocalTvHostedAsOverlay
import com.binge.designsystem.tv.testing.LeanbackRule
import com.binge.designsystem.tv.testing.MainThreadImageLoaderRule
import com.binge.designsystem.tv.testing.pressFocused
import com.binge.designsystem.tv.theme.BingeTvTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

private const val SETTINGS = "Your settings"
private const val FIRST_ROW = "sheet-first"
private const val SECOND_ROW = "sheet-second"

/**
 * A side sheet the app opens from a header button, as a sibling drawn over the profile page. The page holds the D-pad in place, but not a
 * request for focus from a layer above it: the sheet takes focus when it opens, the D-pad stays in the sheet, and closing it returns focus to the
 * button that opened it.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = android.app.Application::class, qualifiers = "w960dp-h540dp-television-xhdpi")
class TvProfilePageSheetTest {
    @get:Rule
    val composeTestRule = createTakeDownKeyboardComposeRule()

    @get:Rule
    val imageLoaderRule = MainThreadImageLoaderRule()

    @get:Rule
    val leanback = LeanbackRule()

    private var sheetOpen by mutableStateOf(false)
    private lateinit var sheetCloser: TvOverlayCloser
    private val rows = listOf(TvHubRow("requests", "Requests", List(3) { TvHubItem("request$it", "Title $it", null, null) }))

    private fun show() {
        composeTestRule.setContent {
            CompositionLocalProvider(LocalTvHostedAsOverlay provides true) {
                BingeTvTheme(reduceMotion = true) {
                    val settings = remember { FocusRequester() }
                    val pageCloser = rememberTvOverlayCloser(restoreTo = null) {}
                    sheetCloser = rememberTvOverlayCloser(restoreTo = settings) { sheetOpen = false }
                    Box(Modifier.fillMaxSize()) {
                        TvProfilePage(
                            state = TvProfilePageState.Ready(
                                TvProfile(
                                    name = "Sample User",
                                    actions = listOf(
                                        TvProfileAction(
                                            SETTINGS,
                                            Icons.Filled.Settings,
                                            onClick = { sheetOpen = true },
                                            focusRequester = settings,
                                        ),
                                    ),
                                ),
                                rows,
                                "Nothing here.",
                            ),
                            closer = pageCloser,
                            onItemClick = { _, _, _ -> },
                            extras = { null },
                            onNeedExtras = {},
                        )
                        if (sheetOpen) {
                            TvSideSheetStack(root = "list", onDismissRequest = { sheetCloser.close() }, closer = sheetCloser) { nav ->
                                TvSideSheetTitle("Settings sheet")
                                TvSideSheetRow("Alpha", onClick = {}, modifier = nav.row("alpha").testTag(FIRST_ROW))
                                TvSideSheetRow("Beta", onClick = {}, modifier = nav.row("beta").testTag(SECOND_ROW))
                            }
                        }
                    }
                }
            }
        }
        composeTestRule.waitForIdle()
    }

    private fun openSheet() {
        composeTestRule.onNode(hasText(SETTINGS) and isFocused()).assertExists()
        composeTestRule.pressFocused(Key.DirectionCenter)
        composeTestRule.waitForIdle()
    }

    @Test
    fun `a sheet opened from a header button takes focus`() {
        show()
        openSheet()

        composeTestRule.onNodeWithText("Settings sheet").assertExists()
        composeTestRule.onNodeWithTag(FIRST_ROW).assertIsFocused()
    }

    @Test
    fun `the D-pad stays in the sheet`() {
        show()
        openSheet()

        composeTestRule.pressFocused(Key.DirectionDown)
        composeTestRule.onNodeWithTag(SECOND_ROW).assertIsFocused()
        composeTestRule.pressFocused(Key.DirectionUp)
        composeTestRule.onNodeWithTag(FIRST_ROW).assertIsFocused()
        composeTestRule.pressFocused(Key.DirectionUp)
        composeTestRule.onNodeWithTag(FIRST_ROW).assertIsFocused()
        assertEquals(1, composeTestRule.onAllNodesFocused())
    }

    @Test
    fun `closing the sheet returns focus to the button that opened it`() {
        show()
        openSheet()

        composeTestRule.runOnIdle { sheetCloser.close() }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("Settings sheet").assertDoesNotExist()
        composeTestRule.onNode(hasText(SETTINGS) and isFocused()).assertExists()
    }

    private fun androidx.compose.ui.test.junit4.ComposeTestRule.onAllNodesFocused(): Int =
        onAllNodes(isFocused()).fetchSemanticsNodes().size
}
