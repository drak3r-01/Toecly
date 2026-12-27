package com.toecly.core.session

import com.toecly.core.content.asInt
import com.toecly.core.content.asObject
import com.toecly.core.content.asString
import com.toecly.core.content.asStrings
import com.toecly.core.exercise.Exercise
import com.toecly.core.storage.LocalStore
import com.toecly.core.storage.readJson
import com.toecly.core.storage.writeJson
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZoneContext
import kotlinx.datetime.TransitionHandler
import kotlinx.datetime.toInstant
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonObjectBuilder
import kotlinx.serialization.json.add
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonArray
import kotlinx.serialization.json.putJsonObject
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant

/** Which exercises were drawn, with their choices in the order they were shown, and the answers. */
data class SavedDraw(
    val exerciseIds: List<String>,
    /** Choices as shown, by question id. */
    val choices: Map<String, List<String>>,
    val answers: Map<String, Int>,
) {
    /**
     * The exercises as they were shown, rebuilt from the current [bank]. Null when the bank changed
     * since (an exercise is gone or its choices differ): the session can no longer be reproduced.
     */
    fun restore(bank: List<Exercise>): List<Exercise>? {
        val byId = bank.associateBy { it.id }
        return exerciseIds.map { id ->
            val exercise = byId[id] ?: return null
            exercise.copy(
                questions = exercise.questions.map { question ->
                    val shown = choices[question.id]
                    if (shown == null || shown.sorted() != question.choices.sorted()) return null
                    question.copy(choices = shown, answerIndex = shown.indexOf(question.answer))
                },
            )
        }
    }
}

/** A practice or review session left before its end. */
data class SavedQuiz(val plan: SessionPlan, val draw: SavedDraw, val exerciseIndex: Int, val questionIndex: Int) {
    val answeredCount: Int get() = draw.answers.size
    val questionCount: Int get() = draw.choices.size

    /** The session as it was, or null when it can no longer be reproduced. */
    fun restore(bank: List<Exercise>): QuizSession? {
        val exercises = draw.restore(bank) ?: return null
        if (questionIndex !in exercises.getOrNull(exerciseIndex)?.questions.orEmpty().indices) return null
        return QuizSession(exercises, draw.answers, exerciseIndex, questionIndex)
    }
}

/** An exam left before it was submitted. Its clock keeps running: it ends at [endsAt] whatever happens. */
data class SavedExam(
    val draw: SavedDraw,
    val flagged: Set<String>,
    val currentIndex: Int,
    val endsAt: Instant,
    val duration: Duration,
) {
    /** The exam as it was, or null when it can no longer be reproduced. */
    fun restore(bank: List<Exercise>): ExamSession? {
        val exercises = draw.restore(bank)?.takeIf { it.isNotEmpty() } ?: return null
        val questions = exercises.flatMap { it.questions }.associateBy { it.id }
        return ExamSession(
            exercises = exercises,
            answers = draw.answers.filter { (id, choice) -> choice in questions[id]?.choices.orEmpty().indices },
            flagged = flagged intersect questions.keys,
        ).goTo(currentIndex)
    }
}

/** Sessions in progress, saved after every step so they survive a closed app. */
class SavedSessions(private val store: LocalStore) {
    fun loadQuiz(): SavedQuiz? {
        val json = store.readJson(QUIZ_KEY).asObject ?: return null
        return SavedQuiz(
            plan = decodeSessionPlan(json["location"].asString ?: return null) ?: return null,
            draw = json.readDraw() ?: return null,
            exerciseIndex = json["exerciseIndex"].asInt ?: return null,
            questionIndex = json["questionIndex"].asInt ?: return null,
        )
    }

    fun saveQuiz(plan: SessionPlan, session: QuizSession) = store.writeJson(
        QUIZ_KEY,
        buildJsonObject {
            put("location", plan.encode())
            putDraw(session.exercises, session.answers)
            put("exerciseIndex", session.exerciseIndex)
            put("questionIndex", session.questionIndex)
        },
    )

    fun clearQuiz() = store.writeJson(QUIZ_KEY, NOTHING)

    fun loadExam(): SavedExam? {
        val json = store.readJson(EXAM_KEY).asObject ?: return null
        return SavedExam(
            draw = json.readDraw() ?: return null,
            flagged = json["flagged"].asStrings.toSet(),
            currentIndex = json["currentIndex"].asInt ?: return null,
            endsAt = json["endsAt"].asString?.let(::parseInstantOrNull) ?: return null,
            duration = json["totalSeconds"].asInt?.seconds ?: return null,
        )
    }

    fun saveExam(session: ExamSession, endsAt: Instant, duration: Duration) = store.writeJson(
        EXAM_KEY,
        buildJsonObject {
            putDraw(session.exercises, session.answers)
            put("currentIndex", session.currentIndex)
            put("endsAt", endsAt.toString())
            put("totalSeconds", duration.inWholeSeconds)
            putJsonArray("flagged") { session.flagged.forEach { add(it) } }
        },
    )

    fun clearExam() = store.writeJson(EXAM_KEY, NOTHING)

    private companion object {
        const val QUIZ_KEY = "quiz_in_progress"
        const val EXAM_KEY = "exam_in_progress"
        val NOTHING = JsonObject(emptyMap())
    }
}

private fun JsonObjectBuilder.putDraw(exercises: List<Exercise>, answers: Map<String, Int>) {
    putJsonArray("exerciseIds") { exercises.forEach { add(it.id) } }
    putJsonObject("choices") {
        for (question in exercises.flatMap { it.questions }) {
            putJsonArray(question.id) { question.choices.forEach { add(it) } }
        }
    }
    putJsonObject("answers") { answers.forEach { (id, choice) -> put(id, choice) } }
}

private fun JsonObject.readDraw(): SavedDraw? = SavedDraw(
    exerciseIds = this["exerciseIds"].asStrings.ifEmpty { return null },
    choices = this["choices"].entriesOrNull()?.mapValues { it.value.asStrings } ?: return null,
    answers = this["answers"].entriesOrNull()?.mapValues { it.value.asInt ?: return null } ?: return null,
)

private fun JsonElement?.entriesOrNull(): Map<String, JsonElement>? = this as? JsonObject

/** The Flutter app stored local times ("2026-12-27T08:55:23.123"), this one stores "…Z". */
private fun parseInstantOrNull(text: String): Instant? = runCatching { Instant.parse(text) }
    .recoverCatching { LocalDateTime.parse(text).toInstant(TimeZoneContext.System.currentTimeZone(), TransitionHandler.USE_OFFSET_BEFORE) }
    .getOrNull()
