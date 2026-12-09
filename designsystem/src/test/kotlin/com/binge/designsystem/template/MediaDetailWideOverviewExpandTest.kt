package com.binge.designsystem.template

import androidx.compose.ui.res.stringResource
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.binge.designsystem.R
import com.binge.designsystem.testing.ShadowMeshSpecification
import com.binge.designsystem.testing.TestTheme
import com.binge.designsystem.testing.createTakeDownComposeRule
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** At an expanded width the synopsis is in the cinematic header, and opening it reaches `onExpandOverview` as the single column's expansion does. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = android.app.Application::class, shadows = [ShadowMeshSpecification::class], qualifiers = "w1000dp-h900dp")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class MediaDetailWideOverviewExpandTest {
    @get:Rule
    val rule = createTakeDownComposeRule()

    private val longOverview = List(OVERVIEW_SENTENCES) { "A long sentence about a film that fills the collapsed lines." }.joinToString(" ")

    private fun openSynopsis(series: Boolean): Int {
        var expands = 0
        val state = DetailState.Content(MediaDetail(title = "A title", overview = longOverview))
        val callbacks = MediaDetailCallbacks(onBack = {}, onExpandOverview = { expands++ })
        var more = ""
        rule.setContent {
            more = stringResource(R.string.detail_show_more)
            TestTheme {
                if (series) {
                    SeriesDetailScreen(state, null, callbacks, SeriesDetailCallbacks(onSelectSeason = {}))
                } else {
                    MovieDetailScreen(state, callbacks)
                }
            }
        }
        rule.onNodeWithText(more).performClick()
        return expands
    }

    @Test
    fun `opening the movie page's wide synopsis is reported`() = assertEquals(1, openSynopsis(series = false))

    @Test
    fun `opening the series page's wide synopsis is reported`() = assertEquals(1, openSynopsis(series = true))

    private companion object {
        const val OVERVIEW_SENTENCES = 12
    }
}
