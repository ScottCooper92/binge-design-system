package com.binge.designsystem.testing

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.binge.designsystem.preview.LocalSampleSystemFont
import com.binge.designsystem.catalog.BingeChoiceWorstCaseSample
import com.binge.designsystem.catalog.BingeConfirmDialogShortActionsWorstCaseSample
import com.binge.designsystem.catalog.BingeConfirmDialogSwitchWorstCaseSample
import com.binge.designsystem.catalog.BingeConfirmDialogWorstCaseSample
import com.binge.designsystem.catalog.BingeMessageDialogWorstCaseSample
import com.binge.designsystem.catalog.BingeStopSliderWorstCaseSample
import com.binge.designsystem.catalog.CheckboxRowWorstCaseSample
import com.binge.designsystem.catalog.DateBoundFieldsLongLabelsSample
import com.binge.designsystem.catalog.ItemGroupWideTrailingWorstCaseSample
import com.binge.designsystem.catalog.ItemGroupWorstCaseSample
import com.binge.designsystem.catalog.LabelledIconButtonSpanishRowSample
import com.binge.designsystem.catalog.ListRowWorstCaseSample
import com.binge.designsystem.catalog.MediaCardWorstCaseSample
import com.binge.designsystem.catalog.PersonCardWorstCaseSample
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * [WorstCaseFixturesTest] again with the device font on: its widths differ from Outfit's, so a row that fits in one can clip in the other.
 * The shared rows with every optional line filled and long text, at font scales 1.3 and 2.0, each through
 * [assertNoTextClipped]. A row that is fine on a short title and a small font is the usual way a clip ships.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = android.app.Application::class, qualifiers = "w412dp-h8000dp")
// Native graphics, because legacy graphics measures text at a pixel a character and nothing would wrap.
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class WorstCaseFixturesSystemFontTest {
    @get:Rule
    val rule = createTakeDownComposeRule()

    private fun check(
        fontScale: Float,
        allowBrokenWords: Boolean = false,
        sample: @Composable () -> Unit,
    ) {
        rule.setContent {
            val density = LocalDensity.current
            CompositionLocalProvider(
                LocalDensity provides Density(density.density, fontScale = fontScale),
                LocalSampleSystemFont provides true,
            ) {
                Box(Modifier.width(PHONE_WIDTH)) { sample() }
            }
        }
        rule.waitForIdle()
        val checked = rule.assertNoTextClipped(allowBrokenWords = allowBrokenWords)
        // A pass that checked nothing is no pass: scrolling content is skipped, and these rows must not hide in it.
        assertTrue("only $checked text nodes were checked", checked >= MIN_CHECKED)
    }

    @Test fun `date bound fields at 1_3`() = check(FONT_13) { DateBoundFieldsLongLabelsSample() }

    @Test fun `date bound fields at 2_0`() = check(FONT_20) { DateBoundFieldsLongLabelsSample() }

    @Test fun `labelled icon buttons at 1_3`() = check(FONT_13) { LabelledIconButtonSpanishRowSample() }

    @Test fun `labelled icon buttons at 2_0`() = check(FONT_20) { LabelledIconButtonSpanishRowSample() }

    @Test fun `a person card at 1_3`() = check(FONT_13) { PersonCardWorstCaseSample() }

    @Test fun `a person card at 2_0`() = check(FONT_20) { PersonCardWorstCaseSample() }

    @Test fun `a list row at 1_3`() = check(FONT_13) { ListRowWorstCaseSample() }

    @Test fun `a list row at 2_0`() = check(FONT_20) { ListRowWorstCaseSample() }

    @Test fun `an item group at 1_3`() = check(FONT_13) { ItemGroupWorstCaseSample() }

    @Test fun `an item group at 2_0`() = check(FONT_20) { ItemGroupWorstCaseSample() }

    @Test fun `an item group row with a wide trailing slot at 1_3`() = check(FONT_13) { ItemGroupWideTrailingWorstCaseSample() }

    @Test fun `an item group row with a wide trailing slot at 2_0`() = check(FONT_20) { ItemGroupWideTrailingWorstCaseSample() }

    @Test fun `a checkbox row at 1_3`() = check(FONT_13) { CheckboxRowWorstCaseSample() }

    @Test fun `a checkbox row at 2_0`() = check(FONT_20) { CheckboxRowWorstCaseSample() }

    @Test fun `a choice sheet at 1_3`() = check(FONT_13) { BingeChoiceWorstCaseSample() }

    @Test fun `a choice sheet at 2_0`() = check(FONT_20) { BingeChoiceWorstCaseSample() }

    @Test fun `a confirm dialog at 1_3`() = check(FONT_13) { BingeConfirmDialogWorstCaseSample() }

    @Test fun `a confirm dialog at 2_0`() = check(FONT_20) { BingeConfirmDialogWorstCaseSample() }

    @Test fun `a stop slider at 1_3`() = check(FONT_13) { BingeStopSliderWorstCaseSample() }

    @Test fun `a stop slider at 2_0`() = check(FONT_20) { BingeStopSliderWorstCaseSample() }

    @Test fun `a confirm dialog with its switch on at 1_3`() = check(FONT_13) { BingeConfirmDialogSwitchWorstCaseSample() }

    @Test fun `a confirm dialog with its switch on at 2_0`() = check(FONT_20) { BingeConfirmDialogSwitchWorstCaseSample() }

    @Test fun `a confirm dialog with short actions at 1_3`() = check(FONT_13) { BingeConfirmDialogShortActionsWorstCaseSample() }

    @Test fun `a confirm dialog with short actions at 2_0`() = check(FONT_20) { BingeConfirmDialogShortActionsWorstCaseSample() }

    @Test fun `a message dialog at 1_3`() = check(FONT_13) { BingeMessageDialogWorstCaseSample() }

    @Test fun `a message dialog at 2_0`() = check(FONT_20) { BingeMessageDialogWorstCaseSample() }

    @Test fun `a media card at 1_3`() = check(FONT_13) { MediaCardWorstCaseSample() }

    @Test fun `a media card at 2_0`() = check(FONT_20) { MediaCardWorstCaseSample() }

    private companion object {
        val PHONE_WIDTH = 412.dp
        const val MIN_CHECKED = 3
        const val FONT_13 = 1.3f
        const val FONT_20 = 2.0f
    }
}
