import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ktlint)
    alias(libs.plugins.screenshot)
    alias(libs.plugins.android.junit5)
}

/**
 * The design system's television layer: the tv-material components and the focus units a companion's TV
 * surface is built from — the theme projected from the same tokens as the phone theme, the focus groups and
 * indicator, the shell's top bar, the button, the card row, the message plate, and the preview matrix.
 *
 * A module of its own rather than more of `:designsystem` because Material 3 and tv-material must not be
 * mixed: they ship separate `MaterialTheme` trees, and the wrong import compiles cleanly and renders subtly
 * wrong. `checkTvMaterialSeparation` below holds the line the same way Binge's build does.
 */
group = "com.binge"

android {
    namespace = "com.binge.designsystem.tv"
    compileSdk {
        version = release(37) { minorApiLevel = 1 }
    }

    defaultConfig {
        minSdk = 26
    }

    buildFeatures { compose = true }
    experimentalProperties["android.experimental.enableScreenshotTest"] = true

    testOptions {
        // The focus tests drive Robolectric on the JVM against composables built out of dimensionResource,
        // so they need the merged Android resources on the unit-test classpath.
        unitTests.isIncludeAndroidResources = true
    }

    // Publishes the adverse-schedule focus harness to this module's own test source set — a target that
    // arrives frames late is a property of the arrival claims that live here, so the fixture belongs beside them
    // rather than being hand-rolled per test.
    testFixtures {
        enable = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlin {
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_17)
            freeCompilerArgs.add("-opt-in=kotlin.RequiresOptIn")
        }
    }

    lint {
        error +=
            setOf(
                "MissingTranslation",
                "ExtraTranslation",
                "MissingQuantity",
                "UnusedQuantity",
                "StringFormatMatches",
                "StringFormatCount",
            )
    }
}

ktlint {
    filter {
        exclude { it.file.path.contains("generated/") }
    }
}

tasks.withType<Test>().configureEach {
    if (name.contains("ScreenshotTest")) {
        failOnNoDiscoveredTests = false
        doFirst { maxParallelForks = 1 }
    }
    if (name.startsWith("validate") && name.contains("ScreenshotTest")) {
        doNotTrackState("Renders against live sources; a cached render gives a false pass or fail")
    }
}

/**
 * TV source imports only `androidx.tv.material3`; the phone module imports only `androidx.compose.material3`.
 * The one sanctioned crossing is the token adapter, which reads the phone theme's colour scheme to project the
 * TV one slot for slot, and it is named here rather than in a file so the list cannot grow quietly.
 */
val tvMaterialSeparationAllowlist = setOf("designsystem-tv/src/main/kotlin/com/binge/designsystem/tv/theme/BingeTvTokens.kt")

val checkTvMaterialSeparation = tasks.register("checkTvMaterialSeparation") {
    group = "verification"
    description = "Checks that Material 3 and tv-material stay on their own sides of the TV seam."
    val root = rootProject.layout.projectDirectory.asFile
    val tvSources = fileTree(layout.projectDirectory.dir("src")) { include("**/*.kt") }
    val phoneSources =
        fileTree(rootProject.layout.projectDirectory.dir("designsystem/src")) { include("**/*.kt") } +
            fileTree(rootProject.layout.projectDirectory.dir("designsystem-catalog/src")) { include("**/*.kt") }
    // The catalog app holds both sides in one module, split by package: `tv/` is TV source, everything
    // else is phone or shared source, and the shared `registry/` and `overrides/` packages import neither.
    val catalogAppSources = fileTree(rootProject.layout.projectDirectory.dir("catalog-app/src")) { include("**/*.kt") }
    inputs.files(tvSources, phoneSources, catalogAppSources)
    val allowlist = tvMaterialSeparationAllowlist
    doLast {
        val violations = mutableListOf<String>()

        fun scan(
            files: Iterable<File>,
            forbidden: String,
            side: String,
        ) {
            files.forEach { file ->
                val relative = file.relativeTo(root).invariantSeparatorsPath
                if (relative in allowlist) return@forEach
                file.readLines().forEachIndexed { index, line ->
                    val trimmed = line.trimStart()
                    if (trimmed.startsWith("import ") && trimmed.removePrefix("import ").trim().startsWith("$forbidden.")) {
                        violations += "$relative:${index + 1}: $side imports ${trimmed.removePrefix("import ").trim()}"
                    }
                }
            }
        }
        scan(tvSources.files, "androidx.compose.material3", "TV source")
        scan(phoneSources.files, "androidx.tv", "phone source")

        fun File.inCatalogPackage(vararg names: String) = invariantSeparatorsPath.let { path -> names.any { "/catalogapp/$it/" in path } }
        val catalogFiles = catalogAppSources.files
        scan(catalogFiles.filter { it.inCatalogPackage("tv") }, "androidx.compose.material3", "catalog TV source")
        scan(catalogFiles.filterNot { it.inCatalogPackage("tv") }, "androidx.tv", "catalog phone or shared source")
        scan(catalogFiles.filter { it.inCatalogPackage("registry", "overrides") }, "androidx.compose.material3", "catalog shared source")
        if (violations.isNotEmpty()) {
            throw GradleException(
                "Material 3 and tv-material must not be mixed. TV source may only use androidx.tv.material3; " +
                    "phone source may only use androidx.compose.material3.\n\nViolations:\n" +
                    violations.joinToString("\n") { "  $it" },
            )
        }
    }
}

tasks.named("check") { dependsOn(checkTvMaterialSeparation) }

dependencies {
    val composeBom = platform(libs.compose.bom)
    api(composeBom)
    // The tokens — BingeColors, BingeShapes, the typography, the dimens — and the formatters. Its Material 3
    // components are not reusable from here; a TV surface gets its own, projected from the same tokens.
    api(project(":designsystem"))
    // tv-material replaces compose-material3 here rather than sitting alongside it.
    api(libs.tv.material)
    api(libs.compose.ui)
    implementation(libs.compose.material.icons)
    implementation(libs.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    // The step-flow templates install the system Back handler for the step they show.
    implementation(libs.androidx.activity.compose)
    // The QR code encodes its payload here rather than taking a bitmap, so it draws at panel size.
    implementation(libs.qrcodegen)
    // The initials avatar loads a remote avatar where one is given, through the same Coil stack as the phone's.
    implementation(libs.coil.compose)
    implementation(libs.coil.network.okhttp)
    debugImplementation(libs.compose.ui.tooling)

    screenshotTestImplementation(composeBom)
    screenshotTestImplementation(libs.compose.ui.tooling)
    screenshotTestImplementation(libs.screenshot.validation.api)

    // JUnit 5 for the plain tests; the vintage engine runs the JUnit4-style Robolectric tests on the same
    // platform, exactly as :designsystem arranges it. The focus units are the reason this module needs the
    // Compose test stack at all: their contracts are about where focus lands, which is only observable by
    // driving a real composition.
    // TvFilterGridPageStaleResultsTest drives the grid with a LoadState; the library's main code no longer uses paging.
    testImplementation(libs.paging.common)
    testImplementation(libs.junit.jupiter.api)
    testRuntimeOnly(libs.junit.jupiter.engine)
    testImplementation(libs.junit4)
    testRuntimeOnly(libs.junit.vintage.engine)
    testImplementation(libs.robolectric)
    testImplementation(composeBom)
    testImplementation(libs.compose.ui.test.junit4)
    testImplementation(testFixtures(project(":designsystem")))
    debugImplementation(libs.compose.ui.test.manifest)

    // The adverse-schedule fixture's compile surface is Compose + compose-ui-test, the same stack the focus
    // tests it feeds already carry.
    testFixturesImplementation(composeBom)
    testFixturesImplementation(libs.compose.ui)
    testFixturesImplementation(libs.compose.ui.test.junit4)
    // LeanbackRule sets a system feature through Robolectric's package-manager shadow.
    testFixturesImplementation(libs.robolectric)
    // MainThreadImageLoaderRule replaces Coil's singleton loader.
    testFixturesImplementation(libs.coil.compose)
}
