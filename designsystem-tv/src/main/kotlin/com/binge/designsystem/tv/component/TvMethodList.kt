package com.binge.designsystem.tv.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.binge.designsystem.tv.focus.TvArrivalFocus
import com.binge.designsystem.tv.focus.tvArrivalTarget
import com.binge.designsystem.tv.focus.tvClickable
import com.binge.designsystem.tv.focus.tvSelectionFocusGroup
import com.binge.designsystem.tv.focus.tvSelectionTarget
import com.binge.designsystem.tv.theme.BingeTvCorners
import com.binge.designsystem.tv.theme.tvStyle
import com.binge.designsystem.R as DesR
import com.binge.designsystem.tv.R as TvR

/**
 * A column of mutually exclusive ways to do one thing, beside what the chosen one shows: how to give a TV a server's
 * address, how to sign in. A [TvTabRow] turned on its side, with room for an icon and a line of hint per method.
 *
 * **Selection follows focus**, as on [TvTabRow]: moving onto a method selects it, and entry is routed to the selected
 * method. A method whose choice starts work (asking a server for a code) should start it from [onSelect] and cancel it
 * when another is selected, never on a timer, so a sweep past it starts and cancels in order and the method the user
 * rests on is the one that runs. OK on the selected method moves focus into what it shows, as Right does. The selected method is marked with [TvRowEmphasis]: the focus fill while the list holds
 * focus, the dim accent once focus has moved into what it shows.
 *
 * @need choose between ways to do one thing on tv, such as how to sign in
 * @group tv
 * @replaces a TvTabRow of sign-in methods, or a button that swaps one method for another
 */
@Composable
fun TvMethodList(
    methods: List<TvMethodUi>,
    selectedKey: String?,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
    initiallyFocused: Boolean = false,
    entryFocusRequester: FocusRequester? = null,
    arrival: TvArrivalFocus? = null,
) {
    if (methods.isEmpty()) return
    // One flag for the whole list is enough, because the focused method is always the selected one.
    var listHasFocus by remember { mutableStateOf(initiallyFocused) }
    val selectedEntry = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current
    Column(
        modifier =
            modifier
                .fillMaxWidth()
                .onFocusChanged { listHasFocus = it.hasFocus }
                // Outside the group, so a request aimed at the list lands in it and is routed to the selected method.
                .then(entryFocusRequester?.let { Modifier.focusRequester(it) } ?: Modifier)
                .then(arrival?.let { Modifier.tvArrivalTarget(it) } ?: Modifier)
                .tvSelectionFocusGroup(selectedEntry),
        verticalArrangement = Arrangement.spacedBy(dimensionResource(TvR.dimen.tv_method_gap)),
    ) {
        methods.forEach { method ->
            val isSelected = method.key == selectedKey
            TvMethod(
                method = method,
                emphasis = tvRowEmphasis(isDescribedRow = isSelected, columnHasFocus = listHasFocus),
                selected = isSelected,
                onSelect = { onSelect(method.key) },
                // OK on the method showing does what Right does: one move into the panel, to its first control. With nothing focusable
                // there (a code to scan) it stays put.
                onEnter = { focusManager.moveFocus(FocusDirection.Right) },
                modifier = Modifier.tvSelectionTarget(isSelected, selectedEntry),
            )
        }
    }
}

/**
 * One method of a [TvMethodList]: the key the caller switches on, the words the user reads, its [icon], and an optional
 * one-line [hint] saying when to pick it. A list whose labels say enough on their own leaves every hint out, and the rows
 * are then shorter.
 */
@Immutable
data class TvMethodUi(
    val key: String,
    val label: String,
    val icon: ImageVector,
    val hint: String? = null,
)

/**
 * One method's row, coloured by [emphasis]. Both commit paths are guarded on [selected], so neither re-selects the current
 * method and restarts what it shows; a click on the selected one calls [onEnter] instead.
 */
@Composable
private fun TvMethod(
    method: TvMethodUi,
    emphasis: TvRowEmphasis,
    selected: Boolean,
    onSelect: () -> Unit,
    onEnter: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val labelColor = emphasis.contentColor(resting = MaterialTheme.colorScheme.onSurface)
    val hintColor = emphasis.contentColor(resting = MaterialTheme.colorScheme.onSurfaceVariant)
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .heightIn(min = dimensionResource(method.minHeight))
                .clip(BingeTvCorners.Small)
                .background(emphasis.containerColor(resting = Color.Transparent))
                .tvClickable(
                    onFocusChanged = { gained -> if (gained && !selected) onSelect() },
                    onClick = { if (!selected) onSelect() else onEnter() },
                ).padding(
                    horizontal = dimensionResource(DesR.dimen.padding_s),
                    vertical = dimensionResource(DesR.dimen.padding_xs),
                ).semantics {
                    role = Role.Tab
                    this.selected = selected
                },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(dimensionResource(DesR.dimen.padding_m)),
    ) {
        TvRowIcon(
            icon = method.icon,
            isFocused = emphasis == TvRowEmphasis.Focused,
            tint = if (emphasis == TvRowEmphasis.Current) labelColor else MaterialTheme.tvStyle.rowIcon,
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = method.label,
                style = MaterialTheme.typography.titleMedium,
                color = labelColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            method.hint?.let { hint ->
                Text(
                    text = hint,
                    style = MaterialTheme.typography.bodyMedium,
                    color = hintColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

/** The row's floor: one line, or two with a hint under the label. */
private val TvMethodUi.minHeight: Int
    get() = if (hint == null) TvR.dimen.tv_list_item_height else TvR.dimen.tv_list_item_two_line_height
