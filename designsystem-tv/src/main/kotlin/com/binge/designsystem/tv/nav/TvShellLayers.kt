package com.binge.designsystem.tv.nav

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.zIndex
import com.binge.designsystem.tv.focus.TvFocusSink
import com.binge.designsystem.tv.focus.TvOverlayCloser
import com.binge.designsystem.tv.focus.tryRequestFocus
import com.binge.designsystem.tv.focus.tvExitFocusGroup

/**
 * A title's own page over everything, the bar included: it fills the screen, so it takes no top inset. It draws its own
 * background, a page an opaque one and a side sheet its scrim, so a sheet can show the board through. Focus is trapped in
 * it; Back is the page's own, and it closes through [closer], which lets focus go as the exit starts.
 * The page beneath takes focus back through its own hand-off ([TvHandBackHost]).
 * The layer does not move focus into itself when it opens: its content must claim focus on arrival.
 *
 * Compose it after the [TvTopBarScaffold] in the same `Box`, so it draws over the bar, and pass the scaffold `overlayOpen = true`
 * while it is up so the bar's Back and focus rules rest.
 *
 * @need open a title's own page over the top bar and the page beneath it, trapping focus until it closes
 * @group tv
 * @replaces a hand-built top layer over a TvTopBarScaffold
 */
@Composable
fun TvShellTopLayer(
    closer: TvOverlayCloser,
    modifier: Modifier = Modifier,
    content: @Composable (TvOverlayCloser) -> Unit,
) {
    closer.ReportDisposal()
    CompositionLocalProvider(LocalTvTopInset provides Dp.Hairline, LocalTvHostedAsOverlay provides true) {
        TvHandBackHost(
            entry = remember { FocusRequester() },
            active = true,
            modifier = modifier.tvExitFocusGroup { closer.trapping },
        ) { content(closer) }
    }
}

/**
 * A sheet that slides in over everything, the bar included; Back closes it through [closer] unless a page above it
 * ([overlayOpen], a [TvShellTopLayer]) takes Back first. Focus is trapped in it until it closes.
 *
 * @need open a side sheet over the top bar, closed by Back
 * @group tv
 * @replaces a hand-built sheet layer over a TvTopBarScaffold
 */
@Composable
fun TvShellSheet(
    overlayOpen: Boolean,
    closer: TvOverlayCloser,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    closer.ReportDisposal()
    BackHandler(enabled = !overlayOpen, onBack = closer::close)
    CompositionLocalProvider(LocalTvHostedAsOverlay provides true) {
        TvHandBackHost(
            entry = remember { FocusRequester() },
            active = true,
            modifier = modifier.tvExitFocusGroup { closer.trapping },
            content = content,
        )
    }
}

/**
 * A surface whose focus is handed back to it when a page or grid above it closes. Closing parks focus on the wrong
 * card, and a request into a group that already holds focus skips its entry routing, so a [TvFocusSink] takes the parked
 * focus and the hand-off then enters the content's own group through [entry].
 *
 * With [sinkOnlyWhileCovered] the sink is there only while [covered] and until the hand-off runs, so a page with nothing
 * focusable does not leave it as the one thing the bar's Down can reach. A hand-off that finds nothing sends focus up to the bar.
 *
 * @need get focus back onto a page once the page or grid that covered it has closed
 * @group tv
 * @replaces a hand-built focus sink and hand-off on a shell's page
 */
@Composable
fun TvHandBackHost(
    entry: FocusRequester,
    active: Boolean,
    modifier: Modifier = Modifier,
    covered: Boolean = false,
    sinkOnlyWhileCovered: Boolean = false,
    content: @Composable () -> Unit,
) {
    val focusManager = LocalFocusManager.current
    var hostHasFocus by remember { mutableStateOf(false) }
    var contentHasFocus by remember { mutableStateOf(false) }
    var handBackOwed by remember { mutableStateOf(false) }
    LaunchedEffect(covered) { if (covered) handBackOwed = true }
    LaunchedEffect(contentHasFocus) { if (contentHasFocus) handBackOwed = false }
    val sinkWanted = active && !contentHasFocus && (!sinkOnlyWhileCovered || handBackOwed)
    Box(modifier = modifier.fillMaxSize().onFocusChanged { hostHasFocus = it.hasFocus }.focusGroup()) {
        Box(
            modifier =
                Modifier
                    .fillMaxSize()
                    .onFocusChanged { contentHasFocus = it.hasFocus }
                    .focusRequester(entry)
                    .focusGroup(),
        ) { content() }
        if (sinkWanted) TvFocusSink()
    }
    val sinkHoldsFocus = active && hostHasFocus && !contentHasFocus
    LaunchedEffect(sinkHoldsFocus) {
        if (sinkHoldsFocus) {
            val entered = entry.tryRequestFocus()
            handBackOwed = false
            if (!entered && sinkOnlyWhileCovered) focusManager.moveFocus(FocusDirection.Up)
        }
    }
}

/**
 * A page with a see-all [overlay] over it: while the overlay is up the page takes no focus, so the remote cannot reach a card the overlay
 * covers, and the overlay is its own focus group.
 *
 * @need draw a see-all page over a page and keep the remote off the cards it covers
 * @group tv
 * @replaces a hand-built overlay host that turns the page's focus off
 */
@Composable
fun TvPageWithOverlay(
    overlay: (@Composable BoxScope.() -> Unit)?,
    modifier: Modifier = Modifier,
    page: @Composable () -> Unit,
) {
    Box(modifier = modifier.fillMaxSize()) {
        // `canFocus` is read only as far as the next focus target, so a page with a focus group of its own (an entry group on a card row)
        // keeps its children focusable. The group around the page refuses entry from the overlay, whichever way the D-pad moves.
        val pageModifier = if (overlay == null) {
            Modifier
        } else {
            Modifier
                .focusProperties {
                    canFocus = false
                    onEnter = { cancelFocusChange() }
                }.focusGroup()
        }
        // The overlay is composed first, and drawn over the page by its z-index: a request into this host (the hand-back after a layer closes)
        // meets the overlay's group before the page's, which refuses entry, rather than being cancelled by it.
        overlay?.let { Box(modifier = Modifier.fillMaxSize().zIndex(1f).focusGroup(), content = it) }
        Box(modifier = Modifier.fillMaxSize().then(pageModifier)) { page() }
    }
}

/**
 * Puts focus back on the page, or on the overlay over it, once a layer has closed: a title's page ([topLayerUp]) or a see-all page ([overlayUp]).
 * The bar is composed before the page, so focus a closing layer parks lands on the bar, and the page, entered through [contentRequester],
 * lands the card that opened the layer by its own memory. Asked after the layer has left the composition, so the request is not made into a
 * layer still there. When the parked focus has already landed in the page ([pageHasFocus]), as it does when nothing focusable sits at the
 * bar's start (the avatar at the end), the page's own entry routing has already placed it, and a request into a group that holds focus would
 * skip that routing and re-enter by geometry, on the first row, so none is made.
 *
 * @need return focus to the page once a title page or see-all page above it has closed
 * @group tv
 * @replaces a hand-built hand-off effect keyed on a layer closing
 */
@Composable
fun TvPageTakesFocusBack(
    topLayerUp: Boolean,
    overlayUp: Boolean,
    contentRequester: FocusRequester,
    pageHasFocus: () -> Boolean = { false },
) {
    var topWasUp by remember { mutableStateOf(topLayerUp) }
    var overlayWasUp by remember { mutableStateOf(overlayUp) }
    LaunchedEffect(topLayerUp, overlayUp) {
        val closed = (topWasUp && !topLayerUp) || (overlayWasUp && !overlayUp)
        if (closed && !pageHasFocus()) contentRequester.tryRequestFocus()
        topWasUp = topLayerUp
        overlayWasUp = overlayUp
    }
}
