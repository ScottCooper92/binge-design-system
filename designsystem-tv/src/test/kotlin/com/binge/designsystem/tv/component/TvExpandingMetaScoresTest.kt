package com.binge.designsystem.tv.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.binge.designsystem.component.ExternalScore
import com.binge.designsystem.component.ExternalScoreKind
import com.binge.designsystem.testing.createTakeDownKeyboardComposeRule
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
 * The meta line's scores take no height and no focus of their own, so scores that land late leave the hero where it was, and they
 * stay inside the width the line is given whether or not the badges before them are there.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = android.app.Application::class, qualifiers = "w960dp-h540dp-television-xhdpi")
class TvExpandingMetaScoresTest {
    @get:Rule
    val composeTestRule = createTakeDownKeyboardComposeRule()

    @get:Rule
    val imageLoaderRule = MainThreadImageLoaderRule()

    private val scores = listOf(
        ExternalScore(ExternalScoreKind.CriticsFresh, "92%", "Critics 92 percent"),
        ExternalScore(ExternalScoreKind.Audience, "88%", "Audience 88 percent"),
        ExternalScore(ExternalScoreKind.Imdb, "8.1", "IMDb 8.1"),
    )

    @Test
    fun `scores leave the line's height unchanged`() {
        setTwoLines(WIDE)

        assertEquals(heightOf(PLAIN), heightOf(SCORED))
    }

    @Test
    fun `scores that do not fit beside the badges are dropped, and the height still holds`() {
        setTwoLines(NARROW)

        assertEquals(heightOf(PLAIN), heightOf(SCORED))
    }

    @Test
    fun `every shown score ends inside the width, with badges`() {
        setLine(NARROW, rating = 8.1f, certification = "12A")

        assertScoresInside(NARROW)
    }

    @Test
    fun `no badges, 260dp - every shown score ends inside the width`() = noBadgesInside(260.dp)

    @Test
    fun `no badges, 330dp - every shown score ends inside the width`() = noBadgesInside(330.dp)

    @Test
    fun `no badges, 400dp - every shown score ends inside the width`() = noBadgesInside(400.dp)

    @Test
    fun `no badges, 520dp - every shown score ends inside the width`() = noBadgesInside(520.dp)

    @Test
    fun `with nothing before them the first score starts at the left edge`() {
        setLine(WIDE, rating = null, certification = null, genres = emptyList(), trailing = emptyList())

        val first = composeTestRule.onAllNodesWithContentDescription(scores.first().contentDescription).onFirst().getBoundsInRoot()
        assertEquals(0.dp, first.left)
    }

    /** The facts fill what the scores leave: the case where a badge gap that is not there would push the last score out. */
    private fun noBadgesInside(width: Dp) {
        setLine(width, rating = null, certification = null)
        assertScoresInside(width)
    }

    private fun assertScoresInside(width: Dp) {
        for (score in scores) {
            val nodes = composeTestRule.onAllNodesWithContentDescription(score.contentDescription).fetchSemanticsNodes()
            if (nodes.isEmpty()) continue
            val right = composeTestRule
                .onAllNodesWithContentDescription(score.contentDescription)
                .onFirst()
                .getBoundsInRoot()
                .right
            assertTrue("${score.contentDescription} ends at $right, past $width", right <= width)
        }
    }

    @Test
    fun `scores with no badges end inside the width they are given`() {
        composeTestRule.setContent {
            BingeTvTheme {
                TvExpandingMeta(
                    genres = listOf("Drama", "Thriller"),
                    trailingFacts = listOf("2024", "2h 11m"),
                    rating = null,
                    certification = null,
                    modifier = Modifier.width(NARROW).testTag(SCORED),
                    scores = scores,
                )
            }
        }
        composeTestRule.waitForIdle()

        // The measuring pass leaves a copy of each score at the origin, so the placed one is the rightmost.
        val nodes = composeTestRule.onAllNodesWithContentDescription("IMDb 8.1", useUnmergedTree = true)
        val right = (0 until nodes.fetchSemanticsNodes().size).maxOf { nodes[it].getBoundsInRoot().right }
        assertTrue(right <= NARROW)
    }

    private fun heightOf(tag: String): Dp = composeTestRule.onNodeWithTag(tag).getBoundsInRoot().let { it.bottom - it.top }

    /** The same line twice, with and without scores, so one composition compares their heights. */
    private fun setTwoLines(width: Dp) {
        composeTestRule.setContent {
            BingeTvTheme {
                Column {
                    Meta(PLAIN, width, emptyList(), 8.1f, "12A", GENRES, TRAILING)
                    Meta(SCORED, width, scores, 8.1f, "12A", GENRES, TRAILING)
                }
            }
        }
        composeTestRule.waitForIdle()
    }

    private fun setLine(
        width: Dp,
        rating: Float?,
        certification: String?,
        genres: List<String> = GENRES,
        trailing: List<String> = TRAILING,
    ) {
        composeTestRule.setContent {
            BingeTvTheme { Meta(SCORED, width, scores, rating, certification, genres, trailing) }
        }
        composeTestRule.waitForIdle()
    }

    @Composable
    private fun Meta(
        tag: String,
        width: Dp,
        scores: List<ExternalScore>,
        rating: Float?,
        certification: String?,
        genres: List<String>,
        trailing: List<String>,
    ) {
        TvExpandingMeta(
            genres = genres,
            trailingFacts = trailing,
            rating = rating,
            certification = certification,
            modifier = Modifier.width(width).testTag(tag),
            scores = scores,
        )
    }

    private companion object {
        const val PLAIN = "plain"
        const val SCORED = "scored"
        val GENRES = listOf("Drama", "Thriller")
        val TRAILING = listOf("2024", "2h 11m")
        val WIDE = 700.dp
        val NARROW = 260.dp
    }
}
