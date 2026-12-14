package com.binge.designsystem.tv.nav

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.layoutId
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.zIndex
import androidx.tv.material3.Icon
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.binge.designsystem.theme.LocalReduceMotion
import com.binge.designsystem.tv.focus.tvClickable
import com.binge.designsystem.tv.focus.tvEntryFocusGroup
import com.binge.designsystem.R as DesR
import com.binge.designsystem.tv.R as TvR

private const val TAB_RESTING_SCALE = 0.8f
private const val TAB_SCALE_MILLIS = 150
private const val CURRENT_TAB_ALPHA = 0.2f

/**
 * The signed-in avatar's menu: its [rows], and [onOpenChange] to tell the scaffold when it opens or closes. [detail], [tag] and
 * [extraContent] are the menu's own, and [initiallyOpen], [initiallyFocusedRowKey] and [initiallyConfirmingRowKey] seed it for a frame.
 */
internal class TvTopBarAccount(
    val rows: List<TvAccountMenuRow>,
    val onOpenChange: (Boolean) -> Unit,
    val detail: String? = null,
    val tag: String? = null,
    val extraContent: (@Composable ColumnScope.() -> Unit)? = null,
    val initiallyOpen: Boolean = false,
    val initiallyFocusedRowKey: Any? = null,
    val initiallyConfirmingRowKey: Any? = null,
    val blocked: Boolean = false,
)

/**
 * The tab bar across the top of a TV shell: [slots] with the account avatar at the start, the tabs centred and a button at the end.
 * A tab commits on click, not on focus. Entering the bar returns to the tab focus last left, [entryOverride] naming another
 * once. [accountAnchor] puts the avatar at the end, beside the gear, with Left and Right running tabs, avatar, gear. [accountPlacement] opens the menu below the avatar or over it. [holdOpen] keeps the bar above the page while the avatar's menu is open; the tabs rest while focus is in the menu. Every key in
 * [iconOnlyKeys] draws its icon without a label. Down from any item lands on [down]. A signed-in header needs at least one
 * shown item, since Right out of the avatar goes to the first. A key in [pendingKeys] is a tab the host has not yet resolved:
 * it is neither drawn nor focusable, and the selection is not changed meanwhile.
 */
@Composable
internal fun TvTabTopBar(
    slots: TvTopBarSlots,
    selectedKey: Any,
    requesters: Map<Any, FocusRequester>,
    down: FocusRequester,
    onSelect: (Any) -> Unit,
    onFocusedChange: (Boolean) -> Unit,
    holdOpen: Boolean,
    entryOverride: Any?,
    account: TvTopBarAccount?,
    iconOnlyKeys: Set<Any> = emptySet(),
    pendingKeys: Set<Any> = emptySet(),
    accountAnchor: TvAccountMenuAnchor = TvAccountMenuAnchor.Start,
    accountPlacement: TvAccountMenuPlacement = TvAccountMenuPlacement.Below,
) {
    val avatarAtEnd = accountAnchor == TvAccountMenuAnchor.End
    // The tabs not yet known to be the account's are neither drawn nor focusable, and the selected one is kept while they are.
    val shownItems = slots.items.filter { it.key !in pendingKeys }
    var barFocused by remember { mutableStateOf(false) }
    // Focus in the account menu is not focus in the tabs: they rest under the open menu.
    var accountFocused by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (barFocused && !accountFocused) 1f else TAB_RESTING_SCALE,
        animationSpec = if (LocalReduceMotion.current) snap() else tween(TAB_SCALE_MILLIS),
        label = "tvTopBarTabScale",
    )
    // Entering the bar returns to the tab focus last left: the selected one, unless the user left on another without opening it.
    var lastFocusedKey by remember(selectedKey) { mutableStateOf(selectedKey) }
    val entryKey =
        listOfNotNull(entryOverride, lastFocusedKey, selectedKey).firstOrNull { it in requesters && it !in pendingKeys } ?: slots.header.key
    val item = { entry: TvNavItem ->
        Modifier
            .onFocusChanged { if (it.hasFocus) lastFocusedKey = entry.key }
            .focusRequester(requesters.getValue(entry.key))
            .focusProperties { this.down = down }
    }
    TvTopBarSlotsLayout(
        endClearance = dimensionResource(DesR.dimen.padding_m),
        modifier = Modifier
            .fillMaxWidth()
            // Above the content below it, which draws later: the account menu opens downward out of the bar's own bounds.
            .zIndex(if (holdOpen) 1f else 0f)
            .onFocusChanged {
                barFocused = it.hasFocus
                onFocusedChange(it.hasFocus)
            }.tvEntryFocusGroup(requesters.getValue(entryKey))
            .padding(
                top = dimensionResource(TvR.dimen.tv_overscan_vertical),
                bottom = dimensionResource(DesR.dimen.padding_s),
                start = dimensionResource(TvR.dimen.tv_overscan_horizontal),
                end = dimensionResource(TvR.dimen.tv_overscan_horizontal),
            ),
    ) {
        val header = slots.header
        // At the start the avatar is the bar's start slot; at the end it joins the gear in the end slot's row.
        val avatarSlot = if (avatarAtEnd) Modifier else Modifier.layoutId(TvTopBarSlot.Start)
        val avatar: @Composable () -> Unit = {
            if (header.displayName != null && account != null) {
                TvAccountMenu(
                    avatarLabel = header.label,
                    name = header.displayName.orEmpty(),
                    avatarUrl = header.avatarUrl,
                    rows = account.rows,
                    detail = account.detail,
                    tag = account.tag,
                    extraContent = account.extraContent,
                    initiallyOpen = account.initiallyOpen,
                    initiallyFocusedRowKey = account.initiallyFocusedRowKey,
                    initiallyConfirmingRowKey = account.initiallyConfirmingRowKey,
                    down = down,
                    anchor = accountAnchor,
                    placement = accountPlacement,
                    avatarFocusRequester = requesters.getValue(header.key),
                    onOpenChange = account.onOpenChange,
                    blocked = account.blocked,
                    selected = header.key == selectedKey,
                    modifier = avatarSlot
                        .reportingSize(dimensionResource(TvR.dimen.tv_top_bar_avatar_size))
                        .onFocusChanged {
                            accountFocused = it.hasFocus
                            if (it.hasFocus) lastFocusedKey = header.key
                        }
                        // Right out of the menu goes to the first tab (the gear, at the end), from the avatar and from every
                        // row alike; Left out of an end avatar goes to the last tab.
                        .focusProperties {
                            if (avatarAtEnd) {
                                right = requesters.getValue(slots.footer.key)
                                left = requesters.getValue(shownItems.last().key)
                            } else {
                                right = requesters.getValue(shownItems.first().key)
                            }
                        },
                )
            } else {
                TopBarAvatar(
                    entry = header,
                    selected = header.key == selectedKey,
                    onClick = { onSelect(header.key) },
                    modifier = item(header).then(avatarSlot),
                )
            }
        }
        if (!avatarAtEnd) avatar()
        TvTopBarTabs(
            spacing = dimensionResource(DesR.dimen.padding_s),
            modifier = Modifier.layoutId(TvTopBarSlot.Tabs).graphicsLayer {
                scaleX = scale
                scaleY = scale
            },
        ) {
            shownItems.forEach { entry ->
                TopBarItem(
                    entry = entry,
                    selected = entry.key == selectedKey,
                    onClick = { onSelect(entry.key) },
                    modifier = item(entry),
                    iconOnly = entry.key in iconOnlyKeys,
                    showCurrent = !accountFocused,
                )
            }
        }
        // The gear opens the Settings sheet and selects no destination, so it stays a button.
        val gear: @Composable (Modifier) -> Unit = { gearModifier ->
            TopBarItem(
                entry = slots.footer,
                selected = null,
                onClick = { onSelect(slots.footer.key) },
                modifier = gearModifier,
                iconOnly = true,
            )
        }
        if (avatarAtEnd) {
            Row(
                modifier = Modifier.layoutId(TvTopBarSlot.End),
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(DesR.dimen.padding_s)),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                avatar()
                gear(item(slots.footer).focusProperties { left = requesters.getValue(header.key) })
            }
        } else {
            gear(item(slots.footer).layoutId(TvTopBarSlot.End))
        }
    }
}

@Composable
private fun TopBarAvatar(
    entry: TvNavItem,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var focused by remember { mutableStateOf(false) }
    TvTopBarAvatarSurface(
        entry = entry,
        selected = selected,
        isFocused = focused,
        modifier = modifier
            .tvClickable(
                role = Role.Tab,
                onFocusChanged = { focused = it },
                onClick = onClick,
            ).clearAndSetSemantics {
                contentDescription = entry.label
                this.selected = selected
            },
    )
}

/**
 * One of the bar's controls. A destination passes [selected] and is a tab, which the accessibility bridge reports as selected
 * (a button's selection reads as checked); null makes it a plain button.
 */
@Composable
private fun TopBarItem(
    entry: TvNavItem,
    selected: Boolean?,
    onClick: () -> Unit,
    iconOnly: Boolean,
    modifier: Modifier = Modifier,
    showCurrent: Boolean = true,
) {
    var focused by remember { mutableStateOf(false) }
    val scheme = MaterialTheme.colorScheme
    val container = when {
        focused -> scheme.onSurface
        selected == true && showCurrent -> scheme.onSurface.copy(alpha = CURRENT_TAB_ALPHA)
        else -> Color.Transparent
    }
    val tint = if (focused) scheme.surface else scheme.onSurface
    // Sized as the detail tabs are, by its own padding, so the surface hugs the label and an icon gets a square.
    Row(
        modifier = modifier
            .clip(MaterialTheme.shapes.small)
            .background(container)
            .tvClickable(role = if (selected == null) Role.Button else Role.Tab, onFocusChanged = { focused = it }, onClick = onClick)
            .clearAndSetSemantics {
                contentDescription = entry.label
                if (selected != null) this.selected = selected
            }.padding(
                horizontal = if (iconOnly) {
                    dimensionResource(
                        DesR.dimen.padding_s,
                    )
                } else {
                    dimensionResource(TvR.dimen.tv_tab_top_bar_item_padding_horizontal)
                },
                vertical = dimensionResource(DesR.dimen.padding_s),
            ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (iconOnly) {
            Icon(
                imageVector = entry.icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(dimensionResource(TvR.dimen.tv_button_icon)),
            )
        } else {
            Text(
                text = entry.label,
                style = MaterialTheme.typography.titleMedium,
                color = tint,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/**
 * Reports a square of [size] to the parent however large the content is, centring the content in it. The shared account menu
 * reserves a larger slot around its 36 dp avatar, which would make the signed-in bar taller than the signed-out one and push the
 * avatar in from the edge.
 */
private fun Modifier.reportingSize(size: Dp): Modifier =
    layout { measurable, constraints ->
        val placeable = measurable.measure(constraints)
        val reported = size.roundToPx()
        layout(reported, reported) { placeable.placeRelative((reported - placeable.width) / 2, (reported - placeable.height) / 2) }
    }
