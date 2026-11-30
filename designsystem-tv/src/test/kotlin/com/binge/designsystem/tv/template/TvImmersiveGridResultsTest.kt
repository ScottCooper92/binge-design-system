package com.binge.designsystem.tv.template

import android.app.Application
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp
import com.binge.designsystem.ErrorKind
import com.binge.designsystem.testing.createTakeDownKeyboardComposeRule
import com.binge.designsystem.tv.testing.LeanbackRule
import com.binge.designsystem.tv.theme.BingeTvTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

private const val MESSAGE = "message"

/**
 * The [TvGridResults] overload of [TvImmersiveGrid]: items draw cells, and a failure or an empty result takes the pane with
 * the `message` slot, as [TvImmersiveGridContent.Message] did.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = Application::class, qualifiers = "w960dp-h540dp-television-xhdpi")
class TvImmersiveGridResultsTest {
    @get:Rule(order = 0)
    val leanback = LeanbackRule()

    @get:Rule(order = 1)
    val composeTestRule = createTakeDownKeyboardComposeRule()

    private var results by mutableStateOf<TvGridResults<Int>>(TvGridResults.Items(count = 3, key = { it }, at = { it }))

    @Test
    fun `items draw cells and no message`() {
        setGrid()

        composeTestRule.onNodeWithTag("cell-0").assertExists()
        composeTestRule.onNodeWithTag(MESSAGE).assertDoesNotExist()
    }

    @Test
    fun `an error and an empty result each take the pane with the message`() {
        setGrid()

        results = TvGridResults.Error(ErrorKind.Server)
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag(MESSAGE).assertExists()
        composeTestRule.onNodeWithTag("cell-0").assertDoesNotExist()

        results = TvGridResults.Empty
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag(MESSAGE).assertExists()
    }

    private fun setGrid() {
        composeTestRule.setContent {
            BingeTvTheme {
                TvImmersiveGrid(
                    heading = "Heading",
                    results = results,
                    onItemClick = {},
                    artwork = {},
                    copy = {},
                    hosting = TvPageHosting.Destination,
                    message = { Box(Modifier.size(48.dp).testTag(MESSAGE)) },
                ) { item, _, _, _, cellModifier ->
                    Box(cellModifier.height(24.dp).testTag("cell-$item"))
                }
            }
        }
        composeTestRule.waitForIdle()
    }
}
