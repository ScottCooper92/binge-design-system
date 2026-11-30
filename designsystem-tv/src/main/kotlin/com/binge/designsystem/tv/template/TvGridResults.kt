package com.binge.designsystem.tv.template

import com.binge.designsystem.ErrorKind
import com.binge.designsystem.tv.component.TvFailure

/**
 * What a [TvGridPage] should show. **Deliberately Paging-free**, so all four states are screenshot-renderable: a
 * `LazyPagingItems` collects in a `LaunchedEffect` and a baseline runs no coroutines, so it would only ever
 * capture the loading state. Callers translate their source into one of these at the screen's edge.
 */
sealed interface TvGridResults<out T : Any> {
    data object Loading : TvGridResults<Nothing>

    /**
     * The load failed, carrying **why**: the [kind] picks the shared glyph and copy, and a [title] or [message] overrides
     * that copy for a failure only the caller can name (a rejected key is not "Not allowed"). A payload rather than a bare
     * object, so every grid renders the wording for its failure and not the generic one.
     */
    data class Error(
        val kind: ErrorKind,
        val title: String? = null,
        val message: String? = null,
    ) : TvGridResults<Nothing> {
        /** The same failure as the shared [TvFailure]. */
        val failure: TvFailure get() = TvFailure(kind, title, message)
    }

    data object Empty : TvGridResults<Nothing>

    /**
     * The cells. [stale] says they are the earlier query's: the new one failed to load and these are what is left, so a page that
     * offers it draws its own line with Try again above them. A grid that does not offer it ignores the flag.
     */
    class Items<out T : Any>(
        val count: Int,
        val key: (Int) -> Any,
        val at: (Int) -> T?,
        val stale: Boolean = false,
    ) : TvGridResults<T>
}

/** The grid body's own state for these results; a failure and an empty result are both a message, told apart by key. */
@Suppress("DEPRECATION")
internal fun <T : Any> TvGridResults<T>.toGridContent(): TvImmersiveGridContent<T> =
    when (this) {
        TvGridResults.Loading -> TvImmersiveGridContent.Loading
        is TvGridResults.Error -> TvImmersiveGridContent.Message(key = TvGridResults.Error::class)
        TvGridResults.Empty -> TvImmersiveGridContent.Message(key = TvGridResults.Empty)
        is TvGridResults.Items -> TvImmersiveGridContent.Items(count = count, key = key, at = at)
    }
