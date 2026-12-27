package com.toecly.core.progress

import com.toecly.core.exercise.Exercise
import com.toecly.core.exercise.Question
import com.toecly.core.exercise.ToeicPart
import com.toecly.core.session.ExamSession
import com.toecly.core.session.QuizSession
import com.toecly.core.session.SavedExam
import com.toecly.core.session.SavedQuiz
import com.toecly.core.session.SavedSessions
import com.toecly.core.session.SessionPlan
import com.toecly.core.storage.LocalStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZoneContext
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock
import kotlin.time.Duration
import kotlin.time.Instant

/** Everything the user has done. Screens read it through [overview] and write it through the functions below. */
class ProgressTracker(store: LocalStore, private val clock: Clock = Clock.System) {
    private val stats = AnswerStats(store)
    private val missed = StoredIds(store, "missed_question_ids", limit = 500)
    private val seen = StoredIds(store, "seen_question_ids", limit = 1000)
    private val knownWords = StoredIds(store, "known_words")
    private val toldAchievements = StoredIds(store, "achievements_seen")
    private val history = SessionHistory(store)
    private val dailyGoal = DailyGoal(store)
    private val lastPractice = LastPractice(store)
    private val savedSessions = SavedSessions(store)

    private val now: LocalDateTime get() = clock.now().toLocalDateTime(TimeZoneContext.System.currentTimeZone())
    private val today: LocalDate get() = now.date

    private val changes = MutableStateFlow(0)

    /** Changes each time something is saved, so screens know when to read again. */
    val revision: StateFlow<Int> = changes.asStateFlow()

    val seenQuestionIds: Set<String> get() = seen.load().toSet()
    val knownWordIds: Set<String> get() = knownWords.load().toSet()
    val savedQuiz: SavedQuiz? get() = savedSessions.loadQuiz()
    val savedExam: SavedExam? get() = savedSessions.loadExam()

    fun overview(): ProgressOverview {
        val byPart = stats.byPart()
        val byCategory = stats.byCategory()
        val total = byPart.values.reduce(AnswerCount::plus)
        val sessions = history.load()
        return ProgressOverview(
            score = if (total.answered == 0) null else ReadingScore.estimate(total.correct, total.answered),
            answeredCount = total.answered,
            sessionCount = sessions.size,
            byPart = byPart,
            byCategory = byCategory,
            weakSpots = weakSpots(byCategory),
            trend = trend(sessions),
            answeredToday = dailyGoal.answeredOn(today),
            dailyTarget = dailyGoal.target,
            streak = dailyGoal.streak(today),
            knownWordCount = knownWords.load().size,
            savedQuiz = savedQuiz,
        )
    }

    val dailyTarget: Int get() = dailyGoal.target
    val streak: Int get() = dailyGoal.streak(today)
    val isDailyGoalReached: Boolean get() = dailyGoal.isReachedOn(today)

    fun setDailyTarget(questions: Int) = change { dailyGoal.setTarget(questions) }

    /** Parts and number of questions of the last practice, to start the next one from. */
    val lastPracticePlan: SessionPlan.Practice? get() = lastPractice.load()

    fun rememberPractice(plan: SessionPlan.Practice) = lastPractice.save(plan)

    /**
     * Missed questions still in the bank. Those removed since are forgotten, unless [existingIds]
     * is empty: that means the bank failed to load, not that every question is gone.
     */
    fun missedQuestionIds(existingIds: Set<String>): List<String> =
        if (existingIds.isEmpty()) missed.load() else missed.retain(existingIds)

    /** Saves an answer as soon as it is given, so nothing is lost if the app closes. */
    fun recordAnswer(plan: SessionPlan, session: QuizSession) = change {
        val question = session.question
        val isCorrect = session.answers[question.id] == question.answerIndex
        stats.add(listOf(GivenAnswer(session.exercise.part, question.category, isCorrect)))
        seen.add(listOf(question.id))
        dailyGoal.add(1, today)
        if (!isCorrect) {
            missed.add(listOf(question.id))
        } else if (plan is SessionPlan.Review) {
            missed.remove(question.id)
        }
        savedSessions.saveQuiz(plan, session)
    }

    fun saveQuiz(plan: SessionPlan, session: QuizSession) = change { savedSessions.saveQuiz(plan, session) }

    /** Gives up the session in progress. Its answers stay counted. */
    fun discardQuiz() = change { savedSessions.clearQuiz() }

    fun recordQuiz(plan: SessionPlan, session: QuizSession, duration: Duration) = change {
        savedSessions.clearQuiz()
        val mode = if (plan is SessionPlan.Review) SessionMode.Review else SessionMode.Practice
        addToHistory(mode, session.exercises, session.questionCount, session.correctCount, duration)
    }

    /** Puts [question] on the list to review, even when it was answered right. */
    fun markForReview(question: Question) = change { missed.add(listOf(question.id)) }

    fun saveExam(session: ExamSession, endsAt: Instant, duration: Duration) = change {
        savedSessions.saveExam(session, endsAt, duration)
    }

    fun discardExam() = change { savedSessions.clearExam() }

    /**
     * Saves a submitted exam. Blank answers are kept for review but not counted in the statistics.
     * Flagged questions are kept for review even when right.
     */
    fun recordExam(session: ExamSession, duration: Duration) = change {
        savedSessions.clearExam()
        val answered = session.entries.filter { it.question.id in session.answers }
        stats.add(answered.map { GivenAnswer(it.exercise.part, it.question.category, session.isCorrect(it)) })
        dailyGoal.add(answered.size, today)
        missed.add(session.entries.filter { !session.isCorrect(it) || it.question.id in session.flagged }.map { it.question.id })
        seen.add(session.entries.map { it.question.id })
        addToHistory(SessionMode.MockExam, session.exercises, session.entries.size, session.correctCount, duration)
    }

    /** Estimated score of the latest mock exam, or null when there is none. */
    fun lastExamScore(): Int? = history.load().firstOrNull { it.mode == SessionMode.MockExam && it.questionCount > 0 }
        ?.let { ReadingScore.estimate(it.correctCount, it.questionCount).middle }

    fun markWordKnown(id: String) = change { knownWords.add(listOf(id)) }

    fun forgetKnownWords() = change { knownWords.clear() }

    fun achievements(): Set<Achievement> = unlockedAchievements(
        bestStreak = dailyGoal.bestStreak(),
        answered = stats.byPart().values.sumOf { it.answered },
        exams = history.load().count { it.mode == SessionMode.MockExam },
        knownWords = knownWords.load().size,
    )

    /** Achievements unlocked since the last call: each one is celebrated once. */
    fun takeNewAchievements(): List<Achievement> {
        val told = toldAchievements.load()
        return achievements().filter { it.storedName !in told }.also { fresh -> toldAchievements.add(fresh.map { it.storedName }) }
    }

    /** Erases all progress. Settings and the daily goal are kept. */
    fun reset() = change {
        stats.clear()
        missed.clear()
        seen.clear()
        knownWords.clear()
        toldAchievements.clear()
        history.clear()
        dailyGoal.clear()
        lastPractice.clear()
        savedSessions.clearQuiz()
        savedSessions.clearExam()
    }

    private fun addToHistory(mode: SessionMode, exercises: List<Exercise>, questions: Int, correct: Int, duration: Duration) =
        history.add(
            SessionRecord(
                mode = mode,
                finishedAt = now,
                parts = exercises.map(Exercise::part).toSortedSet(compareBy(ToeicPart::number)),
                questionCount = questions,
                correctCount = correct,
                durationSeconds = duration.inWholeSeconds.toInt(),
            ),
        )

    private inline fun change(write: () -> Unit) {
        write()
        changes.update { it + 1 }
    }
}
