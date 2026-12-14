package com.binge.designsystem.tv.nav

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.layoutId
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.zIndex
import androidx.tv.material3.Icon
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.binge.designsystem.theme.BingeShapes
import com.binge.designsystem.tv.component.BingeTvInitialsAvatar
import com.binge.designsystem.tv.component.TvConfirmDialog
import com.binge.designsystem.tv.component.TvConfirmDialogContent
import com.binge.designsystem.tv.focus.tryRequestFocus
import com.binge.designsystem.tv.focus.tvClickable
import com.binge.designsystem.tv.theme.BingeTvCorners
import com.binge.designsystem.tv.theme.tvStyle
import kotlin.math.roundToInt
import com.binge.designsystem.R as DesR
import com.binge.designsystem.tv.R as TvR

/** The question a [TvAccountMenuRow] asks before it runs, in the confirm dialog that opens over the menu. */
data class TvAccountMenuConfirm(
    val title: String,
    val message: String,
    val confirmLabel: String,
)

/**
 * One row of a [TvAccountMenu]: a [label] with an [icon]. A row with a [confirm] is destructive: it is drawn in the error
 * colour, goes after every other row whatever its place in the list, and asks first.
 */
data class TvAccountMenuRow(
    val key: Any,
    val label: String,
    val icon: ImageVector,
    val onClick: () -> Unit,
    val confirm: TvAccountMenuConfirm? = null,
)

/** Which end of the bar the avatar sits at, and so which way the open menu grows from it. */
enum class TvAccountMenuAnchor { Start, End }

/**
 * Where the open panel sits against the avatar. [Below] drops it under the avatar, over the page and not over the bar.
 * [OverAvatar] opens it over the avatar: the panel's header avatar is drawn at exactly the bar avatar's size and position, so
 * opening reads as the avatar growing into the menu. The panel then grows toward the bar's inside, as [TvAccountMenuAnchor] says:
 * toward the end from a [TvAccountMenuAnchor.Start] avatar, with the header avatar at the panel's start edge, and toward the start
 * from a [TvAccountMenuAnchor.End] one, with the header avatar mirrored to the panel's end edge.
 */
enum class TvAccountMenuPlacement { Below, OverAvatar }

/**
 * The account avatar and the menu that opens from it, for a bar's trailing (or leading) slot.
 *
 * The menu is open while the avatar is focused or focus is inside it. By default ([TvAccountMenuPlacement.Below]) it drops down
 * below the avatar, level with its end (or its start, for [TvAccountMenuAnchor.Start]), over the page and not over the bar, and it does not change the size the avatar
 * reports, so the bar does not move. The panel has round corners, a thin outline and a soft shadow. Its header is the
 * avatar and the [name], with the [detail] under it and an optional [tag] beside the name (a demo account's "Demo"); [extraContent] sits under the header, for a line such as a quota (the panel is sized with intrinsic measurement, so it must not use a lazy list or a subcompose layout). The [rows]
 * follow: a plain icon and a label, with a white pill for the focused one and the error colour for a destructive one (its focused pill is the destructive fill).
 *
 * Keys. Focus that arrives on the avatar while the menu is open moves on to the first row. Up from the first row is cancelled, so
 * it does not return to the avatar. While the menu is closed Down goes to [down], the page below. Left and Right are not trapped:
 * leaving the menu sideways closes it because focus left. OK on the avatar, while the menu is held closed, opens it again.
 *
 * Back, while the menu is open and focus is on the avatar or in the menu, closes the menu and puts focus on the avatar. The
 * menu then stays closed while the avatar keeps focus, and opens again on OK on the avatar or after focus has left the avatar
 * and come back, so a closed menu does not reopen at once. A second Back reaches whatever handles Back behind it. Nothing else moves.
 *
 * A destructive row asks first, in a dialog over the menu, which stays open under it. Dismissing the dialog puts focus back
 * on the row. Confirming runs the row's action and puts focus on the avatar with the menu held closed, so it never reopens over a
 * header still naming an account that has just been removed; the hold lifts when the header changes or focus leaves the avatar.
 *
 * [placement] set to [TvAccountMenuPlacement.OverAvatar] opens the panel over the avatar instead, with the header's avatar exactly
 * over the bar's. The panel covers the bar avatar, so the header's avatar draws the focus ring while the avatar holds focus. The default
 * draws and behaves as it did before the parameter.
 *
 * [initiallyOpen] draws the menu open until focus first reaches it, for a frame, which fires no focus events; production passes
 * false. [initiallyFocusedRowKey] draws the row with that key focused, and [initiallyConfirmingRowKey] draws that row's confirm over the
 * open menu, both for a frame and both until focus first reaches the menu; production passes null. A frame has no window, so the seeded
 * confirm is drawn inline, over the menu's panel, where a real one is a dialog. A key that names no row, or a row with no confirm,
 * seeds nothing.
 *
 * [selected] marks the avatar as the bar's current destination, for a host whose Account page is the one showing: the avatar's
 * ring is drawn faintly while focus is elsewhere (and on the header's avatar while the menu is open), where a selected tab in the top bar keeps a faint tile, and a screen
 * reader reads it as selected. The focused ring is the same either way. The default draws and reads as it did before the parameter.
 *
 * [avatarFocusRequester], when set, is the requester the avatar uses in place of its own, so a host that routes entry focus
 * through a requester per bar item can land focus on the avatar. [onOpenChange] is called with the menu's new state each time
 * it opens or closes, so a host can hold its bar at full size meanwhile. The menu counts as open while its confirm dialog is up,
 * and a menu that leaves the composition while open reports closed. Both default to the behaviour without them. [blocked] keeps the
 * menu closed whoever has focus, for a host with an overlay open over the bar; focus on the avatar then opens nothing and moves nowhere.
 *
 * @need show an avatar that opens an account menu on tv
 * @group tv
 */
@Composable
fun TvAccountMenu(
    avatarLabel: String,
    name: String,
    rows: List<TvAccountMenuRow>,
    down: FocusRequester,
    modifier: Modifier = Modifier,
    avatarUrl: String? = null,
    detail: String? = null,
    tag: String? = null,
    anchor: TvAccountMenuAnchor = TvAccountMenuAnchor.End,
    placement: TvAccountMenuPlacement = TvAccountMenuPlacement.Below,
    extraContent: (@Composable ColumnScope.() -> Unit)? = null,
    initiallyOpen: Boolean = false,
    avatarFocusRequester: FocusRequester? = null,
    onOpenChange: (Boolean) -> Unit = {},
    selected: Boolean = false,
    initiallyFocusedRowKey: Any? = null,
    initiallyConfirmingRowKey: Any? = null,
    blocked: Boolean = false,
) {
    TvAccountMenuContent(
        avatarLabel = avatarLabel,
        name = name,
        rows = rows,
        down = down,
        modifier = modifier,
        avatarUrl = avatarUrl,
        detail = detail,
        tag = tag,
        anchor = anchor,
        placement = placement,
        extraContent = extraContent,
        initiallyOpen = initiallyOpen,
        avatarFocusRequester = avatarFocusRequester,
        onOpenChange = onOpenChange,
        selected = selected,
        initiallyFocusedRowKey = initiallyFocusedRowKey,
        initiallyConfirmingRowKey = initiallyConfirmingRowKey,
        blocked = blocked,
    )
}

/** [TvAccountMenu]'s body: the seeds are the same as its own, for a frame, which fires no focus events. */
@Composable
internal fun TvAccountMenuContent(
    avatarLabel: String,
    name: String,
    rows: List<TvAccountMenuRow>,
    down: FocusRequester,
    modifier: Modifier = Modifier,
    avatarUrl: String? = null,
    detail: String? = null,
    tag: String? = null,
    anchor: TvAccountMenuAnchor = TvAccountMenuAnchor.End,
    placement: TvAccountMenuPlacement = TvAccountMenuPlacement.Below,
    extraContent: (@Composable ColumnScope.() -> Unit)? = null,
    initiallyOpen: Boolean = false,
    avatarFocusRequester: FocusRequester? = null,
    onOpenChange: (Boolean) -> Unit = {},
    selected: Boolean = false,
    initiallyFocusedRowKey: Any? = null,
    initiallyConfirmingRowKey: Any? = null,
    blocked: Boolean = false,
) {
    var avatarFocused by remember { mutableStateOf(false) }
    var menuFocused by remember { mutableStateOf(false) }
    var confirming by remember { mutableStateOf<TvAccountMenuRow?>(null) }
    var refocusRow by remember { mutableStateOf<Any?>(null) }
    // The row whose click opened a page: the next time focus comes back to the avatar, the menu opens on it, once. A fresh opening has none.
    var returnRowKey by remember { mutableStateOf<Any?>(null) }
    var heldClosed by remember { mutableStateOf(false) }
    var seededOpen by remember { mutableStateOf(initiallyOpen) }
    var seededConfirming by remember {
        mutableStateOf(rows.firstOrNull { it.key == initiallyConfirmingRowKey && it.confirm != null })
    }
    val ownAvatarRequester = remember { FocusRequester() }
    val avatarRequester = avatarFocusRequester ?: ownAvatarRequester
    val rowRequesters = remember { mutableMapOf<Any, FocusRequester>() }
    val ordered = remember(rows) { rows.filter { it.confirm == null } + rows.filter { it.confirm != null } }
    val firstRow = remember(ordered) {
        ordered.firstOrNull()?.let { rowRequesters.getOrPut(it.key) { FocusRequester() } }
    }
    val panelWidthDp = dimensionResource(TvR.dimen.tv_account_menu_width)
    val panelMinWidthDp = dimensionResource(TvR.dimen.tv_account_menu_min_width)
    val panelGapDp = dimensionResource(DesR.dimen.padding_s)
    val panelPaddingDp = dimensionResource(DesR.dimen.padding_m)
    val avatarSizeDp = dimensionResource(TvR.dimen.tv_top_bar_avatar_size)
    val overAvatar = placement == TvAccountMenuPlacement.OverAvatar
    val open = !blocked && !heldClosed && (avatarFocused || menuFocused || confirming != null || seededOpen || seededConfirming != null)

    val reportOpenChange by rememberUpdatedState(onOpenChange)
    var reportedOpen by remember { mutableStateOf(open) }
    LaunchedEffect(open) {
        if (open != reportedOpen) {
            reportedOpen = open
            reportOpenChange(open)
        }
    }
    DisposableEffect(Unit) { onDispose { if (reportedOpen) reportOpenChange(false) } }

    // The hold lifts once focus has left the avatar and the menu, and when the header changes: a signed-out account has gone.
    LaunchedEffect(avatarFocused, menuFocused, confirming) {
        if (!avatarFocused && !menuFocused && confirming == null) heldClosed = false
    }
    LaunchedEffect(avatarFocused, menuFocused) {
        if (avatarFocused || menuFocused) {
            seededOpen = false
            seededConfirming = null
        }
    }
    LaunchedEffect(name, avatarUrl) { heldClosed = false }
    LaunchedEffect(refocusRow) {
        refocusRow?.let { rowRequesters[it]?.tryRequestFocus() }
        refocusRow = null
    }
    // The avatar is not a stop of its own while the menu is open: focus landing on it goes straight on to the first row.
    LaunchedEffect(avatarFocused, heldClosed, blocked) {
        if (avatarFocused && !heldClosed && !blocked) {
            withFrameNanos { }
            // A row that has left `rows` keeps its requester in the map, so the key counts only while the row is still listed.
            val target = returnRowKey
                ?.takeIf { key -> ordered.any { it.key == key } }
                ?.let { rowRequesters[it] }
                ?: firstRow
            returnRowKey = null
            target?.tryRequestFocus()
        }
    }
    BackHandler(enabled = open) {
        heldClosed = true
        avatarRequester.tryRequestFocus()
    }

    Layout(
        modifier = modifier.zIndex(if (open) 1f else 0f),
        content = {
            AccountAvatar(
                label = avatarLabel,
                name = name,
                avatarUrl = avatarUrl,
                focused = avatarFocused,
                selected = selected,
                onFocusChanged = { avatarFocused = it },
                onClick = { heldClosed = false },
                modifier = Modifier
                    .layoutId(AccountSlot.Anchor)
                    .focusRequester(avatarRequester)
                    .focusProperties { this.down = if (open && firstRow != null) firstRow else down },
            )
            if (open) {
                AccountPanel(
                    name = name,
                    avatarUrl = avatarUrl,
                    detail = detail,
                    tag = tag,
                    selected = selected,
                    avatarFocused = overAvatar && avatarFocused,
                    avatarAtEnd = overAvatar && anchor == TvAccountMenuAnchor.End,
                    rows = ordered,
                    requesterFor = { key -> rowRequesters.getOrPut(key) { FocusRequester() } },
                    avatarRequester = avatarRequester,
                    focusedRowKey = initiallyFocusedRowKey,
                    extraContent = extraContent,
                    onRow = { row ->
                        if (row.confirm != null) {
                            confirming = row
                        } else {
                            returnRowKey = row.key
                            row.onClick()
                        }
                    },
                    modifier = Modifier
                        .layoutId(AccountSlot.Panel)
                        .onFocusChanged { menuFocused = it.hasFocus },
                )
            }
            seededConfirming?.let { row ->
                val confirm = row.confirm ?: return@let
                TvConfirmDialogContent(
                    title = confirm.title,
                    message = confirm.message,
                    confirmLabel = confirm.confirmLabel,
                    dismissLabel = stringResource(DesR.string.action_cancel),
                    destructive = true,
                    initiallyDismissFocused = true,
                    onConfirm = {
                        seededConfirming = null
                        heldClosed = true
                        row.onClick()
                        avatarRequester.tryRequestFocus()
                    },
                    onDismissRequest = {
                        seededConfirming = null
                        refocusRow = row.key
                    },
                    modifier = Modifier.layoutId(AccountSlot.Confirm).zIndex(1f),
                )
            }
        },
    ) { measurables, constraints ->
        val loose = constraints.copy(minWidth = 0, minHeight = 0)
        val anchorPlaceable = measurables.first { it.layoutId == AccountSlot.Anchor }.measure(loose)
        val panelWidth = panelWidthDp.roundToPx()
        val panelGap = panelGapDp.roundToPx()
        val panel = measurables
            .firstOrNull { it.layoutId == AccountSlot.Panel }
            ?.measure(Constraints(minWidth = panelMinWidthDp.roundToPx(), maxWidth = panelWidth, maxHeight = Constraints.Infinity))
        val confirmCard = measurables.firstOrNull { it.layoutId == AccountSlot.Confirm }?.measure(loose)
        // The bar avatar is centred in the anchor's slot; over the avatar, the panel is placed so the header's avatar (a panel padding
        // in from its top and its start or end edge) lands on it.
        // Rounded as Alignment.Center rounds it, so an odd remainder lands on the same pixel as the bar's avatar.
        val avatarSizePx = avatarSizeDp.roundToPx()
        val avatarInsetX = ((anchorPlaceable.width - avatarSizePx) / 2f).roundToInt()
        val avatarInsetY = ((anchorPlaceable.height - avatarSizePx) / 2f).roundToInt()
        val panelPadding = panelPaddingDp.roundToPx()
        val atEnd = anchor == TvAccountMenuAnchor.End
        val panelY = if (overAvatar) avatarInsetY - panelPadding else anchorPlaceable.height + panelGap
        layout(anchorPlaceable.width, anchorPlaceable.height) {
            anchorPlaceable.placeRelative(0, 0)
            // Below the anchor, with a small gap, level with its end (or its start): the menu drops down over the page and leaves
            // the bar as it was. Over the avatar, its header avatar is on the bar's.
            if (panel != null) {
                if (overAvatar) {
                    // The bar avatar's inset is absolute (Box places its child without mirroring), so the panel is placed in absolute
                    // coordinates too, on the side the anchor is on in this layout direction. An odd remainder in the slot then cannot
                    // put the two avatars a pixel apart in either direction.
                    val avatarOnRight = atEnd == (layoutDirection == LayoutDirection.Ltr)
                    panel.place(
                        x = if (avatarOnRight) avatarInsetX + avatarSizePx + panelPadding - panel.width else avatarInsetX - panelPadding,
                        y = panelY,
                    )
                } else {
                    panel.placeRelative(x = if (atEnd) anchorPlaceable.width - panel.width else 0, y = panelY)
                }
            }
            // A seeded confirm sits over the panel, a third of the way down it, level with the panel's own end.
            confirmCard?.placeRelative(
                x = if (atEnd) anchorPlaceable.width - confirmCard.width else 0,
                y = panelY + (panel?.height ?: 0) / CONFIRM_DROP_DIVISOR,
            )
        }
    }

    confirming?.let { row ->
        val confirm = row.confirm ?: return@let
        TvConfirmDialog(
            title = confirm.title,
            message = confirm.message,
            confirmLabel = confirm.confirmLabel,
            destructive = true,
            onConfirm = {
                confirming = null
                heldClosed = true
                row.onClick()
                avatarRequester.tryRequestFocus()
            },
            onDismissRequest = {
                confirming = null
                refocusRow = row.key
            },
        )
    }
}

/** The test tag on the panel header's avatar, for a layout test that holds it to the bar avatar's bounds. */
internal const val ACCOUNT_HEADER_AVATAR_TAG = "tv-account-menu-header-avatar"

private enum class AccountSlot { Anchor, Panel, Confirm }

/** A seeded confirm card sits this fraction (one over) of the way down the panel. */
private const val CONFIRM_DROP_DIVISOR = 3

/** The selected avatar's ring: the bar's faint tile alpha would not read on a ring this thin, so it is stronger. */
private const val SELECTED_RING_ALPHA = 0.5f

@Composable
private fun AccountAvatar(
    label: String,
    name: String,
    avatarUrl: String?,
    focused: Boolean,
    selected: Boolean,
    onFocusChanged: (Boolean) -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val onSurface = MaterialTheme.colorScheme.onSurface
    val ringColor = when {
        focused -> onSurface
        selected -> onSurface.copy(alpha = SELECTED_RING_ALPHA)
        else -> Color.Transparent
    }
    TvAvatarButton(
        name = name,
        avatarUrl = avatarUrl,
        ringColor = ringColor,
        onFocusChanged = onFocusChanged,
        onClick = onClick,
        semantics = {
            contentDescription = label
            // Only a selected avatar says so, so one that is never selected reads as it always has.
            if (selected) this.selected = true
        },
        modifier = modifier,
    )
}

@Composable
private fun AccountPanel(
    name: String,
    avatarUrl: String?,
    detail: String?,
    tag: String?,
    selected: Boolean,
    avatarFocused: Boolean,
    avatarAtEnd: Boolean,
    rows: List<TvAccountMenuRow>,
    requesterFor: (Any) -> FocusRequester,
    avatarRequester: FocusRequester,
    focusedRowKey: Any?,
    extraContent: (@Composable ColumnScope.() -> Unit)?,
    onRow: (TvAccountMenuRow) -> Unit,
    modifier: Modifier = Modifier,
) {
    val avatarSize = dimensionResource(TvR.dimen.tv_top_bar_avatar_size)
    val ring = dimensionResource(TvR.dimen.tv_top_bar_avatar_ring)
    val shape = BingeTvCorners.Menu
    Column(
        modifier = modifier
            .width(IntrinsicSize.Max)
            .shadow(dimensionResource(TvR.dimen.tv_account_menu_shadow), shape)
            .clip(shape)
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .border(dimensionResource(TvR.dimen.tv_account_menu_outline), MaterialTheme.colorScheme.borderVariant, shape)
            .padding(dimensionResource(DesR.dimen.padding_m)),
        verticalArrangement = Arrangement.spacedBy(dimensionResource(DesR.dimen.padding_xs)),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = dimensionResource(DesR.dimen.padding_s)),
            horizontalArrangement = Arrangement.spacedBy(dimensionResource(DesR.dimen.padding_m)),
            verticalAlignment = Alignment.Top,
        ) {
            // The open menu keeps the selected avatar's ring, so the bar's current destination does not vanish under it. Over the bar's
            // avatar the panel hides it, so the focus ring is drawn here too.
            val ringColor = when {
                avatarFocused -> MaterialTheme.colorScheme.onSurface
                selected -> MaterialTheme.colorScheme.onSurface.copy(alpha = SELECTED_RING_ALPHA)
                else -> null
            }
            val headerRing = if (ringColor != null) Modifier.border(ring, ringColor, BingeShapes.Pill) else Modifier
            val headerAvatar: @Composable () -> Unit = {
                // Top-aligned: over the bar's avatar it must stay on the panel's padding, however tall the words beside it grow.
                Box(
                    Modifier
                        .size(avatarSize)
                        .testTag(ACCOUNT_HEADER_AVATAR_TAG)
                        .then(headerRing)
                        .padding(ring),
                    // Centred as the bar's avatar is, so an odd pixel left in the ring's padding falls on the same side in both.
                    contentAlignment = Alignment.Center,
                ) {
                    BingeTvInitialsAvatar(name = name, size = avatarSize - ring * 2, avatarUrl = avatarUrl)
                }
            }
            // At the end the avatar is the last thing in the row, so it stays on the edge the bar avatar is at.
            if (!avatarAtEnd) headerAvatar()
            AccountWords(name, detail, tag)
            if (avatarAtEnd) headerAvatar()
        }
        extraContent?.invoke(this)
        rows.forEachIndexed { index, row ->
            AccountRow(
                row = row,
                initiallyFocused = row.key == focusedRowKey,
                onClick = { onRow(row) },
                modifier = Modifier
                    .focusRequester(requesterFor(row.key))
                    .then(if (index == 0) Modifier.focusProperties { up = FocusRequester.Cancel } else Modifier),
            )
        }
    }
}

/**
 * A menu row: a plain icon and the label, no tile behind the icon. Focus is a full-width white pill with dark icon and text. A
 * destructive row is in the error colour, and its focused pill is the style's destructive fill, as elsewhere.
 */
@Composable
private fun AccountRow(
    row: TvAccountMenuRow,
    initiallyFocused: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var focused by remember { mutableStateOf(initiallyFocused) }
    val scheme = MaterialTheme.colorScheme
    val destructive = row.confirm != null
    val style = MaterialTheme.tvStyle
    // A destructive row keeps its colour when focused, as every destructive control does: the pill is the style's destructive
    // fill, because the error colour is too pale to read on a white one.
    val content = when {
        destructive && focused -> style.onDestructiveFocusContainer
        destructive -> scheme.error
        focused -> scheme.surface
        else -> scheme.onSurface
    }
    val fill = when {
        destructive && focused -> style.destructiveFocusContainer
        focused -> scheme.onSurface
        else -> Color.Transparent
    }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = dimensionResource(TvR.dimen.tv_icon_button_diameter))
            .clip(BingeShapes.Pill)
            .background(fill)
            .tvClickable(role = Role.Button, onFocusChanged = { focused = it }, onClick = onClick)
            .padding(horizontal = dimensionResource(DesR.dimen.padding_m), vertical = dimensionResource(DesR.dimen.padding_s)),
        horizontalArrangement = Arrangement.spacedBy(dimensionResource(DesR.dimen.padding_m)),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = row.icon,
            contentDescription = null,
            tint = content,
            modifier = Modifier.size(dimensionResource(TvR.dimen.tv_account_menu_icon_size)),
        )
        Text(
            text = row.label,
            style = MaterialTheme.typography.titleMedium,
            color = content,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun RowScope.AccountWords(
    name: String,
    detail: String?,
    tag: String?,
) {
    Column(Modifier.weight(1f).align(Alignment.CenterVertically)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(dimensionResource(DesR.dimen.padding_s)),
        ) {
            Text(
                text = name,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false),
            )
            if (tag != null) AccountTag(tag)
        }
        if (detail != null) {
            Text(
                text = detail,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/** A short label beside the name, such as a demo account's "Demo": a small pill in the menu's own colours. */
@Composable
private fun AccountTag(tag: String) {
    Text(
        text = tag,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
        modifier = Modifier
            .clip(BingeShapes.Pill)
            .border(dimensionResource(TvR.dimen.tv_account_menu_outline), MaterialTheme.colorScheme.borderVariant, BingeShapes.Pill)
            .padding(horizontal = dimensionResource(DesR.dimen.padding_s), vertical = dimensionResource(DesR.dimen.padding_xs)),
    )
}
