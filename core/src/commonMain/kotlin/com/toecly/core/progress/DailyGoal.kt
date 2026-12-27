package com.toecly.core.progress

import com.toecly.core.content.asInt
import com.toecly.core.content.asObject
import com.toecly.core.storage.LocalStore
import com.toecly.core.storage.readJson
import com.toecly.core.storage.writeJson
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.minus
import kotlinx.datetime.plus
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive

/** Questions answered per day, the daily goal and the streak they give. */
class DailyGoal(private val store: LocalStore) {
    val target: Int get() = store.readJson(TARGET_KEY).asInt?.takeIf { it > 0 } ?: DEFAULT_TARGET

    internal fun setTarget(questions: Int) = store.writeJson(TARGET_KEY, JsonPrimitive(questions))

    fun answeredOn(day: LocalDate): Int = load()[day] ?: 0

    fun isReachedOn(day: LocalDate): Boolean = answeredOn(day) >= target

    /** Days in a row with the goal reached, ending today or yesterday: a day in progress never breaks the streak. */
    // shortcut: every past day is judged against the current goal, store the goal per day if that bothers.
    fun streak(today: LocalDate): Int {
        val reached = reachedDays()
        val last = if (today in reached) today else today.minus(1, DateTimeUnit.DAY)
        return generateSequence(last) { it.minus(1, DateTimeUnit.DAY) }.takeWhile { it in reached }.count()
    }

    fun bestStreak(): Int {
        val reached = reachedDays()
        return reached.filter { it.minus(1, DateTimeUnit.DAY) !in reached }.maxOfOrNull { first ->
            generateSequence(first) { it.plus(1, DateTimeUnit.DAY) }.takeWhile { it in reached }.count()
        } ?: 0
    }

    internal fun add(answers: Int, day: LocalDate) {
        if (answers <= 0) return
        val days = load().toMutableMap()
        days[day] = (days[day] ?: 0) + answers
        val kept = days.entries.sortedByDescending { it.key }.take(MAX_DAYS)
        store.writeJson(DAYS_KEY, JsonObject(kept.associate { it.key.toString() to JsonPrimitive(it.value) }))
    }

    internal fun clear() = store.writeJson(DAYS_KEY, JsonObject(emptyMap()))

    private fun reachedDays(): Set<LocalDate> {
        val target = target
        return load().filterValues { it >= target }.keys
    }

    private fun load(): Map<LocalDate, Int> = store.readJson(DAYS_KEY).asObject.orEmpty().mapNotNull { (day, count) ->
        val date = runCatching { LocalDate.parse(day) }.getOrNull()
        count.asInt?.let { if (date != null) date to it else null }
    }.toMap()

    companion object {
        const val DEFAULT_TARGET = 10
        val choices = listOf(5, 10, 20, 30)

        private const val DAYS_KEY = "daily_progress"
        private const val TARGET_KEY = "daily_goal"
        private const val MAX_DAYS = 400
    }
}
