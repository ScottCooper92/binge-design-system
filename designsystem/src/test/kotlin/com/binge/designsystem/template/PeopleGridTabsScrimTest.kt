package com.binge.designsystem.template

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import com.binge.designsystem.preview.ScreenshotTheme
import com.binge.designsystem.testing.createTakeDownComposeRule
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * With more than one tab, a people grid that has scrolled passes under its tab row, and the row is backed by the page colour as the grid does:
 * nothing of a card shows between or around the tabs. Pixels are read back, so the graphics mode is native.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = android.app.Application::class, qualifiers = "w411dp-h891dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class PeopleGridTabsScrimTest {
    @get:Rule
    val rule = createTakeDownComposeRule()

    private var page = Color.Unspecified

    private val people = List(60) { PeopleGridPerson("p$it", "Person $it", "Role $it", photoUrl = null) }

    private fun show() {
        rule.setContent {
            ScreenshotTheme(modifier = Modifier.fillMaxSize()) {
                page = MaterialTheme.colorScheme.background
                PeopleGridScreen(
                    title = "Film",
                    tabs = listOf(
                        "Cast",
                        "Crew",
                    ).map { PeopleGridTab(it, PeopleGridState.Ready(listOf(PeopleGridSection("s", null, people)))) },
                    selectedTab = 0,
                    onTabChange = {},
                    onOpenPerson = {},
                    onRetry = {},
                )
            }
        }
        rule.waitForIdle()
    }

    /** The share of the tab row's pixels, clear of the two labels, that are not the page colour. */
    private fun unbackedShare(): Float {
        val density = rule.density.density
        val image = rule.onRoot().captureToImage().asAndroidBitmap()
        val labels = listOf("Cast", "Crew").map { rule.onNodeWithText(it).getBoundsInRoot() }
        val top = labels.minOf { it.top.value } - TAB_ROW_PAD_DP
        val bottom = labels.maxOf { it.bottom.value } + TAB_ROW_PAD_DP
        var off = 0
        var total = 0
        for (y in (top * density).toInt()..(bottom * density).toInt()) {
            for (x in 0 until image.width) {
                val dp = x / density
                if (labels.any { dp >= it.left.value - TAB_ROW_PAD_DP && dp <= it.right.value + TAB_ROW_PAD_DP }) continue
                total++
                if (image.getPixel(x, y) != page.toArgb()) off++
            }
        }
        return off.toFloat() / total
    }

    @Test
    fun `the tab row is backed by the page colour once the grid has scrolled under it`() {
        show()
        // The tabs' own divider and indicator are not the page colour, so the row at rest is the baseline.
        val rest = unbackedShare()
        repeat(3) { rule.onAllNodes(hasScrollAction()).onFirst().performTouchInput { swipeUp() } }
        rule.waitForIdle()
        assertEquals("a card that passed under the tabs shows through them", rest, unbackedShare(), SHARE_TOLERANCE)
    }

    private companion object {
        const val TAB_ROW_PAD_DP = 4f

        /** The scrim is not fully up on the tab row, so a little of a card still tints it: without the fix most of the row differs, with it a few percent. */
        const val SHARE_TOLERANCE = 0.1f
    }
}
