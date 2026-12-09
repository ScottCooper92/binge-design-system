package com.binge.designsystem.component

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.state.ToggleableState

/** Where a [ListItem] takes the user, and so which trailing glyph promises the right thing. */
enum class ListItemDestination {
    /** Pushes a screen inside the app, or opens a sheet; Back returns here. The chevron. */
    InApp,

    /** Leaves the app — a browser, another app. The row says so before it's tapped, not after. */
    External,

    /**
     * Does something where it is (runs a sync, clears a cache) and stays on this screen. No chevron, since nothing
     * opens. The label takes the colour of a button: the icon's tint where the row has one (red for a delete), else
     * the primary colour. A destructive action still confirms first; the row's look does not replace that.
     */
    Action,
}

/**
 * How a [ListItem] joins the row above it as a child of that row: a line down the parent icon's
 * axis that curves into this row, drawn on the row itself so it spans the row's full height.
 */
enum class ListItemConnector {
    /** The line curves into this row and carries on down to the next sibling. */
    Continue,

    /** The last sibling: the line stops at the curve, an L rather than a T. */
    End,
}

/** One row of a [ItemGroup]: an icon in a tinted box, a label with an optional detail line, and a trailing slot. */
@Immutable
data class ListItem(
    val icon: ImageVector,
    /**
     * Rendered in place of [icon] when set, for a glyph the caller resolves itself — one loaded from
     * another package's resources, say — so the row shows it without this module knowing its source.
     */
    val iconPainter: (@Composable () -> Painter)? = null,
    /** Tint for the icon plate's wash and glyph; `primary` when null. */
    val iconTint: Color? = null,
    val label: String,
    /**
     * The second line, held to [supportingMaxLines] lines with an ellipsis, one by default: what the row does, or a
     * picker's current value.
     */
    val detail: String? = null,
    /** Tint for [detail]; defaults to the muted caption colour. Use the error colour for problems. */
    val detailColor: Color? = null,
    /** A count badge shown before the trailing chevron; omitted when null or not positive. */
    val badgeCount: Int? = null,
    /** With [badgeCount], renders the count as a tonal pill in this colour instead of the default badge. */
    val badgeTint: Color? = null,
    /**
     * An uncounted "needs you" badge ("!") in the badge slot, for something that wants attention but has
     * nothing to count — a lapsed sign-in, say. Takes the slot over [badgeCount] when both are set.
     */
    val badgeAlert: Boolean = false,
    /**
     * Marks the row as the one currently open, for a group used as a navigation list beside a
     * detail pane. It is a wash and a semantics flag, not a substitute for the chevron: the row
     * still opens the same thing when tapped.
     */
    val selected: Boolean = false,
    val clickable: Boolean = true,
    /** Only read when [trailingContent] is null — a caller supplying its own trailing slot owns this too. */
    val destination: ListItemDestination = ListItemDestination.InApp,
    val trailingContent: (@Composable () -> Unit)? = null,
    val onClick: () -> Unit = {},
    val onLongClick: (() -> Unit)? = null,
    /** Rendered in place of the icon box when set, for a leading visual that is not a glyph — an avatar, say. */
    val leadingContent: (@Composable () -> Unit)? = null,
    /**
     * A call this row started is in flight: a small spinner takes the trailing slot, a screen reader hears
     * that it is in progress, and the row stops taking taps. It is not dimmed — it is the row doing the work.
     */
    val loading: Boolean = false,
    /** Joins the row to a parent row above it; the icon box then follows a connector-width inset. */
    val connector: ListItemConnector? = null,
    /** Dimmed and inert when false, for a row that cannot be used because something else is in flight. */
    val enabled: Boolean = true,
    /** What a long-press does, announced by TalkBack ("double tap and hold to …"). Only read with [onLongClick]. */
    val onLongClickLabel: String? = null,
    /**
     * Makes this a switch row: non-null is the switch's on/off state, null (the default) a plain button row.
     * The whole row is then one `Role.Switch` node carrying a [androidx.compose.ui.state.ToggleableState], so a
     * screen reader announces "Label, Switch, On" rather than "Label, Button". A tap calls [onClick], which
     * should flip the state the caller owns. Unless [trailingContent] is set, the row draws the switch itself
     * and no chevron, greyed when the row is not [clickable]. A switch row has no long-press; [onLongClick] is ignored.
     */
    val toggled: Boolean? = null,
    /**
     * Makes this the header of an expandable group: non-null is whether the group is open. Unless [trailingContent]
     * is set, the row draws a chevron pointing the way it will move. A screen reader hears "Expanded" or "Collapsed"
     * and is offered the expand or collapse action, which calls [onClick]. See [BingeExpandableGroup].
     */
    val expanded: Boolean? = null,
    /**
     * A switch row with a third state, for a bulk editor where only some of the items it edits have the setting:
     * [ToggleableState.Indeterminate] draws the switch off with a dash on its thumb and is announced as neither on nor
     * off. Read in place of [toggled] when set; the row is otherwise the same switch row.
     */
    val toggleState: ToggleableState? = null,
    /**
     * How many lines [detail] may take before it ends in an ellipsis. One is right for a value or a few words; raise it
     * for the rare row whose second line has to be read in full, such as a warning's explanation.
     */
    val supportingMaxLines: Int = 1,
    /**
     * The second line is still on its way: a skeleton line holds its place, so the row does not grow when [detail]
     * lands. The row stays tappable; only its summary is pending.
     */
    val detailLoading: Boolean = false,
    /** A line of its own under [detail], never cut short by the label or the detail, but capped at two lines. See [ListItemNote]. */
    val note: ListItemNote? = null,
    /**
     * Makes this a tick row of a multi-select list: non-null is whether the row is chosen. The whole row is one
     * `Role.Checkbox` node carrying that state, so a screen reader announces "Label, Checkbox, Checked". It draws
     * nothing itself, since the caller shows the tick, and unlike [selected] it paints no wash. [toggled] and
     * [toggleState] take precedence, and a checked row has no long-press.
     */
    val checked: Boolean? = null,
    /**
     * A stable name for this row, for a screen that opens on a particular setting: [ProvideRowFocus] scrolls to the row that has
     * it, pulses it and leaves it highlighted. Rows without one are unaffected. Unique within the screen.
     */
    val key: String? = null,
    /**
     * Makes this one choice of a single-select list: the row is one `Role.RadioButton` node carrying [selected], so a screen reader
     * announces "Label, Radio button, Selected". It has no long-press. False, the default, keeps the `Role.Button` click.
     */
    val choice: Boolean = false,
)

/**
 * A fact a row has to show in full, on a line of its own under the detail: a licence, say, which a long label or
 * detail must not crowd out. It leads with an optional [icon], takes up to two lines, and reads in the error colour
 * when it is a [warning].
 */
@Immutable
data class ListItemNote(
    val text: String,
    val icon: ImageVector? = null,
    val warning: Boolean = false,
)

/** The row's switch state, from [ListItem.toggleState] or else [ListItem.toggled]; null for a row with no switch. */
internal val ListItem.switchState: ToggleableState?
    get() = toggleState ?: toggled?.let { ToggleableState(it) }
