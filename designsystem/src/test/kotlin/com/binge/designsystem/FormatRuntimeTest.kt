package com.binge.designsystem

import com.binge.designsystem.testing.createTakeDownComposeRule
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = android.app.Application::class)
class FormatRuntimeTest {
    @get:Rule
    val rule = createTakeDownComposeRule()

    private fun runtimes(): List<String> {
        val read = mutableListOf<String>()
        rule.setContent { listOf(8, 45, 60, 135).forEach { read += formatRuntime(it) } }
        rule.waitForIdle()
        return read
    }

    @Test
    fun `a runtime under an hour drops the hours and an hour or more splits`() {
        assertEquals(listOf("8m", "45m", "1h 0m", "2h 15m"), runtimes())
    }

    @Test
    @Config(qualifiers = "es")
    fun `the split reads in the shown language`() {
        assertEquals(listOf("8 min", "45 min", "1 h 0 min", "2 h 15 min"), runtimes())
    }
}
