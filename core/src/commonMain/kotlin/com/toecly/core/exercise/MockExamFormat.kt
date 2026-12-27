package com.toecly.core.exercise

import kotlin.time.Duration
import kotlin.time.Duration.Companion.minutes

/** The official TOEIC Reading section: 30 + 4x4 + 29 + 5x5 = 100 questions in 75 minutes. */
object MockExamFormat {
    val duration: Duration = 75.minutes

    /** The single-document sets hold 29 questions on average, so a drawn exam can differ slightly. */
    const val QUESTION_COUNT = 100

    internal const val PART5_QUESTIONS = 30
    internal const val PART6_TEXTS = 4

    /** Part 7 sets, by number of documents. */
    internal val PART7_SETS = mapOf(1 to 10, 2 to 2, 3 to 3)
}
