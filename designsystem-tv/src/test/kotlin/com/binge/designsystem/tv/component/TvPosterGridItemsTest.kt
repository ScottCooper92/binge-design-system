package com.binge.designsystem.tv.component

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** The cell-to-item mapping the grid's focus, pin and entry all read, in place of `index / columns`. */
class TvPosterGridItemsTest {
    @Test
    fun withNoHeadingsItemsAreCellsAndPinsAreRowStarts() {
        val items = TvPosterGridItems(emptyList(), cellCount = 10)

        assertEquals(10, items.itemCount)
        assertEquals(7, items.itemOfCell(7))
        assertEquals(7, items.cellAt(7))
        assertEquals(4, items.pinItem(6))
        assertEquals(0, items.pinItem(3))
    }

    @Test
    fun aHeadingIsAFullItemBeforeItsRunAndTheNextRunStartsAfterIt() {
        // Runs: cells 0-5 (a part-filled second row), 6-8, 9-10.
        val items = TvPosterGridItems(listOf(0, 6, 9), cellCount = 11)

        assertEquals(14, items.itemCount)
        assertTrue(items.isHeading(0))
        assertEquals(1, items.itemOfCell(0))
        assertEquals(6, items.itemOfCell(5))
        assertTrue(items.isHeading(7))
        assertEquals(8, items.itemOfCell(6))
        assertTrue(items.isHeading(11))
        assertEquals(13, items.itemOfCell(10))
        assertNull(items.cellAt(0))
        assertEquals(5, items.cellAt(6))
        assertEquals(6, items.cellAt(8))
        assertEquals(10, items.cellAt(13))
        assertFalse(items.isHeading(8))
        assertEquals(9, items.headingCellAt(11))
    }

    @Test
    fun aRowThatOpensARunPinsToItsHeadingAndAnotherRowToItsFirstCell() {
        val items = TvPosterGridItems(listOf(0, 6), cellCount = 11)

        assertEquals(0, items.pinItem(0))
        assertEquals(0, items.pinItem(3))
        assertEquals(5, items.pinItem(4))
        assertEquals(7, items.pinItem(6))
        assertEquals(7, items.pinItem(8))
        assertEquals(12, items.pinItem(10))
    }

    @Test
    fun aHeadingOutsideTheCellsIsDropped() {
        val items = TvPosterGridItems(listOf(-1, 20), cellCount = 5)

        assertEquals(5, items.itemCount)
    }

    @Test
    fun aMoveIntoAShortRowFromPastItsEndGoesToItsLastCell() {
        // Rows: 0-3, 4-5 | 6-8 | 9-10.
        val items = TvPosterGridItems(listOf(0, 6, 9), cellCount = 11)

        assertEquals(5, items.verticalTarget(3, 1))
        assertEquals(10, items.verticalTarget(8, 1))
        assertEquals(5, items.verticalTarget(8, -1))
    }

    @Test
    fun aMoveTheSearchFindsItselfOrWithNowhereToGoIsNotRouted() {
        val items = TvPosterGridItems(listOf(0, 6, 9), cellCount = 11)

        assertNull(items.verticalTarget(5, 1))
        assertNull(items.verticalTarget(0, 1))
        assertNull(items.verticalTarget(3, -1))
        assertNull(items.verticalTarget(10, 1))
    }

    @Test
    fun aGridWithNoHeadingsRoutesNothing() {
        assertNull(TvPosterGridItems(emptyList(), cellCount = 6).verticalTarget(3, 1))
    }

    @Test
    fun upKeepsTheColumnOneRowUp() {
        val items = TvPosterGridItems(emptyList(), cellCount = 10)

        assertEquals(1, items.upTarget(5))
        assertEquals(5, items.upTarget(9))
    }

    @Test
    fun upFromTheFirstRowLeavesTheGrid() {
        assertNull(TvPosterGridItems(emptyList(), cellCount = 10).upTarget(3))
    }

    @Test
    fun upToAPartFilledRowLandsOnItsLastCell() {
        // Runs of 0..5 (rows 0-3 and 4-5) and 6..10 (rows 6-9 and 10).
        val items = TvPosterGridItems(listOf(0, 6), cellCount = 11)

        assertEquals(5, items.upTarget(9))
        assertEquals(5, items.upTarget(8))
        assertEquals(6, items.upTarget(10))
    }
}
