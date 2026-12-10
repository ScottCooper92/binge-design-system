package com.binge.designsystem.template

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import com.binge.designsystem.LocalPaneInnerEdge
import com.binge.designsystem.PaneEdge
import com.binge.designsystem.component.FilterChipItem
import com.binge.designsystem.component.LogRowEntry
import com.binge.designsystem.component.LogRowLevel
import com.binge.designsystem.component.MediaResult
import com.binge.designsystem.component.MediaResultKind
import com.binge.designsystem.testing.TestTheme
import com.binge.designsystem.testing.createTakeDownComposeRule
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

private const val TOLERANCE = 1f
private const val WINDOW_INSET = 16f
private const val INNER_INSET = 8f

/**
 * The bodies of the search and log reader screens pad by the same pane-aware edge as their headers: beside another pane the
 * shared edge gets the inner inset instead of the window's.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = android.app.Application::class, qualifiers = "w412dp-h900dp")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class SearchAndLogReaderPaneTest {
    @get:Rule
    val rule = createTakeDownComposeRule()

    private val callbacks = SearchCallbacks({}, {}, {}, {}, {}, {}, {})

    private fun recents() =
        @Composable {
            SearchScreen(
                title = "Search",
                text = "",
                state = SearchState.Idle(listOf("severance")),
                callbacks = callbacks,
                placeholder = "Search here",
                recentsTitle = "Recents",
            )
        }

    private fun results() =
        @Composable {
            val rows = List(2) { MediaResult("k$it", MediaResultKind.Poster, null, "Result $it", "Movie", rating = 7f, meta = "Drama") }
            SearchScreen(
                title = "Search",
                text = "past",
                state = SearchState.Ready(rows, loaded = 2, hasMore = false),
                callbacks = callbacks,
                placeholder = "Search here",
            )
        }

    private fun collapsingTitle() =
        @Composable {
            SearchScreen(
                title = "Find something",
                text = "",
                state = SearchState.Idle(listOf("severance")),
                callbacks = callbacks,
                placeholder = "Search here",
                titleCollapses = true,
            )
        }

    private fun log() =
        @Composable {
            LogReaderScreen(
                title = "Logs",
                levels = listOf(FilterChipItem("All")),
                selected = 0,
                query = "",
                state =
                    LogReaderState.Ready(
                        rows = List(
                            2,
                        ) { LogRowEntry("r$it", null, "2026-09-29T21:14:07.000Z", LogRowLevel.Error, "Sonarr", "Unreachable $it", null) },
                        hasMore = false,
                    ),
                callbacks = LogReaderCallbacks({}, {}, {}, {}, {}),
            )
        }

    private fun assertPaneMovesBodyIn(text: String, content: () -> @Composable () -> Unit) {
        var edge by mutableStateOf<PaneEdge?>(null)
        val body = content()
        rule.setContent { TestTheme { CompositionLocalProvider(LocalPaneInnerEdge provides edge) { body() } } }
        rule.waitForIdle()
        val alone = rule
            .onAllNodesWithText(text)
            .onFirst()
            .getBoundsInRoot()
            .left
        edge = PaneEdge.Start
        rule.waitForIdle()
        val beside = rule
            .onAllNodesWithText(text)
            .onFirst()
            .getBoundsInRoot()
            .left
        assertEquals(WINDOW_INSET - INNER_INSET, alone.value - beside.value, TOLERANCE)
    }

    @Test
    fun `the recent searches start at the inner inset beside another pane`() = assertPaneMovesBodyIn("Recents", ::recents)

    @Test
    fun `the results start at the inner inset beside another pane`() = assertPaneMovesBodyIn("Result 0", ::results)

    @Test
    fun `the collapsing title starts at the inner inset beside another pane`() = assertPaneMovesBodyIn("Find something", ::collapsingTitle)

    @Test
    fun `the log rows start at the inner inset beside another pane`() = assertPaneMovesBodyIn("Unreachable 0", ::log)
}
