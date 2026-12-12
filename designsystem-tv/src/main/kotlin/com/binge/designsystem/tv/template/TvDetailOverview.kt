package com.binge.designsystem.tv.template

import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.tv.material3.Icon
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.binge.designsystem.theme.BingeShapes
import com.binge.designsystem.theme.BingeTheme
import com.binge.designsystem.tv.component.TvInfoGroup
import com.binge.designsystem.tv.focus.tvFocusContentColor
import com.binge.designsystem.tv.focus.tvFocusFill
import com.binge.designsystem.tv.focus.tvLateEntryFocusGroup
import com.binge.designsystem.tv.nav.tvContentGutterStart
import kotlinx.coroutines.launch
import com.binge.designsystem.R as DesR
import com.binge.designsystem.tv.R as TvR

private const val INFO_COLUMNS = 5

/**
 * The Details tab: the logo, meta and full synopsis, then the [infoGroups] in columns across the width. It is one focus stop with
 * no ring: ↓ scrolls it while there is more below, and ↑ at the top passes on, back to the tabs. A group given an
 * [TvInfoGroup.onClick] is its own focus stop below that one, filled when focused and closed by a chevron, and the D-pad moves
 * between linked groups in reading order; groups without one stay out of the focus order. Focus entering the tab from outside (↓
 * from the tabs, or a return from a page a group opened) lands on the linked group that last held focus, the first at first, and
 * scrolls it into view; with no linked group it lands on the tab's own stop, which scrolls as before. ↑ from the first line of
 * linked groups returns to the tab's own stop, which scrolls back up before the tab is left. [initialFocusedGroup] is the
 * index, among the groups shown, of one to draw focused for a screenshot; production leaves it null.
 *
 * @need show a detail page's full synopsis and info fields in one scrolling focus stop
 * @group tv
 * @replaces a hand-built details tab
 */
@Composable
fun TvDetailOverview(
    title: TvDetailTitle,
    infoGroups: List<TvInfoGroup>,
    modifier: Modifier = Modifier,
    initialFocusedGroup: Int? = null,
    keywordsLabel: String? = null,
    keywords: List<TvKeywordChip> = emptyList(),
) {
    val scroll = rememberScrollState()
    val scope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current
    val step = with(LocalDensity.current) { dimensionResource(TvR.dimen.tv_detail_scroll_step).toPx() }
    // Only the tab's own stop scrolls on ↑/↓: once focus is on a group, the arrows move focus between groups instead.
    var selfFocused by remember { mutableStateOf(false) }
    // ↑ from the first line of linked groups returns here, so the synopsis scrolls back before the tab is left.
    val selfRequester = remember { FocusRequester() }
    val shown = infoGroups.filter { it.value.isNotBlank() }
    val linkCount = shown.count { it.onClick != null }
    val linkRequesters = remember(linkCount) { List(linkCount) { FocusRequester() } }
    // Saved, so a return to a page that was disposed under the one a group opened still lands on that group.
    var lastLink by rememberSaveable { mutableIntStateOf(0) }
    // The keyword chip that last held focus, or -1 when a group did: a return from a keyword's titles lands back on its chip.
    var lastChip by rememberSaveable { mutableIntStateOf(-1) }
    val chipRequesters = remember(keywords.size) { List(keywords.size) { FocusRequester() } }
    Column(
        modifier = modifier
            // An entry from outside goes to the last linked group rather than to the tab's own stop, which would need ↓ to scroll
            // the synopsis before reaching it; with no linked group the entry is left to the search, which finds the tab's stop.
            .tvLateEntryFocusGroup {
                chipRequesters.getOrNull(lastChip) ?: linkRequesters.getOrNull(lastLink) ?: linkRequesters.firstOrNull() ?: chipRequesters.firstOrNull()
            }
            .fillMaxSize()
            .onPreviewKeyEvent { event ->
                if (!selfFocused || event.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                when (event.key) {
                    Key.DirectionDown ->
                        if (scroll.canScrollForward) {
                            scope.launch { scroll.animateScrollBy(step) }
                            true
                        } else {
                            // A 2D search from a focused parent does not enter its own children, so step into the first linked
                            // group explicitly; with none, nothing takes focus and ↓ passes on as before.
                            focusManager.moveFocus(FocusDirection.Enter)
                        }
                    Key.DirectionUp -> scroll.canScrollBackward.also { if (it) scope.launch { scroll.animateScrollBy(-step) } }
                    else -> false
                }
            }.onFocusChanged { selfFocused = it.isFocused }
            .focusRequester(selfRequester)
            .focusable()
            .verticalScroll(scroll)
            .padding(start = tvContentGutterStart(), end = dimensionResource(TvR.dimen.tv_overscan_horizontal))
            .padding(bottom = dimensionResource(TvR.dimen.tv_overscan_vertical)),
        verticalArrangement = Arrangement.spacedBy(dimensionResource(DesR.dimen.padding_m)),
    ) {
        TvDetailLogo(title)
        TvDetailMeta(title, Modifier.width(dimensionResource(TvR.dimen.tv_detail_copy_width)))
        Text(
            text = title.overview,
            style = MaterialTheme.typography.bodyLarge,
            color = BingeTheme.colors.onScrim,
            modifier = Modifier.width(dimensionResource(TvR.dimen.tv_overview_text_max_width)),
        )
        Spacer(Modifier.height(dimensionResource(DesR.dimen.padding_s)))
        TvDetailInfoColumns(shown, initialFocusedGroup, selfRequester, linkRequesters) { lastLink = it; lastChip = -1 }
        if (keywords.isNotEmpty()) {
            Spacer(Modifier.height(dimensionResource(DesR.dimen.padding_s)))
            keywordsLabel?.let { Text(text = it, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant) }
            val startGutter = tvContentGutterStart()
            val endGutter = dimensionResource(TvR.dimen.tv_overscan_horizontal)
            androidx.compose.foundation.layout.Row(
                modifier = Modifier
                    // Breaks out of the column's side padding so the row scrolls to both screen edges; the gutters move inside
                    // the scroll, so the first chip still lines up with the text above.
                    .layout { measurable, constraints ->
                        val start = startGutter.roundToPx()
                        val end = endGutter.roundToPx()
                        val wide = constraints.copy(
                            minWidth = constraints.minWidth + start + end,
                            maxWidth = if (constraints.hasBoundedWidth) constraints.maxWidth + start + end else constraints.maxWidth,
                        )
                        val placeable = measurable.measure(wide)
                        layout(constraints.maxWidth, placeable.height) { placeable.place(-start, 0) }
                    }.horizontalScroll(rememberScrollState())
                    .padding(start = startGutter, end = endGutter)
                    .padding(vertical = dimensionResource(DesR.dimen.padding_s)),
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(DesR.dimen.padding_s)),
            ) {
                keywords.forEachIndexed { index, chip ->
                    TvKeywordChipCell(chip, chipRequesters[index]) { lastChip = index }
                }
            }
        }
    }
}

/** A keyword on the Details tab: its [text], and [onClick] to browse it, or null to draw it as plain text. */
data class TvKeywordChip(val text: String, val onClick: (() -> Unit)? = null)

@Composable
private fun TvKeywordChipCell(chip: TvKeywordChip, requester: FocusRequester, onFocused: () -> Unit) {
    val source = remember { MutableInteractionSource() }
    val focused = source.collectIsFocusedAsState().value
    val onClick = chip.onClick
    val color = if (focused && onClick != null) androidx.compose.ui.graphics.Color.Black else BingeTheme.colors.onScrim
    val base = Modifier.focusRequester(requester).onFocusChanged { if (it.isFocused) onFocused() }.clip(BingeShapes.TvListItem)
        .tvFocusFill(isFocused = focused && onClick != null, shape = BingeShapes.TvListItem, fillColor = androidx.compose.ui.graphics.Color.White)
    val clickable = if (onClick != null) base.clickable(interactionSource = source, indication = null, onClick = onClick) else base
    Text(
        text = chip.text,
        style = MaterialTheme.typography.bodyMedium,
        color = color,
        maxLines = 1,
        modifier = clickable
            .then(if (onClick == null) Modifier.background(BingeTheme.colors.onScrim.copy(alpha = 0.08f), BingeShapes.TvListItem) else Modifier.background(BingeTheme.colors.onScrim.copy(alpha = 0.12f), BingeShapes.TvListItem))
            .padding(horizontal = dimensionResource(DesR.dimen.padding_sm), vertical = dimensionResource(DesR.dimen.padding_s)),
    )
}

/** The fields across the full width, a fixed number to a line, so a long value wraps in its own column. */
@Composable
private fun TvDetailInfoColumns(
    shown: List<TvInfoGroup>,
    seededIndex: Int?,
    tabStop: FocusRequester,
    linkRequesters: List<FocusRequester>,
    onLinkFocused: (Int) -> Unit,
) {
    val firstLinkedLine = shown.indexOfFirst { it.onClick != null } / INFO_COLUMNS
    // Each group's place among the linked ones, so the tab can route an entry back to the one that last held focus.
    val linkIndex = shown.runningFold(0) { count, group -> if (group.onClick != null) count + 1 else count }
    shown.chunked(INFO_COLUMNS).forEachIndexed { lineIndex, line ->
        Row(horizontalArrangement = Arrangement.spacedBy(dimensionResource(TvR.dimen.tv_detail_column_gap))) {
            line.forEachIndexed { column, group ->
                val index = lineIndex * INFO_COLUMNS + column
                val link = linkIndex[index]
                TvInfoGroupCell(
                    group,
                    Modifier.weight(1f),
                    seeded = seededIndex != null && index == seededIndex,
                    upTo = if (lineIndex == firstLinkedLine) tabStop else null,
                    requester = linkRequesters.getOrNull(link),
                    onFocused = { onLinkFocused(link) },
                )
            }
            repeat(INFO_COLUMNS - line.size) { Spacer(Modifier.weight(1f)) }
        }
    }
}

/** One group: text only, or, with a click, a focusable item filled when focused and closed by a chevron. */
@Composable
private fun TvInfoGroupCell(
    group: TvInfoGroup,
    modifier: Modifier = Modifier,
    seeded: Boolean = false,
    upTo: FocusRequester? = null,
    requester: FocusRequester? = null,
    onFocused: () -> Unit = {},
) {
    val onClick = group.onClick
    val source = remember { MutableInteractionSource() }
    val focused = seeded || source.collectIsFocusedAsState().value
    val active = onClick != null && focused
    val labelColor = if (active) androidx.compose.ui.graphics.Color.Black.copy(alpha = 0.7f) else MaterialTheme.colorScheme.onSurfaceVariant
    val valueColor = if (active) androidx.compose.ui.graphics.Color.Black else BingeTheme.colors.onScrim
    val text: @Composable (Modifier) -> Unit = { textModifier ->
        Column(textModifier) {
            Text(text = group.label, style = MaterialTheme.typography.labelMedium, color = labelColor)
            Text(text = group.value, style = MaterialTheme.typography.bodyMedium, color = valueColor, maxLines = 2, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
        }
    }
    if (onClick == null) {
        text(modifier)
        return
    }
    val padH = dimensionResource(DesR.dimen.padding_sm)
    val padV = dimensionResource(DesR.dimen.padding_s)
    Row(
        modifier = modifier
            // The fill bleeds past the cell by its own padding, so the text keeps the column's origin and lines up with
            // the plain groups beside it; the cell still reports the size of its text.
            .bleed(padH, padV)
            .then(if (upTo != null) Modifier.focusProperties { up = upTo } else Modifier)
            .then(if (requester != null) Modifier.focusRequester(requester) else Modifier)
            .onFocusChanged { if (it.isFocused) onFocused() }
            .clip(BingeShapes.TvListItem)
            .tvFocusFill(isFocused = focused, shape = BingeShapes.TvListItem, fillColor = androidx.compose.ui.graphics.Color.White)
            .clickable(interactionSource = source, indication = null, onClick = onClick)
            .padding(horizontal = padH, vertical = padV),
        horizontalArrangement = Arrangement.spacedBy(dimensionResource(DesR.dimen.padding_s)),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        text(Modifier.weight(1f))
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = labelColor,
            modifier = Modifier.size(dimensionResource(TvR.dimen.tv_side_sheet_chevron_size)),
        )
    }
}

/** Lets the content grow by [horizontal] and [vertical] on every side while reporting the size it would have without them. */
private fun Modifier.bleed(horizontal: Dp, vertical: Dp): Modifier =
    layout { measurable, constraints ->
        val h = horizontal.roundToPx()
        val v = vertical.roundToPx()
        val grown = Constraints(
            minWidth = if (constraints.hasBoundedWidth) constraints.minWidth + 2 * h else constraints.minWidth,
            maxWidth = if (constraints.hasBoundedWidth) constraints.maxWidth + 2 * h else constraints.maxWidth,
            minHeight = 0,
            maxHeight = if (constraints.hasBoundedHeight) constraints.maxHeight + 2 * v else constraints.maxHeight,
        )
        val placeable = measurable.measure(grown)
        layout((placeable.width - 2 * h).coerceAtLeast(0), (placeable.height - 2 * v).coerceAtLeast(0)) { placeable.place(-h, -v) }
    }
