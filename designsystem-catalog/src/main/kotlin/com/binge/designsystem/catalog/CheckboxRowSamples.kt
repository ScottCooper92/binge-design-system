package com.binge.designsystem.catalog

import androidx.compose.foundation.layout.Column
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.state.ToggleableState
import com.binge.designsystem.R
import com.binge.designsystem.component.BingeInitialsAvatar
import com.binge.designsystem.component.CheckboxRow
import com.binge.designsystem.component.TriStateCheckboxRow
import com.binge.designsystem.preview.ScreenshotTheme

/**
 * Public sample for [CheckboxRow] — a single row, unchecked, no supporting line. See the convention KDoc
 * on [MediaCardRatedSample].
 */
@Frame("row")
@Composable
fun CheckboxRowSample() {
    var checked by remember { mutableStateOf(false) }
    ScreenshotTheme {
        CheckboxRow(label = "Season 1", checked = checked, onCheckedChange = { checked = it }, icon = Icons.Filled.Tv)
    }
}

/**
 * A checklist long enough to show why [CheckboxRow] exists at all: dividers between rows, a
 * supporting line on one, and a checked-but-disabled row with a trailing status — the "already have this
 * one" case a season picker or a candidate list both need.
 */
@Frame("list")
@Composable
fun CheckboxRowListSample() {
    // Season 4 is disabled, so it keeps its seeded tick whatever is tapped.
    val checked = remember { mutableStateListOf(false, true, false, true, false) }
    ScreenshotTheme {
        Column {
            val labels = listOf("Season 1", "Season 2", "Season 3", "Season 4", "Season 5")
            labels.forEachIndexed { index, label ->
                when (index) {
                    1 ->
                        CheckboxRow(
                            label = label,
                            supportingText = "10 episodes",
                            icon = Icons.Filled.Tv,
                            checked = checked[index],
                            onCheckedChange = { checked[index] = it },
                            showDivider = index < labels.lastIndex,
                        )
                    3 ->
                        CheckboxRow(
                            label = label,
                            checked = true,
                            enabled = false,
                            icon = Icons.Filled.Tv,
                            onCheckedChange = {},
                            showDivider = index < labels.lastIndex,
                            trailingContent = {
                                Text(
                                    text = "Available",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            },
                        )
                    else ->
                        CheckboxRow(
                            label = label,
                            checked = checked[index],
                            onCheckedChange = { checked[index] = it },
                            showDivider = index < labels.lastIndex,
                            icon = Icons.Filled.Tv,
                        )
                }
            }
        }
    }
}

/** A label long enough to reach the trailing slot: the text stops the trailing gap short of it. */
@Frame("longLabel")
@Composable
fun CheckboxRowLongLabelSample() {
    var checked by remember { mutableStateOf(true) }
    ScreenshotTheme {
        CheckboxRow(
            label = "Season 12: the one with the longest title in the list",
            supportingText = "Includes every episode, special and extra released so far, not only the main run",
            checked = checked,
            onCheckedChange = { checked = it },
            icon = Icons.Filled.Tv,
            trailingContent = {
                Text(text = "Available", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
            },
        )
    }
}

/** A row whose second line has to be read in full: [supportingMaxLines] lets it take three lines, ellipsized after that. */
@Frame("supportingLines")
@Composable
fun CheckboxRowSupportingLinesSample() {
    var checked by remember { mutableStateOf(false) }
    ScreenshotTheme {
        CheckboxRow(
            label = "Email a generated password",
            supportingText = "Needs the application URL and email notifications set up on the server, or the new user cannot " +
                "sign in with the password that is sent. Set both under General and Notifications first.",
            supportingMaxLines = 3,
            checked = checked,
            onCheckedChange = { checked = it },
            icon = Icons.Filled.Tv,
        )
    }
}

/** A checklist of people: each row carries the person's avatar between the checkbox and the name. */
@Frame("people")
@Composable
fun CheckboxRowPeopleSample() {
    val people = listOf("Noah Kim" to "noah@example.com", "Sana Ito" to "sana@example.com", "Raj Patel" to "raj@example.com")
    val checked = remember { mutableStateListOf(true, false, true) }
    ScreenshotTheme {
        Column {
            people.forEachIndexed { index, (name, email) ->
                CheckboxRow(
                    label = name,
                    supportingText = email,
                    checked = checked[index],
                    onCheckedChange = { checked[index] = it },
                    showDivider = index < people.lastIndex,
                    leadingContent = {
                        // The label already names the person, so the initials stay out of what a screen reader reads.
                        BingeInitialsAvatar(
                            name = name,
                            size = dimensionResource(R.dimen.item_group_icon_size),
                            modifier = Modifier.clearAndSetSemantics {},
                        )
                    },
                )
            }
        }
    }
}

/**
 * [TriStateCheckboxRow] heading three [CheckboxRow]s: two are ticked, so the group's box shows a dash. Tap the group to tick
 * all (from Off or the dash) or clear all (from On), or tick the seasons one at a time and watch the group follow.
 */
@Frame("triState")
@Composable
fun TriStateCheckboxRowSample() {
    val checked = remember { mutableStateListOf(true, true, false) }
    val state =
        when {
            checked.all { it } -> ToggleableState.On
            checked.none { it } -> ToggleableState.Off
            else -> ToggleableState.Indeterminate
        }
    ScreenshotTheme {
        Column {
            TriStateCheckboxRow(
                label = "All seasons",
                supportingText = "${checked.count { it }} of ${checked.size} picked",
                icon = Icons.Filled.Tv,
                state = state,
                onClick = {
                    val next = state != ToggleableState.On
                    checked.indices.forEach { checked[it] = next }
                },
                showDivider = true,
            )
            checked.indices.forEach { index ->
                CheckboxRow(
                    label = "Season ${index + 1}",
                    checked = checked[index],
                    onCheckedChange = { checked[index] = it },
                )
            }
        }
    }
}
