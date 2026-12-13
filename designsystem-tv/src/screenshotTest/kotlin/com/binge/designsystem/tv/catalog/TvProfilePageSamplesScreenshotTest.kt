package com.binge.designsystem.tv.catalog

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.android.tools.screenshot.PreviewTest
import com.binge.designsystem.tv.preview.TvPreviews
import com.binge.designsystem.tv.preview.TvScreenshotTheme
import com.binge.designsystem.tv.preview.TvWorstCaseFontPreviews

/** Screenshot coverage for the profile page: at rest, no buttons, no rows, an allowance with no limit, loading and failed, and the longest copy at font scales 1.3 and 2.0. */
class TvProfilePageSamplesScreenshotTest {
    @PreviewTest
    @TvPreviews
    @Composable
    fun page() = Frame { TvProfilePageSample() }

    @PreviewTest
    @TvPreviews
    @Composable
    fun noActions() = Frame { TvProfilePageNoActionsSample() }

    @PreviewTest
    @TvPreviews
    @Composable
    fun noRows() = Frame { TvProfilePageNoRowsSample() }

    @PreviewTest
    @TvPreviews
    @Composable
    fun unlimited() = Frame { TvProfilePageUnlimitedSample() }

    @PreviewTest
    @TvPreviews
    @Composable
    fun loading() = Frame { TvProfilePageLoadingSample() }

    @PreviewTest
    @TvPreviews
    @Composable
    fun failed() = Frame { TvProfilePageFailedSample() }

    @PreviewTest
    @TvPreviews
    @Composable
    fun skeleton() = Frame { TvProfileSkeletonSample() }

    @PreviewTest
    @TvWorstCaseFontPreviews
    @Composable
    fun worstCase() = Frame { TvProfilePageWorstCaseSample() }

    @PreviewTest
    @TvWorstCaseFontPreviews
    @Composable
    fun loadingLarge() = Frame { TvProfilePageLoadingSample() }

    @Composable
    private fun Frame(content: @Composable () -> Unit) {
        TvScreenshotTheme(modifier = Modifier.fillMaxSize()) {
            content()
        }
    }
}
