package com.binge.designsystem.template

import androidx.compose.material3.Text
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.binge.designsystem.R
import com.binge.designsystem.component.DetailPerson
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

private const val ACTION = "Play the film"
private const val RAIL = "Cast of the film"
private const val SYNOPSIS = "A synopsis of the film."

/**
 * On a wide window the film page puts the overview in a section below the actions and above the first rail, as the phone's does (#1832),
 * and not in the header beside the poster; expanding it reports once.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = android.app.Application::class, shadows = [ShadowMeshSpecification::class], qualifiers = "w1000dp-h900dp")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class MediaDetailExpandedOrderTest {
    @get:Rule
    val rule = createTakeDownComposeRule()

    private val film =
        MediaDetail(
            title = "Dune: Part Two",
            overview = SYNOPSIS,
            peopleRails = listOf(PeopleRail(RAIL, listOf(PersonItem("1", DetailPerson("An Actor", "A Role", null))))),
        )

    private var overviewHeading = ""

    private fun top(text: String) = rule.onAllNodesWithText(text)[0].getUnclippedBoundsInRoot().top

    @Test
    fun `the overview is below the actions, above the first rail, and drawn once`() {
        rule.setContent {
            overviewHeading = stringResource(R.string.detail_overview_heading)
            TestTheme {
                MovieDetailScreen(DetailState.Content(film), MediaDetailCallbacks(onBack = {}), primary = { Text(ACTION, it) })
            }
        }
        rule.waitForIdle()

        assertEquals(
            "the synopsis is drawn once, not in the header as well",
            1,
            rule.onAllNodesWithText(SYNOPSIS).fetchSemanticsNodes().size,
        )
        assertTrue("below the actions", top(overviewHeading) > top(ACTION))
        assertTrue("above the first rail", top(overviewHeading) < top(RAIL))
    }

    @Test
    fun `expanding the overview reports once`() {
        var expands = 0
        val long = List(12) { "A long sentence about a film that fills the collapsed lines." }.joinToString(" ")
        var more = ""
        rule.setContent {
            more = stringResource(R.string.detail_show_more)
            TestTheme {
                MovieDetailScreen(
                    DetailState.Content(MediaDetail(title = "A title", overview = long)),
                    MediaDetailCallbacks(onBack = {
                    }, onExpandOverview = { expands++ }),
                )
            }
        }
        rule.onNodeWithText(more).performClick()

        assertEquals(1, expands)
    }
}
