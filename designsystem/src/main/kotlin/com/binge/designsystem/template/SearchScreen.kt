package com.binge.designsystem.template

import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import com.binge.designsystem.CenteredContent
import com.binge.designsystem.ErrorKind
import com.binge.designsystem.R
import com.binge.designsystem.collapsingTitle
import com.binge.designsystem.component.BingeConfirmDialog
import com.binge.designsystem.component.BingeFilterChipRow
import com.binge.designsystem.component.BingeSearchField
import com.binge.designsystem.component.BingeSearchFieldHeader
import com.binge.designsystem.component.FilterChipItem
import com.binge.designsystem.component.FilterChipRowSkeleton
import com.binge.designsystem.component.FilterPager
import com.binge.designsystem.component.MediaResult
import com.binge.designsystem.component.MediaResultRow
import com.binge.designsystem.component.MediaResultRowSkeleton
import com.binge.designsystem.component.OnTabReselect
import com.binge.designsystem.component.ScrollDepthEffect
import com.binge.designsystem.component.TrendingSearchChip
import com.binge.designsystem.component.WrappingRow
import com.binge.designsystem.component.rememberFilterPager
import com.binge.designsystem.component.rememberScrolledScrim
import com.binge.designsystem.layout.LayoutAnchors
import com.binge.designsystem.layout.layoutAnchorIf
import com.binge.designsystem.navOverlayPadding
import com.binge.designsystem.navOverlayStart
import com.binge.designsystem.nestedScrollConnection
import com.binge.designsystem.rememberCollapsingTitleState
import com.binge.designsystem.resolvedContentPadding
import com.binge.designsystem.searchResultColumns

/** The lazy key of the append footer. An app's own keys are text too, so it carries the reserved `binge:` prefix and cannot collide with them. */
private const val FOOTER_KEY = "binge:search-footer"
private const val RESULTS_FOOTER_KEY = "binge:search-results-footer"
private const val SECTION_HEADER_KEY_PREFIX = "binge:search-section-header:"
private const val SEARCH_PAGE_KEY_PREFIX = "binge:search-page:"

/** How many rows of plates the loading skeleton draws. */
const val SEARCH_SKELETON_ROWS: Int = 6

/** How many results from the end the list asks for the next page. */
const val SEARCH_LOAD_MORE_AHEAD: Int = 3

/** One type chip under the field. [key] is the app's identity for the type, text; [count] is optional, so an app with none passes none. */
@Immutable
class SearchTypeChip(
    val key: String,
    val label: String,
    val count: Int? = null,
)

/** The type chips under the field, and the [selectedKey] of the one chosen. `onType` hands a chip's key back, never its position. */
@Immutable
class SearchTypes(
    val chips: List<SearchTypeChip>,
    val selectedKey: String,
)

/** The plate a type with no results draws: its [title] (null says "Nothing here yet", not the shared title) and [message]. */
@Immutable
class SearchEmpty(
    val title: String?,
    val message: String,
)

/**
 * The key of the type chip whose page is being drawn, for the hooks that draw inside a page ([SearchScreen]'s `sectionHeader`, `resultsFooter` and
 * `noResultsExtras`), so an app can draw a different one for each type. Null while the screen has no type chips.
 */
val LocalSearchType = staticCompositionLocalOf<String?> { null }

/** What a [SearchScreen] draws. The type chips show only in [Ready] and [NoResults], where there is something to narrow. */
@Immutable
sealed interface SearchState {
    /**
     * Nothing searched yet, or too little typed: the [recents], newest first, and whatever the app adds under them. [hasExtras] says
     * the app's `idleExtras` draws something (rails, or a skeleton while they load), so the empty plate stays away.
     */
    class Idle(
        val recents: List<String>,
        val hasExtras: Boolean = false,
    ) : SearchState

    /** A search is on its way. */
    data object Loading : SearchState

    /**
     * Results. [loaded] is how many have arrived across every type, so a page that adds nothing to the chosen type still re-arms
     * load-more. A settled list with no results shows [emptyTitle] (null says "Nothing here yet") and [emptyMessage].
     *
     * [pages] turns the body into a pager over [types]' chips: each chip's key holds that type's results, in the order of the chips, and a
     * type with no entry shows loading rows. It applies only when [types] is set with more than one chip; [results] then plays no part.
     * The paging flags stay shared by every page, and each page asks for more near its own end.
     *
     * [emptyFor] is the plate each type's page draws when it has no results, by chip key, in place of [emptyTitle] and [emptyMessage]; a type with no
     * entry keeps them. [query] is the query these results answer. An app that debounces and keeps the old results on screen while the field changes sets it, so
     * the pages keep their place until the new results arrive and then start at the top. Null reads the live `text` instead. While loading or after a failure the last query answered is kept; idle forgets it.
     */
    class Ready(
        val results: List<MediaResult>,
        val loaded: Int,
        val hasMore: Boolean,
        val appending: Boolean = false,
        val appendFailed: Boolean = false,
        val types: SearchTypes? = null,
        val emptyTitle: String? = null,
        val emptyMessage: String = "",
        val pages: Map<String, List<MediaResult>>? = null,
        val query: String? = null,
        val emptyFor: Map<String, SearchEmpty>? = null,
    ) : SearchState

    /**
     * The query found nothing; [types] keeps the chips, with whatever counts the app gives them. [title] null says "Nothing here yet".
     * With [pages] (see [Ready]) every type still swipes, each to the same plate, or to its own from [emptyFor], which is as on [Ready]. [query] is as on [Ready].
     */
    class NoResults(
        val message: String,
        val title: String? = null,
        val types: SearchTypes? = null,
        val pages: Map<String, List<MediaResult>>? = null,
        val query: String? = null,
        val emptyFor: Map<String, SearchEmpty>? = null,
    ) : SearchState

    /** The search failed. [title] and [message] default to [kind]'s own words; Try again shows only when [retryable], and [secondary] is a second action beside it. */
    class Failed(
        val kind: ErrorKind,
        val title: String? = null,
        val message: String? = null,
        val retryable: Boolean = true,
        val secondary: ScreenAction? = null,
    ) : SearchState
}

/**
 * What the screen reports. [onBack] null draws no back control. [onResultVisible] fires once per result the first time a query draws it, with its
 * index among the results; [onResultsVisitEnded] fires when those results leave the screen, with the deepest index reached.
 */
@Immutable
class SearchCallbacks(
    val onQueryChange: (String) -> Unit,
    val onClear: () -> Unit,
    val onOpenResult: (key: String) -> Unit,
    val onLoadMore: () -> Unit,
    val onRetry: () -> Unit,
    val onSubmit: () -> Unit = {},
    val onType: (key: String) -> Unit = {},
    val onPickRecent: (query: String) -> Unit = {},
    val onClearRecents: () -> Unit = {},
    val onBack: (() -> Unit)? = null,
    val onResultVisible: (key: String, index: Int) -> Unit = { _, _ -> },
    val onResultsVisitEnded: (deepestIndex: Int?) -> Unit = {},
)

/**
 * A search screen on the large collapsing bar: the title gives way as results scroll, and the field and the type chips stay pinned under
 * it. Below is whichever of the idle offer (recent searches, then the app's own rails), rows of loading plates, a grid of [MediaResultRow]s that loads
 * more near its end, a no-results plate or a failure the state calls for. The grid is capped at the search width and folds into
 * columns on wider windows.
 *
 * Nothing here is an app's type: results are [MediaResult]s with a text key, each result's status is the [resultTrailing] slot, and the
 * app owns the query, the history and the paging. [idleExtras] adds items under the recents, [noResultsExtras] sits under the no-results plate, and
 * [failedContent] replaces the default failure plate.
 *
 * @param idleTitle the plate shown while idle with nothing to offer, which the app words; the defaults say "Search" and "Type a title or a name."
 * @param loadingLabel what a screen reader says of the first loading row.
 * @param reselectKey the tab this screen is the root of, as the shell emits it on the reselect signal (compared by equality, so pass
 *   the same value); tapping it again focuses the field. Null for a screen with no tab.
 * @param resultTrailing decides each result's status: it returns the status to draw, or null for a result with none, so a row with
 *   no status has no gap where one would go.
 * @param reserveTypeChipsWhileLoading true when the results will bring type chips ([SearchState.Ready] carries them): the loading state then
 *   holds a row of chip plates under the field, so the first result does not drop by that row when the chips arrive. False, the default, draws none.
 * @param expectedResultMeta a string the loaded results' meta text (their genres, say) is expected to look like, the longest typical one: each loading row holds a
 *   rating chip and that text in the row's own style, wrapping as the loaded line does, so a row whose line wraps at a large font does not grow when it loads. Null,
 *   the default, is one line.
 * @param expectedResultName a string the loaded result names are expected to look like, the longest typical title: each loading row lays it out invisibly
 *   in the row's own style and width, so its name plate takes what the name takes at every font size, wrapping included. Null, the default, is one line.
 *   The status chips are the app's own and are not part of the hint.
 *
 * @param bar the top bar: the large collapsing one by default, or `Small`, whose title row never collapses so nothing is handed over.
 * @param pinned keeps a `Small` bar, with the field and chips under it, in place while the results scroll under them, as the scaffold's `pinned`. False, the
 *   default, lets the small bar slide away as it always has; it has no effect on the other bars.
 * @param titleCollapses draws the title above the field as a heading that scrolls away entirely as the results scroll, leaving the field and chips
 *   pinned at the top, as Binge's Search does, instead of a top bar. [bar] and [pinned] are ignored, and so is [SearchCallbacks.onBack]: no back
 *   control is drawn, so the option is for a tab-root Search. The heading comes back when a new query's results open. False, the default, keeps the bar.
 * @param sectionHeader draws a full-width header before the result at an index: it is handed the page's results and the index, and returns the header
 *   to draw there or null for none. Null, the default, draws none. With headers on, the index [FastScrollbarOptions]'s bubble text receives counts
 *   headers, so it is a grid position and no longer a result index.
 * @param resultsFooter draws one full-width item after the last result, before the append spinner, as a row that continues the search elsewhere. Null, the default,
 *   draws none; it is not drawn on a page with no results.
 * @param outcomeAnnouncement what a screen reader says when a search settles: it is handed the state and returns the text to announce, or null to say nothing.
 *   The text is announced when it changes, so a state that must not speak again (an appended page, say) returns null or the same text. Null, the default, announces nothing.
 * @param reselectScrollsToTop makes tapping the selected tab again scroll the shown results to the top first and focus the field only when they are already there
 *   (and expand the heading when [titleCollapses]). False, the default, always focuses the field.
 * @param extrasOnEmptyType draws [noResultsExtras] under the plate of a type that has no results while others do, as it is under the no-results plate. False,
 *   the default, leaves that plate alone.
 * @param recentsClearable false leaves the Clear button off the recent searches, for an app with no way to clear its history. True, the default, draws it.
 * @param fastScrollbar draws a [com.binge.designsystem.component.BingeFastScrollbar] over the results grid (over each page's own grid when the
 *   body pages), at the end edge and inside the bar's and the navigation bar's room, with the options' bubble text. Null, the default, draws none.
 *
 * @need search with a field, type chips, recent searches and a grid of results
 * @group screens
 * @replaces a hand-built scaffold with a search field, chips and a paged results list
 */
@Composable
fun SearchScreen(
    title: String,
    text: String,
    state: SearchState,
    callbacks: SearchCallbacks,
    placeholder: String,
    modifier: Modifier = Modifier,
    idleTitle: String = stringResource(R.string.search_idle_title),
    idleMessage: String = stringResource(R.string.search_idle_message),
    loadingLabel: String = stringResource(R.string.search_loading),
    reselectKey: Any? = null,
    recentsTitle: String = stringResource(R.string.search_recents_title),
    clearLabel: String = stringResource(R.string.search_recents_clear),
    clearTitle: String = stringResource(R.string.search_recents_clear_title),
    clearMessage: String = stringResource(R.string.search_recents_clear_message),
    moreFailedLabel: String = stringResource(R.string.list_more_failed),
    resultTrailing: ((MediaResult) -> (@Composable () -> Unit)?)? = null,
    idleExtras: (LazyListScope.() -> Unit)? = null,
    noResultsExtras: (@Composable () -> Unit)? = null,
    failedContent: (@Composable (Modifier) -> Unit)? = null,
    bar: ScreenBar = ScreenBar.Large,
    pinned: Boolean = false,
    reserveTypeChipsWhileLoading: Boolean = false,
    expectedResultName: String? = null,
    expectedResultMeta: String? = null,
    fastScrollbar: FastScrollbarOptions? = null,
    titleCollapses: Boolean = false,
    sectionHeader: ((results: List<MediaResult>, index: Int) -> (@Composable () -> Unit)?)? = null,
    resultsFooter: (@Composable () -> Unit)? = null,
    outcomeAnnouncement: ((SearchState) -> String?)? = null,
    reselectScrollsToTop: Boolean = false,
    extrasOnEmptyType: Boolean = false,
    recentsClearable: Boolean = true,
) {
    val scrollBehavior = rememberScreenBarScrollBehavior(bar, pinned)
    val titleState = rememberCollapsingTitleState()
    val paged = state.pagedTypes()
    // Keyed on the query the shown results answer: they open at the top of every page when a new query's arrive, while a type tap keeps each page's place.
    val answered = (state as? SearchState.Ready)?.query ?: (state as? SearchState.NoResults)?.query
    val lastAnswered = remember { AnsweredQuery() }
    if (answered != null) {
        lastAnswered.value = answered
    } else if (state is SearchState.Idle) {
        lastAnswered.value = null
    }
    // Loading and failed keep the last answered query, so the key does not fall to the live text and back. Idle searched nothing: a search
    // of the same query after it is a new one and opens at the top.
    val shownQuery = answered ?: lastAnswered.value ?: text
    val pageStates = rememberSaveable(shownQuery, saver = SearchPageStates.Saver) { SearchPageStates() }
    // A new query's results open at the top, so the heading comes back with them; a scroll-to-top does not dispatch the nested scroll that would.
    LaunchedEffect(shownQuery) {
        if (titleCollapses) titleState.expand()
    }
    val pager = rememberFilterPager(
        selectedIndex = paged?.selectedIndex ?: 0,
        onSelectedIndexChange = { index -> paged?.chips?.getOrNull(index)?.let { callbacks.onType(it.key) } },
        pageCount = paged?.chips?.size ?: 0,
    )
    val pageScrim = rememberShownPageScrim(pager, paged, pageStates)
    val announcement = outcomeAnnouncement?.invoke(state)
    val view = LocalView.current
    LaunchedEffect(announcement) { announcement?.let { view.announceForAccessibility(it) } }
    var singleGrid by remember { mutableStateOf<LazyGridState?>(null) }
    val scrollShownToTop: (suspend () -> Boolean)? =
        if (reselectScrollsToTop) {
            {
                val grid = paged?.chips?.getOrNull(pager.shownIndex)?.let { pageStates.stateFor(it.key) } ?: singleGrid
                val scrolled = grid != null && (grid.firstVisibleItemIndex > 0 || grid.firstVisibleItemScrollOffset > 0)
                if (scrolled) {
                    if (titleCollapses) titleState.expand()
                    grid?.animateScrollToItem(0)
                }
                scrolled
            }
        } else {
            null
        }
    // The heading gone means the page has scrolled, so the pinned field gets its scrim even where no result page reports one (the idle rails).
    val titleScrim by remember(titleState) {
        derivedStateOf { if (titleCollapses && titleState.heightPx > 0) titleState.collapsedPx / titleState.heightPx else 0f }
    }
    BingeScreenScaffold(
        title = title,
        modifier = if (titleCollapses) modifier.nestedScroll(remember(titleState) { titleState.nestedScrollConnection() }) else modifier,
        onBack = callbacks.onBack,
        bar = if (titleCollapses) ScreenBar.None else bar,
        scrollBehavior = scrollBehavior,
        scrimFloor = maxOf(pageScrim, titleScrim),
        header = {
            Column {
                if (titleCollapses) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.displaySmall,
                        modifier = Modifier
                            .padding(
                                resolvedContentPadding(
                                    top = dimensionResource(R.dimen.padding_s),
                                    bottom = dimensionResource(R.dimen.padding_m),
                                ),
                            ).collapsingTitle(titleState),
                    )
                }
                SearchControls(
                    text,
                    state,
                    callbacks,
                    placeholder,
                    reselectKey,
                    pager.takeIf { paged != null },
                    reserveTypeChipsWhileLoading,
                    scrollShownToTop,
                )
            }
        },
    ) { padding ->
        ScreenBody(padding) { body ->
            val top = body.calculateTopPadding()
            CenteredContent(maxWidth = dimensionResource(R.dimen.search_content_max_width)) { capped ->
                Box(capped.fillMaxSize()) {
                    SearchBody(
                        shownQuery = shownQuery,
                        state = state,
                        callbacks = callbacks,
                        top = top,
                        bottom = body.calculateBottomPadding(),
                        idleTitle = idleTitle,
                        idleMessage = idleMessage,
                        loadingLabel = loadingLabel,
                        recents = RecentsCopy(recentsTitle, clearLabel, clearTitle, clearMessage),
                        moreFailedLabel = moreFailedLabel,
                        resultTrailing = resultTrailing,
                        idleExtras = idleExtras,
                        noResultsExtras = noResultsExtras,
                        failedContent = failedContent,
                        paged = paged,
                        pager = pager,
                        pageStates = pageStates,
                        expectedResultName = expectedResultName,
                        expectedResultMeta = expectedResultMeta,
                        fastScrollbar = fastScrollbar,
                        sectionHeader = sectionHeader,
                        resultsFooter = resultsFooter,
                        onSingleGrid = { singleGrid = it },
                        extrasOnEmptyType = extrasOnEmptyType,
                        recentsClearable = recentsClearable,
                    )
                }
            }
        }
    }
}

/**
 * The scrim the page that is shown asks for, apart from the bar's own: up once that page is scrolled off its top, and down at its top.
 * The bar's collapse is not set from a page, so a swipe or a chip tap never makes the header jump; this is what keeps rows from showing
 * under an expanded header when the page that arrives is already scrolled. It fades, as the pagers' scrim does.
 */
@Composable
private fun rememberShownPageScrim(
    pager: FilterPager,
    paged: PagedTypes?,
    pageStates: SearchPageStates,
): Float {
    val scrolled by remember(pager, paged, pageStates) {
        derivedStateOf {
            val chip = paged?.chips?.getOrNull(pager.shownIndex)
            val grid = chip?.let { pageStates.stateFor(it.key) }
            grid != null && (grid.firstVisibleItemIndex > 0 || grid.firstVisibleItemScrollOffset > 0)
        }
    }
    return rememberScrolledScrim(scrolled)
}

private class RecentsCopy(
    val title: String,
    val clearLabel: String,
    val clearTitle: String,
    val clearMessage: String,
)

@Composable
private fun SearchBody(
    shownQuery: String,
    state: SearchState,
    callbacks: SearchCallbacks,
    top: Dp,
    bottom: Dp,
    idleTitle: String,
    idleMessage: String,
    loadingLabel: String,
    recents: RecentsCopy,
    moreFailedLabel: String,
    resultTrailing: ((MediaResult) -> (@Composable () -> Unit)?)?,
    idleExtras: (LazyListScope.() -> Unit)?,
    noResultsExtras: (@Composable () -> Unit)?,
    failedContent: (@Composable (Modifier) -> Unit)?,
    paged: PagedTypes?,
    pager: FilterPager,
    pageStates: SearchPageStates,
    expectedResultName: String?,
    expectedResultMeta: String?,
    fastScrollbar: FastScrollbarOptions?,
    sectionHeader: ((results: List<MediaResult>, index: Int) -> (@Composable () -> Unit)?)?,
    resultsFooter: (@Composable () -> Unit)?,
    onSingleGrid: (LazyGridState?) -> Unit,
    extrasOnEmptyType: Boolean,
    recentsClearable: Boolean,
) {
    // The plates (no results, failed, a type with nothing in it) clear the navigation bar and the floating pill as the lists do.
    val platePadding = navOverlayPadding(PaddingValues(top = top, bottom = bottom))
    when (state) {
        is SearchState.Idle ->
            IdleBody(
                state = state,
                callbacks = callbacks,
                contentPadding = navOverlayPadding(PaddingValues(top = top, bottom = bottom), bleedStart = true),
                idleTitle = idleTitle,
                idleMessage = idleMessage,
                recents = recents,
                idleExtras = idleExtras,
                recentsClearable = recentsClearable,
            )
        SearchState.Loading ->
            ResultsSkeleton(
                contentPadding = resultsPadding(top, bottom),
                loadingLabel = loadingLabel,
                expectedResultName = expectedResultName,
                expectedResultMeta = expectedResultMeta,
            )
        is SearchState.Ready ->
            if (paged != null) {
                HorizontalPager(
                    state = pager.state,
                    modifier = Modifier.fillMaxSize(),
                    key = { paged.pageKey(it) },
                ) { page ->
                    val results = paged.pages[paged.chips[page].key]
                    if (results == null) {
                        ResultsSkeleton(
                            contentPadding = resultsPadding(top, bottom),
                            loadingLabel = loadingLabel,
                            expectedResultName = expectedResultName,
                            expectedResultMeta = expectedResultMeta,
                        )
                    } else {
                        CompositionLocalProvider(LocalSearchType provides paged.chips[page].key) {
                            ResultsList(
                                state = state,
                                results = results,
                                callbacks = callbacks,
                                contentPadding = resultsPadding(top, bottom),
                                moreFailedLabel = moreFailedLabel,
                                resultTrailing = resultTrailing,
                                platePadding = platePadding,
                                fastScrollbar = fastScrollbar,
                                sectionHeader = sectionHeader,
                                resultsFooter = resultsFooter,
                                noResultsExtras = noResultsExtras.takeIf { extrasOnEmptyType },
                                gridState = pageStates.stateFor(paged.chips[page].key),
                                query = shownQuery,
                            )
                        }
                    }
                }
            } else {
                // The grid's saved state is keyed on the shown query as well as the type, so a new query's results that arrive with no
                // loading state between open at the top, with no frame at the old position. The query still being typed is not the shown one.
                key(shownQuery, state.types?.selectedKey) {
                    CompositionLocalProvider(LocalSearchType provides state.types?.selectedKey) {
                        ResultsList(
                            state = state,
                            results = state.results,
                            callbacks = callbacks,
                            contentPadding = resultsPadding(top, bottom),
                            moreFailedLabel = moreFailedLabel,
                            resultTrailing = resultTrailing,
                            platePadding = platePadding,
                            fastScrollbar = fastScrollbar,
                            sectionHeader = sectionHeader,
                            resultsFooter = resultsFooter,
                            noResultsExtras = noResultsExtras.takeIf { extrasOnEmptyType },
                            onGridState = onSingleGrid,
                            query = shownQuery,
                        )
                    }
                }
            }
        is SearchState.NoResults ->
            if (paged != null) {
                HorizontalPager(
                    state = pager.state,
                    modifier = Modifier.fillMaxSize(),
                    key = { paged.pageKey(it) },
                ) { page ->
                    CompositionLocalProvider(LocalSearchType provides paged.chips[page].key) {
                        NoResultsBody(state, platePadding, noResultsExtras)
                    }
                }
            } else {
                CompositionLocalProvider(LocalSearchType provides state.types?.selectedKey) {
                    NoResultsBody(state, platePadding, noResultsExtras)
                }
            }
        is SearchState.Failed ->
            if (failedContent != null) {
                failedContent(Modifier.fillMaxSize().padding(platePadding))
            } else {
                ErrorScreen(
                    kind = state.kind,
                    onRetry = callbacks.onRetry.takeIf { state.retryable },
                    modifier = Modifier.fillMaxSize().padding(platePadding),
                    title = state.title,
                    message = state.message,
                    secondary = state.secondary,
                )
            }
    }
}

@Composable
private fun NoResultsBody(
    state: SearchState.NoResults,
    platePadding: PaddingValues,
    noResultsExtras: (@Composable () -> Unit)?,
) {
    val own = state.emptyFor?.get(LocalSearchType.current)
    Column(Modifier.fillMaxSize().padding(platePadding)) {
        EmptyScreen(
            message = own?.message ?: state.message,
            modifier = Modifier.weight(1f),
            title = (if (own != null) own.title else state.title) ?: stringResource(R.string.empty_screen_title),
        )
        noResultsExtras?.invoke()
    }
}

/**
 * The grid state of each page, by the page's chip key and nothing else. It is held by [SearchScreen] itself, above everything that follows the state,
 * so a page the pager disposes, another state shown in between (loading, say), a new state or types or map on every tap and a recreated activity all
 * leave a page where its list was. A new query starts every page afresh. Saved as the first visible item and its offset, so it outlives the process too.
 */
@Stable
private class SearchPageStates {
    private val states = mutableMapOf<String, LazyGridState>()

    fun stateFor(chipKey: String): LazyGridState = states.getOrPut(chipKey) { LazyGridState() }

    companion object {
        val Saver: Saver<SearchPageStates, Any> =
            listSaver(
                save = { holder ->
                    holder.states.flatMap { (key, state) -> listOf(key, state.firstVisibleItemIndex, state.firstVisibleItemScrollOffset) }
                },
                restore = { saved ->
                    SearchPageStates().also { holder ->
                        saved.chunked(PAGE_STATE_FIELDS).forEach { (key, index, offset) ->
                            holder.states[key as String] = LazyGridState(index as Int, offset as Int)
                        }
                    }
                },
            )
    }
}

private const val PAGE_STATE_FIELDS = 3

/** The query the last results answered, held across the states that carry none. Written with the same value on every recomposition, so it is not snapshot state. */
private class AnsweredQuery {
    var value: String? = null
}

/** The chips a paged body swipes between, the one chosen, and each chip's results; null when the state does not page. */
@Immutable
private class PagedTypes(
    val chips: List<SearchTypeChip>,
    val selectedIndex: Int,
    val pages: Map<String, List<MediaResult>>,
) {
    /** Under the reserved prefix, so an app's own key can never collide with a page's. */
    fun pageKey(page: Int): String = SEARCH_PAGE_KEY_PREFIX + chips[page].key
}

private fun SearchState.pagedTypes(): PagedTypes? {
    val (types, pages) =
        when (this) {
            is SearchState.Ready -> types to this.pages
            is SearchState.NoResults -> types to this.pages
            else -> return null
        }
    if (types == null || pages == null || types.chips.size < 2) return null
    return PagedTypes(types.chips, types.chips.indexOfFirst { it.key == types.selectedKey }.coerceAtLeast(0), pages)
}

/** The content padding of the results grid and of its skeleton, so the one is laid out exactly as the other. */
@Composable
private fun resultsPadding(top: Dp, bottom: Dp): PaddingValues =
    navOverlayPadding(
        resolvedContentPadding(
            top = top + dimensionResource(R.dimen.padding_s),
            bottom = bottom + dimensionResource(R.dimen.padding_m),
        ),
    )

/** What a search draws while it loads: result rows' plates in the results grid's own columns, so the grid does not jump when they arrive. */
@Composable
private fun ResultsSkeleton(
    contentPadding: PaddingValues,
    loadingLabel: String,
    expectedResultName: String?,
    expectedResultMeta: String?,
) {
    val columns = searchResultColumns()
    CenteredContent(maxWidth = dimensionResource(R.dimen.search_content_max_width)) { capped ->
        LazyVerticalGrid(
            columns = GridCells.Fixed(columns),
            modifier = capped,
            contentPadding = contentPadding,
            horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_s)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_s)),
            userScrollEnabled = false,
        ) {
            items(columns * SEARCH_SKELETON_ROWS) { index ->
                MediaResultRowSkeleton(
                    modifier = Modifier.layoutAnchorIf(index == 0, LayoutAnchors.section(LayoutAnchors.Collection.FIRST_ITEM)),
                    description = if (index == 0) loadingLabel else null,
                    expectedName = expectedResultName,
                    expectedMeta = expectedResultMeta,
                )
            }
        }
    }
}

/** The field and, once there is something to narrow, the type chips: the bar's header, pinned while the results scroll. */
@Composable
private fun SearchControls(
    text: String,
    state: SearchState,
    callbacks: SearchCallbacks,
    placeholder: String,
    reselectKey: Any?,
    pager: FilterPager?,
    reserveTypeChips: Boolean,
    scrollShownToTop: (suspend () -> Boolean)?,
) {
    val focus = remember { FocusRequester() }
    val keyboard = LocalSoftwareKeyboardController.current
    if (reselectKey != null) {
        OnTabReselect(reselectKey) {
            if (scrollShownToTop?.invoke() != true) {
                focus.requestFocus()
                keyboard?.show()
            }
        }
    }
    val types =
        when (state) {
            is SearchState.Ready -> state.types
            is SearchState.NoResults -> state.types
            else -> null
        }
    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
        Column(Modifier.widthIn(max = dimensionResource(R.dimen.search_content_max_width)).fillMaxWidth()) {
            BingeSearchFieldHeader {
                BingeSearchField(
                    query = text,
                    onQueryChange = callbacks.onQueryChange,
                    onClear = callbacks.onClear,
                    onSubmit = callbacks.onSubmit,
                    placeholder = placeholder,
                    focusRequester = focus,
                )
            }
            if (reserveTypeChips && state is SearchState.Loading) {
                // The results will bring their type chips, so the row is held while they load and the first result does not drop when they arrive.
                FilterChipRowSkeleton()
            } else if (types != null && types.chips.isNotEmpty()) {
                BingeFilterChipRow(
                    items = types.chips.map { FilterChipItem(label = it.label, count = it.count) },
                    selectedIndex = pager?.shownIndex ?: types.chips.indexOfFirst { it.key == types.selectedKey }.coerceAtLeast(0),
                    onSelect = { callbacks.onType(types.chips[it].key) },
                )
            }
        }
    }
}

@Composable
private fun IdleBody(
    state: SearchState.Idle,
    callbacks: SearchCallbacks,
    contentPadding: PaddingValues,
    idleTitle: String,
    idleMessage: String,
    recents: RecentsCopy,
    idleExtras: (LazyListScope.() -> Unit)?,
    recentsClearable: Boolean,
) {
    if (state.recents.isEmpty() && !state.hasExtras) {
        EmptyScreen(
            message = idleMessage,
            title = idleTitle,
            icon = Icons.Filled.Search,
            modifier = Modifier.padding(contentPadding).padding(start = navOverlayStart()),
        )
        return
    }
    val direction = LocalLayoutDirection.current
    val listPadding =
        PaddingValues(
            start = contentPadding.calculateStartPadding(direction),
            top = contentPadding.calculateTopPadding(),
            end = contentPadding.calculateEndPadding(direction),
            bottom = contentPadding.calculateBottomPadding() + dimensionResource(R.dimen.padding_m),
        )
    LazyColumn(contentPadding = listPadding) {
        if (state.recents.isNotEmpty()) {
            item(key = "binge:search-recents") {
                RecentSearches(
                    state.recents,
                    recents,
                    onSelect = callbacks.onPickRecent,
                    onClear = callbacks.onClearRecents.takeIf { recentsClearable },
                )
            }
        }
        idleExtras?.invoke(this)
    }
}

/** The queries searched before, newest first, as chips, with Clear behind a confirmation. A tap searches the query again. */
@Composable
private fun RecentSearches(
    recents: List<String>,
    copy: RecentsCopy,
    onSelect: (String) -> Unit,
    onClear: (() -> Unit)?,
) {
    var confirming by rememberSaveable { mutableStateOf(false) }
    val gutter = resolvedContentPadding()
    val direction = LocalLayoutDirection.current
    Column(
        Modifier.fillMaxWidth().padding(
            start = gutter.calculateStartPadding(direction) + navOverlayStart(),
            end = gutter.calculateEndPadding(direction),
        ),
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(text = copy.title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
            if (onClear != null) {
                TextButton(onClick = { confirming = true }) {
                    Icon(Icons.Filled.DeleteSweep, contentDescription = null)
                    Text(copy.clearLabel, modifier = Modifier.padding(start = dimensionResource(R.dimen.padding_s)))
                }
            }
        }
        WrappingRow(
            horizontalSpacing = dimensionResource(R.dimen.padding_s),
            verticalSpacing = dimensionResource(R.dimen.padding_s),
        ) {
            recents.forEach { query ->
                TrendingSearchChip(label = query, onClick = { onSelect(query) }, leadingIcon = Icons.Filled.History)
            }
        }
    }
    if (confirming && onClear != null) {
        BingeConfirmDialog(
            title = copy.clearTitle,
            message = copy.clearMessage,
            confirmLabel = copy.clearLabel,
            destructive = true,
            onConfirm = {
                confirming = false
                onClear()
            },
            onDismissRequest = { confirming = false },
        )
    }
}

/**
 * Tells the app which results were drawn: [SearchCallbacks.onResultVisible] once per result the first time a query shows it, and
 * [SearchCallbacks.onResultsVisitEnded] with the deepest result reached when these results leave the screen. A new [query] starts a fresh visit; a visit is per shown query, so with no [SearchState.Ready.query] set, each keystroke over results still on screen starts one.
 * A configuration change is not a leave: it reports no visit end, and the impressions already reported are not reported again (see [ScrollDepthEffect]).
 */
@Composable
internal fun ReportResultVisits(
    results: List<MediaResult>,
    gridState: LazyGridState,
    query: String,
    callbacks: SearchCallbacks,
    isChangingConfigurations: () -> Boolean = rememberIsChangingConfigurations(),
) {
    // Keyed on the query alone: a recreated grid state after a configuration change must find the visit it saved.
    key(query) {
        val currentCallbacks by rememberUpdatedState(callbacks)
        val indexByKey = remember(results) { results.withIndex().associate { (index, result) -> result.key to index } }
        // The collector outlives the page it started on, so it reads the map through this and sees an appended page.
        val currentIndexByKey by rememberUpdatedState(indexByKey)
        val seen = rememberSaveable(saver = SeenResultsSaver) { mutableSetOf<String>() }
        ScrollDepthEffect(
            onVisitEnded = { deepest -> currentCallbacks.onResultsVisitEnded(deepest) },
            lastVisibleIndex = {
                gridState.layoutInfo.visibleItemsInfo
                    .maxOfOrNull { info -> indexByKey[info.key] ?: -1 }
                    ?.takeIf { it >= 0 }
            },
            isChangingConfigurations = isChangingConfigurations,
        )
        LaunchedEffect(Unit) {
            snapshotFlow { gridState.layoutInfo.visibleItemsInfo.map { it.key } }.collect { keys ->
                keys.forEach { key ->
                    val index = currentIndexByKey[key]
                    if (key is String && index != null && seen.add(key)) currentCallbacks.onResultVisible(key, index)
                }
            }
        }
    }
}

@Composable
private fun rememberIsChangingConfigurations(): () -> Boolean {
    val activity = LocalActivity.current
    return { activity?.isChangingConfigurations == true }
}

private val SeenResultsSaver = listSaver<MutableSet<String>, String>(save = { it.toList() }, restore = { it.toMutableSet() })

@Composable
private fun ResultsList(
    state: SearchState.Ready,
    results: List<MediaResult>,
    callbacks: SearchCallbacks,
    contentPadding: PaddingValues,
    moreFailedLabel: String,
    resultTrailing: ((MediaResult) -> (@Composable () -> Unit)?)?,
    platePadding: PaddingValues,
    fastScrollbar: FastScrollbarOptions?,
    sectionHeader: ((results: List<MediaResult>, index: Int) -> (@Composable () -> Unit)?)?,
    resultsFooter: (@Composable () -> Unit)?,
    noResultsExtras: (@Composable () -> Unit)?,
    query: String,
    gridState: LazyGridState = rememberLazyGridState(),
    onGridState: ((LazyGridState?) -> Unit)? = null,
) {
    if (onGridState != null) {
        DisposableEffect(gridState) {
            onGridState(gridState)
            onDispose { onGridState(null) }
        }
    }
    ReportResultVisits(results, gridState, query, callbacks)
    // Keyed on the paging flags too, so a page that added nothing still asks again while the app says there is more; see LoadMoreEffect.
    LoadMoreEffect(
        key = gridState,
        itemCount = state.loaded,
        hasMore = state.hasMore,
        appending = state.appending,
        appendFailed = state.appendFailed,
        ahead = SEARCH_LOAD_MORE_AHEAD,
        lastVisibleIndex = {
            gridState.layoutInfo.visibleItemsInfo
                .lastOrNull()
                ?.index ?: 0
        },
        totalCount = { gridState.layoutInfo.totalItemsCount },
        onLoadMore = callbacks.onLoadMore,
    )
    val empty = results.isEmpty()
    val settled = !state.hasMore && !state.appending && !state.appendFailed
    if (empty && settled) {
        val own = state.emptyFor?.get(LocalSearchType.current)
        Column(Modifier.fillMaxSize().padding(platePadding)) {
            EmptyScreen(
                message = own?.message ?: state.emptyMessage,
                modifier = Modifier.weight(1f),
                title = (if (own != null) own.title else state.emptyTitle) ?: stringResource(R.string.empty_screen_title),
            )
            noResultsExtras?.invoke()
        }
        return
    }
    // One column on a phone; wider windows fold the results into columns rather than running a row the width of a tablet.
    CenteredContent(maxWidth = dimensionResource(R.dimen.search_content_max_width)) { capped ->
        FastScrollbarOverlay(fastScrollbar, gridState, contentPadding, capped) { gridModifier ->
            LazyVerticalGrid(
                columns = GridCells.Fixed(searchResultColumns()),
                state = gridState,
                modifier = gridModifier,
                contentPadding = contentPadding,
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_s)),
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_s)),
            ) {
                val row: @Composable (Int, MediaResult) -> Unit = { index, result ->
                    MediaResultRow(
                        result = result,
                        onClick = { callbacks.onOpenResult(result.key) },
                        modifier = Modifier.layoutAnchorIf(index == 0, LayoutAnchors.section(LayoutAnchors.Collection.FIRST_ITEM)),
                        trailing = resultTrailing?.invoke(result),
                    )
                }
                if (sectionHeader == null) {
                    itemsIndexed(results, key = { _, result -> result.key }) { index, result -> row(index, result) }
                } else {
                    results.forEachIndexed { index, result ->
                        sectionHeader(results, index)?.let { header ->
                            item(key = "$SECTION_HEADER_KEY_PREFIX${result.key}", span = { GridItemSpan(maxLineSpan) }) { header() }
                        }
                        item(key = result.key) { row(index, result) }
                    }
                }
                if (resultsFooter != null && !empty) {
                    item(key = RESULTS_FOOTER_KEY, span = { GridItemSpan(maxLineSpan) }) { resultsFooter() }
                }
                if (state.appending || state.appendFailed || empty) {
                    item(key = FOOTER_KEY, span = { GridItemSpan(maxLineSpan) }) {
                        AppendFooter(state.appendFailed, moreFailedLabel, callbacks.onLoadMore)
                    }
                }
            }
        }
    }
}
