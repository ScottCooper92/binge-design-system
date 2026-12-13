package com.binge.designsystem.tv.template

import android.app.Application
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.Density
import com.binge.designsystem.testing.assertNoTextClipped
import com.binge.designsystem.testing.createTakeDownKeyboardComposeRule
import com.binge.designsystem.tv.focus.rememberTvOverlayCloser
import com.binge.designsystem.tv.nav.LocalTvHostedAsOverlay
import com.binge.designsystem.tv.testing.LeanbackRule
import com.binge.designsystem.tv.testing.MainThreadImageLoaderRule
import com.binge.designsystem.tv.theme.BingeTvTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

private const val LONG_NAME = "A Sample User With A Name Long Enough To Wrap Onto A Second Line And Then Some More Words After It"
private const val LONG_EMAIL = "a.sample.user.with.a.very.long.address.that.keeps.going@a-long-example-domain-name.example.com"
private const val LONG_VALUE_ONE = "3 of 10 requests left this week, and the count resets on Monday morning"
private const val LONG_VALUE_TWO = "1 of 4 requests left this week, and the count resets on Monday morning"

/**
 * The header's long words are drawn whole, or cut with an ellipsis that is part of the line: the name, an email and two meter values
 * at 1.3x and 2x. Clipping is read from each text's own bounds against its size, never from `hasVisualOverflow`, which reads true for
 * text that is merely ellipsized. The window is tall enough to hold the whole header at 2x, so every text is in view and checked.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = Application::class, qualifiers = "w960dp-h1600dp-television-xhdpi")
// The words are measured and wrapped, which legacy graphics does not do.
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class TvProfileClippingTest {
    @get:Rule
    val composeTestRule = createTakeDownKeyboardComposeRule()

    @get:Rule
    val imageLoaderRule = MainThreadImageLoaderRule()

    @get:Rule
    val leanback = LeanbackRule()

    private val profile = TvProfile(
        name = LONG_NAME,
        lines = listOf(
            "Administrator and signed in with a media account on a long server name",
            LONG_EMAIL,
            "Joined on the twelfth of March 2024",
        ),
        meters = listOf(
            TvProfileMeter("Movie requests this week", LONG_VALUE_ONE, fraction = 0.7f),
            TvProfileMeter("Series requests this week", LONG_VALUE_TWO, fraction = 0.75f),
        ),
        stats = listOf(TvProfileStat("1.5 million", "Watched in total"), TvProfileStat("48", "Requests")),
        actions = listOf(TvProfileAction("Your settings", Icons.Filled.Settings) {}),
    )

    private fun assertDrawnWhole(fontScale: Float) {
        composeTestRule.setContent {
            val density = LocalDensity.current
            CompositionLocalProvider(
                LocalDensity provides Density(density.density, fontScale),
                LocalTvHostedAsOverlay provides true,
            ) {
                BingeTvTheme(reduceMotion = true) {
                    TvProfilePage(
                        state = TvProfilePageState.Ready(profile, emptyList(), "Nothing here."),
                        closer = rememberTvOverlayCloser(restoreTo = null) {},
                        onItemClick = { _, _, _ -> },
                        extras = { null },
                        onNeedExtras = {},
                    )
                }
            }
        }
        composeTestRule.waitForIdle()

        val root = composeTestRule.onRoot().fetchSemanticsNode()
        listOf(LONG_NAME, LONG_EMAIL, LONG_VALUE_ONE, LONG_VALUE_TWO).forEach { text ->
            val node = composeTestRule.onNode(hasText(text, substring = true), useUnmergedTree = true).fetchSemanticsNode()
            val drawn = node.boundsInRoot
            assertEquals("\"$text\" is clipped in height at font scale $fontScale", node.size.height.toFloat(), drawn.height, 1f)
            assertEquals("\"$text\" is clipped in width at font scale $fontScale", node.size.width.toFloat(), drawn.width, 1f)
            assertTrue("\"$text\" runs off the right edge at font scale $fontScale", drawn.right <= root.size.width + 1f)
        }
        val checked = composeTestRule.assertNoTextClipped()
        assertTrue("no text was checked at font scale $fontScale", checked > 0)
    }

    @Test
    fun `the long name, email and meter values are drawn whole at 1_3x`() = assertDrawnWhole(1.3f)

    @Test
    fun `the long name, email and meter values are drawn whole at 2x`() = assertDrawnWhole(2f)
}
