# CI triage

How CI goes red here, and what the correct fix is. `author-ci-fix` gets **one** repair attempt per
commit, so the point of this table is to spend it on the right thing.

CI has these jobs, and `build` is the gate: it is a summary, red unless `check` and every `screenshots` shard succeeded. `check` runs `./gradlew build --continue`
(compile, unit tests, ktlint, lint). `screenshots` runs `validateDebugScreenshotTest` in three shards, each a third of the `@PreviewTest` classes by sorted name; its job
log shows which classes it ran, and `scripts/screenshot-shard.sh update <shard> 3` prints the same classes to re-record locally. The others are `actionlint` and `nightly-report`.
Look in the failed part, not in `build`: its log only says which part was red. `--continue` means a red run usually shows more
than one failure — fix them all, or say which you did not.

| Symptom | What it means | Correct fix |
| --- | --- | --- |
| `ktlintMainSourceSetCheck` / `ktlintTestSourceSetCheck` failed | Formatting. Import order, indentation, wrapping, trailing commas. | `./gradlew ktlintFormat`, which formats every module, then read the diff before committing — it reformats, it does not think. **Never** a baseline or a `ktlint-disable` comment. |
| `validateDebugScreenshotTest` / `reports/screenshotTest/` | A `@PreviewTest` frame no longer matches its committed PNG, or a new frame has no PNG. The report carries expected, actual and diff. | If every differing frame renders a component this PR's own diff changed, run `./gradlew updateDebugScreenshotTest` scoped to those classes (`--tests`), look at the PNGs, and commit only those PNGs with the code; the workflow posts each frame's before and after on the PR. A differing frame for a component the PR did not touch is a regression or a stale base: stop and say so. A render error or an out-of-memory failure is not a diff: never re-record on one. Never delete a baseline to get green. |
| `checkTvMaterialSeparation` | A `designsystem-tv` file imports `androidx.compose.material3`, or a phone file imports `androidx.tv`. The two must not mix. | Use the equivalent on the right side of the seam. The one sanctioned crossing is `BingeTvTokens.kt`, named in `designsystem-tv/build.gradle.kts`; never add to that list to get green. |
| `checkLibraryScope` | A main file imports a dispatcher, a data store, a network client, a view model base class or a work scheduler. The scope rule in `CLAUDE.md` rules these out. The error names the file and the import. | Move the code to the app or an app-side shared library. **Never** add a file to `libraryScopeExceptions` in `designsystem/build.gradle.kts` to get green. |
| `lintDebug` / `lint-results-*.html` | Android lint. Only six checks are raised to error, all about translations: a string missing its Spanish translation or one with no English source, a plural quantity missing or unused, a format placeholder that does not match. Other findings are warnings and do not fail the build. | Fix the finding. A `@Suppress` needs a reason in the code, and `lint-baseline.xml` is never the answer. |
| `generate<Variant>CatalogRegistry` | The catalog app's generator found a malformed sample: a public `…Sample` or `…Demo` that takes parameters or is not composable, an annotation that runs over several lines, a sample with no KDoc, or a sample in a sub-package of `catalog/`. The error names the file and line. | Fix the sample. Make it a public no-parameter composable, put each annotation on one line, give it a KDoc whose first sentence describes it (the catalog shows and searches that sentence), and keep samples directly in `catalog/`. A helper that is not a sample can be private or internal. |
| `checkComponentIndex` | `docs/components.md` is out of date with the public composables, or a public composable's KDoc lacks `@need` or `@group`. | Run `./gradlew generateComponentIndex` and commit `docs/components.md`, or add the missing `@need`/`@group` to the KDoc. Never edit the index by hand. |
| Kotlin compile error | Ordinary. | Fix it. If the fix changes a **public** signature, say so in the PR body — see below. |
| Unit test failure | Ordinary. | Fix the code, not the assertion, unless the assertion is provably the thing that is wrong. |
| `Unresolved reference` after adding a dependency | The catalog and the module's `build.gradle.kts` disagree, or the dependency is not in `libs.versions.toml`. | Add it to the catalog at the root, not as a hardcoded coordinate. |
| Gradle configuration failure mentioning Compose or AGP | A version in `libs.versions.toml` moved. | Check it against Binge's catalog before changing it. These versions are shared. |

## The one that is not in the table

**A green build here does not mean a green build in the consumers.**

`consumer-check` compiles binge-seerr, binge-archive and ephyra informationally, and Binge is
private and is not compiled. If a repair changes a public signature — a parameter, a return type, a
component's name — it is a change in four other codebases that will not notice until their next sync.

That is not a reason to avoid the fix. It is a reason to say so, in the PR body, rather than letting
green be read as safe.

## What not to do

- Do not add a baseline, an exclusion, or a suppression to make a gate pass.
- Do not disable a test.
- Do not widen a version range to dodge a conflict.

If the only way to green is through one of those, stop and say so. A stopped attempt with a clear
explanation is worth more than a green build that hid something.
