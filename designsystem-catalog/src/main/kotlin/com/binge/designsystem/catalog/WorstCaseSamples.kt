@file:ScreenshotOnly

package com.binge.designsystem.catalog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Policy
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.text.style.TextOverflow
import com.binge.designsystem.R
import com.binge.designsystem.component.BingeChoice
import com.binge.designsystem.component.BingeChoiceList
import com.binge.designsystem.component.BingeChoiceSheetContent
import com.binge.designsystem.component.BingeConfirmDialogContent
import com.binge.designsystem.component.BingeInitialsAvatar
import com.binge.designsystem.component.BingeMessageDialogContent
import com.binge.designsystem.component.BingeSnackbar
import com.binge.designsystem.component.BingeTag
import com.binge.designsystem.component.CheckboxRow
import com.binge.designsystem.component.ItemGroup
import com.binge.designsystem.component.ListItem
import com.binge.designsystem.component.ListItemDestination
import com.binge.designsystem.component.ListRow
import com.binge.designsystem.component.ListRowHeader
import com.binge.designsystem.component.ListRowPoster
import com.binge.designsystem.component.MediaCard
import com.binge.designsystem.component.MediaCardAction
import com.binge.designsystem.component.MediaCardStatus
import com.binge.designsystem.component.MediaTypeTag
import com.binge.designsystem.component.MediaTypeTagType
import com.binge.designsystem.component.PersonCard
import com.binge.designsystem.component.WrappingRow
import com.binge.designsystem.preview.ScreenshotTheme
import com.binge.designsystem.template.FormAction
import com.binge.designsystem.template.FormFooter
import com.binge.designsystem.theme.BingeSentiment

/*
 * The shared rows at their worst: every optional line filled, long text, nothing short. They are the fixtures for the
 * no-clipping test, which renders each at font scales 1.3 and 2.0 and fails if any text is cut off by its parent, and
 * for the frames that show the same at a glance. A row that is fine on a short title and a small font is the usual
 * way a clip ships, so these are the rows a new component is measured against.
 */

private const val LONG_TITLE = "The Lord of the Rings: The Rings of Power, Extended Edition with Every Commentary Track"
private const val LONG_LINE =
    "Needs the application URL and email notifications set up on the server, or the new user cannot sign in with the " +
        "password that is sent. Set both under General and Notifications first."

/** A [ListRow] with a poster, a title that wraps, a header badge, a status line that wraps, a season line, a requester, a trailing action and a footer. */
@Frame("ListRow", matrix = [FrameMatrix.WorstCaseFont])
@Composable
fun ListRowWorstCaseSample() {
    ScreenshotTheme {
        ListRow(
            onClick = {},
            leading = { ListRowPoster(imageUrl = null, contentDescription = null) },
            trailingContent = {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            },
            footer = { LinearProgressIndicator(progress = { 0.6f }, modifier = Modifier.fillMaxWidth()) },
        ) { contentModifier ->
            Column(modifier = contentModifier.padding(top = dimensionResource(R.dimen.detail_meta_spacing))) {
                ListRowHeader(title = LONG_TITLE) { BingeTag(label = "New") }
                Spacer(Modifier.height(dimensionResource(R.dimen.padding_xs)))
                WrappingRow {
                    BingeTag(label = "Partly available")
                    MediaTypeTag(type = MediaTypeTagType.Tv)
                    Text("4K", style = MaterialTheme.typography.labelMedium)
                    Text("2022", style = MaterialTheme.typography.labelMedium)
                }
                Spacer(Modifier.height(dimensionResource(R.dimen.padding_xs)))
                Text(
                    text = "Seasons 1, 2 and 4–6, and every special",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.weight(1f).heightIn(min = dimensionResource(R.dimen.padding_xs)))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    BingeInitialsAvatar(name = "Alexandria Fitzgerald-Montgomery")
                    Spacer(Modifier.width(dimensionResource(R.dimen.padding_xs)))
                    Text(
                        text = "Alexandria Fitzgerald-Montgomery · September 27, 2025",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

/** An [ItemGroup] with a long title and rows that fill the label, the detail, a count, an alert, an external destination and a selected state. */
@Frame("ItemGroup", matrix = [FrameMatrix.WorstCaseFont])
@Composable
fun ItemGroupWorstCaseSample() {
    ScreenshotTheme {
        ItemGroup(
            title = "Notifications and everything that decides who is told, and when",
            rows =
                listOf(
                    ListItem(
                        icon = Icons.Filled.Notifications,
                        label = "Email notifications for every request, issue and comment",
                        detail = LONG_LINE,
                        badgeCount = 128,
                        selected = true,
                        supportingMaxLines = 3,
                    ),
                    ListItem(
                        icon = Icons.Filled.Policy,
                        label = "Privacy policy and the terms of the hosted service",
                        detail = "Opens in your browser",
                        badgeAlert = true,
                        destination = ListItemDestination.External,
                    ),
                ),
        )
    }
}

/**
 * An [ItemGroup] row whose trailing slot is wide: a long name beside a long count and a chevron. The count keeps a few characters at
 * every font scale and the chevron stays; a name too long to leave the slot room is asserted on its own in `ItemGroupTrailingSlotTest`. The trailing
 * slot used to be measured before the label, so at a large font the name got no width and wrapped a character a line.
 */
@Frame("ItemGroupWideTrailing", matrix = [FrameMatrix.WorstCaseFont])
@Composable
fun ItemGroupWideTrailingWorstCaseSample() {
    ScreenshotTheme {
        ItemGroup(
            title = null,
            rows =
                listOf(
                    ListItem(
                        icon = Icons.Filled.Person,
                        label = "Alexandria Montgomery",
                        detail = "alexandria.montgomery · Plex",
                        trailingContent = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_s)),
                            ) {
                                Text(
                                    text = "12,840 requests",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    // Weighted, so the chevron after it is measured first and keeps its width.
                                    modifier = Modifier.weight(1f, fill = false),
                                )
                                Icon(imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
                            }
                        },
                    ),
                ),
        )
    }
}

/**
 * An [ItemGroup] row whose label is one word wider than the row, beside a delete button. The word cannot be kept whole, so it
 * wraps by character, and the button keeps its full size at every font scale. It is not in `WorstCaseFixturesTest`, which
 * forbids a broken word; `ItemGroupLongWordTrailingTest` asserts the button's size.
 */
@Frame("ItemGroupLongWord", matrix = [FrameMatrix.WorstCaseFont])
@Composable
fun ItemGroupLongWordWorstCaseSample() {
    ScreenshotTheme {
        ItemGroup(
            title = null,
            rows =
                listOf(
                    ListItem(
                        icon = Icons.Filled.Person,
                        label = "Pneumonoultramicroscopicsilicovolcanoconiosis",
                        trailingContent = {
                            IconButton(onClick = {}) {
                                Icon(imageVector = Icons.Filled.Delete, contentDescription = null)
                            }
                        },
                    ),
                ),
        )
    }
}

/** A [CheckboxRow] whose label and supporting line run long, with an icon and a trailing status. */
@Frame("CheckboxRow", matrix = [FrameMatrix.WorstCaseFont])
@Composable
fun CheckboxRowWorstCaseSample() {
    ScreenshotTheme {
        CheckboxRow(
            label = "Season 12: the one with the longest title in the whole list of seasons",
            supportingText = LONG_LINE,
            supportingMaxLines = 3,
            checked = true,
            onCheckedChange = {},
            icon = Icons.Filled.Tv,
            trailingContent = {
                Text(
                    "Available",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
            },
        )
    }
}

/** A choice sheet whose choices carry a long label, three lines of support, a mark, an avatar and a trailing count. */
@Frame("BingeChoice", matrix = [FrameMatrix.WorstCaseFont])
@Composable
fun BingeChoiceWorstCaseSample() {
    ScreenshotTheme {
        BingeChoiceSheetContent(
            title = "Choose where the new request is sent",
            subtitle = "Every server this account can reach, with the quality profile each one uses",
            choices =
                BingeChoiceList.Ready(
                    listOf(
                        BingeChoice(
                            value = "a",
                            label = "Living room 4K server with the very longest name anyone has given a server",
                            supportingText = LONG_LINE,
                            supportingMaxLines = 3,
                            mark = "4K",
                            trailingText = "1,284",
                        ),
                        BingeChoice(
                            value = "b",
                            label = "Alexandria Fitzgerald-Montgomery",
                            supportingText = "alexandria.fitzgerald-montgomery@example.com",
                            avatarName = "Alexandria Fitzgerald-Montgomery",
                            trailingText = "12",
                        ),
                    ),
                ),
            selected = "a",
            onSelect = {},
        )
    }
}

/** A [MediaCard] with a long title, a rating, a type badge, a long status, a top-end action and the viewer's own rating. */
@Frame("MediaCard", matrix = [FrameMatrix.WorstCaseFont])
@Composable
fun MediaCardWorstCaseSample() {
    ScreenshotTheme {
        MediaCard(
            posterUrl = null,
            title = LONG_TITLE,
            rating = 7.9f,
            userRating = 9f,
            onClick = {},
            typeBadge = MediaTypeTagType.Tv,
            topEndAction = MediaCardAction(icon = Icons.Filled.Close, contentDescription = "Remove", onClick = {}),
            status = MediaCardStatus(label = "Partly available", sentiment = BingeSentiment.Positive),
            modifier = Modifier.width(dimensionResource(R.dimen.card_width)),
        )
    }
}

/** A [PersonCard] with a long name, a long subtitle and no photo, so the initials stand in, the caption is full and nothing may clip. */
@Frame("PersonCard", matrix = [FrameMatrix.WorstCaseFont, FrameMatrix.Locale])
@Composable
fun PersonCardWorstCaseSample() {
    ScreenshotTheme {
        LooseFrame {
            PersonCard(
                name = "Maria Fernanda de los Angeles Rodriguez Hernandez",
                subtitle = "Supervising sound editor and re-recording mixer",
                photoUrl = null,
                onClick = {},
            )
        }
    }
}

/** A [FormFooter] whose secondary label wraps further than the primary's, so the two buttons are asked for different heights. */
@Frame("FormFooter", matrix = [FrameMatrix.WorstCaseFont])
@Composable
fun FormFooterWorstCaseSample() {
    ScreenshotTheme {
        FormFooter(
            primary = FormAction(label = "Send", onClick = {}),
            secondary = FormAction(label = "Report this on GitHub instead", onClick = {}),
        )
    }
}

/** A confirm dialog with a long title, a long message and long labels on both actions, for the large-font frames. */
@Composable
fun BingeConfirmDialogWorstCaseSample() {
    ScreenshotTheme {
        BingeConfirmDialogContent(
            title = "Remove this request and everything attached to it?",
            message = "Removing it keeps the files on the server and cannot be undone once the server has finished.",
            confirmLabel = "Remove the request",
            dismissLabel = "Keep the request",
            onConfirm = {},
            onDismissRequest = {},
            destructive = true,
        )
    }
}

/** A confirm dialog with short action labels at a large font: the short confirm keeps one line while Cancel leaves room for it. */
@Composable
fun BingeConfirmDialogShortActionsWorstCaseSample() {
    ScreenshotTheme {
        BingeConfirmDialogContent(
            title = "Include copies whatever their licence?",
            message = "These copies may not be licensed for viewing. You can change this back at any time.",
            confirmLabel = "Include them",
            onConfirm = {},
            onDismissRequest = {},
            destructive = true,
        )
    }
}

/** A message dialog with a long title, a long body and a long label on its one button, for the large-font frames. */
@Composable
fun BingeMessageDialogWorstCaseSample() {
    ScreenshotTheme {
        BingeMessageDialogContent(
            title = "The backup could not be made on this server",
            message = "The server may need 5 GiB free where it keeps backups. Free up space there, then try again.",
            confirmLabel = "I understand",
            onDismiss = {},
        )
    }
}

/**
 * The snackbar's own example of a result: one short sentence and its action. It must read in full at 1.3x font, which a
 * frame and a fixture test hold; a longer message belongs in a message dialog.
 */
@Composable
fun BingeSnackbarWorstCaseSample() {
    ScreenshotTheme {
        BingeSnackbar(
            message = "Not changed. Couldn't reach your server.",
            actionLabel = "Retry",
            onActionClick = {},
            showDismissAction = false,
            onDismissRequest = {},
        )
    }
}
