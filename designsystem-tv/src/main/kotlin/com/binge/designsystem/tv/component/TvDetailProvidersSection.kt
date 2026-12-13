package com.binge.designsystem.tv.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.binge.designsystem.tv.focus.tvFocusTarget
import com.binge.designsystem.tv.nav.tvContentGutterStart
import com.binge.designsystem.tv.R as TvR

/**
 * "Where to watch" as a filtered read-out: a [TvTabRow] of tier chips over the selected tier's provider logos, scrolling
 * horizontally like every other row on the page. The chips need more than one tier. The selected tier resets when [filters] changes.
 *
 * The logos are focusable but carry no OK action, since a title has one web link and no per-provider deep link. They stay
 * focusable so a page can anchor-scroll here and the row can scroll. A provider with no logo shows its name on the same tile.
 *
 * [header] titles the section; null draws none, for a tab that already names it. [credit] is a quiet line under the row naming the
 * source of the data. [onItemFocused] reports each focused provider's id. [initialFocusedProviderId] seeds one focused logo, for a frame.
 *
 * @need show where a title can be watched as tier chips over a row of provider logos on a tv screen
 * @group tv
 * @replaces a hand-built tv watch-providers section with tier chips and a logo row
 */
@Composable
fun TvDetailProvidersSection(
    header: String?,
    filters: List<TvDetailProviderFilter>,
    modifier: Modifier = Modifier,
    credit: String? = null,
    onItemFocused: (Any) -> Unit = {},
    initialFocusedProviderId: Int? = null,
) {
    if (filters.isEmpty()) return
    var selectedKey by remember(filters) { mutableStateOf(filters.first().key) }
    val selected = filters.firstOrNull { it.key == selectedKey } ?: filters.first()
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(dimensionResource(TvR.dimen.tv_media_row_header_gap)),
    ) {
        header?.let {
            Text(
                text = it,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(start = tvContentGutterStart()),
            )
        }
        if (filters.size > 1) {
            TvTabRow(
                tabs = filters.map { TvTabUi(key = it.key, label = it.label) },
                selectedKey = selected.key,
                onSelect = { selectedKey = it },
                modifier = Modifier.padding(start = tvContentGutterStart()),
            )
        }
        val logoSize = dimensionResource(TvR.dimen.tv_detail_provider_logo_size)
        // Keyed on the tier so switching Stream to Rent starts a fresh row: the row's entry cell and scroll are per instance.
        key(selected.key) {
            TvCardRow(
                items = selected.providers,
                key = { it.id },
                cellWidth = logoSize,
                initiallyFocusedKey = initialFocusedProviderId,
                onCellFocused = onItemFocused,
            ) { provider, isFocused, onFocusChanged, cellModifier ->
                TvProviderTileSurface(
                    provider = provider,
                    selected = false,
                    isFocused = isFocused,
                    modifier = cellModifier.tvFocusTarget(onFocusChanged),
                )
            }
        }
        credit?.let {
            Text(
                text = it,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = tvContentGutterStart()),
            )
        }
    }
}
