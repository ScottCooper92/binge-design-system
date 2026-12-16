package com.binge.designsystem.tv.catalog

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.android.tools.screenshot.PreviewTest
import com.binge.designsystem.tv.preview.TvPreviews
import com.binge.designsystem.tv.preview.TvScreenshotTheme
import com.binge.designsystem.tv.preview.TvWorstCaseFontPreviews

/**
 * The expanding hub's rows and hero, a frame per state. A frame dispatches no keys, so focus is the parameter the stateless pieces
 * take and the strip is seeded to where ←/→ would have left it; the D-pad movement is covered by `TvExpandingRowsHubFocusTest`.
 */
class TvExpandingRowsSamplesScreenshotTest {
    @PreviewTest
    @TvPreviews
    @Composable
    fun rowResting() = Frame { TvExpandingRowRestingSample() }

    @PreviewTest
    @TvPreviews
    @Composable
    fun rowFocused() = Frame { TvExpandingRowFocusedSample() }

    @PreviewTest
    @TvPreviews
    @Composable
    fun rowActionFailed() = Frame { TvExpandingRowActionFailedSample() }

    @PreviewTest
    @TvPreviews
    @Composable
    fun rowWithRole() = Frame { TvExpandingRowWithRoleSample() }

    @PreviewTest
    @TvPreviews
    @Composable
    fun rowWithRoleLongSynopsis() = Frame { TvExpandingRowWithRoleLongSynopsisSample() }

    @PreviewTest
    @TvPreviews
    @Composable
    fun rowHeldOpen() = Frame { TvExpandingRowHeldOpenSample() }

    @PreviewTest
    @TvPreviews
    @Composable
    fun rowExtrasLoading() = Frame { TvExpandingRowExtrasLoadingSample() }

    @PreviewTest
    @TvPreviews
    @Composable
    fun rowWithoutLogo() = Frame { TvExpandingRowWithoutLogoSample() }

    @PreviewTest
    @TvPreviews
    @Composable
    fun shortRowAtLastTitle() = Frame { TvExpandingShortRowAtLastTitleSample() }

    @PreviewTest
    @TvPreviews
    @Composable
    fun rowWithRuntime() = Frame { TvExpandingRowWithRuntimeSample() }

    @PreviewTest
    @TvPreviews
    @Composable
    fun rowRtl() = Frame { TvExpandingRowRtlSample() }

    @PreviewTest
    @TvPreviews
    @Composable
    fun slotFocused() = Frame { TvExpandingSlotFocusedSample() }

    @PreviewTest
    @TvPreviews
    @Composable
    fun hubLoadingSkeleton() = Frame { TvExpandingHubLoadingSkeletonSample() }

    @PreviewTest
    @TvPreviews
    @Composable
    fun hubLoading() = Frame { TvExpandingHubLoadingSample() }

    @PreviewTest
    @TvPreviews
    @Composable
    fun heroPlateFocused() = Frame { TvExpandingHeroPlateFocusedSample() }

    @PreviewTest
    @TvPreviews
    @Composable
    fun pendingRow() = Frame { TvExpandingPendingRowSample() }

    @PreviewTest
    @TvPreviews
    @Composable
    fun pendingTileRow() = Frame { TvExpandingPendingTileRowSample() }

    @PreviewTest
    @TvPreviews
    @Composable
    fun metaLineWidths() = Frame { TvExpandingMetaLineWidthsSample() }

    @PreviewTest
    @TvPreviews
    @Composable
    fun metaLineRated() = Frame { TvExpandingMetaLineRatedSample() }

    @PreviewTest
    @TvPreviews
    @Composable
    fun heroResting() = Frame { TvExpandingHeroRestingSample() }

    @PreviewTest
    @TvPreviews
    @Composable
    fun heroFocused() = Frame { TvExpandingHeroFocusedSample() }

    @PreviewTest
    @TvPreviews
    @Composable
    fun heroSeries() = Frame { TvExpandingHeroSeriesSample() }

    @PreviewTest
    @TvPreviews
    @Composable
    fun heroExtrasLoading() = Frame { TvExpandingHeroExtrasLoadingSample() }

    @PreviewTest
    @TvPreviews
    @Composable
    fun hubWithHero() = Frame { TvExpandingHubWithHeroSample() }

    @PreviewTest
    @TvPreviews
    @Composable
    fun hubHeroSeeded() = Frame { TvExpandingHubHeroSeededSample() }

    @PreviewTest
    @TvPreviews
    @Composable
    fun retryCardFocused() = Frame { TvExpandingRetryCardSample() }

    @PreviewTest
    @TvWorstCaseFontPreviews
    @Composable
    fun retryCardFocusedLargeFont() = Frame { TvExpandingRetryCardSample() }

    @PreviewTest
    @TvPreviews
    @Composable
    fun hubRowsOnly() = Frame { TvExpandingHubRowsOnlySample() }

    @PreviewTest
    @TvPreviews
    @Composable
    fun seeAllLastTitle() = Frame { TvExpandingSeeAllLastTitleSample() }

    @PreviewTest
    @TvPreviews
    @Composable
    fun seeAllFocused() = Frame { TvExpandingSeeAllFocusedSample() }

    @PreviewTest
    @TvPreviews
    @Composable
    fun singleRow() = Frame { TvExpandingSingleRowSample() }

    @PreviewTest
    @TvPreviews
    @Composable
    fun singleRowRole() = Frame { TvExpandingSingleRowRoleSample() }

    /** The same frame at font scales 1.3 and 2.0: the role and every synopsis line stay whole. */
    @PreviewTest
    @TvWorstCaseFontPreviews
    @Composable
    fun singleRowRoleLargeText() = Frame { TvExpandingSingleRowRoleSample() }

    @PreviewTest
    @TvPreviews
    @Composable
    fun singleRowSeeAll() = Frame { TvExpandingSingleRowSeeAllSample() }

    @PreviewTest
    @TvPreviews
    @Composable
    fun singleRowTiles() = Frame { TvExpandingSingleRowTilesSample() }

    @PreviewTest
    @TvPreviews
    @Composable
    fun singleRowTilesNoLogo() = Frame { TvExpandingSingleRowTilesNoLogoSample() }

    @PreviewTest
    @TvPreviews
    @Composable
    fun singleRowTilesMixed() = Frame { TvExpandingSingleRowTilesMixedSample() }

    @PreviewTest
    @TvPreviews
    @Composable
    fun tileRowMixed() = Frame { TvExpandingTileRowMixedSample() }

    @PreviewTest
    @TvWorstCaseFontPreviews
    @Composable
    fun singleRowTilesMixedLarge() = Frame { TvExpandingSingleRowTilesMixedSample() }

    @PreviewTest
    @TvWorstCaseFontPreviews
    @Composable
    fun tileRowMixedLarge() = Frame { TvExpandingTileRowMixedSample() }

    @PreviewTest
    @TvPreviews
    @Composable
    fun hubSeeAllRow() = Frame { TvExpandingHubSeeAllRowSample() }

    /** The same frame at font scales 1.3 and 2.0. */
    @PreviewTest
    @TvWorstCaseFontPreviews
    @Composable
    fun hubSeeAllRowLargeText() = Frame { TvExpandingHubSeeAllRowSample() }

    @PreviewTest
    @TvPreviews
    @Composable
    fun tileRowLogos() = Frame { TvExpandingTileRowLogosSample() }

    /** The same frame at font scales 1.3 and 2.0. */
    @PreviewTest
    @TvWorstCaseFontPreviews
    @Composable
    fun tileRowLogosLargeText() = Frame { TvExpandingTileRowLogosSample() }

    @PreviewTest
    @TvPreviews
    @Composable
    fun tileRowBackdrops() = Frame { TvExpandingTileRowBackdropsSample() }

    /** The same frame at font scales 1.3 and 2.0. */
    @PreviewTest
    @TvWorstCaseFontPreviews
    @Composable
    fun tileRowBackdropsLargeText() = Frame { TvExpandingTileRowBackdropsSample() }

    @PreviewTest
    @TvPreviews
    @Composable
    fun tileRowMissingImage() = Frame { TvExpandingTileRowMissingImageSample() }

    /** The same frame at font scales 1.3 and 2.0. */
    @PreviewTest
    @TvWorstCaseFontPreviews
    @Composable
    fun tileRowMissingImageLargeText() = Frame { TvExpandingTileRowMissingImageSample() }

    @PreviewTest
    @TvPreviews
    @Composable
    fun rowStatusResting() = Frame { TvExpandingRowStatusRestingSample() }

    /** The same frame at font scales 1.3 and 2.0. */
    @PreviewTest
    @TvWorstCaseFontPreviews
    @Composable
    fun rowStatusRestingLargeText() = Frame { TvExpandingRowStatusRestingSample() }

    @PreviewTest
    @TvPreviews
    @Composable
    fun rowStatusFocused() = Frame { TvExpandingRowStatusFocusedSample() }

    /** The same frame at font scales 1.3 and 2.0. */
    @PreviewTest
    @TvWorstCaseFontPreviews
    @Composable
    fun rowStatusFocusedLargeText() = Frame { TvExpandingRowStatusFocusedSample() }

    @PreviewTest
    @TvPreviews
    @Composable
    fun heroStatusScores() = Frame { TvExpandingHeroStatusScoresSample() }

    /** The same frame at font scales 1.3 and 2.0. */
    @PreviewTest
    @TvWorstCaseFontPreviews
    @Composable
    fun heroStatusScoresLargeText() = Frame { TvExpandingHeroStatusScoresSample() }

    @PreviewTest
    @TvPreviews
    @Composable
    fun heroStatusOnly() = Frame { TvExpandingHeroStatusOnlySample() }

    /** The same frame at font scales 1.3 and 2.0. */
    @PreviewTest
    @TvWorstCaseFontPreviews
    @Composable
    fun heroStatusOnlyLargeText() = Frame { TvExpandingHeroStatusOnlySample() }

    @Composable
    private fun Frame(content: @Composable () -> Unit) {
        TvScreenshotTheme(modifier = Modifier.fillMaxSize()) { Box(Modifier.fillMaxSize()) { content() } }
    }
}
