package com.binge.designsystem.tv.template

import android.app.Application
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.Density
import com.binge.designsystem.testing.createTakeDownKeyboardComposeRule
import com.binge.designsystem.tv.testing.LeanbackRule
import com.binge.designsystem.tv.testing.MainThreadImageLoaderRule
import com.binge.designsystem.tv.theme.BingeTvTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * The focused episode's rating and facts row is drawn whole at a large font: under a 1.5x or 2x font the page has less height than the
 * copy asked for, and it is the synopsis that gives lines up. Clipping is read from the node's own bounds against its size, never from
 * `hasVisualOverflow`, which reads true for text that is merely ellipsized.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = Application::class, qualifiers = "w960dp-h540dp-television-xhdpi")
class TvDetailEpisodeCopyClippingTest {
    @get:Rule
    val composeTestRule = createTakeDownKeyboardComposeRule()

    /** Coil writes painter state off the composition thread, which can kill this run. */
    @get:Rule
    val imageLoaderRule = MainThreadImageLoaderRule()

    @get:Rule
    val leanback = LeanbackRule()

    private val episodes =
        (1..3).map { number ->
            TvDetailEpisode(
                key = number,
                seasonNumber = 1,
                episodeNumber = number,
                stillUrl = null,
                badge = number.toString(),
                title = "Episode $number",
                overview = "A washed-up bounty hunter takes one last job, and the job takes the rest of what he had left to lose. " +
                    "It goes wrong in the first hour, and keeps going wrong after that.",
                rating = 7.5f,
                facts = listOf("2022", "54 min"),
            )
        }

    @Composable
    private fun Tab(fontScale: Float) {
        val density = LocalDensity.current
        CompositionLocalProvider(LocalDensity provides Density(density.density, fontScale)) {
            BingeTvTheme {
                Box(Modifier.fillMaxSize()) {
                    TvDetailEpisodes(
                        title =
                            TvDetailTitle(
                                title = "The Long Way Home",
                                logoUrl = null,
                                backdropUrl = null,
                                overview = "A washed-up bounty hunter takes one last job.",
                                genres = listOf("Drama", "Thriller"),
                                facts = listOf("2022–present", "3 seasons"),
                                rating = 8.1f,
                                certification = "15",
                            ),
                        seasons = listOf(TvDetailSeason(number = 1, name = "Season 1", episodeCount = "3 episodes")),
                        currentSeason = "1",
                        onSeasonChange = {},
                        episodes = episodes,
                        onEpisodeClick = {},
                    )
                }
            }
        }
    }

    private fun assertFactsRowDrawnWhole(fontScale: Float) {
        composeTestRule.setContent { Tab(fontScale) }
        composeTestRule.waitForIdle()

        val facts = composeTestRule.onNode(hasText("54 min", substring = true)).fetchSemanticsNode()
        val root = composeTestRule.onRoot().fetchSemanticsNode()
        val drawn = facts.boundsInRoot
        // Whole: the visible part is as tall as the text itself, and it ends above the screen's bottom edge.
        assertEquals("the facts row is clipped at font scale $fontScale", facts.size.height.toFloat(), drawn.height, 1f)
        assertTrue("the facts row runs off the bottom at font scale $fontScale", drawn.bottom <= root.size.height + 1f)
        composeTestRule.onNodeWithText("Episode 1").assertExists()
    }

    @Test
    fun `the facts row is drawn whole at the default font`() = assertFactsRowDrawnWhole(1f)

    @Test
    fun `the facts row is drawn whole at 1_5x`() = assertFactsRowDrawnWhole(1.5f)

    @Test
    fun `the facts row is drawn whole at 2x`() = assertFactsRowDrawnWhole(2f)
}
