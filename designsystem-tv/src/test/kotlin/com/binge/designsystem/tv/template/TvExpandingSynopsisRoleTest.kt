package com.binge.designsystem.tv.template

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.Density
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
 * An open card with a role draws the meta line and the role line, and no synopsis. A blank role is as tall as one with words, so a row
 * of credits keeps one height; both are shorter than the card with no role. Nothing is clipped, at 1x, the TV font scale and 2x.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = android.app.Application::class, qualifiers = "w960dp-h540dp-television-xhdpi")
// Native graphics, because legacy graphics measures text at a pixel a character and nothing would wrap.
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class TvExpandingSynopsisRoleTest {
    @get:Rule
    val composeTestRule = createTakeDownKeyboardComposeRule()

    private var role by mutableStateOf<String?>(null)

    @Test
    fun `a role card drops the synopsis and keeps the meta line, whole at 1x`() = check(1f)

    @Test
    fun `a role card drops the synopsis and keeps the meta line, whole at the TV font scale`() = check(TV_FONT_SCALE)

    @Test
    fun `a role card drops the synopsis and keeps the meta line, whole at 2x`() = check(LARGEST_FONT_SCALE)

    private fun check(fontScale: Float) {
        composeTestRule.setContent {
            CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, fontScale = fontScale)) {
                BingeTvTheme(reduceMotion = true) {
                    Box(Modifier.testTag(CARD)) {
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

        fun height() = composeTestRule.onNodeWithTag(CARD).getBoundsInRoot().let { it.bottom - it.top }
        val noRole = height()
        composeTestRule.onNodeWithText("A washed-up", substring = true).assertExists()
        role = "as The Hero"
        composeTestRule.waitForIdle()
        val withRole = height()
        assertTrue("a role card $withRole is not shorter than one with a synopsis $noRole", withRole < noRole)
        composeTestRule.onNodeWithText("A washed-up", substring = true).assertDoesNotExist()
        composeTestRule.onNodeWithText("Adventure", substring = true).assertExists()
        composeTestRule.onNodeWithText("2024", substring = true).assertExists()
        composeTestRule.onNodeWithText("PG-13").assertExists()
        composeTestRule.onNodeWithText("as The Hero").assertExists()
        val checked = composeTestRule.assertNoTextClipped()
        assertTrue("only $checked text nodes were checked", checked >= MIN_CHECKED)
        role = ""
        composeTestRule.waitForIdle()
        assertEquals("a blank role is not as tall as one with words", withRole, height())
        composeTestRule.onNodeWithText("A washed-up", substring = true).assertDoesNotExist()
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
