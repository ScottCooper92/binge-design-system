package com.binge.designsystem.tv.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.width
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

/** The meta line's scores take no height and no focus of their own, so scores that land late leave the hero where it was. */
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
        setContent(WIDE)

        assertEquals(heightOf(PLAIN), heightOf(SCORED))
    }

    @Test
    fun `scores that do not fit beside the badges are dropped, and the height still holds`() {
        setContent(NARROW)

        assertEquals(heightOf(PLAIN), heightOf(SCORED))
    }

    @Test
    fun `the scored line is no wider than the width it is given`() {
        setContent(NARROW)

        assertTrue(composeTestRule.onNodeWithTag(SCORED).getBoundsInRoot().let { it.right - it.left } <= NARROW)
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

    /** The same line twice, with and without scores, so one composition compares them. */
    private fun setContent(width: Dp) {
        composeTestRule.setContent {
            BingeTvTheme {
                Column {
                    Meta(PLAIN, width, emptyList())
                    Meta(SCORED, width, scores)
                }
            }
        }
        composeTestRule.waitForIdle()
    }

    @androidx.compose.runtime.Composable
    private fun Meta(
        tag: String,
        width: Dp,
        scores: List<ExternalScore>,
    ) {
        TvExpandingMeta(
            genres = listOf("Drama", "Thriller"),
            trailingFacts = listOf("2024", "2h 11m"),
            rating = 8.1f,
            certification = "12A",
            modifier = Modifier.width(width).testTag(tag),
            scores = scores,
        )
    }

    private companion object {
        const val PLAIN = "plain"
        const val SCORED = "scored"
        val WIDE = 700.dp
        val NARROW = 260.dp
    }
}
