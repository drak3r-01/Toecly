package com.toecly.ui.exam

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.toecly.core.ToeclyCore
import com.toecly.core.exercise.MockExamFormat
import com.toecly.core.progress.ReadingScore
import com.toecly.core.session.ExamSession
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant

sealed interface ExamState {
    data object Loading : ExamState

    data object Unavailable : ExamState

    data class Running(val session: ExamSession, val endsAt: Instant, val duration: Duration) : ExamState

    data class Submitted(
        val session: ExamSession,
        val score: Int,
        /** Score of the exam before this one, or null for a first exam. */
        val previousScore: Int?,
        val timeUsed: Duration,
        val isTimeUp: Boolean,
    ) : ExamState
}

/** A mock exam. It is saved after every step and its clock never stops, even when the app is closed. */
class ExamViewModel(private val core: ToeclyCore, resume: Boolean) : ViewModel() {
    var state: ExamState by mutableStateOf(ExamState.Loading)
        private set

    var timeLeft: Duration by mutableStateOf(Duration.ZERO)
        private set

    init {
        viewModelScope.launch {
            state = try {
                (if (resume) restore() else null) ?: drawNew()
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                ExamState.Unavailable
            }
            watchTheClock()
        }
    }

    private suspend fun restore(): ExamState.Running? {
        val saved = core.progress.savedExam ?: return null
        val session = saved.restore(core.bank.all()) ?: return null
        return ExamState.Running(session, saved.endsAt, saved.duration)
    }

    private suspend fun drawNew(): ExamState {
        val exercises = core.bank.drawMockExam(core.progress.seenQuestionIds)
        if (exercises.isEmpty()) return ExamState.Unavailable
        val exam = ExamState.Running(ExamSession(exercises), core.clock.now() + MockExamFormat.duration, MockExamFormat.duration)
        core.progress.saveExam(exam.session, exam.endsAt, exam.duration)
        return exam
    }

    /** Compares with the wall clock each time, since a sleeping device does not count seconds. */
    private suspend fun watchTheClock() {
        while (true) {
            val exam = state as? ExamState.Running ?: return
            timeLeft = exam.endsAt - core.clock.now()
            if (timeLeft <= Duration.ZERO) return submit(isTimeUp = true)
            delay(1.seconds)
        }
    }

    fun answer(choice: Int) = change { if (choice in it.current.question.choices.indices) it.answer(choice) else it }

    fun toggleFlag() = change(ExamSession::toggleFlag)

    fun goTo(index: Int) = change { it.goTo(index) }

    private inline fun change(step: (ExamSession) -> ExamSession) {
        val exam = state as? ExamState.Running ?: return
        val next = step(exam.session)
        if (next == exam.session) return
        state = exam.copy(session = next)
        core.progress.saveExam(next, exam.endsAt, exam.duration)
    }

    fun submit(isTimeUp: Boolean = false) {
        val exam = state as? ExamState.Running ?: return
        val timeUsed = (exam.duration - (exam.endsAt - core.clock.now())).coerceIn(Duration.ZERO, exam.duration)
        val previousScore = core.progress.lastExamScore() // before this one is recorded
        core.progress.recordExam(exam.session, timeUsed)
        val score = ReadingScore.estimate(exam.session.correctCount, exam.session.entries.size).middle
        state = ExamState.Submitted(exam.session, score, previousScore, timeUsed, isTimeUp)
    }

    fun abandon() = core.progress.discardExam()
}
