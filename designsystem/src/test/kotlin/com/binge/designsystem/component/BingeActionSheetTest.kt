package com.binge.designsystem.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.binge.designsystem.testing.TestTheme
import com.binge.designsystem.testing.assertNoTextClipped
import com.binge.designsystem.testing.createTakeDownComposeRule
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** A [BingeActionSheet] sorts destructive entries last, closes then acts on a tap, and takes no tap on a disabled entry. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = android.app.Application::class, qualifiers = "w412dp-h900dp")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class BingeActionSheetTest {
    @get:Rule
    val rule = createTakeDownComposeRule()

    @Test
    fun `a destructive entry is drawn after the others whatever its place`() {
        rule.setContent {
            TestTheme { BingeActionSheet({}, listOf(item("Delete", destructive = true), item("Edit"), item("Share"))) }
        }

        val delete = rule.onNodeWithText("Delete").getUnclippedBoundsInRoot()
        assertTrue(delete.top > rule.onNodeWithText("Edit").getUnclippedBoundsInRoot().top)
        assertTrue(delete.top > rule.onNodeWithText("Share").getUnclippedBoundsInRoot().top)
    }

    @Test
    fun `a tap closes the sheet and then runs the action once`() {
        val calls = mutableListOf<String>()
        rule.setContent {
            TestTheme { BingeActionSheet({ calls += "dismiss" }, listOf(item("Edit", onClick = { calls += "edit" }))) }
        }

        rule.onNodeWithText("Edit").performClick()

        assertEquals(listOf("dismiss", "edit"), calls)
    }

    @Test
    fun `a disabled entry is not enabled and does not click`() {
        var clicks = 0
        var dismissed = 0
        rule.setContent {
            TestTheme { BingeActionSheet({ dismissed++ }, listOf(item("Edit", enabled = false, onClick = { clicks++ }))) }
        }

        rule.onNodeWithText("Edit").assertIsNotEnabled().performClick()

        assertEquals(0, clicks)
        assertEquals(0, dismissed)
    }

    @Test
    fun `an external entry still closes and acts`() {
        var clicks = 0
        rule.setContent {
            TestTheme { BingeActionSheet({}, listOf(OverflowItem("Open in browser", Icons.Filled.Edit, { clicks++ }, external = true))) }
        }

        rule.onNodeWithText("Open in browser").performClick()

        assertEquals(1, clicks)
    }

    @Test
    fun `the last row can be scrolled to in a window too short for every row`() {
        rule.setContent {
            val density = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(density.density, fontScale = 2f)) {
                TestTheme {
                    Box(Modifier.height(160.dp)) {
                        BingeActionSheetContent(
                            items = listOf(item("Edit"), item("Share"), item("Copy"), item("Block", destructive = true)),
                            onDismissRequest = {},
                        )
                    }
                }
            }
        }

        rule.onNodeWithText("Block").performScrollTo().assertIsDisplayed()
    }

    private fun clippedAt(scale: Float) {
        rule.setContent {
            val density = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(density.density, fontScale = scale)) {
                TestTheme {
                    Box {
                        BingeActionSheetContent(
                            items = listOf(
                                item("Open the title in your browser", external = true),
                                item("Block this title", destructive = true),
                            ),
                            onDismissRequest = {},
                        )
                    }
                }
            }
        }
        assertTrue(rule.assertNoTextClipped() >= 2)
    }

    @Test
    fun `no label is clipped at 1_3x font`() = clippedAt(1.3f)

    @Test
    fun `no label is clipped at 2x font`() = clippedAt(2f)

    private fun item(
        label: String,
        destructive: Boolean = false,
        enabled: Boolean = true,
        external: Boolean = false,
        onClick: () -> Unit = {},
    ) = OverflowItem(label, if (destructive) Icons.Filled.Delete else Icons.Filled.Edit, onClick, destructive, enabled, external)
}
