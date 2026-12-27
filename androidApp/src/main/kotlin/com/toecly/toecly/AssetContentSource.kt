package com.toecly.toecly

import android.content.res.AssetManager
import com.toecly.core.content.ContentSource

/** The question and word lots packed in the APK. */
class AssetContentSource(private val assets: AssetManager) : ContentSource {
    override fun list(folder: String): List<String> = assets.list(folder).orEmpty().toList()

    override fun readText(path: String): String = assets.open(path).bufferedReader().use { it.readText() }
}
