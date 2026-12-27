package com.toecly.core.storage

/** The only door to local persistence. Android and Windows each have their own version. */
interface LocalStore {
    fun read(key: String): String?

    fun write(key: String, value: String)
}

/** Memory-only store, for tests and previews. */
class InMemoryStore(initial: Map<String, String> = emptyMap()) : LocalStore {
    val values = initial.toMutableMap()

    override fun read(key: String): String? = values[key]

    override fun write(key: String, value: String) {
        values[key] = value
    }
}
