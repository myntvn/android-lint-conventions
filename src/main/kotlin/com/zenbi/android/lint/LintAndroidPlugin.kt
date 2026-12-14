package com.zenbi.android.lint

import com.android.build.api.dsl.ApplicationExtension
import com.android.build.api.dsl.LibraryExtension
import com.android.build.api.dsl.Lint
import dev.detekt.gradle.Detekt
import dev.detekt.gradle.extensions.DetektExtension
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies
import org.gradle.kotlin.dsl.register
import org.gradle.kotlin.dsl.withType

/**
 * Apply on each Android module. Configures detekt and, once AGP is applied, Android Lint.
 *
 * Defaults are bundled in the plugin. Projects can add their own `config/detekt/detekt.yml` (layered on top of the
 * bundled detekt config) and `config/lint/lint.xml`. Formatting rules are left to Spotless/ktlint.
 */
class LintAndroidPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            configureDetekt()

            pluginManager.withPlugin("com.android.application") {
                extensions.configure<ApplicationExtension> {
                    configureAndroidLint(lint)
                    // Lint library modules as part of the app's run: one report, each issue reported once
                    lint.checkDependencies = true
                }
            }
            pluginManager.withPlugin("com.android.library") {
                extensions.configure<LibraryExtension> {
                    configureAndroidLint(lint)
                }
            }
        }
    }

    private fun Project.configureDetekt() {
        pluginManager.apply("dev.detekt")

        val bundledConfig = tasks.register<WriteBundledConfigTask>("writeBundledDetektConfig") {
            content.set(readBundledConfig("detekt.yml"))
            outputFile.set(layout.buildDirectory.file("lint-conventions/detekt.yml"))
        }
        // Optional, and read at execution time so adding or removing it needs no reconfiguration
        val projectConfig = objects.fileCollection()
            .from(rootConfigFile("detekt/detekt.yml"))
            .filter { it.isFile }

        extensions.configure<DetektExtension> {
            buildUponDefaultConfig.set(true)
            // Later files override earlier ones
            config.setFrom(bundledConfig.flatMap { it.outputFile }, projectConfig)
            parallel.set(true)
        }

        tasks.withType<Detekt>().configureEach {
            reports {
                html.required.set(true)
                sarif.required.set(true)
                checkstyle.required.set(false)
                markdown.required.set(false)
            }
        }

        dependencies {
            add("detektPlugins", Versions.COMPOSE_RULES_DETEKT)
        }
    }

    private fun Project.configureAndroidLint(lint: Lint) {
        lint.abortOnError = true
        lint.warningsAsErrors = true
        // Version-freshness checks depend on what was released today, not on the code, so with warningsAsErrors
        // they would break unrelated builds. Dependency updates are handled separately.
        lint.disable += setOf("GradleDependency", "AndroidGradlePluginVersion", "NewerVersionAvailable", "OldTargetApi")

        val projectConfig = rootConfigFile("lint/lint.xml")
        if (projectConfig.isFile) {
            lint.lintConfig = projectConfig
        }
    }

    private fun Project.rootConfigFile(path: String) =
        isolated.rootProject.projectDirectory.file("config/$path").asFile
}
