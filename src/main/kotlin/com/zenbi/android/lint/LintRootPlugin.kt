package com.zenbi.android.lint

import com.diffplug.gradle.spotless.SpotlessExtension
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure

/**
 * Apply on the root project only: Spotless targets cover every module, and ktlint reads rules from `.editorconfig`.
 */
class LintRootPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            pluginManager.apply("com.diffplug.spotless")

            extensions.configure<SpotlessExtension> {
                kotlin {
                    target("**/*.kt")
                    targetExclude("**/build/**")
                    ktlint(Versions.KTLINT)
                }
                kotlinGradle {
                    target("**/*.kts")
                    targetExclude("**/build/**")
                    ktlint(Versions.KTLINT)
                }
            }
        }
    }
}
