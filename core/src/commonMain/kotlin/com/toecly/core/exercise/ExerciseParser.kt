package com.toecly.core.exercise

import com.toecly.core.content.asInt
import com.toecly.core.content.asObject
import com.toecly.core.content.asString
import com.toecly.core.content.parseJsonOrNull
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject

const val CHOICE_COUNT = 4
const val PART5_BLANK = "___"

/** Longest text (sentence, passage or document) accepted, to keep every text readable. */
const val MAX_TEXT_LENGTH = 4000

/** Valid exercises of a lot, plus one message per problem found. */
data class ParsedLot(val exercises: List<Exercise>, val errors: List<String>)

/** Parses a lot: a JSON list of exercises of [part]. The format is described in `docs/QUESTION_FORMAT.md`. */
fun parseExerciseLot(part: ToeicPart, json: String): ParsedLot {
    val root = parseJsonOrNull(json) ?: return ParsedLot(emptyList(), listOf("invalid JSON"))
    if (root !is JsonArray) return ParsedLot(emptyList(), listOf("a lot must be a JSON list of exercises"))

    val exercises = mutableListOf<Exercise>()
    val errors = mutableListOf<String>()
    root.forEachIndexed { index, item ->
        try {
            exercises += parseExercise(part, item.asObject ?: invalid("must be an object"))
        } catch (error: InvalidExercise) {
            errors += "${item.asObject?.get("id").asString ?: "#$index"}: ${error.message}"
        }
    }
    return ParsedLot(exercises, errors)
}

private class InvalidExercise(message: String) : Exception(message)

private fun invalid(message: String): Nothing = throw InvalidExercise(message)

private fun parseExercise(part: ToeicPart, json: JsonObject): Exercise {
    val id = json.string("id")
    return when (part) {
        ToeicPart.Part5 -> parsePart5(id, json)
        ToeicPart.Part6 -> parsePart6(id, json)
        ToeicPart.Part7 -> parsePart7(id, json)
    }
}

private fun parsePart5(id: String, json: JsonObject): Exercise {
    val sentence = json.text("sentence")
    if (!sentence.containsOnce(PART5_BLANK)) {
        invalid("\"sentence\" must contain the blank marker \"$PART5_BLANK\" exactly once")
    }
    return Exercise(id, ToeicPart.Part5, emptyList(), listOf(parseQuestion(id, sentence, json, ToeicPart.Part5)))
}

private fun parsePart6(id: String, json: JsonObject): Exercise {
    val text = json.text("text")
    val type = json.documentType("documentType")
    val questions = json.list("questions")
    if (questions.size != 4) invalid("needs exactly 4 questions, found ${questions.size}")
    for (blank in 1..4) {
        if (!text.containsOnce("[$blank]")) invalid("\"text\" must contain the marker [$blank] exactly once")
    }
    return Exercise(
        id = id,
        part = ToeicPart.Part6,
        documents = listOf(ExerciseDocument(type, title = null, text)),
        questions = questions.mapIndexed { index, item ->
            val question = item.asObject ?: invalid("questions[$index] must be an object")
            val number = index + 1
            if (question["blank"].asInt != number) invalid("questions[$index].blank must be $number")
            parseQuestion("$id#$number", "[$number]", question, ToeicPart.Part6)
        },
    )
}

private fun parsePart7(id: String, json: JsonObject): Exercise {
    val documents = json.list("documents")
    if (documents.size !in 1..3) invalid("needs 1 to 3 documents, found ${documents.size}")
    val questions = json.list("questions")
    if (documents.size == 1 && questions.size !in 2..4) {
        invalid("single-document exercises need 2 to 4 questions, found ${questions.size}")
    }
    if (documents.size > 1 && questions.size != 5) {
        invalid("multiple-document exercises need exactly 5 questions, found ${questions.size}")
    }
    return Exercise(
        id = id,
        part = ToeicPart.Part7,
        documents = documents.mapIndexed { index, item ->
            val document = item.asObject ?: invalid("documents[$index] must be an object")
            ExerciseDocument(document.documentType("type"), document.optionalString("title"), document.text("text"))
        },
        questions = questions.mapIndexed { index, item ->
            val question = item.asObject ?: invalid("questions[$index] must be an object")
            parseQuestion("$id#${index + 1}", question.string("prompt"), question, ToeicPart.Part7)
        },
    )
}

private fun parseQuestion(id: String, prompt: String, json: JsonObject, part: ToeicPart): Question {
    val choices = json.list("choices").map { it.asString.orEmpty() }
    if (choices.size != CHOICE_COUNT || choices.any(String::isBlank)) {
        invalid("$id: \"choices\" must hold exactly $CHOICE_COUNT non-empty strings")
    }
    if (choices.distinctBy { it.trim().lowercase() }.size != CHOICE_COUNT) invalid("$id: \"choices\" must all be different")

    val answerIndex = json["answerIndex"].asInt
    if (answerIndex == null || answerIndex !in choices.indices) {
        invalid("$id: \"answerIndex\" must be an integer from 0 to ${CHOICE_COUNT - 1}")
    }

    val category = json.optionalString("category")?.let { name ->
        QuestionCategory.fromJsonName(name)?.takeIf { it in QuestionCategory.allowedIn(part) }
            ?: invalid("$id: category \"$name\" is not valid for part ${part.number}")
    }
    return Question(id, prompt, choices, answerIndex, json.string("explanation"), category)
}

private fun String.containsOnce(marker: String) = indexOf(marker).let { it >= 0 && it == lastIndexOf(marker) }

private fun JsonObject.string(key: String): String =
    this[key].asString?.takeIf(String::isNotBlank) ?: invalid("\"$key\" is missing or not a non-empty string")

private fun JsonObject.text(key: String): String {
    val value = string(key)
    if (value.length > MAX_TEXT_LENGTH) invalid("\"$key\" is ${value.length} characters long (max $MAX_TEXT_LENGTH)")
    return value
}

private fun JsonObject.optionalString(key: String): String? {
    val value = this[key]
    if (value == null || value is JsonNull) return null
    return value.asString?.takeIf(String::isNotBlank) ?: invalid("\"$key\" must be a non-empty string when present")
}

private fun JsonObject.list(key: String): JsonArray = this[key] as? JsonArray ?: invalid("\"$key\" is missing or not a list")

private fun JsonObject.documentType(key: String): DocumentType {
    val name = string(key)
    return DocumentType.fromJsonName(name) ?: invalid("unknown document type \"$name\"")
}
