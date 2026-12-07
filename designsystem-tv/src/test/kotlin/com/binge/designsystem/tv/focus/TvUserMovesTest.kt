package com.binge.designsystem.tv.focus

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** The user-move guard every owed request reads: a mark taken when the request is owed, and whether the user moved since. */
class TvUserMovesTest {
    @Test
    fun `no move since a mark is not a move`() {
        val moves = TvUserMoves()
        moves.note()

        val mark = moves.mark()

        assertFalse(moves.movedSince(mark))
    }

    @Test
    fun `a direction press after the mark is a move`() {
        val moves = TvUserMoves()
        val mark = moves.mark()

        moves.note()

        assertTrue(moves.movedSince(mark))
    }

    @Test
    fun `a press before the mark does not count against it`() {
        val moves = TvUserMoves()
        moves.note()
        val mark = moves.mark()
        moves.note()
        val later = moves.mark()

        assertTrue(moves.movedSince(mark))
        assertFalse(moves.movedSince(later))
    }
}
