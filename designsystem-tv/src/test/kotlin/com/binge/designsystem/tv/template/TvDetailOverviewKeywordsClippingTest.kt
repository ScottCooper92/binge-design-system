package com.binge.designsystem.tv.template

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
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
 * The Details tab with a keyword row and a grid value far too long for two lines, through `assertNoTextClipped` (a text's box
 * against its parents' bounds, not `hasVisualOverflow`): at the TV font scale (1.3) and at 2.0.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = android.app.Application::class, qualifiers = "w960dp-h540dp-television-xhdpi")
// Native graphics, because legacy graphics measures text at a pixel a character and nothing would wrap.
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class TvDetailOverviewKeywordsClippingTest {
    @get:Rule
    val composeTestRule = createTakeDownKeyboardComposeRule()

    @get:Rule
    val imageLoaderRule = MainThreadImageLoaderRule()

    @get:Rule
    val leanback = LeanbackRule()

    @Test
    fun `the keyword row and a long value are not clipped at the TV font scale`() {
        show { atTvFontScale() }
        composeTestRule.assertNoTvTextClipped("the details tab with keywords", MIN_CHECKED)
    }

    @Test
    fun `the keyword row and a long value are not clipped at double font scale`() {
        show { Density(density, fontScale = LARGEST_FONT_SCALE) }
        composeTestRule.waitForIdle()
        val checked = composeTestRule.assertNoTextClipped()
        assertTrue("only $checked text nodes were checked for the details tab with keywords", checked >= MIN_CHECKED)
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
                                "Studio",
                                "Long Way Pictures, Northern Lights, Harbour Road Films, A Fourth Studio With A Very Long Name",
                                onClick = {},
                            ),
                        ),
                        keywordsLabel = "Keywords",
                        keywords = listOf(
                            "Road trip",
                            "Based on a novel by an author with a very long name",
                            "Heist",
                        ).map { TvKeyword(it) {} },
                    )
                }
            }
        }
    }

    private companion object {
        const val MIN_CHECKED = 4
        const val LARGEST_FONT_SCALE = 2f
    }
}
