package com.binge.designsystem.catalog

import androidx.compose.runtime.Composable
import com.android.tools.screenshot.PreviewTest
import com.binge.designsystem.preview.ComponentPreviews

/** Screenshot coverage for [BingeTooltip][com.binge.designsystem.component.BingeTooltip]: the anchor at rest (the open bubble is a popup the renderer does not draw; see the demo). */
class BingeTooltipSamplesScreenshotTest {
    @PreviewTest
    @ComponentPreviews
    @Composable
    fun Anchor() {
        BingeTooltipSample()
    }
}
