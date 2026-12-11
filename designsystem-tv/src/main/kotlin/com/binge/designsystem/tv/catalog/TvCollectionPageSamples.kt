@file:SelfDescribing
@file:CatalogGroup("Page templates")

package com.binge.designsystem.tv.catalog

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import com.binge.designsystem.ErrorKind
import com.binge.designsystem.catalog.CatalogGroup
import com.binge.designsystem.catalog.SelfDescribing
import com.binge.designsystem.tv.component.TvButton
import com.binge.designsystem.tv.component.TvFailure
import com.binge.designsystem.tv.focus.rememberTvOverlayCloser
import com.binge.designsystem.tv.nav.LocalTvHostedAsOverlay
import com.binge.designsystem.tv.template.TvCollectionDetail
import com.binge.designsystem.tv.template.TvCollectionPage
import com.binge.designsystem.tv.template.TvCollectionPageState

private const val PARTS_KEY = "parts"
private const val PART_COUNT = 4

private val FullCollection = TvCollectionDetail(
    name = "A Sample Collection",
    backdropUrl = null,
    posterUrl = null,
    overview = "A sample overview, long enough to run past the three lines the band keeps for it, so it is clamped with an " +
        "ellipsis and OK opens the whole of it in the reader. It goes on to say how the titles in the collection are " +
        "connected, so that the reader has something to scroll.",
    partsHeading = "In this collection",
    parts = List(PART_COUNT) { sampleCredit("part", it) },
)

/** The page with every optional field absent: no backdrop, no poster, no overview and no heading over the row. */
private val BareCollection = TvCollectionDetail(
    name = "A Sample Collection With Nothing Else Known",
    parts = List(PART_COUNT) { sampleCredit("part", it) },
)

private val WorstCaseCollection = FullCollection.copy(
    name = "A Sample Collection With A Name Long Enough To Wrap Onto A Second Line",
    partsHeading = "In this collection, with a heading that is long enough to need its whole line",
)

@Composable
private fun CollectionSample(
    state: TvCollectionPageState,
    initialFocusedRowKey: String? = null,
    initiallyReading: Boolean = false,
) {
    OverlayPageHost { closer ->
        TvCollectionPage(
            state = state,
            closer = closer,
            onPartClick = { _, _ -> },
            extras = { null },
            onNeedExtras = {},
            initialFocusedRowKey = initialFocusedRowKey,
            initiallyReading = initiallyReading,
        )
    }
}

private fun ready(collection: TvCollectionDetail) =
    TvCollectionPageState.Ready(collection, noPartsMessage = "No titles are listed in this collection yet.")

/** A collection's page at rest: the poster, name and clamped overview, with the titles in release order under the band. */
@Composable
fun TvCollectionPageSample() {
    CollectionSample(ready(FullCollection))
}

/** The row focused: it opens into its slot and is pulled up to the page's fixed rest, the band scrolled away above it. */
@Composable
fun TvCollectionPageRowFocusedSample() {
    CollectionSample(ready(FullCollection), initialFocusedRowKey = PARTS_KEY)
}

/** The overview open whole in the reader, over the page. */
@Composable
fun TvCollectionPageReaderSample() {
    CollectionSample(ready(FullCollection), initiallyReading = true)
}

/** A collection with no backdrop, poster, overview or row heading: the band keeps its shape and the first focus stop is the row. */
@Composable
fun TvCollectionPageBareSample() {
    CollectionSample(ready(BareCollection))
}

/** A collection of one title: the row holds one poster and ←/→ have nowhere to go. */
@Composable
fun TvCollectionPageOfOneSample() {
    CollectionSample(ready(FullCollection.copy(parts = FullCollection.parts.take(1))))
}

/** A collection with no titles: the message stands where the row would, and the overview is the only focus stop. */
@Composable
fun TvCollectionPageNoPartsSample() {
    CollectionSample(ready(FullCollection.copy(parts = emptyList())))
}

/** The name, overview and row heading at their longest, every part present, for a frame at a large font. */
@Composable
fun TvCollectionPageWorstCaseSample() {
    CollectionSample(ready(WorstCaseCollection))
}

/** A collection's page while it loads: the band and two rows as placeholders. */
@Composable
fun TvCollectionPageLoadingSample() {
    CollectionSample(TvCollectionPageState.Loading)
}

/** A collection's page that failed to load, in place of the page, with Try again focused. */
@Composable
fun TvCollectionPageFailedSample() {
    var tries by remember { mutableStateOf(0) }
    CollectionSample(TvCollectionPageState.Failed(TvFailure(ErrorKind.Network), onRetry = { tries++ }))
}

/**
 * The real collection page over a button: OK on the button opens it, and Back closes it and returns focus to the button, through the
 * closer's `restoreTo`.
 */
@Composable
fun TvCollectionPageDemo() {
    var open by remember { mutableStateOf(false) }
    val opener = remember { FocusRequester() }
    val closer = rememberTvOverlayCloser(restoreTo = opener) { open = false }
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        TvButton(label = "Open collection", onClick = { open = true }, modifier = Modifier.focusRequester(opener))
    }
    if (open) {
        CompositionLocalProvider(LocalTvHostedAsOverlay provides true) {
            TvCollectionPage(
                state = ready(FullCollection),
                closer = closer,
                onPartClick = { _, _ -> },
                extras = { null },
                onNeedExtras = {},
            )
        }
    }
}
