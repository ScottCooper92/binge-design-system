package com.binge.designsystem.tv.template

import android.app.Application
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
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

private const val LONG_ROOT = "Twentieth Century Fox"
private const val FONT_SCALE = 1.5f
private val PANE_HEIGHT = 160.dp

/**
 * The pane's root heading, the "N filters … Clear" row over the category list, wraps to a second line before it ellipsises at
 * 1.5x, and the parent crops nothing: the text's bounds in the root stay inside the row's, which `hasVisualOverflow` would not show.
 *
 * `NATIVE` graphics because the heading is measured as text, which legacy mode counts at one pixel per character.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = Application::class, qualifiers = "w960dp-h540dp-television-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class TvFilterRootHeadingWrapTest {
    @get:Rule(order = 0)
    val leanback = LeanbackRule()

    @get:Rule(order = 1)
    val composeTestRule = createTakeDownKeyboardComposeRule()

    @Test
    fun `a long root heading wraps to a second line before it ellipsises at 1_5x`() {
        show(FONT_SCALE)
        val result = headingNode().textLayout()

        assertEquals("the heading takes a second line", 2, result.lineCount)
        assertFalse("the heading is not cut", result.didOverflowHeight)
        assertFalse("the last line is not ellipsised", result.isLineEllipsized(result.lineCount - 1))
    }

    @Test
    fun `the parent crops no part of a wrapped root heading`() {
        val pane = show(FONT_SCALE)
        val node = headingNode()
        val laidOut = node.textLayout()
        val bounds = node.boundsInRoot
        val parent = checkNotNull(pane.bounds) { "the pane was never placed" }

        // `hasVisualOverflow` stays false when a parent clips, so compare the node's bounds with the text and with the parent.
        assertTrue(
            "the node (${node.size.height}px) holds the whole text (${laidOut.size.height}px)",
            node.size.height >= laidOut.size.height,
        )
        assertTrue("the heading's bottom ${bounds.bottom} is inside the pane's ${parent.bottom}", bounds.bottom <= parent.bottom)
        assertTrue("the heading's top ${bounds.top} is inside the pane's ${parent.top}", bounds.top >= parent.top)
    }

    private class Pane {
        var bounds: Rect? = null
    }

    private fun headingNode(): SemanticsNode = composeTestRule.onNodeWithText(LONG_ROOT).fetchSemanticsNode()

    private fun SemanticsNode.textLayout(): TextLayoutResult =
        mutableListOf<TextLayoutResult>()
            .also { config.getOrNull(SemanticsActions.GetTextLayoutResult)?.action?.invoke(it) }
            .first()

    private fun show(fontScale: Float): Pane {
        val pane = Pane()
        composeTestRule.setContent {
            val density = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(density.density, fontScale)) {
                BingeTvTheme {
                    Box(
                        Modifier
                            .width(dimensionResource(TvR.dimen.tv_filter_pane_width))
                            .layoutHeight(PANE_HEIGHT)
                            .onGloballyPositioned { pane.bounds = it.boundsInRoot() },
                    ) {
                        val category =
                            TvFilterCategory("genres", "Genres", listOf(TvFilterValue("comedy", "Comedy")), multiSelect = true)
                        TvFilterPane(
                            categories = listOf(category),
                            open = null,
                            position = TvFilterPosition(),
                            entry = remember { FocusRequester() },
                            copy = LongRootCopy,
                            filterCount = 3,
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
        composeTestRule.waitForIdle()
        return pane
    }
}

private val LongRootCopy = TvFilterPaneCopy(
    noFilters = SamplePaneCopy.noFilters,
    filterCount = { LONG_ROOT },
    noneSelected = SamplePaneCopy.noneSelected,
    selectedCount = SamplePaneCopy.selectedCount,
    clear = SamplePaneCopy.clear,
    any = SamplePaneCopy.any,
    excludedFormat = SamplePaneCopy.excludedFormat,
    minimum = SamplePaneCopy.minimum,
    maximum = SamplePaneCopy.maximum,
)
