package com.toecly.core.progress

import com.toecly.core.exercise.ToeicPart
import com.toecly.core.session.SavedQuiz
import kotlinx.datetime.LocalDate

/** Estimated score of the questions answered on one day. */
data class DayScore(val day: LocalDate, val score: Int)

/** Everything the home screen shows, worked out from the saved progress. */
data class ProgressOverview(
    /** Null until a first question is answered. */
    val score: ScoreRange?,
    val answeredCount: Int,
    val sessionCount: Int,
    val byPart: Map<ToeicPart, AnswerCount>,
    val byCategory: List<CategoryStats>,
    /** The categories with the lowest success rates, worst first. */
    val weakSpots: List<CategoryStats>,
    /** One score per day of practice, oldest first. */
    val trend: List<DayScore>,
    val answeredToday: Int,
    val dailyTarget: Int,
    val streak: Int,
    val knownWordCount: Int,
    val savedQuiz: SavedQuiz?,
)

private const val WEAK_SPOT_MIN_ANSWERS = 5
private const val WEAK_SPOT_COUNT = 3
private const val TREND_DAYS = 30

internal fun weakSpots(stats: List<CategoryStats>): List<CategoryStats> = stats
    .filter { it.count.answered >= WEAK_SPOT_MIN_ANSWERS }
    .sortedBy { it.count.rate }
    .take(WEAK_SPOT_COUNT)

internal fun trend(history: List<SessionRecord>): List<DayScore> = history
    .filter { it.questionCount > 0 }
    .groupBy { it.finishedAt.date }
    .map { (day, sessions) ->
        DayScore(day, ReadingScore.estimate(sessions.sumOf { it.correctCount }, sessions.sumOf { it.questionCount }).middle)
    }
    .sortedBy { it.day }
    .takeLast(TREND_DAYS)
