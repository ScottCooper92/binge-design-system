package com.binge.designsystem.tv.template

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.binge.designsystem.testing.assertNoTextClipped
import com.binge.designsystem.testing.createTakeDownKeyboardComposeRule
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
 * The details under an open card with a role line, with a role far too long for one line, through `assertNoTextClipped` (text's box
 * against its parents' bounds, not `hasVisualOverflow`): at the TV font scale (1.3) and at 2.0.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = android.app.Application::class, qualifiers = "w960dp-h540dp-television-xhdpi")
// Native graphics, because legacy graphics measures text at a pixel a character and nothing would wrap.
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class TvExpandingRoleClippingTest {
    @get:Rule
    val composeTestRule = createTakeDownKeyboardComposeRule()

    @Test
    fun `a long role is not clipped at 1x`() {
        show { Density(density, fontScale = 1f) }
        composeTestRule.waitForIdle()
        val checked = composeTestRule.assertNoTextClipped()
        assertTrue("only $checked text nodes were checked for the open card with a role", checked >= MIN_CHECKED)
    }

    @Test
    fun `a long role is not clipped at the TV font scale`() {
        show { atTvFontScale() }
        composeTestRule.assertNoTvTextClipped("the open card with a role", MIN_CHECKED)
    }

    @Test
    fun `a long role is not clipped at double font scale`() {
        show { Density(density, fontScale = LARGEST_FONT_SCALE) }
        composeTestRule.waitForIdle()
        val checked = composeTestRule.assertNoTextClipped()
        assertTrue("only $checked text nodes were checked for the open card with a role", checked >= MIN_CHECKED)
    }

    @Test
    fun `the details are as tall with a role or a blank role, or none on a row of credits`() {
        var role by mutableStateOf<String?>("as The Hero")
        var roles by mutableStateOf(false)
        composeTestRule.setContent {
            BingeTvTheme(reduceMotion = true) {
                androidx.compose.foundation.layout
                    .Box(Modifier.testTag(DETAILS)) { Details(role, roles) }
            }
        }

        fun height() = composeTestRule.onNodeWithTag(DETAILS).getBoundsInRoot().let { it.bottom - it.top }
        val withRole = height()
        role = ""
        composeTestRule.waitForIdle()
        assertTrue("blank role height ${height()} != $withRole", height() == withRole)
        role = null
        roles = true
        composeTestRule.waitForIdle()
        assertTrue("no role height ${height()} != $withRole", height() == withRole)
    }

    @androidx.compose.runtime.Composable
    private fun Details(role: String?, roles: Boolean) {
        TvExpandingDetails(
            item = TvHubItem(
                key = "movie_1",
                title = "Title",
                posterUrl = null,
                rating = 7.4f,
                overview = "A short synopsis.",
                role = role,
            ),
            certification = null,
            metaWidth = META_WIDTH,
            roles = roles,
        )
    }

    private fun show(density: Density.() -> Density) {
        composeTestRule.setContent {
            CompositionLocalProvider(LocalDensity provides LocalDensity.current.density()) {
                BingeTvTheme(reduceMotion = true) {
                    TvExpandingDetails(
                        item = TvHubItem(
                            key = "movie_1",
                            title = "Title",
                            posterUrl = null,
                            rating = 7.4f,
                            genres = listOf("Adventure", "Action"),
                            year = "2024",
                            overview = "A washed-up bounty hunter takes one last job, and it takes the rest of what he had left.",
                            role = "as The Hero, a washed-up bounty hunter who is also the narrator of a long story",
                        ),
                        certification = "PG-13",
                        metaWidth = META_WIDTH,
                    )
                }
            }
        }
    }

    private companion object {
        const val MIN_CHECKED = 3
        const val DETAILS = "details"
        const val LARGEST_FONT_SCALE = 2f
        val META_WIDTH = 420.dp
    }
}
