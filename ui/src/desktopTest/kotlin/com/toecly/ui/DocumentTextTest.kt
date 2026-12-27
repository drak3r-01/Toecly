package com.toecly.ui

import com.toecly.core.exercise.ExerciseBank
import com.toecly.core.content.FolderContentSource
import com.toecly.core.exercise.DocumentType
import com.toecly.core.exercise.ExerciseDocument
import com.toecly.ui.exercise.ChatMessage
import com.toecly.ui.exercise.parseDocumentText
import kotlinx.coroutines.test.runTest
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class DocumentTextTest {
    private fun parse(type: DocumentType, text: String) = parseDocumentText(ExerciseDocument(type, null, text))

    @Test
    fun `an email opens with its header lines`() {
        val email = parse(DocumentType.Email, "To: Ana Silva\nSubject: Order 12\n\nDear Ana,\n\nIt left today.\nBest,\nTom")
        assertEquals(listOf("To" to "Ana Silva", "Subject" to "Order 12"), email.header)
        assertEquals(listOf("Dear Ana,", "It left today.\nBest,\nTom"), email.paragraphs)
    }

    @Test
    fun `a blank to fill in stays in the text`() {
        val email = parse(DocumentType.Email, "To: Ana\nSubject: Your [1]\n\nHello")
        assertEquals(listOf("To" to "Ana"), email.header)
        assertEquals(listOf("Subject: Your [1]", "Hello"), email.paragraphs)
    }

    @Test
    fun `a chat is a list of messages`() {
        val chat = parse(DocumentType.OnlineChat, "Ken Ito (10:12): Are you in?\nLea: Yes.\nRoom 4.")
        assertEquals(listOf(ChatMessage("Ken Ito", "10:12", "Are you in?"), ChatMessage("Lea", null, "Yes.\nRoom 4.")), chat.messages)
    }

    @Test
    fun `no word of the question bank is lost`() = runTest {
        fun words(text: String) = text.split(Regex("""[^\p{L}\p{N}]+""")).filter(String::isNotEmpty)
        val documents = ExerciseBank(FolderContentSource(File(System.getProperty("toecly.assets")))).all().flatMap { it.documents }
        assertTrue(documents.size > 400)
        for (document in documents) {
            val parsed = parseDocumentText(document)
            val shown = parsed.header.flatMap { listOf(it.first, it.second) } + parsed.paragraphs +
                parsed.messages.flatMap { listOfNotNull(it.speaker, it.time, it.text) }
            assertEquals(words(document.text), shown.flatMap(::words))
            val isChat = document.type == DocumentType.OnlineChat || document.type == DocumentType.TextMessage
            if (isChat) assertTrue(parsed.messages.isNotEmpty(), "no message in: ${document.text}")
        }
    }
}
