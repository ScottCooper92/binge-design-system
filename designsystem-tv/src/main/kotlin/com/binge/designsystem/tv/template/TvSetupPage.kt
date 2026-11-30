package com.binge.designsystem.tv.template

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.tv.material3.Icon
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.binge.designsystem.tv.component.TvButtonShape
import com.binge.designsystem.tv.component.TvFormNote
import com.binge.designsystem.tv.component.TvMethodList
import com.binge.designsystem.tv.focus.TvStableFocusScroll
import com.binge.designsystem.tv.focus.tvEntryFocusGroup
import com.binge.designsystem.tv.theme.BingeTvCorners
import com.binge.designsystem.tv.theme.tvStyle
import com.binge.designsystem.R as DesR
import com.binge.designsystem.tv.R as TvR

/**
 * The server a [TvSetupPage] is about, shown beside its headline: a glyph for the kind of server, and one [detail] line
 * such as its type, version and address. The headline then names the server.
 */
@Immutable
data class TvSetupIdentity(
    val icon: ImageVector,
    val detail: String,
)

/** How a [TvSetupPage]'s eyebrow reads: the accent for a step, or the error tone when something needs putting right. */
enum class TvSetupTone {
    /** A step of setup or sign-in: "Set up · Step 1 of 2". */
    Step,

    /** Something has gone wrong and the page is how to fix it: "Reconnect needed". */
    Attention,
}

/**
 * A TV setup or sign-in page: what the step is and the ways to do it on the left, what the chosen way shows in a card on
 * the right.
 *
 * The left side reads top down: the [eyebrow] in the accent (or the error tone, by [tone]), the [headline], an optional
 * [identity] for the server the page is about, an optional [body] sentence, then [methods], usually a [TvMethodList].
 * [footer] sits at the bottom of the left side, for text actions that leave the step: change server, sign out. Put
 * [TvCompactButton]s in a text style there: the row is pulled out by their inset, so their labels line up with the methods. The
 * left side scrolls if a large font makes it overflow, so a method is never starved to a sliver.
 *
 * The card on the right, on the surface colour, has one fixed size, so it stays put as the methods switch and as its
 * content comes and goes. It has three regions:
 * - [content], the body, from the card's top: the form or the code, with what belongs to them (a checkbox that qualifies
 *   the field above it, a code's status line, a field's hints, a busy state in the form's place).
 * - [actions], directly under the body and end-aligned: the commit and its neighbours, in [TvButtonShape.Rounded] to match
 *   the card, with the primary last so it sits at the end. Attach [actionsEntry] to the primary, so down from the fields
 *   lands on it rather than on whichever button sits nearer the middle of the field above.
 * - [messages], at the card's foot: notes about the attempt, as [TvFormNote]s in their tones (an error, a reset email sent,
 *   a warning). The area always reserves room for two notes of two lines, so a message that comes or goes never moves
 *   the body or the actions. A longer message grows upward into the card's empty space, so give a note that can run long
 *   a generous `maxLines`; text that would reach the actions ellipsizes there.
 *
 * The body and the actions scroll together if a large font makes them taller than the room above the messages.
 *
 * [centered] is for a method whose card shows a code rather than a form (a QR code with its PIN, a code to type in
 * another app): the body is centred across and down the card, so the code sits in its middle. With no [messages] it has
 * the whole card, so a QR code can be as large as the card allows. A form stays top-aligned, as the default.
 *
 * Focus is the caller's to wire, as on [TvTwoPanePage]: pass [entry] to the method list's `entryFocusRequester` so focus
 * enters on the selected method. Attach [cardEntry] to the card's first control, so right from any method enters the card
 * at its top rather than at whichever control sits level with the method. Left from the card comes back to the selected
 * method, because the method list routes entry to it. See [TvBoard] for [hosting], [arrivalEnabled] and
 * [arrivalKey]; change [arrivalKey] when the page moves to its next step.
 *
 * @need lay out a tv setup or sign-in step: methods on the left, the chosen one in a card
 * @group tv
 * @replaces a TvTwoPanePage with a hand-built method switcher and card
 */
@Composable
fun TvSetupPage(
    eyebrow: String,
    headline: String,
    modifier: Modifier = Modifier,
    tone: TvSetupTone = TvSetupTone.Step,
    identity: TvSetupIdentity? = null,
    body: String? = null,
    hosting: TvPageHosting = currentTvPageHosting(),
    entry: FocusRequester? = null,
    arrivalEnabled: Boolean = true,
    arrivalKey: Any? = Unit,
    cardEntry: FocusRequester? = null,
    actionsEntry: FocusRequester? = null,
    footer: (@Composable RowScope.() -> Unit)? = null,
    actions: (@Composable RowScope.() -> Unit)? = null,
    messages: (@Composable ColumnScope.() -> Unit)? = null,
    centered: Boolean = false,
    methods: @Composable ColumnScope.() -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    TvBoard(
        title = null,
        modifier = modifier,
        hosting = hosting,
        entry = entry,
        arrivalEnabled = arrivalEnabled,
        arrivalKey = arrivalKey,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().weight(1f),
            horizontalArrangement = Arrangement.spacedBy(dimensionResource(TvR.dimen.tv_setup_pane_gap)),
        ) {
            SetupSide(
                eyebrow = eyebrow,
                headline = headline,
                tone = tone,
                identity = identity,
                body = body,
                footer = footer,
                methods = methods,
                modifier = Modifier.width(dimensionResource(TvR.dimen.tv_setup_side_width)).fillMaxHeight(),
            )
            SetupCard(
                entry = cardEntry,
                actionsEntry = actionsEntry,
                actions = actions,
                messages = messages,
                centered = centered,
                modifier = Modifier.weight(1f).fillMaxHeight(),
                content = content,
            )
        }
    }
}

/** The left side: the copy and the methods in a column that scrolls, and the footer pinned under it. */
@Composable
private fun SetupSide(
    eyebrow: String,
    headline: String,
    tone: TvSetupTone,
    identity: TvSetupIdentity?,
    body: String?,
    footer: (@Composable RowScope.() -> Unit)?,
    methods: @Composable ColumnScope.() -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        TvStableFocusScroll {
            Column(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        // A method row marks focus with a fill, not a ring or a scale, so the column needs no bleed for one.
                        .verticalScroll(rememberScrollState()),
            ) {
                Text(
                    text = eyebrow,
                    style = MaterialTheme.typography.labelLarge,
                    color =
                        when (tone) {
                            TvSetupTone.Step -> MaterialTheme.tvStyle.rowIcon
                            TvSetupTone.Attention -> MaterialTheme.colorScheme.error
                        },
                )
                Spacer(modifier = Modifier.height(dimensionResource(TvR.dimen.tv_setup_eyebrow_gap)))
                if (identity == null) {
                    SetupHeadline(headline, MaterialTheme.typography.headlineLarge)
                } else {
                    IdentityHeadline(headline = headline, identity = identity)
                }
                body?.let {
                    Spacer(modifier = Modifier.height(dimensionResource(TvR.dimen.tv_setup_body_gap)))
                    Text(
                        text = it,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Spacer(modifier = Modifier.height(dimensionResource(TvR.dimen.tv_setup_methods_gap)))
                methods()
            }
        }
        footer?.let {
            // A compact text button carries its own inset, so the row starts that far out and the label lines up with the methods' edge.
            Row(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(top = dimensionResource(DesR.dimen.padding_s))
                        .offset(x = -dimensionResource(TvR.dimen.tv_compact_button_padding_horizontal)),
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(DesR.dimen.padding_m)),
                verticalAlignment = Alignment.CenterVertically,
                content = it,
            )
        }
    }
}

/** The page's headline. [maxLines] holds a name to one line, ending in an ellipsis rather than breaking a long word. */
@Composable
private fun SetupHeadline(
    text: String,
    style: TextStyle,
    modifier: Modifier = Modifier,
    maxLines: Int = Int.MAX_VALUE,
) {
    Text(
        text = text,
        style = style,
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = maxLines,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier.semantics { heading() },
    )
}

/** The server's plate beside its name, and the [TvSetupIdentity.detail] line under the name. */
@Composable
private fun IdentityHeadline(headline: String, identity: TvSetupIdentity) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(dimensionResource(DesR.dimen.padding_m)),
    ) {
        val accent = MaterialTheme.tvStyle.rowIcon
        Box(
            modifier =
                Modifier
                    .size(dimensionResource(TvR.dimen.tv_setup_identity_plate))
                    .clip(BingeTvCorners.Small)
                    .background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = identity.icon,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(dimensionResource(TvR.dimen.tv_setup_identity_icon)),
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            // A server's name, beside its plate: one line, so a long name ends in an ellipsis rather than breaking a word.
            SetupHeadline(headline, MaterialTheme.typography.headlineMedium, maxLines = 1)
            Text(
                text = identity.detail,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/**
 * The card on the right: one size on every method and every step, centred in its pane, so switching methods never moves
 * it. The body and the actions run from the top and never move for a message. The message area under them takes the rest
 * of the card, at least [TvR.dimen.tv_setup_message_area_height], and stacks its notes from the bottom up, so a long one
 * grows into the empty space and ellipsizes only where it would meet the actions.
 */
@Composable
private fun SetupCard(
    entry: FocusRequester?,
    actionsEntry: FocusRequester?,
    actions: (@Composable RowScope.() -> Unit)?,
    messages: (@Composable ColumnScope.() -> Unit)?,
    centered: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val gap = dimensionResource(DesR.dimen.padding_m)
    val padding = dimensionResource(TvR.dimen.tv_setup_card_padding)
    val cardHeight = dimensionResource(TvR.dimen.tv_setup_card_height)
    val messageArea = dimensionResource(TvR.dimen.tv_setup_message_area_height)
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .height(cardHeight)
                    .clip(BingeTvCorners.Small)
                    .background(MaterialTheme.colorScheme.surface)
                    .then(entry?.let { Modifier.tvEntryFocusGroup(it) } ?: Modifier)
                    .padding(padding),
            verticalArrangement = Arrangement.spacedBy(gap),
        ) {
            // The message area's room is held back, so the body and actions scroll before they crowd it. A centred body with no
            // messages takes the whole card.
            val inner = cardHeight - padding * 2
            val bodyRoom = if (centered && messages == null) inner else inner - messageArea - gap
            TvStableFocusScroll {
                Column(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .heightIn(max = bodyRoom)
                            .verticalScroll(rememberScrollState()),
                ) {
                    Column(
                        // A centred body is at least the room it has, so the arrangement can centre it inside a scroll.
                        modifier = Modifier.fillMaxWidth().then(if (centered) Modifier.heightIn(min = bodyRoom) else Modifier),
                        verticalArrangement = Arrangement.spacedBy(gap, if (centered) Alignment.CenterVertically else Alignment.Top),
                        horizontalAlignment = if (centered) Alignment.CenterHorizontally else Alignment.Start,
                    ) {
                        content()
                        actions?.let {
                            Row(
                                // End-aligned under a form, so the commit sits where the eye ends; centred under a centred body.
                                modifier =
                                    Modifier
                                        .fillMaxWidth()
                                        .then(actionsEntry?.let { entry -> Modifier.tvEntryFocusGroup(entry) } ?: Modifier),
                                horizontalArrangement =
                                    Arrangement.spacedBy(
                                        dimensionResource(DesR.dimen.padding_sm),
                                        if (centered) Alignment.CenterHorizontally else Alignment.End,
                                    ),
                                verticalAlignment = Alignment.CenterVertically,
                                content = it,
                            )
                        }
                    }
                }
            }
            if (!centered || messages != null) {
                Column(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    verticalArrangement = Arrangement.spacedBy(dimensionResource(DesR.dimen.padding_s), Alignment.Bottom),
                ) {
                    messages?.invoke(this)
                }
            }
        }
    }
}
