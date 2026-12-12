package com.binge.designsystem.tv.template

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState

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
