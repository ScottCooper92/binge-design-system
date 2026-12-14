package com.binge.designsystem.tv.component

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.relocation.BringIntoViewResponder
import androidx.compose.foundation.relocation.bringIntoViewResponder
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.HorizontalAlignmentLine
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.offset
import com.binge.designsystem.R as DesR
import com.binge.designsystem.tv.R as TvR

/**
 * What the [TvSideSheetPanel] around the rows has decided about its bottom edge, read as the rows are measured. The panel measures
 * its content more than once to decide it, so this is a plain field, not state: [carryOverscan] says whether the rows run to the
 * screen's edge and carry the overscan inside their scroll, or end above a margin the panel keeps.
 */
internal class TvSideSheetBottom {
    var carryOverscan: Boolean = false

    /** The way the panel last measured its content, which it measures that way first the next time. */
    var mode: TvSideSheetBottomMode = TvSideSheetBottomMode.Carry
}

/** How the panel treats its bottom edge: [Carry] the rows to the edge, [CarryPastGap] the same with an empty trailing child's gap absorbed, [Margin] kept under a pinned line. */
internal enum class TvSideSheetBottomMode { Carry, CarryPastGap, Margin }

internal val LocalTvSideSheetBottom = staticCompositionLocalOf<TvSideSheetBottom?> { null }

/**
 * The bottom of the rows' viewport, as an alignment line, so the panel can tell whether anything sits under the rows, however
 * many wrappers the page puts around them.
 */
internal val TvSideSheetRowsBottomLine = HorizontalAlignmentLine(::minOf)

/**
 * A sheet's rows: `padding_xs` apart, in a column that scrolls when they outgrow the panel, under the title and above
 * anything the sheet pins below them. The rows are the last thing in the sheet, or something is pinned under them, and the
 * panel tells which, with no flag: when they are last they run to the screen's edge with the bottom overscan inside the scroll,
 * so the cut reads as "there is more" and the last row can scroll clear of the edge; when a status line, a note or a confirm's
 * buttons sit under them, those rest above the overscan and the rows end above them. Content under the rows that takes no
 * height, such as an idle [TvSaveStatus], counts as nothing. The panel finds the rows through wrappers too. A list scrolled to its end stays at its end when a pinned line
 * arrives or goes, so the last row, with focus on it, is never cut off. Every sheet's rows go through it, so every sheet spaces them alike; a card the
 * sheet shows among them keeps its own spacing inside.
 *
 * A control that takes the focus ring, such as a text field or a stepper, draws it outside its bounds, and the scroll clips
 * to its viewport. So the viewport reaches a ring's width past the column's top and bottom, into the gaps around it, and the
 * rows sit that far inside the scroll: the first row's ring shows at the top, and the last row's once scrolled to the end.
 * The rows rest where they would without it. With the rows running to the bottom edge the overscan inside the scroll already
 * clears the last ring, and the viewport stops at the screen's edge.
 *
 * @need lay out the rows of a side sheet in a scrolling column
 * @group tv
 * @replaces a hand-built scrolling Column of rows
 */
@Composable
fun ColumnScope.TvSideSheetRows(
    modifier: Modifier = Modifier,
    scrollState: ScrollState = rememberScrollState(),
    content: @Composable ColumnScope.() -> Unit,
) {
    val bottom = LocalTvSideSheetBottom.current
    val ring = dimensionResource(TvR.dimen.tv_focus_ring_offset) + dimensionResource(TvR.dimen.tv_focus_ring_width)
    val overscan = dimensionResource(TvR.dimen.tv_overscan_vertical)
    var viewportHeight by remember { mutableIntStateOf(0) }
    // A list scrolled to its end stays at its end when the viewport changes height (a pinned line arrives under it), so the row
    // the user is on, the last, is not left cut off at the new edge. A list scrolled up is left where it is.
    LaunchedEffect(scrollState) {
        var atEnd = false
        var lastHeight = -1
        snapshotFlow { Triple(scrollState.value, scrollState.maxValue, viewportHeight) }.collect { (value, max, height) ->
            if (height != lastHeight) {
                lastHeight = height
                if (atEnd && value < max) scrollState.scrollTo(max)
            } else {
                atEnd = max > 0 && value >= max
            }
        }
    }
    Column(
        modifier =
            modifier
                .weight(1f, fill = false)
                .fillMaxWidth()
                .outsetVertically(ring, bottom)
                .onSizeChanged { viewportHeight = it.height }
                .verticalScroll(scrollState)
                .keepFocusedRowClearOfEdge(overscan, bottom)
                .padding(top = ring)
                .bottomPadding(ring, overscan, bottom),
        verticalArrangement = Arrangement.spacedBy(dimensionResource(DesR.dimen.padding_xs)),
        content = content,
    )
}

/**
 * Asks the scroll to bring a focused row into view with the bottom overscan under it when the rows run to the edge, so a row never
 * comes to rest inside the overscan margin, or against the screen's edge.
 */
@OptIn(ExperimentalFoundationApi::class)
@Suppress("DEPRECATION") // BringIntoViewResponder is the one hook that widens a child's rect for the scroll above it
private fun Modifier.keepFocusedRowClearOfEdge(overscan: Dp, bottom: TvSideSheetBottom?): Modifier =
    composed {
        val margin = with(LocalDensity.current) { overscan.toPx() }
        bringIntoViewResponder(
            object : BringIntoViewResponder {
                override fun calculateRectForParent(localRect: Rect): Rect =
                    if (bottom?.carryOverscan == true) localRect.copy(bottom = localRect.bottom + margin) else localRect

                override suspend fun bringChildIntoView(localRect: () -> Rect?) = Unit
            },
        )
    }

/** Space under the content inside the scroll: the overscan when the panel has the rows run to the edge, else the ring's width. */
private fun Modifier.bottomPadding(
    ring: Dp,
    overscan: Dp,
    bottom: TvSideSheetBottom?,
): Modifier =
    layout { measurable, constraints ->
        val extra = (if (bottom?.carryOverscan == true) overscan else ring).roundToPx()
        val placeable = measurable.measure(constraints.offset(vertical = -extra))
        layout(placeable.width, placeable.height + extra) { placeable.place(0, 0) }
    }

/**
 * Lays the node out one ring taller at the top, and at the bottom too unless the panel has the rows run to its edge, than the
 * space it reports, so it draws into the space around it. It reports the viewport's bottom as [TvSideSheetRowsBottomLine].
 */
private fun Modifier.outsetVertically(outset: Dp, bottom: TvSideSheetBottom?): Modifier =
    layout { measurable, constraints ->
        val topPx = outset.roundToPx()
        val extra = if (bottom?.carryOverscan == true) topPx else topPx * 2
        val inner =
            if (constraints.hasBoundedHeight) {
                constraints.copy(minHeight = constraints.minHeight + extra, maxHeight = constraints.maxHeight + extra)
            } else {
                constraints.copy(minHeight = constraints.minHeight + extra)
            }
        val placeable = measurable.measure(inner)
        val height = (placeable.height - extra).coerceAtLeast(0)
        layout(placeable.width, height, mapOf(TvSideSheetRowsBottomLine to height)) { placeable.place(0, -topPx) }
    }
