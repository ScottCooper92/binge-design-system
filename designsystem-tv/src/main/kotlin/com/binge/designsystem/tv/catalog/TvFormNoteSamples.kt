@file:CatalogGroup("Text entry")
@file:SelfDescribing

package com.binge.designsystem.tv.catalog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.binge.designsystem.catalog.CatalogGroup
import com.binge.designsystem.catalog.SelfDescribing
import com.binge.designsystem.tv.component.TvFormNote
import com.binge.designsystem.tv.component.TvFormNoteTone
import com.binge.designsystem.tv.component.TvLinkCode
import com.binge.designsystem.R as DesR
import com.binge.designsystem.tv.R as TvR

/** A hint, an error, a success, a centred success, a long note that ellipsizes, and an empty note that holds two lines of height, each under a caption. */
@Composable
fun TvFormNoteSample() {
    Column(
        modifier = Modifier.padding(dimensionResource(DesR.dimen.padding_l)).width(dimensionResource(TvR.dimen.tv_text_field_width)),
        verticalArrangement = Arrangement.spacedBy(dimensionResource(DesR.dimen.padding_m)),
    ) {
        Caption("A hint")
        TvFormNote(text = "Use the address you type in a browser, with the port.")
        Caption("An error")
        TvFormNote(text = "That address did not answer. Check it and try again.", tone = TvFormNoteTone.Error)
        Caption("A success")
        TvFormNote(text = "Connected. You can carry on.", tone = TvFormNoteTone.Success)
        Caption("Centred, one field wide")
        TvFormNote(text = "Connected. You can carry on.", tone = TvFormNoteTone.Success, centered = true)
        Caption("Longer than two lines")
        TvFormNote(text = LONG_NOTE)
        Caption("Empty, holding two lines")
        TvFormNote(text = null, reservedLines = 2)
        Caption("End of the form")
    }
}

/** A one-time code under its label, and the same code on its own. */
@Composable
fun TvLinkCodeSample() {
    Column(
        modifier = Modifier.padding(dimensionResource(DesR.dimen.padding_l)),
        verticalArrangement = Arrangement.spacedBy(dimensionResource(DesR.dimen.padding_l)),
    ) {
        TvLinkCode(code = "K7QF-29XM", label = "Enter this code on your phone")
        TvLinkCode(code = "K7QF-29XM")
    }
}

@Composable
private fun Caption(text: String) {
    Text(text = text, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface)
}

private const val LONG_NOTE =
    "The server answered, but not as the one we expected. It may be behind a proxy that needs a path, or it may be a " +
        "different service on the same port, so check the address with whoever runs it."
