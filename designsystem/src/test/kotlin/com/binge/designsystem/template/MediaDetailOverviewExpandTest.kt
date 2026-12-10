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

/** Expanding a collapsed overview reaches the app's `onExpandOverview` once, on the movie page and on the series page built on it; collapsing it again does not. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = android.app.Application::class, shadows = [ShadowMeshSpecification::class], qualifiers = "w412dp-h900dp")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class MediaDetailOverviewExpandTest {
    @get:Rule
    val rule = createTakeDownComposeRule()

    private val longOverview = List(OVERVIEW_SENTENCES) { "A long sentence about a film that fills the collapsed lines." }.joinToString(" ")

    private fun expandAndCollapse(onExpandOverview: () -> Unit, series: Boolean) {
        val state = DetailState.Content(MediaDetail(title = "A title", overview = longOverview))
        val callbacks = MediaDetailCallbacks(onBack = {}, onExpandOverview = onExpandOverview)
        var more = ""
        var less = ""
        rule.setContent {
            more = stringResource(R.string.detail_show_more)
            less = stringResource(R.string.detail_show_less)
            TestTheme {
                if (series) {
                    SeriesDetailScreen(state, null, callbacks, SeriesDetailCallbacks(onSelectSeason = {}))
                } else {
                    MovieDetailScreen(state, callbacks)
                }
            }
        }
        rule.onNodeWithText(more).performClick()
        rule.onNodeWithText(less).performClick()
    }

    @Test
    fun `expanding the movie page's overview is reported once and collapsing it is not`() {
        var expands = 0
        expandAndCollapse({ expands++ }, series = false)
        assertEquals(1, expands)
    }

    @Test
    fun `expanding the series page's overview is reported`() {
        var expands = 0
        expandAndCollapse({ expands++ }, series = true)
        assertEquals(1, expands)
    }

    private companion object {
        const val OVERVIEW_SENTENCES = 12
    }
}
