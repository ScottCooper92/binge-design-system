package com.binge.designsystem.tv.template

import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.tv.material3.Icon
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.binge.designsystem.component.ExternalScore
import com.binge.designsystem.theme.BingeShapes
import com.binge.designsystem.theme.BingeTheme
import com.binge.designsystem.tv.component.TvInfoGroup
import com.binge.designsystem.tv.component.TvKeywordChip
import com.binge.designsystem.tv.component.TvRatingBadge
import com.binge.designsystem.tv.focus.tryRequestFocus
import com.binge.designsystem.tv.focus.tvFocusContentColor
import com.binge.designsystem.tv.focus.tvFocusFill
import com.binge.designsystem.tv.focus.tvLateEntryFocusGroup
import com.binge.designsystem.tv.nav.tvContentGutterStart
import kotlinx.coroutines.launch
import com.binge.designsystem.R as DesR
import com.binge.designsystem.tv.R as TvR

private const val INFO_COLUMNS = 5
private const val NO_CHIP = -1
private const val VALUE_MAX_LINES = 2

/** How a [TvDetailOverview] lays its copy out. */
enum class TvDetailOverviewLayout {
    /** The logo, the meta line, the synopsis, then the info groups, any of which may link. */
    Classic,

    /**
     * The logo, a score row, the synopsis, a genre chip row, a keyword chip row, then the facts as plain text: the info groups
     * draw with no link and no focus fill, whatever their [TvInfoGroup.onClick]. Both chip rows scroll edge to edge, and the chips
     * are the tab's focus stops.
     */
    Chips,
}

/** One keyword in a [TvDetailOverview]'s chip row: its [label], and the [onClick] that makes it a focus stop (null: plain text). */
data class TvKeyword(
    val label: String,
    val onClick: (() -> Unit)? = null,
)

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
 * [keywords] draw a section under the info grid: [keywordsLabel] over a row of [TvKeywordChip]s that scrolls edge to edge, the
 * gutters becoming padding inside the scroll so the first chip lines up with the text above and the rest scroll off both screen
 * edges unclipped. A chip with an [TvKeyword.onClick] is a focus stop: ↓ from the last line of the grid enters the row, ←/→ move
 * between chips, ↓ leaves to the next section and ↑ returns to the grid. Focus entering the tab from outside, such as the return
 * from the titles a chip opened, lands on the chip that last held focus, and only when none did on the last linked group.
 * No keywords, the default, draws nothing and leaves the tab as it was. A group's value is held to two lines.
 *
 * With [layout] [TvDetailOverviewLayout.Chips] the tab reads title, score row ([TvDetailTitle.rating] as the amber badge, then
 * [scores] as the hero draws them), synopsis, a genre chip row ([genresLabel] over [genres]), the keyword row, then the facts as
 * plain text. The chips are its focus stops, filled with the style's focus colours: ↓ from the genre row goes to the keyword row,
 * ↓ from the last row scrolls the facts into view on the tab's own read-only stop, and ↑ from there scrolls back and then returns
 * to the chip that left. Entering the tab from outside lands on the chip that last held focus, which is saved, so Back from the
 * titles a chip opened returns to it. [initialFocusedChip] is the index among the genre chips and then the keywords of one to draw
 * focused for a screenshot.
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
    keywordsLabel: String = "",
    keywords: List<TvKeyword> = emptyList(),
    initialFocusedKeyword: Int? = null,
    layout: TvDetailOverviewLayout = TvDetailOverviewLayout.Classic,
    scores: List<ExternalScore> = emptyList(),
    genresLabel: String = "",
    genres: List<TvKeyword> = emptyList(),
    initialFocusedChip: Int? = null,
) {
    if (layout == TvDetailOverviewLayout.Chips) {
        TvDetailOverviewChips(title, infoGroups, scores, genresLabel, genres, keywordsLabel, keywords, initialFocusedChip, modifier)
        return
    }
    val scroll = rememberScrollState()
    TvTopFadeSource { scroll.value.toFloat() }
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
    // The chip that last held focus, or -1 once a linked group has since: the entry prefers the chip, so Back from a keyword's titles
    // lands on the chip that opened them.
    var lastChip by rememberSaveable { mutableIntStateOf(NO_CHIP) }
    val chipRequesters = remember(keywords.size) { List(keywords.size) { FocusRequester() } }
    val chipsState = rememberLazyListState()
    Column(
        modifier = modifier
            // An entry from outside goes to the last linked group rather than to the tab's own stop, which would need ↓ to scroll
            // the synopsis before reaching it; with no linked group the entry is left to the search, which finds the tab's stop.
            .tvLateEntryFocusGroup {
                chipRequesters.getOrNull(lastChip) ?: linkRequesters.getOrNull(lastLink) ?: linkRequesters.firstOrNull()
            }.fillMaxSize()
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
        TvDetailInfoColumns(
            shown,
            initialFocusedGroup,
            selfRequester,
            linkRequesters,
            // Evaluated when ↓ is pressed: the row is lazy, so only a clickable chip that is composed has a node to take focus.
            downTo = if (keywords.any { it.onClick != null }) {
                {
                    val visible = chipsState.layoutInfo.visibleItemsInfo.map { it.index }
                    val target = visible.firstOrNull { keywords.getOrNull(it)?.onClick != null }
                    target?.let(chipRequesters::get) ?: FocusRequester.Default
                }
            } else {
                null
            },
        ) {
            lastLink = it
            lastChip = NO_CHIP
        }
        if (keywords.isNotEmpty()) {
            TvKeywordsSection(
                label = keywordsLabel,
                keywords = keywords,
                requesters = chipRequesters,
                state = chipsState,
                seeded = initialFocusedKeyword,
                upTo = linkRequesters.lastOrNull() ?: selfRequester,
                onChipFocused = { lastChip = it },
            )
        }
    }
}

/** The chips layout of [TvDetailOverview]: see [TvDetailOverviewLayout.Chips]. */
@Composable
private fun TvDetailOverviewChips(
    title: TvDetailTitle,
    infoGroups: List<TvInfoGroup>,
    scores: List<ExternalScore>,
    genresLabel: String,
    genres: List<TvKeyword>,
    keywordsLabel: String,
    keywords: List<TvKeyword>,
    seededChip: Int?,
    modifier: Modifier,
) {
    val scroll = rememberScrollState()
    TvTopFadeSource { scroll.value.toFloat() }
    val scope = rememberCoroutineScope()
    val step = with(LocalDensity.current) { dimensionResource(TvR.dimen.tv_detail_scroll_step).toPx() }
    var selfFocused by remember { mutableStateOf(false) }
    val selfRequester = remember { FocusRequester() }
    val chips = genres + keywords
    val requesters = remember(chips.size) { List(chips.size) { FocusRequester() } }
    // Saved, so a return to a page disposed under the one a chip opened lands on that chip; -1 until one has held focus.
    var lastChip by rememberSaveable { mutableIntStateOf(NO_CHIP) }
    // Which chip holds focus now, and where the scroll stood when ↓ from the last row moved focus to the tab's stop.
    var focusedChip by remember { mutableIntStateOf(NO_CHIP) }
    var leftChipAt by remember { mutableIntStateOf(NO_CHIP) }
    val genreState = rememberLazyListState()
    val keywordState = rememberLazyListState()
    val lastRowStart = if (keywords.isNotEmpty()) genres.size else 0
    val facts = infoGroups.filter { it.value.isNotBlank() }.map { it.copy(onClick = null) }
    Column(
        modifier = modifier
            .tvLateEntryFocusGroup {
                requesters.getOrNull(lastChip)?.takeIf { chips[lastChip].onClick != null }
                    ?: chips.indexOfFirst { it.onClick != null }.takeIf { it >= 0 }?.let(requesters::get)
            }.fillMaxSize()
            .onPreviewKeyEvent { event ->
                if (event.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                when {
                    // ↓ from the last chip row reads on: the tab's own stop takes focus and scrolls the facts into view.
                    !selfFocused && event.key == Key.DirectionDown && focusedChip >= lastRowStart && scroll.canScrollForward -> {
                        leftChipAt = scroll.value
                        selfRequester.tryRequestFocus()
                        scope.launch { scroll.animateScrollBy(step) }
                        true
                    }
                    !selfFocused -> false
                    event.key == Key.DirectionDown -> scroll.canScrollForward.also { if (it) scope.launch { scroll.animateScrollBy(step) } }
                    event.key == Key.DirectionUp && leftChipAt != NO_CHIP && scroll.value <= leftChipAt -> {
                        leftChipAt = NO_CHIP
                        requesters.getOrNull(lastChip)?.tryRequestFocus() ?: false
                    }
                    event.key == Key.DirectionUp -> {
                        val back = if (leftChipAt != NO_CHIP) minOf(step, (scroll.value - leftChipAt).toFloat()) else step
                        scroll.canScrollBackward.also { if (it) scope.launch { scroll.animateScrollBy(-back) } }
                    }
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
        if (title.rating != null || scores.isNotEmpty()) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(TvR.dimen.tv_detail_meta_gap) * 2),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TvRatingBadge(title.rating)
                TvExpandingHeroFacts(status = null, scores = scores)
            }
        }
        Text(
            text = title.overview,
            style = MaterialTheme.typography.bodyLarge,
            color = BingeTheme.colors.onScrim,
            modifier = Modifier.width(dimensionResource(TvR.dimen.tv_overview_text_max_width)),
        )
        if (genres.isNotEmpty()) {
            TvKeywordsSection(
                label = genresLabel,
                keywords = genres,
                requesters = requesters.subList(0, genres.size),
                state = genreState,
                seeded = seededChip?.takeIf { it < genres.size },
                upTo = null,
                onChipFocused = { lastChip = it },
                onChipFocusChanged = { index, focused ->
                    focusedChip =
                        if (focused) {
                            index
                        } else if (focusedChip == index) {
                            NO_CHIP
                        } else {
                            focusedChip
                        }
                },
            )
        }
        if (keywords.isNotEmpty()) {
            TvKeywordsSection(
                label = keywordsLabel,
                keywords = keywords,
                requesters = requesters.subList(genres.size, chips.size),
                state = keywordState,
                seeded = seededChip?.minus(genres.size)?.takeIf { it >= 0 },
                upTo = null,
                onChipFocused = { lastChip = genres.size + it },
                onChipFocusChanged = { index, focused ->
                    val at = genres.size + index
                    focusedChip = if (focused) {
                        at
                    } else if (focusedChip == at) {
                        NO_CHIP
                    } else {
                        focusedChip
                    }
                },
            )
        }
        Spacer(Modifier.height(dimensionResource(DesR.dimen.padding_s)))
        TvDetailInfoColumns(facts, null, selfRequester, emptyList(), null) {}
    }
}

/** The fields across the full width, a fixed number to a line, so a long value wraps in its own column. */
@Composable
private fun TvDetailInfoColumns(
    shown: List<TvInfoGroup>,
    seededIndex: Int?,
    tabStop: FocusRequester,
    linkRequesters: List<FocusRequester>,
    downTo: (() -> FocusRequester)? = null,
    onLinkFocused: (Int) -> Unit,
) {
    val firstLinkedLine = shown.indexOfFirst { it.onClick != null } / INFO_COLUMNS
    // Each group's place among the linked ones, so the tab can route an entry back to the one that last held focus.
    val linkIndex = shown.runningFold(0) { count, group -> if (group.onClick != null) count + 1 else count }
    val lines = shown.chunked(INFO_COLUMNS)
    lines.forEachIndexed { lineIndex, line ->
        Row(horizontalArrangement = Arrangement.spacedBy(dimensionResource(TvR.dimen.tv_detail_column_gap))) {
            line.forEachIndexed { column, group ->
                val index = lineIndex * INFO_COLUMNS + column
                val link = linkIndex[index]
                TvInfoGroupCell(
                    group,
                    Modifier.weight(1f),
                    seeded = seededIndex != null && index == seededIndex,
                    upTo = if (lineIndex == firstLinkedLine) tabStop else null,
                    downTo = if (lineIndex == lines.lastIndex) downTo else null,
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
    downTo: (() -> FocusRequester)? = null,
    requester: FocusRequester? = null,
    onFocused: () -> Unit = {},
) {
    val onClick = group.onClick
    val source = remember { MutableInteractionSource() }
    val focused = seeded || source.collectIsFocusedAsState().value
    val active = onClick != null && focused
    val labelColor = tvFocusContentColor(active, MaterialTheme.colorScheme.onSurfaceVariant)
    val valueColor = tvFocusContentColor(active, BingeTheme.colors.onScrim)
    val text: @Composable (Modifier) -> Unit = { textModifier ->
        Column(textModifier) {
            Text(text = group.label, style = MaterialTheme.typography.labelMedium, color = labelColor)
            Text(
                text = group.value,
                style = MaterialTheme.typography.bodyMedium,
                color = valueColor,
                maxLines = VALUE_MAX_LINES,
                overflow = TextOverflow.Ellipsis,
            )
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
            .then(if (downTo != null) Modifier.focusProperties { down = downTo() } else Modifier)
            .then(if (requester != null) Modifier.focusRequester(requester) else Modifier)
            .onFocusChanged { if (it.isFocused) onFocused() }
            .clip(BingeShapes.TvListItem)
            .tvFocusFill(isFocused = focused, shape = BingeShapes.TvListItem)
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

/** The labelled chip row. It breaks out of the tab's side padding and puts the gutters back as padding inside the scroll. */
@Composable
private fun TvKeywordsSection(
    label: String,
    keywords: List<TvKeyword>,
    requesters: List<FocusRequester>,
    state: LazyListState,
    seeded: Int?,
    upTo: FocusRequester?,
    onChipFocused: (Int) -> Unit,
    onChipFocusChanged: (index: Int, focused: Boolean) -> Unit = { _, _ -> },
) {
    val start = tvContentGutterStart()
    val end = dimensionResource(TvR.dimen.tv_overscan_horizontal)
    Column(
        modifier = Modifier.bleedSides(start, end),
        verticalArrangement = Arrangement.spacedBy(dimensionResource(DesR.dimen.padding_s)),
    ) {
        if (label.isNotBlank()) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = start),
            )
        }
        LazyRow(
            state = state,
            contentPadding = PaddingValues(start = start, end = end),
            horizontalArrangement = Arrangement.spacedBy(dimensionResource(DesR.dimen.padding_s)),
        ) {
            itemsIndexed(keywords) { index, keyword ->
                TvKeywordChip(
                    label = keyword.label,
                    onClick = keyword.onClick,
                    initiallyFocused = seeded == index,
                    modifier = Modifier
                        // A plain chip takes no focus, so a requester on it would have nothing to find.
                        .then(
                            if (keyword.onClick != null) {
                                Modifier
                                    .then(if (upTo != null) Modifier.focusProperties { up = upTo } else Modifier)
                                    .focusRequester(requesters[index])
                                    .onFocusChanged {
                                        onChipFocusChanged(index, it.isFocused)
                                        if (it.isFocused) onChipFocused(index)
                                    }
                            } else {
                                Modifier
                            },
                        ),
                )
            }
        }
    }
}

/** Lets the content take [start] and [end] more width than it is offered and sit [start] to the left: the side padding it is under is undone. */
private fun Modifier.bleedSides(start: Dp, end: Dp): Modifier =
    layout { measurable, constraints ->
        val s = start.roundToPx()
        val e = end.roundToPx()
        val wide = if (constraints.hasBoundedWidth) constraints.maxWidth + s + e else constraints.maxWidth
        val placeable = measurable.measure(Constraints(minWidth = 0, maxWidth = wide, minHeight = 0, maxHeight = constraints.maxHeight))
        layout((placeable.width - s - e).coerceAtLeast(0), placeable.height) { placeable.place(-s, 0) }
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
