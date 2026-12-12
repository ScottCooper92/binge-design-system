@file:SelfDescribing

package com.binge.designsystem.tv.catalog

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.res.dimensionResource
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.binge.designsystem.catalog.SelfDescribing
import com.binge.designsystem.tv.component.TvIconButton
import com.binge.designsystem.tv.nav.TvAccountMenu
import com.binge.designsystem.tv.nav.TvAccountMenuAnchor
import com.binge.designsystem.tv.nav.TvAccountMenuConfirm
import com.binge.designsystem.tv.nav.TvAccountMenuPlacement
import com.binge.designsystem.tv.nav.TvAccountMenuRow
import com.binge.designsystem.R as DesR
import com.binge.designsystem.tv.R as TvR

private const val ART_FRACTION = 0.3f

/** The account menu at the top end, closed: only the avatar and the gear show. */
@Composable
fun TvAccountMenuSample() {
    AccountMenuBar(initiallyOpen = false)
}

/** The same bar with the menu open below the avatar: the header, a quota line, then the rows, with Sign out last. */
@Composable
fun TvAccountMenuOpenSample() {
    AccountMenuBar(initiallyOpen = true)
}

/** The menu opened over the avatar at a bar's end: the header's avatar sits exactly on the bar's, and the panel grows toward the start. */
@Composable
fun TvAccountMenuOverAvatarSample() {
    AccountMenuBar(initiallyOpen = true, placement = TvAccountMenuPlacement.OverAvatar)
}

/** The menu opened over the avatar at a leading corner: the header's avatar sits exactly on the bar's, and the panel grows toward the end. */
@Composable
fun TvAccountMenuOverAvatarStartSample() {
    val down = remember { FocusRequester() }
    Box(modifier = Modifier.fillMaxSize()) {
        AccountMenu(
            down = down,
            initiallyOpen = true,
            anchor = TvAccountMenuAnchor.Start,
            placement = TvAccountMenuPlacement.OverAvatar,
            modifier = Modifier.align(Alignment.TopStart).padding(dimensionResource(DesR.dimen.padding_l)),
        ) {}
    }
}

/** The menu anchored at the start of a leading corner instead of a bar's end: the panel is level with the avatar's start and grows toward the end. */
@Composable
fun TvAccountMenuStartSample() {
    val down = remember { FocusRequester() }
    var lastAction by remember { mutableStateOf("") }
    Box(modifier = Modifier.fillMaxSize()) {
        Text(
            text = lastAction.ifEmpty { "Page content beside the menu" },
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.align(Alignment.BottomEnd).padding(dimensionResource(DesR.dimen.padding_l)),
        )
        AccountMenu(
            down = down,
            initiallyOpen = true,
            anchor = TvAccountMenuAnchor.Start,
            modifier = Modifier.align(Alignment.TopStart).padding(dimensionResource(DesR.dimen.padding_l)),
        ) { lastAction = it }
    }
}

/** The avatar as the bar's current destination, closed: the Account page is showing, so the avatar's ring is drawn faintly. */
@Composable
fun TvAccountMenuSelectedSample() {
    AccountMenuBar(initiallyOpen = false, selected = true)
}

/** The same current destination with the menu open over it. */
@Composable
fun TvAccountMenuSelectedOpenSample() {
    AccountMenuBar(initiallyOpen = true, selected = true)
}

/** A menu with a short name and no extra line: the panel hugs its content and stops at its minimum width, not the full 360dp. */
@Composable
fun TvAccountMenuShortSample() {
    AccountMenuBar(initiallyOpen = true, short = true)
}

/** The open menu with a row focused: the full-width white pill with dark icon and text. */
@Composable
fun TvAccountMenuFocusedRowSample() {
    AccountMenuBar(initiallyOpen = true, focusedRowKey = "switch")
}

/** The open menu with Sign out focused: the pill is the destructive fill, as on every other destructive control. */
@Composable
fun TvAccountMenuFocusedDestructiveSample() {
    AccountMenuBar(initiallyOpen = true, focusedRowKey = "signout")
}

/** The open menu with Sign out's confirm over it and Cancel focused: the question a destructive row asks first, drawn without a window. */
@Composable
fun TvAccountMenuConfirmingSample() {
    AccountMenuBar(initiallyOpen = true, confirmingRowKey = "signout")
}

/**
 * The real menu on a live bar. Focus the avatar to open it: focus goes straight on to the first row, and Up from it does nothing. OK on the avatar reopens a menu Back held closed. BACK closes it onto the
 * avatar and it stays closed until focus leaves and comes back. Sign out asks first, then closes the menu.
 */
@Composable
fun TvAccountMenuDemo() {
    AccountMenuBar(initiallyOpen = false)
}

@Composable
private fun AccountMenuBar(
    initiallyOpen: Boolean,
    selected: Boolean = false,
    focusedRowKey: Any? = null,
    confirmingRowKey: Any? = null,
    placement: TvAccountMenuPlacement = TvAccountMenuPlacement.Below,
    short: Boolean = false,
) {
    val down = remember { FocusRequester() }
    var lastAction by remember { mutableStateOf("") }
    Box(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(ART_FRACTION)
                .background(MaterialTheme.colorScheme.primary),
        )
        Text(
            text = lastAction.ifEmpty { "Page content under the bar" },
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.align(Alignment.Center),
        )
        // The bar's trailing slot as it sits at the end of a top bar: the account avatar then the gear, in the overscan margins.
        Row(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(
                    top = dimensionResource(TvR.dimen.tv_overscan_vertical),
                    end = dimensionResource(TvR.dimen.tv_overscan_horizontal),
                ),
            horizontalArrangement = Arrangement.spacedBy(dimensionResource(DesR.dimen.padding_s)),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AccountMenu(
                down,
                initiallyOpen,
                TvAccountMenuAnchor.End,
                selected = selected,
                focusedRowKey = focusedRowKey,
                confirmingRowKey = confirmingRowKey,
                placement = placement,
                short = short,
            ) { action ->
                lastAction = action
            }
            // Stays a circle on focus, as in the bar: nothing in this slot may change size.
            TvIconButton(icon = Icons.Filled.Settings, label = "Settings", onClick = {}, expandOnFocus = false)
        }
    }
}

@Composable
private fun AccountMenu(
    down: FocusRequester,
    initiallyOpen: Boolean,
    anchor: TvAccountMenuAnchor,
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    focusedRowKey: Any? = null,
    confirmingRowKey: Any? = null,
    placement: TvAccountMenuPlacement = TvAccountMenuPlacement.Below,
    short: Boolean = false,
    onAction: (String) -> Unit,
) {
    TvAccountMenu(
        modifier = modifier,
        avatarLabel = "Account",
        name = if (short) "Al" else "Alexander Hamilton",
        detail = if (short) "Admin" else "Administrator",
        down = down,
        initiallyOpen = initiallyOpen,
        selected = selected,
        initiallyFocusedRowKey = focusedRowKey,
        initiallyConfirmingRowKey = confirmingRowKey,
        anchor = anchor,
        placement = placement,
        extraContent = if (short) {
            null
        } else {
            {
                Text(
                    text = "12 of 20 requests used",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
        rows = listOf(
            TvAccountMenuRow("switch", if (short) "Switch" else "Switch profile", Icons.Filled.SwapHoriz, { onAction("Switch profile") }),
            TvAccountMenuRow(
                key = "signout",
                label = "Sign out",
                icon = Icons.AutoMirrored.Filled.ExitToApp,
                onClick = { onAction("Signed out") },
                confirm = TvAccountMenuConfirm("Sign out?", "You will need to sign in again.", "Sign out"),
            ),
            TvAccountMenuRow("settings", "Settings", Icons.Filled.Settings, { onAction("Settings") }),
        ),
    )
}
