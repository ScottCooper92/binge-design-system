package com.binge.designsystem.tv.catalog

import android.content.res.Configuration.UI_MODE_NIGHT_YES
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.android.tools.screenshot.PreviewTest
import com.binge.designsystem.tv.preview.TV_PREVIEW_SPEC
import com.binge.designsystem.tv.preview.TvPreviews
import com.binge.designsystem.tv.preview.TvScreenshotTheme

/**
 * Screenshot coverage for the list-and-pane board: focus in the list, focus in the pane, the same two as a filter
 * panel, rows carrying a status mark (with the longest labels, in Spanish), rows that open something of their own
 * (a caller's glyph, a pane of the caller's, a preview of the list a row opens), and the board's skeleton.
 * The pair worth diffing is the first two, where the described row moves from the full fill to the dim accent.
 */
class TvListPaneSamplesScreenshotTest {
    @PreviewTest
    @TvPreviews
    @Composable
    fun board() = Frame { TvListPaneBoardSample() }

    @PreviewTest
    @TvPreviews
    @Composable
    fun boardPaneFocused() = Frame { TvListPaneBoardPaneFocusedSample() }

    @PreviewTest
    @TvPreviews
    @Composable
    fun saveStatusSaving() = Frame { TvListPaneBoardSavingSample() }

    @PreviewTest
    @TvPreviews
    @Composable
    fun saveStatusFailed() = Frame { TvListPaneBoardSaveFailedSample() }

    @PreviewTest
    @TvPreviews
    @Composable
    fun saveStatusRefused() = Frame { TvListPaneBoardSaveRefusedSample() }

    @PreviewTest
    @TvPreviews
    @Composable
    fun filterBoard() = Frame { TvListPaneFilterBoardSample() }

    @PreviewTest
    @TvPreviews
    @Composable
    fun filterBoardPaneFocused() = Frame { TvListPaneFilterBoardPaneFocusedSample() }

    @PreviewTest
    @TvPreviews
    @Composable
    fun rowStatus() = Frame { TvListPaneBoardRowStatusSample() }

    @PreviewTest
    @Preview(name = "tv-es", device = TV_PREVIEW_SPEC, locale = "es", uiMode = UI_MODE_NIGHT_YES)
    @Composable
    fun rowStatusLongLabels() = Frame { TvListPaneBoardRowStatusLongLabelsSample() }

    @PreviewTest
    @TvPreviews
    @Composable
    fun filterBoardTriState() = Frame { TvListPaneFilterBoardTriStateSample() }

    @PreviewTest
    @TvPreviews
    @Composable
    fun filterBoardPinned() = Frame { TvListPaneFilterBoardPinnedSample() }

    @PreviewTest
    @TvPreviews
    @Composable
    fun filterBoardPinnedAction() = Frame { TvListPaneFilterBoardPinnedActionSample() }

    @PreviewTest
    @TvPreviews
    @Composable
    fun boardSkeleton() = Frame { TvListPaneBoardSkeletonSample() }

    @PreviewTest
    @TvPreviews
    @Composable
    fun boardSkeletonRowDetail() = Frame { TvListPaneBoardSkeletonRowDetailSample() }

    @PreviewTest
    @TvPreviews
    @Composable
    fun boardSkeletonGroupNote() = Frame { TvListPaneBoardSkeletonGroupNoteSample() }

    @PreviewTest
    @TvPreviews
    @Composable
    fun boardSkeletonRowIcon() = Frame { TvListPaneBoardSkeletonRowIconSample() }

    @PreviewTest
    @TvPreviews
    @Composable
    fun rowPainter() = Frame { TvListPaneBoardRowPainterSample() }

    @PreviewTest
    @TvPreviews
    @Composable
    fun paneContent() = Frame { TvListPaneBoardPaneContentSample() }

    @PreviewTest
    @TvPreviews
    @Composable
    fun listPreview() = Frame { TvListPaneBoardListPreviewSample() }

    @Composable
    private fun Frame(content: @Composable () -> Unit) {
        TvScreenshotTheme(modifier = Modifier.fillMaxSize()) {
            content()
        }
    }

    @PreviewTest
    @TvPreviews
    @Composable
    fun paneGroupsSheet() = Frame { TvPaneGroupsSheetSample() }
}
