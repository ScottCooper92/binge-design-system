@file:SelfDescribing

package com.binge.designsystem.tv.catalog

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import com.binge.designsystem.catalog.SelfDescribing
import com.binge.designsystem.tv.component.TvPhoneCode
import com.binge.designsystem.R as DesR
import com.binge.designsystem.tv.R as TvR

/** A title, a line saying what scanning does and a QR code, at rest and with the code focused. */
@Composable
fun TvPhoneCodeSample() {
    TvPhoneCode(
        title = "Send a report from your phone",
        body = "Scan the code to write it up on your phone, then send it from there.",
        payload = "https://example.com/report/4F7Q",
        qrDescription = "QR code. Scan it to write a report on your phone.",
        modifier = Modifier.padding(dimensionResource(DesR.dimen.padding_l)).width(dimensionResource(TvR.dimen.tv_text_field_width)),
    )
}

/** The same body with the code focused, so the ring shows. */
@Composable
fun TvPhoneCodeFocusedSample() {
    TvPhoneCode(
        title = "Send a report from your phone",
        body = "Scan the code to write it up on your phone, then send it from there.",
        payload = "https://example.com/report/4F7Q",
        qrDescription = "QR code. Scan it to write a report on your phone.",
        modifier = Modifier.padding(dimensionResource(DesR.dimen.padding_l)).width(dimensionResource(TvR.dimen.tv_text_field_width)),
        isFocused = true,
    )
}
