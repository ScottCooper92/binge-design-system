package com.binge.designsystem.tv.nav

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.layoutId
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp

/**
 * The top bar's three slots laid out: a start item, the tabs and an end item, each marked with [TvTopBarSlot] through `layoutId`.
 * [endClearance] is the gap kept between the tabs and either end.
 */
@Composable
internal fun TvTopBarSlotsLayout(
    endClearance: Dp,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Layout(
        modifier = modifier,
        content = content,
    ) { measurables, constraints ->
        // The ends are measured as they are, a 52dp avatar or a pill as wide as its label. The tabs keep their own width wherever it
        // fits: centred between the bar's edges when it fits clear of the wider end on both sides, else between the two ends, shifted off
        // centre. Only when even that is too narrow do the tabs shrink, the widest first (see TvTopBarTabs), so a label is never
        // cut while there is room for it.
        val loose = constraints.copy(minWidth = 0, minHeight = 0)
        val start = measurables.firstOrNull { it.layoutId == TvTopBarSlot.Start }?.measure(loose)
        val end = measurables.firstOrNull { it.layoutId == TvTopBarSlot.End }?.measure(loose)
        val clearance = endClearance.roundToPx()
        val startEdge = if (start != null) start.width + clearance else 0
        val endEdge = constraints.maxWidth - if (end != null) end.width + clearance else 0
        val reserved = maxOf(start?.width ?: 0, end?.width ?: 0) + if (start == null && end == null) 0 else clearance
        val symmetricMax = (constraints.maxWidth - 2 * reserved).coerceAtLeast(0)
        val betweenMax = (endEdge - startEdge).coerceAtLeast(0)
        val tabsMeasurable = measurables.firstOrNull { it.layoutId == TvTopBarSlot.Tabs }
        val fitsCentred = tabsMeasurable == null || tabsMeasurable.maxIntrinsicWidth(loose.maxHeight) <= symmetricMax
        val tabs = tabsMeasurable?.measure(loose.copy(maxWidth = if (fitsCentred) symmetricMax else betweenMax))
        val height = maxOf(start?.height ?: 0, tabs?.height ?: 0, end?.height ?: 0)
        layout(constraints.maxWidth, height) {
            start?.placeRelative(0, (height - start.height) / 2)
            if (tabs != null) {
                val centred = (constraints.maxWidth - tabs.width) / 2
                val x = if (fitsCentred) centred else centred.coerceIn(startEdge, (endEdge - tabs.width).coerceAtLeast(startEdge))
                tabs.placeRelative(x, (height - tabs.height) / 2)
            }
            end?.placeRelative(constraints.maxWidth - end.width, (height - end.height) / 2)
        }
    }
}

/**
 * The tabs in a row, [spacing] apart. Each keeps its own width while the row has room for all of them. When it has not, the
 * widest are cut back to a common cap, the largest that fits, so a short label is left whole and no tab is starved to nothing
 * by the ones before it.
 */
@Composable
internal fun TvTopBarTabs(
    spacing: Dp,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Layout(content = content, modifier = modifier) { measurables, constraints ->
        val gap = spacing.roundToPx()
        val gaps = gap * (measurables.size - 1).coerceAtLeast(0)
        // A Measurable is measured once, so the natural widths come from the intrinsics and each tab is measured at the width it gets.
        val natural = measurables.map { it.maxIntrinsicWidth(constraints.maxHeight) }
        val total = natural.sum() + gaps
        val cap = if (total <= constraints.maxWidth) {
            Constraints.Infinity
        } else {
            val budget = (constraints.maxWidth - gaps).coerceAtLeast(0)
            var low = 0
            var high = natural.max()
            while (low < high) {
                val mid = (low + high + 1) / 2
                if (natural.sumOf { minOf(it, mid) } <= budget) low = mid else high = mid - 1
            }
            low
        }
        val placeables = measurables.mapIndexed { index, measurable ->
            measurable.measure(constraints.copy(minWidth = 0, maxWidth = minOf(natural[index], cap)))
        }
        val height = placeables.maxOfOrNull { it.height } ?: 0
        layout(placeables.sumOf { it.width } + gaps, height) {
            var x = 0
            placeables.forEach { placeable ->
                placeable.placeRelative(x, (height - placeable.height) / 2)
                x += placeable.width + gap
            }
        }
    }
}

internal enum class TvTopBarSlot { Start, Tabs, End }
