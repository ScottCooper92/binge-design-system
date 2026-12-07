package com.binge.designsystem.tv.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.tv.material3.Icon
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.binge.designsystem.tv.theme.tvStyle
import com.binge.designsystem.R as DesR
import com.binge.designsystem.tv.R as TvR

/**
 * The one row layout the TV rows draw ([TvSideSheetRow], [TvSideSheetReadout], [TvOptionRow], [TvCheckboxRow], the list pane's rows and its
 * board action, and the filter pane's rows): what leads, the label and its second line, then the trailing
 * slot, the tick or, while [saving], the spinner in its place, and, given a [chevronTint], the chevron of a row that opens a page.
 */
@Composable
internal fun TvRowLayout(
    label: String,
    content: Color,
    supporting: Color,
    modifier: Modifier,
    icon: ImageVector?,
    iconTint: Color,
    isFocused: Boolean,
    selected: Boolean,
    supportingText: String?,
    leading: (@Composable () -> Unit)?,
    reserveSupportingLine: Boolean,
    labelMaxLines: Int = 1,
    labelStyle: TextStyle = MaterialTheme.typography.titleMedium,
    supportingStyle: TextStyle = MaterialTheme.typography.bodyMedium,
    supportingMaxLines: Int = 1,
    labelModifier: Modifier = Modifier,
    spacing: Dp = dimensionResource(DesR.dimen.padding_m),
    horizontalPadding: Dp = dimensionResource(DesR.dimen.padding_sm),
    trailingMaxWidth: Dp = dimensionResource(TvR.dimen.tv_side_sheet_trailing_max_width),
    trailing: (@Composable () -> Unit)? = null,
    focusedIconTint: Color = MaterialTheme.tvStyle.onFocusContainer,
    chevronTint: Color? = null,
    saving: Boolean = false,
    note: TvSideSheetNote? = null,
    noteColor: Color = supporting,
) {
    Row(
        modifier =
            modifier.padding(
                horizontal = horizontalPadding,
                vertical = dimensionResource(DesR.dimen.padding_s),
            ),
        horizontalArrangement = Arrangement.spacedBy(spacing),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        when {
            leading != null -> leading()
            icon != null ->
                TvRowIcon(
                    icon = icon,
                    tint = iconTint,
                    isFocused = isFocused,
                    focusedTint = focusedIconTint,
                )
        }
        if (supportingText == null && note == null && reserveSupportingLine) {
            // The reserved line is ghost text that only sets the height, so the label centres in the row against the icon plate
            // rather than sitting at the top of the two lines.
            Box(modifier = Modifier.weight(1f)) {
                Column(modifier = Modifier.clearAndSetSemantics {}) {
                    Text(text = "", style = MaterialTheme.typography.titleMedium, maxLines = 1)
                    Text(text = "", style = MaterialTheme.typography.bodyMedium)
                }
                Text(
                    text = label,
                    style = labelStyle,
                    color = content,
                    maxLines = labelMaxLines,
                    overflow = TextOverflow.Ellipsis,
                    modifier = labelModifier.align(Alignment.CenterStart),
                )
            }
        } else {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    style = labelStyle,
                    color = content,
                    maxLines = labelMaxLines,
                    overflow = TextOverflow.Ellipsis,
                    modifier = labelModifier,
                )
                if (supportingText != null) {
                    Text(
                        text = supportingText,
                        style = supportingStyle,
                        color = supporting,
                        maxLines = supportingMaxLines,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                note?.let { RowNote(it, noteColor) }
            }
        }
        if (trailing != null) {
            Box(
                modifier = Modifier.widthIn(max = trailingMaxWidth),
                contentAlignment = Alignment.CenterEnd,
            ) { trailing() }
        }
        when {
            saving ->
                Box(modifier = Modifier.size(dimensionResource(TvR.dimen.tv_selected_tick_size)), contentAlignment = Alignment.Center) {
                    TvSpinner(
                        color = content,
                        diameter = dimensionResource(TvR.dimen.tv_list_pane_row_spinner),
                        stroke = dimensionResource(TvR.dimen.tv_list_pane_row_spinner_stroke),
                    )
                }
            selected -> TvSelectedTick(tint = content)
        }
        if (chevronTint != null) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = chevronTint,
                modifier = Modifier.size(dimensionResource(TvR.dimen.tv_side_sheet_chevron_size)),
            )
        }
    }
}

@Composable
private fun RowNote(note: TvSideSheetNote, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        note.icon?.let {
            Icon(
                imageVector = it,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(dimensionResource(TvR.dimen.tv_side_sheet_note_icon_size)),
            )
            Spacer(Modifier.width(dimensionResource(DesR.dimen.padding_xs)))
        }
        Text(
            text = note.text,
            style = MaterialTheme.typography.bodyMedium,
            color = color,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
