package com.binge.designsystem.tv.catalog

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.android.tools.screenshot.PreviewTest
import com.binge.designsystem.tv.preview.TvPreviews
import com.binge.designsystem.tv.preview.TvScreenshotTheme

/** Screenshot coverage for the TV skeleton pages: the immersive hub's loading states. */
class TvSkeletonSamplesScreenshotTest {
    @PreviewTest
    @TvPreviews
    @Composable
    fun hub() = Frame { TvImmersiveHubSkeletonSample() }

    @PreviewTest
    @TvPreviews
    @Composable
    fun detailRows() = Frame { TvDetailRowsSkeletonSample() }

    @PreviewTest
    @TvPreviews
    @Composable
    fun plates() = Frame { TvSkeletonPlateSample() }

    @PreviewTest
    @TvPreviews
    @Composable
    fun mediaGrid() = Frame { TvMediaGridSkeletonSample() }

    @Composable
    private fun Frame(content: @Composable () -> Unit) {
        TvScreenshotTheme(modifier = Modifier.fillMaxSize()) {
            content()
        }
    }
}
