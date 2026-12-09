package com.binge.designsystem.component

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.triStateToggleable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Badge
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.layout.IntrinsicMeasurable
import androidx.compose.ui.layout.IntrinsicMeasureScope
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasurePolicy
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.collapse
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.expand
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import com.binge.designsystem.DISABLED_ALPHA
import com.binge.designsystem.R
import com.binge.designsystem.badgeCountLabel
import com.binge.designsystem.theme.BingeShapes
import com.binge.designsystem.theme.tonalContainer
import com.binge.designsystem.uppercaseLocalised

/**
 * A titled group of list items on one clipped surface, dividers between them. The title is
 * marked `heading()` so TalkBack can jump group to group rather than walking every row — a
 * screen of grouped items runs to a dozen groups.
 *
 * [rowVerticalPadding] is the breathing room above and below each row's content. It defaults to the
 * shared token so every group stays alike; a caller that wants roomier rows — a sheet whose
 * rows are its main content — passes its own. [titleSpacing] is the gap between the title and the
 * first row. [belowRows] draws inside the same surface after the last row, for a caller whose row
 * expands into more content; it owns its own divider.
 *
 * @need group related settings or list items under a title on one surface
 * @group rows
 * @replaces a hand-built titled Column of rows with dividers
 */
@Composable
fun ItemGroup(
    title: String?,
    rows: List<ListItem>,
    modifier: Modifier = Modifier,
    rowVerticalPadding: Dp = dimensionResource(R.dimen.item_group_row_padding_v),
    titleSpacing: Dp = dimensionResource(R.dimen.padding_s),
    belowRows: (@Composable ColumnScope.() -> Unit)? = null,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        if (!title.isNullOrBlank()) {
            Text(
                text = title.uppercaseLocalised(),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                // 8dp inside the group renders 24dp from the screen edge, since the group sits
                // inside the screen's 16dp horizontal content padding.
                modifier = Modifier
                    .padding(horizontal = dimensionResource(R.dimen.padding_s))
                    .padding(bottom = titleSpacing)
                    .semantics { heading() },
            )
        }
        Column(
            modifier = Modifier
                .clip(BingeShapes.Large)
                .background(MaterialTheme.colorScheme.surfaceContainer),
        ) {
            ItemRows(rows = rows, rowVerticalPadding = rowVerticalPadding)
            belowRows?.invoke(this)
        }
    }
}

/**
 * The rows of an [ItemGroup] with their dividers and no surface, for a card that supplies its own.
 *
 * @need show list items with dividers on a surface of your own
 * @group rows
 * @replaces a hand-built Column of rows with dividers
 */
@Composable
fun ItemRows(
    rows: List<ListItem>,
    modifier: Modifier = Modifier,
    rowVerticalPadding: Dp = dimensionResource(R.dimen.item_group_row_padding_v),
) {
    Column(modifier = modifier.fillMaxWidth()) {
        rows.forEachIndexed { index, row ->
            ListItemView(row = row, verticalPadding = rowVerticalPadding)
            if (index < rows.lastIndex) {
                HorizontalDivider(
                    thickness = dimensionResource(R.dimen.hairline_thickness),
                    color = MaterialTheme.colorScheme.outlineVariant,
                    modifier = Modifier.padding(start = dimensionResource(R.dimen.item_group_row_padding_h)),
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ListItemView(
    row: ListItem,
    verticalPadding: Dp,
    modifier: Modifier = Modifier,
) {
    val interactive = row.clickable && !row.loading && row.enabled
    val external = interactive && row.switchState == null && row.trailingContent == null && row.destination == ListItemDestination.External
    val externalDescription = stringResource(R.string.cd_list_item_external)
    val loadingDescription = stringResource(R.string.cd_list_item_loading)
    val expandedDescription = stringResource(if (row.expanded == true) R.string.cd_group_expanded else R.string.cd_group_collapsed)
    val connectorModifier = row.connector?.let { listItemConnector(it, verticalPadding) } ?: Modifier
    Row(
        modifier = modifier
            .fillMaxWidth()
            .alpha(if (row.enabled) 1f else DISABLED_ALPHA)
            .semantics {
                selected = row.selected
                if (row.loading) stateDescription = loadingDescription
                // Appended to the row's own merged node rather than a contentDescription on the trailing
                // icon, so a screen reader announces one node ("Help, Opens in browser, Button")
                // instead of reading the icon as a second stop.
                if (external) stateDescription = externalDescription
                // Deliberately replaces "In progress" on a loading header: the group shows its own loading body.
                if (row.expanded != null) {
                    stateDescription = expandedDescription
                    if (interactive) {
                        if (row.expanded) {
                            collapse {
                                row.onClick()
                                true
                            }
                        } else {
                            expand {
                                row.onClick()
                                true
                            }
                        }
                    }
                }
            }
            // Found by a key and highlighted when a screen opens on this row; nothing without a key.
            .rowFocusTarget(row.key)
            // The wash sits outside the click, so the ripple draws over it rather than under it.
            .background(if (row.selected) MaterialTheme.colorScheme.primary.tonalContainer() else Color.Transparent)
            .then(rowActionModifier(row, interactive))
            .then(connectorModifier)
            .padding(
                horizontal = dimensionResource(R.dimen.item_group_row_padding_h),
                vertical = verticalPadding,
            ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (row.connector != null) {
            // Just past the connector's curve: half the parent's icon to its axis, the curve, then a small gap.
            Spacer(
                Modifier.width(
                    dimensionResource(R.dimen.item_group_icon_size) / 2 +
                        dimensionResource(R.dimen.item_group_connector_radius) +
                        dimensionResource(R.dimen.padding_s),
                ),
            )
        }
        // Level with the first line of text, so a wrapping row's icon does not drift to its middle.
        Box(Modifier.align(Alignment.Top)) {
            if (row.leadingContent != null) {
                row.leadingContent.invoke()
            } else {
                BingeIconPlate(
                    painter = row.iconPainter?.invoke() ?: rememberVectorPainter(row.icon),
                    tint = row.iconTint,
                )
            }
        }
        Spacer(Modifier.width(dimensionResource(R.dimen.account_card_spacing)))
        val chevron = interactive && row.destination != ListItemDestination.Action
        val trails =
            row.badgeAlert ||
                (row.badgeCount ?: 0) > 0 ||
                row.loading ||
                row.trailingContent != null ||
                row.switchState != null ||
                row.expanded != null ||
                external ||
                chevron
        val labelStyle = MaterialTheme.typography.titleMedium
        LabelAndTrailing(
            gap = dimensionResource(R.dimen.row_trailing_control_gap),
            longestWord = longestWordWidth(row.label, labelStyle),
            modifier = Modifier.weight(1f),
            label = {
                Column {
                    Text(
                        text = row.label,
                        style = labelStyle,
                        color = if (row.destination == ListItemDestination.Action && row.enabled) {
                            row.iconTint ?: MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        },
                    )
                    if (row.detailLoading) {
                        Spacer(Modifier.size(dimensionResource(R.dimen.account_group_label_detail_spacing)))
                        DetailSkeletonLine()
                    } else if (!row.detail.isNullOrBlank()) {
                        Spacer(Modifier.size(dimensionResource(R.dimen.account_group_label_detail_spacing)))
                        Text(
                            text = row.detail,
                            style = MaterialTheme.typography.bodySmall,
                            color = row.detailColor ?: MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = row.supportingMaxLines,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    row.note?.let { RowNote(it) }
                }
            },
            trailing = if (!trails) {
                null
            } else {
                {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (row.badgeAlert) {
                            Badge { Text(stringResource(R.string.badge_alert)) }
                            Spacer(Modifier.width(dimensionResource(R.dimen.padding_s)))
                        } else if (row.badgeCount != null && row.badgeCount > 0) {
                            CountBadge(count = row.badgeCount, tint = row.badgeTint)
                            Spacer(Modifier.width(dimensionResource(R.dimen.padding_s)))
                        }
                        val switchState = row.switchState
                        when {
                            row.loading -> BingeLoadingIndicator(
                                modifier = Modifier.size(dimensionResource(R.dimen.item_group_loading_size)),
                            )
                            row.trailingContent != null -> row.trailingContent.invoke()
                            // The row is the control, so its switch looks enabled only when tapping the row would toggle it.
                            switchState != null -> RowSwitch(state = switchState, enabled = interactive)
                            row.expanded != null -> {
                                Icon(
                                    imageVector = if (row.expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            external -> {
                                // Not ExternalLinkIcon: a row's trailing icon is the row's 24dp, as its chevron is, where that glyph is the chip's 18dp.
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            chevron -> {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            },
        )
    }
}

/**
 * A row's label with its trailing content at the end, where the label is guaranteed a floor.
 *
 * A plain row measures the trailing content first and gives the label what is left, so at a large font a wide
 * trailing slot left the label no width and its text wrapped a character a line. Here the trailing content is capped
 * so the label keeps its natural width when that is small, and otherwise at least its longest word and a third of the
 * room. A trailing slot that fits beside that floor is laid out as it always was; one that does not is given less
 * width, and must cope with it, by ellipsizing or wrapping its own content. It is never given less than its own minimum width,
 * so a label with a word wider than the row wraps by character beside it rather than squeezing it out.
 */
@Composable
private fun LabelAndTrailing(
    gap: Dp,
    longestWord: Int,
    label: @Composable () -> Unit,
    trailing: (@Composable () -> Unit)?,
    modifier: Modifier = Modifier,
) {
    Layout(
        content = {
            // In this order: the policy reads the first child as the label and the second, when there is one, as the trailing.
            Box { label() }
            if (trailing != null) Box { trailing() }
        },
        modifier = modifier,
        measurePolicy = LabelAndTrailingPolicy(gap, longestWord),
    )
}

/**
 * The width in pixels of the longest run of a label between spaces, hyphens included, on one line. A hyphenated word is
 * one unit here, so a label is never narrowed to where it breaks inside such a word.
 */
@Composable
private fun longestWordWidth(label: String, style: TextStyle): Int {
    val measurer = rememberTextMeasurer()
    val density = LocalDensity.current
    val direction = LocalLayoutDirection.current
    return remember(label, style, density, direction) {
        label.split(' ', '\n').maxOf { word ->
            if (word.isEmpty()) {
                0
            } else {
                measurer.measure(word, style, softWrap = false, density = density, layoutDirection = direction).size.width
            }
        }
    }
}

/** The share of the row a label is held to at least, when its natural width is more than that. */
private const val LABEL_FLOOR_FRACTION = 0.34f

private class LabelAndTrailingPolicy(
    private val gap: Dp,
    private val longestWord: Int,
) : MeasurePolicy {
    override fun MeasureScope.measure(measurables: List<Measurable>, constraints: Constraints): MeasureResult {
        val label = measurables.first()
        val trailing = measurables.getOrNull(1)
        val width = if (constraints.hasBoundedWidth) constraints.maxWidth else null
        val gapPx = if (trailing != null) gap.roundToPx() else 0
        val loose = constraints.copy(minWidth = 0, minHeight = 0)
        val trailingPlaceable =
            trailing?.measure(
                if (width == null) loose else loose.copy(maxWidth = trailingBudget(label, trailing, width - gapPx)),
            )
        val labelMax = if (width == null) Constraints.Infinity else (width - gapPx - (trailingPlaceable?.width ?: 0)).coerceAtLeast(0)
        val labelPlaceable = label.measure(loose.copy(minWidth = if (width == null) 0 else labelMax, maxWidth = labelMax))
        val rowWidth = width ?: (labelPlaceable.width + gapPx + (trailingPlaceable?.width ?: 0))
        val height = maxOf(labelPlaceable.height, trailingPlaceable?.height ?: 0).coerceIn(constraints.minHeight, constraints.maxHeight)
        return layout(rowWidth, height) {
            // The alignment's own rounding, as a row's children get, so a label sits where it did.
            labelPlaceable.placeRelative(0, Alignment.CenterVertically.align(labelPlaceable.height, height))
            trailingPlaceable?.placeRelative(
                rowWidth - trailingPlaceable.width,
                Alignment.CenterVertically.align(trailingPlaceable.height, height),
            )
        }
    }

    /**
     * What the trailing content may take: the room left once the label has its floor. When the label's longest word is wider
     * than the row it cannot be kept whole, and as its floor the word would take the whole row and leave the trailing content
     * nothing. The trailing content then keeps at least its own minimum width, and the label wraps by character in what is left.
     * A word that fits is still kept whole, ahead of the trailing content's minimum.
     */
    private fun trailingBudget(
        label: IntrinsicMeasurable,
        trailing: IntrinsicMeasurable,
        available: Int,
    ): Int {
        val natural = label.maxIntrinsicWidth(0)
        // A text's own minimum intrinsic width ends a word at a hyphen, but a line does not always break there, so a word that
        // fits the row is measured whole. One wider than the row cannot be kept whole, and keeps the text's own minimum.
        val word = if (longestWord <= available) maxOf(label.minIntrinsicWidth(0), longestWord) else label.minIntrinsicWidth(0)
        val floor = minOf(natural, maxOf(word, (available * LABEL_FLOOR_FRACTION).toInt())).coerceAtMost(available)
        val left = (available - floor).coerceAtLeast(0)
        return if (longestWord > available) maxOf(left, minOf(trailing.minIntrinsicWidth(0), available)) else left
    }

    override fun IntrinsicMeasureScope.minIntrinsicWidth(measurables: List<IntrinsicMeasurable>, height: Int): Int =
        measurables.sumOf { it.minIntrinsicWidth(height) } + gapIfTrailing(measurables)

    override fun IntrinsicMeasureScope.maxIntrinsicWidth(measurables: List<IntrinsicMeasurable>, height: Int): Int =
        measurables.sumOf { it.maxIntrinsicWidth(height) } + gapIfTrailing(measurables)

    override fun IntrinsicMeasureScope.minIntrinsicHeight(measurables: List<IntrinsicMeasurable>, width: Int): Int =
        heightAt(measurables, width)

    override fun IntrinsicMeasureScope.maxIntrinsicHeight(measurables: List<IntrinsicMeasurable>, width: Int): Int =
        heightAt(measurables, width)

    private fun IntrinsicMeasureScope.gapIfTrailing(measurables: List<IntrinsicMeasurable>): Int =
        if (measurables.size > 1) gap.roundToPx() else 0

    private fun IntrinsicMeasureScope.heightAt(measurables: List<IntrinsicMeasurable>, width: Int): Int {
        val label = measurables.first()
        val trailing = measurables.getOrNull(1)
        val gapPx = gapIfTrailing(measurables)
        val trailingWidth = trailing?.let { minOf(it.maxIntrinsicWidth(0), trailingBudget(label, it, width - gapPx)) } ?: 0
        val labelWidth = (width - gapPx - trailingWidth).coerceAtLeast(0)
        return maxOf(label.minIntrinsicHeight(labelWidth), trailing?.minIntrinsicHeight(trailingWidth) ?: 0)
    }
}

/**
 * The row's tap. A switch row is one `Role.Switch` toggleable and a tick row one `Role.Checkbox`, so the state
 * reaches a screen reader; a choice row one `Role.RadioButton` selectable; every other row keeps the `Role.Button` click and its long-press.
 */
@OptIn(ExperimentalFoundationApi::class)
private fun rowActionModifier(row: ListItem, interactive: Boolean): Modifier {
    val switchState = row.switchState
    return if (switchState != null) {
        Modifier.triStateToggleable(
            state = switchState,
            enabled = interactive,
            role = Role.Switch,
            onClick = row.onClick,
        )
    } else if (row.checked != null) {
        Modifier.triStateToggleable(
            state = ToggleableState(row.checked),
            enabled = interactive,
            role = Role.Checkbox,
            onClick = row.onClick,
        )
    } else if (row.choice) {
        Modifier.selectable(selected = row.selected, enabled = interactive, role = Role.RadioButton, onClick = row.onClick)
    } else {
        Modifier.combinedClickable(
            enabled = interactive,
            role = Role.Button,
            onClick = row.onClick,
            onLongClickLabel = row.onLongClickLabel,
            onLongClick = row.onLongClick,
        )
    }
}

/** A switch row's control: on or off as Material draws it, and indeterminate as off with a dash on its thumb. */
@Composable
private fun RowSwitch(state: ToggleableState, enabled: Boolean) {
    Switch(
        checked = state == ToggleableState.On,
        onCheckedChange = null,
        enabled = enabled,
        colors = bingeSwitchColors(),
        thumbContent =
            if (state == ToggleableState.Indeterminate) {
                { Icon(Icons.Filled.Remove, contentDescription = null, modifier = Modifier.size(SwitchDefaults.IconSize)) }
            } else {
                null
            },
    )
}

/** The row's count: a tonal pill in [tint] when given (matching the row's sentiment), else the default badge. */
@Composable
private fun CountBadge(count: Int, tint: Color?) {
    if (tint == null) {
        Badge { Text(badgeCountLabel(count)) }
    } else {
        Text(
            text = badgeCountLabel(count),
            style = MaterialTheme.typography.labelMedium,
            color = tint,
            modifier = Modifier
                .clip(BingeShapes.Pill)
                .background(tint.tonalContainer())
                .padding(
                    horizontal = dimensionResource(R.dimen.padding_s),
                    vertical = dimensionResource(R.dimen.padding_xxs),
                ),
        )
    }
}

/**
 * Draws [connector] across the row's full height, past its vertical padding and over the divider
 * below, so the line stays continuous down a run of rows. It sits on the parent icon's axis and
 * mirrors in right-to-left layouts. The curve turns at the child icon's axis: the row's middle while the row is
 * one icon tall, and [verticalPadding] plus half the icon once the text wraps and the icon stays at the top.
 */
@Composable
private fun listItemConnector(connector: ListItemConnector, verticalPadding: Dp): Modifier {
    val color = MaterialTheme.colorScheme.outline
    val strokeWidth = with(LocalDensity.current) { dimensionResource(R.dimen.hairline_thickness).toPx() }
    val axis = with(LocalDensity.current) {
        (dimensionResource(R.dimen.item_group_row_padding_h) + dimensionResource(R.dimen.item_group_icon_size) / 2).toPx()
    }
    // The curve ends where it turns; the child's icon starts a small gap after it.
    val iconAxisY = with(LocalDensity.current) {
        (verticalPadding + dimensionResource(R.dimen.item_group_icon_size) / 2).toPx()
    }
    val reach = with(LocalDensity.current) { dimensionResource(R.dimen.item_group_connector_radius).toPx() }
    val radius = with(LocalDensity.current) { dimensionResource(R.dimen.item_group_connector_radius).toPx() }
    return Modifier.drawBehind {
        val rtl = layoutDirection == LayoutDirection.Rtl

        fun x(value: Float) = if (rtl) size.width - value else value
        val midY = minOf(size.height / 2, iconAxisY)
        val curve = Path().apply {
            moveTo(x(axis), 0f)
            lineTo(x(axis), midY - radius)
            quadraticTo(x(axis), midY, x(axis + radius), midY)
            lineTo(x(axis + reach), midY)
        }
        drawPath(curve, color, style = Stroke(width = strokeWidth))
        if (connector == ListItemConnector.Continue) {
            // The hairline divider sits just below the row; run the line through it.
            drawLine(color, Offset(x(axis), 0f), Offset(x(axis), size.height + strokeWidth), strokeWidth)
        }
    }
}

/**
 * [ListItem.detailLoading]'s placeholder: a line of the detail's own type, so the row is as tall now as when the detail
 * lands, under a skeleton about a short summary's width. A screen reader hears it as in progress.
 */
@Composable
private fun DetailSkeletonLine() {
    val inProgress = stringResource(R.string.cd_list_item_loading)
    BlankTextPlate(
        style = MaterialTheme.typography.bodySmall,
        modifier = Modifier
            .fillMaxWidth(DETAIL_SKELETON_FRACTION)
            .clearAndSetSemantics { contentDescription = inProgress },
        text = NBSP,
        shape = BingeShapes.ElementSmall,
        inset = dimensionResource(R.dimen.zero),
    )
}

private const val DETAIL_SKELETON_FRACTION = 0.55f

/** A line's height with nothing to read: the skeleton covers it. */
private const val NBSP = "\u00A0"

/** [ListItem.note]: its icon and text on one line under the detail, in the error colour for a warning. */
@Composable
private fun RowNote(note: ListItemNote) {
    val color = if (note.warning) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
    Spacer(Modifier.size(dimensionResource(R.dimen.account_group_label_detail_spacing)))
    Row(verticalAlignment = Alignment.CenterVertically) {
        note.icon?.let {
            Icon(
                imageVector = it,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(dimensionResource(R.dimen.list_item_note_icon_size)),
            )
            Spacer(Modifier.width(dimensionResource(R.dimen.padding_xs)))
        }
        Text(
            text = note.text,
            style = MaterialTheme.typography.bodySmall,
            color = color,
            maxLines = NOTE_MAX_LINES,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

private const val NOTE_MAX_LINES = 2
