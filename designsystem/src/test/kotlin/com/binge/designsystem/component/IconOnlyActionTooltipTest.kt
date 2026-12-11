package com.binge.designsystem.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performTouchInput
import com.binge.designsystem.template.FilterControlUi
import com.binge.designsystem.template.FilterOptionUi
import com.binge.designsystem.template.FilterSectionContent
import com.binge.designsystem.template.FilterSectionUi
import com.binge.designsystem.testing.TestTheme
import com.binge.designsystem.testing.createTakeDownComposeRule
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.time.LocalDate

/** Each plain icon-only action in the library names itself in a [BingeTooltip] on long press, and not at rest. */
@OptIn(DesignSystemInternalApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = android.app.Application::class)
class IconOnlyActionTooltipTest {
    @get:Rule
    val rule = createTakeDownComposeRule()

    private fun assertTooltipOnLongPress(label: String, content: @Composable () -> Unit) {
        rule.setContent { TestTheme { content() } }
        rule.onNodeWithText(label).assertDoesNotExist()

        rule.onNodeWithContentDescription(label).performTouchInput { longClick() }
        rule.waitForIdle()

        rule.onNodeWithText(label).assertIsDisplayed()
    }

    @Test
    fun `the sheet top bar close shows its description on long press`() =
        assertTooltipOnLongPress("Close") { BingeSheetTopBar(title = "Sheet", onClose = {}) }

    @Test
    fun `the sheet page header back shows its description on long press`() =
        assertTooltipOnLongPress("Back") { BingeSheetPageHeader(onBack = {}, title = "Page") }

    @Test
    fun `the snackbar dismiss shows its description on long press`() =
        assertTooltipOnLongPress("Dismiss") {
            BingeSnackbar(
                message = "Saved",
                actionLabel = null,
                onActionClick = {},
                showDismissAction = true,
                onDismissRequest = {},
            )
        }

    @Test
    fun `the hint card dismiss shows its description on long press`() =
        assertTooltipOnLongPress("Dismiss") { HintCard(text = "A hint", onDismissRequest = {}) }

    @Test
    fun `the reveal toggle shows its description on long press`() =
        assertTooltipOnLongPress("Show the value") { RevealToggle(revealed = false, onToggle = {}) }

    @Test
    fun `the text entry expand shows its description on long press`() =
        assertTooltipOnLongPress("Expand to full screen") {
            TextEntrySurface(
                title = "Note",
                value = "x",
                onValueChange = {},
                onSubmit = {},
                onCancel = {},
                submitLabel = "Save",
                onExpandToggle = {},
            )
        }

    @Test
    fun `the collapsed filter action shows its description on long press`() =
        assertTooltipOnLongPress("Filters") {
            CollapsedFilterAction(
                activeCount = 0,
                enabled = true,
                collapsedFraction = 1f,
                contentDescription = "Filters",
                onClick = {},
            )
        }

    @Test
    fun `the hidden collapsed filter action shows no tooltip on long press`() {
        rule.setContent {
            TestTheme {
                Box(Modifier.testTag("slot")) {
                    CollapsedFilterAction(
                        activeCount = 0,
                        enabled = true,
                        collapsedFraction = 0f,
                        contentDescription = "Filters",
                        onClick = {},
                    )
                }
            }
        }

        rule.onNodeWithTag("slot").performTouchInput { longClick() }
        rule.waitForIdle()

        rule.onNodeWithText("Filters").assertDoesNotExist()
    }

    @Test
    fun `the year stepper shows its description on long press`() =
        assertTooltipOnLongPress("Next year") {
            MonthYearPickerContent(
                title = "Pick",
                mode = MonthYearPickerMode.MonthAndYear,
                selection = MonthYearSelection(),
                yearRange = 2000..2020,
                defaultYear = 2010,
                yearsOpen = false,
                onYearsOpenChange = {},
                onSelectionChange = {},
                onConfirm = {},
                onDismissRequest = {},
            )
        }

    @Test
    fun `the date bound clear shows its description on long press`() =
        assertTooltipOnLongPress("Clear start") {
            BingeDateBoundFields(
                from = LocalDate.of(2020, 1, 1),
                to = null,
                fromLabel = "From",
                toLabel = "To",
                fromClearDescription = "Clear start",
                toClearDescription = "Clear end",
                onFromChange = {},
                onToChange = {},
                fromMaximum = null,
                toMinimum = null,
                today = LocalDate.of(2024, 1, 1),
            )
        }

    @Test
    fun `the number slider stepper shows its description on long press`() =
        assertTooltipOnLongPress("Increase Size") {
            BingeNumberSlider(
                value = 5,
                onValueChange = {},
                range = 0..10,
                format = { it.toString() },
                description = "Size",
            )
        }

    @Test
    fun `the media card action shows its description on long press`() =
        assertTooltipOnLongPress("Remove") {
            MediaCard(
                posterUrl = null,
                title = "A film",
                rating = null,
                onClick = {},
                topEndAction = MediaCardAction(Icons.Filled.Close, "Remove", onClick = {}),
            )
        }

    @Test
    fun `the filter detail back shows its description on long press`() =
        assertTooltipOnLongPress("Back") {
            Column {
                FilterSectionContent(
                    section = FilterSectionUi(
                        id = "genre",
                        title = "Genres",
                        control = FilterControlUi.MultiChoice(
                            options = listOf(FilterOptionUi("action", "Action")),
                            includedIds = emptySet(),
                            excludedIds = emptySet(),
                        ),
                    ),
                    clearLabel = "Clear",
                    clearEnabled = true,
                    doneLabel = "Apply",
                    onClear = {},
                    onDone = {},
                    onBack = {},
                )
            }
        }
}
