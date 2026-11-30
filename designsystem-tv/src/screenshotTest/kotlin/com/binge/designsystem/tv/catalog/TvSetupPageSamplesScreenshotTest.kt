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
    fun codePanel() = Frame { TvCodePanelSample() }

    @PreviewTest
    @TvPreviews
    @Composable
    fun previewFrame() = Frame { TvPreviewFrameSample() }

    @PreviewTest
    @TvPreviews
    @Composable
    fun setupDemo() = Frame { TvSetupPageDemoSample() }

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

    @PreviewTest
    @TvPreviews
    @Composable
    fun setupAddressPreparing() = Frame { TvSetupPageAddressPreparingSample() }

    @PreviewTest
    @TvPreviews
    @Composable
    fun setupAddressCodeError() = Frame { TvSetupPageAddressCodeErrorSample() }

    @PreviewTest
    @TvPreviews
    @Composable
    fun setupTypedProblem() = Frame { TvSetupPageTypedAddressProblemSample() }

    @PreviewTest
    @TvPreviews
    @Composable
    fun setupTypedChecking() = Frame { TvSetupPageTypedAddressCheckingSample() }

    @PreviewTest
    @TvPreviews
    @Composable
    fun setupSignInError() = Frame { TvSetupPageSignInErrorSample() }

    @PreviewTest
    @TvPreviews
    @Composable
    fun setupResetSent() = Frame { TvSetupPageSignInResetSentSample() }

    @PreviewTest
    @TvPreviews
    @Composable
    fun setupConnecting() = Frame { TvSetupPageSignInConnectingSample() }

    @PreviewTest
    @TvPreviews
    @Composable
    fun setupApiKeyError() = Frame { TvSetupPageApiKeyErrorSample() }

    @Composable
    private fun Frame(content: @Composable () -> Unit) {
        TvScreenshotTheme(modifier = Modifier.fillMaxSize()) {
            content()
        }
    }
}
