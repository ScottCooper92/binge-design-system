package com.binge.designsystem.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.binge.designsystem.testing.TestTheme
import com.binge.designsystem.testing.createTakeDownComposeRule
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * A label with one word wider than the row never squeezes its trailing content: a delete button beside it keeps its full
 * size, and the label wraps by character in the room that is left.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = android.app.Application::class, qualifiers = "w360dp-h8000dp")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class ItemGroupLongWordTrailingTest {
    @get:Rule
    val rule = createTakeDownComposeRule()

    private fun check(fontScale: Float) {
        rule.setContent {
            val density = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(density.density, fontScale = fontScale)) {
                TestTheme {
                    Box(Modifier.width(360.dp)) {
                        ItemGroup(
                            title = null,
                            rows =
                                listOf(
                                    ListItem(
                                        icon = Icons.Filled.Person,
                                        label = "Pneumonoultramicroscopicsilicovolcanoconiosis",
                                        trailingContent = {
                                            IconButton(onClick = {}, modifier = Modifier.testTag(BUTTON)) {
                                                Icon(Icons.Filled.Delete, contentDescription = null)
                                            }
                                        },
                                    ),
                                ),
                        )
                    }
                }
            }
        }
        rule.waitForIdle()
        val node = rule.onNodeWithTag(BUTTON, useUnmergedTree = true).fetchSemanticsNode()
        val bounds = node.boundsInRoot
        assertEquals(
            "the button is laid out at its own size at font $fontScale",
            Size(node.size.width.toFloat(), node.size.height.toFloat()),
            Size(bounds.width, bounds.height),
        )
        val minimum = (MIN_BUTTON_DP * rule.density.density).toInt()
        assert(node.size.width >= minimum) { "the button is ${node.size.width}px wide at font $fontScale, under $minimum" }
        assert(node.size.height >= minimum) { "the button is ${node.size.height}px tall at font $fontScale, under $minimum" }
    }

    @Test fun `a long word leaves the trailing button whole at 1_3`() = check(1.3f)

    @Test fun `a long word leaves the trailing button whole at 2x`() = check(2f)

    private companion object {
        const val BUTTON = "button"
        const val MIN_BUTTON_DP = 40
    }
}
