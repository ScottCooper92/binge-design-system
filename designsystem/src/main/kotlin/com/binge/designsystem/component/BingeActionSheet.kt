package com.binge.designsystem.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.dimensionResource
import com.binge.designsystem.R

/**
 * One entry of a [BingeActionSheet]. [icon] is a Filled glyph. A [destructive] entry is drawn last and in the error
 * colour, whatever place the caller gave it; a disabled one is dimmed and takes no tap. An [external] entry leaves the
 * app (a browser, another app), so its row ends in the open-in-new glyph that says so before it is tapped.
 */
@Immutable
class OverflowItem(
    val label: String,
    val icon: ImageVector,
    val onClick: () -> Unit,
    val destructive: Boolean = false,
    val enabled: Boolean = true,
    val external: Boolean = false,
)

/**
 * A sheet of a few actions, opened from a more button: a menu [BingeAdaptiveSheet] holding [items] as standard rows, each a
 * label with a Filled icon. A tap closes the sheet through [onDismissRequest] and then runs the item's action. Destructive
 * items sort after the rest, in the order given, and are red, so the dangerous choice is never the first one under the thumb.
 *
 * Show it while the sheet is open and leave it out of the composition when it is not. A list of choices that set a value is
 * a [BingeChoiceSheet] instead; this is for actions on the current page.
 *
 * @need let the user pick one of a few actions from a more button, with the destructive one last
 * @group sheets
 * @sample BingeActionSheetSample
 * @replaces a hand-built DropdownMenu, or a bottom sheet of icon rows with its own error colouring
 */
@Composable
fun BingeActionSheet(
    onDismissRequest: () -> Unit,
    items: List<OverflowItem>,
    modifier: Modifier = Modifier,
) {
    BingeAdaptiveSheet(kind = BingeSheetKind.Menu, onDismissRequest = onDismissRequest, modifier = modifier) {
        BingeActionSheetContent(items = items, onDismissRequest = onDismissRequest)
    }
}

/**
 * A [BingeActionSheet]'s rows without its window, for a frame or a sheet the caller already has.
 *
 * @need show a sheet's action rows inside a sheet the caller already has, or in a preview
 * @group sheets
 * @replaces a hand-built Column of icon rows in a sheet
 */
@Composable
fun BingeActionSheetContent(
    items: List<OverflowItem>,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val (destructive, plain) = items.partition { it.destructive }
    val rows =
        (plain + destructive).map { item ->
            ListItem(
                icon = item.icon,
                iconTint = if (item.destructive) MaterialTheme.colorScheme.error else null,
                label = item.label,
                enabled = item.enabled,
                destination =
                    when {
                        item.destructive -> ListItemDestination.Action
                        item.external -> ListItemDestination.External
                        else -> ListItemDestination.InApp
                    },
                // An empty slot, so a plain row draws no chevron: ItemGroup puts one in a row that has no trailing content.
                trailingContent = if (item.destructive || item.external) null else ({ Spacer(Modifier) }),
                onClick = {
                    onDismissRequest()
                    item.onClick()
                },
            )
        }
    Column(
        modifier =
            modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = dimensionResource(R.dimen.padding_m))
                .padding(bottom = dimensionResource(R.dimen.padding_l)),
    ) {
        ItemGroup(title = null, rows = rows)
    }
}
