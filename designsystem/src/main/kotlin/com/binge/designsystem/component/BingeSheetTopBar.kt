package com.binge.designsystem.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import com.binge.designsystem.R

/**
 * The bar a docking [BingeBottomSheet] shows once it fills the screen (see [BingeSheetDockingHeader]): close
 * leading, a title with an optional [subtitle], and [actions]. It sits on the sheet's own container colour and takes
 * no window insets, because the sheet has already padded its content below the status bar. Not [BingeTopBar]: that
 * bar leads with back and has no subtitle.
 *
 * It takes [onClose], not `onBack`, on purpose: the control at its start is an X that dismisses the sheet, not a way back
 * through a stack, so the screen bars' optional `onBack` does not apply and the callback is required.
 *
 * @need show a top bar on a sheet that fills the screen
 * @group bars
 * @replaces a hand-built Row of close button, title and actions
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BingeSheetTopBar(
    title: String,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    actions: @Composable RowScope.() -> Unit = {},
) {
    TopAppBar(
        title = {
            Column {
                Text(text = title, maxLines = 1, overflow = TextOverflow.Ellipsis)
                if (subtitle != null) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        },
        modifier = modifier,
        navigationIcon = {
            val closeLabel = stringResource(R.string.cd_close_sheet)
            BingeTooltip(text = closeLabel) {
                IconButton(onClick = onClose) {
                    Icon(imageVector = Icons.Filled.Close, contentDescription = closeLabel)
                }
            }
        },
        actions = actions,
        windowInsets = WindowInsets(0),
        colors =
            TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                scrolledContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            ),
    )
}
