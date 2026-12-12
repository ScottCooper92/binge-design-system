package com.binge.designsystem.tv.template

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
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
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.binge.designsystem.testing.assertNoTextClipped
import com.binge.designsystem.testing.createTakeDownKeyboardComposeRule
import com.binge.designsystem.tv.theme.BingeTvTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * An open card with a role keeps the height it has without one: the synopsis gives up a line. The details are measured with no
 * role, then held to exactly that height with a role (and with a blank one), and `assertNoTextClipped` (a text's box against its
 * parents' bounds) must find the synopsis uncropped, at 1x, the TV font scale and 2x.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = android.app.Application::class, qualifiers = "w960dp-h540dp-television-xhdpi")
// Native graphics, because legacy graphics measures text at a pixel a character and nothing would wrap.
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class TvExpandingSynopsisRoleTest {
    @get:Rule
    val composeTestRule = createTakeDownKeyboardComposeRule()

    private var role by mutableStateOf<String?>(null)
    private var held by mutableStateOf<Dp?>(null)

    @Test
    fun `the synopsis is not cropped by a card held to its no-role height at 1x`() = check(1f)

    @Test
    fun `the synopsis is not cropped by a card held to its no-role height at the TV font scale`() = check(TV_FONT_SCALE)

    @Test
    fun `the synopsis is not cropped by a card held to its no-role height at 2x`() = check(LARGEST_FONT_SCALE)

    private fun check(fontScale: Float) {
        composeTestRule.setContent {
            CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, fontScale = fontScale)) {
                BingeTvTheme(reduceMotion = true) {
                    Box(Modifier.testTag(CARD).then(held?.let { Modifier.height(it) } ?: Modifier)) {
                        TvExpandingDetails(
                            item = TvHubItem(
                                key = "movie_1",
                                title = "Title",
                                posterUrl = null,
                                rating = 7.4f,
                                genres = listOf("Adventure", "Action"),
                                year = "2024",
                                overview = OVERVIEW,
                                role = role,
                            ),
                            certification = "PG-13",
                            metaWidth = META_WIDTH,
                        )
                    }
                }
            }
        }
        composeTestRule.waitForIdle()
        val noRole = composeTestRule.onNodeWithTag(CARD).getBoundsInRoot().let { it.bottom - it.top }
        held = noRole
        listOf("as The Hero", "").forEach { value ->
            role = value
            composeTestRule.waitForIdle()
            val height = composeTestRule.onNodeWithTag(CARD).getBoundsInRoot().let { it.bottom - it.top }
            assertEquals("the card with role \"$value\" is not as tall as without one", noRole, height)
            val checked = composeTestRule.assertNoTextClipped()
            assertTrue("only $checked text nodes were checked with role \"$value\"", checked >= MIN_CHECKED)
        }
    }

    private companion object {
        const val CARD = "card"
        const val TV_FONT_SCALE = 1.3f
        const val LARGEST_FONT_SCALE = 2f
        const val MIN_CHECKED = 3
        const val OVERVIEW =
            "A washed-up bounty hunter takes one last job, and the job takes the rest of what he had left to lose. " +
                "Pursued across three countries, he finds the only way out is back through everyone he left behind."
        val META_WIDTH = 420.dp
    }
}
