@file:SelfDescribing

package com.binge.designsystem.tv.catalog

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.res.dimensionResource
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.binge.designsystem.catalog.SelfDescribing
import com.binge.designsystem.tv.R
import com.binge.designsystem.tv.nav.tvContentGutterStart
import com.binge.designsystem.tv.template.TvDetailTab
import com.binge.designsystem.tv.template.TvTitleDetailPage
import com.binge.designsystem.tv.template.TvTopFadeSource

private const val SCROLLED_PX = 400
private const val LINES = 40

/**
 * A tab whose text scrolls under the tabs and reports it through `TvTopFadeSource`: scrolled down, the lines passing under the strip fade
 * out. At rest the same tab has no fade, so its first line is drawn whole.
 */
@Composable
fun TvTopFadeSourceSample() {
    val actionsFocus = remember { FocusRequester() }
    TvTitleDetailPage(
        title = DetailSampleTitle,
        tabs = listOf(TvDetailTab("scrolling", "Scrolling") { ScrollingTab() }),
        actionsFocus = actionsFocus,
        hasActions = false,
        initialExpanded = true,
        initialTabKey = "scrolling",
    ) {}
}

@Composable
private fun ScrollingTab() {
    val scroll = rememberScrollState(initial = SCROLLED_PX)
    TvTopFadeSource { scroll.value.toFloat() }
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(scroll)
            .padding(start = tvContentGutterStart(), end = dimensionResource(R.dimen.tv_overscan_horizontal)),
    ) {
        repeat(LINES) { index ->
            Text(
                text = "Line ${index + 1}: text that scrolls up under the tabs.",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.fillMaxWidth().padding(vertical = dimensionResource(R.dimen.tv_detail_page_meta_gap)),
            )
        }
    }
}
