package com.binge.designsystem.shell

import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import com.binge.designsystem.testing.createTakeDownComposeRule
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = android.app.Application::class)
class GateEffectsTest {
    @get:Rule
    val rule = createTakeDownComposeRule()

    private val tabs = listOf("home", "search")

    private fun state(initial: Int = 0) = TabShellState(tabs, mutableIntStateOf(initial), tabs.associateWith { stackOf(it, "$it-a") })

    @Test
    fun `an unresolved gate leaves the shell alone`() {
        val state = state()
        val resolved = mutableStateOf<Boolean?>(null)
        rule.setContent { KeepPlaceOnGateChange(resolved.value, state, offTab = "search") }
        rule.waitForIdle()
        assertEquals("home", state.selected)
        assertEquals(2, state.stack("home").size)
    }

    @Test
    fun `a first value of false shows the off tab and pops nothing`() {
        val state = state()
        val resolved = mutableStateOf<Boolean?>(null)
        rule.setContent { KeepPlaceOnGateChange(resolved.value, state, offTab = "search") }
        resolved.value = false
        rule.waitForIdle()
        assertEquals("search", state.selected)
        assertEquals(2, state.stack("home").size)
    }

    @Test
    fun `a first value of true leaves the user's place`() {
        val state = state(initial = 1)
        val resolved = mutableStateOf<Boolean?>(null)
        rule.setContent { KeepPlaceOnGateChange(resolved.value, state, offTab = "home") }
        resolved.value = true
        rule.waitForIdle()
        assertEquals("search", state.selected)
        assertEquals(2, state.stack("search").size)
    }

    @Test
    fun `a change after the first value takes every tab to its root and shows the off tab`() {
        val state = state(initial = 1)
        val resolved = mutableStateOf<Boolean?>(null)
        rule.setContent { KeepPlaceOnGateChange(resolved.value, state, offTab = "home") }
        resolved.value = true
        rule.waitForIdle()
        resolved.value = false
        rule.waitForIdle()
        assertEquals("home", state.selected)
        tabs.forEach { assertEquals(1, state.stack(it).size) }
    }

    @Test
    fun `a null session leaves a restored stack alone and false restarts`() {
        val state = state(initial = 1)
        val app = stackOf("root", "detail")
        val connected = mutableStateOf<Boolean?>(null)
        rule.setContent { RestartOnSessionEnd(connected.value, state, app) }
        rule.waitForIdle()
        assertEquals(listOf("root", "detail"), app.names())
        connected.value = true
        rule.waitForIdle()
        assertEquals(listOf("root", "detail"), app.names())
        connected.value = false
        rule.waitForIdle()
        assertEquals(listOf("root"), app.names())
        assertEquals("home", state.selected)
    }

    @Test
    fun `a gate toggle leaves the app stack and the page on it where they are`() {
        val state = state()
        val app = stackOf("root")
        val resolved = mutableStateOf<Boolean?>(null)
        rule.setContent { KeepPlaceOnGateChange(resolved.value, state, offTab = "search") }
        resolved.value = true
        rule.waitForIdle()
        app.add(Route("detail"))

        resolved.value = false
        rule.waitForIdle()
        resolved.value = true
        rule.waitForIdle()

        assertEquals(listOf("root", "detail"), app.names())
        assertEquals("search", state.selected)
    }

    @Test
    fun `with both effects present a gate change and a session end in one frame leave the start tab and every root`() {
        val state = state(initial = 1)
        val app = stackOf("root")
        val gate = mutableStateOf<Boolean?>(true)
        val connected = mutableStateOf<Boolean?>(true)
        rule.setContent {
            KeepPlaceOnGateChange(gate.value, state, offTab = "search")
            RestartOnSessionEnd(connected.value, state, app)
        }
        rule.waitForIdle()
        state.stack("search").add(Route("search-b"))
        app.add(Route("detail"))

        gate.value = false
        connected.value = false
        rule.waitForIdle()

        assertEquals("home", state.selected)
        tabs.forEach { assertEquals(1, state.stack(it).size) }
        assertEquals(listOf("root"), app.names())
    }

    @Test
    fun `with both effects present a gate change alone keeps the app stack`() {
        val state = state()
        val app = stackOf("root")
        val gate = mutableStateOf<Boolean?>(true)
        val connected = mutableStateOf<Boolean?>(true)
        rule.setContent {
            KeepPlaceOnGateChange(gate.value, state, offTab = "search")
            RestartOnSessionEnd(connected.value, state, app)
        }
        rule.waitForIdle()
        state.stack("home").add(Route("home-b"))
        app.add(Route("detail"))

        gate.value = false
        rule.waitForIdle()

        assertEquals("search", state.selected)
        tabs.forEach { assertEquals(1, state.stack(it).size) }
        assertEquals(listOf("root", "detail"), app.names())
    }

    private val hostTabs = listOf("home", "host")
    private val opensBeside: (androidx.navigation3.runtime.NavKey) -> Boolean = { (it as Route).name.startsWith("beside") }
    private val isStandIn: (androidx.navigation3.runtime.NavKey) -> Boolean = { (it as Route).name == "standin" }

    private fun hostState(initial: Int) = TabShellState(hostTabs, mutableIntStateOf(initial), hostTabs.associateWith { stackOf(it) })

    @Test
    fun `a parked page does not come back after the session ends and a new one begins`() {
        val state = hostState(initial = 1)
        val app = stackOf("root")
        val connected = mutableStateOf<Boolean?>(true)
        rule.setContent { RestartOnSessionEnd(connected.value, state, app) }
        rule.waitForIdle()
        state.stack("host").add(Route("beside-1"))
        app.add(Route("detail"))

        connected.value = false
        rule.waitForIdle()
        connected.value = true
        rule.waitForIdle()
        state.show("host")
        state.settleStash(app, "host", opensBeside, isStandIn)

        assertEquals(listOf("host"), state.stack("host").names())
        assertEquals(listOf("root"), app.names())
    }

    @Test
    fun `a session still being worked out leaves a parked tab stack and the selected tab where they are`() {
        val state = hostState(initial = 1)
        val app = stackOf("root", "detail")
        state.stack("host").add(Route("beside-1"))
        val connected = mutableStateOf<Boolean?>(null)
        rule.setContent { RestartOnSessionEnd(connected.value, state, app) }
        rule.waitForIdle()
        assertEquals(listOf("host", "beside-1"), state.stack("host").names())
        assertEquals("host", state.selected)
        assertEquals(listOf("root", "detail"), app.names())

        connected.value = true
        rule.waitForIdle()
        assertEquals(listOf("host", "beside-1"), state.stack("host").names())
        assertEquals("host", state.selected)
        assertEquals(listOf("root", "detail"), app.names())
    }

    @Test
    fun `a first false with a page on the app stack does only what restart does`() {
        val state = hostState(initial = 1)
        val app = stackOf("root", "detail")
        state.stack("host").add(Route("beside-1"))
        val connected = mutableStateOf<Boolean?>(false)
        rule.setContent { RestartOnSessionEnd(connected.value, state, app) }
        rule.waitForIdle()

        assertEquals("home", state.selected)
        hostTabs.forEach { assertEquals(1, state.stack(it).size) }
        assertEquals(listOf("root"), app.names())
    }
}
