package com.binge.designsystem.tv.nav

import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.isFocusable
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import com.binge.designsystem.testing.createTakeDownKeyboardComposeRule
import com.binge.designsystem.tv.theme.BingeTvTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * The account menu opened [TvAccountMenuPlacement.OverAvatar] draws its header avatar on the very pixels the bar's avatar drew on.
 * Layout bounds are not enough: both boxes can share bounds while one centres the picture in the ring's padding and the other seats
 * it at the top start, which is a pixel apart wherever the padding leaves an odd remainder (2.625x, where 36 dp is 94.5 px). So this
 * compares integer pixel bounds, as drawing rounds them, and the rendered disc itself, at both anchors and at normal and doubled
 * fonts. One class per density: a density is a Robolectric qualifier and cannot change inside a test.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
abstract class TvAccountMenuAvatarPixelsTest {
    @get:Rule
    val composeTestRule = createTakeDownKeyboardComposeRule()

    @Test
    fun `at the start, the menu's avatar has the bar's pixel bounds`() = assertPixelBounds(TvAccountMenuAnchor.Start, 1f)

    @Test
    fun `at the start with a doubled font, the menu's avatar has the bar's pixel bounds`() =
        assertPixelBounds(TvAccountMenuAnchor.Start, 2f)

    @Test
    fun `at the end, the menu's avatar has the bar's pixel bounds`() = assertPixelBounds(TvAccountMenuAnchor.End, 1f)

    @Test
    fun `at the end with a doubled font, the menu's avatar has the bar's pixel bounds`() = assertPixelBounds(TvAccountMenuAnchor.End, 2f)

    @Test
    fun `at the start, the menu's avatar disc is drawn where the bar's was`() = assertDiscDrawnOnBars(TvAccountMenuAnchor.Start, 1f)

    @Test
    fun `at the start with a doubled font, the menu's avatar disc is drawn where the bar's was`() =
        assertDiscDrawnOnBars(TvAccountMenuAnchor.Start, 2f)

    @Test
    fun `at the end, the menu's avatar disc is drawn where the bar's was`() = assertDiscDrawnOnBars(TvAccountMenuAnchor.End, 1f)

    @Test
    fun `at the end with a doubled font, the menu's avatar disc is drawn where the bar's was`() =
        assertDiscDrawnOnBars(TvAccountMenuAnchor.End, 2f)

    /** The layout direction the bar is set in; the right-to-left class overrides it. */
    protected open val layoutDirection = LayoutDirection.Ltr

    private fun assertPixelBounds(anchor: TvAccountMenuAnchor, fontScale: Float) {
        setBar(anchor, fontScale)
        val bar = pixels(avatar().fetchSemanticsNode().boundsInRoot)
        openMenu()
        val header = pixels(composeTestRule.onNodeWithTag(ACCOUNT_HEADER_AVATAR_TAG).fetchSemanticsNode().boundsInRoot)
        assertEquals(bar, header)
    }

    /** The disc's own fill, found by its colour mid-radius, covers the same pixels closed and open: the rings and the panel are other colours. */
    private fun assertDiscDrawnOnBars(anchor: TvAccountMenuAnchor, fontScale: Float) {
        setBar(anchor, fontScale)
        val box = pixels(avatar().fetchSemanticsNode().boundsInRoot)
        val closed = composeTestRule.onRoot().captureToImage().toPixelMap()
        // A quarter in from the left, level with the middle: on the disc, clear of the initials.
        val fill = closed[box[0] + (box[2] - box[0]) / QUARTER, (box[1] + box[3]) / 2]
        openMenu()
        val open = composeTestRule.onRoot().captureToImage().toPixelMap()

        fun discBounds(map: androidx.compose.ui.graphics.PixelMap): List<Int> {
            val xs = mutableListOf<Int>()
            val ys = mutableListOf<Int>()
            for (x in box[0] - MARGIN until box[2] + MARGIN) {
                for (y in box[1] - MARGIN until box[3] + MARGIN) {
                    if (map[x, y] == fill) {
                        xs += x
                        ys += y
                    }
                }
            }
            assertTrue("no disc of $fill found around ${box.toList()}", xs.isNotEmpty())
            return listOf(xs.min(), ys.min(), xs.max(), ys.max())
        }
        assertEquals("the disc's pixel bounds, closed vs open", discBounds(closed), discBounds(open))
    }

    /** The pixel edges drawing rounds to: left, top, right, bottom. */
    private fun pixels(bounds: Rect) = listOf(bounds.left, bounds.top, bounds.right, bounds.bottom).map { Math.round(it) }

    private fun avatar() = composeTestRule.onNode(hasContentDescription("Account") and isFocusable())

    /** Entering the bar from outside lands on the selected tab, so the first request enters it and the second opens the menu. */
    private fun openMenu() {
        repeat(2) {
            avatar().requestFocus()
            composeTestRule.waitForIdle()
        }
    }

    private fun setBar(anchor: TvAccountMenuAnchor, fontScale: Float) {
        composeTestRule.setContent {
            val base = LocalDensity.current
            CompositionLocalProvider(
                LocalDensity provides Density(base.density, fontScale),
                LocalLayoutDirection provides layoutDirection,
            ) {
                BingeTvTheme(reduceMotion = true) {
                    val content = remember { FocusRequester() }
                    TvTopBarScaffold(
                        slots = TvTopBarSlots(
                            header = TvNavItem("account", "Account", Icons.Filled.Person, displayName = "Glurt"),
                            items = listOf(
                                TvNavItem("search", "Search", Icons.Filled.Search),
                                TvNavItem("movies", "Movies", Icons.Filled.Movie),
                            ),
                            footer = TvNavItem("settings", "Settings", Icons.Filled.Settings),
                        ),
                        selectedKey = "movies",
                        homeKey = "movies",
                        onSelect = {},
                        contentDepth = 0,
                        onGoHome = {},
                        overlayOpen = false,
                        contentFocusRequester = content,
                        accountRows = listOf(TvAccountMenuRow("lists", "My lists", Icons.Filled.Person, {})),
                        accountAnchor = anchor,
                        accountDetail = "glurt@example.com",
                        accountPlacement = TvAccountMenuPlacement.OverAvatar,
                        content = { Box(Modifier.fillMaxSize().focusRequester(content).focusable()) },
                    )
                }
            }
        }
        composeTestRule.waitForIdle()
    }

    private companion object {
        const val QUARTER = 4
        const val MARGIN = 4
    }
}

@Config(sdk = [34], application = android.app.Application::class, qualifiers = "w960dp-h540dp-television-xhdpi")
class TvAccountMenuAvatarPixelsXhdpiTest : TvAccountMenuAvatarPixelsTest()

/** 2.333x: the TV frames' density, where 36 dp is exactly 84 px and 52 dp is 121.33. */
@Config(sdk = [34], application = android.app.Application::class, qualifiers = "w1080dp-h608dp-television-373dpi")
class TvAccountMenuAvatarPixels2333Test : TvAccountMenuAvatarPixelsTest()

/** 2.625x: 36 dp is 94.5 px and the ring's padding leaves an odd pixel. */
@Config(sdk = [34], application = android.app.Application::class, qualifiers = "w960dp-h540dp-television-420dpi")
class TvAccountMenuAvatarPixels2625Test : TvAccountMenuAvatarPixelsTest()

/** 2.75x. */
@Config(sdk = [34], application = android.app.Application::class, qualifiers = "w960dp-h540dp-television-440dpi")
class TvAccountMenuAvatarPixels2750Test : TvAccountMenuAvatarPixelsTest()

/** 2.333x right to left: the density where the slot's remainder is odd, which mirroring used to put a pixel off. */
@Config(sdk = [34], application = android.app.Application::class, qualifiers = "w1080dp-h608dp-television-373dpi")
class TvAccountMenuAvatarPixels2333RtlTest : TvAccountMenuAvatarPixelsTest() {
    override val layoutDirection = LayoutDirection.Rtl
}
