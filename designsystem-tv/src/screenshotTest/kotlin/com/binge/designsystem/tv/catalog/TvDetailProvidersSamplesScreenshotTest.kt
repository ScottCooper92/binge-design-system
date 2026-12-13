package com.binge.designsystem.tv.catalog

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.android.tools.screenshot.PreviewTest
import com.binge.designsystem.tv.preview.TvPreviews
import com.binge.designsystem.tv.preview.TvScreenshotTheme
import com.binge.designsystem.tv.preview.TvWorstCaseFontPreviews

/** Where to watch: the tiers and tiles, a focused logo, a single tier, a tier that overflows, the credit with no header, and the tile's states. */
class TvDetailProvidersSamplesScreenshotTest {
    @PreviewTest
    @TvPreviews
    @Composable
    fun tiersAndTiles() = Frame { TvDetailProvidersSectionSample() }

    @PreviewTest
    @TvPreviews
    @Composable
    fun focusedTile() = Frame { TvDetailProvidersSectionFocusedSample() }

    @PreviewTest
    @TvPreviews
    @Composable
    fun singleTier() = Frame { TvDetailProvidersSectionSingleTierSample() }

    @PreviewTest
    @TvPreviews
    @Composable
    fun overflowingTier() = Frame { TvDetailProvidersSectionOverflowSample() }

    @PreviewTest
    @TvPreviews
    @Composable
    fun creditNoHeader() = Frame { TvDetailProvidersSectionCreditSample() }

    /** The same frame at font scales 1.3 and 2.0: the chips, names and credit must not clip. */
    @PreviewTest
    @TvWorstCaseFontPreviews
    @Composable
    fun creditNoHeaderLargeText() = Frame { TvDetailProvidersSectionCreditSample() }

    @PreviewTest
    @TvPreviews
    @Composable
    fun tileStates() = Frame { TvProviderTileSample() }

    @Composable
    private fun Frame(content: @Composable () -> Unit) {
        TvScreenshotTheme(modifier = Modifier.fillMaxSize()) {
            content()
        }
    }
}
