package com.binge.designsystem.tv.nav

import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.isFocusable
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.requestFocus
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
 * [TvTopBarScaffold]'s accountPlacement reaches the bar's [TvAccountMenu]: over the avatar, the open menu's header avatar sits
 * exactly on the bar's; below it (the default), the header is under the bar's avatar.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], application = android.app.Application::class, qualifiers = "w960dp-h540dp-television-xhdpi")
class TvTopBarAccountPlacementTest {
    @get:Rule
    val composeTestRule = createTakeDownKeyboardComposeRule()

    @Test
    fun `over the avatar at the start, the menu's avatar is exactly the bar's`() {
        setBar(TvAccountMenuAnchor.Start, TvAccountMenuPlacement.OverAvatar)
        val bar = avatar().fetchSemanticsNode()
        val barPosition = bar.positionInRoot
        val barSize = bar.size
        openMenu()

        val header = composeTestRule.onNodeWithTag(ACCOUNT_HEADER_AVATAR_TAG).fetchSemanticsNode()
        assertEquals(barPosition, header.positionInRoot)
        assertEquals(barSize, header.size)
    }

    @Test
    fun `over the avatar at the end, the menu's avatar is exactly the bar's`() {
        setBar(TvAccountMenuAnchor.End, TvAccountMenuPlacement.OverAvatar)
        val bar = avatar().fetchSemanticsNode()
        val barPosition = bar.positionInRoot
        val barSize = bar.size
        openMenu()

        val header = composeTestRule.onNodeWithTag(ACCOUNT_HEADER_AVATAR_TAG).fetchSemanticsNode()
        assertEquals(barPosition, header.positionInRoot)
        assertEquals(barSize, header.size)
    }

    @Test
    fun `by default the menu opens below the avatar`() {
        setBar(TvAccountMenuAnchor.Start, placement = null)
        val barY = avatar().fetchSemanticsNode().positionInRoot.y
        openMenu()

        val header = composeTestRule.onNodeWithTag(ACCOUNT_HEADER_AVATAR_TAG).fetchSemanticsNode()
        assertTrue("header ${header.positionInRoot.y} is below the bar's avatar $barY", header.positionInRoot.y > barY)
    }

    /** The focusable avatar: with its menu open, the panel's header carries the account's name too, so match the focus stop. */
    private fun avatar() = composeTestRule.onNode(hasContentDescription("Account") and isFocusable())

    /** Entering the bar from outside lands on the selected tab, so the first request enters it and the second opens the menu. */
    private fun openMenu() {
        repeat(2) {
            avatar().requestFocus()
            composeTestRule.waitForIdle()
        }
    }

    private fun setBar(anchor: TvAccountMenuAnchor, placement: TvAccountMenuPlacement?) {
        val content = FocusRequester()
        composeTestRule.setContent {
            BingeTvTheme(reduceMotion = true) {
                val slots = TvTopBarSlots(
                    header = TvNavItem("account", "Account", Icons.Filled.Person, displayName = "Glurt"),
                    items = listOf(
                        TvNavItem("search", "Search", Icons.Filled.Search),
                        TvNavItem("movies", "Movies", Icons.Filled.Movie),
                    ),
                    footer = TvNavItem("settings", "Settings", Icons.Filled.Settings),
                )
                val rows = listOf(TvAccountMenuRow("lists", "My lists", Icons.Filled.Person, {}))
                val page: @Composable () -> Unit = { Box(Modifier.fillMaxSize().focusRequester(content).focusable()) }
                if (placement == null) {
                    TvTopBarScaffold(
                        slots = slots,
                        selectedKey = "movies",
                        homeKey = "movies",
                        onSelect = {},
                        contentDepth = 0,
                        onGoHome = {},
                        overlayOpen = false,
                        contentFocusRequester = content,
                        accountRows = rows,
                        accountAnchor = anchor,
                        content = page,
                    )
                } else {
                    TvTopBarScaffold(
                        slots = slots,
                        selectedKey = "movies",
                        homeKey = "movies",
                        onSelect = {},
                        contentDepth = 0,
                        onGoHome = {},
                        overlayOpen = false,
                        contentFocusRequester = content,
                        accountRows = rows,
                        accountAnchor = anchor,
                        accountPlacement = placement,
                        content = page,
                    )
                }
            }
        }
        composeTestRule.waitForIdle()
    }
}
