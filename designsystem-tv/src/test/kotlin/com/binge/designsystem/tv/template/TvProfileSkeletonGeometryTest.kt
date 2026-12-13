package com.binge.designsystem.tv.template

import android.app.Application
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import com.binge.designsystem.testing.assertSkeletonReservesGeometry
import com.binge.designsystem.testing.createTakeDownKeyboardComposeRule
import com.binge.designsystem.tv.focus.rememberTvOverlayCloser
import com.binge.designsystem.tv.layout.TvLayoutAnchors
import com.binge.designsystem.tv.nav.LocalTvHostedAsOverlay
import com.binge.designsystem.tv.testing.LeanbackRule
import com.binge.designsystem.tv.testing.MainThreadImageLoaderRule
import com.binge.designsystem.tv.theme.BingeTvTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * [TvProfilePage]'s skeleton reserves what the loaded header fills: where the avatar, the name block, the meters, the stats, the
 * buttons and the first row's heading sit, and how big each is, at the default font and at 2x. The counts the loading state is given are
 * the counts the profile has.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = Application::class, qualifiers = "w960dp-h540dp-television-xhdpi")
// The name, lines and values are text, and legacy graphics measures text at one pixel per character.
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class TvProfileSkeletonGeometryTest {
    @get:Rule
    val composeTestRule = createTakeDownKeyboardComposeRule()

    @get:Rule
    val imageLoaderRule = MainThreadImageLoaderRule()

    @get:Rule
    val leanback = LeanbackRule()

    private val profile = TvProfile(
        name = "Sample User",
        lines = listOf("Administrator", "sample@example.com"),
        meters = listOf(
            TvProfileMeter("Movies", "3 of 10 left", fraction = 0.7f),
            TvProfileMeter("Series", "Unlimited"),
        ),
        stats = listOf(TvProfileStat("48", "Requests"), TvProfileStat("1.5k", "Watched"), TvProfileStat("12", "Approved")),
        actions = listOf(TvProfileAction("Your settings", Icons.Filled.Settings) {}),
    )
    private val rows = listOf(TvHubRow("requests", "Requests", List(3) { TvHubItem("request$it", "Title $it", null, null) }))

    @Composable
    private fun Page(resolved: Boolean, fontScale: Float) {
        val density = LocalDensity.current
        CompositionLocalProvider(
            LocalDensity provides Density(density.density, fontScale),
            LocalTvHostedAsOverlay provides true,
        ) {
            BingeTvTheme(reduceMotion = true) {
                TvProfilePage(
                    state = if (resolved) {
                        TvProfilePageState.Ready(profile, rows, "Nothing here.")
                    } else {
                        TvProfilePageState.Loading(lines = 2, meters = 2, stats = 3, actions = 1)
                    },
                    closer = rememberTvOverlayCloser(restoreTo = null) {},
                    onItemClick = { _, _, _ -> },
                    extras = { null },
                    onNeedExtras = {},
                )
            }
        }
    }

    private val header = listOf(
        TvLayoutAnchors.entry(TvLayoutAnchors.HERO_KEY),
        TvProfileAnchors.AVATAR,
        TvProfileAnchors.COPY,
        TvProfileAnchors.METERS,
        TvProfileAnchors.STATS,
        TvProfileAnchors.ACTIONS,
    )

    @Test
    fun `the skeleton reserves the header's parts, position and size, at the default font`() =
        composeTestRule.assertSkeletonReservesGeometry(
            anchors = header,
            checkStartEdge = true,
            checkSize = true,
        ) { resolved -> Page(resolved, 1f) }

    /** The heading's plate is a bar of a set width, so only where the first row starts is held, not how wide its title is. */
    @Test
    fun `the skeleton reserves where the first row starts`() =
        composeTestRule.assertSkeletonReservesGeometry(
            anchors = listOf(TvExpandingAnchors.heading(0)),
            checkStartEdge = true,
        ) { resolved -> Page(resolved, 1f) }

    /** The first row sits below the fold at 2x, where a lazy page does not compose it, so only the header is held. */
    @Test
    fun `the skeleton reserves the header's parts, position and size, at 2x`() =
        composeTestRule.assertSkeletonReservesGeometry(
            anchors = header,
            checkStartEdge = true,
            checkSize = true,
        ) { resolved -> Page(resolved, 2f) }
}
