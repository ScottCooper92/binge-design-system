# The TV foundation

Two decisions run through every component in `designsystem-tv`, and most of the module's less
obvious behaviour follows from one of them. The KDoc points here rather than restating them at
each call site.

Binge follows the same two rules and keeps its own record of how they were arrived at, alongside
the app-level consequences. This document is the part a companion author needs, in this module's
own terms.

## Focus is a parameter, not a runtime state

A component that only draws takes `isFocused: Boolean` and styles itself from it, and does not read real focus.
A component that owns the control (a button, an option row, a stepper, a text field) keeps its own focus flag, fed by
`tvClickable`'s real focus event, and takes `initiallyFocused` to seed that flag. `initiallyFocused` exists so a frame can
show the focused look; an app does not pass it. The tv-material `ListItem` rows read real focus colours.

That is an API decision, and it is about coverage. A preview renders one frame. A baseline that
depended on a real `FocusRequester` having fired by the time that frame was captured would be
flaky, where a parameter is deterministic. So a focused appearance is testable by passing `true`.

Acquiring focus is the caller's half. `Modifier.tvFocusTarget` for a plain element, or `tvClickable`
for one that also takes OK, wires the real focus event and hoists the flag into the caller's own state.
`tvClickable` is its own `onFocusChanged` plus `clickable`, so it is never combined with `tvFocusTarget`.

### The standing focus rule

Focus is placed by one request, made when the target is attached, or by a declared landing (`onEnter`). There are no
delay-then-request timers and no per-frame offer loops: a request that has to wait for a node waits for the node to report
it is placed, not for a clock. The one wall-clock window is `TvSwapFocus`'s three seconds, which only bounds how long an
armed swap waits for its replacement control to attach. A new unit does not add another.

The same trade shows up again in `TvLayoutAnchors`: a small, named affordance in production, so an
invariant is checkable rather than reviewable.

## A destination must never request focus. An overlay must.

A screen that appears while the user is somewhere else must not take focus, because taking focus
*moves* them. Declare where focus should land instead — `focusProperties { onEnter = … }` on a
`focusGroup()` — so the redirect happens only when focus genuinely arrives. That is what the
`tv*FocusGroup` units here are for, and why a component in this module never fires a requester it
was handed, with one exception: a component that collapses to a message and a button
(`TvGridCollapsedMessage`, the error state of `TvFilterResults`, `TvSideSheetStack` and `TvSideSheetConfirm`) is the only focusable
content its destination has, so it takes focus there, once, with `TvOverlayArrivalFocusEffect`. Moving focus to the button of a
failure or empty state is the rule for those states, not a destination asking for focus.

A lazy row, column or grid is already its own focus group, so it takes `tvLazyFocusGroup` — the restorer alone,
with an optional fallback for the first entry — rather than `tvFocusGroup`. `TvListPane` is the case: its first
entry lands on the first value below the pinned controls, and re-entry resumes on the option last focused.

A user-invoked overlay — a dialog, a filter panel, a setup step — is the opposite case, and
**should** pull focus: the user's own press is what put it on screen, and focus arriving is
precisely what they asked for. `TvOverlayArrivalFocusEffect` is that, packaged.

The shell is the third case. Something must hold focus on a D-pad surface at startup and nothing
else can yet, so the shell arms a `TvShellArrival` on a cold start, a tab switch or a change of content depth. The first
`tvShellArrivalTarget` the destination places after that claims it and makes one request, whenever its data lands, so focus
begins on the destination's first item until the user navigates to the bar. A destination with nothing to focus (an empty
plate) calls `TvShellArrivalNone` to settle it. A direction key or Back clears a pending arrival. The destination marks its
target; the shell's claim is what requests.

## Move focus a frame after the thing holding it goes

When focus must move *because* something is being removed, wait a frame before requesting it.
Never request in the handler that triggers the removal: the outgoing node stays composed, and
stays focused, until it is disposed, and Compose's own focus recovery for it then runs over the
top of the request.

This fails silently, which is what makes the class expensive — the fix looks applied, and the
symptom is focus landing somewhere odd. `TvArrivalFocusEffect` is the arrival half: one request, made
once the surface's target has reported it is attached, while the outgoing screen may still hold focus.
Claiming early means the outgoing nodes are already unfocused when they dispose, so Compose's recovery
never runs. It does not wait or retry, so the target must be attached from the first frame (a plate
that becomes the real control in place), and it makes the request once per arrival: a surface that
arrives again without leaving the composition passes a new `arrivalKey`.

A user's own direction press since the arrival composed cancels the request, so it never pulls focus
back from the bar. That guard is opt-in. `TvUserMoves` is a counter: `note()` records one direction press,
and `TvArrivalFocusEffect` reads the count when the arrival composes and again just before it would claim.
If the count moved, or the arrival already holds focus, it makes no request. The design system calls
`note()` only in `TvUserMovesHost` and in `TvTopBarScaffold`'s `ShellUserChoices.noteChoice`, which records a choice the user
made in the bar. `LocalTvUserMoves` has no provider by default, so without a host nothing is noted and the
arrival always claims, even if the user has already moved on.

A host switches the guard on by wrapping its shell root in `TvUserMovesHost`. It provides one `TvUserMoves` for its lifetime
and notes each direction press on its way down, without consuming it:

```kotlin
TvUserMovesHost { /* the shell */ }
```

A host that already owns the key handler that sees every press can do it by hand instead: provide one `TvUserMoves` through
`LocalTvUserMoves` and call `moves.note()` on each direction `KeyDown`, without consuming the key.

`TvOverlayArrivalFocusEffect` is the same single request for an overlay or a plate: it makes one request when it
composes, so its target must be attached from the first frame. Focus returns after an overlay goes through
`rememberTvOverlayCloser`, which makes one request in the frame an overlay that reports its disposal is gone. There is
no retry helper. Where a wait has to be bounded and the thing waited on can stop drawing, bound it in wall-clock time: `withFrameNanos`
resumes only on frames the app actually draws, so a frame budget against a static screen never expires. The shell's
startup hand-off is not a wait at all: it is the `TvShellArrival` claim above.

Three more units carry focus across a change that removes the node holding it, each with a held node that is never removed
and a hand-on once the incoming target reports it is placed: `TvRetryHandoff` (a retry that removes the plate), `TvPaneSwap`
(the filter pane swapping between its category list and a category's values) and `TvSwapFocus` (a press that swaps the
focused subtree). `TvFocusSink` is the inert target for a pane with nothing focusable yet, kept mounted while it holds focus. Under a top bar there is no such pane to hold focus for: an action-less `TvMessagePage` draws no sink there, so a closing top layer, a tab switch, a request for the page's content and Down from the bar all leave focus on the bar tab. Overlay and pre-shell pages and a loading page keep their sink, and a page with an action has its action.
`TvRowEntry` is the remembered-entry-cell contract for rows and grids: return to the cell that last held focus, open a fresh
one on its first. `tvExitFocusGroup` traps focus inside a surface (a sheet, a dialog) until it is disposed.
`TvPageHosting` says whether a page is an overlay or a shell destination, which decides who places its first focus.

A `TvSideSheetStack` claims early in the same way when it changes pages. The panel carries a zero-size anchor beside its rows that holds focus while
one page's rows replace another's, so none of the old rows is focused as it disposes and Compose has nothing to reassign. The
page's target row (its arrival row, or the row that opened the page Back returns from) then takes focus once, the first time it
is placed, and a target that refuses focus passes it to the arrival row and then the first row. The JVM cannot show the
reassignment, so the page-change test checks that focus never rests on another row, and the frame-level result is a device
check. The anchor sits beside the rows and not around them: a focus target that encloses the focused row makes Compose
consume Back before the activity sees it, and one press then no longer goes back.

## The accent model: the accent is focus, a tick is selection

The reference is Google TV's own rail. There, focus is a solid white fill — white surface, black
icon and label — and that fill is the only thing telling you where you are. This model replaces
the white with the theme's `primary`.

> Focus is a **solid `primary` fill**, with `onPrimary` for the content, wherever a fill works.
> Where a fill would cover the content it sits on — a poster, a provider logo — focus is a
> **border** in the same colour instead. Focus is colour, never the geometry of the content.
> Selection is a **tick drawn inside the item**, never a container treatment.

Three rules follow, and they are the whole model.

1. **The fill is the focus channel; the hue stays the role.** A focused destructive outline control fills
   with the error colour, not the accent, so it stays dangerous exactly when the user is about to
   press it. Everything else fills with the accent. `TvButtonStyle.DestructiveOutline` is this rule.
   Destructive actions go last in an action row. A reversible one (block) takes `DestructiveOutline`; an
   irreversible one (remove, delete) takes `Destructive`.
2. **No control carries the accent at rest, and emphasis is shape rather than colour.** A primary
   control rests as a filled neutral; everything else rests as an outline, except the red styles and the text styles. `Destructive`
   rests as a solid error fill and shows focus with a light border, since its fill already is the colour focus would
   bring; `DestructiveOutline` rests as a red outline. `Text` and `TextDestructive` are for a dialog's answers,
   where the panel is the shape: they rest as a bare label with no edge, and `TextDestructive` keeps its red label. A screen still reads as
   one prominent action among quieter ones, in greys, and the accent appears only under the user's
   focus. Giving an accent back to a resting state re-opens the collision the rule exists to
   prevent: while the accent means both "primary" and "focused", an unfocused primary button looks
   focused.
   **A disabled control shows focus as an edge, not a fill.** It stays focusable, in the focus order, so ↓ isn't a dead end, but a fill
   would promise a press that does nothing. So a focused disabled control draws an opaque edge, for every
   style including `Text` and `TextDestructive`: `border` with its alpha raised to 1 for the neutral styles (`border` itself is translucent, fainter than the dimmed resting edge), `error` for the red ones, so it still
   reads as destructive. The container stays transparent and the label stays dimmed. A disabled control is dimmed, never hidden and never
   left always enabled.
3. **Selected and focused are independent, and both can be true.** A chosen tile keeps its tick
   whether or not focus is on it, so a grid never loses which tiles are picked while the user moves
   through it. The tick is also legible where colour alone is not — a mis-calibrated panel, or a
   viewer who cannot separate the accent hue from grey.

### Content does not scale

A growing element pushes its focus outline into its neighbour, and on a row of wide cards a few
percent is enough to overlap them. Dropping the scale means focus needs only the outline's own
width and gap. Two things move for a reason that is not focus on a card: the top bar's tabs rest at 0.8 and reach full size
(`TvTabTopBar`), and `TvIconButton` grows a label beside its icon on focus, where its neighbours make room. That is why `tvFocusIndicator` draws *outside* the element's bounds, why overscan
margins are measured to the outline rather than the element, and why a lazy container has to carry
`contentPadding` for it or clip it off the first and last cell of every row.

### Current-but-unfocused is a tint, not a second fill

The navigation rail this module used to carry selected on focus, so it already distinguished two states: an accent
fill while it held focus and was expanded, and an accent *tint* on no fill when focus was out in the content and it
was collapsed. That is current-but-unfocused, expressed as fill-versus-tint rather than as two fills. A dim fill
there would have been a third mark for a state the rail already marked. The rule outlived the rail: a surface that
shows a current item without focus uses a tint.

### TV styles: what colour focus is

The model above is written for the accent, and `TvStyle.Accent` is that, and the default. `TvStyle.Monochrome` is
Google TV's own look: focus fills white (`onSurface`) with dark content (`surface`), the focus ring is white, a
switch is black and white, and a sheet's panel is `surfaceVariant`. The rules do not change, only the colour that
means focus.

A component reads focus, switch and panel colours from the style's roles (`MaterialTheme.tvStyle`), never from
`primary`. A few components still read `onSurface` and `surface` directly, which is right under the monochrome style and not
under the accent one; they move to the style roles as they are touched. The accent keeps every job that is not focus, in both styles: a rating, a selection tick, a count badge,
the rail's current destination, the current row of a two-pane list. In the monochrome style that splits the two
meanings cleanly. White is where you are, and the accent is what is chosen.

Destructive focus is the error colour in both styles. A dangerous action stays red under focus whichever colour
focus otherwise is.

Set the style once, on the outermost `BingeTvTheme`. A nested `BingeTvTheme` with no `style` keeps the one around
it, so a screen that wraps itself in the theme again still draws in the app's style. Do not fake a style by copying
the colour scheme with a different `primary`: that also moves the accent, which is the collision the styles exist to
avoid.

## A refused save-as-made write is reported in place

A TV page that saves each change as it is made has no Save button, no snackbar and no timed message. When the server
*refuses* a write (a failure that would only be refused again, so there is nothing to retry), the page puts the saved
value back and sets `SaveStatus.Refused(reason)`. `TvSaveStatus` draws it as an error-tone line with the reason and no
Retry. The page owns the words.

The line stays until the row is next changed or the page is left. There is no timer, because a timed message would
expire unread on a screen nobody is holding. This applies to every TV save-as-made row. A transient failure, which keeps
the change and can be sent again, is `SaveStatus.Failed` with Retry instead.

## Two in-place poster grids, on purpose

`designsystem-tv` has two grids that draw plates while they load and keep focus on the node an item arrives in. They are separate because they own different things.

| | `TvPosterGrid` (`component/`) | `TvImmersiveGridInPlace` (`template/`, inside `TvImmersiveGrid`) |
| --- | --- | --- |
| Use it for | A bare grid of posters on a page of its own, such as Search or Discover | The grid under the immersive hub, where the page and the grid act together |
| Scroll and focus state | The grid owns its own saved scroll state and draws its own focus ring | The parent `TvImmersiveGrid` owns the scroll, the ring, the entry cell and the memory of where focus was |
| The cell | The grid draws the poster and its fallback title | The caller draws the cell, plate or item, from a slot |
| Keyed cells | A keyed mode, for a screen whose results re-order | Always positional |

They are not merged: a template cell is the caller's own card, so a template built on `TvPosterGrid` would lose that slot, and the two differ in their gaps and in how they route entry. What they do share is one rule, in `TvPlateGrid.kt`: three rows of plates fill a loading grid, and the grid composes at least enough cells to reach the focused one, so focus stays on its node when the results end before it. Change that rule there and both grids follow.

Two other loading grids draw two rows of plates, not three: `TvCardGrid`'s skeleton and `TvImmersiveGrid`'s loading cells in
`TvSkeletonPages.kt`. They are placeholders that cannot know how many results are coming, and neither holds focus on a plate.
