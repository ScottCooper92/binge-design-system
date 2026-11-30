package com.binge.designsystem.tv.template

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextOverflow
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import coil3.compose.AsyncImage

private const val SYNOPSIS_LINES = 2

/**
 * The focused title's backdrop for an immersive board's `artwork` slot: [backdropUrl], falling back to [posterUrl], then a flat plate.
 *
 * @need draw the focused title's backdrop behind an immersive hub or grid on tv
 * @group tv
 * @replaces a hand-built backdrop image with a flat fallback
 */
@Composable
fun TvBackdropArtwork(
    backdropUrl: String?,
    posterUrl: String?,
    modifier: Modifier = Modifier,
) {
    val url = backdropUrl ?: posterUrl
    Box(modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        if (url != null) {
            AsyncImage(model = url, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
        }
    }
}

/**
 * The backdrop's text band, for an immersive board's `copy` slot: a [meta] line, the [title], a coloured [status] line and an optional
 * [synopsis]. The band is a fixed height, so the synopsis takes the lines the rest leaves it, up to two: at a large font the lines above
 * it grow and it gives one up, rather than running past the band's end.
 *
 * @need write the focused title's meta, name, status and synopsis in an immersive hub or grid's text band on tv
 * @group tv
 * @replaces a hand-built text band under a backdrop
 */
@Composable
fun ColumnScope.TvBackdropCopy(
    meta: String,
    title: String,
    status: String,
    statusColor: Color,
    synopsis: String?,
) {
    Text(
        text = meta,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
    Text(
        text = title,
        style = MaterialTheme.typography.displaySmall,
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
    Text(
        text = status,
        style = MaterialTheme.typography.titleMedium,
        color = statusColor,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
    synopsis?.takeIf { it.isNotBlank() }?.let { text ->
        val style = MaterialTheme.typography.bodyMedium
        BoxWithConstraints(modifier = Modifier.weight(1f, fill = false)) {
            val lineHeight = with(LocalDensity.current) { style.lineHeight.toDp() }
            val lines = (maxHeight / lineHeight).toInt().coerceIn(0, SYNOPSIS_LINES)
            if (lines > 0) {
                Text(
                    text = text,
                    style = style,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = lines,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
