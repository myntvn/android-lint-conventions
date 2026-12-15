plugins {
    `kotlin-dsl`
    alias(libs.plugins.maven.publish)
}

group = "io.github.myntvn"
version = "0.1.0"

dependencies {
    // The consuming project brings its own AGP
    compileOnly(libs.android.gradlePlugin)
    // Shipped with the plugin, so consuming projects don't declare them
    implementation(libs.spotless.gradlePlugin)
    implementation(libs.detekt.gradlePlugin)
}

// Bakes tool versions from the catalog into the plugin, so consuming projects don't need them in their own catalog
val generateVersions = tasks.register("generateVersions") {
    val composeRules = libs.compose.rules.detekt.get()
    val versions = mapOf(
        "KTLINT" to libs.versions.ktlint.get(),
        "COMPOSE_RULES_DETEKT" to "${composeRules.module}:${composeRules.versionConstraint.requiredVersion}",
    )
    val outputDir = layout.buildDirectory.dir("generated/sources/versions/kotlin")
    inputs.properties(versions)
    outputs.dir(outputDir)

    doLast {
        val constants = versions.entries.joinToString("\n") { (name, value) ->
            "    const val $name = \"$value\""
        }
        val file = outputDir.get().file("com/zenbi/android/lint/Versions.kt").asFile
        file.parentFile.mkdirs()
        file.writeText(
            """
            |package com.zenbi.android.lint
            |
            |internal object Versions {
            |$constants
            |}
            |
            """.trimMargin(),
        )
    }
}

kotlin.sourceSets.main {
    kotlin.srcDir(generateVersions)
}

gradlePlugin {
    plugins {
        register("lint") {
            id = "io.github.myntvn.lint"
            implementationClass = "com.zenbi.android.lint.LintRootPlugin"
        }

        register("lintAndroid") {
            id = "io.github.myntvn.lint.android"
            implementationClass = "com.zenbi.android.lint.LintAndroidPlugin"
        }
    }
}

// Credentials and signing key are read from ~/.gradle/gradle.properties, never from this repo
mavenPublishing {
    publishToMavenCentral()
    signAllPublications()

    pom {
        name = "Android Lint Conventions"
        description = "Gradle plugins that set up Spotless (ktlint), detekt and Android Lint for Android projects."
        inceptionYear = "2026"
        url = "https://github.com/myntvn/android-lint-conventions"
        licenses {
            license {
                name = "MIT License"
                url = "https://opensource.org/licenses/MIT"
                distribution = "repo"
            }
        }
        developers {
            developer {
                id = "myntvn"
                name = "Nguyen Thien My"
                url = "https://github.com/myntvn"
            }
        }
        scm {
            url = "https://github.com/myntvn/android-lint-conventions"
            connection = "scm:git:git://github.com/myntvn/android-lint-conventions.git"
            developerConnection = "scm:git:ssh://git@github.com/myntvn/android-lint-conventions.git"
        }
    }
}

tasks.validatePlugins {
    enableStricterValidation = true
    failOnWarning = true
}
