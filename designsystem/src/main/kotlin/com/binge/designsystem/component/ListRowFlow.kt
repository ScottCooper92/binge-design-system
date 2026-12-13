package com.binge.designsystem.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.SubcomposeLayout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.text
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import kotlin.math.max

/**
 * A passage of text that [ListRow] lays out as one paragraph: its first lines beside the leading visual, under the content column, and the rest
 * at the row's full width below the visual's bottom edge, starting at the row's start edge. A passage that fits beside the visual takes no
 * room below it.
 *
 * With [text] set the passage is real words, up to [maxLines] lines in total and then an ellipsis, and a screen reader reads it as the one text
 * it is. With [text] null it is a loading stand-in: [maxLines] plate lines of [style], the last one short, that fall as the words would.
 * [topGap] is the space between the content column and the passage.
 */
@Immutable
class ListRowFlowText(
    val text: String?,
    val style: TextStyle,
    val color: Color,
    val maxLines: Int,
    val topGap: Dp,
)

/** The slot ids of the flow line. */
private const val LEADING = "leading"
private const val HEAD = "head"
private const val BESIDE = "beside"
private const val BELOW = "below"
private const val TRAILING = "trailing"

/**
 * The main line of a [ListRow] that carries a [ListRowFlowText]. Measured in one pass, and nothing is written back: the content column's height
 * says how much of the visual's height is left beside it, the text is measured at the narrow width to see how many whole lines fit there, and
 * the lines after those are laid out at the full width. No word is split, because each part ends where the narrow layout ended a line.
 */
@Composable
internal fun ListRowFlowLine(
    flow: ListRowFlowText,
    gap: Dp,
    trailingGap: Dp,
    verticalAlignment: Alignment.Vertical,
    leading: (@Composable () -> Unit)?,
    trailingContent: (@Composable () -> Unit)?,
    content: @Composable RowScope.(Modifier) -> Unit,
    modifier: Modifier = Modifier,
) {
    val measurer = rememberTextMeasurer()
    val density = LocalDensity.current
    SubcomposeLayout(modifier = modifier) { constraints ->
        val gapPx = with(density) { gap.roundToPx() }
        val trailingGapPx = with(density) { trailingGap.roundToPx() }
        val topGapPx = with(density) { flow.topGap.roundToPx() }
        val maxWidth = constraints.maxWidth
        val loose = Constraints(maxWidth = maxWidth)

        val trailing = trailingContent?.let { subcompose(TRAILING, it).map { m -> m.measure(loose) } }.orEmpty()
        val trailingWidth = trailing.maxOfOrNull { it.width } ?: 0
        val trailingHeight = trailing.maxOfOrNull { it.height } ?: 0
        val fullWidth = (maxWidth - if (trailing.isEmpty()) 0 else trailingWidth + trailingGapPx).coerceAtLeast(0)

        val lead = leading?.let { subcompose(LEADING, it).map { m -> m.measure(Constraints(maxWidth = fullWidth)) } }.orEmpty()
        val leadWidth = lead.maxOfOrNull { it.width } ?: 0
        val leadHeight = lead.maxOfOrNull { it.height } ?: 0
        val headX = if (lead.isEmpty()) 0 else leadWidth + gapPx
        val headWidth = (fullWidth - headX).coerceAtLeast(0)

        val head =
            subcompose(HEAD) { Row { content(Modifier.weight(1f)) } }
                .map { it.measure(Constraints(minWidth = headWidth, maxWidth = headWidth)) }
        val headHeight = head.maxOfOrNull { it.height } ?: 0

        val room = leadHeight - headHeight - topGapPx
        val lineHeight = measurer.lineHeightOf(flow.style)
        val split = flow.split(measurer, headWidth, room, lineHeight, layoutDirection, density)

        val beside =
            if (split.besideLines == 0) {
                emptyList()
            } else {
                subcompose(BESIDE) { flow.part(split.besideText, 0, split.besideLines, split.besideLines >= split.totalLines) }
                    .map { it.measure(Constraints(minWidth = headWidth, maxWidth = headWidth)) }
            }
        val besideHeight = beside.maxOfOrNull { it.height } ?: 0
        val below =
            if (split.belowLines == 0) {
                emptyList()
            } else {
                subcompose(BELOW) { flow.part(split.belowText, split.besideLines, split.belowLines, true) }
                    .map { it.measure(Constraints(minWidth = fullWidth, maxWidth = fullWidth)) }
            }
        val belowHeight = below.maxOfOrNull { it.height } ?: 0

        val besideBottom = if (beside.isEmpty()) headHeight else headHeight + topGapPx + besideHeight
        // The lines below start under the visual and one row gap down from it, and never above the end of the lines beside it.
        val belowTop = if (below.isEmpty()) 0 else max(leadHeight + gapPx, if (beside.isEmpty()) headHeight + topGapPx else besideBottom)
        val mainHeight = max(max(leadHeight, besideBottom), if (below.isEmpty()) 0 else belowTop + belowHeight)
        val height = max(mainHeight, trailingHeight).coerceIn(constraints.minHeight, max(constraints.minHeight, constraints.maxHeight))

        layout(maxWidth, height) {
            lead.forEach { it.placeRelative(0, 0) }
            head.forEach { it.placeRelative(headX, 0) }
            beside.forEach { it.placeRelative(headX, headHeight + topGapPx) }
            below.forEach { it.placeRelative(0, belowTop) }
            trailing.forEach { it.placeRelative(fullWidth + trailingGapPx, verticalAlignment.align(it.height, height)) }
        }
    }
}

/** How the passage divides: [besideLines] lines of [besideText] under the content, then [belowLines] lines of [belowText] at full width. */
private class FlowSplit(
    val besideText: String,
    val besideLines: Int,
    val belowText: String,
    val belowLines: Int,
    val totalLines: Int,
)

private fun TextMeasurer.lineHeightOf(style: TextStyle): Int = measure(" ", style).size.height

private fun ListRowFlowText.split(
    measurer: TextMeasurer,
    narrowWidth: Int,
    room: Int,
    lineHeight: Int,
    layoutDirection: LayoutDirection,
    density: Density,
): FlowSplit {
    if (text == null) {
        val fit = if (lineHeight <= 0) 0 else (room / lineHeight).coerceIn(0, maxLines)
        return FlowSplit("", fit, "", maxLines - fit, maxLines)
    }
    if (text.isBlank() || narrowWidth <= 0) return FlowSplit("", 0, "", 0, 0)
    val narrow =
        measurer.measure(
            text = AnnotatedString(text),
            style = style,
            overflow = TextOverflow.Ellipsis,
            maxLines = maxLines,
            constraints = Constraints(maxWidth = narrowWidth),
            // The direction and density the real Text is laid out in, so the narrow pass breaks lines where it will.
            layoutDirection = layoutDirection,
            density = density,
        )
    val total = narrow.lineCount
    var fit = 0
    while (fit < total && narrow.getLineBottom(fit) <= room) fit++
    if (fit >= total) return FlowSplit(text, total, "", 0, total)
    val cut = if (fit == 0) 0 else narrow.getLineEnd(fit - 1)
    // A line's end falls between words, so neither part starts or ends in the middle of one. Whitespace at the cut belongs to neither.
    val besideText = text.substring(0, cut).trimEnd()
    val belowText = text.substring(cut).trimStart()
    // The rest can need fewer lines at the full width than it took at the narrow one: the cap is on lines in total, so it is what is left of it.
    return FlowSplit(besideText, fit, belowText, (maxLines - fit).coerceAtLeast(1), total)
}

/** One part of the passage: [lines] lines of [text], or, for a stand-in, [lines] plates. [last] says the part holds the end of the passage. */
@Composable
private fun ListRowFlowText.part(
    text: String,
    from: Int,
    lines: Int,
    last: Boolean,
) {
    if (this.text == null) {
        Column(Modifier.fillMaxWidth()) {
            repeat(lines) { index ->
                val isLastLine = last && from + index == maxLines - 1
                TextPlate(style, Modifier.fillMaxWidth(if (isLastLine) SHORT_LAST_LINE else 1f))
            }
        }
    } else {
        // One node for the reader: the first part holds the whole passage, the second is silent.
        val semantics =
            if (from == 0) {
                Modifier.clearAndSetSemantics { this.text = AnnotatedString(this@part.text) }
            } else {
                Modifier.clearAndSetSemantics {}
            }
        Box(semantics) {
            Text(
                text = text,
                style = style,
                color = color,
                maxLines = lines,
                overflow = if (last) TextOverflow.Ellipsis else TextOverflow.Clip,
            )
        }
    }
}

private const val SHORT_LAST_LINE = 0.4f
