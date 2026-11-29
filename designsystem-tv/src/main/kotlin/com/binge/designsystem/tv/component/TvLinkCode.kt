package com.binge.designsystem.tv.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.binge.designsystem.R as DesR

/**
 * A one-time code the user types on another device, drawn the one way across apps: large and monospace, so every
 * character reads from across a room, under an optional [label] that says where to type it.
 *
 * [codeDescription] is what a screen reader says for [code], for one that reads better as words than as its characters.
 * [TvPairingCard] draws the code too, beside a QR code; this is the code on its own, for a form step.
 *
 * @need show a one-time code to type on another device
 * @group tv
 * @replaces a hand-built Text of a code in a monospace style
 */
@Composable
fun TvLinkCode(
    code: String,
    modifier: Modifier = Modifier,
    label: String? = null,
    codeDescription: String? = null,
) {
    Column(
        modifier = modifier.semantics(mergeDescendants = true) {},
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(dimensionResource(DesR.dimen.padding_s)),
    ) {
        label?.let {
            Text(
                text = it,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
        Text(
            text = code,
            style = MaterialTheme.typography.headlineMedium,
            fontFamily = FontFamily.Monospace,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
            softWrap = false,
            maxLines = 1,
            modifier = codeDescription?.let { description -> Modifier.semantics { contentDescription = description } } ?: Modifier,
        )
    }
}
