package com.toecly.core.content

/** Where the bundled question and word lots are read from. Paths are relative to `assets/`. */
interface ContentSource {
    /** File names (not paths) directly inside [folder], or an empty list when it does not exist. */
    fun list(folder: String): List<String>

    fun readText(path: String): String
}

/** Paths of the lots of [folder]. `sample*.json` files are format examples, not real content. */
internal fun ContentSource.lotPaths(folder: String): List<String> = list(folder)
    .filter { it.endsWith(".json") && !it.startsWith("sample") }
    .sorted()
    .map { "$folder/$it" }
