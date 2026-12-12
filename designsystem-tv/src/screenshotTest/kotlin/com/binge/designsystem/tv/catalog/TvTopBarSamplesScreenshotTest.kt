package com.binge.designsystem.tv.catalog

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.android.tools.screenshot.PreviewTest
import com.binge.designsystem.tv.preview.TvPreviews
import com.binge.designsystem.tv.preview.TvScreenshotTheme
import com.binge.designsystem.tv.preview.TvWorstCaseFontPreviews

/** Screenshot coverage for the TV account menu in a top-end avatar and gear row, and for the tab top bar scaffold: at rest, behind the bar, with pending tabs and crowded tabs. */
class TvTopBarSamplesScreenshotTest {
    /** The open menu with Sign out's confirm over it, and the scaffold's own seeds doing the same: both draw the question without a window. */
    @PreviewTest
    @TvPreviews
    @Composable
    fun accountMenuConfirming() = Frame { TvAccountMenuConfirmingSample() }

    @PreviewTest
    @TvPreviews
    @Composable
    fun tabScaffoldAccountConfirm() = Frame { TvTopBarScaffoldAccountConfirmSample() }

    /** The account menu closed in the trailing slot: the avatar and the gear. */
    @PreviewTest
    @TvPreviews
    @Composable
    fun accountMenuClosed() = Frame { TvAccountMenuSample() }

    /** The menu open below the avatar: the header, the quota line and the rows, Sign out last. */
    @PreviewTest
    @TvPreviews
    @Composable
    fun accountMenuOpen() = Frame { TvAccountMenuOpenSample() }

    /** The open menu at 1.3x and 2x font: the rows stay on one line and nothing is clipped. */
    @PreviewTest
    @TvWorstCaseFontPreviews
    @Composable
    fun accountMenuOpenLargeFont() = Frame { TvAccountMenuOpenSample() }

    /** A short name and no extra line: the panel hugs its content at the minimum width. */
    @PreviewTest
    @TvPreviews
    @Composable
    fun accountMenuShort() = Frame { TvAccountMenuShortSample() }

    /** A row focused: the full-width white pill with dark icon and text. */
    @PreviewTest
    @TvPreviews
    @Composable
    fun accountMenuRowFocused() = Frame { TvAccountMenuFocusedRowSample() }

    /** The focused row at 1.3x and 2x font. */
    @PreviewTest
    @TvWorstCaseFontPreviews
    @Composable
    fun accountMenuRowFocusedLargeFont() = Frame { TvAccountMenuFocusedRowSample() }

    /** Sign out focused: the destructive fill, not a white pill. */
    @PreviewTest
    @TvPreviews
    @Composable
    fun accountMenuDestructiveFocused() = Frame { TvAccountMenuFocusedDestructiveSample() }

    /** The menu opened over the avatar at a bar's end: the header's avatar is on the bar's, and the panel grows toward the start. */
    @PreviewTest
    @TvPreviews
    @Composable
    fun accountMenuOverAvatar() = Frame { TvAccountMenuOverAvatarSample() }

    /** The menu opened over the avatar at a leading corner: the header's avatar is on the bar's, and the panel grows toward the end. */
    @PreviewTest
    @TvPreviews
    @Composable
    fun accountMenuOverAvatarStart() = Frame { TvAccountMenuOverAvatarStartSample() }

    /** The menu anchored at the start: the panel is level with the avatar's start and grows toward the end. */
    @PreviewTest
    @TvPreviews
    @Composable
    fun accountMenuStart() = Frame { TvAccountMenuStartSample() }

    /** The avatar as the bar's current destination: its ring is drawn faintly. */
    @PreviewTest
    @TvPreviews
    @Composable
    fun accountMenuSelected() = Frame { TvAccountMenuSelectedSample() }

    /** The current destination with the menu open below it. */
    @PreviewTest
    @TvPreviews
    @Composable
    fun accountMenuSelectedOpen() = Frame { TvAccountMenuSelectedOpenSample() }

    /** The tab scaffold at rest: the avatar, three tabs with Search as an icon, the gear, and the page below. */
    @PreviewTest
    @TvPreviews
    @Composable
    fun tabScaffold() = Frame { TvTopBarScaffoldSample() }

    /** `contentBehindBar`: a full-bleed backdrop runs behind the bar, which draws over it on a scrim; the page clears it by the inset. */
    @PreviewTest
    @TvPreviews
    @Composable
    fun tabScaffoldBehindBar() = Frame { TvTopBarScaffoldBehindBarSample() }

    /** The tab scaffold's account avatar signed in, as the current destination, and focused. */
    @PreviewTest
    @TvPreviews
    @Composable
    fun tabAvatarSignedIn() = Frame { TvTopBarAvatarSample() }

    @PreviewTest
    @TvPreviews
    @Composable
    fun tabAvatarSignedOut() = Frame { TvTopBarAvatarSignedOutSample() }

    /** The avatar's menu open with its detail line, a Demo tag beside the name and an extra line under the header. */
    @PreviewTest
    @TvPreviews
    @Composable
    fun tabScaffoldAccountMenu() = Frame { TvTopBarScaffoldAccountMenuSample() }

    /** The avatar at the end of the bar, beside the gear, at 1x and at 2x font. */
    @PreviewTest
    @TvPreviews
    @TvWorstCaseFontPreviews
    @Composable
    fun tabScaffoldAccountEnd() = Frame { TvTopBarScaffoldAccountEndSample() }

    /** The end-placed avatar's menu open, anchored to the right, at 1x and at 2x font. */
    @PreviewTest
    @TvPreviews
    @TvWorstCaseFontPreviews
    @Composable
    fun tabScaffoldAccountEndMenu() = Frame { TvTopBarScaffoldAccountEndMenuSample() }

    /** Tabs the server has not resolved yet are hidden, and the selected tab is kept. */
    @PreviewTest
    @TvPreviews
    @Composable
    fun tabScaffoldPendingTabs() = Frame { TvTopBarScaffoldPendingTabsSample() }

    @PreviewTest
    @TvPreviews
    @Composable
    fun tabScaffoldCrowded() = Frame { TvTopBarScaffoldCrowdedSample() }

    @Composable
    private fun Frame(content: @Composable () -> Unit) {
        TvScreenshotTheme(modifier = Modifier.fillMaxSize()) {
            content()
        }
    }
}
