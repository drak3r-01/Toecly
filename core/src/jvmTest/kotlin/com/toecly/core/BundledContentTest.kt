package com.toecly.core

import com.toecly.core.content.FolderContentSource
import com.toecly.core.exercise.ExerciseBank
import com.toecly.core.exercise.ToeicPart
import com.toecly.core.exercise.parseExerciseLot
import com.toecly.core.word.parseWordLot
import kotlinx.coroutines.test.runTest
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Checks every question and word lot of `assets/`. Run it alone after editing one: `./gradlew checkContent`. */
class BundledContentTest {
    private fun lots(folder: String): List<File> =
        assetsFolder.resolve(folder).listFiles { file -> file.extension == "json" }!!.sorted()

    @Test
    fun `every question lot is valid and every id is unique`() {
        val problems = mutableListOf<String>()
        val ids = mutableMapOf<String, String>()
        for (part in ToeicPart.entries) {
            for (lot in lots(part.assetFolder)) {
                val parsed = parseExerciseLot(part, lot.readText())
                val name = "${part.assetFolder}/${lot.name}"
                parsed.errors.mapTo(problems) { "$name: $it" }
                for (id in parsed.exercises.flatMap { exercise -> exercise.questions.map { it.id }.toSet() + exercise.id }) {
                    ids.put(id, name)?.let { other -> problems += "$name: id $id is already used in $other" }
                }
            }
        }
        assertTrue(problems.isEmpty(), problems.joinToString("\n", prefix = "\n"))
    }

    @Test
    fun `the right answer is not recognisable by its length`() = runTest {
        for ((part, exercises) in ExerciseBank(FolderContentSource(assetsFolder)).all().groupBy { it.part }) {
            val questions = exercises.flatMap { it.questions }
            val longest = questions.count { question -> question.choices.all { it == question.answer || it.length < question.answer.length } }
            assertTrue(longest * 100 < questions.size * 40, "$part: the right answer is the longest in $longest of ${questions.size} questions")
        }
    }

    @Test
    fun `every word lot is valid, with unique ids and words`() {
        val lots = lots("words").associate { it.name to parseWordLot(it.readText()) }
        val problems = lots.flatMap { (name, lot) -> lot.errors.map { "$name: $it" } }
        assertTrue(problems.isEmpty(), problems.joinToString("\n", prefix = "\n"))
        val cards = lots.values.flatMap { it.cards }
        assertEquals(emptyList(), cards.groupBy { it.id }.filterValues { it.size > 1 }.keys.toList(), "repeated ids")
        assertEquals(emptyList(), cards.groupBy { it.word.lowercase() }.filterValues { it.size > 1 }.keys.toList(), "repeated words")
    }

    @Test
    fun `the app loads all three parts and skips the sample files`() = runTest {
        val bank = ExerciseBank(FolderContentSource(assetsFolder))
        assertTrue(bank.countQuestions().values.all { it >= 500 }, bank.countQuestions().toString())
        assertTrue(bank.all().none { "sample" in it.id })
    }
}
