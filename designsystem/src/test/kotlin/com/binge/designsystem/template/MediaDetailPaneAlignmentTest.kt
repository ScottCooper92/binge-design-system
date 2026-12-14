package com.binge.designsystem.template

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.binge.designsystem.LocalNavOverlayInsets
import com.binge.designsystem.LocalPaneInnerEdge
import com.binge.designsystem.LocalPaneWidth
import com.binge.designsystem.PaneEdge
import com.binge.designsystem.R
import com.binge.designsystem.component.DetailPerson
import com.binge.designsystem.component.MediaResult
import com.binge.designsystem.component.MediaResultKind
import com.binge.designsystem.testing.ShadowMeshSpecification
import com.binge.designsystem.testing.TestTheme
import com.binge.designsystem.testing.createTakeDownComposeRule
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

private const val TITLE = "Dune: Part Two"
private const val RAIL = "Cast of the film"
private const val PARTS = "The films"
private const val BIOGRAPHY = "Biography of the person"
private const val CREDITS = "Credits of the person"
private const val TOLERANCE = 1f

/** The navigation rail a landscape tablet's shell draws over the window's start edge. */
private val Rail = 96.dp

/**
 * On a detail page in the pane beside a list, the title, the sections and the rails start on one line (#1830): each takes the pane's
 * own inset, with the smaller one on the edge it shares, and the rail that overlays the window's start edge is not under this pane,
 * so a rail's first card is not pushed in by it. Alone in the window the rails still clear the rail and nothing moves.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = android.app.Application::class, shadows = [ShadowMeshSpecification::class], qualifiers = "w1280dp-h800dp")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class MediaDetailPaneAlignmentTest {
    @get:Rule
    val rule = createTakeDownComposeRule()

    private var overviewHeading = ""
    private var portraitToName = 0.dp

    private val film =
        MediaDetail(
            title = TITLE,
            tagline = "Long live the fighters",
            overview = "A long synopsis of the film that the page shows.",
            peopleRails = listOf(PeopleRail(RAIL, listOf(PersonItem("1", DetailPerson("An Actor", "A Role", null))))),
        )

    private val collection =
        CollectionDetail(
            title = TITLE,
            overview = "The films that make up the collection.",
            partsHeading = PARTS,
            parts = listOf(MediaResult("1", MediaResultKind.Poster, null, "A film")),
        )

    private val person =
        PersonDetail(
            name = TITLE,
            biography = "A long biography of the person that the page shows.",
            biographyHeading = BIOGRAPHY,
            credits = CreditsState.Ready(listOf(CreditSection("a", CREDITS, listOf(GridItem("1", null, "A film"))))),
        )

    private fun left(text: String): Dp = rule.onAllNodesWithText(text)[0].getUnclippedBoundsInRoot().left

    private fun inPane(
        paneWidth: Dp?,
        overlayStart: Dp = Rail,
        page: @Composable () -> Unit,
    ) {
        rule.setContent {
            overviewHeading = stringResource(R.string.detail_overview_heading)
            portraitToName = dimensionResource(R.dimen.person_profile_photo_width) + dimensionResource(R.dimen.padding_m)
            TestTheme {
                CompositionLocalProvider(
                    LocalPaneWidth provides paneWidth,
                    LocalPaneInnerEdge provides if (paneWidth == null) null else PaneEdge.Start,
                    LocalNavOverlayInsets provides PaddingValues(start = overlayStart),
                ) {
                    Box(Modifier.width(paneWidth ?: 1280.dp).fillMaxHeight()) { page() }
                }
            }
        }
        rule.waitForIdle()
    }

    private fun assertOneLine(what: String, vararg texts: String) {
        val lines = texts.map { left(it).value }
        texts.indices.drop(1).forEach { assertEquals("$what: ${texts[it]} against ${texts[0]}", lines[0], lines[it], TOLERANCE) }
    }

    @Test
    fun `a film page in a 641dp pane starts the title, overview and first rail on one line`() {
        inPane(641.dp) { MovieDetailScreen(DetailState.Content(film), MediaDetailCallbacks(onBack = {})) }

        assertOneLine("film", TITLE, overviewHeading, RAIL)
    }

    @Test
    fun `a film page in a 420dp pane starts the title, overview and first rail on one line`() {
        inPane(420.dp) { MovieDetailScreen(DetailState.Content(film), MediaDetailCallbacks(onBack = {})) }

        assertOneLine("film", TITLE, overviewHeading, RAIL)
    }

    @Test
    fun `a series page in a pane starts the title, overview and first rail on one line`() {
        inPane(641.dp) {
            SeriesDetailScreen(
                DetailState.Content(film),
                null,
                MediaDetailCallbacks(onBack = {}),
                SeriesDetailCallbacks(onSelectSeason = {}),
            )
        }

        assertOneLine("series", TITLE, overviewHeading, RAIL)
    }

    @Test
    fun `a collection page in a pane starts the title, overview and parts heading on one line`() {
        inPane(641.dp) {
            CollectionDetailScreen(
                CollectionDetailState.Content(collection),
                CollectionDetailCallbacks(onBack = {}, onRetry = {}, onOpenPart = {}),
            )
        }

        assertOneLine("collection", overviewHeading, PARTS)
    }

    @Test
    fun `a person page in a pane starts the name, biography and credit rail on one line`() {
        inPane(641.dp) {
            PersonDetailScreen(PersonDetailState.Content(person), PersonDetailCallbacks(onBack = {}, onRetry = {}, onOpenCredit = {}))
        }

        assertOneLine("person", BIOGRAPHY, CREDITS)
        // The name sits beside the portrait, so the portrait's edge is the name's less the portrait and its gap.
        val rowLeft = (left(TITLE) - portraitToName).value
        assertEquals("person: the profile row against the biography", left(BIOGRAPHY).value, rowLeft, TOLERANCE)
    }

    @Test
    fun `alone in the window a rail still clears the navigation rail, as it did`() {
        inPane(null) { MovieDetailScreen(DetailState.Content(film), MediaDetailCallbacks(onBack = {})) }

        assertTrue("the rail's heading starts past the navigation rail", left(RAIL).value >= Rail.value)
    }

    @Test
    fun `a wide collection page with a poster starts the overview, the parts heading and the cards at the header's own padding`() {
        val withPoster = CollectionDetail(
            title = TITLE,
            posterUrl = "sample://poster",
            overview = "The films that make up the collection.",
            partsHeading = PARTS,
            parts = listOf(MediaResult("1", MediaResultKind.Poster, null, "A film in the collection")),
        )
        inPane(null) {
            CollectionDetailScreen(
                CollectionDetailState.Content(withPoster),
                CollectionDetailCallbacks(onBack = {}, onRetry = {}, onOpenPart = {}),
            )
        }

        val padding = 40f
        assertEquals("overview", padding, left(overviewHeading).value, TOLERANCE)
        assertEquals("parts heading", padding, left(PARTS).value, TOLERANCE)
        assertEquals(
            "first card",
            padding,
            rule
                .onAllNodes(hasClickAction())[0]
                .getUnclippedBoundsInRoot()
                .left.value,
            TOLERANCE,
        )
    }
}
