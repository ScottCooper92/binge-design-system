package com.binge.designsystem.tv.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.onAllNodesWithContentDescription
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
    fun `no badges and facts that fill the line - the last score still ends inside the width`() {
        val long = listOf("A very long fact that takes every pixel the scores leave it, and then some more")
        setLine(WIDE, rating = null, certification = null, genres = emptyList(), trailing = long)

        assertScoresInside(WIDE)
    }

    @Test
    fun `with nothing before them the first score starts at the left edge`() {
        setLine(WIDE, rating = null, certification = null, genres = emptyList(), trailing = emptyList())

        // Measuring leaves an unplaced copy of each score at the origin, so read every match, not the first.
        val lefts = boundsOf(scores.first()).map { it.left }
        assertTrue("Expected every copy at the left edge, was $lefts", lefts.isNotEmpty() && lefts.all { it == 0.dp })
    }

    /** The facts fill what the scores leave: the case where a badge gap that is not there would push the last score out. */
    private fun noBadgesInside(width: Dp) {
        setLine(width, rating = null, certification = null)
        assertScoresInside(width)
    }

    /** The bounds of every node that reads as [score]: the placed one and the copy measuring leaves at the origin. */
    private fun boundsOf(score: ExternalScore): List<androidx.compose.ui.unit.DpRect> {
        val matches = composeTestRule.onAllNodesWithContentDescription(score.contentDescription)
        return matches.fetchSemanticsNodes().indices.map { matches[it].getBoundsInRoot() }
    }

    private fun assertScoresInside(width: Dp) {
        for (score in scores) {
            // The rightmost match, which is the placed score: the measuring copy sits at the origin and always fits.
            val right = boundsOf(score).maxOfOrNull { it.right } ?: continue
            assertTrue("${score.contentDescription} ends at $right, past $width", right <= width)
        }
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
