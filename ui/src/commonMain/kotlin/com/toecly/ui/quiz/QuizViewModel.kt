package com.toecly.ui.quiz

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.toecly.core.ToeclyCore
import com.toecly.core.exercise.Exercise
import com.toecly.core.session.QuizSession
import com.toecly.core.session.SessionPlan
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import kotlin.time.TimeSource

sealed interface QuizState {
    data object Loading : QuizState

    /** Nothing matches the plan, or the questions could not be read when [isError]. */
    data class Empty(val isError: Boolean) : QuizState

    /** Until the end, summary included: see [QuizSession.isFinished]. */
    data class Running(val session: QuizSession) : QuizState
}

/** A practice or review session. Every answer is saved at once by the core. */
class QuizViewModel(private val core: ToeclyCore, val plan: SessionPlan, resume: Boolean) : ViewModel() {
    var state: QuizState by mutableStateOf(QuizState.Loading)
        private set

    /** The current question is to be asked again in review, even if answered right. */
    var isFlagged: Boolean by mutableStateOf(false)
        private set

    val start = TimeSource.Monotonic.markNow()

    private val session: QuizSession? get() = (state as? QuizState.Running)?.session?.takeUnless { it.isFinished }

    init {
        viewModelScope.launch {
            state = try {
                val resumed = if (resume) core.progress.savedQuiz?.restore(core.bank.all()) else null
                val session = resumed ?: QuizSession(draw())
                if (session.exercises.isEmpty()) QuizState.Empty(isError = false) else QuizState.Running(session)
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                QuizState.Empty(isError = true)
            }
        }
    }

    private suspend fun draw(): List<Exercise> = when (plan) {
        is SessionPlan.Practice -> core.bank.drawPractice(plan.parts, plan.questionCount, plan.category, core.progress.seenQuestionIds)
        is SessionPlan.Review -> core.bank.drawReview(core.reviewableQuestionIds(), plan.questionCount)
    }

    /** Answers the current question. Tells whether it was right, or null when it already had an answer. */
    fun answer(choice: Int): Boolean? {
        val current = session ?: return null
        if (current.isAnswered || choice !in current.question.choices.indices) return null
        val next = current.answer(choice)
        state = QuizState.Running(next)
        core.progress.recordAnswer(plan, next)
        return choice == current.question.answerIndex
    }

    fun toggleFlag() {
        if (session?.isAnswered == true) isFlagged = !isFlagged
    }

    fun advance() {
        val current = session ?: return
        if (!current.isAnswered) return
        keepFlag()
        val next = current.advance()
        state = QuizState.Running(next)
        if (next.isFinished) core.progress.recordQuiz(plan, next, start.elapsedNow()) else core.progress.saveQuiz(plan, next)
    }

    /** Leaves for later: the session is already saved. */
    fun leave() = keepFlag()

    fun abandon() {
        keepFlag()
        core.progress.discardQuiz()
    }

    private fun keepFlag() {
        if (isFlagged) session?.let { core.progress.markForReview(it.question) }
        isFlagged = false
    }
}

/** Missed questions that are still in the bank. */
internal suspend fun ToeclyCore.reviewableQuestionIds(): List<String> =
    progress.missedQuestionIds(bank.all().flatMapTo(mutableSetOf()) { exercise -> exercise.questions.map { it.id } })
