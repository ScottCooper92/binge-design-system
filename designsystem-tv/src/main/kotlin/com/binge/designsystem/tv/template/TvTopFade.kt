package com.binge.designsystem.tv.template

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp

/**
 * How far a tab's content has scrolled up under the tabs, which is how tall the fade at the top of the content is. A tab whose content
 * scrolls vertically reports its offset through [TvTopFadeSource]; one that never does reports nothing and has no fade.
 */
@Stable
internal class TvTopFadeState {
    private var source by mutableStateOf<(() -> Float)?>(null)

    /** How far the content has scrolled, in pixels; 0 at rest and for content that does not scroll. Read in the draw phase. */
    fun scrolledPx(): Float = source?.invoke() ?: 0f

    fun attach(offset: () -> Float): () -> Unit {
        source = offset
        return { if (source === offset) source = null }
    }
}

internal val LocalTvTopFade = compositionLocalOf<TvTopFadeState?> { null }

/**
 * Tells the detail page's tab strip how far this tab's content has scrolled up under it, so the fade at the top of the content grows
 * from nothing at rest to its full height as content passes under the tabs. Put it in the tab's content beside the vertical scroll,
 * with [scrolledPx] reading that scroll's offset from its start (a `ScrollState`'s `value`, a lazy list's first item offset). It draws
 * nothing, and outside a [TvTitleDetailPage] it does nothing. Content that never scrolls vertically needs none and has no fade.
 *
 * @need make the fade under a tv detail page's tabs follow a tab's own vertical scroll
 * @group tv
 * @replaces a hand-built fade under a tab strip
 * @sample TvTopFadeSourceSample
 */
@Composable
fun TvTopFadeSource(scrolledPx: () -> Float) {
    val fade = LocalTvTopFade.current ?: return
    val latest by rememberUpdatedState(scrolledPx)
    DisposableEffect(fade) { onDispose(fade.attach { latest() }) }
}

/** Fades whatever scrolled up to this box's top edge, up to [fade] tall and no taller than the content has scrolled; none at rest. */
internal fun Modifier.tvTopFade(fade: Dp, state: TvTopFadeState): Modifier =
    graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
        .drawWithContent {
            drawContent()
            val fadePx = minOf(fade.toPx(), state.scrolledPx().coerceAtLeast(0f))
            if (fadePx <= 0f) return@drawWithContent
            drawRect(
                brush = Brush.verticalGradient(
                    0f to Color.Transparent,
                    (fadePx / size.height).coerceIn(0f, 1f) to Color.Black,
                ),
                blendMode = BlendMode.DstIn,
            )
        }
