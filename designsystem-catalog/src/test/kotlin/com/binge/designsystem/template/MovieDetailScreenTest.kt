package com.binge.designsystem.template

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.ComposeContentTestRule
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.binge.designsystem.catalog.MEDIA_PAGE_OVERVIEW
import com.binge.designsystem.catalog.MediaPageStats
import com.binge.designsystem.catalog.MovieDetailScreenLoadingSample
import com.binge.designsystem.catalog.MovieDetailScreenSample
import com.binge.designsystem.layout.LayoutAnchors
import com.binge.designsystem.preview.ScreenshotTheme
import com.binge.designsystem.testing.ShadowMeshSpecification
import com.binge.designsystem.testing.assertSkeletonReservesGeometry
import com.binge.designsystem.testing.createTakeDownComposeRule
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * The movie template's loading state holds the hero, the stat rows, the action row and the overview where the loaded page puts them,
 * at the size it gives them, at a font scale of 1, 1.3 and 2; at the expanded width the header carries the stats and the synopsis, so
 * the hero is the part that is held. Sizes are checked, so the graphics mode is native.
 */
@RunWith(RobolectricTestRunner::class)
@Config(
    sdk = [34],
    application = android.app.Application::class,
    shadows = [ShadowMeshSpecification::class],
    qualifiers = "w411dp-h891dp-xhdpi",
)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class MovieDetailScreenTest {
    @get:Rule
    val rule: ComposeContentTestRule = createTakeDownComposeRule()

    private val anchors =
        listOf(
            LayoutAnchors.Detail.HERO,
            LayoutAnchors.Detail.STATS,
            LayoutAnchors.Detail.ACTIONS,
            LayoutAnchors.Detail.OVERVIEW,
        ).map(LayoutAnchors::section)

    private fun check() {
        rule.assertSkeletonReservesGeometry(anchors, checkSize = true) { resolved ->
            if (resolved) MovieDetailScreenSample() else MovieDetailScreenLoadingSample()
        }
    }

    @Test
    fun `the skeleton holds the page's anchors`() = check()

    @Test
    @Config(qualifiers = "w411dp-h891dp-xhdpi", fontScale = 1.3f)
    fun `the skeleton holds them at a font scale of 1 point 3`() = check()

    @Test
    @Config(qualifiers = "w411dp-h891dp-xhdpi", fontScale = 2f)
    fun `the skeleton holds them at a font scale of 2`() = check()

    /** The actions, at the expanded width, as the sample has them; the overview in the same frame, long enough to fold behind its toggle. */
    private fun checkExpanded() {
        val actions = listOf(LayoutAnchors.Detail.HERO, LayoutAnchors.Detail.ACTIONS).map(LayoutAnchors::section)
        rule.assertSkeletonReservesGeometry(actions, checkSize = true) { resolved ->
            if (resolved) MovieDetailScreenSample() else MovieDetailScreenLoadingSample()
        }
    }

    /** The reading column holds the overview in its collapsed lines at a font scale of 1, where an app says so, and not at 2. */
    private fun checkExpandedOverview(hasOverviewToggle: Boolean) =
        checkBareTitle(MEDIA_PAGE_OVERVIEW, hasOverviewToggle, listOf(LayoutAnchors.Detail.HERO, LayoutAnchors.Detail.OVERVIEW))

    @Test
    @Config(qualifiers = "w840dp-h891dp-xhdpi")
    fun `the skeleton holds the hero and the actions at the expanded width`() = checkExpanded()

    @Test
    @Config(qualifiers = "w840dp-h891dp-xhdpi")
    fun `the skeleton holds the hero and the overview at the expanded width`() = checkExpandedOverview(hasOverviewToggle = false)

    @Test
    @Config(qualifiers = "w840dp-h891dp-xhdpi", fontScale = 2f)
    fun `the skeleton holds the hero and the overview at the expanded width at a font scale of 2`() =
        checkExpandedOverview(hasOverviewToggle = true)

    /** The rails' keys are kept across a configuration change, so a page with rails must survive being saved and restored. */
    @Test
    @Config(qualifiers = "w411dp-h2400dp-xhdpi")
    fun `a page with rails survives a configuration change`() {
        val restoration = StateRestorationTester(rule)
        restoration.setContent { MovieDetailScreenSample() }
        rule.waitForIdle()

        restoration.emulateSavedInstanceStateRestore()
        rule.waitForIdle()

        rule.onNodeWithText("Cast").assertExists()
    }

    /** A title with no primary and no round actions has no action row, so its skeleton has none, and the overview does not move on arrival. */
    @Test
    fun `a title with no actions holds the overview where it lands`() = checkBareTitle(MEDIA_PAGE_OVERVIEW)

    @Test
    fun `an overview that fits its lines holds no toggle`() = checkBareTitle(OVERVIEW_THREE_LINES, hasOverviewToggle = false)

    @Test
    @Config(qualifiers = "w411dp-h891dp-xhdpi", fontScale = 1.3f)
    fun `an overview that fits its lines holds no toggle at a font scale of 1 point 3`() =
        checkBareTitle(OVERVIEW_THREE_LINES_LARGE, hasOverviewToggle = false)

    private fun checkBareTitle(
        overview: String,
        hasOverviewToggle: Boolean = true,
        anchors: List<String> = listOf(LayoutAnchors.Detail.HERO, LayoutAnchors.Detail.STATS, LayoutAnchors.Detail.OVERVIEW),
    ) {
        val bare = anchors.map(LayoutAnchors::section)
        rule.assertSkeletonReservesGeometry(bare, checkSize = true) { resolved ->
            ScreenshotTheme(modifier = Modifier.fillMaxSize()) {
                val detail = MediaDetail(title = "A title", stats = MediaPageStats, overview = overview)
                MovieDetailScreen(
                    state = if (resolved) {
                        DetailState.Content(
                            detail,
                        )
                    } else {
                        DetailState.Loading(
                            stats = MediaPageStats.size,
                            roundActions = 0,
                            hasPrimary = false,
                            hasOverviewToggle = hasOverviewToggle,
                        )
                    },
                    callbacks = MediaDetailCallbacks(onBack = {}),
                )
            }
        }
    }

    @Test
    fun `a failed page draws its secondary action and a tap reports it`() {
        var allowed = 0
        rule.setContent {
            ScreenshotTheme(modifier = Modifier.fillMaxSize()) {
                MovieDetailScreen(
                    state = DetailState.Failed(secondary = ScreenAction("Allow", { allowed++ })),
                    callbacks = MediaDetailCallbacks(onBack = {}),
                )
            }
        }
        rule.waitForIdle()
        rule.onNodeWithText("Try again").assertExists()
        rule.onNodeWithText("Allow").performClick()
        assertEquals(1, allowed)
    }

    @Test
    fun `a failed page's own title replaces the kind's headline`() {
        rule.setContent {
            ScreenshotTheme(modifier = Modifier.fillMaxSize()) {
                MovieDetailScreen(
                    state = DetailState.Failed("It is gone.", title = "Can't load this film"),
                    callbacks = MediaDetailCallbacks(onBack = {}),
                )
            }
        }
        rule.waitForIdle()
        rule.onNodeWithText("Can't load this film").assertExists()
        rule.onNodeWithText("Something went wrong").assertDoesNotExist()
    }

    @Test
    fun `a failed page with no title keeps the kind's headline`() {
        rule.setContent {
            ScreenshotTheme(modifier = Modifier.fillMaxSize()) {
                MovieDetailScreen(state = DetailState.Failed("It is gone."), callbacks = MediaDetailCallbacks(onBack = {}))
            }
        }
        rule.waitForIdle()
        rule.onNodeWithText("Something went wrong").assertExists()
    }
}
