package com.zenbi.android.lint

import org.gradle.api.DefaultTask
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.provider.Property
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.OutputFile
import org.gradle.api.tasks.TaskAction
import org.gradle.work.DisableCachingByDefault

/**
 * Writes a config file bundled in the plugin jar to disk, for tools that only accept files.
 * The content is the task input, so a plugin update that changes it reruns the task.
 */
@DisableCachingByDefault(because = "Writing a small file is faster than a cache lookup")
abstract class WriteBundledConfigTask : DefaultTask() {
    @get:Input
    abstract val content: Property<String>

    @get:OutputFile
    abstract val outputFile: RegularFileProperty

    @TaskAction
    fun write() {
        outputFile.get().asFile.writeText(content.get())
    }
}

internal fun readBundledConfig(name: String): String =
    checkNotNull(WriteBundledConfigTask::class.java.getResource(name)) { "Bundled config $name not found" }
        .readText()
