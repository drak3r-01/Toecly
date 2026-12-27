package com.toecly.core.exercise

import com.toecly.core.content.ContentSource
import com.toecly.core.content.lotPaths
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlin.random.Random

/**
 * Every bundled exercise, loaded once, and the random draws made from them. Part 5 is drawn
 * question by question, Parts 6 and 7 as whole exercises, since their questions need their text.
 */
class ExerciseBank(
    private val content: ContentSource,
    private val random: Random = Random.Default,
    private val dispatcher: CoroutineDispatcher = Dispatchers.Default,
) {
    private val loading = Mutex()
    private var loaded: List<Exercise>? = null

    /** A failed load is not kept: the next call tries again. */
    suspend fun all(): List<Exercise> = loading.withLock {
        loaded ?: withContext(dispatcher) { load() }.also { loaded = it }
    }

    suspend fun countQuestions(): Map<ToeicPart, Int> {
        val all = all()
        return ToeicPart.entries.associateWith { part -> all.filter { it.part == part }.sumOf { it.questions.size } }
    }

    /**
     * Draws up to [questionCount] questions from [parts], fewer if the stock is too small.
     * Exercises holding a question of [seen] come last: they are only asked once nothing new is left.
     */
    suspend fun drawPractice(
        parts: Set<ToeicPart>,
        questionCount: Int,
        category: QuestionCategory? = null,
        seen: Set<String> = emptySet(),
    ): List<Exercise> {
        val pool = all().filter { exercise ->
            exercise.part in parts && (category == null || exercise.questions.any { it.category == category })
        }
        val drawn = mutableListOf<Exercise>()
        var total = 0
        for (exercise in unseenFirst(pool, seen)) {
            if (total + exercise.questions.size <= questionCount) {
                drawn += exercise
                total += exercise.questions.size
            }
            if (total == questionCount) break
        }
        return drawn.map { it.shuffled(random) }
    }

    /** Draws a mock exam in the official order. Stock shortages give a shorter exam rather than an error. */
    suspend fun drawMockExam(seen: Set<String> = emptySet()): List<Exercise> {
        val all = all()
        fun draw(count: Int, matches: (Exercise) -> Boolean) = unseenFirst(all.filter(matches), seen).take(count)

        val exam = draw(MockExamFormat.PART5_QUESTIONS) { it.part == ToeicPart.Part5 } +
            draw(MockExamFormat.PART6_TEXTS) { it.part == ToeicPart.Part6 } +
            MockExamFormat.PART7_SETS.flatMap { (documents, sets) ->
                draw(sets) { it.part == ToeicPart.Part7 && it.documents.size == documents }
            }
        return exam.map { it.shuffled(random) }
    }

    /**
     * Draws exercises holding the given missed questions, up to about [questionCount] questions. An
     * exercise comes whole, so it may bring along questions that were not missed, and the first one
     * is kept even if it exceeds [questionCount] alone.
     */
    suspend fun drawReview(missedIds: Collection<String>, questionCount: Int): List<Exercise> {
        val wanted = missedIds.toSet()
        val drawn = mutableListOf<Exercise>()
        var total = 0
        for (exercise in all().filter { exercise -> exercise.questions.any { it.id in wanted } }.shuffled(random)) {
            if (drawn.isNotEmpty() && total + exercise.questions.size > questionCount) continue
            drawn += exercise
            total += exercise.questions.size
        }
        return drawn.map { it.shuffled(random) }
    }

    private fun unseenFirst(exercises: List<Exercise>, seen: Set<String>): List<Exercise> {
        val (known, new) = exercises.shuffled(random).partition { exercise -> exercise.questions.any { it.id in seen } }
        return new + known
    }

    private suspend fun load(): List<Exercise> = coroutineScope {
        val lots = ToeicPart.entries.flatMap { part ->
            content.lotPaths(part.assetFolder).map { path -> async { parseExerciseLot(part, content.readText(path)).exercises } }
        }.awaitAll()
        // The tests reject invalid lots; if one slips through, only its faulty exercises are dropped.
        // Same for a repeated id, because ids key the saved progress.
        val ids = mutableSetOf<String>()
        lots.flatten().filter { exercise ->
            val own = exercise.questions.map { it.id }.toSet() + exercise.id
            (own.none(ids::contains)).also { isNew -> if (isNew) ids += own }
        }
    }
}
