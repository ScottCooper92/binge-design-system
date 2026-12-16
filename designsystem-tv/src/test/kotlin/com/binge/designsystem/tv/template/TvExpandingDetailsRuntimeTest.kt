package com.binge.designsystem.tv.template

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.binge.designsystem.testing.createTakeDownKeyboardComposeRule
import com.binge.designsystem.tv.theme.BingeTvTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** The open card's details line draws the year, then the runtime, and drops the genres before either when it runs short of room. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = android.app.Application::class, qualifiers = "w960dp-h540dp-television-xhdpi")
// Native graphics, because legacy graphics measures text at a pixel a character and nothing would wrap.
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class TvExpandingDetailsRuntimeTest {
    @get:Rule
    val rule = createTakeDownKeyboardComposeRule()

    private fun show(item: TvHubItem, fontScale: Float = 1f) {
        rule.setContent {
            CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, fontScale = fontScale)) {
                BingeTvTheme(reduceMotion = true) {
                    TvExpandingDetails(item = item, certification = null, metaWidth = META_WIDTH)
                }
            }
        }
        rule.waitForIdle()
    }

    private fun item(
        genres: List<String> = listOf("Drama"),
        year: String? = "2024",
        runtimeMinutes: Int? = null,
    ) = TvHubItem(
        key = "movie_1",
        title = "Title",
        posterUrl = null,
        rating = null,
        genres = genres,
        year = year,
        runtimeMinutes = runtimeMinutes,
    )

    @Test
    fun `a year and a runtime read after the genres`() {
        show(item(runtimeMinutes = 108))
        rule.onNodeWithText("Drama  ·  2024  ·  1h 48m").assertIsDisplayed()
    }

    @Test
    fun `a runtime under an hour reads in minutes alone`() {
        show(item(runtimeMinutes = 8))
        rule.onNodeWithText("Drama  ·  2024  ·  8m").assertIsDisplayed()
    }

    @Test
    fun `a year alone reads as it did`() {
        show(item())
        rule.onNodeWithText("Drama  ·  2024").assertIsDisplayed()
    }

    @Test
    fun `neither a year nor a runtime leaves the genres alone`() {
        show(item(year = null))
        rule.onNodeWithText("Drama").assertIsDisplayed()
    }

    @Test
    fun `a runtime with no year follows the genres`() {
        show(item(year = null, runtimeMinutes = 108))
        rule.onNodeWithText("Drama  ·  1h 48m").assertIsDisplayed()
    }

    @Test
    fun `long genres at a large font give way before the year and the runtime`() {
        show(
            item(genres = listOf("Science Fiction", "Documentary", "Adventure"), runtimeMinutes = 108),
            fontScale = LARGEST_FONT_SCALE,
        )
        rule.onAllNodes(hasText("2024  ·  1h 48m", substring = true)).assertCountEquals(1)
        rule.onAllNodes(hasText("Adventure", substring = true)).assertCountEquals(0)
    }

    private companion object {
        val META_WIDTH = 480.dp
        const val LARGEST_FONT_SCALE = 2f
    }
}
