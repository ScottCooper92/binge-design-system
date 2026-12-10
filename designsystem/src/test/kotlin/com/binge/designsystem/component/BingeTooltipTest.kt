package com.binge.designsystem.component

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Icon
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performTouchInput
import com.binge.designsystem.testing.TestTheme
import com.binge.designsystem.testing.createTakeDownComposeRule
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** A [BingeTooltip] draws its content, and shows its text only once the tooltip is open. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = android.app.Application::class)
class BingeTooltipTest {
    @get:Rule
    val rule = createTakeDownComposeRule()

    @Test
    fun `the anchor shows and the label does not at rest`() {
        rule.setContent {
            TestTheme { BingeTooltip("Share") { Icon(Icons.Filled.Share, contentDescription = "Share icon") } }
        }

        rule.onNodeWithContentDescription("Share icon").assertIsDisplayed()
        rule.onNodeWithText("Share").assertDoesNotExist()
    }

    @Test
    fun `an open tooltip shows its label`() {
        rule.setContent {
            TestTheme {
                BingeTooltip("Share") { Icon(Icons.Filled.Share, contentDescription = "Share icon") }
            }
        }
        rule.onNodeWithContentDescription("Share icon").performTouchInput { longClick() }
        rule.waitForIdle()

        rule.onNodeWithText("Share").assertIsDisplayed()
    }
}
