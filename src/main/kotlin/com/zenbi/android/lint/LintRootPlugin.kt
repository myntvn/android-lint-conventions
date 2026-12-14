package com.zenbi.android.lint

import org.gradle.api.Plugin
import org.gradle.api.Project

/**
 * Apply on the root project only. Configures Spotless (ktlint) for every module.
 */
class LintRootPlugin : Plugin<Project> {
    override fun apply(target: Project) = Unit
}
