package com.binge.designsystem.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.binge.designsystem.LocalPaneWidth
import com.binge.designsystem.testing.ShadowMeshSpecification
import com.binge.designsystem.testing.TestTheme
import com.binge.designsystem.testing.createTakeDownComposeRule
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

private const val SHORT = "A short blurb."
private const val LONG = "A long blurb that keeps going until it runs past the lines a card gives it, so this card is taller."

/** The backdrop card is one tap target, its cards in a row share a height, and a grid of them is counted by the width of the pane it sits in. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = android.app.Application::class, shadows = [ShadowMeshSpecification::class], qualifiers = "w1400dp-h900dp")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class BackdropResultCardTest {
    @get:Rule
    val rule = createTakeDownComposeRule()

    private fun result(i: Int, blurb: String) = MediaResult("k$i", MediaResultKind.Poster, null, "Name $i", blurb = blurb)

    private fun grid(
        paneWidth: Dp?,
        count: Int,
        onClick: (Int) -> Unit = {},
    ) = rule.setContent {
        TestTheme {
            CompositionLocalProvider(LocalPaneWidth provides paneWidth) {
                Box(Modifier.width(paneWidth ?: 1400.dp)) {
                    BackdropCardGrid(count, Modifier.fillMaxWidth()) { index, cell ->
                        BackdropResultCard(result(index, if (index == 0) SHORT else LONG), onClick = { onClick(index) }, modifier = cell)
                    }
                }
            }
        }
    }

    private fun top(index: Int): Float =
        rule
            .onAllNodesWithText("Name $index", useUnmergedTree = true)[0]
            .getUnclippedBoundsInRoot()
            .top.value

    @Test
    fun `a card is one tap target, and a tap on its text taps the card`() {
        var tapped = -1
        grid(paneWidth = 400.dp, count = 1, onClick = { tapped = it })

        assertEquals("one clickable node for the card", 1, rule.onAllNodes(hasClickAction()).fetchSemanticsNodes().size)
        rule.onNodeWithText("Name 0").performClick()
        assertEquals(0, tapped)
    }

    @Test
    fun `cards in a row share one height`() {
        grid(paneWidth = 700.dp, count = 2)

        val heights = (0..1).map { rule.onAllNodes(hasClickAction())[it].getUnclippedBoundsInRoot().let { b -> (b.bottom - b.top).value } }
        assertEquals("the short card is as tall as the long one", heights[0], heights[1], 0.5f)
    }

    @Test
    fun `a pane under 600dp holds one column`() {
        grid(paneWidth = 400.dp, count = 3)

        assertEquals("the second card is below the first", true, top(1) > top(0))
    }

    @Test
    fun `a 700dp pane in a wide window holds two columns`() {
        grid(paneWidth = 700.dp, count = 3)

        assertEquals("the second card is beside the first", top(0), top(1), 1.5f)
        assertEquals("the third is on the next row", true, top(2) > top(0))
    }

    @Test
    fun `a pane of 1300dp holds three columns`() {
        grid(paneWidth = 1300.dp, count = 4)

        assertEquals("the third is beside the first", top(0), top(2), 1.5f)
        assertEquals("the fourth is on the next row", true, top(3) > top(0))
    }
}
