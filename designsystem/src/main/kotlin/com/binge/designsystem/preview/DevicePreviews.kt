package com.binge.designsystem.preview

import android.content.res.Configuration.UI_MODE_NIGHT_NO
import android.content.res.Configuration.UI_MODE_NIGHT_YES
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewWrapper

/*
 * Shared multipreview annotations for previews and Compose screenshot tests. Stack one with
 * `@PreviewTest` (screenshotTest source set) on a `@Composable` to expand into one screenshot per
 * cell; without `@PreviewTest` they still drive the Studio preview pane. [ScreenPreviews] covers full
 * screens (one cell per device class, dark-default), [ComponentPreviews] wrap-content atoms (light +
 * dark), [FontScalePreviews] adds the font-scale axis.
 *
 * Each carries [ScreenshotTheme] via `@PreviewWrapper`, so a preview does not wrap it by hand and cannot
 * forget to. An app with its own brand cannot take these annotations, because they bind this module's wrapper; it
 * subclasses [ScreenshotThemeWrapper] and declares its own from the public specs below. With the wrapper in place: the `uiMode` axis switches light/dark and colours stay deterministic either way. Wrapping
 * anyway is harmless — the nested theme resolves to the same colours — so the manual calls still in the
 * tree render identically and can be removed as they are touched.
 *
 * Every cell pins [SOURCE_LOCALE], so a frame renders the source strings wherever it is recorded.
 *
 * Keep preview `name`s compact/space-free (e.g. `phone-land`): the plugin bakes the name into each
 * reference filename, and long paths blow past Windows' 260-char MAX_PATH in worktree temp dirs.
 */

/**
 * The locale every cell pins unless it is a locale cell. Without it a single-module app, whose debug variant carries the
 * AAPT2 pseudolocales, resolves a bare `en` to `values-en-XA` and records every string accented and bracketed. A region
 * keeps the lookup on the source strings; for a library module it changes nothing but the baseline's file name.
 */
const val SOURCE_LOCALE = "en-rGB"

/*
 * The device specs every cell below is built from. Public so an app that binds its own wrapper (see
 * [ScreenshotThemeWrapper]) declares its annotations from the same windows rather than copying the strings: a cell's
 * spec is part of its baseline's file name, so two copies drift into two sets of baselines.
 */

/** The height [TallComponentPreviews] renders at: past the renderer's default cap, so a long section is not clipped. */
const val TALL_COMPONENT_HEIGHT_DP = 1600

/** A phone held upright, 411×891: the `phone` and `phone-light` cells. */
const val PHONE_PORTRAIT_SPEC = "spec:width=411dp,height=891dp,orientation=portrait"

/** The same phone on its side, 891×411: the `phone-land` cell, the short-height stress. */
const val PHONE_LANDSCAPE_SPEC = "spec:width=411dp,height=891dp,orientation=landscape"

/** An unfolded foldable, 840×1180: the `foldable` and `pane` cells, past the two-pane breakpoint. */
const val FOLDABLE_PORTRAIT_SPEC = "spec:width=840dp,height=1180dp,orientation=portrait"

/** A tablet on its side, 1280×800: the `tablet` cell, the widest window. */
const val TABLET_LANDSCAPE_SPEC = "spec:width=800dp,height=1280dp,orientation=landscape"

/** Standard phone — the de-facto Pixel-class width the wrap-content previews render at. */
const val STANDARD_PHONE_WIDTH_DP = 412

/**
 * The workhorse for **wrap-content** components — chips, buttons, cards, rows, dialogs. Light + dark
 * at the standard phone width; height wraps. Only the theme axis matters: a component's reflow at 360
 * vs 480 isn't a distinct layout branch.
 */
@PreviewWrapper(ScreenshotThemeWrapper::class)
@Preview(name = "light", widthDp = STANDARD_PHONE_WIDTH_DP, uiMode = UI_MODE_NIGHT_NO, locale = SOURCE_LOCALE)
@Preview(name = "dark", widthDp = STANDARD_PHONE_WIDTH_DP, uiMode = UI_MODE_NIGHT_YES, locale = SOURCE_LOCALE)
annotation class ComponentPreviews

/**
 * Default and large (1.5×) font scale, light + dark, at the standard phone width.
 * Use for text-dense surfaces (a profile page, a detail screen, a consent step) to catch
 * wrap/overflow regressions.
 */
@PreviewWrapper(ScreenshotThemeWrapper::class)
@Preview(name = "font10-light", widthDp = STANDARD_PHONE_WIDTH_DP, fontScale = 1.0f, uiMode = UI_MODE_NIGHT_NO, locale = SOURCE_LOCALE)
@Preview(name = "font15-light", widthDp = STANDARD_PHONE_WIDTH_DP, fontScale = 1.5f, uiMode = UI_MODE_NIGHT_NO, locale = SOURCE_LOCALE)
@Preview(name = "font10-dark", widthDp = STANDARD_PHONE_WIDTH_DP, fontScale = 1.0f, uiMode = UI_MODE_NIGHT_YES, locale = SOURCE_LOCALE)
@Preview(name = "font15-dark", widthDp = STANDARD_PHONE_WIDTH_DP, fontScale = 1.5f, uiMode = UI_MODE_NIGHT_YES, locale = SOURCE_LOCALE)
annotation class FontScalePreviews

/**
 * The two font sizes a row is checked at when every optional line is filled and the text is long: 1.3, a common
 * setting, and 2.0, the largest. Dark, at the standard phone width. For the worst-case fixtures; see
 * `WorstCaseSamples.kt`.
 */
@PreviewWrapper(ScreenshotThemeWrapper::class)
@Preview(name = "font13-dark", widthDp = STANDARD_PHONE_WIDTH_DP, fontScale = 1.3f, uiMode = UI_MODE_NIGHT_YES, locale = SOURCE_LOCALE)
@Preview(name = "font20-dark", widthDp = STANDARD_PHONE_WIDTH_DP, fontScale = 2.0f, uiMode = UI_MODE_NIGHT_YES, locale = SOURCE_LOCALE)
annotation class WorstCaseFontPreviews

/**
 * The system-font cells, for a frame that shows the theme drawn in the device font instead of Outfit: normal size and
 * the largest (2.0), dark, at the standard phone width. The renderer's default font is Roboto, so these show Roboto
 * widths, not any one phone's. Stack on a representative component, not every one.
 */
@PreviewWrapper(SystemFontScreenshotThemeWrapper::class)
@Preview(name = "sysfont10", widthDp = STANDARD_PHONE_WIDTH_DP, fontScale = 1.0f, uiMode = UI_MODE_NIGHT_YES, locale = SOURCE_LOCALE)
@Preview(name = "sysfont20", widthDp = STANDARD_PHONE_WIDTH_DP, fontScale = 2.0f, uiMode = UI_MODE_NIGHT_YES, locale = SOURCE_LOCALE)
annotation class SystemFontPreviews

/**
 * The largest system font size, 2.0, dark, at the standard phone width: one cell for a component that sizes
 * a container around its text, where the largest scale is what clips.
 */
@PreviewWrapper(ScreenshotThemeWrapper::class)
@Preview(name = "font20-dark", widthDp = STANDARD_PHONE_WIDTH_DP, fontScale = 2.0f, uiMode = UI_MODE_NIGHT_YES, locale = SOURCE_LOCALE)
annotation class LargestFontPreview

/**
 * The locale axis, at the standard phone width, dark: one cell per locale that ships **other than
 * the source locale**. English is not a cell here because every surface that takes this annotation
 * also takes [FontScalePreviews], whose `font10-dark` cell is the same window, theme and locale — the
 * two rendered byte-identical on all six surfaces when measured, so an `en` cell would be a second
 * baseline for one frame.
 *
 * Stack on **text-dense** surfaces where the copy drives the layout — the same places
 * [FontScalePreviews] is warranted. Spanish runs ~25% longer than English, and this app is full of
 * one-line top bars, chip rows and stat sub-labels that have no room to give.
 *
 * **There is deliberately no pseudolocale cell.** `locale = "en-rXA"` renders byte-identical to
 * `en` here — measured, not assumed — because AAPT2 only generates the pseudolocale for a variant
 * whose build type asks for it, and doing that on the library build type does not reach the
 * screenshot renderer either. A cell that silently falls back to English is worse than no cell:
 * it reads as expansion coverage while asserting nothing. `isPseudoLocalesEnabled` is set on the
 * app's debug build type, so en-XA is reachable on-device through the system language picker —
 * which is where it currently has to be exercised.
 */
@PreviewWrapper(ScreenshotThemeWrapper::class)
@Preview(name = "es", widthDp = STANDARD_PHONE_WIDTH_DP, locale = "es", uiMode = UI_MODE_NIGHT_YES)
annotation class LocalePreviews

/**
 * One phone cell under a right-to-left locale, for a frame that establishes a layout (a hub, a detail hero, a list row).
 * The mirroring regression it catches is a layout one, so it earns one frame per layout and not a cell on
 * [ScreenPreviews], which would re-record every baseline. A real `ar` locale flips the layout direction and leaves the
 * strings English. Not a pseudolocale: the screenshot renderer does not apply those (see [LocalePreviews]). The TV
 * counterpart is `TvRtlPreviews`.
 */
@PreviewWrapper(ScreenshotThemeWrapper::class)
@Preview(name = "ar-rtl", device = PHONE_PORTRAIT_SPEC, locale = "ar", uiMode = UI_MODE_NIGHT_YES)
annotation class RtlPreview

/**
 * Full-screen matrix: one cell per **device class** (phone / foldable / tablet), dark by default
 * (Binge is dark-first) with a single light spot-check. Stack on a **fillMaxSize** content preview so
 * the device spec — not a fixed frame — drives the layout.
 *
 * | cell          | window        | class / tier                              | theme |
 * |---------------|---------------|-------------------------------------------|-------|
 * | `phone`       | 411×891 port  | phone, compact                            | dark  |
 * | `phone-light` | 411×891 port  | phone, compact                            | light |
 * | `phone-land`  | 891×411 land  | phone landscape — short-height stress     | dark  |
 * | `foldable`    | 840×1180 port | unfolded foldable — expanded portrait     | dark  |
 * | `tablet`      | 1280×800 land | tablet — expanded landscape               | dark  |
 *
 * `phone-land`, `foldable`, and `tablet` all cross the ≥840dp two-pane breakpoint at different
 * shapes: short-landscape stresses vertical space, foldable is tall-portrait, tablet is wide.
 * A hardcoded `darkTheme = …` inside the content still pins every cell to one theme.
 */
@PreviewWrapper(ScreenshotThemeWrapper::class)
@Preview(name = "phone", device = PHONE_PORTRAIT_SPEC, uiMode = UI_MODE_NIGHT_YES, locale = SOURCE_LOCALE)
@Preview(name = "phone-light", device = PHONE_PORTRAIT_SPEC, uiMode = UI_MODE_NIGHT_NO, locale = SOURCE_LOCALE)
@Preview(name = "phone-land", device = PHONE_LANDSCAPE_SPEC, uiMode = UI_MODE_NIGHT_YES, locale = SOURCE_LOCALE)
@Preview(name = "foldable", device = FOLDABLE_PORTRAIT_SPEC, uiMode = UI_MODE_NIGHT_YES, locale = SOURCE_LOCALE)
@Preview(name = "tablet", device = TABLET_LANDSCAPE_SPEC, uiMode = UI_MODE_NIGHT_YES, locale = SOURCE_LOCALE)
annotation class ScreenPreviews

/**
 * [ScreenPreviews] without its `phone-land` and `foldable` cells: phone, `phone-light` and `tablet`, for a screen whose layout does
 * not change between a phone and the foldable or landscape windows beyond what the tablet cell already shows. Keep
 * [ScreenPreviews] where it does: a split that opens at the foldable's width, or an inset a landscape window adds. The three cells
 * are [ScreenPreviews]' own, spec for spec, so a frame that moves between the two keeps the baselines it still has.
 */
@PreviewWrapper(ScreenshotThemeWrapper::class)
@Preview(name = "phone", device = PHONE_PORTRAIT_SPEC, uiMode = UI_MODE_NIGHT_YES, locale = SOURCE_LOCALE)
@Preview(name = "phone-light", device = PHONE_PORTRAIT_SPEC, uiMode = UI_MODE_NIGHT_NO, locale = SOURCE_LOCALE)
@Preview(name = "tablet", device = TABLET_LANDSCAPE_SPEC, uiMode = UI_MODE_NIGHT_YES, locale = SOURCE_LOCALE)
annotation class ScreenWidthPreviews

/**
 * [ScreenPreviews]' `tablet` cell alone, spec for spec, for a frame that adds the wide layout to a single phone cell: a
 * screen with a split that opens at the tablet's width, where the foldable and landscape cells would repeat the phone.
 */
@PreviewWrapper(ScreenshotThemeWrapper::class)
@Preview(name = "tablet", device = TABLET_LANDSCAPE_SPEC, uiMode = UI_MODE_NIGHT_YES, locale = SOURCE_LOCALE)
annotation class TabletScreenPreview

/**
 * One cell — [ScreenPreviews]' `phone` cell, dark, byte-for-byte the same spec — for a **state** of a
 * screen whose layout frame already carries [ScreenPreviews].
 *
 * The matrix answers a layout question: does this screen reflow at the 840dp breakpoint, and how
 * does it sit in a short landscape window. That is asked once per layout, on the canonical frame. A
 * loading skeleton, an empty arm, an append footer, a cancelled badge or a request button changes
 * content *within* that layout, and its foldable and tablet cells re-answer a settled question at the
 * two most expensive render sizes in the suite. Measured on 2026-09-10: on the hubs, person detail
 * and the grids, those cells were byte-identical between state variants and their canonical frame.
 *
 * Same spec as the `phone` cell so converting a frame keeps its committed `phone` baseline — only the
 * other four PNGs go. A variant that genuinely changes the layout (a different step, a different cell
 * type in a grid, content sized to overflow the window) stays on [ScreenPreviews].
 */
@PreviewWrapper(ScreenshotThemeWrapper::class)
@Preview(name = "phone", device = PHONE_PORTRAIT_SPEC, uiMode = UI_MODE_NIGHT_YES, locale = SOURCE_LOCALE)
annotation class ScreenStatePreview

/**
 * One cell on a **wide** window, for a screen rendered inside a pane rather than across the window.
 *
 * The window is what a resource qualifier resolves against, so this is the only cell where a pane's own width and the
 * qualifier's answer disagree. The frame constrains the composable to the pane's width itself; this only supplies the
 * window, the foldable's, which is past the two-pane breakpoint.
 */
@PreviewWrapper(ScreenshotThemeWrapper::class)
@Preview(name = "pane", device = FOLDABLE_PORTRAIT_SPEC, uiMode = UI_MODE_NIGHT_YES, locale = SOURCE_LOCALE)
annotation class ListPanePreview

/**
 * The phone-landscape window alone, for a frame that lays out two panes side by side itself: the narrowest window that
 * puts one beside another, where the gap between them is easiest to get wrong. The same spec as [ScreenPreviews]'
 * `phone-land` cell.
 */
@PreviewWrapper(ScreenshotThemeWrapper::class)
@Preview(name = "phone-land", device = PHONE_LANDSCAPE_SPEC, uiMode = UI_MODE_NIGHT_YES, locale = SOURCE_LOCALE)
annotation class LandscapePanesPreview

/**
 * [ComponentPreviews] at a phone's width and 1600dp tall, for a section longer than the renderer's default cap, which
 * would clip it mid-row.
 */
@PreviewWrapper(ScreenshotThemeWrapper::class)
@Preview(
    name = "dark",
    widthDp = STANDARD_PHONE_WIDTH_DP,
    heightDp = TALL_COMPONENT_HEIGHT_DP,
    uiMode = UI_MODE_NIGHT_YES,
    locale = SOURCE_LOCALE,
)
@Preview(
    name = "light",
    widthDp = STANDARD_PHONE_WIDTH_DP,
    heightDp = TALL_COMPONENT_HEIGHT_DP,
    uiMode = UI_MODE_NIGHT_NO,
    locale = SOURCE_LOCALE,
)
annotation class TallComponentPreviews

/**
 * The standard phone at the default font and at 1.3x, the two sizes a state is checked at when its copy can wrap. Dark, with the `phone`
 * cell's own spec at 1x, so a frame on it keeps that baseline.
 */
@PreviewWrapper(ScreenshotThemeWrapper::class)
@Preview(name = "phone", device = PHONE_PORTRAIT_SPEC, uiMode = UI_MODE_NIGHT_YES, locale = SOURCE_LOCALE)
@Preview(name = "font13-dark", widthDp = STANDARD_PHONE_WIDTH_DP, fontScale = 1.3f, uiMode = UI_MODE_NIGHT_YES, locale = SOURCE_LOCALE)
annotation class PhoneAndFont13Previews

/**
 * [WorstCaseFontPreviews] on a tall window, for a frame whose content at 1.3x and 2x runs past the standard phone's height: a skeleton over the
 * content it becomes, say. Same fonts, width and theme, with room for both.
 */
@PreviewWrapper(ScreenshotThemeWrapper::class)
@Preview(
    name = "font13-tall-dark",
    widthDp = STANDARD_PHONE_WIDTH_DP,
    heightDp = TALL_PHONE_HEIGHT_DP,
    fontScale = 1.3f,
    uiMode = UI_MODE_NIGHT_YES,
    locale = SOURCE_LOCALE,
)
@Preview(
    name = "font20-tall-dark",
    widthDp = STANDARD_PHONE_WIDTH_DP,
    heightDp = TALL_PHONE_HEIGHT_DP,
    fontScale = 2.0f,
    uiMode = UI_MODE_NIGHT_YES,
    locale = SOURCE_LOCALE,
)
annotation class TallWorstCaseFontPreviews

/** The height of the tall window [TallWorstCaseFontPreviews] draws in. */
const val TALL_PHONE_HEIGHT_DP = 1150
