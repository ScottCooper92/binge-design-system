package com.binge.designsystem.tv.template

import android.app.Application
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.unit.dp
import com.binge.designsystem.component.HeroItem
import com.binge.designsystem.testing.createTakeDownKeyboardComposeRule
import com.binge.designsystem.tv.testing.LeanbackRule
import com.binge.designsystem.tv.testing.MainThreadImageLoaderRule
import com.binge.designsystem.tv.theme.BingeTvTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** `heroPaused` holds the hub's hero like `overlayOpen` does, but never moves focus when it goes false. */
@Suppress("DEPRECATION")
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = Application::class, qualifiers = "w960dp-h540dp-television-xhdpi")
class TvExpandingRowsHubHeroPausedTest {
    @get:Rule
    val composeTestRule = createTakeDownKeyboardComposeRule()

    @get:Rule
    val imageLoaderRule = MainThreadImageLoaderRule()

    @get:Rule
    val leanback = LeanbackRule()

    private val paused = mutableStateOf(false)

    private fun setHub() {
        val heroes =
            listOf(
                HeroItem(id = 1, imageUrl = null, title = "First", rating = 7f),
                HeroItem(id = 2, imageUrl = null, title = "Second", rating = 7f),
            )
        composeTestRule.mainClock.autoAdvance = false
        composeTestRule.setContent {
            BingeTvTheme {
                Box {
                    TvExpandingRowsHub(
                        rows = emptyList(),
                        onItemClick = {},
                        heroItems = heroes,
                        heroExtras = { TvTitleExtras(logoUrl = null, certification = null, overview = "Shows ${it.title}") },
                        heroPaused = paused.value,
                    )
                    Box(Modifier.size(8.dp).testTag("outside").focusable())
                }
            }
        }
        composeTestRule.mainClock.advanceTimeBy(100)
    }

    // The clock is manual here, so tell the composition about the write and let it recompose before time moves on.
    private fun setPaused(value: Boolean) {
        paused.value = value
        Snapshot.sendApplyNotifications()
        composeTestRule.mainClock.advanceTimeByFrame()
    }

    private fun advance(millis: Long) = composeTestRule.mainClock.advanceTimeBy(millis)

    @Test
    fun `a paused hero holds across more than one interval, and resume advances after a whole one`() {
        setHub()
        setPaused(true)
        advance(20_000)
        composeTestRule.onNodeWithText("Shows First").assertExists()
        composeTestRule.onNodeWithText("Shows Second").assertDoesNotExist()

        setPaused(false)
        advance(7_000)
        composeTestRule.onNodeWithText("Shows Second").assertDoesNotExist()
        advance(1_500)
        composeTestRule.onNodeWithText("Shows Second").assertExists()
    }

    @Test
    fun `pausing and resuming does not move focus`() {
        setHub()
        composeTestRule.onNodeWithTag("outside").requestFocus()
        composeTestRule.onNodeWithTag("outside").assertIsFocused()

        setPaused(true)
        advance(1_000)
        setPaused(false)
        advance(1_000)

        composeTestRule.onNodeWithTag("outside").assertIsFocused()
    }
}
