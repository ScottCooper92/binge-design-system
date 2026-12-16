package com.binge.designsystem.tv.catalog

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.android.tools.screenshot.PreviewTest
import com.binge.designsystem.tv.preview.TvPreviews
import com.binge.designsystem.tv.preview.TvScreenshotTheme

/** Screenshot coverage for the hub's poster card and the backdrop's text band. */
class TvPosterCardSamplesScreenshotTest {
    @PreviewTest
    @TvPreviews
    @Composable
    fun cards() = Frame { TvPosterCardSample() }

    @PreviewTest
    @TvPreviews
    @Composable
    fun noArt() = Frame { TvPosterCardNoArtSample() }

    @PreviewTest
    @TvPreviews
    @Composable
    fun backdropCopy() = Frame { TvBackdropCopySample() }

    @PreviewTest
    @TvPreviews
    @Composable
    fun backdropArtwork() = Frame { TvBackdropArtworkSample() }

    @Composable
    private fun Frame(content: @Composable () -> Unit) {
        TvScreenshotTheme(modifier = Modifier.fillMaxSize()) {
            content()
        }
    }
}
