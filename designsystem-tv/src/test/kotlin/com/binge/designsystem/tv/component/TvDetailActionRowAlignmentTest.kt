package com.binge.designsystem.tv.component

import android.app.Application
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.isFocusable
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.binge.designsystem.testing.createTakeDownKeyboardComposeRule
import com.binge.designsystem.tv.catalog.TvDetailActionRowWorstCaseSample
import com.binge.designsystem.tv.theme.BingeTvTheme
import com.binge.designsystem.tv.theme.TvButtonStyle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

private const val ROW = "row"
private const val INSET = 40
private const val NARROW_WIDTH = 420
private const val TOLERANCE = 0.5f

/**
 * [TvDetailActionRow] starts at the row's start edge, and a wrapped line starts there too. Read from
 * each action's bounds in the root against the row's own: nothing about the row is centred.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = Application::class, qualifiers = "w960dp-h540dp-television-xhdpi")
// Native graphics, because legacy graphics measures text at a pixel a character and nothing would wrap.
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class TvDetailActionRowAlignmentTest {
    @get:Rule
    val composeTestRule = createTakeDownKeyboardComposeRule()

    @Composable
    private fun Frame(fontScale: Float, content: @Composable () -> Unit) {
        val density = LocalDensity.current
        CompositionLocalProvider(LocalDensity provides Density(density.density, fontScale = fontScale)) {
            BingeTvTheme { Box(Modifier.fillMaxSize()) { content() } }
        }
    }

    /** The left edge of every focusable action, grouped by the line it sits on (its top), in reading order. */
    private fun lineStarts(): List<Float> =
        composeTestRule
            .onAllNodes(isFocusable())
            .fetchSemanticsNodes()
            .map { it.boundsInRoot }
            .groupBy { it.top }
            .toSortedMap()
            .map { (_, line) -> line.minOf { it.left } }

    private fun showRow(fontScale: Float, width: Int?) {
        composeTestRule.setContent {
            Frame(fontScale) {
                TvDetailActionRow(
                    actions =
                        listOf(
                            TvDetailAction("Play", Icons.Filled.PlayArrow, onClick = {}, isPrimary = true),
                            TvDetailAction("Add to list", Icons.Filled.Add, onClick = {}, showLabel = true),
                            TvDetailAction(
                                "Block",
                                Icons.Filled.Block,
                                onClick = {},
                                showLabel = true,
                                style = TvButtonStyle.DestructiveOutline,
                            ),
                            TvDetailAction(
                                "Remove",
                                Icons.Filled.Delete,
                                onClick = {},
                                showLabel = true,
                                style = TvButtonStyle.Destructive,
                            ),
                        ),
                    entryFocus = remember { FocusRequester() },
                    modifier = Modifier
                        .padding(start = INSET.dp)
                        .then(
                            if (width !=
                                null
                            ) {
                                Modifier.width(width.dp)
                            } else {
                                Modifier
                            },
                        ).testTag(ROW),
                )
            }
        }
        composeTestRule.waitForIdle()
    }

    private fun assertEveryLineStartsAtTheRow(fontScale: Float, width: Int?) {
        showRow(fontScale, width)
        val rowLeft = composeTestRule
            .onNodeWithTag(ROW)
            .fetchSemanticsNode()
            .boundsInRoot.left
        val starts = lineStarts()
        assertTrue("no action was found at font scale $fontScale", starts.isNotEmpty())
        starts.forEachIndexed { line, left ->
            assertEquals("line $line starts away from the row's start at font scale $fontScale", rowLeft, left, TOLERANCE)
        }
    }

    @Test
    fun `the first action starts at the row's left edge at the default font`() = assertEveryLineStartsAtTheRow(1f, width = null)

    @Test
    fun `the first action starts at the row's left edge at 2x`() = assertEveryLineStartsAtTheRow(2f, width = null)

    @Test
    fun `a wrapped line starts at the row's left edge at 1x`() {
        assertEveryLineStartsAtTheRow(1f, width = NARROW_WIDTH)
        assertTrue("the row did not wrap, so the test shows nothing about a second line", lineStarts().size > 1)
    }

    @Test
    fun `a wrapped line starts at the row's left edge at 2x`() {
        assertEveryLineStartsAtTheRow(2f, width = NARROW_WIDTH)
        assertTrue("the row did not wrap, so the test shows nothing about a second line", lineStarts().size > 1)
    }

    private fun assertWorstCaseLinesAlign(fontScale: Float) {
        composeTestRule.setContent { Frame(fontScale) { TvDetailActionRowWorstCaseSample() } }
        composeTestRule.waitForIdle()
        val starts = lineStarts()
        assertTrue("the worst case did not wrap at font scale $fontScale", starts.size > 1 || fontScale == 1f)
        starts.forEach {
            assertEquals("a line of the worst case starts away from the first at font scale $fontScale", starts.first(), it, TOLERANCE)
        }
    }

    @Test
    fun `the worst-case row's lines all start together at 1x`() = assertWorstCaseLinesAlign(1f)

    @Test
    fun `the worst-case row's lines all start together at 2x`() = assertWorstCaseLinesAlign(2f)
}
