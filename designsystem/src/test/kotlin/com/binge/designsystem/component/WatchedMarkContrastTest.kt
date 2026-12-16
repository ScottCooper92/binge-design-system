package com.binge.designsystem.component

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import com.binge.designsystem.theme.DarkBingeColors
import com.binge.designsystem.theme.DarkColorScheme
import com.binge.designsystem.theme.LightBingeColors
import com.binge.designsystem.theme.LightColorScheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.math.pow

/**
 * The watched tick holds a graphic's 3:1 on its scrim disc over a white poster and over a black one, in both themes. Computed here from the
 * channels, so the check is independent of the code under test.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = android.app.Application::class)
class WatchedMarkContrastTest {
    private fun contrast(a: Color, b: Color): Double {
        fun channel(c: Float) = if (c <= 0.03928) c / 12.92 else ((c + 0.055) / 1.055).pow(2.4)

        fun lum(c: Color) = 0.2126 * channel(c.red) + 0.7152 * channel(c.green) + 0.0722 * channel(c.blue)
        return (maxOf(lum(a), lum(b)) + 0.05) / (minOf(lum(a), lum(b)) + 0.05)
    }

    private fun assertHolds(
        name: String,
        primary: Color,
        scrim: Color,
        onScrim: Color,
    ) {
        val tint = watchedTintFor(primary, scrim, onScrim)
        for ((poster, art) in listOf("white" to Color.White, "black" to Color.Black)) {
            val disc = scrim.copy(alpha = FAVOURITE_BACKDROP_ALPHA).compositeOver(art)
            val ratio = contrast(tint, disc)
            assertTrue("$name tick is ${"%.2f".format(ratio)}:1 on a $poster poster", ratio >= 3.0)
        }
    }

    @Test
    fun `the light theme's tick holds 3_1 on a white and a black poster`() =
        assertHolds("light", LightColorScheme.primary, LightBingeColors.scrim, LightBingeColors.onScrim)

    @Test
    fun `the dark theme's tick holds 3_1 on a white and a black poster`() =
        assertHolds("dark", DarkColorScheme.primary, DarkBingeColors.scrim, DarkBingeColors.onScrim)

    @Test
    fun `the dark theme keeps its primary`() {
        val primary = DarkColorScheme.primary
        assertEquals(primary, watchedTintFor(primary, DarkBingeColors.scrim, DarkBingeColors.onScrim))
    }
}
