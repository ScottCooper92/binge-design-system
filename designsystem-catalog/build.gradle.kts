import org.gradle.process.ExecOperations
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import javax.inject.Inject

plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ktlint)
    alias(libs.plugins.screenshot)
}

/**
 * The phone design system's catalog: every `…Sample()` and `…Demo()` that shows a component in the debug-only catalog app, and the
 * `@PreviewTest` frames that render the samples against the committed baselines.
 *
 * A module of its own so that none of it ships in `:designsystem`. A consumer includes that module with `includeBuild` and compiles
 * only the components, not about 18,000 lines of samples no app imports. Only `catalog-app` and `catalog-registry` depend on this one.
 */
group = "com.binge"

android {
    namespace = "com.binge.designsystem.catalog"
    compileSdk {
        version = release(37) { minorApiLevel = 1 }
    }

    defaultConfig {
        minSdk = 26
    }

    buildFeatures { compose = true }
    experimentalProperties["android.experimental.enableScreenshotTest"] = true

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    testOptions {
        // The tests drive Robolectric on the JVM against samples built out of dimensionResource, so they need the merged
        // Android resources on the unit-test classpath.
        unitTests.isIncludeAndroidResources = true
    }

    kotlin {
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_17)
            freeCompilerArgs.add("-opt-in=kotlin.RequiresOptIn")
            freeCompilerArgs.add("-opt-in=com.binge.designsystem.component.DesignSystemInternalApi")
        }
    }
}

ktlint {
    filter {
        exclude { it.file.path.contains("generated/") }
    }
}

tasks.withType<Test>().configureEach {
    // The screenshot tasks are Test tasks too. An empty screenshotTest source set would otherwise fail on discovering no tests,
    // and the plugin warns unless maxParallelForks is 1.
    if (name.contains("ScreenshotTest")) {
        failOnNoDiscoveredTests = false
        doFirst { maxParallelForks = 1 }
    }
    // validate*ScreenshotTest's cache key does not track the rendered output it compares against, so a cached run can validate
    // a stale render. Always re-render live, as :designsystem does.
    if (name.startsWith("validate") && name.contains("ScreenshotTest")) {
        doNotTrackState("Renders against live sources; a cached render gives a false pass or fail")
    }
}

dependencies {
    val composeBom = platform(libs.compose.bom)
    api(project(":designsystem"))
    api(composeBom)
    implementation(libs.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.window)
    implementation(libs.coil.compose)
    debugImplementation(libs.compose.ui.tooling)

    // The samples' own tests: the geometry, clipping and wiring checks that render a sample. The rule, themes and shadows they
    // share are :designsystem's test fixtures.
    testImplementation(testFixtures(project(":designsystem")))
    testImplementation(libs.junit4)
    testImplementation(libs.robolectric)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(composeBom)
    testImplementation(libs.compose.ui.test.junit4)
    testImplementation(libs.androidx.window.testing)
    debugImplementation(libs.compose.ui.test.manifest)

    screenshotTestImplementation(composeBom)
    screenshotTestImplementation(libs.compose.ui.tooling)
    screenshotTestImplementation(libs.screenshot.validation.api)
}

/**
 * Writes the `@PreviewTest` class of every sample file that carries `@Frame` annotations, by running `:catalog-registry`, into the
 * `screenshotTest` source set. The class is `<File>ScreenshotTest` and each function is a `@Frame`, so the baselines keep the names
 * the hand-written wrappers gave them. A file with a wrapper that no `@Frame` can describe keeps its hand-written class in
 * `src/screenshotTest`.
 */
abstract class GenerateScreenshotFrames
    @Inject
    constructor(
        private val exec: ExecOperations,
    ) : DefaultTask() {
        @get:InputFiles
        @get:PathSensitive(PathSensitivity.RELATIVE)
        abstract val samples: ConfigurableFileCollection

        @get:Classpath
        abstract val generator: ConfigurableFileCollection

        @get:OutputDirectory
        abstract val outputDir: DirectoryProperty

        @get:Internal
        abstract val samplesDir: DirectoryProperty

        @TaskAction
        fun generate() {
            val out = outputDir.get().asFile.also { it.deleteRecursively() }
            exec.javaexec {
                classpath = generator
                mainClass.set("com.binge.designsystem.catalogregistry.FrameGenerator")
                args(out.absolutePath, "com.binge.designsystem.catalog", samplesDir.get().asFile.absolutePath)
            }
        }
    }

val frameGenerator = configurations.create("frameGenerator") {
    isCanBeConsumed = false
    isCanBeResolved = true
}

dependencies {
    frameGenerator(project(":catalog-registry"))
}

val catalogSampleSources = layout.projectDirectory.dir("src/main/kotlin/com/binge/designsystem/catalog")

androidComponents {
    onVariants { variant ->
        variant.nestedComponents.filter { it.name.contains("creenshotTest") }.forEach { nested ->
            val generate = tasks.register<GenerateScreenshotFrames>(
                "generate${variant.name.replaceFirstChar { it.uppercase() }}ScreenshotFrames",
            ) {
                samples.from(fileTree(catalogSampleSources) { include("**/*.kt") })
                samplesDir.set(catalogSampleSources)
                generator.from(configurations.named("frameGenerator"))
                outputDir.set(layout.buildDirectory.dir("generated/screenshotFrames/${variant.name}"))
            }
            nested.sources.kotlin?.addGeneratedSourceDirectory(generate, GenerateScreenshotFrames::outputDir)
        }
    }
}
