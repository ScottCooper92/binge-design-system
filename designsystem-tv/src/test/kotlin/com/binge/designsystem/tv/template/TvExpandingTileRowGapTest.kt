package com.binge.designsystem.tv.template

import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.binge.designsystem.testing.createTakeDownKeyboardComposeRule
import com.binge.designsystem.tv.layout.TvLayoutAnchors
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
import org.robolectric.annotation.GraphicsMode
import com.binge.designsystem.tv.R as TvR

/**
 * An open row of tiles (genres, studios, networks) reserves nothing under its slot, loaded or pending, so the next row's heading follows at
 * the normal gap between rows; an open poster row still holds its details. Moving between poster and tile rows keeps focus on the right
 * row and settles the open row at the top of the pane, including a tile row that is last in the hub.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = android.app.Application::class, qualifiers = "w960dp-h540dp-television-xhdpi")
// Native graphics, because legacy graphics measures text at a pixel a character and the details would be the wrong height.
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class TvExpandingTileRowGapTest {
    @get:Rule
    val rule = createTakeDownKeyboardComposeRule()

    @get:Rule
    val imageLoaderRule = MainThreadImageLoaderRule()

    @get:Rule
    val leanback = LeanbackRule()

    private val opened = mutableListOf<String>()
    private var rowGap = 0f

    @Test
    fun `an open tile row is followed at the normal row gap at 1x`() = openTileRowGap(1f)

    @Test
    fun `an open tile row is followed at the normal row gap at the largest text size`() = openTileRowGap(LARGEST_FONT_SCALE)

    private fun openTileRowGap(fontScale: Float) {
        setHub(listOf(tiles("tiles"), posters("after")), fontScale)
        enter()
        assertEquals(rowGap, slotBottomToNextRow(0), TOLERANCE)
    }

    @Test
    fun `an open poster row still holds its details under the slot`() {
        setHub(listOf(posters("posters"), posters("after")))
        enter()
        assertTrue(slotBottomToNextRow(0) > rowGap + DETAILS_MIN_DP)
    }

    @Test
    fun `a pending tile row is followed at the normal row gap, and so is the same row open once its tiles land`() {
        setHub(listOf(pendingTiles("pending"), posters("after")))
        assertEquals(rowGap, bottomToNextTop(0), TOLERANCE)
    }

    @Test
    fun `a tile row that is last in the hub settles at the top of the pane`() {
        setHub(listOf(posters("posters"), tiles("tiles")))
        enter()
        rule.pressFocused(Key.DirectionDown)
        val hub = rule.onNodeWithTag(HUB).getUnclippedBoundsInRoot()
        val row = rule.onNodeWithTag(TvLayoutAnchors.hubRow(1)).getUnclippedBoundsInRoot()
        assertEquals(hub.top.value, row.top.value, TOLERANCE)
    }

    @Test
    fun `a tile row between two poster rows settles at the top going down, and focus returns to the right rows going up`() {
        setHub(listOf(posters("above"), tiles("tiles"), posters("below")))
        enter()
        rule.pressFocused(Key.DirectionDown)
        val hub = rule.onNodeWithTag(HUB).getUnclippedBoundsInRoot()
        val tileRow = rule.onNodeWithTag(TvLayoutAnchors.hubRow(1)).getUnclippedBoundsInRoot()
        assertEquals(hub.top.value, tileRow.top.value, TOLERANCE)
        rule.pressFocused(Key.DirectionCenter)
        rule.pressFocused(Key.DirectionDown)
        rule.pressFocused(Key.DirectionCenter)
        rule.pressFocused(Key.DirectionUp)
        rule.pressFocused(Key.DirectionCenter)
        rule.pressFocused(Key.DirectionUp)
        rule.pressFocused(Key.DirectionCenter)
        assertEquals(listOf("tiles_0", "below_0", "tiles_0", "above_0"), opened)
    }

    private fun slotBottomToNextRow(index: Int): Float {
        val slot = rule.onNodeWithTag(TvExpandingAnchors.OPEN_SLOT, useUnmergedTree = true).getUnclippedBoundsInRoot()
        val next = rule.onNodeWithTag(TvLayoutAnchors.hubRow(index + 1)).getUnclippedBoundsInRoot()
        return next.top.value - slot.bottom.value
    }

    private fun bottomToNextTop(index: Int): Float {
        val row = rule.onNodeWithTag(TvLayoutAnchors.hubRow(index)).getUnclippedBoundsInRoot()
        val next = rule.onNodeWithTag(TvLayoutAnchors.hubRow(index + 1)).getUnclippedBoundsInRoot()
        return next.top.value - row.bottom.value
    }

    private fun enter() {
        rule.onNodeWithTag(BAR).requestFocus()
        rule.waitForIdle()
        rule.pressFocused(Key.DirectionDown)
    }

    private fun setHub(rows: List<TvHubRow<TvHubItem>>, fontScale: Float = 1f) {
        rule.setContent {
            CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, fontScale = fontScale)) {
                BingeTvTheme(reduceMotion = true) {
                    rowGap = dimensionResource(TvR.dimen.tv_immersive_row_gap).value
                    Column {
                        Box(Modifier.testTag(BAR).size(BAR_SIZE).focusable())
                        Box(Modifier.testTag(HUB).fillMaxSize()) {
                            TvExpandingRowsHub(
                                rows = rows,
                                onItemClick = {},
                                onRowItemClick = { _, item -> opened += item.key },
                            )
                        }
                    }
                }
            }
        }
        rule.waitForIdle()
    }

    private fun item(prefix: String, index: Int) =
        TvHubItem(
            key = "${prefix}_$index",
            title = "$prefix $index",
            posterUrl = null,
            rating = null,
            year = "2024",
            overview = "A synopsis.",
        )

    private fun posters(key: String) = TvHubRow(key = key, title = key, items = List(COUNT) { item(key, it) })

    private fun tiles(key: String) = TvHubRow(key = key, title = key, items = List(COUNT) { item(key, it) }, tiles = true)

    private fun pendingTiles(key: String) = TvHubRow<TvHubItem>(key = key, title = key, items = emptyList(), isLoading = true, tiles = true)

    private companion object {
        const val BAR = "bar"
        const val HUB = "hub"
        const val COUNT = 4
        const val LARGEST_FONT_SCALE = 2f
        const val TOLERANCE = 1f
        const val DETAILS_MIN_DP = 40f
        val BAR_SIZE = 20.dp
    }
}
