# Android Lint Conventions

Gradle plugins that set up three linters for Android projects. Each one owns a separate category, so they never report the same problem twice.

| Tool | Owns |
|---|---|
| **Spotless** (runs **ktlint**) | Formatting: whitespace, wrapping, imports, trailing commas, file and constant naming |
| **detekt** (+ [Compose rules](https://mrmans0n.github.io/compose-rules/)) | Code quality: complexity, naming, potential bugs, coroutines, Compose best practices |
| **Android Lint** | Android correctness: API levels, manifest, resources, accessibility, Compose runtime |

| Plugin ID | Apply to | Configures |
|---|---|---|
| `io.github.myntvn.lint` | Root project only | Spotless with ktlint for every `*.kt` and `*.kts` file in the repo |
| `io.github.myntvn.lint.android` | Each Android module | detekt with Compose rules, and Android Lint once AGP is applied |

Tool versions ship with the plugin, so projects don't declare Spotless, ktlint, detekt or the Compose rules themselves.

## Setup

**1. Repositories.** `settings.gradle.kts` must list `mavenCentral()` under `pluginManagement`. New Android Studio projects already do.

**2. Version catalog** (`gradle/libs.versions.toml`):

```toml
[versions]
myntvnLint = "0.1.0"

[plugins]
myntvn-lint-root = { id = "io.github.myntvn.lint", version.ref = "myntvnLint" }
myntvn-lint-android = { id = "io.github.myntvn.lint.android", version.ref = "myntvnLint" }
```

Avoid naming the aliases `lint` and `lint-android`: when one alias is a prefix of another, Gradle can't generate the `libs.plugins.*` accessors.

**3. Root `build.gradle.kts`:**

```kotlin
plugins {
    alias(libs.plugins.myntvn.lint.android) apply false
    alias(libs.plugins.myntvn.lint.root)
}
```

**4. Each Android module.** With convention plugins in `build-logic`, apply it from the application and library convention plugins:

```kotlin
pluginManager.apply("io.github.myntvn.lint.android")
```

The `apply false` in step 3 puts the plugin on the build classpath, so `build-logic` doesn't need a dependency on it. Without `build-logic`, add `alias(libs.plugins.myntvn.lint.android)` to each module's `plugins { }` block instead.

**5. `.editorconfig`** at the repo root. ktlint and Android Studio both read it:

```editorconfig
root = true

[*]
charset = utf-8
end_of_line = lf
indent_style = space
indent_size = 4
insert_final_newline = true
trim_trailing_whitespace = true

[*.{yml,yaml}]
indent_size = 2

[*.{kt,kts}]
ktlint_code_style = ktlint_official
max_line_length = 120
ij_kotlin_allow_trailing_comma = true
ij_kotlin_allow_trailing_comma_on_call_site = true
# Composables are PascalCase by convention
ktlint_function_naming_ignore_when_annotated_with = Composable
# Keeps `val x = Foo(` on one line instead of wrapping after `=`
ktlint_standard_multiline-expression-wrapping = disabled
```

## Project overrides

Both files are optional and are picked up without any build changes.

- **`config/detekt/detekt.yml`** is layered on top of the [bundled config](src/main/resources/com/zenbi/android/lint/detekt.yml) and wins on conflicts. Put project-specific settings here, such as the Compose `CompositionLocalAllowlist`.
- **`config/lint/lint.xml`** is passed to Android Lint as its config file. The checks the plugin disables (see below) can't be re-enabled from here.

## Commands

```bash
./gradlew spotlessApply        # Reformat everything
./gradlew spotlessCheck        # Verify formatting without changing files
./gradlew detekt               # Code quality, all source sets, fast (no type resolution)
./gradlew detektMain           # Code quality with type resolution, slower, catches more
./gradlew :app:lintDebug       # Android Lint for the app and every module it depends on
./gradlew check                # All of the above except detektMain, plus unit tests
```

Reports are in `<module>/build/reports/detekt/` and `app/build/reports/lint-results-debug.html`.

## What the plugins set

**Spotless**

- One instance on the root project. ktlint works on text, so `**/*.kt` and `**/*.kts` targets cover every module, plus root scripts and `build-logic/`, which belong to no module.
- Formatting rules come from the project's `.editorconfig`.

**detekt**

- Builds on detekt's default config (`buildUponDefaultConfig`); the bundled file only holds overrides.
- `MaxLineLength`, `NewLineAtEndOfFile`, `WildcardImport` and `TrailingWhitespace` are disabled because ktlint owns formatting.
- `FunctionNaming` and `LongParameterList` ignore `@Composable`; `LongMethod` and `UnusedPrivateFunction` ignore `@Preview`.
- HTML and SARIF reports.
- Uses detekt **2.0.0-alpha** because 1.23.x doesn't support Kotlin 2.4.
- The bundled config is written to `build/lint-conventions/detekt.yml` by the `writeBundledDetektConfig` task, because detekt only reads config files from disk.

**Android Lint**

- `abortOnError = true` and `warningsAsErrors = true`.
- `GradleDependency`, `AndroidGradlePluginVersion`, `NewerVersionAvailable` and `OldTargetApi` are disabled. They depend on what was released today rather than on the code, so with `warningsAsErrors` they would break unrelated builds. Handle dependency updates separately.
- Application modules also get `checkDependencies = true`, so `:app:lintDebug` covers the library modules in one report and reports each issue once.

**Not covered:** pure Kotlin/JVM modules. Detekt would work there, but the plugin is only tested with Android modules.

## Development

Test changes against a real project before releasing, using a composite build in that project's `settings.gradle.kts`:

```kotlin
pluginManagement {
    includeBuild("../android-lint-conventions")
}
```

With `includeBuild`, the version in the project's catalog is ignored. Alternatively, run `./gradlew publishToMavenLocal` here and add `mavenLocal()` to the project's `pluginManagement.repositories`.

### Upgrading a tool

Tool versions are in `gradle/libs.versions.toml`. `ktlint` and `composeRules` are baked into a generated `Versions` object at build time. When upgrading detekt or the Compose rules, check the Compose rules POM: it must target the same detekt version.

### Releasing

1. Bump `version` in `build.gradle.kts`. Published versions are permanent and can't be replaced.
2. `./gradlew publishToMavenCentral`. Credentials and the signing key come from `~/.gradle/gradle.properties`.
3. On [central.sonatype.com](https://central.sonatype.com) → **View Deployments**, wait for **Validated**, then click **Publish**.
4. It takes 10–30 minutes before the new version can be downloaded.

## License

[MIT](LICENSE)
