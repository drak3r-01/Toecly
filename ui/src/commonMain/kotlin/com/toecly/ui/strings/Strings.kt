package com.toecly.ui.strings

import androidx.compose.runtime.staticCompositionLocalOf
import com.toecly.core.exercise.DocumentType
import com.toecly.core.exercise.QuestionCategory
import com.toecly.core.exercise.ToeicPart
import com.toecly.core.progress.Achievement
import com.toecly.core.settings.LanguageChoice
import com.toecly.core.settings.MascotColor
import com.toecly.core.settings.TextSize
import com.toecly.core.settings.ThemeChoice
import com.toecly.core.word.PartOfSpeech
import com.toecly.core.word.WordDirection
import kotlinx.datetime.LocalDate

/**
 * Every text of the app. One object per language: the compiler reports a missing translation.
 * Question explanations are not here: they come with the questions and stay in English.
 */
interface Strings {
    // Navigation
    val home: String
    val practice: String
    val exam: String
    val review: String
    val settings: String
    val back: String
    val close: String
    val cancel: String

    // Parts, categories, documents
    fun part(part: ToeicPart): String
    fun partName(part: ToeicPart): String
    fun category(category: QuestionCategory): String
    fun document(type: DocumentType): String
    fun percent(rate: Float): String

    // Home
    val estimatedScore: String
    val outOf495: String
    fun estimatedTotal(min: Int, max: Int): String
    fun estimatedRange(min: Int, max: Int): String
    val scoreExplained: String
    val aboutScore: String
    val noScoreTitle: String
    val noScoreText: String
    fun resume(done: Int, total: Int): String
    fun morePractice(questionCount: Int): String
    val dailyGoal: String
    val dailyGoalReached: String
    fun streak(days: Int): String
    val weakSpots: String
    val weakSpotsHint: String
    fun weakSpot(part: ToeicPart, category: QuestionCategory): String
    val progress: String
    val progressHint: String
    fun activity(questions: Int, sessions: Int): String
    fun dayAndMonth(day: LocalDate): String

    // Practice and review
    val questionCount: String
    fun customCount(max: Int): String
    val otherCount: String
    val start: String
    val stopwatch: String
    val stopwatchHint: String
    fun questionsToReview(count: Int): String
    val reviewHint: String
    val nothingToReview: String
    val nothingToReviewText: String

    // Session
    fun questionPosition(position: Int, total: Int): String
    val right: String
    fun rightInARow(count: Int): String
    fun wrong(answer: String): String
    fun wrongLetter(letter: Char): String
    fun unanswered(answer: String): String
    fun unansweredLetter(letter: Char): String
    val next: String
    val previous: String
    val finish: String
    val flag: String
    val unflag: String
    val enterKey: String
    val answerKeys: String
    val leaveSessionTitle: String
    val leaveSessionText: String
    val keepGoing: String
    val leaveAndResumeLater: String
    val abandon: String
    val sessionDone: String
    fun outOf(total: Int): String
    fun resultMessage(rate: Double): String
    val noQuestion: String
    val loadError: String
    val questionPanel: String

    // Mock exam
    fun examFormat(questions: Int, minutes: Int): String
    val examHint: String
    val startExam: String
    fun questionsAvailable(count: Int): String
    val examInProgress: String
    val examInProgressText: String
    val resumeExam: String
    val yourAnswers: String
    val answered: String
    val toDo: String
    val flagged: String
    val submit: String
    val submitTitle: String
    fun submitText(unanswered: Int, flagged: Int): String
    val quitExamTitle: String
    val quitExamText: String
    val quit: String
    val timeLeft: String
    val examDone: String
    val timeUp: String
    fun partResult(part: ToeicPart, correct: Int, total: Int): String
    val timeUsed: String
    fun minutes(minutes: Long): String
    val lastExam: String
    fun points(difference: Int): String
    fun reviewMistakes(count: Int): String
    val correction: String
    val allQuestions: String
    val mistakes: String

    // Word cards
    val wordCards: String
    fun wordsKnown(known: Int, total: Int): String
    fun partOfSpeech(partOfSpeech: PartOfSpeech): String
    fun wordDirection(direction: WordDirection): String
    val flipHint: String
    val guessEnglishHint: String
    val againWord: String
    val knownWord: String
    val allWordsKnown: String
    val allWordsKnownText: String
    val restart: String

    // Achievements
    val achievements: String
    fun achievementCount(unlocked: Int, total: Int): String
    val newAchievement: String
    val wonderful: String
    val locked: String
    fun achievementTitle(achievement: Achievement): String
    fun achievementText(achievement: Achievement): String

    // Settings
    val yourChameleon: String
    fun mascot(color: MascotColor): String
    val theme: String
    fun theme(choice: ThemeChoice): String
    val language: String
    fun language(choice: LanguageChoice): String
    val textSize: String
    fun textSize(size: TextSize): String
    val dailyTarget: String
    fun questions(count: Int): String
    val vibrations: String
    val vibrationsHint: String
    val sounds: String
    val soundsHint: String
    val animations: String
    val animationsHint: String
    val reminder: String
    val reminderHint: String
    val reminderTime: String
    val reminderDenied: String
    val save: String
    val resetProgress: String
    val resetProgressHint: String
    val resetTitle: String
    val resetText: String
    val reset: String
    fun version(name: String): String

    /** Text of the daily notification. */
    fun reminderText(streak: Int): String
}

val LocalStrings = staticCompositionLocalOf<Strings> { error("LocalStrings is missing") }

/** [systemLanguage] is a two-letter code such as "fr". Any language other than French gets English. */
fun stringsFor(choice: LanguageChoice, systemLanguage: String): Strings = when (choice) {
    LanguageChoice.English -> EnglishStrings
    LanguageChoice.French -> FrenchStrings
    LanguageChoice.System -> if (systemLanguage == "fr") FrenchStrings else EnglishStrings
}
