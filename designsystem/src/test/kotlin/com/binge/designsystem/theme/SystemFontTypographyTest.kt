package com.binge.designsystem.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import com.binge.designsystem.testing.createTakeDownComposeRule
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

/** `systemFont` swaps the family of every role and nothing else. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = android.app.Application::class)
class SystemFontTypographyTest {
    @get:Rule
    val composeTestRule = createTakeDownComposeRule()

    @Test
    fun systemFontGivesEveryRoleTheDeviceFamily() {
        val roles = typographyUnder { content -> BingeExpressiveTheme(systemFont = true, content = content) }.roles()
        assertEquals(15, roles.size)
        roles.forEach { (name, style) -> assertEquals(name, FontFamily.Default, style.fontFamily) }
    }

    @Test
    fun theDefaultKeepsOutfitOnEveryRole() {
        val roles = typographyUnder { content -> BingeExpressiveTheme(content = content) }.roles()
        roles.forEach { (name, style) -> assertEquals(name, BingeFontFamily, style.fontFamily) }
    }

    @Test
    fun systemFontKeepsSizesWeightsLineHeightsAndLetterSpacing() {
        // One composition for both: a compose rule takes one setContent per test.
        var outfit: List<Pair<String, TextStyle>> = emptyList()
        var system: List<Pair<String, TextStyle>> = emptyList()
        composeTestRule.setContent {
            BingeExpressiveTheme(systemFont = false) { outfit = MaterialTheme.typography.roles() }
            BingeExpressiveTheme(systemFont = true) { system = MaterialTheme.typography.roles() }
        }
        composeTestRule.waitForIdle()
        outfit.zip(system).forEach { (o, s) ->
            assertEquals(o.first, o.second.copy(fontFamily = null), s.second.copy(fontFamily = null))
        }
    }

    @Test
    fun emphasisStylesFollowTheSwitch() {
        val typography = typographyUnder { content -> BingeExpressiveTheme(systemFont = true, content = content) }
        assertEquals(FontFamily.Default, typography.titleMediumEmphasis.fontFamily)
        assertEquals(FontFamily.Default, typography.labelLargeEmphasis.fontFamily)
        assertEquals(FontFamily.Default, typography.labelSmallEmphasis.fontFamily)
    }

    /** A component takes its font from the theme, or it would ignore the switch. Only `Type.kt` may name the family. */
    @Test
    fun noMainFileOutsideTypeReadsTheOutfitFamily() {
        val root = generateSequence(File("").absoluteFile) { it.parentFile }
            .map { File(it, "designsystem/src/main/kotlin") }
            .first { it.isDirectory }
        val offenders = root
            .walkTopDown()
            .filter { it.extension == "kt" && it.name != "Type.kt" }
            .filter { file -> file.readLines().any { it.isCode() && "BingeFontFamily" in it } }
            .map { it.name }
            .toList()
        assertTrue("Reads BingeFontFamily directly: $offenders", offenders.isEmpty())
    }

    private fun String.isCode(): Boolean = trimStart().let { !it.startsWith("*") && !it.startsWith("//") && !it.startsWith("/*") }

    private fun typographyUnder(theme: @Composable (@Composable () -> Unit) -> Unit): Typography {
        var typography: Typography? = null
        composeTestRule.setContent { theme { typography = MaterialTheme.typography } }
        composeTestRule.waitForIdle()
        return typography!!
    }

    private fun Typography.roles(): List<Pair<String, TextStyle>> =
        listOf(
            "displayLarge" to displayLarge,
            "displayMedium" to displayMedium,
            "displaySmall" to displaySmall,
            "headlineLarge" to headlineLarge,
            "headlineMedium" to headlineMedium,
            "headlineSmall" to headlineSmall,
            "titleLarge" to titleLarge,
            "titleMedium" to titleMedium,
            "titleSmall" to titleSmall,
            "bodyLarge" to bodyLarge,
            "bodyMedium" to bodyMedium,
            "bodySmall" to bodySmall,
            "labelLarge" to labelLarge,
            "labelMedium" to labelMedium,
            "labelSmall" to labelSmall,
        )
}
