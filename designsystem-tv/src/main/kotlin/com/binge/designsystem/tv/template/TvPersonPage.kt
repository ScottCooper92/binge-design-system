package com.binge.designsystem.tv.template

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Modifier
import com.binge.designsystem.tv.component.TvCastCardAvatar
import com.binge.designsystem.tv.component.TvFailure
import com.binge.designsystem.tv.component.TvImageKind
import com.binge.designsystem.tv.focus.TvOverlayCloser

/**
 * A person as the page draws them, every word already in the user's language.
 *
 * @property portraitUrl their photo; null draws the person glyph in the same frame, so the band does not change.
 * @property knownFor the line over the name, such as the department they are known for; null draws none.
 * @property biography the text under the name, clamped to a few lines with the whole in a reader behind OK; null or blank leaves the
 *   band without it, and the page's first focus stop is the first row.
 */
@Immutable
data class TvPersonProfile(
    val name: String,
    val portraitUrl: String? = null,
    val knownFor: String? = null,
    val biography: String? = null,
)

/** The three states of a person's page. */
sealed interface TvPersonPageState {
    /** The person is on its way: the band and two rows as placeholders. */
    data object Loading : TvPersonPageState

    /**
     * The person could not be read: the failure in place of the page, with Try again as its focus stop when [onRetry] is set. A
     * failure the app cannot retry has no button, because a dead button is worse than none on a remote.
     */
    @Immutable
    class Failed(
        val failure: TvFailure,
        val onRetry: (() -> Unit)?,
    ) : TvPersonPageState

    /**
     * The person, and their [credits] as rows of titles: movies, series, or whichever split the app makes, each row's items in the
     * order the app wants them. A row with no titles is not drawn; one with a failure draws it with a retry; one that is loading holds
     * its place. With no row to draw, [noCreditsMessage] stands where they would.
     */
    @Immutable
    class Ready(
        val profile: TvPersonProfile,
        val credits: List<TvHubRow<TvHubItem>>,
        val noCreditsMessage: String,
    ) : TvPersonPageState
}

/**
 * A person's page: a header with their portrait, name, known-for line and biography, then rows of their credits as posters that
 * open under focus. The app supplies the data, already worded; nothing here loads anything.
 *
 * Host it as a full-screen overlay and hand it the [closer] built with the `restoreTo` of the card that opened it: Back closes the
 * page through it, so focus returns to that card. Back with the biography open closes the biography first. First focus is the
 * biography (OK opens it whole), or the first row when there is no biography, so a missing portrait or biography changes no
 * geometry and leaves the rows where they were.
 *
 * @need show a person with their photo, biography and credits as rows of titles on a tv screen
 * @group tv
 * @replaces a hand-built tv person page with its own header, rows and Back focus return
 * @sample TvPersonPageSample
 *
 * @param closer closes the overlay the page is in; Back calls it, and the page reports its disposal to it.
 * @param onCreditClick a credit was opened: its row's key, its position in the row and the item.
 * @param extras a title's logo and certification by [TvHubItem.key], or null while the app has none.
 * @param onNeedExtras a title's extras are wanted and [extras] has none; load them and put them where [extras] reads. Not called again once it has them.
 * @param onRowVisible a row took focus, by its key.
 * @param onVisitEnded how far down the page the visit got, as the index of the deepest part focus reached (the header is 0), once as
 *   the page leaves; null when focus never reached any.
 */
@Composable
fun TvPersonPage(
    state: TvPersonPageState,
    closer: TvOverlayCloser,
    onCreditClick: (rowKey: String, index: Int, item: TvHubItem) -> Unit,
    extras: (key: String) -> TvTitleExtras?,
    onNeedExtras: (key: String) -> Unit,
    modifier: Modifier = Modifier,
    hosting: TvPageHosting = currentTvPageHosting(),
    onRowVisible: (key: String) -> Unit = {},
    onVisitEnded: (deepestIndex: Int?) -> Unit = {},
    loadingDescription: String? = null,
    initialFocusedRowKey: String? = null,
    initiallyReading: Boolean = false,
) {
    TvPersonPageOf(
        state = state,
        closer = closer,
        onCreditClick = onCreditClick,
        extras = rememberTvExtrasSource(extras, onNeedExtras),
        modifier = modifier,
        hosting = hosting,
        onRowVisible = onRowVisible,
        onVisitEnded = onVisitEnded,
        loadingDescription = loadingDescription,
        initialFocusedRowKey = initialFocusedRowKey,
        initiallyReading = initiallyReading,
    )
}

/**
 * A person's page: a header with their portrait, name, known-for line and biography, then rows of their credits as posters that
 * open under focus. The app supplies the data, already worded; nothing here loads anything.
 *
 * Host it as a full-screen overlay and hand it the [closer] built with the `restoreTo` of the card that opened it: Back closes the
 * page through it, so focus returns to that card. Back with the biography open closes the biography first. First focus is the
 * biography (OK opens it whole), or the first row when there is no biography, so a missing portrait or biography changes no
 * geometry and leaves the rows where they were.
 *
 * @need show a person with their photo, biography and credits as rows of titles on a tv screen
 * @group tv
 * @replaces a hand-built tv person page with its own header, rows and Back focus return
 * @sample TvPersonPageSample
 *
 * @param closer closes the overlay the page is in; Back calls it, and the page reports its disposal to it.
 * @param onCreditClick a credit was opened: its row's key, its position in the row and the item.
 * @param titleExtras loads a credit's logo and certification once it is open; null until they arrive.
 * @param onRowVisible a row took focus, by its key.
 * @param onVisitEnded how far down the page the visit got, as the index of the deepest part focus reached (the header is 0), once as
 *   the page leaves; null when focus never reached any.
 */
@Composable
@Deprecated(
    "The page caches what the loader returns; keep extras in your own state and pass extras and onNeedExtras instead.",
    ReplaceWith(
        "TvPersonPage(state, closer, onCreditClick, extras, onNeedExtras, modifier, " +
            "hosting, onRowVisible, onVisitEnded, loadingDescription, initialFocusedRowKey, initiallyReading)",
    ),
)
fun TvPersonPage(
    state: TvPersonPageState,
    closer: TvOverlayCloser,
    onCreditClick: (rowKey: String, index: Int, item: TvHubItem) -> Unit,
    modifier: Modifier = Modifier,
    hosting: TvPageHosting = currentTvPageHosting(),
    titleExtras: suspend (TvHubItem) -> TvTitleExtras? = { null },
    onRowVisible: (key: String) -> Unit = {},
    onVisitEnded: (deepestIndex: Int?) -> Unit = {},
    loadingDescription: String? = null,
    initialFocusedRowKey: String? = null,
    initiallyReading: Boolean = false,
) {
    TvPersonPageOf(
        state = state,
        closer = closer,
        onCreditClick = onCreditClick,
        modifier = modifier,
        hosting = hosting,
        extras = rememberTvLoaderExtrasSource(titleExtras),
        onRowVisible = onRowVisible,
        onVisitEnded = onVisitEnded,
        loadingDescription = loadingDescription,
        initialFocusedRowKey = initialFocusedRowKey,
        initiallyReading = initiallyReading,
    )
}

@Composable
private fun TvPersonPageOf(
    state: TvPersonPageState,
    closer: TvOverlayCloser,
    onCreditClick: (rowKey: String, index: Int, item: TvHubItem) -> Unit,
    modifier: Modifier = Modifier,
    hosting: TvPageHosting = currentTvPageHosting(),
    extras: TvExtrasSource,
    onRowVisible: (key: String) -> Unit = {},
    onVisitEnded: (deepestIndex: Int?) -> Unit = {},
    loadingDescription: String? = null,
    initialFocusedRowKey: String? = null,
    initiallyReading: Boolean = false,
) {
    when (state) {
        TvPersonPageState.Loading -> TvLoadingPage(loadingDescription, closer, modifier)
        is TvPersonPageState.Failed -> TvFailedPage(state.failure, state.onRetry, closer, modifier, hosting)
        is TvPersonPageState.Ready -> {
            val profile = state.profile
            TvHeaderRowsPage(
                header = TvHeaderRowsHeader(
                    title = profile.name,
                    overline = profile.knownFor,
                    summary = profile.biography,
                    artwork = {},
                    poster = { TvCastCardAvatar(profile.portraitUrl) },
                    readerPosterUrl = profile.portraitUrl,
                    readerBackdropUrl = null,
                    readerStillKind = TvImageKind.Person,
                ),
                rows = state.credits,
                noRowsMessage = state.noCreditsMessage,
                closer = closer,
                onRowItemClick = onCreditClick,
                modifier = modifier,
                hosting = hosting,
                extras = extras,
                onRowVisible = onRowVisible,
                onVisitEnded = onVisitEnded,
                initialFocusedRowKey = initialFocusedRowKey,
                initiallyReading = initiallyReading,
            )
        }
    }
}
