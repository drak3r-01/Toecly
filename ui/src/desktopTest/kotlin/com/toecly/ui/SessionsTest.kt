package com.toecly.ui

import androidx.compose.ui.input.key.Key
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.pressKey
import com.toecly.core.exercise.MockExamFormat
import com.toecly.core.exercise.ToeicPart
import com.toecly.core.session.ExamSession
import com.toecly.core.session.SessionPlan
import com.toecly.core.settings.ThemeChoice
import com.toecly.ui.app.Route
import com.toecly.ui.quiz.reviewableQuestionIds
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.seconds

internal val isAnswer = SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.RadioButton)

/** Whole sessions, from the first question to the result. */
@OptIn(ExperimentalTestApi::class)
class SessionsTest {
    private fun AppUnderTest.waitForAnswers() = waitUntil("answers", 10_000) { onAllNodes(isAnswer).fetchSemanticsNodes().size == 4 }

    private fun AppUnderTest.answer(index: Int) {
        waitForAnswers()
        onAllNodes(isAnswer)[index].performScrollTo().performClick()
        waitForIdle()
    }

    private fun AppUnderTest.practice(part: ToeicPart, count: Int) = runOnIdle { navigator.open(Route.Quiz(SessionPlan.Practice(setOf(part), count))) }

    @Test
    fun practiceShowsEveryPart() {
        for (device in Device.entries) for (part in ToeicPart.entries) runApp(device, theme = if (device == Device.Phone) ThemeChoice.Light else ThemeChoice.Dark) {
            practice(part, 5)
            waitForAnswers()
            screenshot("$device/quiz-$part-open")
            answer(1)
            screenshot("$device/quiz-$part-corrected")
        }
    }

    @Test
    fun aPracticeSessionGoesToItsResultAndIsRecorded() = runApp {
        practice(ToeicPart.Part5, 3)
        repeat(3) { index ->
            answer(0)
            onNodeWithText(if (index == 2) "Terminer" else "Suivant").performClick()
        }
        onNodeWithText("Session terminée").assertIsDisplayed()
        screenshot("Phone/quiz-result")
        val overview = core.progress.overview()
        assertEquals(3, overview.answeredToday)
        assertNull(overview.savedQuiz)
    }

    @Test
    fun aSessionIsAnsweredWithTheKeyboardOnly() = runApp(Device.Computer) {
        practice(ToeicPart.Part5, 2)
        waitForAnswers()
        repeat(2) {
            onRoot().performKeyInput { pressKey(Key.B); pressKey(Key.Enter) }
            waitForIdle()
        }
        onNodeWithText("Session terminée").assertIsDisplayed()
        screenshot("Computer/quiz-result")
    }

    @Test
    fun aSessionLeftForLaterIsOfferedAgain() = runApp {
        practice(ToeicPart.Part5, 3)
        answer(0)
        onNodeWithText("Suivant").performClick()
        onNodeWithContentDescription("Fermer").performClick()
        screenshot("Phone/quiz-leave")
        onNodeWithText("Reprendre plus tard").performClick()
        onNodeWithText("Reprendre, 1 sur 3").performClick()
        waitForAnswers()
        onNodeWithContentDescription("Question 2 sur 3").assertIsDisplayed()
    }

    @Test
    fun missedQuestionsWaitInTheReviewTab() = runApp {
        practice(ToeicPart.Part5, 8)
        repeat(8) {
            answer(0)
            onNodeWithText(if (it == 7) "Terminer" else "Suivant").performClick()
        }
        val missed = runBlocking { core.reviewableQuestionIds() }.size
        assertTrue(missed > 0, "eight first answers in a row were right")
        runOnIdle { navigator.back() }
        onNodeWithText("Réviser").performClick()
        waitForIdle()
        onAllNodesWithText("$missed")[0].assertIsDisplayed()
        screenshot("Phone/review-some")
    }

    @Test
    fun aMockExamIsAnsweredSubmittedAndCorrected() {
        for (device in listOf(Device.Phone, Device.Computer)) runApp(device, theme = if (device == Device.Phone) ThemeChoice.Dark else ThemeChoice.Light) {
            onNodeWithText("Examen").performClick()
            onNodeWithText("Commencer l’examen").performScrollTo().performClick()
            answer(2)
            screenshot("$device/exam-question")
            assertNotNull(core.progress.savedExam)
            runOnIdle { navigator.back() }
            screenshot("$device/exam-in-progress")
            onNodeWithText("Reprendre").performScrollTo().performClick()
            waitForAnswers()
            onNodeWithContentDescription("Tes réponses").performClick()
            screenshot("$device/exam-sheet")
            onAllNodesWithText("Rendre")[0].performClick()
            screenshot("$device/exam-submit")
            onAllNodesWithText("Rendre").let { it[it.fetchSemanticsNodes().lastIndex] }.performClick()
            screenshot("$device/exam-result")
            assertNull(core.progress.savedExam)
        }
    }

    @Test
    fun anExamIsSubmittedWhenTimeIsUp() = runApp {
        val exam = ExamSession(runBlocking { core.bank.drawMockExam(emptySet()) })
        core.progress.saveExam(exam, core.clock.now() + 5.seconds, MockExamFormat.duration)
        runOnIdle { navigator.open(Route.Exam(resume = true)) }
        waitForAnswers()
        mainClock.advanceTimeBy(6_000)
        onNodeWithText("Temps écoulé, ton examen a été rendu").assertIsDisplayed()
        assertNull(core.progress.savedExam)
    }
}
