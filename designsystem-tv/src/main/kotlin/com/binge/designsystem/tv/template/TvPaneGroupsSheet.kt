package com.binge.designsystem.tv.template

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import com.binge.designsystem.tv.component.TvSideSheetBody
import com.binge.designsystem.tv.component.TvSideSheetNav
import com.binge.designsystem.tv.component.TvSideSheetReadout
import com.binge.designsystem.tv.component.TvSideSheetRow
import com.binge.designsystem.tv.component.TvSideSheetRows
import com.binge.designsystem.tv.component.TvSideSheetStack
import com.binge.designsystem.tv.component.TvSideSheetTitle
import com.binge.designsystem.tv.focus.TvOverlayCloser

private const val ROOT_PAGE = "binge:pane-groups-root"

/**
 * The same [TvPaneGroup]s a [TvListPaneBoard] takes, drawn as the pages of a stacked right-hand side sheet, so an app that models
 * its settings as groups and rows can show them in either place unchanged.
 *
 * The root page lists each group's title and [TvPaneGroup.note] and then its rows. A row that steps in (an [TvPaneRow.onClick] with
 * [TvPaneRow.paneContent]) runs its click, as OK does on the board. A row with options, pinned options or pane content otherwise opens a
 * page of its own, which Back leaves; when it also has an [TvPaneRow.onClick], the page leads with a row that runs it. A row with only an
 * [TvPaneRow.onClick] runs it; any other row is a read-out of its [TvPaneRow.detail] or [TvPaneRow.body]. A row's page shows its
 * [TvPaneRow.body], its [TvPaneRow.paneContent], its pinned options and options (ticked when selected, checkboxes when
 * [TvPaneRow.multiSelect]) and its [TvPaneRow.note].
 *
 * Not drawn, because they belong to the board's pane or have no place in a list: [TvPaneRow.hero], [TvPaneRow.badgeCount],
 * [TvPaneRow.badgeAlert], [TvPaneRow.loading], [TvPaneRow.saveStatus], [TvPaneRow.clear], [TvPaneRow.iconPainter],
 * [TvPaneOption.excluded], [TvPaneOption.leading] and the divider between pinned options and options. An app that relies on one of
 * them should keep the board for that row.
 *
 * @need show settings groups and rows as pages of a side sheet
 * @group tv
 * @replaces a hand-built adapter from pane groups to side sheet pages
 */
@Composable
fun TvPaneGroupsSheet(
    title: String,
    groups: List<TvPaneGroup>,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    closer: TvOverlayCloser? = null,
) {
    TvSideSheetStack(root = ROOT_PAGE, onDismissRequest = onDismissRequest, modifier = modifier, closer = closer) { nav ->
        val row = groups.flatMap { it.rows }.firstOrNull { it.key == nav.page }
        if (row == null) RootPage(title, groups, nav) else RowPage(row, nav)
    }
}

private fun TvPaneRow.opensPage(): Boolean = options.isNotEmpty() || pinnedOptions.isNotEmpty() || paneContent != null

@Composable
private fun ColumnScope.RootPage(
    title: String,
    groups: List<TvPaneGroup>,
    nav: TvSideSheetNav,
) {
    TvSideSheetTitle(title)
    TvSideSheetRows {
        groups.forEach { group ->
            TvSideSheetBody(group.title)
            group.note?.let { TvSideSheetBody(it) }
            group.rows.forEach { row ->
                val action = row.onClick
                when {
                    row.stepsIn -> TvSideSheetRow(
                        label = row.label,
                        onClick = action ?: {},
                        modifier = nav.row(row.key),
                        icon = row.icon,
                        supportingText = row.detail,
                    )
                    row.opensPage() -> TvSideSheetRow(
                        label = row.label,
                        onClick = { nav.push(row.key, openedBy = row.key) },
                        modifier = nav.row(row.key),
                        icon = row.icon,
                        supportingText = row.detail,
                        opensPage = true,
                    )
                    action != null -> TvSideSheetRow(
                        label = row.label,
                        onClick = action,
                        modifier = nav.row(row.key),
                        icon = row.icon,
                        supportingText = row.detail,
                    )
                    else -> TvSideSheetReadout(
                        label = row.label,
                        icon = row.icon,
                        supportingText = row.detail ?: row.body.takeIf { it.isNotEmpty() },
                    )
                }
            }
        }
    }
}

@Composable
private fun ColumnScope.RowPage(row: TvPaneRow, nav: TvSideSheetNav) {
    TvSideSheetTitle(row.label)
    if (row.body.isNotEmpty()) TvSideSheetBody(row.body)
    row.paneContent?.invoke()
    TvSideSheetRows {
        row.onClick?.let { action ->
            TvSideSheetRow(label = row.label, onClick = action, modifier = nav.row("${row.key}:action"), icon = row.icon)
        }
        (row.pinnedOptions + row.options).forEachIndexed { index, option ->
            TvSideSheetRow(
                label = option.label,
                onClick = option.onSelect,
                modifier = nav
                    .row("${row.key}:$index")
                    .then(option.focusRequester?.let { Modifier.focusRequester(it) } ?: Modifier)
                    .then(
                        if (row.multiSelect && !option.action) {
                            Modifier.semantics { toggleableState = ToggleableState(option.selected) }
                        } else {
                            Modifier
                        },
                    ),
                icon = option.icon,
                selected = option.selected && !option.action,
                role = when {
                    option.action -> Role.Button
                    row.multiSelect -> Role.Checkbox
                    else -> Role.RadioButton
                },
            )
        }
    }
    row.note?.let { TvSideSheetBody(it) }
}
