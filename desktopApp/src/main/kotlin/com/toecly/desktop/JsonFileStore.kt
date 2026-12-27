package com.toecly.desktop

import com.toecly.core.storage.LocalStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import java.io.File
import java.io.IOException
import java.nio.file.Files
import java.nio.file.StandardCopyOption.ATOMIC_MOVE
import java.nio.file.StandardCopyOption.REPLACE_EXISTING
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

/**
 * One JSON file, held in memory and written in the background. The file and its keys are those of
 * the Flutter app (1.x), so an update keeps all the progress.
 */
class JsonFileStore(private val file: File) : LocalStore {
    private val values: MutableMap<String, JsonElement> = load()
    private var isSaved = true
    private val changes = Channel<Unit>(Channel.CONFLATED)

    init {
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            for (change in changes) {
                delay(300.milliseconds) // an answer writes several keys
                while (!save()) delay(2.seconds)
            }
        }
    }

    @Synchronized
    override fun read(key: String): String? = (values["flutter.$key"] as? JsonPrimitive)?.takeIf { it.isString }?.content

    @Synchronized
    override fun write(key: String, value: String) {
        values["flutter.$key"] = JsonPrimitive(value)
        isSaved = false
        changes.trySend(Unit)
    }

    /**
     * Writes what changed. Goes through a second file, so a crash or a full disk leaves the last good one.
     * Returns false when it failed, for example while an antivirus holds the file.
     */
    @Synchronized
    fun save(): Boolean {
        if (isSaved) return true
        return try {
            file.parentFile.mkdirs()
            val new = file.resolveSibling("${file.name}.new")
            new.writeText(JsonObject(values).toString())
            Files.move(new.toPath(), file.toPath(), REPLACE_EXISTING, ATOMIC_MOVE)
            isSaved = true
            true
        } catch (_: IOException) {
            false
        }
    }

    private fun load(): MutableMap<String, JsonElement> {
        if (!file.exists()) return mutableMapOf()
        val saved = runCatching { Json.parseToJsonElement(file.readText()) }.getOrNull() as? JsonObject
        // Unreadable: start again, but keep the file so its content can still be saved by hand.
        if (saved == null) file.copyTo(file.resolveSibling("${file.name}.unreadable"), overwrite = true)
        return saved.orEmpty().toMutableMap()
    }
}
