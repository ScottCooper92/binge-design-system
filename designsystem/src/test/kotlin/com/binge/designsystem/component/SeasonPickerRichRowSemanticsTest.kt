package com.binge.designsystem.component

import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithText
import com.binge.designsystem.testing.createTakeDownComposeRule
import com.binge.designsystem.theme.BingeExpressiveTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * A season's poster is decorative: the row's name and subtitle already say which season it is, so a poster description equal to the name would
 * have a screen reader say it twice. One tappable node reads the label once, and the poster adds no description of its own.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = android.app.Application::class)
class SeasonPickerRichRowSemanticsTest {
    @get:Rule
    val rule = createTakeDownComposeRule()

    @Test
    fun `a rich season row reads its label once and its poster adds no description`() {
        rule.setContent {
            BingeExpressiveTheme(dynamicColor = false) {
                SeasonPickerContent(
                    rows = listOf(SeasonRow(1, "Season 1", "2020 · 8 episodes", overview = "How it began.")),
                    selected = 1,
                    onSelect = {},
                )
            }
        }
        rule.waitForIdle()

        rule.onNodeWithText("Season 1", useUnmergedTree = false).assertExists()
        val row = rule.onNode(hasClickAction() and hasText("Season 1")).fetchSemanticsNode()
        val spoken = row.config
            .getOrNull(SemanticsProperties.Text)
            .orEmpty()
            .map { it.text }
        assertEquals(1, spoken.count { it == "Season 1" })
        assertNull(row.config.getOrNull(SemanticsProperties.ContentDescription))
    }

    @Test
    fun `an icon season row is one selectable radio button, selected only for the chosen season`() {
        rule.setContent {
            BingeExpressiveTheme(dynamicColor = false) {
                SeasonPickerContent(
                    rows = listOf(SeasonRow(1, "Season 1", "8 episodes"), SeasonRow(2, "Season 2", "8 episodes")),
                    selected = 2,
                    onSelect = {},
                )
            }
        }
        rule.waitForIdle()

        val radio = SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.RadioButton)
        rule.onNode(hasText("Season 2")).assert(radio).assertIsSelected()
        rule.onNode(hasText("Season 1")).assert(radio).assertIsNotSelected()
    }
}
