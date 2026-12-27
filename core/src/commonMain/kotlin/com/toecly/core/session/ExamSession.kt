package com.toecly.core.session

import com.toecly.core.exercise.Exercise
import com.toecly.core.exercise.Question
import com.toecly.core.exercise.ToeicPart

/** A question of the exam with its exercise, which holds the documents and the part. */
data class ExamEntry(val exercise: Exercise, val questionIndex: Int) {
    val question: Question get() = exercise.questions[questionIndex]
}

/**
 * A mock exam: free navigation, and answers can change until it is submitted.
 * Immutable: every action gives the next state.
 */
data class ExamSession(
    val exercises: List<Exercise>,
    /** Choice picked, by question id. */
    val answers: Map<String, Int> = emptyMap(),
    /** Ids of the questions marked to be looked at again. */
    val flagged: Set<String> = emptySet(),
    val currentIndex: Int = 0,
) {
    /** Every question, in exam order. */
    val entries: List<ExamEntry> = exercises.flatMap { exercise -> exercise.questions.indices.map { ExamEntry(exercise, it) } }

    val current: ExamEntry get() = entries[currentIndex]
    val unansweredCount: Int get() = entries.size - answers.size
    val correctCount: Int get() = entries.count(::isCorrect)
    val successRate: Double get() = if (entries.isEmpty()) 0.0 else correctCount.toDouble() / entries.size
    val mistakes: List<ExamEntry> get() = entries.filterNot(::isCorrect)

    fun isCorrect(entry: ExamEntry): Boolean = answers[entry.question.id] == entry.question.answerIndex

    fun entriesOf(part: ToeicPart): List<ExamEntry> = entries.filter { it.exercise.part == part }

    /** Picks or changes the answer to the current question. */
    fun answer(choice: Int): ExamSession {
        require(choice in current.question.choices.indices) { "No choice $choice" }
        return copy(answers = answers + (current.question.id to choice))
    }

    fun toggleFlag(): ExamSession {
        val id = current.question.id
        return copy(flagged = if (id in flagged) flagged - id else flagged + id)
    }

    /** Moves to the question at [index], or stays when there is none. */
    fun goTo(index: Int): ExamSession = if (index in entries.indices) copy(currentIndex = index) else this
}
