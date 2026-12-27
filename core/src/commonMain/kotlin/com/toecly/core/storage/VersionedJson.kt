package com.toecly.core.storage

import com.toecly.core.content.asInt
import com.toecly.core.content.asObject
import com.toecly.core.content.parseJsonOrNull
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive

/**
 * Data is stored as `{"version": 1, "data": ...}`. The keys and shapes are those of the former
 * Flutter app (1.x), whose progress must stay readable. To change the shape stored under a key,
 * raise its version and convert the older one when reading it.
 */
private const val VERSION = 1

/** The data stored under [key], or null when it is absent, corrupted or written by a newer app. */
internal fun LocalStore.readJson(key: String): JsonElement? {
    val stored = read(key)?.let(::parseJsonOrNull).asObject ?: return null
    return stored["data"].takeIf { stored["version"].asInt == VERSION }
}

/** Data stored by a newer app is never overwritten, so going back to an older release cannot destroy progress. */
internal fun LocalStore.writeJson(key: String, data: JsonElement) {
    val storedVersion = read(key)?.let(::parseJsonOrNull).asObject?.get("version").asInt
    if (storedVersion != null && storedVersion > VERSION) return
    write(key, JsonObject(mapOf("version" to JsonPrimitive(VERSION), "data" to data)).toString())
}
