package com.binge.designsystem.tv.catalog

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.android.tools.screenshot.PreviewTest
import com.binge.designsystem.tv.preview.TvPreviews
import com.binge.designsystem.tv.preview.TvScreenshotTheme

/** Screenshot coverage for the "scan this with your phone" body. */
class TvPhoneCodeSamplesScreenshotTest {
    @PreviewTest
    @TvPreviews
    @Composable
    fun rest() = Frame { TvPhoneCodeSample() }

    @PreviewTest
    @TvPreviews
    @Composable
    fun focused() = Frame { TvPhoneCodeFocusedSample() }

    @Composable
    private fun Frame(content: @Composable () -> Unit) {
        TvScreenshotTheme(modifier = Modifier.fillMaxSize()) {
            content()
        }
    }
}
