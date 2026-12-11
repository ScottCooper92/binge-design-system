package com.binge.designsystem.tv.template

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import coil3.compose.AsyncImage
import com.binge.designsystem.tv.component.TvFailure
import com.binge.designsystem.tv.component.TvImageKind
import com.binge.designsystem.tv.component.TvImagePlaceholder
import com.binge.designsystem.tv.focus.TvOverlayCloser

/**
 * A collection as the page draws it, every word already in the user's language.
 *
 * @property backdropUrl the backdrop behind the band's end; null leaves the band plain.
 * @property posterUrl the collection's poster at the band's start; null draws the placeholder in the same frame.
 * @property overview the text under the name, clamped to a few lines with the whole in a reader behind OK; null or blank leaves the
 *   band without it, and the page's first focus stop is the row.
 * @property partsHeading the row's heading, such as "In this collection"; blank draws none.
 * @property parts the collection's titles, in release order: the page shows them as given, so the app sorts them.
 */
@Immutable
data class TvCollectionDetail(
    val name: String,
    val backdropUrl: String? = null,
    val posterUrl: String? = null,
    val overview: String? = null,
    val partsHeading: String = "",
    val parts: List<TvHubItem> = emptyList(),
)

/** The three states of a collection's page. */
sealed interface TvCollectionPageState {
    /** The collection is on its way: the band and two rows as placeholders. */
    data object Loading : TvCollectionPageState

    /**
     * The collection could not be read: the failure in place of the page, with Try again as its focus stop when [onRetry] is set. A
     * failure the app cannot retry has no button, because a dead button is worse than none on a remote.
     */
    @Immutable
    class Failed(
        val failure: TvFailure,
        val onRetry: (() -> Unit)?,
    ) : TvCollectionPageState

    /** The collection. With no parts, [noPartsMessage] stands where the row would. */
    @Immutable
    class Ready(
        val collection: TvCollectionDetail,
        val noPartsMessage: String,
    ) : TvCollectionPageState
}

private const val PARTS_KEY = "parts"

/**
 * A collection's page: a backdrop header with its name and overview, then its titles as one row of posters that open under focus,
 * in the order the app gives them (release order). A collection of one is one poster. The app supplies the data, already worded;
 * nothing here loads anything.
 *
 * Host it as a full-screen overlay and hand it the [closer] built with the `restoreTo` of the card that opened it: Back closes the
 * page through it, so focus returns to that card. Back with the overview open closes the overview first. First focus is the
 * overview (OK opens it whole), or the row when there is no overview.
 *
 * @need show a collection with its backdrop, overview and titles in release order on a tv screen
 * @group tv
 * @replaces a hand-built tv collection page with its own header, row and Back focus return
 * @sample TvCollectionPageSample
 *
 * @param closer closes the overlay the page is in; Back calls it, and the page reports its disposal to it.
 * @param onPartClick a title was opened: its position in the row and the item.
 * @param extras a title's logo and certification by [TvHubItem.key], or null while the app has none.
 * @param onNeedExtras a title's extras are wanted and [extras] has none; load them and put them where [extras] reads. Not called again once it has them.
 * @param onVisitEnded how far down the page the visit got, as the index of the deepest part focus reached (the header is 0, the row
 *   1), once as the page leaves; null when focus never reached any.
 */
@Composable
fun TvCollectionPage(
    state: TvCollectionPageState,
    closer: TvOverlayCloser,
    onPartClick: (index: Int, item: TvHubItem) -> Unit,
    extras: (key: String) -> TvTitleExtras?,
    onNeedExtras: (key: String) -> Unit,
    modifier: Modifier = Modifier,
    hosting: TvPageHosting = currentTvPageHosting(),
    onVisitEnded: (deepestIndex: Int?) -> Unit = {},
    loadingDescription: String? = null,
    initialFocusedRowKey: String? = null,
    initiallyReading: Boolean = false,
) {
    TvCollectionPageOf(
        state = state,
        closer = closer,
        onPartClick = onPartClick,
        extras = rememberTvExtrasSource(extras, onNeedExtras),
        modifier = modifier,
        hosting = hosting,
        onVisitEnded = onVisitEnded,
        loadingDescription = loadingDescription,
        initialFocusedRowKey = initialFocusedRowKey,
        initiallyReading = initiallyReading,
    )
}

/**
 * A collection's page: a backdrop header with its name and overview, then its titles as one row of posters that open under focus,
 * in the order the app gives them (release order). A collection of one is one poster. The app supplies the data, already worded;
 * nothing here loads anything.
 *
 * Host it as a full-screen overlay and hand it the [closer] built with the `restoreTo` of the card that opened it: Back closes the
 * page through it, so focus returns to that card. Back with the overview open closes the overview first. First focus is the
 * overview (OK opens it whole), or the row when there is no overview.
 *
 * @need show a collection with its backdrop, overview and titles in release order on a tv screen
 * @group tv
 * @replaces a hand-built tv collection page with its own header, row and Back focus return
 * @sample TvCollectionPageSample
 *
 * @param closer closes the overlay the page is in; Back calls it, and the page reports its disposal to it.
 * @param onPartClick a title was opened: its position in the row and the item.
 * @param titleExtras loads a title's logo and certification once it is open; null until they arrive.
 * @param onVisitEnded how far down the page the visit got, as the index of the deepest part focus reached (the header is 0, the row
 *   1), once as the page leaves; null when focus never reached any.
 */
@Composable
@Deprecated(
    "The page caches what the loader returns; keep extras in your own state and pass extras and onNeedExtras instead.",
    ReplaceWith(
        "TvCollectionPage(state, closer, onPartClick, extras, onNeedExtras, " +
            "modifier, hosting, onVisitEnded, loadingDescription, initialFocusedRowKey, initiallyReading)",
    ),
)
fun TvCollectionPage(
    state: TvCollectionPageState,
    closer: TvOverlayCloser,
    onPartClick: (index: Int, item: TvHubItem) -> Unit,
    modifier: Modifier = Modifier,
    hosting: TvPageHosting = currentTvPageHosting(),
    titleExtras: suspend (TvHubItem) -> TvTitleExtras? = { null },
    onVisitEnded: (deepestIndex: Int?) -> Unit = {},
    loadingDescription: String? = null,
    initialFocusedRowKey: String? = null,
    initiallyReading: Boolean = false,
) {
    TvCollectionPageOf(
        state = state,
        closer = closer,
        onPartClick = onPartClick,
        modifier = modifier,
        hosting = hosting,
        extras = rememberTvLoaderExtrasSource(titleExtras),
        onVisitEnded = onVisitEnded,
        loadingDescription = loadingDescription,
        initialFocusedRowKey = initialFocusedRowKey,
        initiallyReading = initiallyReading,
    )
}

@Composable
private fun TvCollectionPageOf(
    state: TvCollectionPageState,
    closer: TvOverlayCloser,
    onPartClick: (index: Int, item: TvHubItem) -> Unit,
    modifier: Modifier = Modifier,
    hosting: TvPageHosting = currentTvPageHosting(),
    extras: TvExtrasSource,
    onVisitEnded: (deepestIndex: Int?) -> Unit = {},
    loadingDescription: String? = null,
    initialFocusedRowKey: String? = null,
    initiallyReading: Boolean = false,
) {
    when (state) {
        TvCollectionPageState.Loading -> TvLoadingPage(loadingDescription, closer, modifier)
        is TvCollectionPageState.Failed -> TvFailedPage(state.failure, state.onRetry, closer, modifier, hosting)
        is TvCollectionPageState.Ready -> {
            val collection = state.collection
            TvHeaderRowsPage(
                header = TvHeaderRowsHeader(
                    title = collection.name,
                    overline = null,
                    summary = collection.overview,
                    artwork = {
                        collection.backdropUrl?.let {
                            AsyncImage(
                                model = it,
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize(),
                            )
                        }
                    },
                    poster = {
                        if (collection.posterUrl == null) {
                            TvImagePlaceholder(kind = TvImageKind.Movie, title = null)
                        } else {
                            AsyncImage(
                                model = collection.posterUrl,
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize(),
                            )
                        }
                    },
                    readerPosterUrl = collection.posterUrl,
                    readerBackdropUrl = collection.backdropUrl,
                    readerStillKind = TvImageKind.Movie,
                ),
                rows = listOf(TvHubRow(key = PARTS_KEY, title = collection.partsHeading, items = collection.parts, loops = false)),
                noRowsMessage = state.noPartsMessage,
                closer = closer,
                onRowItemClick = { _, index, item -> onPartClick(index, item) },
                modifier = modifier,
                hosting = hosting,
                extras = extras,
                onVisitEnded = onVisitEnded,
                initialFocusedRowKey = initialFocusedRowKey,
                initiallyReading = initiallyReading,
            )
        }
    }
}
