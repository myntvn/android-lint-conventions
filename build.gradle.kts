plugins {
    `kotlin-dsl`
}

group = "io.github.myntvn"
version = "0.1.0-SNAPSHOT"

dependencies {
    // The consuming project brings its own AGP
    compileOnly(libs.android.gradlePlugin)
    // Shipped with the plugin, so consuming projects don't declare them
    implementation(libs.spotless.gradlePlugin)
    implementation(libs.detekt.gradlePlugin)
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

tasks.validatePlugins {
    enableStricterValidation = true
    failOnWarning = true
}
