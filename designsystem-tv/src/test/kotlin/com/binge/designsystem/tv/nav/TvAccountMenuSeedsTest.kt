package com.binge.designsystem.tv.nav

import android.app.Application
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.runtime.remember
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.test.onNodeWithText
import com.binge.designsystem.testing.createTakeDownKeyboardComposeRule
import com.binge.designsystem.tv.theme.BingeTvTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** `initiallyConfirmingRowKey` draws a row's confirm over the open menu, for a frame; anything it cannot name seeds nothing. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = Application::class, qualifiers = "w960dp-h540dp-television-xhdpi")
class TvAccountMenuSeedsTest {
    @get:Rule
    val composeTestRule = createTakeDownKeyboardComposeRule()

    private val rows =
        listOf(
            TvAccountMenuRow(key = "account", label = "Account", icon = Icons.Filled.Person, onClick = {}),
            TvAccountMenuRow(
                key = "signout",
                label = "Sign out",
                icon = Icons.Filled.Person,
                onClick = {},
                confirm = TvAccountMenuConfirm("Sign out of everything?", "You will need to sign in again.", "Sign out"),
            ),
        )

    private fun show(confirmingKey: Any?, initiallyOpen: Boolean = true) {
        composeTestRule.setContent {
            BingeTvTheme {
                TvAccountMenu(
                    avatarLabel = "Account",
                    name = "Alex",
                    rows = rows,
                    down = remember { FocusRequester() },
                    initiallyOpen = initiallyOpen,
                    initiallyConfirmingRowKey = confirmingKey,
                    initiallyFocusedRowKey = "account",
                )
            }
        }
        composeTestRule.waitForIdle()
    }

    @Test
    fun `a seeded confirm is drawn over the open menu`() {
        show(confirmingKey = "signout")

        composeTestRule.onNodeWithText("Sign out of everything?").assertExists()
        composeTestRule.onNodeWithText("Account").assertExists()
    }

    @Test
    fun `a seeded confirm opens the menu on its own`() {
        show(confirmingKey = "signout", initiallyOpen = false)

        composeTestRule.onNodeWithText("Sign out of everything?").assertExists()
    }

    @Test
    fun `no seed draws no confirm`() {
        show(confirmingKey = null)

        composeTestRule.onNodeWithText("Sign out of everything?").assertDoesNotExist()
    }

    @Test
    fun `a key naming a row with no confirm seeds nothing`() {
        show(confirmingKey = "account")

        composeTestRule.onNodeWithText("Sign out of everything?").assertDoesNotExist()
    }
}
