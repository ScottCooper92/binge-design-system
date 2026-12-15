package com.binge.designsystem.tv.template

import android.app.Application
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.height
import com.binge.designsystem.testing.createTakeDownKeyboardComposeRule
import com.binge.designsystem.tv.catalog.SamplePaneCopy
import com.binge.designsystem.tv.component.TvFilterCategory
import com.binge.designsystem.tv.component.TvFilterValue
import com.binge.designsystem.tv.testing.LeanbackRule
import com.binge.designsystem.tv.theme.BingeTvTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import androidx.compose.foundation.layout.height as layoutHeight
import com.binge.designsystem.tv.R as TvR

private const val SHORT = "Genres"
private const val LONG = "Twentieth Century Fox"
private const val OTHER_SHORT = "Sort by"
private const val FONT_SCALE = 1.5f
private val PANE_HEIGHT = 160.dp

/**
 * The pane's heading, the back row over an open category's values, wraps to a second line before it ellipsises, at 1x and at 1.5x.
 * A name that fits on one line leaves the row at its one-line height, and a wrapped heading keeps the focus it had.
 *
 * `NATIVE` graphics because the heading is measured as text, which legacy mode counts at one pixel per character.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = Application::class, qualifiers = "w960dp-h540dp-television-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class TvFilterHeadingWrapTest {
    @get:Rule(order = 0)
    val leanback = LeanbackRule()

    @get:Rule(order = 1)
    val composeTestRule = createTakeDownKeyboardComposeRule()

    @Test
    fun `a long heading is not cut at 1x`() = assertWholeHeading(fontScale = 1f, expectedLines = null)

    @Test
    fun `a long heading wraps to a second line before it ellipsises at 1_5x`() =
        assertWholeHeading(fontScale = FONT_SCALE, expectedLines = 2)

    @Test
    fun `a heading that fits keeps the one-line row height at 1x, long or short`() =
        assertOneLineHeightKept(fontScale = 1f, longWraps = false)

    @Test
    fun `a heading that fits keeps the one-line row height at 1_5x, and a long one grows`() =
        assertOneLineHeightKept(fontScale = FONT_SCALE, longWraps = true)

    @Test
    fun `a wrapped heading keeps the focus it had`() {
        show(listOf(LONG), FONT_SCALE)
        composeTestRule.onNodeWithText(LONG).requestFocus()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText(LONG).assertIsFocused()
    }

    private fun assertWholeHeading(fontScale: Float, expectedLines: Int?) {
        show(listOf(LONG), fontScale)
        val layout = composeTestRule
            .onNodeWithText(LONG)
            .fetchSemanticsNode()
            .config
            .getOrNull(SemanticsActions.GetTextLayoutResult)
        val result = mutableListOf<TextLayoutResult>().also { layout?.action?.invoke(it) }.first()
        expectedLines?.let { assertEquals("the heading takes a second line", it, result.lineCount) }
        assertFalse("the heading is not cut: ${result.didOverflowHeight}", result.didOverflowHeight)
        assertFalse("the last line is not ellipsised", result.isLineEllipsized(result.lineCount - 1))
    }

    private fun assertOneLineHeightKept(fontScale: Float, longWraps: Boolean) {
        show(listOf(SHORT, OTHER_SHORT, LONG), fontScale)
        val oneLine = composeTestRule.onNodeWithText(SHORT).getUnclippedBoundsInRoot().height
        val otherOneLine = composeTestRule.onNodeWithText(OTHER_SHORT).getUnclippedBoundsInRoot().height
        val wrapped = composeTestRule.onNodeWithText(LONG).getUnclippedBoundsInRoot().height
        assertEquals("one-line headings share a height at $fontScale", oneLine, otherOneLine)
        if (longWraps) {
            assertTrue("a wrapped heading is taller than a one-line one at $fontScale: $wrapped vs $oneLine", wrapped > oneLine)
        } else {
            assertEquals("a name that fits keeps the one-line height at $fontScale", oneLine, wrapped)
        }
    }

    /** One pane per label, stacked, so the headings are measured in one composition. */
    private fun show(labels: List<String>, fontScale: Float) {
        composeTestRule.setContent {
            val density = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(density.density, fontScale)) {
                BingeTvTheme {
                    Column {
                        labels.forEach { label ->
                            Box(Modifier.width(dimensionResource(TvR.dimen.tv_filter_pane_width)).layoutHeight(PANE_HEIGHT)) {
                                val category =
                                    TvFilterCategory("genres", label, listOf(TvFilterValue("comedy", "Comedy")), multiSelect = true)
                                TvFilterPane(
                                    categories = listOf(category),
                                    open = category,
                                    position = TvFilterPosition(),
                                    entry = remember { FocusRequester() },
                                    copy = SamplePaneCopy,
                                    filterCount = 0,
                                    onClearAll = {},
                                    onDrill = {},
                                    onPosition = {},
                                    onToggle = { _, _ -> },
                                    onClearCategory = {},
                                )
                            }
                        }
                    }
                }
            }
        }
        composeTestRule.waitForIdle()
    }
}
