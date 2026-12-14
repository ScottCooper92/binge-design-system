package com.binge.designsystem.tv.catalog

import androidx.compose.foundation.Image
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ClosedCaption
import androidx.compose.material.icons.filled.Dns
import androidx.compose.material.icons.filled.HighQuality
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Warning
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.binge.designsystem.theme.BingeShapes
import com.binge.designsystem.tv.component.TvCheckboxRow
import com.binge.designsystem.tv.component.TvChoiceRow
import com.binge.designsystem.tv.component.TvChoiceUi
import com.binge.designsystem.tv.component.TvCompactButton
import com.binge.designsystem.tv.component.TvConfirmDialogContent
import com.binge.designsystem.tv.component.TvInfoCard
import com.binge.designsystem.tv.component.TvMessageDialogContent
import com.binge.designsystem.tv.component.TvSideSheetNote
import com.binge.designsystem.tv.component.TvSideSheetPanel
import com.binge.designsystem.tv.component.TvSideSheetReadout
import com.binge.designsystem.tv.component.TvSideSheetRow
import com.binge.designsystem.tv.component.TvSideSheetRows
import com.binge.designsystem.tv.component.TvSideSheetTitle
import com.binge.designsystem.tv.component.TvSwitch
import com.binge.designsystem.tv.focus.tvFocusContentColor
import com.binge.designsystem.tv.theme.TvButtonStyle
import com.binge.designsystem.tv.R as TvR

/**
 * A choice whose rows carry a count, and one that has none: that row reserves the supporting line, so all three stand
 * at one height and the list reads as one set.
 */
@Composable
fun TvSideSheetRowReservedLineSample() {
    var selected by remember { mutableStateOf("Pending") }
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.CenterEnd) {
        TvSideSheetPanel {
            TvSideSheetTitle("Show requests")
            TvSideSheetRows {
                TvSideSheetRow(
                    label = "Pending",
                    icon = Icons.Filled.Schedule,
                    supportingText = "12 requests",
                    onClick = { selected = "Pending" },
                    selected = selected == "Pending",
                    initiallyFocused = true,
                )
                TvSideSheetRow(
                    label = "Approved",
                    icon = Icons.Filled.CheckCircle,
                    supportingText = "48 requests",
                    onClick = { selected = "Approved" },
                    selected = selected == "Approved",
                )
                TvSideSheetRow(
                    label = "All",
                    icon = Icons.AutoMirrored.Filled.List,
                    onClick = { selected = "All" },
                    selected = selected == "All",
                    reserveSupportingLine = true,
                )
            }
        }
    }
}

/**
 * A row whose label is the whole point, such as a service's name, with [TvSideSheetRow]'s `labelMaxLines` raised so a long one wraps
 * beside its switch instead of ending in an ellipsis. The icon and the switch keep their slot, and the short row beside it stays one line.
 */
@Composable
fun TvSideSheetRowWrappedLabelSample() {
    var first by remember { mutableStateOf(true) }
    var second by remember { mutableStateOf(false) }
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.CenterEnd) {
        TvSideSheetPanel {
            TvSideSheetTitle("Rows on your hubs")
            TvSideSheetRows {
                TvSideSheetRow(
                    label = "Popular on Amazon Prime Video with Ads, including every channel add-on",
                    icon = Icons.Filled.PlayCircle,
                    labelMaxLines = 3,
                    role = Role.Switch,
                    onClick = { first = !first },
                    trailing = { isFocused -> TvSwitch(checked = first, isFocused = isFocused) },
                    initiallyFocused = true,
                )
                TvSideSheetRow(
                    label = "Popular on Netflix",
                    icon = Icons.Filled.PlayCircle,
                    labelMaxLines = 3,
                    role = Role.Switch,
                    onClick = { second = !second },
                    trailing = { isFocused -> TvSwitch(checked = second, isFocused = isFocused) },
                )
            }
        }
    }
}

/**
 * A page opened from a [com.binge.designsystem.tv.component.TvSideSheetStack]'s list: its own title and its own rows
 * on the same panel, the first focused. The stack's live behaviour, a page opening over another and focus returning to the
 * row that opened it, is [TvSideSheetStackDemo]'s.
 */
@Composable
fun TvSideSheetStackPageSample() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.CenterEnd) {
        TvSideSheetPanel {
            TvSideSheetTitle("Notifications")
            TvSideSheetRows {
                TvSideSheetRow(label = "New requests", supportingText = "On", onClick = {}, initiallyFocused = true)
                TvSideSheetRow(label = "Approved requests", supportingText = "On", onClick = {})
                TvSideSheetRow(label = "Issues", supportingText = "Off", onClick = {})
            }
        }
    }
}

/**
 * A sheet that shows facts as well as offering controls: the read-outs stay out of the focus order at full contrast, and the
 * one control below them is focused.
 */
@Composable
fun TvSideSheetReadoutSample() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.CenterEnd) {
        TvSideSheetPanel {
            TvSideSheetTitle("Server")
            TvSideSheetRows {
                TvSideSheetReadout(label = "Address", supportingText = "http://media.local:5055", icon = Icons.Filled.Dns)
                TvSideSheetReadout(label = "Version", supportingText = "2.7.3", icon = Icons.Filled.Info)
                TvSideSheetRow(
                    label = "Scan the library",
                    supportingText = "Last run 2 hours ago",
                    icon = Icons.Filled.Refresh,
                    onClick = {},
                    initiallyFocused = true,
                )
            }
        }
    }
}

/** A row whose label is longer than the sheet is wide: it stops on one line with an ellipsis, beside its tick. */
@Composable
fun TvSideSheetRowLongLabelSample() {
    val longLabel = "The extended director's cut of the complete first season, remastered"
    val shortLabel = "Watch later"
    var selected by remember { mutableStateOf(longLabel) }
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.CenterEnd) {
        TvSideSheetPanel {
            TvSideSheetTitle("Add to a list")
            TvSideSheetRows {
                TvSideSheetRow(
                    label = longLabel,
                    onClick = { selected = longLabel },
                    selected = selected == longLabel,
                    initiallyFocused = true,
                )
                TvSideSheetRow(
                    label = shortLabel,
                    onClick = { selected = shortLabel },
                    selected = selected == shortLabel,
                )
            }
        }
    }
}

/**
 * [TvSideSheetNote]: a line of its own under the second line, so the one-line label cannot cut it off. The focused row's
 * note takes the fill's colour; the resting row's [TvSideSheetNote.warning] note rests in the error colour.
 */
@Composable
fun TvSideSheetRowNoteSample() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.CenterEnd) {
        TvSideSheetPanel {
            TvSideSheetTitle("Sources")
            TvSideSheetRows {
                TvSideSheetRow(
                    label = "Night of the Living Dead (1968), restored from the original negative",
                    icon = Icons.Filled.PlayCircle,
                    supportingText = "Archive · H.264",
                    note = TvSideSheetNote("No licence stated", icon = Icons.Filled.Warning, warning = true),
                    onClick = {},
                    initiallyFocused = true,
                )
                TvSideSheetRow(
                    label = "Home recording",
                    icon = Icons.Filled.PlayCircle,
                    supportingText = "Archive",
                    note = TvSideSheetNote("All rights reserved", icon = Icons.Filled.Warning, warning = true),
                    onClick = {},
                )
                TvSideSheetRow(
                    label = "Plan 9 from Outer Space",
                    icon = Icons.Filled.PlayCircle,
                    supportingText = "Archive",
                    note = TvSideSheetNote("Public domain (US)", icon = Icons.Filled.Verified),
                    onClick = {},
                )
            }
        }
    }
}

/** Rows about one title each: a poster thumbnail and a second line, the first row focused and the second at rest. */
@Composable
fun TvSideSheetRowThumbnailSample() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.CenterEnd) {
        TvSideSheetPanel {
            TvSideSheetTitle("Add to a list")
            TvSideSheetRows {
                TvSideSheetRow(
                    label = "Dune: Part Two",
                    supportingText = "2024 · Film",
                    onClick = {},
                    leading = { PosterThumbnail() },
                    initiallyFocused = true,
                )
                TvSideSheetRow(
                    label = "Severance",
                    supportingText = "2022 · Series",
                    onClick = {},
                    leading = { PosterThumbnail() },
                )
                TvSideSheetRow(
                    label = "Remove from this list",
                    supportingText = "It stays in your other lists, and keeps its place in each of them.",
                    onClick = {},
                    destructive = true,
                )
            }
        }
    }
}

/** A stand-in for a poster image: the size the leading slot is meant for, in a placeholder fill. */
@Composable
private fun PosterThumbnail() {
    Box(
        Modifier
            .size(
                width = dimensionResource(TvR.dimen.tv_side_sheet_thumbnail_width),
                height = dimensionResource(TvR.dimen.tv_side_sheet_thumbnail_height),
            ).clip(BingeShapes.TvListItem)
            .background(MaterialTheme.colorScheme.surfaceVariant),
    )
}

/** A destructive confirm, as it first appears: focus on Cancel, so a stray OK does nothing. */
@Composable
fun TvConfirmDialogSample() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        TvConfirmDialogContent(
            title = "Delete this request?",
            message = "It is removed from the server for everyone.",
            confirmLabel = "Delete",
            dismissLabel = "Cancel",
            destructive = true,
            onConfirm = {},
            onDismissRequest = {},
            initiallyDismissFocused = true,
        )
    }
}

/** A confirm with an option it applies, between the message and the buttons: focus still arrives on Cancel. */
@Composable
fun TvConfirmDialogExtraContentSample() {
    var alsoBlock by remember { mutableStateOf(true) }
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        TvConfirmDialogContent(
            title = "Delete this request?",
            message = "It is removed from the server for everyone.",
            confirmLabel = "Delete",
            dismissLabel = "Cancel",
            destructive = true,
            onConfirm = {},
            onDismissRequest = {},
            initiallyDismissFocused = true,
            extraContent = {
                TvCheckboxRow(label = "Also block this title", checked = alsoBlock, onCheckedChange = { alsoBlock = it })
            },
        )
    }
}

/** A message dialog: what happened, the cause and the next step, and one button that acknowledges it, focused. */
@Composable
fun TvMessageDialogSample() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        TvMessageDialogContent(
            title = "The backup wasn't made",
            message = "The server may need 5 GiB free where it keeps backups. Free up space there, then try again.",
            confirmLabel = "OK",
            onDismiss = {},
            initiallyFocused = true,
        )
    }
}

/**
 * A message with something the user acts on between it and the button, a shown-once key and a Copy button: focus still arrives on
 * the message's own button, and the key does not take it.
 */
@Composable
fun TvMessageDialogKeyWithCopySample() {
    var copied by remember { mutableStateOf(false) }
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        TvMessageDialogContent(
            title = "Copy your API key now",
            message = "This is the only time it is shown.",
            confirmLabel = "I have copied it",
            onDismiss = {},
            initiallyFocused = true,
            extraContent = {
                Text(text = TV_SHOWN_ONCE_KEY, style = MaterialTheme.typography.bodyLarge, fontFamily = FontFamily.Monospace)
                TvCompactButton(label = if (copied) "Copied" else "Copy", onClick = { copied = true }, style = TvButtonStyle.Secondary)
            },
        )
    }
}

private const val TV_SHOWN_ONCE_KEY = "jf_7c1e9a40b2d84f6a9e3b5c0d1f2a8b647c1e9a40b2d84f6a9e3b5c0d1f2a8b64"

/**
 * A milder or a more severe outcome as a switch row between the message and the buttons, off by default: the confirm names
 * the milder one until the switch is on. Still two buttons on one row, and focus arrives on Cancel.
 */
@Composable
fun TvConfirmDialogSwitchSample() {
    var deleteFiles by remember { mutableStateOf(false) }
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        TvConfirmDialogContent(
            title = "Remove this request?",
            message =
                if (deleteFiles) {
                    "The request and its files on the server are removed."
                } else {
                    "The request is removed. Its files stay on the server."
                },
            confirmLabel = if (deleteFiles) "Remove and delete files" else "Remove request",
            dismissLabel = "Cancel",
            destructive = true,
            onConfirm = {},
            onDismissRequest = {},
            initiallyDismissFocused = true,
            extraContent = {
                TvSideSheetRow(label = "Also delete the files", onClick = { deleteFiles = !deleteFiles }, role = Role.Switch) { isFocused ->
                    TvSwitch(checked = deleteFiles, isFocused = isFocused)
                }
            },
        )
    }
}

/**
 * A choice the confirm applies to, with nothing preselected: the confirm is greyed out until one is picked, and focus still
 * arrives on Cancel. For a destructive action that must name what it acts on.
 */
@Composable
fun TvConfirmDialogChoiceRequiredSample() {
    var picked by remember { mutableStateOf<String?>(null) }
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        TvConfirmDialogContent(
            title = "Delete files?",
            message = "Choose which version's files to delete from the server. This cannot be undone.",
            confirmLabel = "Delete",
            dismissLabel = "Cancel",
            destructive = true,
            onConfirm = {},
            onDismissRequest = {},
            confirmEnabled = picked != null,
            initiallyDismissFocused = true,
            extraContent = {
                TvChoiceRow(
                    choices = listOf(TvChoiceUi("standard", "Standard"), TvChoiceUi("4k", "4K")),
                    selectedKey = picked.orEmpty(),
                    onSelect = { picked = it },
                )
            },
        )
    }
}

/**
 * A row that opens a page, ending in its chevron, beside a destructive row that is focused: the destructive row fills with
 * the error colour, as a destructive button does, not with the accent.
 */
@Composable
fun TvSideSheetRowTrailingSample() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.CenterEnd) {
        TvSideSheetPanel {
            TvSideSheetTitle("Account")
            TvSideSheetRows {
                TvSideSheetRow(
                    label = "Notifications",
                    supportingText = "Email and push",
                    icon = Icons.Filled.Notifications,
                    onClick = {},
                    opensPage = true,
                )
                TvSideSheetRow(
                    label = "Sign out",
                    icon = Icons.AutoMirrored.Filled.Logout,
                    onClick = {},
                    destructive = true,
                    initiallyFocused = true,
                )
            }
        }
    }
}

/**
 * Rows that open pages: each ends in a chevron, and one that shows its current value puts the value before the chevron. The
 * focused row's value and chevron take the fill's colour. OK on Quality steps its value here, where a real sheet opens a page.
 */
@Composable
fun TvSideSheetRowOpensPageSample() {
    var quality by remember { mutableStateOf(QUALITIES.first()) }
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.CenterEnd) {
        TvSideSheetPanel {
            TvSideSheetTitle("Playback")
            TvSideSheetRows {
                TvSideSheetRow(
                    label = "Quality",
                    icon = Icons.Filled.HighQuality,
                    onClick = { quality = QUALITIES[(QUALITIES.indexOf(quality) + 1) % QUALITIES.size] },
                    opensPage = true,
                    initiallyFocused = true,
                ) { isFocused -> SheetValue(quality, isFocused) }
                TvSideSheetRow(label = "Subtitles", icon = Icons.Filled.ClosedCaption, onClick = {}, opensPage = true) { isFocused ->
                    SheetValue("English", isFocused)
                }
                TvSideSheetRow(label = "Notifications", icon = Icons.Filled.Notifications, onClick = {}, opensPage = true)
            }
        }
    }
}

private val QUALITIES = listOf("Auto", "4K", "1080p", "720p")

/** A sheet row's trailing value: one line, ellipsized, in the supporting colour until the row is focused. */
@Composable
private fun SheetValue(text: String, isFocused: Boolean) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium,
        color = tvFocusContentColor(isFocused = isFocused, resting = MaterialTheme.colorScheme.onSurfaceVariant),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
}

/**
 * A sheet whose rows are the last thing in it. The panel needs no flag: they run to the screen's bottom edge with the bottom
 * overscan inside their scroll, so the last row can still scroll clear of the edge.
 */
@Composable
fun TvSideSheetToBottomEdgeSample() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.CenterEnd) {
        TvSideSheetPanel {
            TvSideSheetTitle("Maintenance")
            TvSideSheetRows {
                BottomEdgeJobs.forEachIndexed { index, job ->
                    TvSideSheetRow(label = job, supportingText = "Last run an hour ago", onClick = {}, initiallyFocused = index == 0)
                }
            }
        }
    }
}

/** A long language picker at rest: the list runs to the screen's bottom edge, so the cut row reads as "there is more". */
@Composable
fun TvSideSheetLongListSample() {
    LongListSheet(scrollState = rememberScrollState())
}

/** The same picker scrolled to its end: the last row rests clear of the bottom overscan, with the list still running to the edge. */
@Composable
fun TvSideSheetLongListEndSample() {
    // A start past the end is held to the end once the list is measured.
    LongListSheet(scrollState = rememberScrollState(initial = Int.MAX_VALUE))
}

@Composable
private fun LongListSheet(scrollState: ScrollState) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.CenterEnd) {
        TvSideSheetPanel {
            TvSideSheetTitle("Language")
            TvSideSheetRows(scrollState = scrollState) {
                Languages.forEachIndexed { index, language ->
                    TvSideSheetRow(label = language, onClick = {}, selected = index == 0, initiallyFocused = index == 0)
                }
            }
        }
    }
}

private val Languages =
    listOf(
        "English",
        "Arabic",
        "Chinese",
        "Czech",
        "Danish",
        "Dutch",
        "Finnish",
        "French",
        "German",
        "Greek",
        "Hebrew",
        "Hindi",
        "Hungarian",
        "Italian",
        "Japanese",
        "Korean",
        "Norwegian",
        "Polish",
        "Portuguese",
        "Spanish",
    )

private val BottomEdgeJobs =
    listOf("Scan the library", "Refresh the cache", "Sync watchlists", "Check availability", "Clean up downloads", "Rebuild posters")

/**
 * A sheet's switches, as rows that toggle: the focused one is on and inverts against the row's fill, and the resting rows
 * show on and off.
 */
@Composable
fun TvSwitchSample() {
    SwitchSheet(firstOn = true)
}

/** The same sheet with its focused switch off: an outline and a thumb at the start, on the row's fill. */
@Composable
fun TvSwitchOffSample() {
    SwitchSheet(firstOn = false)
}

/** A switch in a row that cannot be used yet: the row and its switch dim together, whether the switch is on or off. */
@Composable
fun TvSwitchDisabledSample() {
    var signedIn by remember { mutableStateOf(false) }
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.CenterEnd) {
        TvSideSheetPanel {
            TvSideSheetTitle("This app")
            TvSideSheetRows {
                TvSideSheetRow(
                    label = "Notify me",
                    onClick = { signedIn = !signedIn },
                    initiallyFocused = true,
                    role = Role.Switch,
                ) { isFocused ->
                    TvSwitch(checked = signedIn, isFocused = isFocused)
                }
                TvSideSheetRow(label = "Sync watchlists", onClick = {}, enabled = false, role = Role.Switch) { isFocused ->
                    TvSwitch(checked = true, isFocused = isFocused, enabled = false)
                }
                TvSideSheetRow(label = "Share my activity", onClick = {}, enabled = false, role = Role.Switch) { isFocused ->
                    TvSwitch(checked = false, isFocused = isFocused, enabled = false)
                }
            }
        }
    }
}

/** A switch in a destructive row, focused: the row fills with the error colour and the switch inverts against it. */
@Composable
fun TvSwitchDestructiveSample() {
    var wipe by remember { mutableStateOf(true) }
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.CenterEnd) {
        TvSideSheetPanel {
            TvSideSheetTitle("This app")
            TvSideSheetRows {
                TvSideSheetRow(
                    label = "Clear data on sign out",
                    onClick = { wipe = !wipe },
                    destructive = true,
                    initiallyFocused = true,
                    role = Role.Switch,
                ) { isFocused ->
                    TvSwitch(checked = wipe, isFocused = isFocused, destructive = true)
                }
                TvSideSheetRow(label = "Reset on update", onClick = {}, destructive = true, role = Role.Switch) { isFocused ->
                    TvSwitch(checked = false, isFocused = isFocused, destructive = true)
                }
            }
        }
    }
}

/**
 * A checked switch in a destructive row, focused and unfocused: the focused row fills with the error colour and its switch
 * inverts, and the unfocused one keeps the error colour for its track, so the row is destructive from label to switch.
 */
@Composable
fun TvSwitchDestructiveCheckedSample() {
    var wipe by remember { mutableStateOf(true) }
    var reset by remember { mutableStateOf(true) }
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.CenterEnd) {
        TvSideSheetPanel {
            TvSideSheetTitle("This app")
            TvSideSheetRows {
                TvSideSheetRow(
                    label = "Clear data on sign out",
                    onClick = { wipe = !wipe },
                    destructive = true,
                    initiallyFocused = true,
                    role = Role.Switch,
                ) { isFocused ->
                    TvSwitch(checked = wipe, isFocused = isFocused, destructive = true)
                }
                TvSideSheetRow(
                    label = "Reset on update",
                    onClick = { reset = !reset },
                    destructive = true,
                    role = Role.Switch,
                ) { isFocused ->
                    TvSwitch(checked = reset, isFocused = isFocused, destructive = true)
                }
            }
        }
    }
}

@Composable
private fun SwitchSheet(firstOn: Boolean) {
    var notify by remember { mutableStateOf(firstOn) }
    var autoplay by remember { mutableStateOf(true) }
    var subtitles by remember { mutableStateOf(false) }
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.CenterEnd) {
        TvSideSheetPanel {
            TvSideSheetTitle("This app")
            TvSideSheetRows {
                TvSideSheetRow(
                    label = "Notify me",
                    onClick = { notify = !notify },
                    initiallyFocused = true,
                    role = Role.Switch,
                ) { isFocused ->
                    TvSwitch(checked = notify, isFocused = isFocused)
                }
                TvSideSheetRow(label = "Autoplay trailers", onClick = { autoplay = !autoplay }, role = Role.Switch) { isFocused ->
                    TvSwitch(checked = autoplay, isFocused = isFocused)
                }
                TvSideSheetRow(label = "Show subtitles", onClick = { subtitles = !subtitles }, role = Role.Switch) { isFocused ->
                    TvSwitch(checked = subtitles, isFocused = isFocused)
                }
            }
        }
    }
}

/** Facts as tiles in a sheet: the focused one shows the ring a focused button does, with no fill; the one below rests. */
@Composable
fun TvInfoCardSample() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.CenterEnd) {
        TvSideSheetPanel {
            TvSideSheetTitle("Settings")
            TvInfoCard(
                title = "Media server · 2.7.3",
                lines = listOf("http://media.local:5055", "Connected", "Signed in as Ana"),
                icon = Icons.Filled.Dns,
                initiallyFocused = true,
            )
            TvInfoCard(title = "Services", lines = listOf("Main · Default", "Main · 4K"), icon = Icons.Filled.Info)
        }
    }
}

/** A card led by a mark of its own, in place of the tinted icon: an app's logo, drawn on the plate a row's icon sits on. */
@Composable
fun TvInfoCardLeadingSample() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.CenterEnd) {
        TvSideSheetPanel {
            TvSideSheetTitle("Streamer")
            TvInfoCard(
                title = "Streamer",
                lines = listOf("Ready to play"),
                leading = {
                    Image(
                        painter = rememberVectorPainter(Icons.Filled.Dns),
                        contentDescription = null,
                        colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.onSurface),
                        modifier = Modifier.size(dimensionResource(TvR.dimen.tv_row_icon_plate)),
                    )
                },
                initiallyFocused = true,
            )
        }
    }
}
