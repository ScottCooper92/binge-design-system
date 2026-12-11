package com.binge.designsystem.tv.template

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import kotlinx.coroutines.launch

/**
 * The extras loaded so far for the titles the expanding hub has shown, kept while the hub lives so moving back to a title shows its
 * logo at once. [ensure] loads a title once; [get] is state, so a row or the hero reading it redraws when the load lands.
 */
@Stable
internal class TvTitleExtrasCache(
    initial: Map<String, TvTitleExtras> = emptyMap(),
    private val load: suspend (TvHubItem) -> TvTitleExtras?,
) {
    // Seeded extras count as loaded, so [ensure] never asks for them and a first frame can draw them.
    private val loaded = mutableStateMapOf<String, TvTitleExtras>().apply { putAll(initial) }

    operator fun get(key: String): TvTitleExtras? = loaded[key]

    suspend fun ensure(item: TvHubItem) {
        if (item.key !in loaded) load(item)?.let { loaded[item.key] = it }
    }
}

/**
 * A cache that lives as long as the hub and calls whichever [load] the hub was last given. The hub rebuilds its loader on
 * every recomposition, so a cache that kept the first one would never use a loader that changed. Extras already loaded stay. [initial] seeds the cache once, when the hub is first composed.
 */
@Composable
internal fun rememberTvTitleExtrasCache(
    load: suspend (TvHubItem) -> TvTitleExtras?,
    initial: Map<String, TvTitleExtras> = emptyMap(),
): TvTitleExtrasCache {
    val latest by rememberUpdatedState(load)
    return remember { TvTitleExtrasCache(initial) { latest(it) } }
}

/**
 * What the expanding hub's rows and hero read and ask for: [get] returns a title's extras by key, or null while the caller has none, and
 * [need] is called when a row or the hero wants one it does not have. It holds nothing itself: the caller owns where extras live.
 */
@Stable
internal class TvExtrasSource(
    private val read: (String) -> TvTitleExtras?,
    private val need: (TvHubItem) -> Unit,
) {
    operator fun get(key: String): TvTitleExtras? = read(key)

    /** Asks the caller for [item]'s extras unless it already has them. Never called again for a title that has them. */
    fun request(item: TvHubItem) {
        if (read(item.key) == null) need(item)
    }
}

/** A source over the caller's own state: [extras] is read as state, [onNeedExtras] is called with a title's key. The latest of both is used. */
@Composable
internal fun rememberTvExtrasSource(extras: (String) -> TvTitleExtras?, onNeedExtras: (String) -> Unit): TvExtrasSource {
    val latestExtras by rememberUpdatedState(extras)
    val latestNeed by rememberUpdatedState(onNeedExtras)
    return remember { TvExtrasSource({ latestExtras(it) }, { latestNeed(it.key) }) }
}

/** The loader shape on top of the same source, for the deprecated overloads: loads each requested title once into a [TvTitleExtrasCache]. */
@Composable
internal fun rememberTvLoaderExtrasSource(
    load: suspend (TvHubItem) -> TvTitleExtras?,
    initial: Map<String, TvTitleExtras> = emptyMap(),
): TvExtrasSource {
    val cache = rememberTvTitleExtrasCache(load, initial)
    val scope = rememberCoroutineScope()
    return remember(cache, scope) {
        val inFlight = mutableSetOf<String>()
        TvExtrasSource(cache::get) { item ->
            if (inFlight.add(item.key)) {
                scope.launch {
                    try {
                        cache.ensure(item)
                    } finally {
                        inFlight.remove(item.key)
                    }
                }
            }
        }
    }
}
