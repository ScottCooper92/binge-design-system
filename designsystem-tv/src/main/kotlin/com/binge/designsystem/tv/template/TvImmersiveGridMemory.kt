package com.binge.designsystem.tv.template

import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.setValue
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.FocusState
import com.binge.designsystem.tv.focus.tryRequestFocus

/**
 * The cell a grid is built around, by index and by the key the content gives it. The key is what retires the memory
 * when the content behind the index changes. A null key was seeded before the content had keys, and is never stale.
 */
internal data class TvGridMemory(
    val index: Int,
    val key: Any?,
)

/** Saves the pair as a two-item list; an empty list is no memory, since a saver cannot save null itself. */
internal val TvGridMemorySaver: Saver<TvGridMemory?, Any> =
    listSaver(
        save = { memory -> if (memory == null) emptyList() else listOf(memory.index, memory.key) },
        restore = { saved -> if (saved.isEmpty()) null else TvGridMemory(saved[0] as Int, saved[1]) },
    )

/**
 * The remembered index if [results] can honour it, else null. A cell that is not loaded yet still honours it, so a
 * page in flight keeps the memory; only a loaded cell with a different key retires it.
 */
internal fun <T : Any> TvGridMemory?.resolveIn(results: TvGridResults<T>): Int? {
    val memory = this ?: return null
    val items = results as? TvGridResults.Items ?: return null
    if (memory.index !in 0 until items.count) return null
    return memory.index.takeUnless { isStaleIn(results) }
}

/**
 * Whether the memory is provably retired: a loaded cell sits at its index under a different key. Narrower than
 * [resolveIn] returning null on purpose, because only this case may send the grid back to the top.
 */
internal fun <T : Any> TvGridMemory?.isStaleIn(results: TvGridResults<T>): Boolean {
    val memory = this ?: return false
    val remembered = memory.key ?: return false
    val items = results as? TvGridResults.Items ?: return false
    if (memory.index !in 0 until items.count || items.at(memory.index) == null) return false
    return items.key(memory.index) != remembered
}

/**
 * Follows the remembered cell by its key through changes to the content that keep most of it: a card removed above it moves it up,
 * and the card itself removed hands the memory to the one that slid into its place (the new last, if it was last). Content that
 * shares no card with what was shown before is a different list, not an edit, so its memory stays retired and the grid starts at
 * the top. A plain holder read while the grid composes, as the hub's seen-key holders are: [resolve] reads and [note] records.
 */
internal class TvGridKeyTrail {
    private var shown: Set<Any> = emptySet()
    private var replacedFor: TvGridMemory? = null

    /** The memory as the current [results] honour it: moved to where its key sits now, or to the card that took its place. */
    fun <T : Any> resolve(memory: TvGridMemory?, results: TvGridResults<T>): TvGridMemory? {
        val remembered = memory?.key ?: return memory
        val items = results as? TvGridResults.Items ?: return memory
        // A memory past the end is the last card removed, so it is followed like any other card that left.
        if (memory.index < 0 || items.count == 0) return memory
        val inRange = memory.index < items.count
        // The common case: nothing moved.
        if (inRange && items.at(memory.index) != null && items.key(memory.index) == remembered) return memory
        val loaded = loadedKeys(items)
        loaded.firstNotNullOfOrNull { (index, key) -> if (key == remembered) index else null }?.let { return TvGridMemory(it, remembered) }
        if ((inRange && items.at(memory.index) == null) || replacedFor == memory) return memory
        // Gone, and cards from before remain: an edit. Gone with none of them: a replacement.
        if (shown.isEmpty() || loaded.none { (_, key) -> key in shown }) {
            replacedFor = memory
            return memory
        }
        val neighbour = memory.index.coerceAtMost(items.count - 1)
        return if (items.at(neighbour) == null) memory else TvGridMemory(neighbour, items.key(neighbour))
    }

    /** Records the cards shown, to tell an edit from a replacement next time. */
    fun <T : Any> note(results: TvGridResults<T>) {
        val items = results as? TvGridResults.Items
        shown = if (items == null) emptySet() else loadedKeys(items).mapTo(HashSet()) { it.second }
    }

    private fun <T : Any> loadedKeys(items: TvGridResults.Items<T>): List<Pair<Int, Any>> =
        // Keys only: reading a cell is what pages it in, and a scan must not page the whole list.
        (0 until items.count).map { it to items.key(it) }
}

/** Sends a grid whose memory retired back to the top, so the next entry has a composed first cell to land on. */
@Composable
internal fun ResetScrollWhenStale(
    stale: Boolean,
    gridState: LazyGridState,
    reduceMotion: Boolean,
) {
    LaunchedEffect(stale) {
        if (!stale || gridState.firstVisibleItemIndex == 0) return@LaunchedEffect
        if (reduceMotion) gridState.scrollToItem(0) else gridState.animateScrollToItem(0)
    }
}

/**
 * Keeps focus in the grid's body when the body is swapped for another state, such as cells replaced by a message.
 * The old body leaves with the focus it held, so focus would otherwise fall out of the grid.
 *
 * One request, made when the new body's entry cell is placed: the body's lazy cells compose during measure, after any
 * effect, so a request before that finds no cell to take it. [onFocusChanged] is the callback the body reports its focus
 * through; [entryPlaced] is called by the entry cell as it is placed.
 */
@Stable
internal class TvBodyFocusKeeper {
    private var entryFocusRequester: FocusRequester? = null
    private var bodyHasFocus = false
    private var owed = false
    private var lastKind: Any? = null
    private var cellRequester: FocusRequester? = null

    /**
     * The focused cell has been removed from the content, read in the composition that removes it, while focus is still in the body:
     * owes one request for [entry], the cell that took its place, made when that cell is placed.
     */
    fun focusedCellRemoved(entry: FocusRequester) {
        if (!bodyHasFocus) return
        owed = true
        cellRequester = entry
    }

    fun onFocusChanged(state: FocusState) {
        bodyHasFocus = state.hasFocus
    }

    /** Called as the body's kind changes: focus is owed if the old body held it, or an earlier swap never got its request. */
    fun bodyChanged(kind: Any, requester: FocusRequester?) {
        entryFocusRequester = requester
        if (kind == lastKind) return
        lastKind = kind
        owed = entryFocusRequester != null && (bodyHasFocus || owed)
    }

    fun entryPlaced() {
        if (!owed) return
        owed = false
        val cell = cellRequester
        cellRequester = null
        // Only if nothing else got there first: requesting focus on a group that already holds it skips its entry
        // routing and lands on the first cell, off the one the user left.
        if (!bodyHasFocus) (cell ?: entryFocusRequester)?.tryRequestFocus()
    }
}

/**
 * The keeper for one grid, told of each change of [bodyKind] while the grid composes, before the new body is laid out. A body
 * with [waitsForCells] gets its request from the entry cell's placement; any other, a message or a skeleton, has nothing lazy
 * to wait for and gets it as soon as the swap is applied.
 */
@Composable
internal fun rememberBodyFocusKeeper(
    bodyKind: Any,
    entryFocusRequester: FocusRequester?,
    waitsForCells: Boolean,
): TvBodyFocusKeeper {
    // One keeper for the grid's life: the requester can change in the same composition that swaps the body, and a new
    // keeper would forget that the old body held focus.
    val keeper = remember { TvBodyFocusKeeper() }
    keeper.bodyChanged(bodyKind, entryFocusRequester)
    LaunchedEffect(keeper, bodyKind) { if (!waitsForCells) keeper.entryPlaced() }
    return keeper
}

/** The body's identity for [rememberBodyFocusKeeper]: a swap between kinds, or between two messages, is a new body. */
internal fun TvGridResults<*>.bodyKind(): Any =
    when (this) {
        TvGridResults.Loading -> TvGridResults.Loading
        is TvGridResults.Error -> TvGridResults.Error::class
        TvGridResults.Empty -> TvGridResults.Empty
        is TvGridResults.Items -> TvGridResults.Items::class
    }
