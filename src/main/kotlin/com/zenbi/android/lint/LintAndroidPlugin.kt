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
import org.gradle.kotlin.dsl.withType

/**
 * Apply on each Android module. Configures detekt and, once AGP is applied, Android Lint.
 *
 * Overrides on top of detekt's defaults live in `config/detekt/detekt.yml`, Android Lint issue severities in
 * `config/lint/lint.xml`. Formatting rules are left to Spotless/ktlint.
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

        extensions.configure<DetektExtension> {
            buildUponDefaultConfig.set(true)
            config.setFrom(rootConfigFile("detekt/detekt.yml"))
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
        lint.lintConfig = rootConfigFile("lint/lint.xml")
        lint.abortOnError = true
        lint.warningsAsErrors = true
    }

    private fun Project.rootConfigFile(path: String) =
        isolated.rootProject.projectDirectory.file("config/$path").asFile
}
