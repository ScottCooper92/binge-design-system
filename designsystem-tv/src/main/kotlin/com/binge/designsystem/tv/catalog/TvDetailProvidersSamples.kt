@file:SelfDescribing

package com.binge.designsystem.tv.catalog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import com.binge.designsystem.catalog.SelfDescribing
import com.binge.designsystem.component.WatchProviderUi
import com.binge.designsystem.tv.R
import com.binge.designsystem.tv.component.TvDetailProviderFilter
import com.binge.designsystem.tv.component.TvDetailProvidersSection
import com.binge.designsystem.tv.component.TvProviderTileSurface

private const val NETFLIX = 8
private const val HEADER = "Where to watch"
private const val CREDIT = "Data provided by JustWatch"

// An empty logo URL fails to load, so each tile draws its name: the deterministic frame.
private fun provider(id: Int, name: String) = WatchProviderUi(id = id, name = name, logoUrl = "")

private val Tiers = listOf(
    TvDetailProviderFilter(
        "stream",
        "Stream",
        listOf(provider(NETFLIX, "Netflix"), provider(337, "Disney+"), provider(9, "Prime Video")),
    ),
    TvDetailProviderFilter("rent", "Rent", listOf(provider(2, "Apple TV"))),
    TvDetailProviderFilter("buy", "Buy", listOf(provider(3, "Google Play"))),
)

private val NineProviders = TvDetailProviderFilter(
    "stream",
    "Stream",
    listOf("Netflix", "Disney+", "Prime Video", "Hulu", "Peacock", "Paramount+", "Apple TV+", "Max", "Tubi")
        .mapIndexed { index, name -> provider(index + 1, name) },
)

@Composable
private fun Framed(content: @Composable () -> Unit) {
    androidx.compose.foundation.layout
        .Box(Modifier.padding(vertical = dimensionResource(R.dimen.tv_overscan_vertical))) { content() }
}

/** Where to watch with three tiers: the chips over the Stream logos. A provider with no logo shows its name on the tile. */
@Composable
fun TvDetailProvidersSectionSample() {
    Framed { TvDetailProvidersSection(header = HEADER, filters = Tiers) }
}

/** One logo focused in the row, with its ring. The logos carry no OK action, but stay focusable so the row scrolls. */
@Composable
fun TvDetailProvidersSectionFocusedSample() {
    Framed { TvDetailProvidersSection(header = HEADER, filters = Tiers, initialFocusedProviderId = NETFLIX) }
}

/** A single tier draws no chips: the header over the row. */
@Composable
fun TvDetailProvidersSectionSingleTierSample() {
    Framed { TvDetailProvidersSection(header = HEADER, filters = Tiers.take(1)) }
}

/** A tier with more logos than the width holds: the row scrolls with focus, and the last logo is cut by the edge. */
@Composable
fun TvDetailProvidersSectionOverflowSample() {
    Framed { TvDetailProvidersSection(header = HEADER, filters = listOf(NineProviders)) }
}

/** A tab that already names the set draws no header, and the source of the data sits quietly under the row. */
@Composable
fun TvDetailProvidersSectionCreditSample() {
    Framed { TvDetailProvidersSection(header = null, filters = Tiers, credit = CREDIT, initialFocusedProviderId = NETFLIX) }
}

/** The provider tile at rest, focused, selected, and both: the tick says chosen and the ring says focus. */
@Composable
fun TvProviderTileSample() {
    Framed {
        Row(
            modifier = Modifier.padding(dimensionResource(R.dimen.tv_overscan_vertical)),
            horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.tv_media_row_card_gap)),
        ) {
            val netflix = provider(NETFLIX, "Netflix")
            val tileWidth = Modifier.width(dimensionResource(R.dimen.tv_detail_provider_logo_size))
            TvProviderTileSurface(netflix, selected = false, isFocused = false, modifier = tileWidth)
            TvProviderTileSurface(netflix, selected = false, isFocused = true, modifier = tileWidth)
            TvProviderTileSurface(netflix, selected = true, isFocused = false, modifier = tileWidth)
            TvProviderTileSurface(netflix, selected = true, isFocused = true, modifier = tileWidth)
        }
    }
}
