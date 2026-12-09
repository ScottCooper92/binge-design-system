@file:OnePerScreen(fullScreen = true)
@file:SelfDescribing

package com.binge.designsystem.catalog

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import com.binge.designsystem.ErrorKind
import com.binge.designsystem.R
import com.binge.designsystem.component.BingeMessageDialog
import com.binge.designsystem.component.MediaResult
import com.binge.designsystem.component.MediaResultKind
import com.binge.designsystem.component.StatusChip
import com.binge.designsystem.preview.ScreenshotTheme
import com.binge.designsystem.template.FastScrollbarOptions
import com.binge.designsystem.template.ScreenBar
import com.binge.designsystem.template.SearchCallbacks
import com.binge.designsystem.template.SearchScreen
import com.binge.designsystem.template.SearchState
import com.binge.designsystem.template.SearchTypeChip
import com.binge.designsystem.template.SearchTypes
import com.binge.designsystem.theme.BingeSentiment
import kotlinx.coroutines.delay

private const val SAMPLE_RESULTS = 8

/** Few enough that the footer sits on screen in a frame of the unscrolled list. */
private const val FEW_RESULTS = 1
private const val PAGE_RESULTS = 6
private const val LOAD_MILLIS = 900L

private val SampleNames = listOf("Past Lives", "Paddington 2", "Heat", "Arrival", "Drive", "Aliens", "Her", "Tár")
private val SamplePeople =
    listOf("Greta Lee", "Hugh Grant", "Tilda Swinton", "Amy Adams", "Ryan Gosling", "Sigourney Weaver", "Joaquin Phoenix", "Cate Blanchett")

private fun sampleResults(
    kind: MediaResultKind = MediaResultKind.Poster,
    count: Int = SAMPLE_RESULTS,
    from: Int = 0,
): List<MediaResult> =
    List(count) { i ->
        val n = from + i
        MediaResult(
            key = "r$n",
            kind = kind,
            imageUrl = null,
            name = (if (kind == MediaResultKind.Avatar) SamplePeople else SampleNames)[n % SampleNames.size],
            subtitle = if (kind == MediaResultKind.Avatar) "Actor" else "Movie · ${1990 + n}",
            rating = if (kind == MediaResultKind.Poster && n % 3 != 2) 6f + n % 4 else null,
            meta = if (kind == MediaResultKind.Poster && n % 2 == 0) "Drama, Romance" else null,
        )
    }

private val TypeLabels = listOf("all" to "All", "movies" to "Movies", "series" to "Series", "people" to "People")

private fun types(selectedKey: String, counts: Boolean) =
    SearchTypes(TypeLabels.mapIndexed { i, (key, label) -> SearchTypeChip(key, label, if (counts) 12 * (i + 1) else null) }, selectedKey)

private const val SECTIONED_RESULTS = 2
private const val SECTION_HEADER_AT = 1

private val SampleRecents = listOf("severance", "past lives", "greta lee", "heat")

@Composable
private fun SampleSearch(
    state: (selectedType: String, recents: List<String>) -> SearchState,
    modifier: Modifier = Modifier,
    initialText: String = "",
    initialType: String = "all",
    withTrailing: Boolean = true,
    idleExtras: (LazyListScope.() -> Unit)? = null,
    noResultsExtras: (@Composable () -> Unit)? = null,
    bar: ScreenBar = ScreenBar.Large,
    titleCollapses: Boolean = false,
    sectionHeader: ((results: List<MediaResult>, index: Int) -> (@Composable () -> Unit)?)? = null,
    resultsFooter: (@Composable () -> Unit)? = null,
) {
    var text by remember { mutableStateOf(initialText) }
    var selected by remember { mutableStateOf(initialType) }
    var recents by remember { mutableStateOf(SampleRecents) }
    var opened by remember { mutableStateOf<String?>(null) }
    ScreenshotTheme(modifier = Modifier.fillMaxSize()) {
        SearchScreen(
            title = "Search",
            text = text,
            state = state(selected, recents),
            placeholder = "Movies, series and people",
            reserveTypeChipsWhileLoading = true,
            idleTitle = "Search the library",
            idleMessage = "Type a title or a name.",
            modifier = modifier,
            callbacks =
                SearchCallbacks(
                    onQueryChange = { text = it },
                    onClear = { text = "" },
                    onOpenResult = { opened = it },
                    onLoadMore = {},
                    onRetry = {},
                    onType = { selected = it },
                    onPickRecent = { text = it },
                    onClearRecents = { recents = emptyList() },
                    onBack = LocalDemoBack.current,
                ),
            resultTrailing =
                if (withTrailing) {
                    { result ->
                        if (result.key.removePrefix("r").toInt() % 2 == 0) {
                            { StatusChip("Available", BingeSentiment.Positive) }
                        } else {
                            null
                        }
                    }
                } else {
                    null
                },
            idleExtras = idleExtras,
            noResultsExtras = noResultsExtras,
            bar = bar,
            titleCollapses = titleCollapses,
            sectionHeader = sectionHeader,
            resultsFooter = resultsFooter,
        )
        opened?.let { BingeMessageDialog(title = "Opened", message = it, onDismiss = { opened = null }) }
    }
}

/** Nothing searched yet: the recent searches as chips with Clear behind a confirmation, and no type chips. */
@Composable
fun SearchScreenIdleSample() = SampleSearch({ _, recents -> SearchState.Idle(recents) })

/** Idle with no recents and nothing from the app: the plate that says what to type. */
@Composable
fun SearchScreenIdleEmptySample() = SampleSearch({ _, _ -> SearchState.Idle(emptyList()) })

/** Idle with the app's own content under the recents, here a line of text standing in for a rail. */
@Composable
fun SearchScreenIdleExtrasSample() =
    SampleSearch(
        state = { _, recents -> SearchState.Idle(recents, hasExtras = true) },
        idleExtras = {
            item(key = "extras") {
                Text(
                    "Trending rails go here",
                    modifier = Modifier.padding(dimensionResource(R.dimen.screen_content_inset)),
                )
            }
        },
    )

/** A search under way: a row of chip plates and rows of loading plates under the field, held where the type chips and the results will land. */
@Composable
fun SearchScreenLoadingSample() = SampleSearch({ _, _ -> SearchState.Loading }, initialText = "past")

/** Results with the type chips and their counts: posters with a rating, genres and a status chip. */
@Composable
fun SearchScreenReadySample() =
    SampleSearch(
        { selected, _ ->
            SearchState.Ready(
                sampleResults(),
                loaded = SAMPLE_RESULTS,
                hasMore = true,
                types = types(selected, counts = true),
            )
        },
        initialText = "past",
    )

/** Results with a header partway down and a row after the last, for an app whose results come in sections and continue elsewhere: a "Studios" header before the second, and "Browse all" at the end. */
@Composable
fun SearchScreenSectionsSample() =
    SampleSearch(
        { selected, _ ->
            SearchState.Ready(
                sampleResults(count = SECTIONED_RESULTS),
                loaded = SECTIONED_RESULTS,
                hasMore = false,
                types = types(selected, counts = true),
            )
        },
        initialText = "past",
        sectionHeader = { _, index ->
            if (index == SECTION_HEADER_AT) {
                { Text("Studios", style = MaterialTheme.typography.titleMedium) }
            } else {
                null
            }
        },
        resultsFooter = { Text("Browse all", style = MaterialTheme.typography.titleSmall) },
    )

/** Results under a heading that scrolls away as they scroll, leaving the field and chips pinned, as Binge's Search does. */
@Composable
fun SearchScreenTitleCollapsesSample() =
    SampleSearch(
        { selected, _ ->
            SearchState.Ready(
                sampleResults(),
                loaded = SAMPLE_RESULTS,
                hasMore = true,
                types = types(selected, counts = true),
            )
        },
        initialText = "past",
        titleCollapses = true,
    )

/** Results of a type with no counts, as a client that has none: People, as portraits with no status. */
@Composable
fun SearchScreenPeopleSample() =
    SampleSearch(
        { selected, _ ->
            SearchState.Ready(
                sampleResults(MediaResultKind.Avatar),
                loaded = SAMPLE_RESULTS,
                hasMore = false,
                types = types(selected, counts = false),
            )
        },
        initialText = "lee",
        withTrailing = false,
    )

/** The next page loading: the list at its end with a spinner under the last row. */
@Composable
fun SearchScreenAppendingSample() =
    SampleSearch(
        { selected, _ ->
            SearchState.Ready(
                sampleResults(count = FEW_RESULTS),
                FEW_RESULTS,
                hasMore = true,
                appending = true,
                types = types(selected, counts = true),
            )
        },
        initialText = "past",
    )

/** The next page failed: the footer is a Retry button. */
@Composable
fun SearchScreenAppendFailedSample() =
    SampleSearch(
        { selected, _ ->
            SearchState.Ready(
                sampleResults(count = FEW_RESULTS),
                FEW_RESULTS,
                hasMore = true,
                appendFailed = true,
                types = types(selected, counts = true),
            )
        },
        initialText = "past",
    )

private val PagedTypeLabels = listOf("all" to "All", "movies" to "Movies", "tv" to "TV")

private fun pagedTypes(selectedKey: String) = SearchTypes(PagedTypeLabels.map { (key, label) -> SearchTypeChip(key, label) }, selectedKey)

/** One page per chip, each holding a different slice of the same names, so a swipe visibly changes the list. */
private fun pagedResults(): Map<String, List<MediaResult>> =
    mapOf(
        "all" to sampleResults(count = SAMPLE_RESULTS),
        "movies" to sampleResults(count = PAGE_RESULTS, from = 2),
        "tv" to sampleResults(count = FEW_RESULTS + 2, from = 5),
    )

/**
 * Results with a page for each type chip (All, Movies, TV), resting on Movies, the second. A swipe or a chip tap moves the page, and the
 * chips follow it.
 */
@Composable
fun SearchScreenPagedSample() =
    SampleSearch(
        { selected, _ ->
            SearchState.Ready(
                sampleResults(),
                loaded = SAMPLE_RESULTS,
                hasMore = false,
                types = pagedTypes(selected),
                pages = pagedResults(),
            )
        },
        initialText = "past",
        initialType = "movies",
    )

/** The same pages with TV still loading: a type with no entry shows loading rows until its results arrive. */
@Composable
fun SearchScreenPagedLoadingPageSample() =
    SampleSearch(
        { selected, _ ->
            SearchState.Ready(
                sampleResults(),
                loaded = SAMPLE_RESULTS,
                hasMore = false,
                types = pagedTypes(selected),
                pages = pagedResults() - "tv",
            )
        },
        initialText = "past",
        initialType = "tv",
    )

/** A query that matched nothing in any type: the plate, with the chips staying and every type still swipeable. */
@Composable
fun SearchScreenPagedNoResultsSample() =
    SampleSearch(
        { selected, _ ->
            SearchState.NoResults(
                message = "Check the spelling or try fewer words.",
                title = "Nothing for \"zzz\"",
                types = pagedTypes(selected),
                pages = PagedTypeLabels.associate { (key, _) -> key to emptyList() },
            )
        },
        initialText = "zzz",
        initialType = "movies",
    )

/** Idle on the small bar: the title stays one line and the field sits under it. */
@Composable
fun SearchScreenSmallIdleSample() = SampleSearch({ _, recents -> SearchState.Idle(recents) }, bar = ScreenBar.Small)

/** Results on the small bar, which slides away as the list scrolls and returns as it scrolls up, with the field and chips pinned. */
@Composable
fun SearchScreenSmallReadySample() =
    SampleSearch(
        { selected, _ ->
            SearchState.Ready(sampleResults(), loaded = SAMPLE_RESULTS, hasMore = true, types = types(selected, counts = true))
        },
        initialText = "past",
        bar = ScreenBar.Small,
    )

/** No results on the small bar, with the chips staying. */
@Composable
fun SearchScreenSmallNoResultsSample() =
    SampleSearch(
        { selected, _ ->
            SearchState.NoResults(
                message = "Check the spelling or try fewer words.",
                title = "Nothing for \"zzz\"",
                types = types(selected, counts = true),
            )
        },
        initialText = "zzz",
        bar = ScreenBar.Small,
    )

/** A failed search on the small bar. */
@Composable
fun SearchScreenSmallFailedSample() =
    SampleSearch({ _, _ -> SearchState.Failed(ErrorKind.Network) }, initialText = "past", bar = ScreenBar.Small)

/** The query matched nothing: a plate with a next step, and the chips stay, each at zero. */
@Composable
fun SearchScreenNoResultsSample() =
    SampleSearch(
        { selected, _ ->
            SearchState.NoResults(
                message = "Check the spelling or try fewer words.",
                title = "Nothing for \"zzz\"",
                types = types(selected, counts = true),
            )
        },
        initialText = "zzz",
    )

/** The same plate with the app's own next step under it, here a Browse all row: it sits clear of the navigation bar and the floating pill. */
@Composable
fun SearchScreenNoResultsExtrasSample() =
    SampleSearch(
        { selected, _ ->
            SearchState.NoResults(
                message = "Check the spelling or try fewer words.",
                title = "Nothing for \"zzz\"",
                types = types(selected, counts = true),
            )
        },
        initialText = "zzz",
        noResultsExtras = {
            TextButton(onClick = {}, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Filled.Search, contentDescription = null)
                Text("Browse all", modifier = Modifier.padding(start = dimensionResource(R.dimen.padding_s)))
            }
        },
    )

/** A chosen type with nothing in it, once every page has arrived. */
@Composable
fun SearchScreenTypeEmptySample() =
    SampleSearch(
        { selected, _ ->
            SearchState.Ready(
                emptyList(),
                loaded = SAMPLE_RESULTS,
                hasMore = false,
                types = types(selected, counts = true),
                emptyTitle = "No people",
                emptyMessage = "Nothing under People for \"past\".",
            )
        },
        initialText = "past",
        initialType = "people",
    )

/** The search failed: the default failure plate with Try again under the field. */
@Composable
fun SearchScreenFailedSample() = SampleSearch({ _, _ -> SearchState.Failed(ErrorKind.Network) }, initialText = "past")

/**
 * The screen live: typing searches after a pause, results page in near the end, and a type chip narrows them. Scroll the results and a fast
 * scrollbar appears at the end edge; hold its thumb and drag, and a bubble names the result you are over.
 */
@Composable
fun SearchScreenDemo() {
    var text by remember { mutableStateOf("") }
    var selected by remember { mutableStateOf("all") }
    var results by remember { mutableStateOf<List<MediaResult>?>(null) }
    var appending by remember { mutableStateOf(false) }
    var recents by remember { mutableStateOf(SampleRecents) }
    var opened by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(text) {
        results = null
        if (text.length >= 2) {
            delay(LOAD_MILLIS)
            results = sampleResults(count = SAMPLE_RESULTS)
        }
    }
    LaunchedEffect(appending) {
        if (appending) {
            delay(LOAD_MILLIS)
            results = results.orEmpty() + sampleResults(count = PAGE_RESULTS, from = results.orEmpty().size)
            appending = false
        }
    }
    val current = results
    val state =
        when {
            text.length < 2 -> SearchState.Idle(recents)
            current == null -> SearchState.Loading
            else ->
                SearchState.Ready(
                    current,
                    loaded = current.size,
                    hasMore = current.size < SAMPLE_RESULTS + PAGE_RESULTS * 2,
                    appending = appending,
                    types = types(selected, counts = false),
                )
        }
    ScreenshotTheme(modifier = Modifier.fillMaxSize()) {
        SearchScreen(
            title = "Search",
            text = text,
            state = state,
            placeholder = "Movies, series and people",
            idleTitle = "Search the library",
            idleMessage = "Type a title or a name.",
            callbacks =
                SearchCallbacks(
                    onQueryChange = { text = it },
                    onClear = { text = "" },
                    onOpenResult = { opened = it },
                    onLoadMore = { appending = true },
                    onRetry = {},
                    onType = { selected = it },
                    onPickRecent = { text = it },
                    onClearRecents = { recents = emptyList() },
                    onBack = LocalDemoBack.current,
                ),
            fastScrollbar = FastScrollbarOptions(bubbleText = { index -> "Result ${index + 1}" }),
        )
        opened?.let { BingeMessageDialog(title = "Opened", message = it, onDismiss = { opened = null }) }
    }
}
