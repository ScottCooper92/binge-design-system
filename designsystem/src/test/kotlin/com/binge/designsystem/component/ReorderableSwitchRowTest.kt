package com.binge.designsystem.component

import androidx.compose.foundation.layout.Box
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

/** [ReorderableSwitchRow] gives the tap to the row or to the switch, and keeps the handle row's Move actions. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = android.app.Application::class)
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
    fun `a three line caption is not clipped at large font sizes`() {
        listOf(1.3f, 2.0f).forEach { scale ->
            val oneLine = captionHeight(scale, maxLines = 1)
            val threeLines = captionHeight(scale, maxLines = 3)
            assertTrue("wraps beyond the single line at $scale: $threeLines vs $oneLine", threeLines > oneLine)
        }
    }

    private fun captionHeight(fontScale: Float, maxLines: Int): Float {
        rule.setContent {
            val density = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(density.density, fontScale = fontScale)) {
                BingeExpressiveTheme(dynamicColor = false) {
                    Box(Modifier.width(320.dp)) {
                        ReorderableSwitchRow(
                            label = "Recently added",
                            caption = LONG_CAPTION,
                            checked = true,
                            onCheckedChange = {},
                            handleModifier = Modifier,
                            onMoveUp = {},
                            onMoveDown = {},
                            modifier = Modifier.testTag(ROW),
                            captionMaxLines = maxLines,
                        )
                    }
                }
            }
        }
        rule.waitForIdle()
        val caption = rule.onNodeWithText(LONG_CAPTION, substring = true)
        val visible = caption.getBoundsInRoot()
        val laidOut = caption.getUnclippedBoundsInRoot()
        val row = rule.onNodeWithTag(ROW).getUnclippedBoundsInRoot()
        assertEquals("no ancestor clips the caption at $fontScale", laidOut.height.value, visible.height.value, 0.5f)
        assertTrue("the caption ends inside the row at $fontScale: ${laidOut.bottom} vs ${row.bottom}", laidOut.bottom <= row.bottom)
        return laidOut.height.value
    }

    private companion object {
        const val ROW = "row"
        const val LONG_CAPTION =
            "Shows what arrived in your library this week, newest first, so a title you were waiting on is the first thing you " +
                "see when you open the home screen, and drops anything older than a month."
    }
}
