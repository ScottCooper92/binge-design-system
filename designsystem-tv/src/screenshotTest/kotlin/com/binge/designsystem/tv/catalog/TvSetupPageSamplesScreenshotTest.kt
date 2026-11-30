package com.binge.designsystem.tv.catalog

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.android.tools.screenshot.PreviewTest
import com.binge.designsystem.tv.preview.TvPreviews
import com.binge.designsystem.tv.preview.TvScreenshotTheme

/** Screenshot coverage for the setup page and its method list: one frame per mockup screen. */
class TvSetupPageSamplesScreenshotTest {
    @PreviewTest
    @TvPreviews
    @Composable
    fun methodList() = Frame { TvMethodListSample() }

    @PreviewTest
    @TvPreviews
    @Composable
    fun setupAddress() = Frame { TvSetupPageAddressSample() }

    @PreviewTest
    @TvPreviews
    @Composable
    fun setupTypedAddress() = Frame { TvSetupPageTypedAddressSample() }

    @PreviewTest
    @TvPreviews
    @Composable
    fun setupSignIn() = Frame { TvSetupPageSignInSample() }

    @PreviewTest
    @TvPreviews
    @Composable
    fun setupCode() = Frame { TvSetupPageCodeSample() }

    @PreviewTest
    @TvPreviews
    @Composable
    fun setupReconnect() = Frame { TvSetupPageReconnectSample() }

    @Composable
    private fun Frame(content: @Composable () -> Unit) {
        TvScreenshotTheme(modifier = Modifier.fillMaxSize()) {
            content()
        }
    }
}
