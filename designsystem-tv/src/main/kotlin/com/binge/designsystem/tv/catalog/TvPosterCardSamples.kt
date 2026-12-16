@file:SelfDescribing

package com.binge.designsystem.tv.catalog

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.unit.dp
import androidx.tv.material3.MaterialTheme
import com.binge.designsystem.catalog.SelfDescribing
import com.binge.designsystem.tv.component.TvPosterCard
import com.binge.designsystem.tv.component.TvPosterIconChip
import com.binge.designsystem.tv.template.TvBackdropArtwork
import com.binge.designsystem.tv.template.TvBackdropCopy
import com.binge.designsystem.R as DesR
import com.binge.designsystem.tv.R as TvR

private val CARD_WIDTH = 120.dp
private val BAND_HEIGHT = 140.dp
private val ARTWORK_SIZE = 160.dp

/** Two poster cards, one at rest and one focused with a state chip in its corner; with no artwork the card shows its title on the plate. */
@Composable
fun TvPosterCardSample() {
    Row(
        modifier = Modifier.padding(dimensionResource(DesR.dimen.padding_l)),
        horizontalArrangement = Arrangement.spacedBy(dimensionResource(DesR.dimen.padding_l)),
    ) {
        TvPosterCard(
            title = "Heat",
            posterUrl = null,
            isFocused = false,
            onFocusChanged = {},
            enabled = true,
            onClick = {},
            modifier = Modifier.width(CARD_WIDTH),
        )
        TvPosterCard(
            title = "The Bear",
            posterUrl = null,
            isFocused = true,
            onFocusChanged = {},
            enabled = true,
            onClick = {},
            modifier = Modifier.width(CARD_WIDTH),
            badge = { TvPosterIconChip(icon = Icons.Filled.CheckCircle, tint = MaterialTheme.colorScheme.primary) },
        )
    }
}

/** A poster card with no artwork: a short title, a long one held to two lines by an ellipsis, and a focused one. */
@Composable
fun TvPosterCardNoArtSample() {
    Row(
        modifier = Modifier.padding(dimensionResource(DesR.dimen.padding_l)),
        horizontalArrangement = Arrangement.spacedBy(dimensionResource(DesR.dimen.padding_l)),
    ) {
        listOf(
            "Ashfall" to false,
            "The Lord of the Rings: The Fellowship of the Ring" to false,
            "Severance" to true,
        ).forEach { (name, focused) ->
            TvPosterCard(
                title = name,
                posterUrl = null,
                isFocused = focused,
                onFocusChanged = {},
                enabled = true,
                onClick = {},
                modifier = Modifier.width(CARD_WIDTH),
            )
        }
    }
}

/** The text band under a backdrop: meta line, title, coloured status and a two-line synopsis, in a band of fixed height. */
@Composable
fun TvBackdropCopySample() {
    Column(
        modifier = Modifier
            .padding(
                dimensionResource(DesR.dimen.padding_l),
            ).width(dimensionResource(TvR.dimen.tv_text_field_width))
            .height(BAND_HEIGHT),
    ) {
        TvBackdropCopy(
            meta = "2023 · Series · 3 seasons",
            title = "The Bear",
            status = "Available",
            statusColor = MaterialTheme.colorScheme.primary,
            synopsis = "A young chef returns home to run his family's sandwich shop, and the kitchen is a lot to take on.",
        )
    }
}

/** The backdrop with no artwork to draw: both URLs are null, so it is the flat plate, in a box of fixed size on a lighter surface. */
@Composable
fun TvBackdropArtworkSample() {
    Box(
        modifier = Modifier
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(dimensionResource(DesR.dimen.padding_l)),
    ) {
        TvBackdropArtwork(
            backdropUrl = null,
            posterUrl = null,
            modifier = Modifier.size(ARTWORK_SIZE),
        )
    }
}
