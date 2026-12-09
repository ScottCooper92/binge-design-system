package com.binge.designsystem.template

import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeDown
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

/** The movie page reloads on a pull only when the app gave it an `onRefresh`, and the series page, which is built on it, does the same. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = android.app.Application::class, shadows = [ShadowMeshSpecification::class], qualifiers = "w412dp-h900dp")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class MediaDetailRefreshTest {
    @get:Rule
    val rule = createTakeDownComposeRule()

    private fun pullMovie(onRefresh: (() -> Unit)?) {
        rule.setContent {
            TestTheme {
                MovieDetailScreen(
                    state = DetailState.Content(MediaDetail(title = "A film", overview = "A synopsis.")),
                    callbacks = MediaDetailCallbacks(onBack = {}, onRefresh = onRefresh),
                )
            }
        }
        rule.onRoot().performTouchInput { swipeDown(startY = top, endY = bottom) }
        rule.waitForIdle()
    }

    @Test
    fun `a pull on the loaded movie page refreshes it`() {
        var refreshes = 0
        pullMovie { refreshes++ }
        assertEquals(1, refreshes)
    }

    @Test
    fun `without an onRefresh a pull does nothing`() {
        var refreshes = 0
        pullMovie(onRefresh = null)
        assertEquals(0, refreshes)
    }

    @Test
    fun `a pull on the loaded series page refreshes it`() {
        var refreshes = 0
        rule.setContent {
            TestTheme {
                SeriesDetailScreen(
                    state = DetailState.Content(MediaDetail(title = "A show", overview = "A synopsis.")),
                    series = null,
                    callbacks = MediaDetailCallbacks(onBack = {}, onRefresh = { refreshes++ }),
                    seriesCallbacks = SeriesDetailCallbacks(onSelectSeason = {}),
                )
            }
        }
        rule.onRoot().performTouchInput { swipeDown(startY = top, endY = bottom) }
        rule.waitForIdle()
        assertEquals(1, refreshes)
    }
}
