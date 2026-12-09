package com.binge.designsystem.template

import androidx.compose.material3.Text
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithText
import com.binge.designsystem.testing.ShadowMeshSpecification
import com.binge.designsystem.testing.TestTheme
import com.binge.designsystem.testing.createTakeDownComposeRule
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** A page that passes `titleContent` shows it in the hero in place of the title's text, on the movie page and the series page. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = android.app.Application::class, shadows = [ShadowMeshSpecification::class], qualifiers = "w412dp-h900dp")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class MediaDetailTitleContentTest {
    @get:Rule
    val rule = createTakeDownComposeRule()

    @Test
    fun `the movie page draws the logo it was given`() {
        rule.setContent {
            TestTheme {
                MovieDetailScreen(
                    state = DetailState.Content(MediaDetail(title = "A film")),
                    callbacks = MediaDetailCallbacks(onBack = {}),
                    titleContent = { Text("LOGO") },
                )
            }
        }
        rule.onNodeWithText("LOGO").assertIsDisplayed()
    }

    @Test
    fun `the series page draws the logo it was given`() {
        rule.setContent {
            TestTheme {
                SeriesDetailScreen(
                    state = DetailState.Content(MediaDetail(title = "A show")),
                    series = null,
                    callbacks = MediaDetailCallbacks(onBack = {}),
                    seriesCallbacks = SeriesDetailCallbacks(onSelectSeason = {}),
                    titleContent = { Text("LOGO") },
                )
            }
        }
        rule.onNodeWithText("LOGO").assertIsDisplayed()
    }
}
