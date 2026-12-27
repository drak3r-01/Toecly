package com.toecly.core.progress

import com.toecly.core.content.asInt
import com.toecly.core.content.asObject
import com.toecly.core.content.asString
import com.toecly.core.exercise.ToeicPart
import com.toecly.core.storage.LocalStore
import com.toecly.core.storage.readJson
import com.toecly.core.storage.writeJson
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.add
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonArray
import kotlinx.datetime.LocalDateTime

enum class SessionMode(val storedName: String) {
    Practice("practice"),
    MockExam("mockExam"),
    Review("review"),
}

/** Summary of a finished session. */
data class SessionRecord(
    val mode: SessionMode,
    val finishedAt: LocalDateTime,
    val parts: Set<ToeicPart>,
    val questionCount: Int,
    val correctCount: Int,
    val durationSeconds: Int,
)

/** Finished sessions, newest first. Beyond [MAX_SESSIONS] the oldest are forgotten. */
class SessionHistory(private val store: LocalStore) {
    fun load(): List<SessionRecord> = (store.readJson(KEY) as? JsonArray).orEmpty().mapNotNull(::decode)

    internal fun add(record: SessionRecord) =
        store.writeJson(KEY, JsonArray((listOf(record) + load()).take(MAX_SESSIONS).map(::encode)))

    internal fun clear() = store.writeJson(KEY, JsonArray(emptyList()))

    private fun encode(record: SessionRecord): JsonElement = buildJsonObject {
        put("mode", record.mode.storedName)
        put("finishedAt", record.finishedAt.toString())
        putJsonArray("parts") { record.parts.forEach { add(it.number) } }
        put("totalQuestions", record.questionCount)
        put("correctAnswers", record.correctCount)
        put("durationSeconds", record.durationSeconds)
    }

    /** Null for a malformed entry: it must not hide the others. */
    private fun decode(json: JsonElement): SessionRecord? {
        val fields = json.asObject ?: return null
        return SessionRecord(
            mode = SessionMode.entries.find { it.storedName == fields["mode"].asString } ?: return null,
            finishedAt = runCatching { LocalDateTime.parse(fields["finishedAt"].asString.orEmpty()) }.getOrNull() ?: return null,
            parts = (fields["parts"] as? JsonArray).orEmpty().mapNotNull { it.asInt?.let(ToeicPart::fromNumber) }.toSet(),
            questionCount = fields["totalQuestions"].asInt ?: return null,
            correctCount = fields["correctAnswers"].asInt ?: return null,
            durationSeconds = fields["durationSeconds"].asInt ?: return null,
        )
    }

    private companion object {
        const val KEY = "session_history"
        const val MAX_SESSIONS = 200
    }
}
