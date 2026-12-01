package com.binge.designsystem.tv.template

import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.test.onNodeWithText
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

/** The hero's timer holds while [autoAdvancePaused] and starts a whole interval again on resume. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = android.app.Application::class, qualifiers = "w960dp-h540dp-television-xhdpi")
class TvExpandingHeroAutoAdvanceTest {
    @get:Rule
    val composeTestRule = createTakeDownKeyboardComposeRule()

    @get:Rule
    val imageLoaderRule = MainThreadImageLoaderRule()

    @get:Rule
    val leanback = LeanbackRule()

    private val paused = mutableStateOf(false)

    private fun setHero() {
        val items = listOf(
            HeroItem(id = 1, imageUrl = null, title = "First", rating = 7f),
            HeroItem(id = 2, imageUrl = null, title = "Second", rating = 7f),
        )
        composeTestRule.mainClock.autoAdvance = false
        composeTestRule.setContent {
            BingeTvTheme {
                val extras =
                    remember { TvTitleExtrasCache { TvTitleExtras(logoUrl = null, certification = null, overview = "Shows ${it.title}") } }
                TvExpandingHero(
                    items = items,
                    heroKey = { "hero_${it.id}" },
                    extras = extras,
                    onItemClick = {},
                    onItemTapped = {},
                    autoAdvancePaused = paused.value,
                )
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

    // The state write reaches the composition on the next frame; step one before the clock jumps, or a long advance outruns it.
    private fun setPaused(value: Boolean) {
        paused.value = value
        composeTestRule.mainClock.advanceTimeByFrame()
    }

    @Test
    fun `it advances after an interval when nothing pauses it`() {
        setHero()
        composeTestRule.onNodeWithText("Shows First").assertExists()
        advance(8_500)
        composeTestRule.onNodeWithText("Shows Second").assertExists()
    }

    @Test
    fun `a pause holds the slide across more than one interval, and resume advances again`() {
        setHero()
        setPaused(true)
        advance(20_000)
        composeTestRule.onNodeWithText("Shows First").assertExists()
        composeTestRule.onNodeWithText("Shows Second").assertDoesNotExist()

        setPaused(false)
        advance(7_000)
        // A whole interval counts from the resume, not from the slide's start: no stale tick fires early.
        composeTestRule.onNodeWithText("Shows Second").assertDoesNotExist()
        advance(1_500)
        composeTestRule.onNodeWithText("Shows Second").assertExists()
    }

    @Test
    fun `pausing partway through an interval drops the pending tick`() {
        setHero()
        advance(7_000)
        setPaused(true)
        advance(2_000)
        composeTestRule.onNodeWithText("Shows Second").assertDoesNotExist()
    }
}
