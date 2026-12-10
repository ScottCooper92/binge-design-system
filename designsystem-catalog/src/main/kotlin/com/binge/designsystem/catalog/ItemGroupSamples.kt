package com.binge.designsystem.catalog

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Dns
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.HighQuality
import androidx.compose.material.icons.filled.Inbox
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Policy
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.state.ToggleableState
import com.binge.designsystem.R
import com.binge.designsystem.component.BingeInitialsAvatar
import com.binge.designsystem.component.ItemGroup
import com.binge.designsystem.component.ItemRows
import com.binge.designsystem.component.ListItem
import com.binge.designsystem.component.ListItemConnector
import com.binge.designsystem.component.ListItemDestination
import com.binge.designsystem.component.ListItemNote
import com.binge.designsystem.component.ProvideRowFocus
import com.binge.designsystem.preview.ScreenshotTheme
import com.binge.designsystem.theme.BingeSentiment
import com.binge.designsystem.theme.BingeShapes
import com.binge.designsystem.theme.accent
import com.binge.designsystem.theme.tonalContainer

/**
 * Public samples for [ItemGroup] — a clipped card of list items with dividers: a titled group
 * of plain rows, and an untitled group with tinted icons and count badges. See the convention KDoc
 * on [MediaCardRatedSample].
 */
@Frame("titled")
@Composable
fun ItemGroupTitledSample() {
    ScreenshotTheme {
        ItemGroup(
            title = "My library",
            rows = listOf(
                ListItem(icon = Icons.Filled.Bookmark, label = "Watchlist", detail = "42 titles"),
                ListItem(icon = Icons.Filled.Bookmark, label = "Watched", detail = "186 titles"),
                ListItem(icon = Icons.Filled.Settings, label = "Preferences"),
            ),
        )
    }
}

/** An untitled group whose rows carry sentiment-tinted icons and trailing count badges. */
@Frame("tinted")
@Composable
fun ItemGroupTintedSample() {
    ScreenshotTheme {
        ItemGroup(
            title = null,
            rows = listOf(
                ListItem(
                    icon = Icons.Filled.Inbox,
                    iconTint = BingeSentiment.Caution.accent(),
                    label = "Requests",
                    detail = "Approve, decline & track",
                    badgeCount = 3,
                    badgeTint = BingeSentiment.Caution.accent(),
                ),
                ListItem(
                    icon = Icons.Filled.People,
                    iconTint = BingeSentiment.Info.accent(),
                    label = "Users",
                    detail = "Roles, quotas & permissions",
                    badgeCount = 8,
                    badgeTint = BingeSentiment.Neutral.accent(),
                ),
            ),
        )
    }
}

/**
 * The two badge forms on the default badge: a count, and the uncounted alert for something that
 * wants the user with nothing to count. Each sits before the row's own trailing control.
 */
@Frame("badges")
@Composable
fun ItemGroupBadgesSample() {
    ScreenshotTheme {
        ItemGroup(
            title = "Companion apps",
            rows = listOf(
                ListItem(
                    icon = Icons.Filled.Inbox,
                    label = "Requests",
                    detail = "2 waiting for you",
                    badgeCount = 2,
                ),
                ListItem(
                    icon = Icons.Filled.People,
                    label = "Accounts",
                    detail = "Sign in again to keep syncing",
                    badgeAlert = true,
                ),
            ),
        )
    }
}

/**
 * A group standing in as a navigation list beside a detail pane: the open row carries the selected
 * wash, the rest do not. The wash is the only difference — the row keeps its chevron and its badge.
 */
@Frame("selected")
@Composable
fun ItemGroupSelectedSample() {
    // Seeded on Requests; tapping a row opens it, as a navigation list beside a pane would.
    var open by remember { mutableStateOf("Requests") }
    ScreenshotTheme {
        ItemGroup(
            title = "Manage",
            rows = listOf(
                ListItem(
                    icon = Icons.Filled.Inbox,
                    iconTint = BingeSentiment.Caution.accent(),
                    label = "Requests",
                    detail = "Approve, decline & track",
                    badgeCount = 3,
                    badgeTint = BingeSentiment.Caution.accent(),
                    selected = open == "Requests",
                    onClick = { open = "Requests" },
                ),
                ListItem(
                    icon = Icons.Filled.People,
                    iconTint = BingeSentiment.Info.accent(),
                    label = "Users",
                    detail = "Roles, quotas & permissions",
                    selected = open == "Users",
                    onClick = { open = "Users" },
                ),
                ListItem(
                    icon = Icons.Filled.Settings,
                    label = "Settings",
                    detail = "Server & connection",
                    selected = open == "Settings",
                    onClick = { open = "Settings" },
                ),
            ),
        )
    }
}

/**
 * A row that leaves the app carries ↗ instead of the chevron — shown beside an ordinary
 * in-app row so the two read as distinct promises at a glance.
 */
@Frame("external")
@Composable
fun ItemGroupExternalSample() {
    ScreenshotTheme {
        ItemGroup(
            title = "About",
            rows = listOf(
                ListItem(icon = Icons.Filled.Settings, label = "Preferences"),
                ListItem(
                    icon = Icons.Filled.Policy,
                    label = "Privacy policy",
                    destination = ListItemDestination.External,
                ),
            ),
        )
    }
}

/**
 * Rows that act where they are carry no chevron and read as buttons: an ordinary action in the primary colour, one
 * running with its spinner, and a destructive one in its icon's red, beside an in-app row for contrast.
 */
@Frame("action")
@Composable
fun ItemGroupActionSample() {
    ScreenshotTheme {
        ItemGroup(
            title = "Libraries",
            rows = listOf(
                ListItem(icon = Icons.Filled.Folder, label = "Library settings"),
                ListItem(icon = Icons.Filled.Sync, label = "Sync libraries", destination = ListItemDestination.Action),
                ListItem(
                    icon = Icons.Filled.Refresh,
                    label = "Start a full scan",
                    detail = "Scanning 3 of 12",
                    loading = true,
                    destination = ListItemDestination.Action,
                ),
                ListItem(
                    icon = Icons.Filled.Delete,
                    iconTint = MaterialTheme.colorScheme.error,
                    label = "Delete the library",
                    destination = ListItemDestination.Action,
                ),
            ),
        )
    }
}

/**
 * The same rows as [ItemGroupTitledSample] with [ItemGroup]'s `rowVerticalPadding` raised
 * one rung on the padding ramp, for a caller whose rows are its main content.
 */
@Frame("tallRows")
@Composable
fun ItemGroupTallRowsSample() {
    ScreenshotTheme {
        ItemGroup(
            title = "My library",
            rows = listOf(
                ListItem(icon = Icons.Filled.Bookmark, label = "Watchlist", detail = "42 titles"),
                ListItem(icon = Icons.Filled.Bookmark, label = "Watched", detail = "186 titles"),
                ListItem(icon = Icons.Filled.Settings, label = "Preferences"),
            ),
            rowVerticalPadding = dimensionResource(R.dimen.padding_m),
        )
    }
}

/**
 * The same rows as [ItemGroupTitledSample] with [ItemGroup]'s `titleSpacing` dropped one
 * rung on the padding ramp, for a sheet whose titled groups sit close together.
 */
@Frame("tightTitle")
@Composable
fun ItemGroupTightTitleSample() {
    ScreenshotTheme {
        ItemGroup(
            title = "My library",
            rows = listOf(
                ListItem(icon = Icons.Filled.Bookmark, label = "Watchlist", detail = "42 titles"),
                ListItem(icon = Icons.Filled.Bookmark, label = "Watched", detail = "186 titles"),
                ListItem(icon = Icons.Filled.Settings, label = "Preferences"),
            ),
            titleSpacing = dimensionResource(R.dimen.padding_xs),
        )
    }
}

/**
 * [ListItem.leadingContent] standing in for the icon box: a user list, each row led by an avatar
 * rather than a glyph. `icon` is still supplied (the parameter has no default) but never drawn,
 * since [leadingContent] wins when set.
 */
@Frame("leadingContent")
@Composable
fun ItemGroupLeadingContentSample() {
    ScreenshotTheme {
        ItemGroup(
            title = "Users",
            rows = listOf(
                ListItem(
                    icon = Icons.Filled.People,
                    leadingContent = {
                        BingeInitialsAvatar(
                            name = "Ada Lovelace",
                            size = dimensionResource(R.dimen.item_group_icon_size),
                        )
                    },
                    label = "Ada Lovelace",
                    detail = "Owner",
                ),
                ListItem(
                    icon = Icons.Filled.People,
                    leadingContent = {
                        BingeInitialsAvatar(
                            name = "Grace Hopper",
                            size = dimensionResource(R.dimen.item_group_icon_size),
                        )
                    },
                    label = "Grace Hopper",
                    detail = "Can request",
                ),
            ),
        )
    }
}

/**
 * A call in flight from one row: it swaps its chevron for a spinner, and the rows that would start
 * another call are dimmed and inert. A row that does not touch the same resource, here the link out,
 * stays live.
 */
@Frame("busy")
@Composable
fun ItemGroupBusySample() {
    ScreenshotTheme {
        ItemGroup(
            title = "Actions",
            rows = listOf(
                ListItem(
                    icon = Icons.Filled.Policy,
                    label = "Open on server",
                    destination = ListItemDestination.External,
                ),
                ListItem(icon = Icons.Filled.Flag, label = "Report an issue", enabled = false),
                ListItem(
                    icon = Icons.Filled.Block,
                    iconTint = BingeSentiment.Negative.accent(),
                    label = "Block",
                    loading = true,
                ),
            ),
        )
    }
}

/**
 * [ListItem.detailLoading]: a row whose summary is still on its way holds a skeleton line where it will land, beside
 * one that has arrived. Both rows stay tappable.
 */
@Frame("detailLoading")
@Composable
fun ItemGroupDetailLoadingSample() {
    ScreenshotTheme {
        ItemGroup(
            title = "Companions",
            rows = listOf(
                ListItem(icon = Icons.Filled.Inbox, label = "Requests", detail = "Requested · downloading 40%"),
                ListItem(icon = Icons.Filled.Sync, label = "Sources", detailLoading = true),
            ),
        )
    }
}

/**
 * [ListItem.note]: a line of its own under the detail, so a long label cannot crowd it out. A plain note, and a
 * [ListItemNote.warning] one in the error colour, each led by its icon.
 */
@Frame("note")
@Composable
fun ItemGroupNoteSample() {
    ScreenshotTheme {
        ItemGroup(
            title = "Sources",
            rows = listOf(
                ListItem(
                    icon = Icons.Filled.PlayCircle,
                    label = "Night of the Living Dead (1968), restored from the original negative",
                    detail = "Archive · H.264",
                    note = ListItemNote("Public domain (US)", icon = Icons.Filled.Verified),
                ),
                ListItem(
                    icon = Icons.Filled.PlayCircle,
                    label = "Home recording",
                    detail = "Archive",
                    note = ListItemNote("No licence stated", icon = Icons.Filled.Warning, warning = true),
                ),
            ),
        )
    }
}

/**
 * [ItemRows] with no surface of its own, drawn inside a card the caller supplies — the request
 * quota readout living on the account card, rather than [ItemGroup]'s own clipped surface.
 */
@Frame("noSurface")
@Composable
fun ItemRowsNoSurfaceSample() {
    ScreenshotTheme {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(BingeShapes.Large)
                .background(BingeSentiment.Info.accent().tonalContainer())
                .padding(vertical = dimensionResource(R.dimen.padding_s)),
        ) {
            ItemRows(
                rows = listOf(
                    ListItem(icon = Icons.Filled.Inbox, label = "Request quota", detail = "8 of 10 used this month"),
                    ListItem(icon = Icons.Filled.Inbox, label = "Resets", detail = "In 12 days", clickable = false),
                ),
            )
        }
    }
}

/**
 * A parent row with its children joined to it by [ListItem.connector]: the first children
 * continue the line, the last one stops at the curve. Each child keeps its own icon box.
 */
@Frame("connector")
@Composable
fun ItemGroupConnectorSample() {
    ScreenshotTheme {
        ItemGroup(
            title = null,
            rows = listOf(
                ListItem(icon = Icons.Filled.Tune, label = "Advanced options"),
                ListItem(
                    icon = Icons.Filled.Dns,
                    label = "Server",
                    detail = "Home",
                    connector = ListItemConnector.Continue,
                ),
                ListItem(
                    icon = Icons.Filled.HighQuality,
                    label = "Quality profile",
                    detail = "HD-1080p",
                    connector = ListItemConnector.Continue,
                ),
                ListItem(
                    icon = Icons.Filled.Folder,
                    label = "Root folder",
                    detail = "/media/movies",
                    connector = ListItemConnector.End,
                ),
            ),
        )
    }
}

/**
 * Switch rows ([ListItem.toggled]): on, off, disabled, and read-only, each drawing its own switch and no chevron. A
 * read-only row (`clickable = false`) greys its switch without dimming the row, as a disabled one does.
 */
@Frame("switches")
@Composable
fun ItemGroupSwitchSample() {
    var trustProxy by remember { mutableStateOf(true) }
    var forceIpv4 by remember { mutableStateOf(false) }
    ScreenshotTheme {
        ItemGroup(
            title = "Network",
            rows = listOf(
                ListItem(
                    icon = Icons.Filled.Dns,
                    label = "Trust proxy",
                    detail = "Read the client address from headers",
                    toggled = trustProxy,
                    onClick = { trustProxy = !trustProxy },
                ),
                ListItem(icon = Icons.Filled.Policy, label = "Force IPv4", toggled = forceIpv4, onClick = { forceIpv4 = !forceIpv4 }),
                ListItem(icon = Icons.Filled.Block, label = "CSRF protection", toggled = true, enabled = false),
                ListItem(icon = Icons.Filled.Settings, label = "Set by the server", toggled = true, clickable = false),
            ),
        )
    }
}

/**
 * A bulk editor's switch rows ([ListItem.toggleState]): a setting every selected user has, one none has, and one only
 * some have, drawn off with a dash. Tapping the mixed row cycles it on, off, and back to mixed.
 */
@Frame("mixedSwitches")
@Composable
fun ItemGroupMixedSwitchSample() {
    var requests by remember { mutableStateOf(ToggleableState.Indeterminate) }
    ScreenshotTheme {
        ItemGroup(
            title = "3 users selected",
            rows = listOf(
                ListItem(icon = Icons.Filled.Dns, label = "Request", toggleState = ToggleableState.On),
                ListItem(
                    icon = Icons.Filled.Tune,
                    label = "Auto-approve",
                    detail = "Some of the selected users have this",
                    toggleState = requests,
                    onClick = {
                        requests = when (requests) {
                            ToggleableState.Indeterminate -> ToggleableState.On
                            ToggleableState.On -> ToggleableState.Off
                            ToggleableState.Off -> ToggleableState.Indeterminate
                        }
                    },
                ),
                ListItem(icon = Icons.Filled.Block, label = "Manage users", toggleState = ToggleableState.Off),
            ),
        )
    }
}

/** Labels long enough to reach the end of their rows: the text stops the trailing gap short of the switch and the chevron. */
@Frame("longLabels")
@Composable
fun ItemGroupLongLabelSample() {
    var partial by remember { mutableStateOf(true) }
    ScreenshotTheme {
        ItemGroup(
            title = "Requests",
            rows = listOf(
                ListItem(
                    icon = Icons.Filled.Tune,
                    label = "Allow partial series requests for every user",
                    detail = "Lets a request ask for some seasons of a series and leave the rest for anyone on the server to request later",
                    toggled = partial,
                    onClick = { partial = !partial },
                ),
                ListItem(
                    icon = Icons.Filled.HighQuality,
                    label = "Default quality profile for new requests",
                    detail = "HD-1080p",
                ),
            ),
        )
    }
}

/** A row whose detail has to be read in full: [ListItem.supportingMaxLines] lets it take three lines, ellipsized after that. */
@Frame("supportingLines")
@Composable
fun ItemGroupSupportingLinesSample() {
    ScreenshotTheme {
        ItemGroup(
            title = "Notifications",
            rows = listOf(
                ListItem(
                    icon = Icons.Filled.Tune,
                    label = "Notifications are blocked",
                    detail = "Allow them in the system settings to be told about requests, approvals and failures. Until you do, " +
                        "none of the alerts you turn on here will reach this device, whatever the server sends.",
                    detailColor = MaterialTheme.colorScheme.error,
                    supportingMaxLines = 3,
                ),
                ListItem(icon = Icons.Filled.HighQuality, label = "Default quality profile", detail = "HD-1080p"),
            ),
        )
    }
}

/**
 * A row that opens something below it ([ListItem.expanded]): it draws an expand or collapse chevron in
 * place of the destination one and tells a screen reader which state it is in. The first row starts open
 * and the second closed; tapping flips each.
 */
@Frame("expanded")
@Composable
fun ItemGroupExpandedSample() {
    var advancedOpen by remember { mutableStateOf(true) }
    var notificationsOpen by remember { mutableStateOf(false) }
    ScreenshotTheme {
        ItemGroup(
            title = "Settings",
            rows = listOf(
                ListItem(
                    icon = Icons.Filled.Tune,
                    label = "Advanced",
                    expanded = advancedOpen,
                    onClick = { advancedOpen = !advancedOpen },
                ),
                ListItem(
                    icon = Icons.Filled.Flag,
                    label = "Notifications",
                    expanded = notificationsOpen,
                    onClick = { notificationsOpen = !notificationsOpen },
                ),
            ),
        )
    }
}

/** [ItemGroup]'s `belowRows` slot: content under the rows sits on the same surface as them, not on a card of its own. */
@Frame("BelowRows")
@Composable
fun ItemGroupBelowRowsSample() {
    ScreenshotTheme {
        ItemGroup(
            title = null,
            rows = listOf(ListItem(icon = Icons.Filled.Star, label = "Show options", detail = "Reveals the extra options below")),
            belowRows = {
                HorizontalDivider()
                Text(text = "Expanded content", modifier = Modifier.padding(dimensionResource(R.dimen.padding_m)))
            },
        )
    }
}

/** An untitled group with a non-clickable row (`clickable = false`): no chevron, and the row reads as information. */
@Frame("UntitledNonClickable")
@Composable
fun ItemGroupUntitledNonClickableSample() {
    ScreenshotTheme {
        ItemGroup(
            title = null,
            rows = listOf(
                ListItem(
                    icon = Icons.Filled.Notifications,
                    label = "Notifications",
                    detail = "Alerts you when a request is approved",
                    clickable = false,
                ),
            ),
        )
    }
}

/** [ListItem.iconPainter] wins over [ListItem.icon]: the row draws the star, never the bell it names as fallback. */
@Frame("PainterIcon")
@Composable
fun ItemGroupPainterIconSample() {
    ScreenshotTheme {
        ItemGroup(
            title = null,
            rows = listOf(
                ListItem(
                    icon = Icons.Filled.Notifications,
                    iconPainter = { rememberVectorPainter(Icons.Filled.Star) },
                    label = "Seerr",
                    detail = "A glyph resolved by the caller",
                ),
            ),
        )
    }
}

/**
 * Rows whose text wraps: the leading icon stays level with the first line, at two lines and at three, and a
 * [ListItem.connector] child row's curve still meets its icon.
 */
@Frame("wrappingRows", matrix = [FrameMatrix.Component, FrameMatrix.WorstCaseFont])
@Composable
fun ItemGroupWrappingRowsSample() {
    ScreenshotTheme {
        ItemGroup(
            title = "Logs",
            rows = listOf(
                ListItem(
                    icon = Icons.Filled.Folder,
                    label = "Transcode log for the last playback",
                    detail = "Written when the server last re-encoded a stream",
                ),
                ListItem(
                    icon = Icons.Filled.Folder,
                    label = "FFmpeg.Transcode-2026-10-31_19-40-56_3f9a1c7e5b2d4a60.log",
                    detail = "Written when the server last re-encoded a stream",
                ),
                ListItem(
                    icon = Icons.Filled.Dns,
                    label = "Server",
                    detail = "Home",
                    connector = ListItemConnector.Continue,
                ),
                ListItem(
                    icon = Icons.Filled.Folder,
                    label = "FFmpeg.Transcode-2026-10-31_19-40-56_3f9a1c7e5b2d4a60.log",
                    detail = "Written when the server last re-encoded a stream",
                    connector = ListItemConnector.End,
                ),
            ),
        )
    }
}

/**
 * A screen that opened on one of its rows, as a search result does: [ProvideRowFocus] has scrolled to the row with the key and
 * washed it. Drawn at the wash's peak. The catalog's live version is [ItemGroupRowFocusDemo].
 */
@Frame("rowFocus")
@Composable
fun ItemGroupRowFocusSample() {
    ScreenshotTheme {
        ProvideRowFocus(key = "https", showAtPeak = true) {
            ItemGroup(
                title = "Networking",
                rows = listOf(
                    ListItem(icon = Icons.Filled.Dns, label = "HTTP port", detail = "8096", key = "http"),
                    ListItem(icon = Icons.Filled.Dns, label = "HTTPS port", detail = "8920", key = "https"),
                    ListItem(icon = Icons.Filled.Verified, label = "Enable HTTPS", toggled = true, key = "enable"),
                ),
            )
        }
    }
}
