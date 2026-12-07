package com.binge.designsystem.tv.template

import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.junit4.ComposeContentTestRule
import androidx.compose.ui.unit.dp
import androidx.navigationevent.DirectNavigationEventInput
import androidx.navigationevent.NavigationEvent
import androidx.navigationevent.NavigationEventDispatcher
import androidx.navigationevent.NavigationEventDispatcherOwner
import androidx.navigationevent.OnBackCompletedFallback
import androidx.navigationevent.compose.LocalNavigationEventDispatcherOwner
import com.binge.designsystem.tv.focus.TvOverlayCloser
import com.binge.designsystem.tv.focus.rememberTvOverlayCloser
import com.binge.designsystem.tv.nav.LocalTvHostedAsOverlay
import com.binge.designsystem.tv.theme.BingeTvTheme

internal const val OPENER = "opener"

/**
 * A page hosted as the app hosts it: a full-screen overlay over the card that opened it, closed through a [TvOverlayCloser] whose
 * `restoreTo` is that card. Back goes through a navigation-event dispatcher, the one a `BackHandler` registers with here.
 */
internal class TvHeaderRowsPageHarness(
    private val rule: ComposeContentTestRule,
) {
    var open by mutableStateOf(true)
    var systemBacks = 0
        private set
    private val dispatcher = NavigationEventDispatcher(OnBackCompletedFallback { systemBacks++ })
    private val backInput = DirectNavigationEventInput().also { dispatcher.addInput(it) }

    fun setPage(page: @Composable (closer: TvOverlayCloser) -> Unit) {
        val owner = object : NavigationEventDispatcherOwner {
            override val navigationEventDispatcher: NavigationEventDispatcher = dispatcher
        }
        rule.setContent {
            CompositionLocalProvider(
                LocalNavigationEventDispatcherOwner provides owner,
                LocalTvHostedAsOverlay provides true,
            ) {
                BingeTvTheme(reduceMotion = true) {
                    val opener = remember { FocusRequester() }
                    val closer = rememberTvOverlayCloser(restoreTo = opener) { open = false }
                    Box(
                        Modifier
                            .size(40.dp)
                            .testTag(OPENER)
                            .focusRequester(opener)
                            .focusable(),
                    )
                    if (open) page(closer)
                }
            }
        }
        rule.waitForIdle()
    }

    fun pressBack() {
        rule.runOnUiThread {
            backInput.backStarted(NavigationEvent(touchX = 0f, touchY = 0f, progress = 0f, swipeEdge = NavigationEvent.EDGE_NONE))
            backInput.backCompleted()
        }
        rule.waitForIdle()
    }
}
