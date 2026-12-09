package com.binge.designsystem.template

import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import com.binge.designsystem.component.EpisodeRow
import com.binge.designsystem.component.SeasonRow
import com.binge.designsystem.testing.ShadowMeshSpecification
import com.binge.designsystem.testing.TestTheme
import com.binge.designsystem.testing.createTakeDownComposeRule
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** A series page opens its season sheet full height unless [SeriesDetail.pickerOpensAtPeek], which opens it part-way so the page shows behind. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = android.app.Application::class, shadows = [ShadowMeshSpecification::class], qualifiers = "w412dp-h900dp")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class SeriesSeasonPickerPeekTest {
    @get:Rule
    val rule = createTakeDownComposeRule()

    private fun openPicker(peek: Boolean) {
        rule.setContent {
            TestTheme {
                SeriesDetailScreen(
                    state = DetailState.Content(MediaDetail(title = "A show")),
                    series =
                        SeriesDetail(
                            seasons = (1..SEASONS).map { SeasonRow(number = it, label = "Season $it", subtitle = "", key = "$it") },
                            selectedSeason = 1,
                            episodes = EpisodesState.Ready(listOf(EpisodeRow(number = 1, name = "Pilot", stillUrl = null))),
                            episodesTitle = "Episodes",
                            pickerOpensAtPeek = peek,
                        ),
                    callbacks = MediaDetailCallbacks(onBack = {}),
                    seriesCallbacks = SeriesDetailCallbacks(onSelectSeason = {}),
                )
            }
        }
        rule.onNodeWithText("Season 1").performClick()
        rule.waitForIdle()
    }

    private fun firstRowTop() = rule.onNodeWithText("Season 2").getUnclippedBoundsInRoot().top

    @Test
    fun `the sheet opens full height by default`() {
        openPicker(peek = false)
        assertTrue(firstRowTop() < HALF_SCREEN)
    }

    @Test
    fun `the sheet opens part-way when asked`() {
        openPicker(peek = true)
        assertTrue(firstRowTop() > HALF_SCREEN)
    }

    private companion object {
        const val SEASONS = 12
        val HALF_SCREEN = 450.dp
    }
}
