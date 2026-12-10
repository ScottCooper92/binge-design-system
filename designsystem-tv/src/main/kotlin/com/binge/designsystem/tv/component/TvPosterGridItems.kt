package com.binge.designsystem.tv.component

/**
 * Where a [TvPosterGrid]'s cells sit among its grid items once section headings are in. A heading is a full-width item, so the item
 * index of a cell is its cell index plus the headings before it, and the next run starts in column 0: a short run leaves its last
 * row part-filled. Everything that reads "which item is this cell" or "which row does it pin" reads this, never `index / columns`.
 *
 * [headingStarts] are the cell indices that open a run under a heading; any outside `0 until [cellCount]` are dropped.
 */
internal class TvPosterGridItems(
    headingStarts: Collection<Int>,
    private val cellCount: Int,
    private val columns: Int = TV_POSTER_GRID_COLUMNS,
) {
    private val starts = headingStarts.filter { it in 0 until cellCount }.distinct().sorted()

    /** How many grid items there are: the cells and a heading each. */
    val itemCount: Int = cellCount + starts.size

    /** The grid item holding [cell]. */
    fun itemOfCell(cell: Int): Int = cell + starts.count { it <= cell }

    /** The cell at [item], or null when the item is a heading (see [headingCellAt]). */
    fun cellAt(item: Int): Int? = if (isHeading(item)) null else item - starts.count { itemOfCell(it) - 1 < item }

    /** True when [item] is a heading. */
    fun isHeading(item: Int): Boolean = starts.any { itemOfCell(it) - 1 == item }

    /** The cell a heading item opens: the first cell of its run. */
    fun headingCellAt(item: Int): Int = starts.first { itemOfCell(it) - 1 == item }

    /**
     * The item to scroll to so [cell]'s row is the grid's top row: the row's first cell, or the heading above it when the row opens a
     * run, so the heading is not scrolled away from the cells it names. With no headings this is `cell / columns * columns`.
     */
    fun pinItem(cell: Int): Int {
        val runStart = starts.lastOrNull { it <= cell } ?: 0
        val rowFirst = runStart + (cell - runStart) / columns * columns
        return if (rowFirst == runStart && runStart in starts) itemOfCell(runStart) - 1 else itemOfCell(rowFirst)
    }

    /** Each row of cells as its first cell and its length: a run's rows are [columns] long but its last, which a heading leaves part-filled. */
    private val rows: List<Pair<Int, Int>> =
        buildList {
            val bounds = (listOf(0) + starts).distinct().sorted() + cellCount
            bounds.zipWithNext().forEach { (from, to) ->
                for (first in from until to step columns) add(first to minOf(columns, to - first))
            }
        }

    /**
     * The cell ↓ ([delta] = 1) from [cell] should land on when the geometric search cannot find it (the grid decides ↑ with [upTarget]
     * and calls this with 1 only; a [delta] of -1 still answers for the row above): the row the move
     * goes to is short and [cell]'s column is past its end, so no cell lies in the beam. It is that row's last cell. Null when the search
     * finds one itself, there is no such row, or the grid has no headings (a part-filled last row there is as it always was).
     */
    fun verticalTarget(cell: Int, delta: Int): Int? {
        if (starts.isEmpty()) return null
        val row = rows.indexOfLast { it.first <= cell }
        val (first, _) = rows[row]
        val next = rows.getOrNull(row + delta) ?: return null
        val column = cell - first
        return if (column < next.second) null else next.first + next.second - 1
    }

    /**
     * The cell ↑ from [cell] lands on: the one a row above in the same column, or that row's last cell when it is part-filled. Null on
     * the first row, where ↑ leaves the grid. A heading is skipped, so the first row of a run steps to the last row of the run before it.
     */
    fun upTarget(cell: Int): Int? {
        val row = rows.indexOfLast { it.first <= cell }
        if (row <= 0) return null
        val (first, _) = rows[row]
        val (aboveFirst, aboveLength) = rows[row - 1]
        return aboveFirst + minOf(cell - first, aboveLength - 1)
    }
}
