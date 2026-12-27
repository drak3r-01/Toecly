package com.toecly.core.content

import java.io.File

/** Lots stored as plain files: the Windows app and the tests. Android reads them from the APK. */
class FolderContentSource(private val root: File) : ContentSource {
    override fun list(folder: String): List<String> = root.resolve(folder).list()?.sorted().orEmpty()

    override fun readText(path: String): String = root.resolve(path).readText()
}
