package com.toecly.core

import com.toecly.core.exercise.QuestionCategory
import com.toecly.core.exercise.ToeicPart
import com.toecly.core.session.ExamSession
import com.toecly.core.session.QuizSession
import com.toecly.core.session.SavedSessions
import com.toecly.core.session.SessionPlan
import com.toecly.core.session.decodeSessionPlan
import com.toecly.core.session.encode
import com.toecly.core.storage.InMemoryStore
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFails
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant

class SessionTest {
    private val bank = listOf(exercise("p5"), exercise("p6", ToeicPart.Part6, questions = 4, documents = 1))
    private val plan = SessionPlan.Practice(setOf(ToeicPart.Part5, ToeicPart.Part6), 5)

    @Test
    fun `a quiz goes through every question and counts the right answers`() {
        var session = QuizSession(bank)
        assertEquals(session, session.advance(), "no way forward without an answer")
        session = session.answer(0)
        assertEquals(session, session.answer(2), "an answer is final")
        repeat(4) { step ->
            session = session.advance()
            assertEquals(step + 1, session.position)
            session = session.answer(if (step == 0) 0 else 1)
        }
        assertTrue(session.isLastQuestion && !session.isFinished)
        session = session.advance()
        assertTrue(session.isFinished)
        assertEquals(2, session.correctCount)
        assertFails { QuizSession(bank).answer(4) }
    }

    @Test
    fun `right answers in a row are counted from the last mistake`() {
        var session = QuizSession(bank)
        val counts = listOf(0, 0, 1, 0, 0).map { choice ->
            session = session.answer(choice)
            session.rightInARow.also { session = session.advance() }
        }
        assertEquals(listOf(1, 2, 0, 1, 2), counts)
        assertEquals(0, QuizSession(bank).rightInARow)
    }

    @Test
    fun `exam answers can change and questions can be flagged`() {
        val session = ExamSession(bank).answer(1).answer(0).toggleFlag().goTo(3).answer(2).goTo(99)
        assertEquals(3, session.currentIndex)
        assertEquals(setOf("p5"), session.flagged)
        assertEquals(1, session.correctCount)
        assertEquals(3, session.unansweredCount)
        assertEquals(4, session.mistakes.size)
        assertEquals(0.2, session.successRate)
        assertTrue(session.goTo(0).toggleFlag().flagged.isEmpty())
    }

    @Test
    fun `a quiz in progress is resumed where it stopped, with its choices in the same order`() {
        val saved = SavedSessions(InMemoryStore())
        val shown = bank.map { exercise -> exercise.copy(questions = exercise.questions.map { it.copy(choices = it.choices.reversed(), answerIndex = 3) }) }
        val session = QuizSession(shown).answer(3).advance().answer(1).advance()
        saved.saveQuiz(plan, session)
        val loaded = assertNotNull(saved.loadQuiz())
        assertEquals(plan, loaded.plan)
        assertEquals(2 to 5, loaded.answeredCount to loaded.questionCount)
        assertEquals(session, loaded.restore(bank))
        saved.clearQuiz()
        assertNull(saved.loadQuiz())
    }

    @Test
    fun `a session is not resumed when its questions changed`() {
        val saved = SavedSessions(InMemoryStore())
        saved.saveQuiz(plan, QuizSession(bank))
        val loaded = saved.loadQuiz()!!
        assertNull(loaded.restore(bank.drop(1)))
        assertNull(loaded.restore(bank.map { e -> e.copy(questions = e.questions.map { it.copy(choices = listOf("a", "b", "c", "x")) }) }))
        assertNull(loaded.copy(questionIndex = 9).restore(bank))
    }

    @Test
    fun `an exam in progress is resumed with its answers, flags and end time`() {
        val saved = SavedSessions(InMemoryStore())
        val session = ExamSession(bank).answer(2).toggleFlag().goTo(4)
        val endsAt = Instant.parse("2026-12-27T10:15:30.250Z")
        saved.saveExam(session, endsAt, 75.minutes)
        val loaded = saved.loadExam()!!
        assertEquals(session, loaded.restore(bank))
        assertEquals(endsAt to 75.minutes, loaded.endsAt to loaded.duration)
    }

    @Test
    fun `session plans keep their saved form`() {
        val weakSpot = SessionPlan.Practice(setOf(ToeicPart.Part7), 10, QuestionCategory.MainIdea)
        assertEquals("/quiz?parts=7&count=10&category=main_idea", weakSpot.encode())
        assertEquals(weakSpot, decodeSessionPlan(weakSpot.encode()))
        assertEquals(SessionPlan.Review(20), decodeSessionPlan("/review/session?count=20"))
        assertEquals(null, decodeSessionPlan("/words"))
        assertFalse(plan.encode().contains("category"))
    }
}
