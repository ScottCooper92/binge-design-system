package com.binge.designsystem.tv.template

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.input.key.Key
import com.binge.designsystem.testing.ShadowMeshSpecification
import com.binge.designsystem.testing.createTakeDownKeyboardComposeRule
import com.binge.designsystem.tv.focus.LocalTvShellArrival
import com.binge.designsystem.tv.focus.TvShellArrival
import com.binge.designsystem.tv.focus.rememberTvOverlayCloser
import com.binge.designsystem.tv.nav.LocalTvHostedAsOverlay
import com.binge.designsystem.tv.testing.LeanbackRule
import com.binge.designsystem.tv.testing.MainThreadImageLoaderRule
import com.binge.designsystem.tv.testing.pressFocused
import com.binge.designsystem.tv.theme.BingeTvTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

private const val COUNT = 3

private fun credit(row: String, index: Int) = TvHubItem(key = "$row$index", title = "Title $row$index", posterUrl = null, rating = null)

/**
 * A header-and-rows page (the person page here) ends a row that has `onSeeAll` in its See-all card, one step right of the last title:
 * OK opens it, a row without it is as it was, and a page rebuilt after the card opened another page lands back on the card, both as an
 * overlay and as a shell destination. A saveable state holder stands in for the nav entry decorator.
 */
@RunWith(RobolectricTestRunner::class)
@Config(
    sdk = [34],
    application = android.app.Application::class,
    qualifiers = "w960dp-h540dp-television-xhdpi",
    shadows = [ShadowMeshSpecification::class],
)
class TvHeaderRowsPageSeeAllTest {
    @get:Rule
    val composeTestRule = createTakeDownKeyboardComposeRule()

    @get:Rule
    val imageLoaderRule = MainThreadImageLoaderRule()

    @get:Rule
    val leanback = LeanbackRule()

    private val shown = mutableStateOf(true)
    private val clicked = mutableListOf<String>()
    private val seeAllOpened = mutableListOf<String>()

    @Test
    fun `the card sits one step right of the last title and OK opens it`() {
        setPage(overlay = true, seeAll = true)
        repeat(COUNT - 1) { composeTestRule.pressFocused(Key.DirectionRight) }
        composeTestRule.pressFocused(Key.DirectionCenter)
        assertEquals(listOf("movies${COUNT - 1}"), clicked)
        composeTestRule.pressFocused(Key.DirectionRight)
        composeTestRule.pressFocused(Key.DirectionCenter)
        assertEquals(listOf("movies"), seeAllOpened)
        assertEquals(1, clicked.size)
    }

    @Test
    fun `a row without See all stops at its last title`() {
        setPage(overlay = true, seeAll = false)
        repeat(COUNT + 2) { composeTestRule.pressFocused(Key.DirectionRight) }
        composeTestRule.pressFocused(Key.DirectionCenter)
        assertEquals(listOf("movies${COUNT - 1}"), clicked)
        assertEquals(emptyList<String>(), seeAllOpened)
    }

    @Test
    fun `back to a page in an overlay returns to the card`() = returnsToTheCard(overlay = true)

    @Test
    fun `back to a page in a shell returns to the card`() = returnsToTheCard(overlay = false)

    private fun returnsToTheCard(overlay: Boolean) {
        setPage(overlay = overlay, seeAll = true)
        repeat(COUNT) { composeTestRule.pressFocused(Key.DirectionRight) }
        composeTestRule.pressFocused(Key.DirectionCenter)
        assertEquals(listOf("movies"), seeAllOpened)

        shown.value = false
        composeTestRule.waitForIdle()
        show()

        composeTestRule.pressFocused(Key.DirectionCenter)
        assertEquals(listOf("movies", "movies"), seeAllOpened)
        assertEquals(emptyList<String>(), clicked)
    }

    private var arrival: TvShellArrival? = null

    /** A shell destination is offered focus by the shell: arm its arrival as a tab switch or a pop does. */
    private fun show() {
        arrival?.arm()
        shown.value = true
        composeTestRule.waitForIdle()
    }

    private fun setPage(overlay: Boolean, seeAll: Boolean) {
        val row = TvHubRow(
            key = "movies",
            title = "Movies",
            items = List(COUNT) { credit("movies", it) },
            onSeeAll = { seeAllOpened += "movies" }.takeIf { seeAll },
            seeAllLabel = "See all",
        )
        arrival = if (overlay) null else TvShellArrival()
        shown.value = false
        composeTestRule.setContent {
            CompositionLocalProvider(LocalTvHostedAsOverlay provides overlay, LocalTvShellArrival provides arrival) {
                BingeTvTheme(reduceMotion = true) {
                    Column {
                        val holder = rememberSaveableStateHolder()
                        if (shown.value) {
                            holder.SaveableStateProvider("page") {
                                val closer = rememberTvOverlayCloser(restoreTo = null) {}
                                TvPersonPage(
                                    state = TvPersonPageState.Ready(TvPersonProfile("Person", biography = null), listOf(row), ""),
                                    closer = closer,
                                    extras = { null },
                                    onNeedExtras = {},
                                    onCreditClick = { _, _, item -> clicked += item.key },
                                )
                            }
                        }
                    }
                }
            }
        }
        composeTestRule.waitForIdle()
        show()
    }
}
