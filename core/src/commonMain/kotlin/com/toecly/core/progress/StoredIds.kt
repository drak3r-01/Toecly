package com.toecly.core.progress

import com.toecly.core.content.asStrings
import com.toecly.core.storage.LocalStore
import com.toecly.core.storage.readJson
import com.toecly.core.storage.writeJson
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonPrimitive

/** A saved list of ids without duplicates, most recent first. Beyond [limit] the oldest are forgotten. */
class StoredIds internal constructor(
    private val store: LocalStore,
    private val key: String,
    private val limit: Int = Int.MAX_VALUE,
) {
    fun load(): List<String> = store.readJson(key).asStrings

    /** Adds [ids], the last one becoming the most recent. */
    internal fun add(ids: Collection<String>) {
        if (ids.isNotEmpty()) save((ids.reversed() + load()).distinct().take(limit))
    }

    internal fun remove(id: String) = save(load() - id)

    /** Forgets the ids that are not in [existing] and gives those that are left. */
    internal fun retain(existing: Set<String>): List<String> {
        val all = load()
        return all.filter { it in existing }.also { if (it.size != all.size) save(it) }
    }

    internal fun clear() = save(emptyList())

    private fun save(ids: List<String>) = store.writeJson(key, JsonArray(ids.map(::JsonPrimitive)))
}
