package com.binge.designsystem.catalog

import androidx.compose.runtime.Composable
import com.android.tools.screenshot.PreviewTest
import com.binge.designsystem.preview.SystemFontPreviews

/**
 * The theme's `systemFont` option on a representative set: a row, a footer of buttons, a top bar, a sheet, a score and a dialog.
 * Each renders the same sample the Outfit frames do, in the device font (Roboto in the renderer), at 1.0 and at 2.0. The sizes, weights and
 * line heights are the same, so a clip that shows here comes from the family's widths alone.
 */
class SystemFontSamplesScreenshotTest {
    @PreviewTest
    @SystemFontPreviews
    @Composable
    fun ListRow() {
        ListRowWorstCaseSample()
    }

    @PreviewTest
    @SystemFontPreviews
    @Composable
    fun FormFooter() {
        FormFooterWorstCaseSample()
    }

    @PreviewTest
    @SystemFontPreviews
    @Composable
    fun TopBar() {
        DetailOverlayTopBarRestingSample()
    }

    @PreviewTest
    @SystemFontPreviews
    @Composable
    fun Sheet() {
        BingeFieldsSheetSample()
    }

    @PreviewTest
    @SystemFontPreviews
    @Composable
    fun Score() {
        ExternalScoreLineSample()
    }

    @PreviewTest
    @SystemFontPreviews
    @Composable
    fun Dialog() {
        BingeConfirmDialogWorstCaseSample()
    }
}
