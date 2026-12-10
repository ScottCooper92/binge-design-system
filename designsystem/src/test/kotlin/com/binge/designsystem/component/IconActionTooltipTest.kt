package com.binge.designsystem.component

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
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

/** The icon-only actions name themselves in a [BingeTooltip] on long press, and not at rest. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = android.app.Application::class)
class IconActionTooltipTest {
    @get:Rule
    val rule = createTakeDownComposeRule()

    @Test
    fun `a bar icon action shows its description on long press`() {
        rule.setContent { TestTheme { BingeBarIconAction(Icons.Filled.Search, "Search", onClick = {}) } }
        rule.onNodeWithText("Search").assertDoesNotExist()

        rule.onNodeWithContentDescription("Search").performTouchInput { longClick() }
        rule.waitForIdle()

        rule.onNodeWithText("Search").assertIsDisplayed()
    }

    @Test
    fun `an expressive icon button shows its description on long press`() {
        rule.setContent {
            TestTheme {
                ExpressiveIconButton(onClick = {}, icon = Icons.Filled.Search, contentDescription = "Find", tone = IconButtonTone.Tonal)
            }
        }
        rule.onNodeWithText("Find").assertDoesNotExist()

        rule.onNodeWithContentDescription("Find").performTouchInput { longClick() }
        rule.waitForIdle()

        rule.onNodeWithText("Find").assertIsDisplayed()
    }
}
