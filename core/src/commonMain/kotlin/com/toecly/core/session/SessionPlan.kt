package com.toecly.core.session

import com.toecly.core.exercise.QuestionCategory
import com.toecly.core.exercise.ToeicPart

/** What a session with immediate correction asks. The mock exam has no options, so no plan. */
sealed interface SessionPlan {
    val questionCount: Int

    /**
     * New questions from [parts], or only those of [category] (a weak spot to train).
     * An empty set of parts means all of them.
     */
    data class Practice(
        val parts: Set<ToeicPart>,
        override val questionCount: Int,
        val category: QuestionCategory? = null,
    ) : SessionPlan

    /** The questions missed before. A right answer takes the question off the list. */
    data class Review(override val questionCount: Int) : SessionPlan

    companion object {
        const val DEFAULT_QUESTION_COUNT = 10
    }
}

/**
 * Text saved with a session in progress, such as `/quiz?parts=5,6&count=10`.
 * These were the page addresses of the former Flutter app, so its saved sessions can be resumed.
 */
internal fun SessionPlan.encode(): String = when (this) {
    is SessionPlan.Practice -> buildString {
        append("/quiz?parts=${parts.map { it.number }.sorted().joinToString(",")}&count=$questionCount")
        category?.let { append("&category=${it.jsonName}") }
    }
    is SessionPlan.Review -> "/review/session?count=$questionCount"
}

internal fun decodeSessionPlan(text: String): SessionPlan? {
    val options = text.substringAfter('?', "").split('&').associate { it.substringBefore('=') to it.substringAfter('=', "") }
    val count = options["count"]?.toIntOrNull()?.takeIf { it > 0 } ?: return null
    return when (text.substringBefore('?')) {
        "/quiz" -> SessionPlan.Practice(
            parts = options["parts"].orEmpty().split(',').mapNotNull { it.toIntOrNull()?.let(ToeicPart::fromNumber) }.toSet()
                .ifEmpty { ToeicPart.entries.toSet() },
            questionCount = count,
            category = options["category"]?.let(QuestionCategory::fromJsonName),
        )
        "/review/session" -> SessionPlan.Review(count)
        else -> null
    }
}
