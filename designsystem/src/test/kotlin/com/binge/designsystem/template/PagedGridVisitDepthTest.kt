package com.binge.designsystem.template

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollToIndex
import com.binge.designsystem.testing.TestTheme
import com.binge.designsystem.testing.createTakeDownComposeRule
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

private const val CELLS = 60
private const val TARGET = 40

private fun cells() = List(CELLS) { GridItem(key = "k$it", posterUrl = null, title = "Title $it") }

/**
 * The wiring of [PagedGridScreen]'s `onVisitEnded` to `ScrollDepthEffect`: what a report means (deepest, once, on leave) is
 * `ScrollDepthEffectTest`'s, so this asks only that the screen's own grid feeds it, that one visit spans the screen's states,
 * and that no callback changes nothing.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = android.app.Application::class, qualifiers = "w412dp-h900dp")
class PagedGridVisitDepthTest {
    @get:Rule
    val rule = createTakeDownComposeRule()

    private val reported = mutableListOf<Int?>()
    private var attached by mutableStateOf(true)
    private var state: PagedGridState by mutableStateOf(PagedGridState.Ready(cells(), hasMore = false))

    private fun show(onVisitEnded: ((Int?) -> Unit)? = { reported += it }) {
        rule.setContent {
            TestTheme {
                if (attached) {
                    PagedGridScreen(
                        title = "Discover",
                        state = state,
                        callbacks = PagedGridCallbacks(onOpenItem = {}, onLoadMore = {}, onRetry = {}),
                        onVisitEnded = onVisitEnded,
                    )
                }
            }
        }
        rule.waitForIdle()
    }

    private fun scrollTo(index: Int) {
        rule.onNode(hasScrollToIndexAction()).performScrollToIndex(index)
        rule.waitForIdle()
    }

    private fun leave() {
        attached = false
        rule.waitForIdle()
    }

    @Test
    fun `leaving reports how far down the grid the visit scrolled, once`() {
        show()
        scrollTo(TARGET)
        assertTrue("reported before leaving: $reported", reported.isEmpty())

        leave()

        assertEquals(1, reported.size)
        assertTrue("expected at least $TARGET, got ${reported.single()}", (reported.single() ?: -1) >= TARGET)
    }

    @Test
    fun `a reload through Loading does not end the visit`() {
        show()
        scrollTo(TARGET)
        state = PagedGridState.Loading
        rule.waitForIdle()
        state = PagedGridState.Ready(cells(), hasMore = false)
        rule.waitForIdle()
        assertTrue("a reload reported: $reported", reported.isEmpty())

        leave()

        assertTrue("expected at least $TARGET, got $reported", (reported.single() ?: -1) >= TARGET)
    }

    @Test
    fun `a visit that never showed a grid reports null`() {
        state = PagedGridState.Empty(message = "Nothing")
        show()

        leave()

        assertEquals(1, reported.size)
        assertNull(reported.single())
    }

    @Test
    fun `no callback draws and scrolls the grid as before`() {
        show(onVisitEnded = null)
        scrollTo(TARGET)
        rule.onNodeWithText("Title $TARGET").assertExists()

        leave()

        assertTrue(reported.isEmpty())
    }
}
