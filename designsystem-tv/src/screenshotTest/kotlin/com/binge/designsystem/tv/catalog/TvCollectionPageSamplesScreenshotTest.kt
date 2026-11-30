package com.binge.designsystem.tv.catalog

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.android.tools.screenshot.PreviewTest
import com.binge.designsystem.tv.preview.TvPreviews
import com.binge.designsystem.tv.preview.TvScreenshotTheme
import com.binge.designsystem.tv.preview.TvWorstCaseFontPreviews

/** Screenshot coverage for the collection page: at rest, the row focused, the reader, every optional field absent, a collection of one, no titles, loading and failed, and the longest copy at font scales 1.3 and 2.0. */
class TvCollectionPageSamplesScreenshotTest {
    @PreviewTest
    @TvPreviews
    @Composable
    fun page() = Frame { TvCollectionPageSample() }

    @PreviewTest
    @TvPreviews
    @Composable
    fun rowFocused() = Frame { TvCollectionPageRowFocusedSample() }

    @PreviewTest
    @TvPreviews
    @Composable
    fun reader() = Frame { TvCollectionPageReaderSample() }

    @PreviewTest
    @TvPreviews
    @Composable
    fun bare() = Frame { TvCollectionPageBareSample() }

    @PreviewTest
    @TvPreviews
    @Composable
    fun ofOne() = Frame { TvCollectionPageOfOneSample() }

    @PreviewTest
    @TvPreviews
    @Composable
    fun noParts() = Frame { TvCollectionPageNoPartsSample() }

    @PreviewTest
    @TvPreviews
    @Composable
    fun loading() = Frame { TvCollectionPageLoadingSample() }

    @PreviewTest
    @TvPreviews
    @Composable
    fun failed() = Frame { TvCollectionPageFailedSample() }

    @PreviewTest
    @TvWorstCaseFontPreviews
    @Composable
    fun worstCase() = Frame { TvCollectionPageWorstCaseSample() }

    @PreviewTest
    @TvWorstCaseFontPreviews
    @Composable
    fun bareLarge() = Frame { TvCollectionPageBareSample() }

    @PreviewTest
    @TvWorstCaseFontPreviews
    @Composable
    fun ofOneLarge() = Frame { TvCollectionPageOfOneSample() }

    @Composable
    private fun Frame(content: @Composable () -> Unit) {
        TvScreenshotTheme(modifier = Modifier.fillMaxSize()) {
            content()
        }
    }
}
