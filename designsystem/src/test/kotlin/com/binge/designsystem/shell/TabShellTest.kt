package com.binge.designsystem.shell

import androidx.compose.foundation.clickable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.binge.designsystem.component.BingeNavPresentation
import com.binge.designsystem.component.BingeNavSuiteItem
import com.binge.designsystem.component.OnTabReselect
import com.binge.designsystem.testing.createTakeDownComposeRule
import com.binge.designsystem.theme.BingeExpressiveTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** The [TabShell] composable: per-tab state, reselect, and the cross-fade. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], application = android.app.Application::class)
class TabShellTest {
    @get:Rule
    val compose = createTakeDownComposeRule()

    private val tabs = listOf("Alpha", "Beta")
    private val stacks = tabs.associateWith { stackOf(it) }
    private val state = TabShellState(tabs, mutableIntStateOf(0), stacks)

    private fun show(content: @Composable (String) -> Unit = { Counter(it) }) {
        compose.setContent {
            BingeExpressiveTheme(reduceMotion = false) {
                TabShell(
                    state = state,
                    items = tabs.map { BingeNavSuiteItem(key = it, label = it, icon = Icons.Filled.Home, testTag = "tab_$it") },
                    presentation = BingeNavPresentation.BottomBar,
                    content = content,
                )
            }
        }
    }

    @Composable
    private fun Counter(name: String) {
        var count by rememberSaveable { mutableIntStateOf(0) }
        Text("$name $count", Modifier.clickable { count++ })
    }

    @Test
    fun `the selected tab shows and a tap on another tab swaps its content in`() {
        show()
        compose.onNodeWithText("Alpha 0").assertIsDisplayed()

        compose.onNodeWithTag("tab_Beta").performClick()

        compose.onNodeWithText("Beta 0").assertIsDisplayed()
        assertEquals("Beta", state.selected)
    }

    @Test
    fun `a tab comes back with the state it was left in`() {
        show()
        compose.onNodeWithText("Alpha 0").performClick()
        compose.onNodeWithText("Alpha 1").assertIsDisplayed()

        compose.onNodeWithTag("tab_Beta").performClick()
        compose.onNodeWithTag("tab_Alpha").performClick()

        compose.onNodeWithText("Alpha 1").assertIsDisplayed()
    }

    @Test
    fun `a tap on the tab that is showing returns it to its root`() {
        show()
        state.stack("Alpha").add(Route("deeper"))

        compose.onNodeWithTag("tab_Alpha").performClick()

        assertEquals(listOf("Alpha"), state.stack("Alpha").names())
        assertEquals("Alpha", state.selected)
    }

    @Test
    fun `a tab change cross-fades so both tabs show part way and only the new one after`() {
        show()
        compose.mainClock.autoAdvance = false

        compose.onNodeWithTag("tab_Beta").performClick()
        compose.waitForIdle()
        compose.mainClock.advanceTimeBy(FADE_HALFWAY_MILLIS)

        compose.onNodeWithText("Alpha 0").assertExists()
        compose.onNodeWithText("Beta 0").assertExists()

        compose.mainClock.advanceTimeBy(FADE_REST_MILLIS)

        compose.onNodeWithText("Alpha 0").assertDoesNotExist()
        compose.onNodeWithText("Beta 0").assertIsDisplayed()
    }

    @Test
    fun `a tap on the tab already showing tells that tab and a tap on another tab does not`() {
        val reselected = mutableListOf<String>()
        show { tab ->
            OnTabReselect(tab) { reselected += tab }
            Counter(tab)
        }

        compose.onNodeWithTag("tab_Beta").performClick()
        compose.waitForIdle()
        assertEquals(emptyList<String>(), reselected)

        compose.onNodeWithTag("tab_Beta").performClick()
        compose.waitForIdle()
        assertEquals(listOf("Beta"), reselected)
    }
}

private const val FADE_HALFWAY_MILLIS = 300L
private const val FADE_REST_MILLIS = 600L
