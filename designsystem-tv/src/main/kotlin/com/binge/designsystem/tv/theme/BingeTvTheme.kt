package com.binge.designsystem.tv.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.tv.material3.ColorScheme
import androidx.tv.material3.LocalContentColor
import androidx.tv.material3.MaterialTheme
import com.binge.designsystem.theme.DarkBingeColors
import com.binge.designsystem.theme.LocalBingeColors
import com.binge.designsystem.theme.LocalBingeDarkTheme
import com.binge.designsystem.theme.LocalReduceMotion
import com.binge.designsystem.theme.systemReduceMotion
import com.binge.designsystem.theme.withAvatarTonesFor

/**
 * The TV theme root. Provide it once, at the TV navigation host — never nested inside
 * `BingeExpressiveTheme`, and never the reverse.
 *
 * Its colour, shape and type scales are projected from the same `BingeColors`/`BingeShapes`/
 * `BingeFontFamily` tokens the phone theme uses, so the two surfaces cannot drift apart even
 * though tv-material and Material 3 ship separate `MaterialTheme` trees.
 *
 * Dark-only, deliberately: a 10-foot UI is viewed in a dim room at distance, where the light
 * surface ramp is glaring. There is no `darkTheme` parameter to pass by mistake.
 *
 * [LocalBingeColors], [LocalBingeDarkTheme] and [LocalReduceMotion] are re-provided here because they are plain token
 * CompositionLocals rather than Material 3 types — they carry across the seam unchanged. The dark flag is what keeps
 * `BingeTheme.isDark` from falling back to Material 3's theme, which this tree does not have.
 *
 * [colorScheme] defaults to Binge's. An app with its own brand passes
 * `itsDarkScheme.toTvColorScheme()`, so its TV surface takes the same accent its phone screens do.
 *
 * [style] is how focus, switches and sheet panels are drawn: [TvStyle.Accent] fills focus with `primary`,
 * [TvStyle.Monochrome] with white. Its roles are resolved from [colorScheme], so a brand's scheme reaches them too.
 * It defaults to the style around this call, which is [TvStyle.Accent] at the root, so a nested theme keeps the
 * style its app set rather than resetting it. Pass a style only where it should change.
 *
 * [reduceMotion] defaults to the system setting rather than `false`: that old default was the whole of a motion-sickness bug,
 * where no call site passed anything so `LocalReduceMotion` was permanently `false` on a TV and every gate
 * against it was dead code that read as working. Reading the setting here keeps a call site from having to
 * remember; a screenshot theme still overrides it to pin the reduced branch.
 *
 * @need theme a tv app
 * @group tv
 */
@Composable
fun BingeTvTheme(
    reduceMotion: Boolean = systemReduceMotion(),
    colorScheme: ColorScheme = BingeTvColorScheme,
    style: TvStyle = LocalTvStyle.current,
    content: @Composable () -> Unit,
) {
    // The avatar tones lean to the brand's primary, as they do on the phone.
    val bingeColors = remember(colorScheme.primary) { DarkBingeColors.withAvatarTonesFor(colorScheme.primary, isDark = true) }
    CompositionLocalProvider(
        LocalBingeColors provides bingeColors,
        LocalBingeDarkTheme provides true,
        LocalReduceMotion provides reduceMotion,
        LocalTvStyle provides style,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            shapes = BingeTvShapes,
            typography = BingeTvTypography,
        ) {
            // tv-material's LocalContentColor is not the scheme's: outside a Surface a bare Text comes out near-black on a
            // device. Setting it here means no app wraps a transparent Surface or colours each Text itself.
            CompositionLocalProvider(LocalContentColor provides colorScheme.onSurface, content = content)
        }
    }
}
