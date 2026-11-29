package com.binge.designsystem.tv.template

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.semantics.Role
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
 * The root page lists each group's title and [TvPaneGroup.note] and then its rows. A row with options, a description or its own pane
 * content opens a page of its own, which Back leaves; a row with only an [TvPaneRow.onClick] runs it; any other row is a read-out of its
 * [TvPaneRow.detail] or [TvPaneRow.body]. A row's page shows its [TvPaneRow.body], its [TvPaneRow.paneContent], its pinned options, its options
 * (ticked when selected, checkboxes when [TvPaneRow.multiSelect]) and its [TvPaneRow.note]. Not drawn: [TvPaneRow.hero],
 * [TvPaneRow.badgeCount], [TvPaneRow.saveStatus] and [TvPaneRow.clear], which belong to the board's pane.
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
        (row.pinnedOptions + row.options).forEachIndexed { index, option ->
            TvSideSheetRow(
                label = option.label,
                onClick = option.onSelect,
                modifier = nav.row("${row.key}:$index").then(option.focusRequester?.let { Modifier.focusRequester(it) } ?: Modifier),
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
