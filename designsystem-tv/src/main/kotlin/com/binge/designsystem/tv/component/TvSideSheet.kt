package com.binge.designsystem.tv.component

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.AlignmentLine
import androidx.compose.ui.layout.Placeable
import androidx.compose.ui.layout.layout
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.binge.designsystem.DISABLED_ALPHA
import com.binge.designsystem.theme.BingeShapes
import com.binge.designsystem.tv.focus.TvOverlayCloser
import com.binge.designsystem.tv.focus.tryRequestFocus
import com.binge.designsystem.tv.focus.tvClickable
import com.binge.designsystem.tv.focus.tvExitFocusGroup
import com.binge.designsystem.tv.focus.tvFocusContentColor
import com.binge.designsystem.tv.focus.tvFocusFill
import com.binge.designsystem.tv.focus.tvStartDirectionKey
import com.binge.designsystem.tv.theme.TV_OVERLAY_SCRIM_ALPHA
import com.binge.designsystem.tv.theme.tvStyle
import com.binge.designsystem.R as DesR
import com.binge.designsystem.tv.R as TvR

/**
 * The stack's end-edge, focus-trapped sheet over a scrim, at [TV_OVERLAY_SCRIM_ALPHA], with the panel's [anchor], which the stack holds
 * focus on while one page replaces another. Back, and the key pointing away from the panel, both call [onDismissRequest]. The key is
 * read as the event bubbles up, so a control inside that uses it itself consumes it first and the sheet stays open.
 */
@Composable
internal fun TvSideSheetHost(
    onDismissRequest: () -> Unit,
    modifier: Modifier,
    toBottomEdge: Boolean,
    closer: TvOverlayCloser?,
    anchor: FocusRequester?,
    paneTitle: String? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val dismissKey = tvStartDirectionKey()
    BackHandler(onBack = onDismissRequest)
    Box(
        modifier =
            modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background.copy(alpha = TV_OVERLAY_SCRIM_ALPHA))
                .onKeyEvent { event ->
                    if (event.type == KeyEventType.KeyDown && event.key == dismissKey) {
                        onDismissRequest()
                        true
                    } else {
                        false
                    }
                },
    ) {
        TvSideSheetPanelHost(
            modifier = Modifier.align(Alignment.CenterEnd),
            toBottomEdge = toBottomEdge,
            closer = closer,
            anchor = anchor,
            paneTitle = paneTitle,
        ) { content() }
    }
}

/**
 * The sheet's visible panel, with no scrim and no focus request of its own, so a frame can render it. On a
 * [TvSideSheetStack] page the stack pulls focus to the page's first row, or to the row [TvSideSheetNav.arriveAt] names. The panel is flush to the screen's end, top and bottom edges, so its content keeps
 * the overscan margin from them. The bottom margin is kept under whatever a page pins under its [TvSideSheetRows], and the rows themselves run to the screen's
 * edge with the bottom overscan inside their scroll, so the last row can still scroll clear of it; a page decides this for itself, with no flag.
 * [toBottomEdge] is rarely needed now: it drops the margin for content that is not rows, so that content runs to the edge too.
 * Given the [closer] that closes it, the panel stops trapping focus as the close starts and traps again once it is disposed.
 *
 * The panel takes no focus itself: the caller must put focus on something in it, or the remote keeps driving what is behind it
 * (an open sheet with nothing to focus yet, a loading page, is the case that bites). A [TvSideSheetStack] does this for its pages.
 *
 * @need draw a side sheet panel without a scrim, for a preview
 * @group tv
 * @replaces a hand-built panel Column on the end edge
 */
@Composable
fun TvSideSheetPanel(
    modifier: Modifier = Modifier,
    toBottomEdge: Boolean = false,
    closer: TvOverlayCloser? = null,
    content: @Composable ColumnScope.() -> Unit,
) = TvSideSheetPanelHost(modifier, toBottomEdge, closer, anchor = null, content = content)

/**
 * [TvSideSheetPanel] with an [anchor]: a zero-size focus target beside the rows, inside the panel's trap, that holds focus
 * while rows are swapped so none of them takes it by chance as the old ones dispose. It sits beside the rows and not around
 * them: a focus target that encloses the focused row makes Compose consume Back before the activity sees it.
 */
@Composable
internal fun TvSideSheetPanelHost(
    modifier: Modifier,
    toBottomEdge: Boolean,
    closer: TvOverlayCloser?,
    anchor: FocusRequester?,
    paneTitle: String? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    if (closer != null) {
        DisposableEffect(closer) {
            closer.overlayShown()
            onDispose { closer.overlayGone() }
        }
    }
    val wash = remember { TvSideSheetWash() }
    // The anchor takes focus when the panel is composed, unless a row has it already, and again each time the panel loses focus
    // while the sheet is held: the focused row left, as a page goes back to loading, and Compose found it a place behind the
    // sheet. It is the one node that always stays. The request is made from a LaunchedEffect, which runs after apply: made as the row is removed, it lands in
    // the middle of Compose's own clean-up of the focus the row held, which throws.
    var panelHasFocus by remember { mutableStateOf(false) }
    var needsFocus by remember { mutableStateOf(true) }
    if (anchor != null) {
        LaunchedEffect(anchor, needsFocus) {
            if (needsFocus) {
                needsFocus = false
                if (!panelHasFocus && closer?.trapping != false) anchor.tryRequestFocus()
            }
        }
    }
    Box(
        modifier =
            modifier
                .fillMaxHeight()
                .width(dimensionResource(TvR.dimen.tv_side_sheet_width))
                .background(MaterialTheme.tvStyle.panel)
                .tvSideSheetWashBehind(wash)
                .then(if (paneTitle != null) Modifier.semantics { this.paneTitle = paneTitle } else Modifier)
                .onFocusChanged {
                    panelHasFocus = it.hasFocus
                    if (!it.hasFocus) needsFocus = true
                }.tvExitFocusGroup { closer?.trapping ?: true },
    ) {
        val bottom = remember { TvSideSheetBottom() }
        val overscan = dimensionResource(TvR.dimen.tv_overscan_vertical)
        val spacing = dimensionResource(DesR.dimen.padding_s)
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(
                        start = dimensionResource(DesR.dimen.padding_l),
                        top = overscan,
                        end = dimensionResource(TvR.dimen.tv_overscan_horizontal),
                    ).keepOverscanUnderPinned(bottom, overscan, spacing, toBottomEdge),
            verticalArrangement = Arrangement.spacedBy(spacing),
        ) {
            CompositionLocalProvider(LocalTvSideSheetBottom provides bottom, LocalTvSideSheetWash provides wash) { content() }
        }
        if (anchor != null) {
            // Focusable, not a bare focus target, so it is a node a screen reader can land on: it reads the page's title.
            Spacer(
                Modifier
                    .layout { _, _ -> layout(0, 0) {} }
                    .semantics { paneTitle?.let { contentDescription = it } }
                    .focusRequester(anchor)
                    .focusable(),
            )
        }
    }
}

/**
 * Decides the panel content's bottom edge. The content is measured as if its [TvSideSheetRows] were last, so they run to the
 * screen's edge with the overscan inside their scroll. If the rows' viewport ends above the content's bottom by more than the
 * gap between children, something pinned sits under them, and the content is measured again with the overscan kept below it.
 * A child under the rows that takes no height leaves only that gap, which the rows then absorb. A page with no rows keeps the
 * margin. [toBottomEdge] skips all of this and lets the content reach the edge.
 *
 * The content is first measured as it was last time. When what it shows has changed, the second measure is the answer, and the
 * lines Compose holds then differ from those the first read, which asks for one more measure that finds the answer unchanged:
 * the loop ends there, inside the one layout pass, so no frame shows a guess.
 */
private fun Modifier.keepOverscanUnderPinned(
    bottom: TvSideSheetBottom,
    overscan: Dp,
    spacing: Dp,
    toBottomEdge: Boolean,
): Modifier =
    layout { measurable, constraints ->
        val available = if (constraints.hasBoundedHeight) constraints.maxHeight else Constraints.Infinity
        val margin = overscan.roundToPx()
        val gap = spacing.roundToPx()
        val open = constraints.copy(minHeight = 0)

        fun measureIn(mode: TvSideSheetBottomMode): Placeable {
            bottom.mode = mode
            bottom.carryOverscan = mode != TvSideSheetBottomMode.Margin
            val maxHeight =
                when (mode) {
                    TvSideSheetBottomMode.Carry -> available
                    TvSideSheetBottomMode.CarryPastGap -> available + gap
                    TvSideSheetBottomMode.Margin -> (available - margin).coerceAtLeast(0)
                }
            return measurable.measure(open.copy(maxHeight = maxHeight))
        }

        var placeable = measureIn(if (toBottomEdge) TvSideSheetBottomMode.Carry else bottom.mode)
        if (!toBottomEdge && available != Constraints.Infinity) {
            val line = placeable[TvSideSheetRowsBottomLine]
            val below = if (line == AlignmentLine.Unspecified) Int.MAX_VALUE else placeable.height - line
            val wanted =
                when {
                    below > gap + 1 -> TvSideSheetBottomMode.Margin
                    below > 0 -> TvSideSheetBottomMode.CarryPastGap
                    else -> TvSideSheetBottomMode.Carry
                }
            if (wanted != bottom.mode) placeable = measureIn(wanted)
        }
        val height = if (available == Constraints.Infinity) placeable.height else minOf(placeable.height, available)
        layout(placeable.width, height) { placeable.place(0, 0) }
    }

/**
 * The sheet's heading: what its rows act on. On a page opened over another in a [TvSideSheetStack] it carries [TvSideSheetBack]
 * above its text, which names the page Back returns to.
 *
 * @need add a heading to a side sheet
 * @group tv
 */
@Composable
fun TvSideSheetTitle(text: String, modifier: Modifier = Modifier) {
    val page = LocalTvSideSheetPage.current
    SideEffect { page?.onTitle(text) }
    Column(modifier = modifier.padding(bottom = dimensionResource(DesR.dimen.padding_xs))) {
        TvSideSheetBack()
        SideSheetTitleText(text, Modifier)
    }
}

@Composable
private fun SideSheetTitleText(text: String, modifier: Modifier) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.onSurface,
        modifier = modifier.semantics { heading() },
    )
}

/** What a page in a [TvSideSheetStack] knows of the stack: the title of the page it was opened from, and where to report its own. */
internal class TvSideSheetPage(
    val parentTitle: String?,
    val onTitle: (String) -> Unit,
)

internal val LocalTvSideSheetPage = staticCompositionLocalOf<TvSideSheetPage?> { null }

/**
 * A line under the title, such as what a confirm step is about to do.
 *
 * @need add a line of explanation under a side sheet title
 * @group tv
 */
@Composable
fun TvSideSheetBody(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier.padding(bottom = dimensionResource(DesR.dimen.padding_xs)),
    )
}

/**
 * One row of a side sheet, pressed with the remote. Focus is the fill. A [destructive] row rests in the error colour, so it reads
 * as one before it is reached, and fills with it when focused, as a destructive button does. [trailing] ends the row, such as a switch or a short
 * value, and is told whether the row is drawn with the focus fill (a focused disabled row has none) so it can match it. It is held to `tv_side_sheet_trailing_max_width`, so
 * at a large font a value cannot take the label's room: give a text value one line and an ellipsis. A row that [opensPage],
 * one that pushes a page on a [TvSideSheetStack], ends in a chevron, after the trailing value and the tick. [role] is what a screen reader calls the row: `Role.Switch` for a row
 * ending in a [TvSwitch], whose on or off state the row then announces with it. A [selected] row carries a tick, for a sheet that is a choice. [enabled] false dims a control that cannot
 * be used yet: it stays in the focus order, shows focus as an opaque edge and ignores a press; a fact the sheet shows is a [TvSideSheetReadout]. [initiallyFocused] draws the focused state, for a frame.
 *
 * The [label] holds to one line with an ellipsis, as every TV row's does, unless the caller raises [labelMaxLines]: for a row whose label is the whole point, such as a service's name, which an ellipsis would hide at a large font scale. The switch, icon and trailing value keep their slot and the label wraps in the space left. [supportingText] is a second line under it, held to one line with an ellipsis: what the row does. [leading] replaces [icon] with a visual of the caller's, such
 * as a poster thumbnail for a sheet about one title; size it with `tv_side_sheet_thumbnail_width` and `_height`.
 * An [icon] sits on its tinted plate, in the error colour for a [destructive] row and dimmed for a disabled one.
 * [reserveSupportingLine] keeps that line's height when [supportingText] is null, so a row with nothing to say there
 * stays as tall as neighbours that have something, such as a count. The label then centres in that height, level with the
 * icon plate, instead of sitting at the top of it.
 *
 * While [saving], a spinner holds the tick's place, in the tick's box, after the trailing value and before the chevron, and
 * the row announces that it is in progress: for a press that applies at once but takes a moment to land. The caller decides
 * what a press does meanwhile.
 *
 * @need add a pressable row to a side sheet
 * @group tv
 * @replaces a hand-built focusable Row of label, value and chevron
 */
@Composable
fun TvSideSheetRow(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    selected: Boolean = false,
    destructive: Boolean = false,
    enabled: Boolean = true,
    initiallyFocused: Boolean = false,
    supportingText: String? = null,
    leading: (@Composable () -> Unit)? = null,
    reserveSupportingLine: Boolean = false,
    labelMaxLines: Int = 1,
    role: Role = Role.Button,
    opensPage: Boolean = false,
    saving: Boolean = false,
    note: TvSideSheetNote? = null,
    trailing: (@Composable (isFocused: Boolean) -> Unit)? = null,
) {
    var focused by remember { mutableStateOf(initiallyFocused) }
    val savingDescription = stringResource(DesR.string.cd_list_item_loading)
    val resting =
        when {
            !enabled -> MaterialTheme.colorScheme.onSurface.copy(alpha = DISABLED_ALPHA)
            destructive -> MaterialTheme.colorScheme.error
            else -> MaterialTheme.colorScheme.onSurface
        }
    val style = MaterialTheme.tvStyle
    val filled = focused && enabled
    val focusedDestructive = filled && destructive
    val content = if (focusedDestructive) style.onDestructiveFocusContainer else tvFocusContentColor(isFocused = filled, resting = resting)
    val supporting =
        if (focusedDestructive) {
            style.onDestructiveFocusContainer
        } else {
            tvFocusContentColor(
                isFocused = filled,
                resting = if (enabled && !destructive) MaterialTheme.colorScheme.onSurfaceVariant else resting,
            )
        }
    // A disabled row stays in the focus order (so ↓ is not a dead end) and shows focus as an opaque edge, not a fill.
    val focusedDisabled = focused && !enabled
    val clickable = Modifier.tvClickable(enabled = enabled, role = role, onFocusChanged = { focused = it }, onClick = onClick)
    TvRowLayout(
        label = label,
        content = content,
        supporting = supporting,
        modifier =
            modifier
                .fillMaxWidth()
                .clip(BingeShapes.TvListItem)
                .tvFocusFill(
                    isFocused = filled,
                    shape = BingeShapes.TvListItem,
                    fillColor = if (destructive) style.destructiveFocusContainer else style.focusContainer,
                ).then(
                    if (focusedDisabled) {
                        Modifier.border(
                            dimensionResource(TvR.dimen.tv_button_border_width),
                            if (destructive) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.border.copy(alpha = 1f),
                            BingeShapes.TvListItem,
                        )
                    } else {
                        Modifier
                    },
                ).then(clickable)
                .then(if (selected) Modifier.semantics { this.selected = true } else Modifier)
                .then(if (saving) Modifier.semantics { stateDescription = savingDescription } else Modifier),
        icon = icon,
        iconTint =
            when {
                !enabled -> resting
                destructive -> MaterialTheme.colorScheme.error
                else -> style.rowIcon
            },
        focusedIconTint = if (destructive) style.onDestructiveFocusContainer else style.onFocusContainer,
        isFocused = filled,
        selected = selected,
        supportingText = supportingText,
        leading = leading,
        labelMaxLines = labelMaxLines,
        reserveSupportingLine = reserveSupportingLine,
        trailing = trailing?.let { slot -> { slot(filled) } },
        chevronTint = if (opensPage) supporting else null,
        saving = saving,
        note = note,
        noteColor = if (note?.warning == true && enabled && !focused) MaterialTheme.colorScheme.error else supporting,
    )
}

/**
 * A fact a [TvSideSheetRow] shows on a line of its own under the second line: a licence, say, which the
 * one-line label must not cut off. It takes one line and ellipsizes, so keep [text] short. It leads with an optional [icon], and rests in the error colour when it is a
 * [warning]; focused, it takes the fill's content colour like the rest of the row.
 */
@Immutable
data class TvSideSheetNote(
    val text: String,
    val icon: ImageVector? = null,
    val warning: Boolean = false,
)

/**
 * A read-out in a side sheet: a fact the sheet shows, such as a server's address or version, rather than a control. It stays out
 * of the focus order, as a disabled [TvSideSheetRow] does, but draws at full contrast, since the value is what the row is for.
 * A screen reader reads the [label] and [supportingText] together, as one item.
 *
 * @need show a fact in a side sheet that is not a control
 * @group tv
 * @replaces a hand-built Row of label and value
 */
@Composable
fun TvSideSheetReadout(
    label: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    supportingText: String? = null,
    leading: (@Composable () -> Unit)? = null,
    reserveSupportingLine: Boolean = false,
) {
    TvRowLayout(
        label = label,
        content = MaterialTheme.colorScheme.onSurface,
        supporting = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier.fillMaxWidth().semantics(mergeDescendants = true) {},
        icon = icon,
        iconTint = MaterialTheme.tvStyle.rowIcon,
        isFocused = false,
        selected = false,
        supportingText = supportingText,
        leading = leading,
        reserveSupportingLine = reserveSupportingLine,
    )
}

/**
 * A sheet's second step, for an action that deletes or blocks: what is about to happen, then the safe answer first and the
 * confirm last. Focus lands on the safe answer, so a stray OK does nothing; [cancelInitiallyFocused] draws that, for a frame.
 * The confirm row rests in the error colour; pass `destructive = false` for a step that asks first but destroys nothing.
 * [dismissLabel] is for a step whose safe answer is not "Cancel" ("Keep", for a request someone might withdraw).
 *
 * On a [TvSideSheetStack] page pass `nav.row("cancel")` as [cancelModifier] and call `nav.arriveAt("cancel")`, so focus lands on the
 * safe answer.
 *
 * @need ask to confirm a destructive action in a side sheet
 * @group tv
 * @replaces a hand-built confirm step with two buttons
 */
@Composable
fun ColumnScope.TvSideSheetConfirm(
    title: String,
    message: String,
    confirmLabel: String,
    onConfirm: () -> Unit,
    onCancel: () -> Unit,
    cancelInitiallyFocused: Boolean = false,
    destructive: Boolean = true,
    cancelModifier: Modifier = Modifier,
    dismissLabel: String = stringResource(DesR.string.action_cancel),
) {
    TvSideSheetTitle(title)
    TvSideSheetBody(message)
    TvSideSheetRows {
        TvSideSheetRow(
            label = dismissLabel,
            onClick = onCancel,
            initiallyFocused = cancelInitiallyFocused,
            modifier = cancelModifier,
        )
        TvSideSheetRow(label = confirmLabel, onClick = onConfirm, destructive = destructive)
    }
}
