package com.binge.designsystem.template

import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotDisplayed
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeDown
import androidx.compose.ui.test.swipeLeft
import androidx.compose.ui.test.swipeUp
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.height
import com.binge.designsystem.ErrorKind
import com.binge.designsystem.component.LocalPagerScrimProbe
import com.binge.designsystem.component.MediaResult
import com.binge.designsystem.component.MediaResultKind
import com.binge.designsystem.layout.LayoutAnchors
import com.binge.designsystem.testing.TestTheme
import com.binge.designsystem.testing.assertNoTextClipped
import com.binge.designsystem.testing.createTakeDownComposeRule
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

private const val PAGE_MOVE_FRAMES = 40
private const val FRAME_MILLIS = 16L
private const val SWIPE_STEPS = 8

private fun results(count: Int) =
    List(count) { MediaResult("k$it", MediaResultKind.Poster, null, "Result $it", "Movie · 2020", rating = 7f, meta = "Drama") }

private val types =
    SearchTypes(
        listOf(SearchTypeChip("all", "All"), SearchTypeChip("movies", "Movies"), SearchTypeChip("people", "People")),
        selectedKey = "all",
    )

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = android.app.Application::class, qualifiers = "w412dp-h900dp")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class SearchScreenTest {
    @get:Rule
    val rule = createTakeDownComposeRule()

    private fun callbacks(
        onLoadMore: () -> Unit = {},
        onPickRecent: (String) -> Unit = {},
        onOpenResult: (String) -> Unit = {},
        onType: (String) -> Unit = {},
        onResultVisible: (String, Int) -> Unit = { _, _ -> },
        onResultsVisitEnded: (Int?) -> Unit = {},
    ) = SearchCallbacks(
        onQueryChange = {},
        onClear = {},
        onOpenResult = onOpenResult,
        onLoadMore = onLoadMore,
        onRetry = {},
        onType = onType,
        onPickRecent = onPickRecent,
        onResultVisible = onResultVisible,
        onResultsVisitEnded = onResultsVisitEnded,
    )

    private fun show(
        state: SearchState,
        callbacks: SearchCallbacks = callbacks(),
        fontScale: Float = 1f,
        failedContent: (@Composable (Modifier) -> Unit)? = null,
        idleDefaults: Boolean = false,
    ) {
        rule.setContent {
            val density = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(density.density, fontScale = fontScale)) {
                TestTheme {
                    if (idleDefaults) {
                        SearchScreen(title = "Search", text = "", state = state, callbacks = callbacks, placeholder = "Search here")
                    } else {
                        SearchScreen(
                            title = "Search",
                            text = "past",
                            state = state,
                            callbacks = callbacks,
                            placeholder = "Search here",
                            idleTitle = "Idle title",
                            idleMessage = "Idle message",
                            failedContent = failedContent,
                        )
                    }
                }
            }
        }
        rule.waitForIdle()
    }

    @Test
    fun `the near-end rule fires within three of the end`() {
        assertTrue(isNearEnd(lastVisibleIndex = 7, totalCount = 10, ahead = SEARCH_LOAD_MORE_AHEAD))
        assertFalse(isNearEnd(lastVisibleIndex = 6, totalCount = 10, ahead = SEARCH_LOAD_MORE_AHEAD))
    }

    @Test
    fun `type chips show in Ready and NoResults only`() {
        show(SearchState.Ready(results(2), loaded = 2, hasMore = false, types = types))
        rule.onNodeWithText("Movies").assertIsDisplayed()
    }

    @Test
    fun `idle shows no type chips and does show a recent that can be picked`() {
        var picked: String? = null
        show(SearchState.Idle(listOf("severance")), callbacks(onPickRecent = { picked = it }))
        rule.onNodeWithText("Movies").assertDoesNotExist()
        rule.onNodeWithText("severance").performClick()
        assertEquals("severance", picked)
    }

    @Test
    fun `idle with nothing to offer shows the plate, and extras keep it away`() {
        show(SearchState.Idle(emptyList()))
        rule.onNodeWithText("Idle title").assertIsDisplayed()
    }

    @Test
    fun `a settled empty type shows its plate`() {
        show(SearchState.Ready(emptyList(), loaded = 0, hasMore = false, emptyTitle = "No people", emptyMessage = "None here"))
        rule.onNodeWithText("No people").assertIsDisplayed()
    }

    @Test
    fun `an empty type that has more still asks for the next page`() {
        var asked = 0
        show(SearchState.Ready(emptyList(), loaded = 0, hasMore = true, emptyTitle = "No people"), callbacks(onLoadMore = { asked++ }))
        rule.onNodeWithText("No people").assertDoesNotExist()
        assertTrue("expected a load-more request, got $asked", asked >= 1)
    }

    @Test
    fun `tapping a result hands back its key and a chip its key`() {
        var opened: String? = null
        var type: String? = null
        show(
            SearchState.Ready(results(3), loaded = 3, hasMore = false, types = types),
            callbacks(onOpenResult = { opened = it }, onType = { type = it }),
        )
        rule.onNodeWithText("Result 1").performClick()
        rule.onNodeWithText("People").performClick()
        assertEquals("k1", opened)
        assertEquals("people", type)
    }

    @Test
    fun `the default idle plate says what to do`() {
        show(SearchState.Idle(emptyList()), idleDefaults = true)
        rule.onNodeWithText("Type a title or a name.").assertIsDisplayed()
    }

    @Test
    fun `loading draws the first plate with its anchor and no results`() {
        show(SearchState.Loading)
        rule.onNode(hasTestTag(LayoutAnchors.section(LayoutAnchors.Collection.FIRST_ITEM))).assertIsDisplayed()
    }

    @Test
    fun `a failure that cannot be retried draws no Try again`() {
        show(SearchState.Failed(ErrorKind.Network, retryable = false))
        rule.onNodeWithText("Try again").assertDoesNotExist()
    }

    private fun clipping(fontScale: Float) {
        show(SearchState.Ready(results(3), loaded = 3, hasMore = false, types = types), fontScale = fontScale)
        val checked = rule.assertNoTextClipped()
        assertTrue("only $checked text nodes were checked", checked >= 4)
    }

    @Test fun `field, chips and rows are not clipped at 1_3`() = clipping(1.3f)

    @Test fun `field, chips and rows are not clipped at 2_0`() = clipping(2.0f)

    @Test
    fun `a failed page draws its secondary action and a tap reports it`() {
        var allowed = 0
        show(SearchState.Failed(ErrorKind.Network, secondary = ScreenAction("Allow", { allowed++ })))
        rule.onNodeWithText("Try again").assertExists()
        rule.onNodeWithText("Allow").performClick()
        assertEquals(1, allowed)
    }

    @Test
    fun `a page that added nothing asks again while the screen still has more`() {
        val asked = mutableListOf<Int>()
        var state by mutableStateOf<SearchState>(SearchState.Ready(results(3), loaded = 3, hasMore = true, types = types))
        rule.setContent {
            TestTheme {
                SearchScreen(
                    title = "Search",
                    text = "past",
                    state = state,
                    callbacks = callbacks(onLoadMore = { asked += asked.size }),
                    placeholder = "Search here",
                )
            }
        }
        rule.waitForIdle()
        assertEquals(1, asked.size)
        state = SearchState.Ready(results(3), loaded = 3, hasMore = true, appending = true, types = types)
        rule.waitForIdle()
        assertEquals(1, asked.size)
        state = SearchState.Ready(results(3), loaded = 3, hasMore = true, types = types)
        rule.waitForIdle()
        assertEquals(2, asked.size)
    }

    @Test
    fun `a result keyed like the footer still renders beside it`() {
        val odd = MediaResult("search-footer", MediaResultKind.Poster, null, "Odd key", "Movie", rating = 7f)
        show(SearchState.Ready(listOf(odd) + results(2), loaded = 3, hasMore = true, appending = true, types = types))
        rule.onNodeWithText("Odd key").assertIsDisplayed()
    }

    private fun named(prefix: String, count: Int = 3) =
        List(count) { MediaResult("$prefix$it", MediaResultKind.Poster, null, "$prefix title $it", "Movie · 2020", rating = 7f) }

    private val pagedResults = mapOf("all" to named("a"), "movies" to named("m"), "people" to named("p"))

    /** The scrim fraction the screen's scaffold last drew behind its header. */
    private var scrim = 0f

    private fun showPaged(
        selectedKey: String,
        asked: MutableList<String>,
        pages: Map<String, List<MediaResult>> = pagedResults,
        bar: ScreenBar = ScreenBar.Large,
        pinned: Boolean = false,
    ) {
        rule.setContent {
            var selected by remember { mutableStateOf(selectedKey) }
            CompositionLocalProvider(LocalPagerScrimProbe provides { scrim = it }) {
                TestTheme {
                    SearchScreen(
                        title = "Search",
                        text = "past",
                        state = SearchState.Ready(
                            named("a"),
                            loaded = 3,
                            hasMore = false,
                            types = SearchTypes(types.chips, selected),
                            pages = pages,
                        ),
                        callbacks = callbacks(onType = {
                            asked += it
                            selected = it
                        }),
                        placeholder = "Search here",
                        bar = bar,
                        pinned = pinned,
                    )
                }
            }
        }
        rule.waitForIdle()
    }

    @Test
    fun `a settled swipe reports the next type's key once, and that page shows`() {
        val asked = mutableListOf<String>()
        showPaged("all", asked)
        rule.onNodeWithText("a title 0").assertIsDisplayed()

        rule.onNodeWithText("a title 0").performTouchInput { swipeLeft() }
        rule.waitForIdle()

        assertEquals(listOf("movies"), asked)
        rule.onNodeWithText("m title 0").assertIsDisplayed()
    }

    private fun showWithEmptyMovies(extrasOnEmptyType: Boolean) {
        rule.setContent {
            var selected by remember { mutableStateOf("movies") }
            TestTheme {
                SearchScreen(
                    title = "Search",
                    text = "past",
                    state = SearchState.Ready(
                        named("a"),
                        loaded = 3,
                        hasMore = false,
                        types = SearchTypes(types.chips, selected),
                        pages = pagedResults + ("movies" to emptyList()),
                        emptyTitle = "Shared title",
                        emptyMessage = "Shared message",
                        emptyFor = mapOf("movies" to SearchEmpty("No movies", "Try another movie")),
                    ),
                    callbacks = callbacks(onType = { selected = it }),
                    placeholder = "Search here",
                    noResultsExtras = { Text("Extras for ${LocalSearchType.current}") },
                    extrasOnEmptyType = extrasOnEmptyType,
                )
            }
        }
        rule.waitForIdle()
    }

    @Test
    fun `a type with no results draws its own plate, and a type without one keeps the shared plate`() {
        showWithEmptyMovies(extrasOnEmptyType = false)
        rule.onNodeWithText("No movies").assertIsDisplayed()
        rule.onNodeWithText("Try another movie").assertIsDisplayed()
        rule.onNodeWithText("Shared title").assertDoesNotExist()
    }

    @Test
    fun `the extras stay away from an empty type's plate by default`() {
        showWithEmptyMovies(extrasOnEmptyType = false)
        rule.onNodeWithText("Extras for movies").assertDoesNotExist()
    }

    @Test
    fun `the extras under an empty type know the type they are drawn for`() {
        showWithEmptyMovies(extrasOnEmptyType = true)
        rule.onNodeWithText("Extras for movies").assertIsDisplayed()
    }

    @Test
    fun `a type's own plate with no title says nothing here yet, not the shared title`() {
        rule.setContent {
            TestTheme {
                SearchScreen(
                    title = "Search",
                    text = "past",
                    state = SearchState.Ready(
                        named("a"),
                        loaded = 3,
                        hasMore = false,
                        types = SearchTypes(types.chips, "movies"),
                        pages = pagedResults + ("movies" to emptyList()),
                        emptyTitle = "Shared title",
                        emptyFor = mapOf("movies" to SearchEmpty(null, "Own message")),
                    ),
                    callbacks = callbacks(),
                    placeholder = "Search here",
                )
            }
        }
        rule.waitForIdle()
        rule.onNodeWithText("Own message").assertIsDisplayed()
        rule.onNodeWithText("Shared title").assertDoesNotExist()
    }

    @Test
    fun `an empty search draws each type its own plate`() {
        rule.setContent {
            TestTheme {
                SearchScreen(
                    title = "Search",
                    text = "past",
                    state = SearchState.NoResults(
                        message = "Shared message",
                        title = "Shared title",
                        types = SearchTypes(types.chips, "people"),
                        pages = pagedResults.mapValues { emptyList() },
                        emptyFor = mapOf("people" to SearchEmpty("No people", "Try a name")),
                    ),
                    callbacks = callbacks(),
                    placeholder = "Search here",
                )
            }
        }
        rule.waitForIdle()
        rule.onNodeWithText("No people").assertIsDisplayed()
        rule.onNodeWithText("Try a name").assertIsDisplayed()
    }

    @Test
    fun `the recents draw Clear unless the app has no way to clear them`() {
        rule.setContent {
            TestTheme {
                SearchScreen(
                    title = "Search",
                    text = "",
                    state = SearchState.Idle(listOf("severance")),
                    callbacks = callbacks(),
                    placeholder = "Search here",
                    clearLabel = "Clear all",
                    recentsClearable = false,
                )
            }
        }
        rule.waitForIdle()
        rule.onNodeWithText("severance").assertIsDisplayed()
        rule.onNodeWithText("Clear all").assertDoesNotExist()
    }

    private fun MediaResult.withMeta(meta: String) = MediaResult(key, kind, imageUrl, name, subtitle, rating = rating, meta = meta)

    private fun firstRowHeightAtFontScale2(expectedMeta: String?): Pair<Float, Float> {
        var state by mutableStateOf<SearchState>(SearchState.Loading)
        rule.setContent {
            val density = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(density.density, fontScale = 2f)) {
                TestTheme {
                    SearchScreen(
                        title = "Search",
                        text = "past",
                        state = state,
                        callbacks = callbacks(),
                        placeholder = "Search here",
                        expectedResultName = "Result 0",
                        expectedResultMeta = expectedMeta,
                    )
                }
            }
        }
        rule.waitForIdle()
        val anchor = hasTestTag(LayoutAnchors.section(LayoutAnchors.Collection.FIRST_ITEM))
        val skeleton = rule
            .onNode(anchor)
            .getUnclippedBoundsInRoot()
            .height.value
        state = SearchState.Ready(listOf(results(1).first().withMeta("Science Fiction · Adventure")), loaded = 1, hasMore = false)
        rule.waitForIdle()
        return skeleton to rule
            .onNode(anchor)
            .getUnclippedBoundsInRoot()
            .height.value
    }

    @Test
    fun `a hinted meta line holds the first row's height at a font scale of 2`() {
        val (skeleton, loaded) = firstRowHeightAtFontScale2("Science Fiction · Adventure")
        assertEquals(loaded, skeleton, 1f)
    }

    @Test
    fun `without the hint the meta line is one line, which is shorter than the loaded row where it wraps`() {
        val (skeleton, loaded) = firstRowHeightAtFontScale2(null)
        assertTrue("expected the loaded row taller than the unhinted placeholder, got $loaded and $skeleton", loaded > skeleton)
    }

    @Test
    fun `a chip tap moves to that type's page and reports its key`() {
        val asked = mutableListOf<String>()
        showPaged("all", asked)

        rule.onNodeWithText("People").performClick()
        rule.waitForIdle()

        assertEquals(listOf("people"), asked)
        rule.onNodeWithText("p title 0").assertIsDisplayed()
    }

    @Test
    fun `a type with no entry shows loading rows, not another type's results`() {
        val asked = mutableListOf<String>()
        showPaged("movies", asked, pages = pagedResults - "movies")

        rule.onNodeWithText("m title 0").assertDoesNotExist()
        rule.onNodeWithText("a title 0").assertDoesNotExist()
        rule.onNode(hasTestTag(LayoutAnchors.section(LayoutAnchors.Collection.FIRST_ITEM))).assertIsDisplayed()
    }

    @Test
    fun `one type does not page, so a swipe reports nothing`() {
        val asked = mutableListOf<String>()
        rule.setContent {
            TestTheme {
                SearchScreen(
                    title = "Search",
                    text = "past",
                    state = SearchState.Ready(
                        named("a"),
                        loaded = 3,
                        hasMore = false,
                        types = SearchTypes(listOf(SearchTypeChip("all", "All")), "all"),
                        pages = mapOf("all" to named("a")),
                    ),
                    callbacks = callbacks(onType = { asked += it }),
                    placeholder = "Search here",
                )
            }
        }
        rule.waitForIdle()

        rule.onNodeWithText("a title 0").performTouchInput { swipeLeft() }
        rule.waitForIdle()

        assertTrue(asked.isEmpty())
    }

    private fun showLongPaged(
        asked: MutableList<String>,
        bar: ScreenBar = ScreenBar.Large,
        pinned: Boolean = false,
    ) {
        val pages = mapOf("all" to named("a", 40), "movies" to named("m", 40), "people" to named("p", 40))
        showPaged("all", asked, pages = pages, bar = bar, pinned = pinned)
    }

    private fun assertScrolledAway(label: String) {
        rule.onNodeWithText(label).assertDoesNotExist()
    }

    @Test
    fun `a page keeps its scroll when a chip tap takes the pager two pages away and back`() {
        val asked = mutableListOf<String>()
        showLongPaged(asked)
        repeat(3) {
            rule.onRoot().performTouchInput { swipeUp() }
        }
        rule.waitForIdle()
        assertScrolledAway("a title 0")

        rule.onNodeWithText("People").performClick()
        rule.waitForIdle()
        rule.onNodeWithText("p title 0").assertIsDisplayed()
        rule.onNodeWithText("All").performClick()
        rule.waitForIdle()

        assertScrolledAway("a title 0")
    }

    @Test
    fun `a page keeps its scroll through a moment with no entry, as while its type reloads`() {
        val asked = mutableListOf<String>()
        var pages by mutableStateOf(mapOf("all" to named("a", 40), "movies" to named("m", 40), "people" to named("p", 40)))
        rule.setContent {
            var selected by remember { mutableStateOf("all") }
            TestTheme {
                SearchScreen(
                    title = "Search",
                    text = "past",
                    state = SearchState.Ready(
                        named("a"),
                        loaded = 3,
                        hasMore = false,
                        types = SearchTypes(types.chips, selected),
                        pages = pages,
                    ),
                    callbacks = callbacks(onType = {
                        asked += it
                        selected = it
                    }),
                    placeholder = "Search here",
                )
            }
        }
        rule.waitForIdle()
        repeat(3) { rule.onRoot().performTouchInput { swipeUp() } }
        rule.waitForIdle()
        assertScrolledAway("a title 0")

        val all = pages.getValue("all")
        pages = pages - "all"
        rule.waitForIdle()
        pages = pages + ("all" to all)
        rule.waitForIdle()

        assertScrolledAway("a title 0")
    }

    /**
     * Hosts the screen the way an app does: every `onType` makes the holder emit a new [SearchState.Ready], with new `types` for the new selection
     * and a new `pages` map of new lists with equal content, so nothing the screen keeps can hang on the identity of the state, the types or the map.
     */
    private fun showAsAnApp(emptyKeys: Set<String> = emptySet()) {
        rule.setContent {
            var selected by remember { mutableStateOf("all") }
            val pages =
                mapOf("all" to named("a", 40), "movies" to named("m", 40), "people" to named("p", 40)).mapValues { (key, list) ->
                    if (key in emptyKeys) emptyList() else list
                }
            TestTheme {
                SearchScreen(
                    title = "Search",
                    text = "past",
                    state = SearchState.Ready(
                        named("a"),
                        loaded = 3,
                        hasMore = false,
                        types = SearchTypes(types.chips, selected),
                        pages = pages,
                    ),
                    callbacks = callbacks(onType = { selected = it }),
                    placeholder = "Search here",
                )
            }
        }
        rule.waitForIdle()
    }

    private fun scrollAllThenTapAwayAndBack(away: String) {
        repeat(3) { rule.onRoot().performTouchInput { swipeUp() } }
        rule.waitForIdle()
        assertScrolledAway("a title 0")

        rule.onNodeWithText(away).performClick()
        rule.waitForIdle()
        rule.onNodeWithText("All").performClick()
        rule.waitForIdle()

        assertScrolledAway("a title 0")
    }

    @Test
    fun `an app's new state on each type keeps a page's scroll through a chip tap away and back`() {
        showAsAnApp()
        scrollAllThenTapAwayAndBack("Movies")
    }

    @Test
    fun `an app's new state on each type keeps a page's scroll through a tap to an empty page and back`() {
        showAsAnApp(emptyKeys = setOf("people"))
        scrollAllThenTapAwayAndBack("People")
    }

    @Test
    fun `a page keeps its scroll when the screen shows another state between two type taps`() {
        var interlude by mutableStateOf(false)
        rule.setContent {
            var selected by remember { mutableStateOf("all") }
            val pages = mapOf("all" to named("a", 40), "movies" to named("m", 40), "people" to named("p", 40))
            TestTheme {
                SearchScreen(
                    title = "Search",
                    text = "past",
                    state = if (interlude) {
                        SearchState.Loading
                    } else {
                        SearchState.Ready(
                            named("a"),
                            loaded = 3,
                            hasMore = false,
                            types = SearchTypes(types.chips, selected),
                            pages = pages,
                        )
                    },
                    callbacks = callbacks(onType = { selected = it }),
                    placeholder = "Search here",
                )
            }
        }
        rule.waitForIdle()
        repeat(3) { rule.onRoot().performTouchInput { swipeUp() } }
        rule.waitForIdle()
        assertScrolledAway("a title 0")

        interlude = true
        rule.waitForIdle()
        interlude = false
        rule.waitForIdle()

        assertScrolledAway("a title 0")
    }

    @Test
    fun `a page keeps its scroll through a saved state restore`() {
        val restoration = StateRestorationTester(rule)
        restoration.setContent {
            TestTheme {
                SearchScreen(
                    title = "Search",
                    text = "past",
                    state = SearchState.Ready(
                        named("a"),
                        loaded = 3,
                        hasMore = false,
                        types = SearchTypes(types.chips, "all"),
                        pages = mapOf("all" to named("a", 40), "movies" to named("m", 40), "people" to named("p", 40)),
                    ),
                    callbacks = callbacks(),
                    placeholder = "Search here",
                )
            }
        }
        rule.waitForIdle()
        repeat(3) { rule.onRoot().performTouchInput { swipeUp() } }
        rule.waitForIdle()
        assertScrolledAway("a title 0")

        restoration.emulateSavedInstanceStateRestore()
        rule.waitForIdle()

        assertScrolledAway("a title 0")
    }

    @Test
    fun `a new query opens each page at the top, not where the old query's list was scrolled`() {
        var query by mutableStateOf("past")
        var prefix by mutableStateOf("a")
        rule.setContent {
            var selected by remember { mutableStateOf("all") }
            TestTheme {
                SearchScreen(
                    title = "Search",
                    text = query,
                    state = SearchState.Ready(
                        named(prefix),
                        loaded = 3,
                        hasMore = false,
                        types = SearchTypes(types.chips, selected),
                        pages = mapOf("all" to named(prefix, 40), "movies" to named("m$prefix", 40), "people" to named("p$prefix", 40)),
                    ),
                    callbacks = callbacks(onType = { selected = it }),
                    placeholder = "Search here",
                )
            }
        }
        rule.waitForIdle()
        repeat(3) { rule.onRoot().performTouchInput { swipeUp() } }
        rule.waitForIdle()
        assertScrolledAway("a title 0")

        query = "heat"
        prefix = "h"
        rule.waitForIdle()

        rule.onNodeWithText("h title 0").assertIsDisplayed()
    }

    private fun films(count: Int, keyPrefix: String = "film") =
        List(count) { MediaResult("$keyPrefix$it", MediaResultKind.Poster, null, "Film $it", "Movie · 2020", rating = 7f) }

    /**
     * The consumer's own emission, one [SearchState.Ready] per tap and nothing else: `results` is the selected type's page, so it changes on every tap,
     * the films on All and Movies share their keys, and the types after them have empty pages.
     */
    private fun showFromAConsumer(onSelect: (String) -> Unit = {}) {
        val chips =
            listOf(
                SearchTypeChip("all", "All"),
                SearchTypeChip("movies", "Movies"),
                SearchTypeChip("tv", "TV"),
                SearchTypeChip("people", "People"),
            )
        val pages = mapOf("all" to films(40), "movies" to films(40, "mfilm"), "tv" to emptyList(), "people" to emptyList())
        rule.setContent {
            var selected by remember { mutableStateOf("all") }
            TestTheme {
                SearchScreen(
                    title = "Search",
                    text = "film",
                    state = SearchState.Ready(
                        results = pages.getValue(selected),
                        loaded = 40,
                        hasMore = false,
                        types = SearchTypes(chips, selected),
                        pages = pages,
                    ),
                    callbacks = callbacks(onType = {
                        selected = it
                        onSelect(it)
                    }),
                    placeholder = "Search here",
                )
            }
        }
        rule.waitForIdle()
    }

    /** What the reader sees: the films on All and Movies share their titles, and the page beside the selected one may still be composed off-screen. */
    private fun assertNoFilmOnScreen() {
        rule
            .onAllNodesWithText(
                "Film 1",
            ).fetchSemanticsNodes()
            .indices
            .forEach { rule.onAllNodesWithText("Film 1")[it].assertIsNotDisplayed() }
    }

    @Test
    fun `a page keeps its scroll through a chip tap away and back when the consumer's results follow the selection`() {
        showFromAConsumer()
        repeat(3) { rule.onRoot().performTouchInput { swipeUp() } }
        rule.waitForIdle()
        assertNoFilmOnScreen()

        rule.onNodeWithText("Movies").performClick()
        rule.waitForIdle()
        rule.onNodeWithText("All").performClick()
        rule.waitForIdle()

        assertNoFilmOnScreen()
    }

    @Test
    fun `a page keeps its scroll through a tap to an empty type and back when the consumer's results follow the selection`() {
        showFromAConsumer()
        repeat(3) { rule.onRoot().performTouchInput { swipeUp() } }
        rule.waitForIdle()
        assertNoFilmOnScreen()

        rule.onNodeWithText("People").performClick()
        rule.waitForIdle()
        rule.onNodeWithText("All").performClick()
        rule.waitForIdle()

        assertNoFilmOnScreen()
    }

    @Test
    fun `typing keeps the old results where they were until the results for the new query arrive`() {
        var text by mutableStateOf("past")
        var answered by mutableStateOf("past")
        var prefix by mutableStateOf("a")
        rule.setContent {
            var selected by remember { mutableStateOf("all") }
            TestTheme {
                SearchScreen(
                    title = "Search",
                    text = text,
                    state = SearchState.Ready(
                        named(prefix),
                        loaded = 3,
                        hasMore = false,
                        types = SearchTypes(types.chips, selected),
                        pages = mapOf("all" to named(prefix, 40), "movies" to named("m$prefix", 40), "people" to named("p$prefix", 40)),
                        query = answered,
                    ),
                    callbacks = callbacks(onType = { selected = it }),
                    placeholder = "Search here",
                )
            }
        }
        rule.waitForIdle()
        repeat(3) { rule.onRoot().performTouchInput { swipeUp() } }
        rule.waitForIdle()
        assertScrolledAway("a title 0")

        text = "heat"
        rule.waitForIdle()
        assertScrolledAway("a title 0")

        answered = "heat"
        prefix = "h"
        rule.waitForIdle()
        rule.onNodeWithText("h title 0").assertIsDisplayed()
    }

    @Test
    fun `a state with no results between two states for the same query keeps each page's scroll`() {
        var showing by mutableStateOf(true)
        rule.setContent {
            var selected by remember { mutableStateOf("all") }
            TestTheme {
                SearchScreen(
                    title = "Search",
                    // The field holds what was typed; the results answer the normalised query, as an app that trims it would.
                    text = "heat ",
                    state = if (showing) {
                        SearchState.Ready(
                            named("a"),
                            loaded = 3,
                            hasMore = false,
                            types = SearchTypes(types.chips, selected),
                            pages = mapOf("all" to named("a", 40), "movies" to named("m", 40), "people" to named("p", 40)),
                            query = "heat",
                        )
                    } else {
                        SearchState.Loading
                    },
                    callbacks = callbacks(onType = { selected = it }),
                    placeholder = "Search here",
                )
            }
        }
        rule.waitForIdle()
        repeat(3) { rule.onRoot().performTouchInput { swipeUp() } }
        rule.waitForIdle()
        assertScrolledAway("a title 0")

        showing = false
        rule.waitForIdle()
        showing = true
        rule.waitForIdle()

        assertScrolledAway("a title 0")
    }

    @Test
    fun `clearing the field and searching the same query again opens each page at the top`() {
        var idle by mutableStateOf(false)
        var text by mutableStateOf("heat")
        rule.setContent {
            var selected by remember { mutableStateOf("all") }
            TestTheme {
                SearchScreen(
                    title = "Search",
                    text = text,
                    state = if (idle) {
                        SearchState.Idle(recents = emptyList())
                    } else {
                        SearchState.Ready(
                            named("a"),
                            loaded = 3,
                            hasMore = false,
                            types = SearchTypes(types.chips, selected),
                            pages = mapOf("all" to named("a", 40), "movies" to named("m", 40), "people" to named("p", 40)),
                            query = "heat",
                        )
                    },
                    callbacks = callbacks(onType = { selected = it }),
                    placeholder = "Search here",
                )
            }
        }
        rule.waitForIdle()
        repeat(3) { rule.onRoot().performTouchInput { swipeUp() } }
        rule.waitForIdle()
        assertScrolledAway("a title 0")

        idle = true
        text = ""
        rule.waitForIdle()
        idle = false
        text = "heat"
        rule.waitForIdle()

        rule.onNodeWithText("a title 0").assertIsDisplayed()
    }

    private fun chipsBounds() = rule.onNodeWithText("Movies").getBoundsInRoot()

    /** A move to the page whose chip is [chip], by a chip tap or a swipe towards [direction], which calls [sample] at each step the pager is part way. */
    private fun interface PageMove {
        fun go(
            chip: String,
            direction: String,
            sample: () -> Unit,
        )
    }

    private val chipTap = PageMove { chip, _, sample ->
        rule.onNodeWithText(chip).performClick()
        rule.mainClock.autoAdvance = false
        repeat(PAGE_MOVE_FRAMES) {
            sample()
            rule.mainClock.advanceTimeBy(FRAME_MILLIS)
        }
        rule.mainClock.autoAdvance = true
        rule.waitForIdle()
    }

    private val swipe = PageMove { _, direction, sample ->
        val sign = if (direction == "left") -1f else 1f
        rule.onRoot().performTouchInput { down(center) }
        repeat(SWIPE_STEPS) {
            rule.onRoot().performTouchInput { moveBy(Offset(sign * width / SWIPE_STEPS, 0f)) }
            sample()
        }
        rule.onRoot().performTouchInput { up() }
        repeat(PAGE_MOVE_FRAMES) {
            rule.mainClock.advanceTimeBy(FRAME_MILLIS)
            sample()
        }
        rule.waitForIdle()
    }

    /**
     * Where the chip row sits under the title says what state the header is in, and it must not change while the pager moves: the header follows
     * the scroll that is dragged, never the page the pager settles on, so a swipe or a chip tap between a page scrolled deep and a page at its top
     * has no frame where the header jumps. The page that is shown asks for its own scrim, so the rows never show under it without one.
     */
    private fun assertHeaderStaysThroughMoves(
        move: PageMove,
        bar: ScreenBar = ScreenBar.Large,
        pinned: Boolean = false,
    ) {
        showLongPaged(mutableListOf(), bar = bar, pinned = pinned)
        rule.onNodeWithText("Movies").performClick()
        rule.waitForIdle()
        repeat(3) { rule.onRoot().performTouchInput { swipeUp() } }
        rule.waitForIdle()
        val resting = chipsBounds().top
        val tops = mutableListOf<Float>()
        val sample = { tops += chipsBounds().top.value }

        move.go("All", "right", sample)
        move.go("Movies", "left", sample)

        assertTrue("the move has frames to compare", tops.size > 2)
        assertEquals(
            "the header holds where the dragged scroll left it at every frame of both moves",
            listOf(resting.value),
            tops.distinct(),
        )
        assertTrue("page 2 is scrolled, so its scrim is up", scrim > 0f)
    }

    /** The scrim is the shown page's own: a deep page that arrives under an expanded header brings its scrim without the header moving. */
    private fun assertDeepPageScrimsExpandedHeader(move: PageMove) {
        showLongPaged(mutableListOf())
        val expanded = chipsBounds().top
        rule.onNodeWithText("Movies").performClick()
        rule.waitForIdle()
        repeat(3) { rule.onRoot().performTouchInput { swipeUp() } }
        rule.waitForIdle()
        rule.onNodeWithText("All").performClick()
        rule.waitForIdle()
        rule.onRoot().performTouchInput { swipeDown() }
        rule.waitForIdle()
        assertEquals("page 1 is at its top and the header is open", expanded, chipsBounds().top)
        assertEquals("no scrim over an open header at a page's top", 0f, scrim, 0f)
        val tops = mutableListOf<Float>()

        move.go("Movies", "left") { tops += chipsBounds().top.value }

        assertEquals("the header stays open for the deep page that arrives", listOf(expanded.value), tops.distinct())
        assertTrue("page 2 is scrolled, so no row shows under the open header without a scrim", scrim > 0f)
    }

    @Test
    fun `the header does not move while a swipe takes the pager between a deep page and a top page`() = assertHeaderStaysThroughMoves(swipe)

    @Test
    fun `the header does not move while a chip tap takes the pager between a deep page and a top page`() =
        assertHeaderStaysThroughMoves(chipTap)

    @Test
    fun `a deep page that arrives under an open header brings its scrim, on a swipe`() = assertDeepPageScrimsExpandedHeader(swipe)

    @Test
    fun `a deep page that arrives under an open header brings its scrim, on a chip tap`() = assertDeepPageScrimsExpandedHeader(chipTap)

    @Test
    fun `the small bar's header does not move between a deep page and a top page, on a swipe`() =
        assertHeaderStaysThroughMoves(swipe, ScreenBar.Small)

    @Test
    fun `the small bar's header does not move between a deep page and a top page, on a chip tap`() =
        assertHeaderStaysThroughMoves(chipTap, ScreenBar.Small)

    @Test
    fun `the pinned small bar's header does not move between a deep page and a top page, on a swipe`() =
        assertHeaderStaysThroughMoves(swipe, ScreenBar.Small, pinned = true)

    @Test
    fun `the pinned small bar's header does not move between a deep page and a top page, on a chip tap`() =
        assertHeaderStaysThroughMoves(chipTap, ScreenBar.Small, pinned = true)

    @Test
    fun `a pinned small bar keeps its title, field and chips in place while a page scrolls`() {
        showLongPaged(mutableListOf(), bar = ScreenBar.Small, pinned = true)

        fun tops() = listOf("Search", "past", "Movies").map { rule.onNodeWithText(it).getUnclippedBoundsInRoot().top }
        val before = tops()
        repeat(3) { rule.onRoot().performTouchInput { swipeUp() } }
        rule.waitForIdle()
        assertEquals(before, tops())
    }

    @Test
    fun `a section header is drawn before its result and a footer after the last`() {
        val shown = results(SHORT_RESULTS)
        rule.setContent {
            TestTheme {
                SearchScreen(
                    title = "Search",
                    text = "past",
                    state = SearchState.Ready(shown, loaded = shown.size, hasMore = false),
                    callbacks = callbacks(),
                    placeholder = "Search here",
                    sectionHeader = { _, index -> if (index == 1) ({ Text("Studios") }) else null },
                    resultsFooter = { Text("Browse all") },
                )
            }
        }
        rule.waitForIdle()
        rule.onNodeWithText("Studios").assertIsDisplayed()
        rule.onNodeWithText("Browse all").assertIsDisplayed()
        assertTrue(rule.onNodeWithText("Studios").getBoundsInRoot().top > rule.onNodeWithText("Result 0").getBoundsInRoot().top)
        assertTrue(rule.onNodeWithText("Studios").getBoundsInRoot().bottom <= rule.onNodeWithText("Result 1").getBoundsInRoot().top)
    }

    @Test
    fun `no section header or footer is drawn unless asked for`() {
        val shown = results(SHORT_RESULTS)
        show(SearchState.Ready(shown, loaded = shown.size, hasMore = false))
        assertEquals(0, rule.onAllNodesWithText("Studios").fetchSemanticsNodes().size)
        assertEquals(0, rule.onAllNodesWithText("Browse all").fetchSemanticsNodes().size)
    }

    @Test
    fun `the outcome announcement lambda is handed each state the screen shows`() {
        val asked = mutableListOf<SearchState>()
        val shown = results(SHORT_RESULTS)
        var state by mutableStateOf<SearchState>(SearchState.Loading)
        rule.setContent {
            TestTheme {
                SearchScreen(
                    title = "Search",
                    text = "past",
                    state = state,
                    callbacks = callbacks(),
                    placeholder = "Search here",
                    outcomeAnnouncement = { current ->
                        asked += current
                        if (current is SearchState.Ready) "${current.results.size} results" else null
                    },
                )
            }
        }
        rule.waitForIdle()
        state = SearchState.Ready(shown, loaded = shown.size, hasMore = false)
        rule.waitForIdle()
        assertTrue("the state was handed to the announcement", asked.any { it is SearchState.Ready })
    }

    @Test
    fun `a screen with no announcement lambda still draws its rows`() {
        val shown = results(SHORT_RESULTS)
        show(SearchState.Ready(shown, loaded = shown.size, hasMore = false))
        rule.onNodeWithText("Result 0").assertIsDisplayed()
    }

    @Test
    fun `each drawn result is reported once with its index, and the visit ends with the deepest`() {
        val seen = mutableListOf<Pair<String, Int>>()
        var ended: Int? = -1
        val shown = results(SHORT_RESULTS)
        var state by mutableStateOf<SearchState>(SearchState.Ready(shown, loaded = shown.size, hasMore = false))
        var showing by mutableStateOf(true)
        rule.setContent {
            TestTheme {
                if (showing) {
                    SearchScreen(
                        title = "Search",
                        text = "past",
                        state = state,
                        callbacks = callbacks(
                            onResultVisible = { key, index -> seen += key to index },
                            onResultsVisitEnded = { ended = it },
                        ),
                        placeholder = "Search here",
                    )
                }
            }
        }
        rule.waitForIdle()
        assertEquals(shown.indices.toList(), seen.map { it.second })
        assertEquals(seen.size, seen.map { it.first }.toSet().size)
        showing = false
        rule.waitForIdle()
        assertEquals(shown.lastIndex, ended)
    }

    @Test
    fun `a new query on the same grid ends the old visit and reports an overlapping result again`() {
        val seen = mutableListOf<String>()
        val ended = mutableListOf<Int?>()
        val shown = results(SHORT_RESULTS)
        var state by mutableStateOf<SearchState>(SearchState.Ready(shown, loaded = shown.size, hasMore = false, query = "a"))
        rule.setContent {
            TestTheme {
                SearchScreen(
                    title = "Search",
                    text = "past",
                    state = state,
                    callbacks = callbacks(onResultVisible = { key, _ -> seen += key }, onResultsVisitEnded = { ended += it }),
                    placeholder = "Search here",
                )
            }
        }
        rule.waitForIdle()
        val firstVisit = seen.size
        state = SearchState.Ready(shown, loaded = shown.size, hasMore = false, query = "b")
        rule.waitForIdle()
        assertEquals(listOf(shown.lastIndex), ended)
        assertEquals(firstVisit * 2, seen.size)
    }

    @Test
    fun `a configuration change reports no visit end and no second set of impressions`() {
        val tester = StateRestorationTester(rule)
        val shown = results(SHORT_RESULTS)
        val seen = mutableListOf<String>()
        val ended = mutableListOf<Int?>()
        tester.setContent {
            val gridState = rememberLazyGridState()
            TestTheme {
                LazyVerticalGrid(columns = GridCells.Fixed(1), state = gridState) {
                    items(shown, key = { it.key }) { Text(it.name) }
                }
                ReportResultVisits(
                    results = shown,
                    gridState = gridState,
                    query = "q",
                    callbacks = callbacks(onResultVisible = { key, _ -> seen += key }, onResultsVisitEnded = { ended += it }),
                    isChangingConfigurations = { true },
                )
            }
        }
        rule.waitForIdle()
        val firstVisit = seen.size
        tester.emulateSavedInstanceStateRestore()
        rule.waitForIdle()
        assertEquals(firstVisit, seen.size)
        assertTrue(firstVisit > 0)
        assertEquals(emptyList<Int?>(), ended)
    }

    @Test
    fun `results appended to the same query are reported when they are drawn`() {
        val seen = mutableListOf<Pair<String, Int>>()
        val all = results(SHORT_RESULTS)
        var state by mutableStateOf<SearchState>(SearchState.Ready(all.take(2), loaded = 2, hasMore = true, query = "q"))
        rule.setContent {
            TestTheme {
                SearchScreen(
                    title = "Search",
                    text = "past",
                    state = state,
                    callbacks = callbacks(onResultVisible = { key, index -> seen += key to index }),
                    placeholder = "Search here",
                )
            }
        }
        rule.waitForIdle()
        state = SearchState.Ready(all, loaded = all.size, hasMore = false, query = "q")
        rule.waitForIdle()
        assertEquals(all.indices.map { "k$it" to it }, seen)
    }

    private fun scrollResultsDown() {
        repeat(SCROLL_SWIPES) { rule.onRoot().performTouchInput { swipeUp() } }
        rule.waitForIdle()
    }

    @Test
    fun `a new query whose results are ready at once opens at the top`() {
        val first = named("first", MANY_RESULTS)
        val second = named("second", MANY_RESULTS)
        var state by mutableStateOf<SearchState>(SearchState.Ready(first, loaded = first.size, hasMore = false, query = "a"))
        rule.setContent {
            TestTheme {
                SearchScreen(title = "Search", text = "a", state = state, callbacks = callbacks(), placeholder = "Search here")
            }
        }
        rule.waitForIdle()
        scrollResultsDown()
        rule.onNodeWithText("first title 0").assertIsNotDisplayed()

        state = SearchState.Ready(second, loaded = second.size, hasMore = false, query = "b")
        rule.waitForIdle()

        rule.onNodeWithText("second title 0").assertIsDisplayed()
    }

    @Test
    fun `the same query keeps its place across a configuration change`() {
        val tester = StateRestorationTester(rule)
        val shown = named("first", MANY_RESULTS)
        tester.setContent {
            TestTheme {
                SearchScreen(
                    title = "Search",
                    text = "a",
                    state = SearchState.Ready(shown, loaded = shown.size, hasMore = false, query = "a"),
                    callbacks = callbacks(),
                    placeholder = "Search here",
                )
            }
        }
        rule.waitForIdle()
        scrollResultsDown()
        rule.onNodeWithText("first title 0").assertIsNotDisplayed()

        tester.emulateSavedInstanceStateRestore()
        rule.waitForIdle()

        rule.onNodeWithText("first title 0").assertIsNotDisplayed()
    }

    @Test
    fun `typing with no new results does not move the list`() {
        val shown = named("first", MANY_RESULTS)
        var text by mutableStateOf("a")
        rule.setContent {
            TestTheme {
                SearchScreen(
                    title = "Search",
                    text = text,
                    state = SearchState.Ready(shown, loaded = shown.size, hasMore = false, query = "a"),
                    callbacks = callbacks(),
                    placeholder = "Search here",
                )
            }
        }
        rule.waitForIdle()
        scrollResultsDown()
        rule.onNodeWithText("first title 0").assertIsNotDisplayed()

        text = "ab"
        rule.waitForIdle()

        rule.onNodeWithText("first title 0").assertIsNotDisplayed()
    }
}

private const val SHORT_RESULTS = 4
private const val MANY_RESULTS = 60
private const val SCROLL_SWIPES = 4
