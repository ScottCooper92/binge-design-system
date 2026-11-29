package com.binge.designsystem.tv.template

import android.app.Application
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp
import com.binge.designsystem.testing.createTakeDownKeyboardComposeRule
import com.binge.designsystem.tv.layout.TvLayoutAnchors
import com.binge.designsystem.tv.testing.LeanbackRule
import com.binge.designsystem.tv.theme.BingeTvTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * The hero's default key is a lazy item key beside the app's own section keys. A section keyed with the plain word
 * "hero" must lay out beside a default-keyed hero and not crash the list as a duplicate.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = Application::class, qualifiers = "w960dp-h540dp-television-xhdpi")
class TvDetailPageHeroKeyTest {
    @get:Rule(order = 0)
    val leanback = LeanbackRule()

    @get:Rule(order = 1)
    val composeTestRule = createTakeDownKeyboardComposeRule()

    @Test
    fun `the default hero key is under the reserved prefix`() {
        assertTrue(TvLayoutAnchors.HERO_KEY.startsWith("binge:"))
    }

    @Test
    fun `a section keyed hero lays out beside a default-keyed hero without crashing`() {
        composeTestRule.setContent {
            BingeTvTheme {
                TvDetailPage {
                    hero { Box(Modifier.size(width = 320.dp, height = 96.dp).testTag("hero")) }
                    section("hero") { Box(Modifier.size(width = 320.dp, height = 96.dp).testTag("section")) }
                }
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("hero").assertExists()
        composeTestRule.onNodeWithTag("section").assertExists()
    }
}
