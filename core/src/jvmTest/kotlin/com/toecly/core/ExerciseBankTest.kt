package com.toecly.core

import com.toecly.core.content.ContentSource
import com.toecly.core.content.FolderContentSource
import com.toecly.core.exercise.ExerciseBank
import com.toecly.core.exercise.QuestionCategory
import com.toecly.core.exercise.ToeicPart
import kotlinx.coroutines.test.runTest
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFails
import kotlin.test.assertTrue

class ExerciseBankTest {
    private val bank = ExerciseBank(FolderContentSource(assetsFolder), Random(1))

    @Test
    fun `practice never exceeds the number of questions asked and stays in the chosen parts`() = runTest {
        val drawn = bank.drawPractice(setOf(ToeicPart.Part6, ToeicPart.Part7), 10)
        assertTrue(drawn.sumOf { it.questions.size } <= 10)
        assertTrue(drawn.none { it.part == ToeicPart.Part5 })
        assertEquals(10, bank.drawPractice(setOf(ToeicPart.Part5), 10).size)
    }

    @Test
    fun `practice on a category only draws exercises holding it`() = runTest {
        val drawn = bank.drawPractice(setOf(ToeicPart.Part7), 20, QuestionCategory.Inference)
        assertTrue(drawn.isNotEmpty() && drawn.all { exercise -> exercise.questions.any { it.category == QuestionCategory.Inference } })
    }

    @Test
    fun `questions never seen come first`() = runTest {
        val part5 = bank.all().filter { it.part == ToeicPart.Part5 }.map { it.id }
        val unseen = part5.take(5).toSet()
        val drawn = bank.drawPractice(setOf(ToeicPart.Part5), 8, seen = part5.toSet() - unseen).map { it.id }
        assertEquals(unseen, drawn.take(5).toSet())
        assertEquals(8, drawn.size)
    }

    @Test
    fun `the mock exam follows the official format`() = runTest {
        val exam = bank.drawMockExam()
        assertEquals(exam.map { it.part.number }.sorted(), exam.map { it.part.number })
        val part7 = exam.filter { it.part == ToeicPart.Part7 }
        assertEquals(30, exam.count { it.part == ToeicPart.Part5 })
        assertEquals(4, exam.count { it.part == ToeicPart.Part6 })
        assertEquals(List(10) { 1 } + listOf(2, 2, 3, 3, 3), part7.map { it.documents.size })
    }

    @Test
    fun `review draws the exercises of the missed questions, at least one`() = runTest {
        val set = bank.all().first { it.part == ToeicPart.Part7 && it.questions.size == 5 }
        assertEquals(listOf(set.id), bank.drawReview(listOf(set.questions[2].id, "gone"), 1).map { it.id })
        assertTrue(bank.drawReview(emptyList(), 10).isEmpty())
    }

    @Test
    fun `a faulty exercise or a repeated id is skipped, not fatal`() = runTest {
        val content = FakeContent(
            mapOf(
                "questions/part5/lot01.json" to "[${part5Json("p5-1")}]",
                "questions/part5/lot02.json" to "{not json",
                "questions/part5/lot03.json" to "[${part5Json("p5-1")}, ${part5Json("p5-2")}]",
                "questions/part5/README.md" to "",
                "questions/part5/sample.json" to "[${part5Json("sample")}]",
            ),
        )
        assertEquals(listOf("p5-1", "p5-2"), ExerciseBank(content).all().map { it.id })
    }

    @Test
    fun `a failed load is tried again`() = runTest {
        var broken = true
        val working = FakeContent(mapOf("questions/part5/lot01.json" to "[${part5Json("p5-1")}]"))
        val bank = ExerciseBank(object : ContentSource by working {
            override fun readText(path: String) = if (broken) error("disk") else working.readText(path)
        })
        assertFails { bank.all() }
        broken = false
        assertEquals(1, bank.all().size)
    }
}
