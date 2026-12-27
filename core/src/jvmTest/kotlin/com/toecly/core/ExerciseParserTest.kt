package com.toecly.core

import com.toecly.core.exercise.DocumentType
import com.toecly.core.exercise.MAX_TEXT_LENGTH
import com.toecly.core.exercise.QuestionCategory
import com.toecly.core.exercise.ToeicPart
import com.toecly.core.exercise.parseExerciseLot
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ExerciseParserTest {
    private fun errorOf(part: ToeicPart, json: String): String {
        val lot = parseExerciseLot(part, "[$json]")
        assertTrue(lot.exercises.isEmpty())
        return lot.errors.single()
    }

    private fun choices(answerIndex: Any = 1) = """"choices":["a","b","c","d"],"answerIndex":$answerIndex,"explanation":"x""""
    private fun part6(text: String = "[1] [2] [3] [4]", blanks: List<Int> = listOf(1, 2, 3, 4)) =
        """{"id":"p6","documentType":"job_ad","text":"$text","questions":[${blanks.joinToString { """{"blank":$it,${choices()}}""" }}]}"""
    private fun part7(documents: Int, questions: Int) = """{"id":"p7",
        "documents":[${List(documents) { """{"type":"email","title":"T","text":"Body"}""" }.joinToString()}],
        "questions":[${List(questions) { """{"prompt":"Why?",${choices()},"category":"purpose"}""" }.joinToString()}]}"""

    @Test
    fun `reads a part 5 sentence`() {
        val exercise = parseExerciseLot(ToeicPart.Part5, "[${part5Json("p5-1")}]").exercises.single()
        assertEquals("p5-1", exercise.questions.single().id)
        assertEquals("a", exercise.questions.single().answer)
        assertEquals(QuestionCategory.Grammar, exercise.questions.single().category)
    }

    @Test
    fun `reads a part 6 text and numbers its questions`() {
        val exercise = parseExerciseLot(ToeicPart.Part6, "[${part6()}]").exercises.single()
        assertEquals(DocumentType.JobAd, exercise.documents.single().type)
        assertEquals(listOf("p6#1", "p6#2", "p6#3", "p6#4"), exercise.questions.map { it.id })
    }

    @Test
    fun `reads part 7 sets of one to three documents`() {
        assertEquals(2, parseExerciseLot(ToeicPart.Part7, "[${part7(1, 2)}]").exercises.single().questions.size)
        assertEquals(3, parseExerciseLot(ToeicPart.Part7, "[${part7(3, 5)}]").exercises.single().documents.size)
        assertContains(errorOf(ToeicPart.Part7, part7(1, 5)), "2 to 4 questions")
        assertContains(errorOf(ToeicPart.Part7, part7(2, 4)), "exactly 5 questions")
        assertContains(errorOf(ToeicPart.Part7, part7(4, 5)), "1 to 3 documents")
    }

    @Test
    fun `reports what is wrong and keeps the valid exercises`() {
        val lot = parseExerciseLot(ToeicPart.Part5, """[${part5Json("ok")}, {"id":"bad"}, 3]""")
        assertEquals(listOf("ok"), lot.exercises.map { it.id })
        assertEquals(listOf("bad", "#2"), lot.errors.map { it.substringBefore(':') })
        assertEquals(listOf("invalid JSON"), parseExerciseLot(ToeicPart.Part5, "{oops").errors)
        assertContains(parseExerciseLot(ToeicPart.Part5, "{}").errors.single(), "JSON list")
    }

    @Test
    fun `rejects malformed questions`() {
        val valid = part5Json("p")
        assertContains(errorOf(ToeicPart.Part5, valid.replace("___", "")), "exactly once")
        assertContains(errorOf(ToeicPart.Part5, valid.replace("\"d\"", "\"A\"")), "all be different")
        assertContains(errorOf(ToeicPart.Part5, valid.replace(",\"d\"", "")), "exactly 4")
        assertContains(errorOf(ToeicPart.Part5, valid.replace("\"d\"", "4")), "exactly 4")
        assertContains(errorOf(ToeicPart.Part5, valid.replace("\"answerIndex\":0", "\"answerIndex\":4")), "0 to 3")
        assertContains(errorOf(ToeicPart.Part5, valid.replace("\"answerIndex\":0", "\"answerIndex\":\"0\"")), "0 to 3")
        assertContains(errorOf(ToeicPart.Part5, valid.replace("grammar", "main_idea")), "not valid for part 5")
        assertContains(errorOf(ToeicPart.Part5, valid.replace("\"x\"", "\" \"")), "explanation")
        assertContains(errorOf(ToeicPart.Part6, part6(text = "[1] [2] [3]")), "[4] exactly once")
        assertContains(errorOf(ToeicPart.Part6, part6(blanks = listOf(1, 3, 2, 4))), "blank must be 2")
        assertContains(errorOf(ToeicPart.Part6, part6(text = "[1] [2] [3] [4]" + "x".repeat(MAX_TEXT_LENGTH))), "characters long")
    }

    @Test
    fun `shuffling moves the choices but never the right answer`() {
        val original = question("q")
        val orders = List(30) { original.shuffled(Random(it)) }
        assertTrue(orders.all { it.answer == "a" })
        assertTrue(orders.map { it.choices }.distinct().size > 1)
        val markers = original.copy(choices = listOf("[A]", "[B]", "[C]", "[D]"), answerIndex = 2)
        assertTrue(List(30) { markers.shuffled(Random(it)) }.all { it == markers })
    }
}
