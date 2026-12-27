package com.toecly.core.session

import com.toecly.core.exercise.Exercise
import com.toecly.core.exercise.Question

/**
 * A practice or review session: one question at a time, corrected at once, so an answer is final.
 * Immutable: [answer] and [advance] give the next state.
 */
data class QuizSession(
    val exercises: List<Exercise>,
    /** Choice picked, by question id. */
    val answers: Map<String, Int> = emptyMap(),
    val exerciseIndex: Int = 0,
    val questionIndex: Int = 0,
) {
    val questions: List<Question> get() = exercises.flatMap { it.questions }
    val questionCount: Int get() = exercises.sumOf { it.questions.size }
    val correctCount: Int get() = questions.count { answers[it.id] == it.answerIndex }

    /** Right answers given one after the other, up to the last one. */
    val rightInARow: Int get() = questions.takeWhile { it.id in answers }.takeLastWhile { answers[it.id] == it.answerIndex }.size

    val isFinished: Boolean get() = exerciseIndex >= exercises.size

    /** The current exercise and question. Not available once the session [isFinished]. */
    val exercise: Exercise get() = exercises[exerciseIndex]
    val question: Question get() = exercise.questions[questionIndex]

    /** Position of the current question in the session, from 0. */
    val position: Int get() = exercises.take(exerciseIndex).sumOf { it.questions.size } + questionIndex
    val isAnswered: Boolean get() = !isFinished && question.id in answers
    val isLastQuestion: Boolean get() = position == questionCount - 1

    /** Answers the current question. A second answer is ignored. */
    fun answer(choice: Int): QuizSession {
        if (isFinished || isAnswered) return this
        require(choice in question.choices.indices) { "No choice $choice" }
        return copy(answers = answers + (question.id to choice))
    }

    /** Moves on, once the current question is answered. After the last one the session is finished. */
    fun advance(): QuizSession = when {
        !isAnswered -> this
        questionIndex < exercise.questions.lastIndex -> copy(questionIndex = questionIndex + 1)
        else -> copy(exerciseIndex = exerciseIndex + 1, questionIndex = 0)
    }
}
