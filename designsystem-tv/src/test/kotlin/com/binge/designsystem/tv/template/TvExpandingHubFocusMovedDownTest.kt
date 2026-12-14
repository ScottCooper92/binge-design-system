package com.binge.designsystem.tv.template

import androidx.compose.foundation.lazy.LazyListState
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** `movedDown` is judged against where the previously focused row sits now, so rows inserted above it do not turn an Up into a Down. */
class TvExpandingHubFocusMovedDownTest {
    private fun focus() = TvExpandingHubFocus(LazyListState(), savedKey = null)

    private fun listOf(vararg keys: String): (String) -> Int = { key -> keys.indexOf(key) }

    @Test
    fun `an Up to the row above after rows were inserted above the focused one is not a move down`() {
        val focus = focus()
        focus.indexOfKey = listOf("heist", "last")
        focus.onFocused("heist", 0)

        focus.indexOfKey = listOf(TV_EXPANDING_HERO_KEY, "a", "b", "c", "heist", "last")
        focus.onFocused("c", 3)

        assertFalse(focus.movedDown)
    }

    @Test
    fun `a Down after rows were inserted above is still a move down`() {
        val focus = focus()
        focus.indexOfKey = listOf("heist", "last")
        focus.onFocused("heist", 0)

        focus.indexOfKey = listOf(TV_EXPANDING_HERO_KEY, "a", "b", "c", "heist", "last")
        focus.onFocused("last", 5)

        assertTrue(focus.movedDown)
    }

    @Test
    fun `the first row to take focus pins at once, whatever the list`() {
        val focus = focus()
        focus.indexOfKey = listOf("a", "b")

        focus.onFocused("b", 1)

        assertFalse(focus.movedDown)
    }

    @Test
    fun `a focused row that has left the list falls back to the index it last had`() {
        val focus = focus()
        focus.indexOfKey = listOf("a", "b", "c")
        focus.onFocused("c", 2)

        focus.indexOfKey = listOf("a", "b")
        focus.onFocused("b", 1)

        assertFalse(focus.movedDown)
    }
}
