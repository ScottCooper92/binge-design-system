package com.binge.designsystem.tv.template

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp
import com.binge.designsystem.testing.createTakeDownKeyboardComposeRule
import com.binge.designsystem.tv.component.TvDetailProviderFilter
import com.binge.designsystem.tv.component.TvDetailProvidersSection
import com.binge.designsystem.tv.testing.LeanbackRule
import com.binge.designsystem.tv.testing.MainThreadImageLoaderRule
import com.binge.designsystem.tv.theme.BingeTvTheme
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import com.binge.designsystem.tv.R as TvR

private val FILL = Color.Red

/**
 * The fade at the top of a detail tab's content follows the content's own scroll: none at rest, so a first item's focus ring and a
 * headerless section sit clear of it, and its full height once the content has passed under the tabs. A tab whose content never scrolls
 * vertically has none. Read from the pixels the content box draws, over content that fills it with one opaque colour.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = android.app.Application::class, qualifiers = "w960dp-h540dp-television-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class TvTopFadeTest {
    @get:Rule
    val composeTestRule = createTakeDownKeyboardComposeRule()

    @get:Rule
    val imageLoaderRule = MainThreadImageLoaderRule()

    @get:Rule
    val leanback = LeanbackRule()

    private var fadePx = 0
    private var fadeAtRest: Float? = null
    private lateinit var scroll: androidx.compose.foundation.ScrollState

    private val title = TvDetailTitle(
        title = "Title",
        logoUrl = null,
        backdropUrl = null,
        overview = "Overview.",
        genres = emptyList(),
        facts = emptyList(),
        rating = null,
        certification = null,
    )

    private fun page(content: @Composable () -> Unit) {
        composeTestRule.setContent {
            BingeTvTheme(reduceMotion = true) {
                fadePx = with(LocalDensity.current) { dimensionResource(TvR.dimen.tv_detail_top_fade).roundToPx() }
                TvTitleDetailPage(
                    title = title,
                    tabs = listOf(TvDetailTab("tab", "Tab", content)),
                    actionsFocus = androidx.compose.runtime.remember { FocusRequester() },
                    hasActions = false,
                    initialExpanded = true,
                    initialTabKey = "tab",
                    actions = {},
                )
            }
        }
        composeTestRule.waitForIdle()
    }

    private fun pixel(y: Int): Int {
        val image = composeTestRule.onNodeWithTag(TV_DETAIL_TAB_CONTENT_TAG).captureToImage().asAndroidBitmap()
        return image.getPixel(image.width / 2, y)
    }

    private fun isFill(argb: Int) = argb == FILL.toArgb()

    @Composable
    private fun ScrollingBody() {
        scroll = rememberScrollState()
        TvTopFadeSource { scroll.value.toFloat() }
        Column(Modifier.fillMaxSize().verticalScroll(scroll)) { Box(Modifier.fillMaxWidth().height(2000.dp).background(FILL)) }
    }

    @Test
    fun `content that never scrolls has no fade`() {
        page { Box(Modifier.fillMaxSize().background(FILL)) }
        assertTrue(isFill(pixel(0)))
        assertTrue(isFill(pixel(1)))
    }

    @Test
    fun `at rest a scrolling tab has no fade`() {
        page { ScrollingBody() }
        assertEquals(0, scroll.value)
        assertTrue("the first row of pixels is faded at rest", isFill(pixel(0)))
        assertTrue(isFill(pixel(fadePx / 2)))
    }

    @Test
    fun `scrolled past the fade the top is faded and the content below it is whole`() {
        page { ScrollingBody() }
        runBlocking { scroll.scrollTo(fadePx * 4) }
        composeTestRule.waitForIdle()
        assertTrue("the top row is not faded once scrolled", !isFill(pixel(0)))
        assertTrue("the content below the fade is faded", isFill(pixel(fadePx + 8)))
    }

    @Test
    fun `scrolled part of the way the fade is as tall as the scroll`() {
        page { ScrollingBody() }
        runBlocking { scroll.scrollTo(fadePx / 2) }
        composeTestRule.waitForIdle()
        assertTrue("the top row is not faded", !isFill(pixel(0)))
        assertTrue("the fade is taller than the scroll", isFill(pixel(fadePx / 2 + 4)))
    }

    @Test
    fun `back at rest the fade is gone again`() {
        page { ScrollingBody() }
        runBlocking { scroll.scrollTo(fadePx * 4) }
        composeTestRule.waitForIdle()
        runBlocking { scroll.scrollTo(0) }
        composeTestRule.waitForIdle()
        assertTrue(isFill(pixel(0)))
    }

    @Test
    fun `a carousel tab and a headerless section report no scroll, so the fade is none at rest`() {
        page {
            Column {
                Probe()
                TvDetailCast(
                    people = List(4) {
                        TvCastCell(key = "p$it", name = "Person $it", role = "Role", profileUrl = null)
                    },
                    onCastClick = {},
                    initialFocused = true,
                )
                TvDetailProvidersSection(header = null, filters = listOf(TvDetailProviderFilter("stream", "Stream", emptyList())))
            }
        }
        assertEquals(0f, fadeAtRest)
    }

    @Composable
    private fun Probe() {
        val state = LocalTvTopFade.current
        fadeAtRest = state?.scrolledPx()
    }
}
