package com.binge.designsystem.tv.component

import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.unit.Dp
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.binge.designsystem.tv.focus.tvFocusIndicator
import com.binge.designsystem.tv.theme.BingeTvCorners
import com.binge.designsystem.R as DesR
import com.binge.designsystem.tv.R as TvR

/**
 * A "scan this with your phone" body for a pane: a [title], a [body] saying what scanning does, and a [TvQrCode] for
 * [payload], no larger than [qrSize]. Use it where the phone takes over something the TV cannot do, such as sending a
 * bug report. [TvPairingCard] is the same hand-off for a sign-in, with a code to type beside the QR code.
 *
 * The QR code is focusable and draws a focus ring, so the remote can land on it and scroll a long pane to it.
 * The code is centred across the width the pane gives; the title and body stay at the start. In a pane narrower than
 * [qrSize] it fills the width. [isFocused] draws that ring for a frame without a focus request; production leaves it null. [qrDescription] is what a
 * screen reader says for the code, and must say what scanning does.
 *
 * @need ask the user to scan a code with their phone to carry on
 * @group tv
 * @replaces a hand-built Column of title, body and a QR code
 */
@Composable
fun TvPhoneCode(
    title: String,
    body: String,
    payload: String,
    qrDescription: String,
    modifier: Modifier = Modifier,
    qrSize: Dp = dimensionResource(TvR.dimen.tv_phone_code_size),
    isFocused: Boolean? = null,
) {
    var focused by remember { mutableStateOf(false) }
    Column(
        modifier = modifier,
        // The code sits further from the text than the text does from itself, so its focus ring clears the body.
        verticalArrangement = Arrangement.spacedBy(dimensionResource(DesR.dimen.padding_m)),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(dimensionResource(DesR.dimen.padding_s))) {
            Text(text = title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
            Text(
                text = body,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        TvQrCode(
            content = payload,
            contentDescription = qrDescription,
            modifier =
                Modifier
                    .align(Alignment.CenterHorizontally)
                    .widthIn(max = qrSize)
                    .fillMaxWidth()
                    .onFocusChanged { focused = it.isFocused }
                    .tvFocusIndicator(isFocused = isFocused ?: focused, shape = BingeTvCorners.Small)
                    .focusable(),
        )
    }
}
