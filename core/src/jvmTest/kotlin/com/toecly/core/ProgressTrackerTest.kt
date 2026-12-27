package com.toecly.core

import com.toecly.core.exercise.QuestionCategory
import com.toecly.core.exercise.ToeicPart
import com.toecly.core.progress.Achievement
import com.toecly.core.progress.AnswerCount
import com.toecly.core.progress.ProgressTracker
import com.toecly.core.progress.ReadingScore
import com.toecly.core.progress.ScoreRange
import com.toecly.core.session.ExamSession
import com.toecly.core.session.QuizSession
import com.toecly.core.session.SessionPlan
import com.toecly.core.storage.InMemoryStore
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Clock
import kotlin.time.Duration.Companion.minutes

class ProgressTrackerTest {
    private val store = InMemoryStore()
    private val practice = SessionPlan.Practice(setOf(ToeicPart.Part5), 10)
    private fun tracker(now: String = "2026-12-27T09:00") = ProgressTracker(store, clockAt(now))

    private fun ProgressTracker.answer(id: String, right: Boolean, plan: SessionPlan = practice, category: QuestionCategory? = null) =
        recordAnswer(plan, QuizSession(listOf(exercise(id, category = category))).answer(if (right) 0 else 1))

    @Test
    fun `an answer updates the statistics, the missed questions and the day at once`() {
        val tracker = tracker()
        tracker.answer("a", right = true, category = QuestionCategory.Grammar)
        tracker.answer("b", right = false, category = QuestionCategory.Grammar)
        val overview = tracker().overview()
        assertEquals(AnswerCount(2, 1), overview.byPart[ToeicPart.Part5])
        assertEquals(AnswerCount(2, 1), overview.byCategory.single().count)
        assertEquals(2, overview.answeredToday)
        assertEquals(ScoreRange(245, 290), overview.score)
        assertEquals(listOf("b"), tracker.missedQuestionIds(setOf("a", "b")))
        assertEquals(setOf("a", "b"), tracker.seenQuestionIds)
        assertNotNull(tracker.savedQuiz)
    }

    @Test
    fun `only a review takes a question off the missed list`() {
        val tracker = tracker()
        tracker.answer("a", right = false)
        tracker.answer("a", right = true)
        assertEquals(listOf("a"), tracker.missedQuestionIds(emptySet()))
        tracker.answer("a", right = true, plan = SessionPlan.Review(10))
        assertEquals(emptyList(), tracker.missedQuestionIds(emptySet()))
    }

    @Test
    fun `missed questions that left the bank are forgotten, but not when the bank is empty`() {
        val tracker = tracker()
        tracker.answer("gone", right = false)
        tracker.answer("kept", right = false)
        assertEquals(listOf("kept", "gone"), tracker.missedQuestionIds(emptySet()))
        assertEquals(listOf("kept"), tracker.missedQuestionIds(setOf("kept")))
        assertEquals(listOf("kept"), tracker.missedQuestionIds(emptySet()))
    }

    @Test
    fun `the missed list stops at 500, oldest out first`() {
        val tracker = tracker()
        tracker.recordExam(ExamSession(List(502) { exercise("q$it") }), 75.minutes)
        val missed = tracker.missedQuestionIds(emptySet())
        assertEquals(500, missed.size)
        assertEquals("q501", missed.first())
        assertTrue("q0" !in missed && "q1" !in missed)
    }

    @Test
    fun `an exam counts its answers, and keeps blanks and flags for review`() {
        val tracker = tracker()
        val exam = ExamSession(List(4) { exercise("q$it") })
            .answer(0).toggleFlag() // right but flagged
            .goTo(1).answer(0) // right
            .goTo(2).answer(1) // wrong; the last one is left blank
        tracker.saveExam(exam, Clock.System.now(), 75.minutes)
        tracker.recordExam(exam, 30.minutes)
        assertNull(tracker.savedExam)
        assertEquals(AnswerCount(3, 2), tracker.overview().byPart[ToeicPart.Part5])
        assertEquals(setOf("q0", "q2", "q3"), tracker.missedQuestionIds(emptySet()).toSet())
        assertEquals(ReadingScore.estimate(2, 4).middle, tracker.lastExamScore())
        assertTrue(Achievement.FirstExam in tracker.achievements())
    }

    @Test
    fun `the streak counts the days that reached the goal`() {
        for (day in listOf("2026-10-23", "2026-10-24", "2026-10-25", "2026-10-26")) { // clocks change on the 25th
            repeat(10) { tracker("${day}T12:00").answer("$day-$it", right = true) }
        }
        assertEquals(4, tracker("2026-10-26T20:00").streak)
        assertEquals(4, tracker("2026-10-27T08:00").streak, "today is not over")
        assertEquals(0, tracker("2026-10-28T08:00").streak)
        assertTrue(Achievement.Streak3 in tracker().achievements() && Achievement.Streak7 !in tracker().achievements())
        tracker().setDailyTarget(20)
        assertEquals(0, tracker("2026-10-26T20:00").streak)
    }

    @Test
    fun `weak spots need five answers and come worst first`() {
        val tracker = tracker()
        repeat(5) { tracker.answer("g$it", right = it < 4, category = QuestionCategory.Grammar) }
        repeat(5) { tracker.answer("v$it", right = it < 1, category = QuestionCategory.Vocabulary) }
        assertEquals(listOf(QuestionCategory.Vocabulary, QuestionCategory.Grammar), tracker.overview().weakSpots.map { it.category })
    }

    @Test
    fun `the trend gives one score per day of practice`() {
        fun session(right: Boolean) = QuizSession(listOf(exercise("a"))).answer(if (right) 0 else 1).advance()
        tracker("2026-12-20T09:00").recordQuiz(practice, session(true), 1.minutes)
        tracker("2026-12-20T10:00").recordQuiz(practice, session(false), 1.minutes)
        tracker("2026-12-22T09:00").recordQuiz(practice, session(true), 1.minutes)
        assertEquals(listOf(20 to 265, 22 to 485), tracker().overview().trend.map { it.day.day to it.score })
    }

    @Test
    fun `an achievement is announced once`() {
        val tracker = tracker()
        repeat(25) { tracker.markWordKnown("w-$it") }
        assertEquals(listOf(Achievement.Words25), tracker.takeNewAchievements())
        assertEquals(emptyList(), tracker.takeNewAchievements())
    }

    @Test
    fun `a reset erases everything but the daily goal`() {
        val tracker = tracker()
        tracker.setDailyTarget(20)
        tracker.rememberPractice(practice)
        tracker.markWordKnown("w-001")
        tracker.answer("a", right = false)
        tracker.reset()
        val overview = tracker.overview()
        assertEquals(listOf(0, 0, 0, 20), listOf(overview.answeredCount, overview.answeredToday, overview.knownWordCount, overview.dailyTarget))
        assertNull(overview.score ?: overview.savedQuiz ?: tracker.lastPracticePlan)
        assertEquals(emptyList(), tracker.missedQuestionIds(emptySet()))
    }

    @Test
    fun `the score follows the tiers`() {
        assertEquals(ScoreRange(5, 60), ReadingScore.estimate(0, 0))
        assertEquals(ScoreRange(350, 395), ReadingScore.estimate(7, 10))
        assertEquals(ScoreRange(400, 440), ReadingScore.estimate(71, 100))
        assertEquals(ScoreRange(480, 495), ReadingScore.estimate(10, 10))
        assertEquals(370, ScoreRange(350, 395).middle)
        assertEquals(ScoreRange(700, 790), ScoreRange(350, 395).doubled)
    }
}
