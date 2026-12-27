package com.toecly.core.content

import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.intOrNull

/** The parsed text, or null when it is not valid JSON. */
internal fun parseJsonOrNull(text: String): JsonElement? = try {
    Json.parseToJsonElement(text)
} catch (_: SerializationException) {
    null
}

/** The value when it is a JSON string (a number or `true` does not count). */
internal val JsonElement?.asString: String? get() = (this as? JsonPrimitive)?.takeIf { it.isString }?.content

internal val JsonElement?.asInt: Int? get() = (this as? JsonPrimitive)?.takeIf { !it.isString }?.intOrNull

internal val JsonElement?.asBoolean: Boolean? get() = (this as? JsonPrimitive)?.takeIf { !it.isString }?.booleanOrNull

/** The strings of a JSON list; anything else in it is ignored. */
internal val JsonElement?.asStrings: List<String> get() = (this as? JsonArray)?.mapNotNull { it.asString }.orEmpty()

internal val JsonElement?.asObject: JsonObject? get() = this as? JsonObject
