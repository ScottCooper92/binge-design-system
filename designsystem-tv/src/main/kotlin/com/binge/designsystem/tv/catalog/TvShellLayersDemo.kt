@file:SelfDescribing

package com.binge.designsystem.tv.catalog

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import com.binge.designsystem.catalog.SelfDescribing
import com.binge.designsystem.tv.component.TvButton
import com.binge.designsystem.tv.focus.rememberTvOverlayCloser
import com.binge.designsystem.tv.focus.tryRequestFocus
import com.binge.designsystem.tv.nav.TvHandBackHost
import com.binge.designsystem.tv.nav.TvNavItem
import com.binge.designsystem.tv.nav.TvPageTakesFocusBack
import com.binge.designsystem.tv.nav.TvShellSheet
import com.binge.designsystem.tv.nav.TvShellTopLayer
import com.binge.designsystem.tv.nav.TvTopBarScaffold
import com.binge.designsystem.tv.nav.TvTopBarSlots

private const val HOME = "home"
private const val SETTINGS = "settings"

private val LayerSlots = TvTopBarSlots(
    header = TvNavItem(key = "account", label = "Account", icon = Icons.Filled.Person, displayName = "Scott Cooper"),
    items = listOf(TvNavItem(key = HOME, label = "Home", icon = Icons.Filled.Movie)),
    footer = TvNavItem(key = SETTINGS, label = "Settings", icon = Icons.Filled.Settings),
)

/**
 * A top-bar shell with the two layers a real app draws over it. "Open title page" opens a page over the bar and the Settings gear opens a
 * sheet over it; Back or Close shuts either, and focus returns to the button that opened the page. Try Back from the page, then press
 * every arrow on it: none reaches the bar beneath. "Open account page" stands in for a page the avatar's menu opens: closing it
 * moves `accountReturnEpoch`, and focus returns to the avatar.
 */
@Composable
fun TvShellLayersDemo() {
    var pageOpen by remember { mutableStateOf(false) }
    var sheetOpen by remember { mutableStateOf(false) }
    var gearReturn by remember { mutableIntStateOf(0) }
    var accountPageOpen by remember { mutableStateOf(false) }
    var accountReturn by remember { mutableIntStateOf(0) }
    val content = remember { FocusRequester() }
    val handBackEntry = remember { FocusRequester() }
    val pageCloser = rememberTvOverlayCloser(restoreTo = null, onClose = { pageOpen = false })
    val sheetCloser =
        rememberTvOverlayCloser(
            restoreTo = null,
            onClose = {
                gearReturn++
                sheetOpen = false
            },
        )
    val accountCloser =
        rememberTvOverlayCloser(
            restoreTo = null,
            onClose = {
                accountReturn++
                accountPageOpen = false
            },
        )
    TvPageTakesFocusBack(topLayerUp = pageOpen || accountPageOpen, overlayUp = false, contentRequester = content)
    Box(Modifier.fillMaxSize()) {
        TvTopBarScaffold(
            slots = LayerSlots,
            selectedKey = HOME,
            homeKey = HOME,
            onSelect = { if (it == SETTINGS) sheetOpen = true },
            contentDepth = 0,
            onGoHome = {},
            overlayOpen = pageOpen || sheetOpen || accountPageOpen,
            contentFocusRequester = content,
            gearReturnEpoch = gearReturn,
            accountReturnEpoch = accountReturn,
        ) {
            TvHandBackHost(
                entry = handBackEntry,
                active = !sheetOpen,
                covered = pageOpen || accountPageOpen,
                sinkOnlyWhileCovered = true,
            ) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        TvButton(label = "Open title page", onClick = { pageOpen = true })
                        TvButton(label = "Open account page", onClick = { accountPageOpen = true })
                    }
                }
            }
        }
        if (pageOpen) {
            TvShellTopLayer(pageCloser) { closer ->
                BackHandler(onBack = closer::close)
                val arrival = remember { FocusRequester() }
                LaunchedEffect(Unit) { arrival.tryRequestFocus() }
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    TvButton(label = "Close", onClick = closer::close, modifier = Modifier.focusRequester(arrival))
                }
            }
        }
        if (accountPageOpen) {
            TvShellTopLayer(accountCloser) { closer ->
                BackHandler(onBack = closer::close)
                val arrival = remember { FocusRequester() }
                LaunchedEffect(Unit) { arrival.tryRequestFocus() }
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    TvButton(label = "Close", onClick = closer::close, modifier = Modifier.focusRequester(arrival))
                }
            }
        }
        if (sheetOpen) {
            TvShellSheet(overlayOpen = pageOpen, closer = sheetCloser) {
                val arrival = remember { FocusRequester() }
                LaunchedEffect(Unit) { arrival.tryRequestFocus() }
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    TvButton(label = "Close", onClick = sheetCloser::close, modifier = Modifier.focusRequester(arrival))
                }
            }
        }
    }
}
