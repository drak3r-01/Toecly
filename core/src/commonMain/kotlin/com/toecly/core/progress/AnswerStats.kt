package com.toecly.core.progress

import com.toecly.core.content.asInt
import com.toecly.core.content.asObject
import com.toecly.core.exercise.QuestionCategory
import com.toecly.core.exercise.ToeicPart
import com.toecly.core.storage.LocalStore
import com.toecly.core.storage.readJson
import com.toecly.core.storage.writeJson
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive

data class AnswerCount(val answered: Int, val correct: Int) {
    /** Success rate from 0 to 1, or 0 when nothing was answered. */
    val rate: Float get() = if (answered == 0) 0f else correct.toFloat() / answered

    operator fun plus(other: AnswerCount) = AnswerCount(answered + other.answered, correct + other.correct)
}

data class CategoryStats(val part: ToeicPart, val category: QuestionCategory, val count: AnswerCount)

data class GivenAnswer(val part: ToeicPart, val category: QuestionCategory?, val isCorrect: Boolean)

/** Answers given since the beginning, per part and per category. */
class AnswerStats(private val store: LocalStore) {
    fun byPart(): Map<ToeicPart, AnswerCount> {
        val counts = load()
        return ToeicPart.entries.associateWith { counts[keyOf(it)] ?: NONE }
    }

    /** Categories with at least one answer. */
    fun byCategory(): List<CategoryStats> {
        val counts = load()
        return ToeicPart.entries.flatMap { part ->
            QuestionCategory.allowedIn(part).mapNotNull { category ->
                counts[keyOf(part, category)]?.takeIf { it.answered > 0 }?.let { CategoryStats(part, category, it) }
            }
        }
    }

    internal fun add(answers: List<GivenAnswer>) {
        val counts = load().toMutableMap()
        for (answer in answers) {
            for (key in listOfNotNull(keyOf(answer.part), answer.category?.let { keyOf(answer.part, it) })) {
                counts[key] = (counts[key] ?: NONE) + AnswerCount(1, if (answer.isCorrect) 1 else 0)
            }
        }
        store.writeJson(
            KEY,
            JsonObject(counts.mapValues { (_, count) -> JsonArray(listOf(count.answered, count.correct).map(::JsonPrimitive)) }),
        )
    }

    internal fun clear() = store.writeJson(KEY, JsonObject(emptyMap()))

    private fun load(): Map<String, AnswerCount> = store.readJson(KEY).asObject.orEmpty().mapNotNull { (key, value) ->
        val numbers = (value as? JsonArray)?.map { it.asInt ?: return@mapNotNull null }
        if (numbers?.size == 2) key to AnswerCount(numbers[0], numbers[1]) else null
    }.toMap()

    private companion object {
        const val KEY = "answer_stats"
        val NONE = AnswerCount(0, 0)

        fun keyOf(part: ToeicPart) = "part${part.number}"
        fun keyOf(part: ToeicPart, category: QuestionCategory) = "part${part.number}.${category.jsonName}"
    }
}
