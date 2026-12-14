package com.binge.designsystem.catalog

import androidx.compose.runtime.Composable
import com.android.tools.screenshot.PreviewTest
import com.binge.designsystem.preview.ComponentPreviews
import com.binge.designsystem.preview.WorstCaseFontPreviews

/** Screenshot coverage for [com.binge.designsystem.component.BackdropResultCard]: with a status, without one, and with no picture, and the first at 1.3x and 2x font. */
class BackdropResultCardSamplesScreenshotTest {
    @PreviewTest
    @ComponentPreviews
    @WorstCaseFontPreviews
    @Composable
    fun withStatus() = BackdropResultCardSample()

    @PreviewTest
    @ComponentPreviews
    @Composable
    fun noStatus() = BackdropResultCardNoStatusSample()

    @PreviewTest
    @ComponentPreviews
    @Composable
    fun noImage() = BackdropResultCardNoImageSample()
}
