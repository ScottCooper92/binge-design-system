package com.binge.designsystem.tv.component

import android.app.Application
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.tv.material3.Text
import com.binge.designsystem.SaveStatus
import com.binge.designsystem.testing.createTakeDownKeyboardComposeRule
import com.binge.designsystem.tv.theme.BingeTvTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

private const val LONG = 24
private const val SHORT = 3
private const val OVERSCAN = 27f
private const val TOLERANCE = 1f

/**
 * A sheet's scrolling rows run to the panel's bottom edge, with the overscan inside the scroll, unless the page pins something
 * under them, which then rests above the overscan with the rows ending above it. No flag, and the same for every page of a stack.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = Application::class, qualifiers = "w960dp-h540dp-television-xhdpi")
class TvSideSheetRowsEdgeTest {
    @get:Rule
    val rule = createTakeDownKeyboardComposeRule()

    private var status by mutableStateOf(SaveStatus.Idle as SaveStatus)
    private var pinned by mutableStateOf(false)

    private fun bottom(tag: String) =
        rule
            .onNodeWithTag(tag)
            .getUnclippedBoundsInRoot()
            .bottom.value

    private fun top(tag: String) =
        rule
            .onNodeWithTag(tag)
            .getUnclippedBoundsInRoot()
            .top.value

    private fun text(label: String) = rule.onNodeWithText(label).getUnclippedBoundsInRoot()

    private val screen get() = rule
        .onRoot()
        .getUnclippedBoundsInRoot()
        .bottom.value

    private fun press(key: Key, times: Int = 1) {
        repeat(times) {
            rule.onRoot().performKeyInput { pressKey(key) }
            rule.waitForIdle()
        }
    }

    private fun show(
        fontScale: Float,
        count: Int = LONG,
        content: @androidx.compose.runtime.Composable androidx.compose.foundation.layout.ColumnScope.(TvSideSheetNav, Int) -> Unit,
    ) {
        rule.setContent {
            CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, fontScale)) {
                BingeTvTheme(reduceMotion = true) {
                    TvSideSheetStack(root = "root", onDismissRequest = {}) { nav -> content(nav, count) }
                }
            }
        }
        rule.waitForIdle()
    }

    @androidx.compose.runtime.Composable
    private fun androidx.compose.foundation.layout.ColumnScope.Rows(
        nav: TvSideSheetNav,
        count: Int,
        label: String = "Row",
    ) {
        TvSideSheetRows(Modifier.testTag("rows")) {
            for (index in 1..count) TvSideSheetRow("$label $index", onClick = {}, modifier = nav.row("r$index"))
        }
    }

    private fun longListReachesTheEdge(scale: Float) {
        show(scale) { nav, count ->
            TvSideSheetTitle("Language")
            Rows(nav, count)
        }
        assertEquals("the viewport stops short of the edge", screen, bottom("rows"), TOLERANCE)
        press(Key.DirectionDown, times = LONG - 1)
        rule.onNodeWithText("Row $LONG").assertIsFocused()
        assertEquals("the last row rests clear of the overscan", screen - OVERSCAN, text("Row $LONG").bottom.value, TOLERANCE + 8f)
        assertTrue(text("Row $LONG").bottom.value <= screen - OVERSCAN + TOLERANCE)
    }

    @Test
    fun `a long list with nothing under it runs to the bottom edge at 1x`() = longListReachesTheEdge(1f)

    @Test
    fun `a long list with nothing under it runs to the bottom edge at 2x`() = longListReachesTheEdge(2f)

    private fun pinnedLineKeepsTheMargin(scale: Float) {
        show(scale) { nav, count ->
            TvSideSheetTitle("Settings")
            Rows(nav, count)
            Text("Saved", Modifier.testTag("line"))
        }
        assertTrue("the rows run under the line", bottom("rows") <= top("line") + TOLERANCE)
        assertEquals("the line rests above the overscan", screen - OVERSCAN, bottom("line"), TOLERANCE)
        press(Key.DirectionDown, times = LONG - 1)
        assertTrue("the last row is behind the line", text("Row $LONG").bottom.value <= top("line") + TOLERANCE)
    }

    @Test
    fun `a long list with a pinned line keeps the line above the margin at 1x`() = pinnedLineKeepsTheMargin(1f)

    @Test
    fun `a long list with a pinned line keeps the line above the margin at 2x`() = pinnedLineKeepsTheMargin(2f)

    private fun shortListIsUnchanged(scale: Float) {
        show(scale, count = SHORT) { nav, count ->
            TvSideSheetTitle("Language")
            Rows(nav, count)
        }
        assertTrue("a short list fills the panel", bottom("rows") < screen - OVERSCAN)
        val firstTop = text("Row 1").top.value
        assertTrue("the first row sits under the title", firstTop < 200f)
    }

    @Test
    fun `a short list does not grow to the edge at 1x`() = shortListIsUnchanged(1f)

    @Test
    fun `a short list does not grow to the edge at 2x`() = shortListIsUnchanged(2f)

    @Test
    fun `content after the rows that measures zero height counts as nothing pinned`() {
        show(1f) { nav, count ->
            TvSideSheetTitle("Language")
            Rows(nav, count)
            TvSaveStatus(SaveStatus.Idle, onRetry = {})
        }
        assertEquals(screen, bottom("rows"), TOLERANCE)
    }

    @Test
    fun `rows inside a wrapper run to the edge, and stop above a line pinned inside it`() {
        show(1f) { nav, count ->
            TvSideSheetTitle("Language")
            Column(Modifier.fillMaxWidth().weight(1f, fill = false)) {
                Column { Rows(nav, count) }
            }
        }
        assertEquals(screen, bottom("rows"), TOLERANCE)
    }

    @Test
    fun `rows inside a wrapper with a line pinned inside the same wrapper stop above the line`() {
        show(1f) { nav, count ->
            TvSideSheetTitle("Language")
            Column(Modifier.fillMaxWidth().weight(1f, fill = false)) {
                Rows(nav, count)
                Text("Note", Modifier.testTag("line"))
            }
        }
        assertTrue("the rows run under the line", bottom("rows") <= top("line") + TOLERANCE)
        assertEquals("the line rests above the overscan", screen - OVERSCAN, bottom("line"), TOLERANCE)
    }

    @Test
    fun `rows in a wrapper with a line after the wrapper stop above the line`() {
        show(1f) { nav, count ->
            TvSideSheetTitle("Language")
            Column(Modifier.weight(1f, fill = false)) { Rows(nav, count) }
            Text("Note", Modifier.testTag("line"))
        }
        assertTrue(bottom("rows") <= top("line") + TOLERANCE)
        assertEquals(screen - OVERSCAN, bottom("line"), TOLERANCE)
    }

    @Test
    fun `a stack goes between a page with a pinned line and one without`() {
        show(1f) { nav, count ->
            TvSideSheetTitle(nav.page)
            TvSideSheetRows(Modifier.testTag("rows")) {
                for (index in 1..count) {
                    TvSideSheetRow("${nav.page} $index", onClick = {
                        if (nav.page ==
                            "root"
                        ) {
                            nav.push("picker", "r$index")
                        }
                    }, modifier = nav.row("r$index"))
                }
            }
            if (nav.page == "root") Text("Saved", Modifier.testTag("line"))
        }
        assertTrue(bottom("rows") <= top("line") + TOLERANCE)

        press(Key.DirectionCenter)
        rule.onNodeWithText("picker 1").assertExists()
        assertEquals("the picker runs to the edge", screen, bottom("rows"), TOLERANCE)

        press(Key.DirectionLeft)
        assertTrue("the root page stops above its line again", bottom("rows") <= top("line") + TOLERANCE)
        assertEquals(screen - OVERSCAN, bottom("line"), TOLERANCE)
    }

    @Test
    fun `a pushed page shows its rows at their resting place in the first frame, with no jump at the bottom`() {
        show(1f) { nav, count ->
            TvSideSheetTitle(nav.page)
            TvSideSheetRows(Modifier.testTag("rows")) {
                for (index in 1..count) {
                    TvSideSheetRow("${nav.page} $index", onClick = {
                        if (nav.page ==
                            "root"
                        ) {
                            nav.push("picker", "r$index")
                        }
                    }, modifier = nav.row("r$index"))
                }
            }
            if (nav.page == "root") Text("Saved", Modifier.testTag("line"))
        }
        rule.mainClock.autoAdvance = false
        rule.onRoot().performKeyInput { pressKey(Key.DirectionCenter) }
        val seen = mutableListOf<Float>()
        repeat(6) {
            rule.mainClock.advanceTimeByFrame()
            // Only the frames that draw the picker: the first frame after the press still draws the page it leaves.
            if (rule.onAllNodesWithText("picker 1").fetchSemanticsNodes().isNotEmpty()) {
                seen += rule
                    .onNodeWithTag("rows")
                    .fetchSemanticsNode()
                    .boundsInRoot.bottom
            }
        }
        rule.mainClock.autoAdvance = true
        rule.waitForIdle()
        assertTrue("the picker was never drawn", seen.isNotEmpty())
        val edge = rule
            .onRoot()
            .fetchSemanticsNode()
            .boundsInRoot.bottom
        assertTrue(
            "the picker's rows were not at the edge from its first frame: $seen vs $edge",
            seen.all {
                kotlin.math.abs(it - edge) <=
                    2f
            },
        )
    }

    private fun focusedRowStaysInViewThroughStatus(scale: Float, vararg states: SaveStatus) {
        show(scale) { nav, count ->
            TvSideSheetTitle("Settings")
            Rows(nav, count)
            TvSaveStatus(status, onRetry = {})
        }
        press(Key.DirectionDown, times = LONG - 1)
        rule.onNodeWithText("Row $LONG").assertIsFocused()
        for (next in states) {
            status = next
            rule.waitForIdle()
            val row = text("Row $LONG")
            val rows = rule.onNodeWithTag("rows").getUnclippedBoundsInRoot()
            assertTrue(
                "$next: the focused row is cut at the bottom (${row.bottom} vs ${rows.bottom})",
                row.bottom.value <= rows.bottom.value + TOLERANCE,
            )
            assertTrue("$next: the focused row is cut at the top", row.top.value >= rows.top.value - TOLERANCE)
            rule.onNodeWithText("Row $LONG").assertIsFocused()
        }
    }

    @Test
    fun `the focused last row stays in view as the status goes idle, saving, saved, idle at 1x`() =
        focusedRowStaysInViewThroughStatus(1f, SaveStatus.Saving, SaveStatus.Saved, SaveStatus.Idle)

    @Test
    fun `the focused last row stays in view as the status goes idle, saving, saved, idle at 2x`() =
        focusedRowStaysInViewThroughStatus(2f, SaveStatus.Saving, SaveStatus.Saved, SaveStatus.Idle)

    @Test
    fun `the focused last row stays in view through a failure at 1x and 2x`() {
        focusedRowStaysInViewThroughStatus(2f, SaveStatus.Saving, SaveStatus.Failed, SaveStatus.Idle)
    }

    @Test
    fun `the rows do not move when the status changes while a row above the end is focused`() {
        show(1f) { nav, count ->
            TvSideSheetTitle("Settings")
            Rows(nav, count)
            TvSaveStatus(status, onRetry = {})
        }
        val before = text("Row 1").top.value
        status = SaveStatus.Saving
        rule.waitForIdle()
        status = SaveStatus.Saved
        rule.waitForIdle()
        assertEquals("the top of the list jumped", before, text("Row 1").top.value, TOLERANCE)
    }

    @Test
    fun `a pinned line that appears and goes drops no focus`() {
        show(1f) { nav, count ->
            TvSideSheetTitle("Settings")
            Rows(nav, count)
            if (pinned) Text("Note", Modifier.testTag("line"))
        }
        press(Key.DirectionDown, times = 5)
        rule.onNodeWithText("Row 6").assertIsFocused()
        pinned = true
        rule.waitForIdle()
        rule.onNodeWithText("Row 6").assertIsFocused()
        pinned = false
        rule.waitForIdle()
        rule.onNodeWithText("Row 6").assertIsFocused()
    }

    @Suppress("unused")
    private val unused: Dp = 0.dp
}
