package com.binge.designsystem.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.height
import androidx.compose.ui.unit.width
import androidx.test.platform.app.InstrumentationRegistry
import com.binge.designsystem.CARD_ASPECT_RATIO
import com.binge.designsystem.R
import com.binge.designsystem.testing.TestTheme
import com.binge.designsystem.testing.assertNoTextClipped
import com.binge.designsystem.testing.createTakeDownComposeRule
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = android.app.Application::class, qualifiers = "w412dp-h8000dp")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class MediaResultRowBlurbWrapTest {
    @get:Rule
    val rule = createTakeDownComposeRule()

    private val words = "A quiet lighthouse keeper finds a chart that does not match any coast he has sailed, and follows it north"
    private val long = List(8) { words }.joinToString(" ")
    private val medium = List(2) { words }.joinToString(" ")
    private val short = "A lighthouse keeper."

    private fun result(
        blurb: String,
        rating: Float? = null,
        meta: String? = null,
    ) = MediaResult("k", MediaResultKind.Poster, null, "Northern Lights", rating = rating, meta = meta, blurb = blurb)

    private fun show(
        fontScale: Float = 1f,
        direction: LayoutDirection = LayoutDirection.Ltr,
        content: @Composable () -> Unit,
    ) {
        rule.setContent {
            val density = LocalDensity.current
            CompositionLocalProvider(
                LocalDensity provides Density(density.density, fontScale = fontScale),
                LocalLayoutDirection provides direction,
            ) {
                TestTheme { Box(Modifier.width(412.dp)) { content() } }
            }
        }
        rule.waitForIdle()
    }

    private fun showRow(
        r: MediaResult,
        wrap: Boolean,
        fontScale: Float = 1f,
        direction: LayoutDirection = LayoutDirection.Ltr,
    ) = show(fontScale, direction) {
        MediaResultRow(r, onClick = {}, modifier = Modifier.testTag("row"), blurbWrapsBelowPicture = wrap)
    }

    /** The text nodes of the blurb: one per part, unmerged, in reading order. */
    private fun parts(blurb: String): List<SemanticsNode> =
        rule
            .onAllNodes(
                SemanticsMatcher("blurb part") { n ->
                    val t = n.config
                        .getOrNull(SemanticsProperties.Text)
                        ?.joinToString("") { it.text }
                        .orEmpty()
                    t.isNotEmpty() && t != blurb && blurb.replace("…", "").startsWithOrContains(t)
                },
                useUnmergedTree = true,
            ).fetchSemanticsNodes()
            .sortedBy { it.boundsInRoot.top }

    private fun String.startsWithOrContains(part: String) = replace(Regex("\\s+"), " ").contains(part.trimEnd('…').trim().take(20))

    private fun lineCount(node: SemanticsNode): Int {
        val out = mutableListOf<TextLayoutResult>()
        node.config[SemanticsActions.GetTextLayoutResult].action?.invoke(out)
        return out.first().lineCount
    }

    private val posterWidthPx get() = res(R.dimen.list_row_poster_width)
    private val padPx get() = res(R.dimen.list_row_padding)

    private fun res(id: Int) =
        InstrumentationRegistry
            .getInstrumentation()
            .targetContext.resources
            .getDimension(id)

    @Test
    fun `lines below the poster start at the poster's start edge and clear its bottom`() {
        showRow(result(long), wrap = true)
        val p = parts(long)
        assertEquals("two parts", 2, p.size)
        val posterBottom = padPx + posterWidthPx / CARD_ASPECT_RATIO
        assertEquals(padPx, p[1].boundsInRoot.left, 1f)
        assertTrue("below the poster", p[1].boundsInRoot.top >= posterBottom)
        assertTrue("first part sits beside the poster", p[0].boundsInRoot.left > padPx + posterWidthPx)
    }

    @Test
    fun `the paragraph ends in an ellipsis at the limit and no word is split`() {
        showRow(result(long), wrap = true)
        val p = parts(long)
        assertEquals(8, p.sumOf { lineCount(it) })
        val joined = p.joinToString(" ") { it.config[SemanticsProperties.Text].joinToString("") { a -> a.text } }
        val kept = joined.trimEnd('…').trim().split(" ")
        assertEquals(long.split(" ").take(kept.size), kept)
    }

    @Test
    fun `a blurb that fits is read as one text`() {
        showRow(result(medium), wrap = true)
        rule.onAllNodes(hasText(medium)).assertCountEquals(1)
    }

    @Test
    fun `a short blurb takes no extra room`() {
        var wrap by mutableStateOf(true)
        show { MediaResultRow(result(short), onClick = {}, modifier = Modifier.testTag("row"), blurbWrapsBelowPicture = wrap) }
        val wrapped = rule
            .onNodeWithTag("row")
            .getUnclippedBoundsInRoot()
            .height.value
        wrap = false
        rule.waitForIdle()
        assertEquals(
            rule
                .onNodeWithTag("row")
                .getUnclippedBoundsInRoot()
                .height.value,
            wrapped,
            0.6f,
        )
    }

    @Test
    fun `the default row stays at three lines beside the picture`() {
        showRow(result(long), wrap = false)
        val t = rule.onAllNodes(hasText(long.take(20), substring = true), useUnmergedTree = true).fetchSemanticsNodes().single()
        assertEquals(3, lineCount(t))
    }

    @Test
    fun `nothing is clipped at 1_3x font`() {
        showRow(result(long, rating = 8.4f, meta = "Adventure"), wrap = true, fontScale = 1.3f)
        assertTrue(rule.assertNoTextClipped() >= 2)
    }

    @Test
    fun `nothing is clipped at 2x font`() {
        showRow(result(long, rating = 8.4f, meta = "Adventure"), wrap = true, fontScale = 2f)
        assertTrue(rule.assertNoTextClipped() >= 2)
    }

    @Test
    fun `in right to left the lines below start at the poster's start edge`() {
        showRow(result(long), wrap = true, direction = LayoutDirection.Rtl)
        val p = parts(long)
        assertEquals(2, p.size)
        assertEquals(412f * rule.density.density - padPx, p[1].boundsInRoot.right, 1f)
    }

    @Test
    fun `the rating's star lines up with the title`() {
        showRow(result(short, rating = 8.4f), wrap = false)
        val title = rule.onAllNodes(hasText("Northern Lights"), useUnmergedTree = true).fetchSemanticsNodes().single()
        val rating = rule.onAllNodes(hasText("8.4"), useUnmergedTree = true).fetchSemanticsNodes().single()
        val star = res(R.dimen.rating_chip_star_size) + res(R.dimen.rating_chip_star_spacing)
        assertEquals(title.boundsInRoot.left + star, rating.boundsInRoot.left, 1f)
    }

    private fun skeletonMatchesLoaded(scale: Float) {
        var loaded by mutableStateOf(true)
        show(scale) {
            if (loaded) {
                MediaResultRow(result(long, rating = 8.4f, meta = "Adventure"), onClick = {
                }, modifier = Modifier.testTag("row"), blurbWrapsBelowPicture = true)
            } else {
                MediaResultRowSkeleton(
                    modifier = Modifier.testTag("row"),
                    blurbLines = 8,
                    blurbWrapsBelowPicture = true,
                    expectedMeta = "Adventure",
                )
            }
        }
        val row = rule.onNodeWithTag("row").getUnclippedBoundsInRoot()
        loaded = false
        rule.waitForIdle()
        val skeleton = rule.onNodeWithTag("row").getUnclippedBoundsInRoot()
        assertEquals(row.height.value, skeleton.height.value, 1.5f)
        assertEquals(row.top.value, skeleton.top.value, 0.6f)
        assertEquals(row.width.value, skeleton.width.value, 0.6f)
    }

    @Test
    fun `the skeleton is as tall as a row whose blurb runs to the limit at 1x`() = skeletonMatchesLoaded(1f)

    @Test
    fun `the skeleton is as tall as a row whose blurb runs to the limit at 2x`() = skeletonMatchesLoaded(2f)
}
