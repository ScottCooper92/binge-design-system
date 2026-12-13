package com.binge.designsystem.tv.template

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.binge.designsystem.testing.assertNoTextClipped
import com.binge.designsystem.testing.createTakeDownKeyboardComposeRule
import com.binge.designsystem.tv.testing.atTvFontScale
import com.binge.designsystem.tv.theme.BingeTvTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

private val NAMES = listOf("Kevin Feige Productions", "Walt Disney Pictures", "Metro-Goldwyn-Mayer")

/**
 * The name on a tile with no image, at the title page's tile size and the hub's, through `assertNoTextClipped` (the text's box against
 * its parents' bounds): at the TV font scale (1.3) and at 2.0, where a name may end in an ellipsis but the plate never crops it.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = android.app.Application::class, qualifiers = "w960dp-h1200dp-television-xhdpi")
// A tall window, so the stacked tiles are all on screen.
// Native graphics, because legacy graphics measures text at a pixel a character and nothing would wrap.
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class TvExpandingTileNameClippingTest {
    @get:Rule
    val composeTestRule = createTakeDownKeyboardComposeRule()

    @Test
    fun `a name on a large tile is not clipped at the TV font scale`() = check(LARGE_HEIGHT) { atTvFontScale() }

    @Test
    fun `a name on a large tile is not clipped at double font scale`() = check(LARGE_HEIGHT) { Density(density, fontScale = 2f) }

    @Test
    fun `a name on a hub tile is not clipped at the TV font scale`() = check(HUB_HEIGHT) { atTvFontScale() }

    @Test
    fun `a name on a hub tile is not clipped at double font scale`() = check(HUB_HEIGHT) { Density(density, fontScale = 2f) }

    private fun check(height: androidx.compose.ui.unit.Dp, density: Density.() -> Density) {
        composeTestRule.setContent {
            CompositionLocalProvider(LocalDensity provides LocalDensity.current.density()) {
                BingeTvTheme(reduceMotion = true) { Tiles(height) }
            }
        }
        composeTestRule.waitForIdle()
        val checked = composeTestRule.assertNoTextClipped()
        assertTrue("only $checked text nodes were checked", checked >= NAMES.size)
    }

    @Composable
    private fun Tiles(height: androidx.compose.ui.unit.Dp) {
        androidx.compose.foundation.layout.Column {
            NAMES.forEach { name ->
                TvExpandingTile(
                    TvHubItem(key = name, title = name, posterUrl = null, rating = null),
                    height * TILE_ASPECT,
                    height,
                    androidx.tv.material3.MaterialTheme.typography.titleMedium,
                )
            }
        }
    }

    private companion object {
        val LARGE_HEIGHT = 290.dp
        val HUB_HEIGHT = 180.dp
        const val TILE_ASPECT = 16f / 9f
    }
}
