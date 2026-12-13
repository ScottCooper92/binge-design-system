package com.binge.designsystem.tv.catalog

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.android.tools.screenshot.PreviewTest
import com.binge.designsystem.tv.preview.TvPreviews
import com.binge.designsystem.tv.preview.TvScreenshotTheme
import com.binge.designsystem.tv.preview.TvWorstCaseFontPreviews

/** Screenshot coverage for the person page: at rest, a row focused, a row ending in See all, the reader, every optional field absent, no credits, loading and failed, and the longest copy at font scales 1.3 and 2.0. */
class TvPersonPageSamplesScreenshotTest {
    @PreviewTest
    @TvPreviews
    @Composable
    fun page() = Frame { TvPersonPageSample() }

    @PreviewTest
    @TvPreviews
    @Composable
    fun rowFocused() = Frame { TvPersonPageRowFocusedSample() }

    @PreviewTest
    @TvPreviews
    @Composable
    fun seeAll() = Frame { TvPersonPageSeeAllSample() }

    @PreviewTest
    @TvPreviews
    @Composable
    fun reader() = Frame { TvPersonPageReaderSample() }

    @PreviewTest
    @TvPreviews
    @Composable
    fun bare() = Frame { TvPersonPageBareSample() }

    @PreviewTest
    @TvPreviews
    @Composable
    fun noCredits() = Frame { TvPersonPageNoCreditsSample() }

    @PreviewTest
    @TvPreviews
    @Composable
    fun loading() = Frame { TvPersonPageLoadingSample() }

    @PreviewTest
    @TvPreviews
    @Composable
    fun failed() = Frame { TvPersonPageFailedSample() }

    @PreviewTest
    @TvWorstCaseFontPreviews
    @Composable
    fun worstCase() = Frame { TvPersonPageWorstCaseSample() }

    @PreviewTest
    @TvWorstCaseFontPreviews
    @Composable
    fun bareLarge() = Frame { TvPersonPageBareSample() }

    @PreviewTest
    @TvWorstCaseFontPreviews
    @Composable
    fun noCreditsLarge() = Frame { TvPersonPageNoCreditsSample() }

    @PreviewTest
    @TvWorstCaseFontPreviews
    @Composable
    fun failedLarge() = Frame { TvPersonPageFailedSample() }

    @Composable
    private fun Frame(content: @Composable () -> Unit) {
        TvScreenshotTheme(modifier = Modifier.fillMaxSize()) {
            content()
        }
    }
}
