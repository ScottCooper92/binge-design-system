package com.binge.designsystem.tv.template

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.binge.designsystem.testing.createTakeDownKeyboardComposeRule
import com.binge.designsystem.tv.theme.BingeTvTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

private const val WITH_ROLE = "with-role"
private const val BLANK_ROLE = "no-role-on-credits"
private const val PLATE = "plate"
private const val NO_ROLES_DETAILS = "details-no-roles"
private const val NO_ROLES_PLATE = "plate-no-roles"

/**
 * On a row of credits ([TvHubRow.roles]) the plate that stands in before the titles arrive is as tall as the open details, whether the
 * title has a role or not, so the row does not grow when the first title lands. A row that is not credits keeps the heights it had. At 1x,
 * 1.3x and 2x.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = android.app.Application::class, qualifiers = "w960dp-h540dp-television-xhdpi")
// Native graphics, because legacy graphics measures text at a pixel a character and nothing would wrap.
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class TvExpandingPlateRolesTest {
    @get:Rule
    val composeTestRule = createTakeDownKeyboardComposeRule()

    private val overview = "A synopsis long enough to run over its three lines, so that a card with a role gives one of them up. ".repeat(3)

    private fun item(role: String?) =
        TvHubItem(
            key = "k",
            title = "Title",
            posterUrl = null,
            rating = 7.5f,
            genres = listOf("Drama"),
            year = "2020",
            overview = overview,
            role = role,
        )

    private fun heights(fontScale: Float): Map<String, Float> {
        composeTestRule.setContent {
            CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, fontScale = fontScale)) {
                BingeTvTheme(reduceMotion = true) {
                    // Unbounded, so the five blocks keep their own heights however large the font and a tall stack is not squeezed.
                    Column(Modifier.wrapContentHeight(align = Alignment.Top, unbounded = true)) {
                        Box(Modifier.testTag(WITH_ROLE)) { TvExpandingDetails(item("as The Hero"), null, 320.dp, roles = true) }
                        Box(Modifier.testTag(BLANK_ROLE)) { TvExpandingDetails(item(null), null, 320.dp, roles = true) }
                        Box(Modifier.testTag(PLATE)) { TvExpandingDetailsPlate(320.dp, roles = true) }
                        Box(Modifier.testTag(NO_ROLES_DETAILS)) { TvExpandingDetails(item(null), null, 320.dp) }
                        Box(Modifier.testTag(NO_ROLES_PLATE)) { TvExpandingDetailsPlate(320.dp) }
                    }
                }
            }
        }
        composeTestRule.waitForIdle()
        return listOf(WITH_ROLE, BLANK_ROLE, PLATE, NO_ROLES_DETAILS, NO_ROLES_PLATE).associateWith {
            composeTestRule.onNodeWithTag(it).getUnclippedBoundsInRoot().let { b -> (b.bottom - b.top).value }
        }
    }

    private fun pinned(fontScale: Float) {
        val h = heights(fontScale)
        assertEquals("plate vs details with a role at $fontScale", h.getValue(WITH_ROLE), h.getValue(PLATE), 1f)
        assertEquals("plate vs details with no role on a credits row at $fontScale", h.getValue(BLANK_ROLE), h.getValue(PLATE), 1f)
        assertEquals("a row that is not credits at $fontScale", h.getValue(NO_ROLES_DETAILS), h.getValue(NO_ROLES_PLATE), 1f)
    }

    @Test
    fun `the plate on a credits row is as tall as the open details at 1x`() = pinned(1f)

    @Test
    fun `the plate on a credits row is as tall as the open details at 1_3x`() = pinned(1.3f)

    @Test
    fun `the plate on a credits row is as tall as the open details at 2x`() = pinned(2f)
}
