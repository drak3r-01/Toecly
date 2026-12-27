package com.toecly.core

import com.toecly.core.content.ContentSource
import com.toecly.core.exercise.DocumentType
import com.toecly.core.exercise.Exercise
import com.toecly.core.exercise.ExerciseDocument
import com.toecly.core.exercise.Question
import com.toecly.core.exercise.QuestionCategory
import com.toecly.core.exercise.ToeicPart
import java.io.File
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZoneContext
import kotlinx.datetime.TransitionHandler
import kotlinx.datetime.toInstant
import kotlin.time.Clock
import kotlin.time.Instant

/** The real `assets/` folder of the repository. */
val assetsFolder = File(System.getProperty("toecly.assets"))

/** Question whose right answer is "a", at index 0. */
fun question(id: String, category: QuestionCategory? = null) =
    Question(id, "We ___ it.", listOf("a", "b", "c", "d"), 0, "Because.", category)

fun exercise(id: String, part: ToeicPart = ToeicPart.Part5, questions: Int = 1, documents: Int = 0, category: QuestionCategory? = null) =
    Exercise(
        id = id,
        part = part,
        documents = List(documents) { ExerciseDocument(DocumentType.Email, "Title", "Text") },
        questions = if (part == ToeicPart.Part5) listOf(question(id, category)) else List(questions) { question("$id#${it + 1}", category) },
    )

fun part5Json(id: String) =
    """{"id":"$id","sentence":"We ___ it.","choices":["a","b","c","d"],"answerIndex":0,"explanation":"x","category":"grammar"}"""

class FakeContent(private val files: Map<String, String>) : ContentSource {
    override fun list(folder: String) = files.keys.filter { it.substringBeforeLast('/') == folder }.map { it.substringAfterLast('/') }

    override fun readText(path: String) = files.getValue(path)
}

fun clockAt(localTime: String) = object : Clock {
    override fun now(): Instant = LocalDateTime.parse(localTime).toInstant(TimeZoneContext.System.currentTimeZone(), TransitionHandler.USE_OFFSET_BEFORE)
}
