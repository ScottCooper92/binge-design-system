package com.binge.designsystem.tv.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.style.TextOverflow
import androidx.tv.material3.ListItemColors
import androidx.tv.material3.ListItemDefaults
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.binge.designsystem.DISABLED_ALPHA
import com.binge.designsystem.theme.BingeShapes
import com.binge.designsystem.tv.focus.TvArrivalFocus
import com.binge.designsystem.tv.focus.tvArrivalTarget
import com.binge.designsystem.tv.focus.tvClickable
import com.binge.designsystem.tv.focus.tvFocusContentColor
import com.binge.designsystem.tv.theme.tvStyle
import com.binge.designsystem.R as DesR
import com.binge.designsystem.tv.R as TvR

/**
 * A titled set of mutually exclusive options, stacked so a long label has the row's width to itself.
 *
 * **OK is the commit.** The chosen option carries a [TvSelectedTick], and moving focus across the rows changes
 * nothing until the user presses. Pressing the option already chosen is a no-op, guarded here so no caller has to
 * remember to. With no [choices] it draws nothing, title included.
 *
 * [initialFocusedLabel] seeds one row as focused for a frame; production passes null. [arrival] makes the first row
 * the one the page lands on. [choiceIcon] gives a choice the icon its row leads with, on its tinted plate: the
 * choice's own where each has one, otherwise the setting's. Null draws no icon.
 *
 * @need pick one option from a short list on tv
 * @group tv
 * @replaces a hand-built Column of selectable rows under a title
 */
@Composable
fun <T> TvOptionGroup(
    title: String,
    choices: List<Pair<T, String>>,
    selected: T?,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
    initialFocusedLabel: String? = null,
    arrival: TvArrivalFocus? = null,
    choiceIcon: (T) -> ImageVector? = { null },
) {
    if (choices.isEmpty()) return
    Column(
        modifier = modifier.width(dimensionResource(TvR.dimen.tv_text_field_width)).selectableGroup(),
        verticalArrangement = Arrangement.spacedBy(dimensionResource(TvR.dimen.tv_option_row_gap)),
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        choices.forEachIndexed { index, (key, label) ->
            val isSelected = key == selected
            TvOptionRow(
                label = label,
                selected = isSelected,
                onClick = { if (!isSelected) onSelect(key) },
                initiallyFocused = label == initialFocusedLabel,
                icon = choiceIcon(key),
                modifier = if (index == 0 && arrival != null) Modifier.tvArrivalTarget(arrival) else Modifier,
            )
        }
    }
}

/**
 * One option, drawn with the one TV row layout: its label, and a [TvSelectedTick] when [selected].
 *
 * Focus is the fill and selection is the tick, and the two are independent: the current value keeps its tick while
 * focus passes over it. The chosen option's label and tick take the accent at rest, and invert with the fill. The
 * row never scales on focus. [trailingContent] sits before the tick, for a short value the option carries. [initiallyFocused]
 * paints the row focused for a frame, which fires no focus events; production passes false. [supportingText] sits
 * under the label: what choosing the option does, on one ellipsized line. [supportingLines] lets it wrap, for a line
 * that has to be read in full, such as an address the user is about to trust; the row grows with it. While [saving], the tick's place holds a spinner instead, in
 * the tick's box so nothing moves, and the row announces that it is in progress: for a choice that applies at once but takes
 * a moment to land. The caller decides what a press does meanwhile.
 *
 * @need show one selectable option as a tv list row
 * @group tv
 * @replaces a hand-built selectable row with a tick
 */
@Composable
fun TvOptionRow(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    initiallyFocused: Boolean = false,
    trailingContent: (@Composable () -> Unit)? = null,
    icon: ImageVector? = null,
    supportingText: String? = null,
    saving: Boolean = false,
    supportingLines: Int = 1,
) {
    var focused by remember { mutableStateOf(initiallyFocused) }
    val savingDescription = stringResource(DesR.string.cd_list_item_loading)
    val scheme = MaterialTheme.colorScheme
    TvRowLayout(
        label = label,
        // The chosen option's label and tick take the accent at rest and invert with the fill.
        content = tvFocusContentColor(isFocused = focused, resting = if (selected) scheme.primary else scheme.onSurface),
        supporting = tvFocusContentColor(isFocused = focused, resting = scheme.onSurfaceVariant),
        modifier =
            modifier
                .fillMaxWidth()
                .clip(BingeShapes.TvListItem)
                // One background whose colour changes, so the modifier chain keeps its shape as focus moves.
                .background(if (focused) MaterialTheme.tvStyle.focusContainer else scheme.surface)
                // One of a set, so it announces as a radio button, as the checkbox row announces as a checkbox.
                .tvClickable(role = Role.RadioButton, onFocusChanged = { focused = it }, onClick = onClick)
                .semantics {
                    this.selected = selected
                    if (saving) stateDescription = savingDescription
                },
        icon = icon,
        iconTint = MaterialTheme.tvStyle.rowIcon,
        isFocused = focused,
        selected = selected,
        supportingText = supportingText,
        leading = null,
        reserveSupportingLine = false,
        supportingMaxLines = supportingLines,
        trailing = trailingContent,
        saving = saving,
    )
}

/**
 * One yes-or-no setting as a row the remote can reach: a box that takes a tick when [checked], then its [label].
 * OK flips it through [onCheckedChange].
 *
 * Not [enabled], it is dimmed and OK does nothing, but it keeps focus so the remote does not lose its place. An [icon]
 * follows the box on its tinted plate, and [supportingText] adds one ellipsized line saying what the setting does.
 * [initiallyFocused] paints the row focused for a frame; production passes false.
 *
 * [excluded] makes it a third state, ruled out rather than chosen: the box carries the excluded mark in place of the
 * tick, and the row announces as indeterminate and excluded. [leading] replaces [icon] with a mark of the caller's own,
 * such as a logo, in the same place.
 *
 * @need toggle a yes-or-no setting with a remote
 * @group tv
 * @replaces a hand-built Row of checkbox and label
 */
@Composable
fun TvCheckboxRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    initiallyFocused: Boolean = false,
    icon: ImageVector? = null,
    supportingText: String? = null,
    excluded: Boolean = false,
    leading: (@Composable () -> Unit)? = null,
) {
    var focused by remember { mutableStateOf(initiallyFocused) }
    val excludedDescription = stringResource(DesR.string.cd_option_excluded)
    val scheme = MaterialTheme.colorScheme
    val content = tvFocusContentColor(isFocused = focused, resting = scheme.onSurface)
    TvRowLayout(
        label = label,
        content = content,
        supporting = tvFocusContentColor(isFocused = focused, resting = scheme.onSurfaceVariant),
        modifier =
            modifier
                .fillMaxWidth()
                // Dimmed, and still in the focus order, so the remote does not lose its place.
                .alpha(if (enabled) 1f else DISABLED_ALPHA)
                .clip(BingeShapes.TvListItem)
                .background(if (focused) MaterialTheme.tvStyle.focusContainer else Color.Transparent)
                .tvClickable(
                    enabled = enabled,
                    role = Role.Checkbox,
                    onFocusChanged = { focused = it },
                    onClick = { onCheckedChange(!checked) },
                ).semantics {
                    toggleableState = if (excluded) ToggleableState.Indeterminate else ToggleableState(checked)
                    if (excluded) stateDescription = excludedDescription
                },
        icon = null,
        iconTint = MaterialTheme.tvStyle.rowIcon,
        isFocused = focused,
        selected = false,
        supportingText = supportingText,
        leading = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(DesR.dimen.padding_s)),
            ) {
                CheckboxMark(checked = checked, excluded = excluded, color = content)
                if (leading != null) leading() else icon?.let { TvRowIcon(icon = it, isFocused = focused) }
            }
        },
        reserveSupportingLine = false,
    )
}

/**
 * A `ListItem`'s colours for a row at [emphasis], handed over as its **resting** pair so a hoisted emphasis paints
 * even though the row owns no focus flag. The focused pair is the full focus fill whatever the emphasis.
 *
 * Selection takes the same colours as its unselected counterpart. A row passes its selection to `ListItem` so a
 * screen reader hears it, and selection is marked by [TvSelectedTick], never by a container of its own.
 */
@Composable
fun tvRowListItemColors(
    emphasis: TvRowEmphasis,
    restingContainer: Color,
    restingContent: Color,
): ListItemColors {
    val container = emphasis.containerColor(resting = restingContainer)
    val content = emphasis.contentColor(resting = restingContent)
    val focusedContainer = MaterialTheme.tvStyle.focusContainer
    val focusedContent = MaterialTheme.tvStyle.onFocusContainer
    return ListItemDefaults.colors(
        containerColor = container,
        contentColor = content,
        focusedContainerColor = focusedContainer,
        focusedContentColor = focusedContent,
        selectedContainerColor = container,
        selectedContentColor = content,
        focusedSelectedContainerColor = focusedContainer,
        focusedSelectedContentColor = focusedContent,
    )
}

/** A row's second line, saying what the option does: one line by default, ellipsized after [maxLines]. */
@Composable
private fun SupportingLine(text: String, maxLines: Int = 1) {
    Text(text = text, style = MaterialTheme.typography.bodyMedium, maxLines = maxLines, overflow = TextOverflow.Ellipsis)
}

/** An outline and a tick, or the excluded mark, in the row's own content colour, so both read on the focus fill and off it. */
@Composable
private fun CheckboxMark(
    checked: Boolean,
    excluded: Boolean,
    color: Color,
) {
    Box(
        modifier =
            Modifier
                .size(dimensionResource(TvR.dimen.tv_checkbox_size))
                .border(dimensionResource(TvR.dimen.tv_checkbox_border), color, BingeShapes.ElementExtraSmall),
        contentAlignment = Alignment.Center,
    ) {
        if (excluded) {
            TvExcludedMark(tint = color)
        } else if (checked) {
            TvSelectedTick(tint = color)
        }
    }
}
