package com.binge.designsystem.tv.catalog

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.android.tools.screenshot.PreviewTest
import com.binge.designsystem.tv.preview.TvPreviews
import com.binge.designsystem.tv.preview.TvScreenshotTheme

/** Screenshot coverage for a tab that reports its scroll to the detail page's top fade: scrolled, with the lines under the tabs faded. */
class TvTopFadeSourceSamplesScreenshotTest {
    @PreviewTest
    @TvPreviews
    @Composable
    fun scrolled() = TvScreenshotTheme(modifier = Modifier.fillMaxSize()) { TvTopFadeSourceSample() }
}
