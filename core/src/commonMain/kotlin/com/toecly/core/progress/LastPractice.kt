package com.toecly.core.progress

import com.toecly.core.content.asInt
import com.toecly.core.content.asObject
import com.toecly.core.content.asString
import com.toecly.core.exercise.QuestionCategory
import com.toecly.core.exercise.ToeicPart
import com.toecly.core.session.SessionPlan
import com.toecly.core.storage.LocalStore
import com.toecly.core.storage.readJson
import com.toecly.core.storage.writeJson
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.add
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonArray

/** Options of the last practice started. */
internal class LastPractice(private val store: LocalStore) {
    fun load(): SessionPlan.Practice? {
        val json = store.readJson(KEY).asObject ?: return null
        val parts = (json["parts"] as? JsonArray).orEmpty().mapNotNull { it.asInt?.let(ToeicPart::fromNumber) }
        return SessionPlan.Practice(
            parts = parts.toSet().ifEmpty { return null },
            questionCount = json["count"].asInt?.takeIf { it > 0 } ?: return null,
            category = json["category"].asString?.let(QuestionCategory::fromJsonName),
        )
    }

    fun save(plan: SessionPlan.Practice) = store.writeJson(
        KEY,
        buildJsonObject {
            putJsonArray("parts") { plan.parts.map { it.number }.sorted().forEach { add(it) } }
            put("count", plan.questionCount)
            plan.category?.let { put("category", it.jsonName) }
        },
    )

    fun clear() = store.writeJson(KEY, JsonObject(emptyMap()))

    private companion object {
        const val KEY = "last_practice"
    }
}
