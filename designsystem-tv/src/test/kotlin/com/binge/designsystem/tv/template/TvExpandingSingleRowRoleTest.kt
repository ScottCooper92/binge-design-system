package com.binge.designsystem.tv.template

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.binge.designsystem.testing.assertNoTextClipped
import com.binge.designsystem.testing.createTakeDownKeyboardComposeRule
import com.binge.designsystem.tv.component.TvChoiceRow
import com.binge.designsystem.tv.component.TvChoiceUi
import com.binge.designsystem.tv.theme.BingeTvTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import com.binge.designsystem.tv.R as TvR

/**
 * The details inside the single row, not on their own: an open credit with a role line is as tall as one without, so nothing below
 * the row moves, and every synopsis line it draws is whole inside the height the row without a role takes. At 1x, 1.3x and 2x.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = android.app.Application::class, qualifiers = "w960dp-h540dp-television-xhdpi")
// Native graphics, because legacy graphics measures text at a pixel a character and nothing would wrap.
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class TvExpandingSingleRowRoleTest {
    @get:Rule
    val composeTestRule = createTakeDownKeyboardComposeRule()

    @Test
    fun `at 1x the row is as tall with a role as without`() = sameHeight(1f)

    @Test
    fun `at 1_3x the row is as tall with a role as without`() = sameHeight(1.3f)

    @Test
    fun `at 2x the row is as tall with a role as without`() = sameHeight(2f)

    @Test
    fun `at 1x every drawn synopsis line is whole inside the height the row takes without a role`() = wholeLines(1f)

    @Test
    fun `at 1_3x every drawn synopsis line is whole inside the height the row takes without a role`() = wholeLines(1.3f)

    @Test
    fun `at 2x every drawn synopsis line is whole inside the height the row takes without a role`() = wholeLines(2f)

    /** The row with a role is as tall as the one without: what sits below the row moves if it is not. */
    @Test
    fun `on the detail page's credits tab at 1x no text is cut`() = onDetailPage(1f)

    @Test
    fun `on the detail page's credits tab at 1_3x no text is cut`() = onDetailPage(1.3f)

    @Test
    fun `on the detail page's credits tab at 2x no text is cut`() = onDetailPage(2f)

    /** The real host: the credits tab of the expanded detail page, chips over the single row, as a person's page draws it. */
    private fun onDetailPage(fontScale: Float) {
        composeTestRule.setContent {
            Scaled(fontScale) {
                TvTitleDetailPage(
                    title = TV_DETAIL_LOADING_TITLE,
                    tabs = listOf(
                        TvDetailTab("credits", "Credits") {
                            Column {
                                TvChoiceRow(
                                    choices = listOf(TvChoiceUi("all", "All 12"), TvChoiceUi("movies", "Movies 8")),
                                    selectedKey = "all",
                                    onSelect = {},
                                )
                                Row(role = ROLE, lead = ROLED_LEAD)
                            }
                        },
                    ),
                    actionsFocus = remember { FocusRequester() },
                    hasActions = false,
                    initialExpanded = true,
                    initialTabKey = "credits",
                ) {}
            }
        }
        composeTestRule.waitForIdle()

        val checked = composeTestRule.assertNoTextClipped()
        assertTrue("only $checked text nodes were checked", checked >= MIN_CHECKED)
    }

    private fun sameHeight(fontScale: Float) {
        composeTestRule.setContent {
            Scaled(fontScale) {
                androidx.compose.foundation.layout.Row {
                    Box(Modifier.testTag(PLAIN).width(SIDE).height(HOST)) { Row(role = null, lead = PLAIN_LEAD) }
                    Box(Modifier.testTag(ROLED).width(SIDE).height(HOST)) { Row(role = ROLE, lead = ROLED_LEAD) }
                }
            }
        }
        composeTestRule.waitForIdle()

        assertEquals(metaTop(PLAIN), metaTop(ROLED))
    }

    /** The row with a role in a host exactly as tall as the row without one takes: whatever does not fit is cut, and the check sees it. */
    private fun wholeLines(fontScale: Float) {
        composeTestRule.setContent {
            Scaled(fontScale) {
                var detailsPx by remember { mutableStateOf<Int?>(null) }
                Column {
                    Box(Modifier.onSizeChanged { detailsPx = it.height }) { PlainDetails() }
                    detailsPx?.let { px ->
                        val host = dimensionResource(TvR.dimen.tv_detail_similar_height) +
                            dimensionResource(TvR.dimen.tv_media_row_header_gap) + with(LocalDensity.current) { px.toDp() }
                        Box(Modifier.testTag(ROLED).height(host).clipToBounds()) { Row(role = ROLE, lead = ROLED_LEAD) }
                    }
                }
            }
        }
        composeTestRule.waitForIdle()

        val checked = composeTestRule.assertNoTextClipped(composeTestRule.onNodeWithTag(ROLED))
        assertTrue("only $checked text nodes were checked", checked >= MIN_CHECKED)
    }

    /**
     * Where the meta line sits from the top of its host. The row is centred in the host, so the meta line sits at the same place in
     * both only if the two rows are exactly as tall: a pixel more or less in one moves it by half that.
     */
    private fun metaTop(host: String): Dp =
        composeTestRule.onNode(hasText("Adventure", substring = true) and hasAnyAncestor(hasTestTag(host))).getBoundsInRoot().top -
            composeTestRule.onNodeWithTag(host).getBoundsInRoot().top

    @androidx.compose.runtime.Composable
    private fun PlainDetails() {
        TvExpandingDetails(item = item(role = null, lead = PLAIN_LEAD), certification = null, metaWidth = META_WIDTH)
    }

    private fun item(role: String?, lead: String) =
        TvHubItem(
            key = "movie_1",
            title = "Title",
            posterUrl = null,
            rating = 7.4f,
            genres = listOf("Adventure", "Action"),
            year = "2024",
            overview = lead + SYNOPSIS,
            role = role,
        )

    @androidx.compose.runtime.Composable
    private fun Scaled(fontScale: Float, content: @androidx.compose.runtime.Composable () -> Unit) {
        CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, fontScale)) {
            BingeTvTheme(reduceMotion = true) { content() }
        }
    }

    @androidx.compose.runtime.Composable
    private fun Row(role: String?, lead: String) {
        TvExpandingSingleRow(
            title = "",
            items = listOf(item(role, lead)),
            item = { it },
            onItemClick = { _, _ -> },
            extras = { null },
            onNeedExtras = {},
        )
    }

    private companion object {
        const val PLAIN = "plain"
        const val ROLED = "roled"
        const val MIN_CHECKED = 2
        const val PLAIN_LEAD = "Plain. "
        const val ROLED_LEAD = "Roled. "
        const val ROLE = "as The Hero"
        val META_WIDTH = 420.dp
        val HOST = 520.dp
        val SIDE = 470.dp
        const val SYNOPSIS = "A washed-up bounty hunter takes one last job, and the job takes the rest of what he had left to lose. " +
            "Pursued across three countries, he finds the only way out is back through everyone he left behind, " +
            "and there is a lot more to say about it than will fit in any three lines of this card."
    }
}
