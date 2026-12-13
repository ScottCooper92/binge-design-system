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
import com.binge.designsystem.tv.focus.TvOverlayCloser
import com.binge.designsystem.tv.focus.rememberTvOverlayCloser
import com.binge.designsystem.tv.nav.LocalTvHostedAsOverlay
import com.binge.designsystem.tv.template.TvDetailRowsSkeleton
import com.binge.designsystem.tv.template.TvHubItem
import com.binge.designsystem.tv.template.TvHubRow
import com.binge.designsystem.tv.template.TvPersonPage
import com.binge.designsystem.tv.template.TvPersonPageState
import com.binge.designsystem.tv.template.TvPersonProfile

private const val MOVIES_KEY = "movies"
private const val SERIES_KEY = "series"
private const val MOVIE_COUNT = 9
private const val SERIES_COUNT = 5
private const val SEE_ALL_COUNT = 2

internal fun sampleCredit(prefix: String, index: Int) =
    TvHubItem(
        key = "$prefix$index",
        title = "A credit that is a sample title $index",
        posterUrl = null,
        rating = 7.4f,
        genres = listOf("Drama", "Thriller"),
        year = "20${10 + index}",
        overview = "A sample synopsis for a credit, long enough to show how the open row's details clamp it to the lines they have.",
    )

private val SampleCredits = listOf(
    TvHubRow(key = MOVIES_KEY, title = "Movies", items = List(MOVIE_COUNT) { sampleCredit("movie", it) }),
    TvHubRow(key = SERIES_KEY, title = "Series", items = List(SERIES_COUNT) { sampleCredit("series", it) }),
)

/** The page with every optional field present. */
private val FullProfile = TvPersonProfile(
    name = "A Sample Person",
    portraitUrl = null,
    knownFor = "Acting",
    biography = "A sample biography, long enough to run past the three lines the band keeps for it, so it is clamped with an " +
        "ellipsis and OK opens the whole of it in the reader. It goes on to say a little more about where the sample person " +
        "was born, what they did first and what they are known for now, so that the reader has something to scroll.",
)

/** The page with every optional field absent: no photo, no known-for line and no biography. */
private val BareProfile = TvPersonProfile(name = "A Sample Person With Nothing Else Known")

/** The longest words each field is expected to take, for the frames at a large font. */
private val WorstCaseProfile = TvPersonProfile(
    name = "A Sample Person With A Name Long Enough To Wrap Onto A Second Line",
    portraitUrl = null,
    knownFor = "Acting, directing, producing and writing across a long career",
    biography = FullProfile.biography,
)

@Composable
internal fun OverlayPageHost(content: @Composable (closer: TvOverlayCloser) -> Unit) {
    val closer = rememberTvOverlayCloser(restoreTo = null) {}
    CompositionLocalProvider(LocalTvHostedAsOverlay provides true) { content(closer) }
}

@Composable
private fun PersonSample(
    state: TvPersonPageState,
    initialFocusedRowKey: String? = null,
    initiallyReading: Boolean = false,
) {
    OverlayPageHost { closer ->
        TvPersonPage(
            state = state,
            closer = closer,
            onCreditClick = { _, _, _ -> },
            extras = { null },
            onNeedExtras = {},
            initialFocusedRowKey = initialFocusedRowKey,
            initiallyReading = initiallyReading,
        )
    }
}

private fun ready(profile: TvPersonProfile, credits: List<TvHubRow<TvHubItem>> = SampleCredits) =
    TvPersonPageState.Ready(profile, credits, noCreditsMessage = "No credits are listed for this person yet.")

/** A person's page at rest: the portrait, name, known-for line and clamped biography, with the credit rows under the band. */
@Composable
fun TvPersonPageSample() {
    PersonSample(ready(FullProfile))
}

/** A credits row focused: it opens into its slot and is pulled up to the page's fixed rest, the band scrolled away above it. */
@Composable
fun TvPersonPageRowFocusedSample() {
    PersonSample(ready(FullProfile), initialFocusedRowKey = MOVIES_KEY)
}

/** A short credits row that ends in its See-all card, one step right of the last title, in view in the open row. */
@Composable
fun TvPersonPageSeeAllSample() {
    val movies = TvHubRow(
        key = MOVIES_KEY,
        title = "Movies",
        items = List(SEE_ALL_COUNT) { sampleCredit("movie", it) },
        onSeeAll = {},
        seeAllLabel = "See all",
    )
    PersonSample(ready(FullProfile, listOf(movies, SampleCredits[1])), initialFocusedRowKey = MOVIES_KEY)
}

/** The biography open whole in the reader, over the page. */
@Composable
fun TvPersonPageReaderSample() {
    PersonSample(ready(FullProfile), initiallyReading = true)
}

/** A person with no photo, no known-for line and no biography: the band keeps its shape and the first focus stop is the first row. */
@Composable
fun TvPersonPageBareSample() {
    PersonSample(ready(BareProfile))
}

/** A person with no credits: the message stands where the rows would, and the biography is the only focus stop. */
@Composable
fun TvPersonPageNoCreditsSample() {
    PersonSample(ready(FullProfile, credits = emptyList()))
}

/** The name, known-for line and biography at their longest, every part present, for a frame at a large font. */
@Composable
fun TvPersonPageWorstCaseSample() {
    PersonSample(ready(WorstCaseProfile))
}

/** A person's page while it loads: the band and two rows as placeholders. */
@Composable
fun TvPersonPageLoadingSample() {
    PersonSample(TvPersonPageState.Loading)
}

/** A person's page that failed to load, in place of the page, with Try again focused. */
@Composable
fun TvPersonPageFailedSample() {
    var tries by remember { mutableStateOf(0) }
    PersonSample(
        TvPersonPageState.Failed(TvFailure(ErrorKind.Network), onRetry = { tries++ }),
    )
}

/** The loading state both the person's and the collection's page share: a band of plates over two rows of placeholder posters. */
@Composable
fun TvDetailRowsSkeletonSample() {
    CompositionLocalProvider(LocalTvHostedAsOverlay provides true) { TvDetailRowsSkeleton() }
}

/**
 * The real person page over a button: OK on the button opens it, and Back closes it and returns focus to the button, through the
 * closer's `restoreTo`.
 */
@Composable
fun TvPersonPageDemo() {
    var open by remember { mutableStateOf(false) }
    val opener = remember { FocusRequester() }
    val closer = rememberTvOverlayCloser(restoreTo = opener) { open = false }
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        TvButton(label = "Open person", onClick = { open = true }, modifier = Modifier.focusRequester(opener))
    }
    if (open) {
        CompositionLocalProvider(LocalTvHostedAsOverlay provides true) {
            TvPersonPage(state = ready(FullProfile), closer = closer, onCreditClick = { _, _, _ -> }, extras = { null }, onNeedExtras = {})
        }
    }
}
