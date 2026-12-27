package com.toecly.core

import com.toecly.core.exercise.ToeicPart
import com.toecly.core.progress.AnswerCount
import com.toecly.core.progress.ProgressTracker
import com.toecly.core.session.SessionPlan
import com.toecly.core.settings.LanguageChoice
import com.toecly.core.settings.MascotColor
import com.toecly.core.settings.SettingsStore
import com.toecly.core.settings.TextSize
import com.toecly.core.settings.ThemeChoice
import com.toecly.core.storage.InMemoryStore
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZoneContext
import kotlinx.datetime.TransitionHandler
import kotlinx.datetime.toInstant
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/** Data written by the Flutter app (1.x) must stay readable: the update must not lose anyone's progress. */
class FlutterDataTest {
    private fun v1(data: String) = """{"version":1,"data":$data}"""

    private val draw = """"exerciseIds":["p5"],"choices":{"p5":["d","c","b","a"]},"answers":{"p5":3}"""
    private val store = InMemoryStore(
        mapOf(
            "answer_stats" to v1("""{"part5":[12,9],"part5.grammar":[7,6],"part7":[4,1]}"""),
            "missed_question_ids" to v1("""["p7-3#2","p5"]"""),
            "seen_question_ids" to v1("""["p5"]"""),
            "session_history" to v1(
                """[{"mode":"mockExam","finishedAt":"2026-12-26T18:04:05.123456","parts":[5,6,7],"totalQuestions":100,"correctAnswers":71,"durationSeconds":4260},{"mode":"unknown"}]""",
            ),
            "daily_progress" to v1("""{"2026-12-26":25,"2026-12-27":20}"""),
            "daily_goal" to v1("20"),
            "known_words" to v1("""["w-001","w-002"]"""),
            "achievements_seen" to v1("""["firstExam"]"""),
            "last_practice" to v1("""{"parts":[5,7],"count":20}"""),
            "quiz_in_progress" to v1("""{"location":"/review/session?count=10",$draw,"exerciseIndex":0,"questionIndex":0}"""),
            "exam_in_progress" to v1("""{$draw,"currentIndex":0,"endsAt":"2026-12-27T10:15:30.123456","totalSeconds":4500}"""),
            "reminder" to v1("""{"enabled":true,"minutes":1230}"""),
            "theme_mode" to "dark",
            "language" to "fr",
            "text_size" to "large",
            "accent" to "bordeaux",
            "haptics" to "off",
            "sounds" to "on",
        ),
    )

    @Test
    fun `progress is kept`() {
        val tracker = ProgressTracker(store, clockAt("2026-12-27T09:00"))
        val overview = tracker.overview()
        assertEquals(AnswerCount(12, 9), overview.byPart[ToeicPart.Part5])
        assertEquals(AnswerCount(4, 1), overview.byPart[ToeicPart.Part7])
        assertEquals(1, overview.sessionCount, "the malformed entry is ignored")
        assertEquals(listOf(20, 20, 2, 2), listOf(overview.answeredToday, overview.dailyTarget, overview.streak, overview.knownWordCount))
        assertEquals(420, tracker.lastExamScore())
        assertEquals(listOf("p7-3#2", "p5"), tracker.missedQuestionIds(emptySet()))
        assertEquals(emptyList(), tracker.takeNewAchievements())
        assertEquals(SessionPlan.Practice(setOf(ToeicPart.Part5, ToeicPart.Part7), 20), tracker.lastPracticePlan)
    }

    @Test
    fun `sessions in progress can be resumed`() {
        val tracker = ProgressTracker(store)
        val quiz = assertNotNull(tracker.savedQuiz)
        assertEquals(SessionPlan.Review(10), quiz.plan)
        assertEquals(1, quiz.restore(listOf(exercise("p5")))?.correctCount)
        val exam = assertNotNull(tracker.savedExam)
        val localEnd = LocalDateTime.parse("2026-12-27T10:15:30.123456").toInstant(TimeZoneContext.System.currentTimeZone(), TransitionHandler.USE_OFFSET_BEFORE)
        assertEquals(localEnd, exam.endsAt)
        assertTrue(exam.flagged.isEmpty())
    }

    @Test
    fun `settings are kept, and the accent color becomes the chameleon's`() {
        val settings = SettingsStore(store)
        with(settings.settings.value) {
            assertEquals(ThemeChoice.Dark, theme)
            assertEquals(LanguageChoice.French, language)
            assertEquals(TextSize.Large, textSize)
            assertEquals(MascotColor.Wine, mascot)
            assertEquals(false to true, haptics to sounds)
            assertEquals(true to LocalTime(20, 30), reminder.enabled to reminder.time)
        }
        settings.update { it.copy(mascot = MascotColor.Blue) }
        assertEquals(MascotColor.Blue, SettingsStore(store).settings.value.mascot)
    }

    @Test
    fun `corrupted data is ignored and data from a newer app is left alone`() {
        val newer = """{"version":2,"data":["x"]}"""
        val store = InMemoryStore(mapOf("answer_stats" to "{oops", "known_words" to newer))
        val tracker = ProgressTracker(store)
        assertEquals(0, tracker.overview().answeredCount)
        tracker.markWordKnown("w-001")
        assertEquals(newer, store.values["known_words"])
    }
}
