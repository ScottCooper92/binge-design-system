package com.binge.designsystem.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.DpRect
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.height
import com.binge.designsystem.testing.createTakeDownComposeRule
import com.binge.designsystem.theme.BingeExpressiveTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** [ReorderableSwitchRow] gives the tap to the row or to the switch, and keeps the handle row's Move actions. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], application = android.app.Application::class)
// The caption wraps, and legacy graphics measures text at one pixel per character and never wraps it.
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class ReorderableSwitchRowTest {
    @get:Rule
    val rule = createTakeDownComposeRule()

    private fun show(
        onClick: (() -> Unit)?,
        onToggle: (Boolean) -> Unit,
        onMoveUp: (() -> Unit)? = null,
    ) {
        rule.setContent {
            BingeExpressiveTheme(dynamicColor = false) {
                ReorderableSwitchRow(
                    label = "Upcoming",
                    checked = false,
                    onCheckedChange = onToggle,
                    handleModifier = Modifier,
                    onMoveUp = onMoveUp,
                    onMoveDown = {},
                    onClick = onClick,
                )
            }
        }
    }

    @Test
    fun `without onClick a tap on the row toggles`() {
        val toggled = mutableListOf<Boolean>()
        show(onClick = null, onToggle = { toggled += it })

        rule.onNodeWithText("Upcoming").performClick()

        assertEquals(listOf(true), toggled)
    }

    @Test
    fun `with onClick a tap on the row opens it and does not toggle`() {
        var opened = 0
        val toggled = mutableListOf<Boolean>()
        show(onClick = { opened++ }, onToggle = { toggled += it })

        rule.onNodeWithText("Upcoming").performClick()

        assertEquals(1, opened)
        assertEquals(emptyList<Boolean>(), toggled)
    }

    @Test
    fun `the move actions follow the callbacks`() {
        show(onClick = null, onToggle = {}, onMoveUp = null)

        rule.onNodeWithText("Upcoming").assert(
            SemanticsMatcher("only Move down is offered") {
                val actions = it.config.getOrNull(SemanticsActions.CustomActions)
                assertNotNull(actions)
                actions?.size == 1
            },
        )
    }

    /**
     * A caption allowed three lines wraps and is not cut: its visible bounds equal its laid-out bounds (no parent clips it) and it
     * ends inside the row, at 1.3x and 2x font. With the default of one line it stays a single line, shorter than the wrapped one.
     */
    @Test
    fun `a three line caption is not clipped at 1_3x font`() = assertWrappedNotClipped(1.3f)

    @Test
    fun `a three line caption is not clipped at 2x font`() = assertWrappedNotClipped(2.0f)

    private fun assertWrappedNotClipped(fontScale: Float) {
        rule.setContent {
            val density = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(density.density, fontScale = fontScale)) {
                BingeExpressiveTheme(dynamicColor = false) {
                    Column(Modifier.width(320.dp)) {
                        listOf(ONE to 1, THREE to 3).forEach { (tag, lines) ->
                            ReorderableSwitchRow(
                                label = "Recently added",
                                caption = "$tag: $LONG_CAPTION",
                                checked = true,
                                onCheckedChange = {},
                                handleModifier = Modifier,
                                onMoveUp = {},
                                onMoveDown = {},
                                modifier = Modifier.testTag(tag),
                                captionMaxLines = lines,
                            )
                        }
                    }
                }
            }
        }
        rule.waitForIdle()
        val one = captionBounds(ONE, fontScale)
        val three = captionBounds(THREE, fontScale)
        assertTrue("wraps beyond the single line at $fontScale: ${three.height.value} vs ${one.height.value}", three.height > one.height)
    }

    /** The caption's laid-out bounds, after checking nothing clips them and that they end inside their row. */
    private fun captionBounds(tag: String, fontScale: Float): DpRect {
        val caption = rule.onNodeWithText("$tag:", substring = true, useUnmergedTree = true)
        val visible = caption.getBoundsInRoot()
        val laidOut = caption.getUnclippedBoundsInRoot()
        val row = rule.onNodeWithTag(tag).getUnclippedBoundsInRoot()
        assertEquals("no ancestor clips the $tag caption at $fontScale", laidOut.height.value, visible.height.value, 0.5f)
        assertTrue("the $tag caption ends inside its row at $fontScale: ${laidOut.bottom} vs ${row.bottom}", laidOut.bottom <= row.bottom)
        return laidOut
    }

    private companion object {
        const val ONE = "One"
        const val THREE = "Three"
        const val LONG_CAPTION =
            "Shows what arrived in your library this week, newest first, so a title you were waiting on is the first thing you " +
                "see when you open the home screen, and drops anything older than a month."
    }
}
