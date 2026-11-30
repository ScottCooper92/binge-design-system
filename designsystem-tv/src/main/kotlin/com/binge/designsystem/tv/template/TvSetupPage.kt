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
import com.binge.designsystem.tv.component.TvMethodList
import com.binge.designsystem.tv.focus.TvStableFocusScroll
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
 * [footer] sits at the bottom of the left side, for text actions that leave the step: change server, sign out. The
 * left side scrolls if a large font makes it overflow, so a method is never starved to a sliver.
 *
 * [content] is drawn inside the card, on the surface colour: a QR code with steps, a form, a code to type elsewhere.
 * The card is centred in its pane and scrolls when its content is taller.
 *
 * Focus is the caller's to wire, as on [TvTwoPanePage]: pass [entry] to the method list's `entryFocusRequester` so focus
 * enters on the selected method. Right from a method moves into the card, and left from the card comes back to the
 * selected method, because the method list routes entry to it. See [TvBoard] for [hosting], [arrivalEnabled] and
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
    footer: (@Composable RowScope.() -> Unit)? = null,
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
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = dimensionResource(DesR.dimen.padding_s)),
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(DesR.dimen.padding_m)),
                verticalAlignment = Alignment.CenterVertically,
                content = it,
            )
        }
    }
}

@Composable
private fun SetupHeadline(
    text: String,
    style: TextStyle,
    modifier: Modifier = Modifier,
) {
    Text(
        text = text,
        style = style,
        color = MaterialTheme.colorScheme.onSurface,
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
            SetupHeadline(headline, MaterialTheme.typography.headlineMedium)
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
 * The card on the right, centred in its pane. Its column scrolls rather than fits, so a tall form is never squeezed;
 * a short one sits in the middle of the pane.
 */
@Composable
private fun SetupCard(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        TvStableFocusScroll {
            Column(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .clip(BingeTvCorners.Small)
                        .background(MaterialTheme.colorScheme.surface)
                        .verticalScroll(rememberScrollState())
                        .padding(dimensionResource(TvR.dimen.tv_setup_card_padding)),
                verticalArrangement = Arrangement.spacedBy(dimensionResource(DesR.dimen.padding_l)),
                content = content,
            )
        }
    }
}
