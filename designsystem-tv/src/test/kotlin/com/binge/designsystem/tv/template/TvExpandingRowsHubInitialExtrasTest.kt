package com.binge.designsystem.tv.template

import android.app.Application
import androidx.compose.ui.test.onNodeWithText
import com.binge.designsystem.component.HeroItem
import com.binge.designsystem.testing.createTakeDownKeyboardComposeRule
import com.binge.designsystem.tv.testing.LeanbackRule
import com.binge.designsystem.tv.testing.MainThreadImageLoaderRule
import com.binge.designsystem.tv.theme.BingeTvTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** `initialExtras` is what a frame uses to show the hero's copy: it draws on the first composition, and a seeded title is never loaded. */
@Suppress("DEPRECATION")
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = Application::class, qualifiers = "w960dp-h540dp-television-xhdpi")
class TvExpandingRowsHubInitialExtrasTest {
    @get:Rule
    val composeTestRule = createTakeDownKeyboardComposeRule()

    @get:Rule
    val imageLoaderRule = MainThreadImageLoaderRule()

    @get:Rule
    val leanback = LeanbackRule()

    private val hero = HeroItem(id = 7, imageUrl = null, title = "Seeded hero", rating = 7f)

    @Test
    fun `a seeded hero draws its copy and is never loaded`() {
        val loaded = mutableListOf<String>()
        composeTestRule.setContent {
            BingeTvTheme {
                TvExpandingRowsHub(
                    rows = emptyList(),
                    onItemClick = {},
                    heroItems = listOf(hero),
                    heroExtras = {
                        loaded += it.title
                        null
                    },
                    initialExtras = mapOf("hero_7" to TvTitleExtras(logoUrl = null, certification = null, overview = "Seeded copy")),
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("Seeded copy").assertExists()
        assertEquals(emptyList<String>(), loaded)
    }

    @Test
    fun `an unseeded hero is still loaded`() {
        val loaded = mutableListOf<String>()
        composeTestRule.setContent {
            BingeTvTheme {
                TvExpandingRowsHub(
                    rows = emptyList(),
                    onItemClick = {},
                    heroItems = listOf(hero),
                    heroExtras = {
                        loaded += it.title
                        TvTitleExtras(logoUrl = null, certification = null, overview = "Loaded copy")
                    },
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("Loaded copy").assertExists()
        assertEquals(listOf("Seeded hero"), loaded)
    }
}
