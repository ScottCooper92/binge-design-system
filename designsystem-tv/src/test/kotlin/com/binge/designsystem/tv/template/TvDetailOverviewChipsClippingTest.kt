package com.binge.designsystem.tv.template

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import com.binge.designsystem.component.ExternalScore
import com.binge.designsystem.component.ExternalScoreKind
import com.binge.designsystem.testing.assertNoTextClipped
import com.binge.designsystem.testing.createTakeDownKeyboardComposeRule
import com.binge.designsystem.tv.catalog.DetailSampleTitle
import com.binge.designsystem.tv.component.TvInfoGroup
import com.binge.designsystem.tv.testing.LeanbackRule
import com.binge.designsystem.tv.testing.MainThreadImageLoaderRule
import com.binge.designsystem.tv.testing.assertNoTvTextClipped
import com.binge.designsystem.tv.testing.atTvFontScale
import com.binge.designsystem.tv.theme.BingeTvTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * The Details tab in [TvDetailOverviewLayout.Chips] with a score row, both chip rows and a fact far too long for two lines, through
 * `assertNoTextClipped` (a text's box against its parents' bounds, not `hasVisualOverflow`): at the TV font scale (1.3) and at 2.0.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = android.app.Application::class, qualifiers = "w960dp-h540dp-television-xhdpi")
// Native graphics, because legacy graphics measures text at a pixel a character and nothing would wrap.
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class TvDetailOverviewChipsClippingTest {
    @get:Rule
    val composeTestRule = createTakeDownKeyboardComposeRule()

    @get:Rule
    val imageLoaderRule = MainThreadImageLoaderRule()

    @get:Rule
    val leanback = LeanbackRule()

    @Test
    fun `the chips layout is not clipped at the TV font scale`() {
        show { atTvFontScale() }
        composeTestRule.assertNoTvTextClipped("the chips layout", MIN_CHECKED)
    }

    @Test
    fun `the chips layout is not clipped at double font scale`() {
        show { Density(density, fontScale = LARGEST_FONT_SCALE) }
        composeTestRule.waitForIdle()
        val checked = composeTestRule.assertNoTextClipped()
        assertTrue("only $checked text nodes were checked for the chips layout", checked >= MIN_CHECKED)
    }

    private fun show(density: Density.() -> Density) {
        composeTestRule.setContent {
            CompositionLocalProvider(LocalDensity provides LocalDensity.current.density()) {
                BingeTvTheme(reduceMotion = true) {
                    TvDetailOverview(
                        title = DetailSampleTitle,
                        infoGroups = listOf(
                            TvInfoGroup("Status", "Released"),
                            TvInfoGroup(
                                "Production",
                                "Long Way Pictures, Northern Lights, Harbour Road Films, A Fourth Studio With A Long Name",
                            ),
                        ),
                        layout = TvDetailOverviewLayout.Chips,
                        scores = listOf(
                            ExternalScore(ExternalScoreKind.CriticsFresh, "92%", "Critics 92 percent"),
                            ExternalScore(ExternalScoreKind.Audience, "88%", "Audience 88 percent"),
                            ExternalScore(ExternalScoreKind.Imdb, "8.1", "IMDb 8.1"),
                        ),
                        genresLabel = "Genres",
                        genres = listOf("Drama", "Thriller").map { TvKeyword(it) {} },
                        keywordsLabel = "Keywords",
                        keywords = listOf("Road trip", "Based on a novel by an author with a very long name").map { TvKeyword(it) {} },
                    )
                }
            }
        }
    }

    private companion object {
        const val MIN_CHECKED = 6
        const val LARGEST_FONT_SCALE = 2f
    }
}
