package com.binge.designsystem.tv.template

import android.app.Application
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.FocusManager
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.unit.dp
import com.binge.designsystem.testing.createTakeDownKeyboardComposeRule
import com.binge.designsystem.tv.focus.tvClickable
import com.binge.designsystem.tv.testing.LeanbackRule
import com.binge.designsystem.tv.testing.settle
import com.binge.designsystem.tv.theme.BingeTvTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

private const val OUTSIDE = "outside"
private const val EMPTY = "empty"
private const val COLUMNS = 3
private const val SETTLE_MILLIS = 500L

/**
 * A card removed from [TvImmersiveGrid] with stable item keys: focus goes to the card that slides into its place, to the new last
 * when the last went, and to the empty state when none is left. A card removed above the focused one leaves focus on its card.
 * None of it scrolls the grid to the top, and a new query still starts there.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = Application::class, qualifiers = "w960dp-h540dp-television-xhdpi")
class TvImmersiveGridRemovalFocusTest {
    @get:Rule(order = 0)
    val leanback = LeanbackRule()

    @get:Rule(order = 1)
    val composeTestRule = createTakeDownKeyboardComposeRule()

    private lateinit var focusManager: FocusManager
    private var ids by mutableStateOf((0 until 9).toList())
    private var query by mutableStateOf("q1")
    private val emptyEntry = FocusRequester()

    @Test
    fun `removing a middle card focuses the card that slid into its place`() {
        setGrid()
        focusCell(4)

        remove(4)

        cell(5).assertIsFocused()
    }

    @Test
    fun `removing the last card focuses the new last`() {
        setGrid()
        focusCell(8)

        remove(8)

        cell(7).assertIsFocused()
    }

    @Test
    fun `removing the only card focuses the empty state's entry`() {
        ids = listOf(0)
        setGrid()
        focusCell(0)

        remove(0)

        composeTestRule.onNodeWithTag(EMPTY).assertIsFocused()
    }

    @Test
    fun `removing a card above the focused one leaves focus on its card`() {
        setGrid()
        focusCell(4)

        remove(1)

        cell(4).assertIsFocused()
    }

    @Test
    fun `removing the card a sheet was opened from lands re-entry on its neighbour`() {
        setGrid()
        focusCell(4)
        composeTestRule.onNodeWithTag(OUTSIDE).requestFocus()
        composeTestRule.waitForIdle()

        remove(4)
        composeTestRule.runOnIdle { focusManager.moveFocus(FocusDirection.Right) }
        composeTestRule.waitForIdle()

        cell(5).assertIsFocused()
    }

    @Test
    fun `a removal does not scroll the grid to the top`() {
        ids = (0 until 60).toList()
        setGrid()
        focusCell(0)
        repeat(8) { move(FocusDirection.Down) }
        val deep = ids[24]
        cell(deep).assertIsFocused()

        remove(deep)
        composeTestRule.settle(SETTLE_MILLIS)

        cell(ids[24]).assertIsFocused()
    }

    @Test
    fun `a new query still starts at the first card`() {
        setGrid()
        focusCell(4)
        composeTestRule.onNodeWithTag(OUTSIDE).requestFocus()
        composeTestRule.waitForIdle()

        query = "q2"
        ids = (100 until 109).toList()
        composeTestRule.waitForIdle()
        composeTestRule.runOnIdle { focusManager.moveFocus(FocusDirection.Right) }
        composeTestRule.waitForIdle()

        cell(100).assertIsFocused()
    }

    @Test
    fun `content replaced altogether under the same query still starts at the first card`() {
        setGrid()
        focusCell(4)
        composeTestRule.onNodeWithTag(OUTSIDE).requestFocus()
        composeTestRule.waitForIdle()

        ids = (100 until 109).toList()
        composeTestRule.waitForIdle()
        composeTestRule.runOnIdle { focusManager.moveFocus(FocusDirection.Right) }
        composeTestRule.waitForIdle()

        cell(100).assertIsFocused()
    }

    private fun remove(id: Int) {
        ids = ids - id
        composeTestRule.settle(SETTLE_MILLIS)
    }

    private fun cell(id: Int) = composeTestRule.onNodeWithTag("cell-$id")

    /** Enters the grid from the rail on its first cell, then walks to the cell at [index] (ids equal indices when it is called). */
    private fun focusCell(index: Int) {
        composeTestRule.onNodeWithTag(OUTSIDE).requestFocus()
        composeTestRule.waitForIdle()
        move(FocusDirection.Right)
        repeat(index / COLUMNS) { move(FocusDirection.Down) }
        repeat(index % COLUMNS) { move(FocusDirection.Right) }
        cell(ids[index]).assertIsFocused()
    }

    private fun move(direction: FocusDirection) {
        composeTestRule.runOnIdle { focusManager.moveFocus(direction) }
        composeTestRule.waitForIdle()
    }

    private fun setGrid() {
        composeTestRule.setContent {
            BingeTvTheme {
                focusManager = LocalFocusManager.current
                Row {
                    Box(Modifier.size(48.dp).testTag(OUTSIDE).focusable())
                    val current = ids
                    TvImmersiveGrid(
                        heading = "Heading",
                        results = if (current.isEmpty()) {
                            TvGridResults.Empty
                        } else {
                            TvGridResults.Items(count = current.size, key = { current[it] }, at = { current.getOrNull(it) })
                        },
                        onItemClick = {},
                        artwork = {},
                        copy = {},
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        columns = COLUMNS,
                        queryKey = query,
                        entryFocusRequester = emptyEntry,
                        message = {
                            Box(
                                Modifier
                                    .size(48.dp)
                                    .testTag(EMPTY)
                                    .focusRequester(emptyEntry)
                                    .focusable(),
                            )
                        },
                    ) { item, _, onFocusChanged, onClick, cellModifier ->
                        Box(
                            cellModifier
                                .height(24.dp)
                                .testTag("cell-$item")
                                .tvClickable(onFocusChanged = onFocusChanged, onClick = onClick),
                        )
                    }
                }
            }
        }
        composeTestRule.waitForIdle()
    }
}
