package com.binge.designsystem.tv.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.toggleable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import coil3.compose.SubcomposeAsyncImage
import com.binge.designsystem.component.WatchProviderUi
import com.binge.designsystem.theme.BingeShapes
import com.binge.designsystem.tv.focus.tvFocusIndicator
import com.binge.designsystem.R as DesR
import com.binge.designsystem.tv.R as TvR

/**
 * A watch-provider tile for a TV screen: a square logo with a selection tick, focusable with the D-pad and toggled with OK.
 *
 * Depth is focus's job: the border variant of [tvFocusIndicator], since a focus fill would bury the logo. Selection is the tick alone,
 * so the two cues do not compete for the accent. This wrapper owns its focused flag; the stateless [TvProviderTileSurface] takes it as
 * a parameter, so a frame can render a focused or selected tile.
 *
 * @need let a user pick a streaming service from a tile with its logo and a selection tick on a tv screen
 * @group tv
 * @replaces a hand-built tv provider tile with its own focus ring and tick
 */
@Composable
fun TvProviderTile(
    provider: WatchProviderUi,
    selected: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var focused by remember { mutableStateOf(false) }
    TvProviderTileSurface(
        provider = provider,
        selected = selected,
        isFocused = focused,
        // toggleable already makes the tile focusable and carries Checkbox semantics; onFocusChanged only
        // observes it, since a second focusable would split the target.
        modifier = modifier
            .onFocusChanged { focused = it.isFocused }
            .toggleable(value = selected, role = Role.Checkbox, onValueChange = { onToggle() }),
    )
}

/**
 * The tile with its focused and selected state as parameters, for a caller that owns focus (a row of read-only logos) or a frame.
 *
 * @need draw a watch-provider logo tile whose focus and selection the caller owns on a tv screen
 * @group tv
 * @replaces a hand-built tv provider logo tile
 */
@Composable
fun TvProviderTileSurface(
    provider: WatchProviderUi,
    selected: Boolean,
    isFocused: Boolean,
    modifier: Modifier = Modifier,
) {
    val shape = BingeShapes.Large
    Box(
        modifier = modifier
            .aspectRatio(1f)
            .tvFocusIndicator(isFocused = isFocused, shape = shape)
            .clip(shape)
            // No selected border: the accent belongs to focus, and an outline here would read as the focus outline.
            // The tick alone says chosen.
            .background(MaterialTheme.colorScheme.surface),
    ) {
        SubcomposeAsyncImage(
            model = provider.logoUrl,
            contentDescription = provider.name,
            contentScale = ContentScale.Crop,
            loading = { TvProviderNameFallback(provider.name) },
            error = { TvProviderNameFallback(provider.name) },
            modifier = Modifier.fillMaxSize(),
        )
        if (selected) {
            // Static rather than a pop-in, so a frame of a selected tile is a stable one.
            TvSelectedTickBadge(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(dimensionResource(TvR.dimen.tv_provider_tile_check_inset)),
            )
        }
    }
}

/** The brand name shown while the logo loads or if it fails. */
@Composable
private fun TvProviderNameFallback(name: String) {
    Box(
        modifier = Modifier.fillMaxSize().padding(dimensionResource(DesR.dimen.padding_s)),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = name,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
