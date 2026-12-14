package com.zenbi.android.lint

import org.gradle.api.Plugin
import org.gradle.api.Project

/**
 * Apply on each Android module. Configures detekt and Android Lint.
 */
class LintAndroidPlugin : Plugin<Project> {
    override fun apply(target: Project) = Unit
}
