package com.binge.designsystem.tv.catalog

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.android.tools.screenshot.PreviewTest
import com.binge.designsystem.tv.preview.TvPreviews
import com.binge.designsystem.tv.preview.TvScreenshotTheme

/** Screenshot coverage for the form note and the one-time link code. */
class TvFormNoteSamplesScreenshotTest {
    @PreviewTest
    @TvPreviews
    @Composable
    fun note() = Frame { TvFormNoteSample() }

    @PreviewTest
    @TvPreviews
    @Composable
    fun linkCode() = Frame { TvLinkCodeSample() }

    @Composable
    private fun Frame(content: @Composable () -> Unit) {
        TvScreenshotTheme(modifier = Modifier.fillMaxSize()) {
            content()
        }
    }
}
