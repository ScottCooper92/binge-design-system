package com.binge.designsystem.catalog

/** The preview matrix a screenshot frame renders a sample under: one entry per multipreview annotation in `preview/`. */
enum class FrameMatrix {
    Component,
    WorstCaseFont,
    FontScale,
    Locale,
    LargestFont,
    ScreenState,
    ScreenWidth,
    TabletScreen,
}

/**
 * Declares one screenshot frame of the sample it sits on: its [name] is the frame's function name in the test class, which the
 * baseline PNG is named after, and [matrix] is the set of previews it renders under. The class is the sample file's name plus
 * `ScreenshotTest`. A sample with several frames repeats the annotation. The default [name] is the sample's own name without
 * `Sample`, and the default [matrix] is [FrameMatrix.Component].
 *
 * Keep it on one line, above `@Composable`, so the catalog's line scan reads it. It has no effect at build time yet: the
 * `@PreviewTest` wrappers in `src/screenshotTest` are still written by hand and these mirror them.
 */
@Target(AnnotationTarget.FUNCTION)
@Retention(AnnotationRetention.SOURCE)
@Repeatable
annotation class Frame(
    val name: String = "",
    val matrix: Array<FrameMatrix> = [FrameMatrix.Component],
)
