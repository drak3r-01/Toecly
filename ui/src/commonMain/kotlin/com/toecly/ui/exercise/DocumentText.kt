package com.toecly.ui.exercise

import com.toecly.core.exercise.DocumentType
import com.toecly.core.exercise.ExerciseDocument

/** One message of a chat. [time] is the "10:12" written after some names. */
internal data class ChatMessage(val speaker: String, val time: String?, val text: String)

/** The text of a document split into what is laid out differently. */
internal data class DocumentText(
    /** Lines such as "From: Seaview Hotel" that open an e-mail or a memo. */
    val header: List<Pair<String, String>>,
    val paragraphs: List<String>,
    /** The messages, for a chat. [paragraphs] then holds what comes before the first one. */
    val messages: List<ChatMessage>,
)

private val HEADER_LINE = Regex("""(From|To|Cc|Date|Subject): (.+)""")
private val MESSAGE_START = Regex("""(\p{Lu}[^:\[(]{0,39}?)(?: ?[\[(]([^])]*)[])])?: (.+)""")

internal fun parseDocumentText(document: ExerciseDocument): DocumentText {
    val lines = document.text.trim().lines()
    // A line holding a blank such as "[1]" stays in the text, where blanks are drawn.
    val header = lines.map { HEADER_LINE.matchEntire(it.trim()) }.takeWhile { it != null && !PART6_BLANK.containsMatchIn(it.value) }
        .map { it!!.groupValues[1] to it.groupValues[2] }
    val body = lines.drop(header.size)

    if (document.type != DocumentType.OnlineChat && document.type != DocumentType.TextMessage) {
        return DocumentText(header, body.toParagraphs(), emptyList())
    }
    val messages = mutableListOf<ChatMessage>()
    val before = mutableListOf<String>()
    for (line in body.map(String::trim)) {
        val start = MESSAGE_START.matchEntire(line)
        when {
            start != null -> messages += ChatMessage(start.groupValues[1].trim(), start.groupValues[2].ifEmpty { null }, start.groupValues[3])
            messages.isEmpty() -> before += line
            line.isNotEmpty() -> messages += messages.removeLast().let { it.copy(text = "${it.text}\n$line") }
        }
    }
    return DocumentText(header, before.toParagraphs(), messages)
}

private fun List<String>.toParagraphs(): List<String> =
    joinToString("\n") { it.trimEnd() }.split(Regex("\n{2,}")).map(String::trim).filter(String::isNotEmpty)
