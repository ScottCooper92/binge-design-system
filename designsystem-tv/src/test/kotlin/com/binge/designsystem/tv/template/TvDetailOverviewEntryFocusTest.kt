package com.binge.designsystem.tv.template

import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.unit.dp
import androidx.navigationevent.NavigationEventDispatcher
import androidx.navigationevent.NavigationEventDispatcherOwner
import androidx.navigationevent.compose.LocalNavigationEventDispatcherOwner
import com.binge.designsystem.testing.createTakeDownKeyboardComposeRule
import com.binge.designsystem.tv.component.TvInfoGroup
import com.binge.designsystem.tv.focus.TvOverlayArrivalFocusEffect
import com.binge.designsystem.tv.focus.TvOverlayCloser
import com.binge.designsystem.tv.focus.rememberTvOverlayCloser
import com.binge.designsystem.tv.testing.LeanbackRule
import com.binge.designsystem.tv.testing.MainThreadImageLoaderRule
import com.binge.designsystem.tv.testing.pressFocused
import com.binge.designsystem.tv.theme.BingeTvTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

private const val DETAILS = "Details"

/**
 * How focus enters the Details tab on a title page: ↓ from the tabs and a return from a page a linked group opened both land
 * on a linked group, the last one focused, rather than on the tab's own stop; a tab with no linked group keeps its scrolling
 * stop. A saveable state holder stands in for the nav entry decorator, as in [TvDetailPopRestoreTest].
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = android.app.Application::class, qualifiers = "w960dp-h540dp-television-xhdpi")
class TvDetailOverviewEntryFocusTest {
    @get:Rule
    val composeTestRule = createTakeDownKeyboardComposeRule()

    /** Coil writes painter state off the composition thread, which can kill this run. */
    @get:Rule
    val imageLoaderRule = MainThreadImageLoaderRule()

    @get:Rule
    val leanback = LeanbackRule()

    private val dispatcher = NavigationEventDispatcher()
    private var shown by mutableStateOf(true)
    private var overlayOpen by mutableStateOf(false)
    private val opened = mutableListOf<String>()

    @Test
    fun `the first down from the tabs lands on the first linked group, in view`() {
        setPage(linked())
        repeat(DOWNS_TO_TAB) { composeTestRule.pressFocused(Key.DirectionDown) }
        composeTestRule.onNode(isFocused() and hasText(DETAILS)).assertExists()

        composeTestRule.pressFocused(Key.DirectionDown)

        composeTestRule.onNode(isFocused() and hasText("Studio A")).assertExists()
        composeTestRule.onNodeWithText("Studio A").assertIsDisplayed()
    }

    @Test
    fun `with no linked group, down from the tabs lands on the tab's stop and the next down scrolls it`() {
        setPage(plain())
        repeat(DOWNS_TO_TAB) { composeTestRule.pressFocused(Key.DirectionDown) }
        composeTestRule.pressFocused(Key.DirectionDown)
        composeTestRule.onNode(isFocused() and hasText(DETAILS)).assertDoesNotExist()
        val top = composeTestRule.onNodeWithText(TITLE.overview).getUnclippedBoundsInRoot().top

        composeTestRule.pressFocused(Key.DirectionDown)

        assertTrue(composeTestRule.onNodeWithText(TITLE.overview).getUnclippedBoundsInRoot().top < top)
        composeTestRule.onNode(isFocused() and hasText(DETAILS)).assertDoesNotExist()
    }

    @Test
    fun `back from the page a linked group opened lands on that group`() {
        setPage(linked())
        repeat(DOWNS_TO_TAB + 1) { composeTestRule.pressFocused(Key.DirectionDown) }
        composeTestRule.pressFocused(Key.DirectionRight)
        composeTestRule.onNode(isFocused() and hasText("Keyword B")).assertExists()
        composeTestRule.pressFocused(Key.DirectionCenter)
        assertEquals(listOf("Keyword B"), opened)

        shown = false
        composeTestRule.waitForIdle()
        shown = true
        composeTestRule.waitForIdle()

        composeTestRule.onNode(isFocused() and hasText("Keyword B")).assertExists()
        composeTestRule.pressFocused(Key.DirectionCenter)
        assertEquals(listOf("Keyword B", "Keyword B"), opened)
    }

    @Test
    fun `an overlay laid over the tab hands focus back to the group that opened it`() {
        lateinit var closer: TvOverlayCloser
        composeTestRule.setContent {
            BingeTvTheme(reduceMotion = true) {
                val handOff = remember { FocusRequester() }
                closer = rememberTvOverlayCloser(restoreTo = handOff) { overlayOpen = false }
                Column(Modifier.fillMaxSize()) {
                    Box(Modifier.size(SLOT).testTag(TAB).focusable())
                    Box(Modifier.weight(1f).focusRequester(handOff).focusGroup()) {
                        TvDetailOverview(TITLE, linked { overlayOpen = true })
                    }
                    if (overlayOpen) {
                        val overlay = remember { FocusRequester() }
                        Box(
                            Modifier
                                .size(SLOT)
                                .testTag(OVERLAY)
                                .focusRequester(overlay)
                                .focusable(),
                        )
                        TvOverlayArrivalFocusEffect(overlay)
                    }
                }
            }
        }
        // By the D-pad, as a remote does: a request made straight to a group from outside is an entry, which goes to the first link.
        composeTestRule.onNodeWithTag(TAB).requestFocus()
        composeTestRule.waitForIdle()
        composeTestRule.pressFocused(Key.DirectionDown)
        composeTestRule.pressFocused(Key.DirectionRight)
        composeTestRule.onNode(isFocused() and hasText("Keyword B")).assertExists()
        composeTestRule.pressFocused(Key.DirectionCenter)
        composeTestRule.onNodeWithTag(OVERLAY).assertIsFocused()

        composeTestRule.runOnIdle { closer.close() }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag(OVERLAY).assertDoesNotExist()
        composeTestRule.onNode(isFocused() and hasText("Keyword B")).assertExists()
    }

    @Test
    fun `the d-pad moves between linked groups in reading order`() {
        setPage(linked())
        repeat(DOWNS_TO_TAB + 1) { composeTestRule.pressFocused(Key.DirectionDown) }
        composeTestRule.onNode(isFocused() and hasText("Studio A")).assertExists()

        // The plain group between them is skipped; the line wraps after five groups.
        listOf("Keyword B", "Studio C", "Keyword D").forEach { next ->
            composeTestRule.pressFocused(Key.DirectionRight)
            composeTestRule.onNode(isFocused() and hasText(next)).assertExists()
        }
        composeTestRule.pressFocused(Key.DirectionDown)
        composeTestRule.onNode(isFocused() and hasText("Studio E")).assertExists()
        composeTestRule.pressFocused(Key.DirectionCenter)
        assertEquals(listOf("Studio E"), opened)
    }

    private fun linked(onOpen: () -> Unit = {}): List<TvInfoGroup> {
        fun link(label: String, value: String) =
            TvInfoGroup(label, value, onClick = {
                opened += value
                onOpen()
            })
        return listOf(
            link("Studio", "Studio A"),
            TvInfoGroup("Status", "Released"),
            link("Keywords", "Keyword B"),
            link("Studio", "Studio C"),
            link("Keywords", "Keyword D"),
            link("Studio", "Studio E"),
        )
    }

    private fun plain(): List<TvInfoGroup> = List(PLAIN_GROUPS) { TvInfoGroup("Field $it", "Value $it") }

    private fun setPage(groups: List<TvInfoGroup>) {
        val owner = object : NavigationEventDispatcherOwner {
            override val navigationEventDispatcher: NavigationEventDispatcher = dispatcher
        }
        composeTestRule.setContent {
            CompositionLocalProvider(LocalNavigationEventDispatcherOwner provides owner) {
                BingeTvTheme(reduceMotion = true) {
                    val holder = rememberSaveableStateHolder()
                    if (shown) {
                        holder.SaveableStateProvider(PAGE) {
                            val actionsFocus = remember { FocusRequester() }
                            TvTitleDetailPage(
                                title = TITLE,
                                tabs = listOf(TvDetailTab(DETAILS, DETAILS) { TvDetailOverview(TITLE, groups) }),
                                actionsFocus = actionsFocus,
                                hasActions = true,
                            ) {
                                Box(
                                    Modifier
                                        .size(SLOT)
                                        .testTag(ACTIONS)
                                        .focusRequester(actionsFocus)
                                        .focusable(),
                                )
                            }
                        }
                    }
                }
            }
        }
        composeTestRule.waitForIdle()
    }

    private companion object {
        const val PAGE = "page"
        const val ACTIONS = "actions"
        const val OVERLAY = "overlay"
        const val TAB = "tab"
        const val PLAIN_GROUPS = 60

        /** Actions to the tabs, then the tab expands the page onto it and keeps focus. */
        const val DOWNS_TO_TAB = 2
        val SLOT = 80.dp
        val TITLE = TvDetailTitle(
            title = "The Long Way Home",
            logoUrl = null,
            backdropUrl = null,
            overview = "A washed-up bounty hunter takes one last job.",
            genres = listOf("Drama"),
            facts = listOf("2024"),
            rating = 8.1f,
            certification = "12A",
        )
    }
}
