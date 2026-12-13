package com.binge.designsystem.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.binge.designsystem.testing.ShadowMeshSpecification
import com.binge.designsystem.testing.TestTheme
import com.binge.designsystem.testing.assertNoTextClipped
import com.binge.designsystem.testing.createTakeDownComposeRule
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** The hero's meta line wraps up to four lines and is cut only after that. */
@RunWith(RobolectricTestRunner::class)
@Config(
    sdk = [34],
    application = android.app.Application::class,
    shadows = [ShadowMeshSpecification::class],
    qualifiers = "w412dp-h8000dp",
)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class DetailHeroMetaWrapTest {
    @get:Rule
    val rule = createTakeDownComposeRule()

    private val meta = "4 films · 1999–2027 · Science Fiction, Adventure · ★ 7.4 · 1 to request"

    private fun show(fontScale: Float) {
        rule.setContent {
            val density = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(density.density, fontScale = fontScale)) {
                TestTheme {
                    Box(Modifier.width(412.dp).testTag("hero")) {
                        DetailHero(title = "Title", backdropUrl = null, tagline = null, metaText = meta, onBack = {})
                    }
                }
            }
        }
        rule.waitForIdle()
    }

    private fun metaLayout(): TextLayoutResult {
        val node: SemanticsNode = rule.onAllNodes(hasText(meta), useUnmergedTree = true).fetchSemanticsNodes().single()
        val out = mutableListOf<TextLayoutResult>()
        node.config[SemanticsActions.GetTextLayoutResult].action?.invoke(out)
        return out.first()
    }

    private fun assertWholeAndInside() {
        val layout = metaLayout()
        assertFalse("the meta line is cut", layout.hasVisualOverflow)
        assertTrue("at most four lines, got ${layout.lineCount}", layout.lineCount <= 4)
        val heroNode = rule.onNodeWithTag("hero").fetchSemanticsNode()
        val hero = heroNode.boundsInRoot
        val textNode = rule.onAllNodes(hasText(meta), useUnmergedTree = true).fetchSemanticsNodes().single()
        val text = textNode.boundsInRoot
        assertTrue("the meta line sits inside the hero", text.top >= hero.top && text.bottom <= hero.bottom)
        rule.assertNoTextClipped()
    }

    @Test
    fun `a long meta line is whole at 1x`() {
        show(1f)
        assertWholeAndInside()
    }

    @Test
    fun `a long meta line is whole at 1_3x`() {
        show(1.3f)
        assertWholeAndInside()
    }

    @Test
    fun `a long meta line is whole at 2x`() {
        show(2f)
        assertWholeAndInside()
        assertTrue("wraps past two lines at 2x", metaLayout().lineCount > 2)
    }
}
