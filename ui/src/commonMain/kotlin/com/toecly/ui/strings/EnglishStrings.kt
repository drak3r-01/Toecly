package com.toecly.ui.strings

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
import kotlinx.datetime.number
import kotlin.math.roundToInt

object EnglishStrings : Strings {
    override val home = "Home"
    override val practice = "Practice"
    override val exam = "Exam"
    override val review = "Review"
    override val settings = "Settings"
    override val back = "Back"
    override val close = "Close"
    override val cancel = "Cancel"

    override fun part(part: ToeicPart) = "Part ${part.number}"
    override fun partName(part: ToeicPart) = when (part) {
        ToeicPart.Part5 -> "Incomplete sentences"
        ToeicPart.Part6 -> "Text completion"
        ToeicPart.Part7 -> "Reading comprehension"
    }
    override fun category(category: QuestionCategory) = when (category) {
        QuestionCategory.Grammar -> "Grammar"
        QuestionCategory.Vocabulary -> "Vocabulary"
        QuestionCategory.Connector -> "Connectors"
        QuestionCategory.SentenceInsertion -> "Sentence insertion"
        QuestionCategory.MainIdea -> "Main idea"
        QuestionCategory.Detail -> "Detail"
        QuestionCategory.Inference -> "Inference"
        QuestionCategory.Purpose -> "Purpose"
        QuestionCategory.NotTrue -> "NOT true"
        QuestionCategory.VocabularyInContext -> "Vocabulary in context"
    }
    override fun document(type: DocumentType) = when (type) {
        DocumentType.Email -> "Email"
        DocumentType.Letter -> "Letter"
        DocumentType.Memo -> "Memo"
        DocumentType.Notice -> "Notice"
        DocumentType.Advertisement -> "Advertisement"
        DocumentType.Article -> "Article"
        DocumentType.TextMessage -> "Text message"
        DocumentType.OnlineChat -> "Online chat"
        DocumentType.Form -> "Form"
        DocumentType.Invoice -> "Invoice"
        DocumentType.Schedule -> "Schedule"
        DocumentType.JobAd -> "Job ad"
        DocumentType.WebPage -> "Web page"
        DocumentType.Review -> "Review"
    }
    override fun percent(rate: Float) = "${(rate * 100).roundToInt()}%"

    override val estimatedScore = "Estimated Reading score"
    override val outOf495 = "out of 495"
    override fun estimatedTotal(min: Int, max: Int) = "Estimated total: $min to $max out of 990"
    override fun estimatedRange(min: Int, max: Int) = "Between $min and $max"
    override val scoreExplained =
        "This is an approximation by tiers, based on your success rate. Listening is not estimated: the total assumes the same level as in Reading."
    override val aboutScore = "About this score"
    override val noScoreTitle = "Your score is waiting"
    override val noScoreText = "Answer a few questions to see it."
    override fun resume(done: Int, total: Int) = "Resume, $done of $total"
    override fun morePractice(questionCount: Int) = questions(questionCount).replace(" ", " more ")
    override val dailyGoal = "Today’s goal"
    override val dailyGoalReached = "Goal reached, well done!"
    override fun streak(days: Int) = if (days == 0) "Reach your goal to start a streak" else "$days-day streak"
    override val weakSpots = "Weak spots"
    override val weakSpotsHint = "Tap a line to train on it."
    override fun weakSpot(part: ToeicPart, category: QuestionCategory) = "${part(part)} · ${category(category)}"
    override val progress = "Progress"
    override val progressHint = "Estimated Reading score per day of practice"
    override fun activity(questions: Int, sessions: Int) =
        "${questions(questions)}, ${if (sessions == 1) "1 session" else "${sessions.withThousands(',')} sessions"}"
    override fun dayAndMonth(day: LocalDate) = "${MONTHS[day.month.number - 1]} ${day.day}"

    override val questionCount = "Number of questions"
    override fun customCount(max: Int) = "Between 1 and $max"
    override val otherCount = "Another number"
    override val start = "Start"
    override val stopwatch = "Stopwatch"
    override val stopwatchHint = "Shows the time spent"
    override fun questionsToReview(count: Int) = if (count == 1) "question to review" else "questions to review"
    override val reviewHint = "A right answer takes the question off the list."
    override val nothingToReview = "Nothing to review"
    override val nothingToReviewText = "Your next mistakes will wait for you here."

    override fun questionPosition(position: Int, total: Int) = "Question $position of $total"
    override val right = "Nice catch!"
    override fun rightInARow(count: Int) = "$count in a row"
    override fun wrong(answer: String) = "Missed, it was “$answer”"
    override fun wrongLetter(letter: Char) = "Missed, it was answer $letter"
    override fun unanswered(answer: String) = "No answer, it was “$answer”"
    override fun unansweredLetter(letter: Char) = "No answer, it was $letter"
    override val next = "Next"
    override val previous = "Previous"
    override val finish = "Finish"
    override val flag = "Mark for review"
    override val unflag = "Remove the mark"
    override val enterKey = "Enter"
    override val answerKeys = "Press A, B, C or D to answer"
    override val leaveSessionTitle = "Leave this session?"
    override val leaveSessionText = "Your answers are saved. You can resume from the home screen."
    override val keepGoing = "Keep going"
    override val leaveAndResumeLater = "Resume later"
    override val abandon = "Discard"
    override val sessionDone = "Session complete"
    override fun outOf(total: Int) = "out of $total"
    override fun resultMessage(rate: Double) = when {
        rate >= 0.9 -> "Outstanding, a real C1 performance."
        rate >= 0.7 -> "Solid work. Keep that rhythm going."
        rate >= 0.5 -> "Getting there. Replay your misses."
        else -> "Every mistake is a lesson. Replay them."
    }
    override val noQuestion = "No question for this selection."
    override val loadError = "The questions could not be loaded."
    override val questionPanel = "Question panel"

    override fun examFormat(questions: Int, minutes: Int) = "$questions questions\n$minutes minutes"
    override val examHint = "Like the real Reading section, corrected at the end."
    override val startExam = "Start the exam"
    override fun questionsAvailable(count: Int) = questions(count)
    override val examInProgress = "Exam in progress"
    override val examInProgressText = "You left an exam before submitting it. The clock is still running."
    override val resumeExam = "Resume"
    override val yourAnswers = "Your answers"
    override val answered = "Answered"
    override val toDo = "To do"
    override val flagged = "Marked"
    override val submit = "Submit"
    override val submitTitle = "Submit the exam?"
    override fun submitText(unanswered: Int, flagged: Int): String {
        val left = listOfNotNull("$unanswered unanswered".takeIf { unanswered > 0 }, "$flagged marked".takeIf { flagged > 0 })
        return if (left.isEmpty()) "You answered everything. You will not be able to change your answers."
        else "You still have questions: ${left.joinToString(" and ")}."
    }
    override val quitExamTitle = "Quit the exam?"
    override val quitExamText = "Your answers will be lost."
    override val quit = "Quit"
    override val timeLeft = "Time left"
    override val examDone = "Mock exam complete"
    override val timeUp = "Time is up, your exam was submitted"
    override fun partResult(part: ToeicPart, correct: Int, total: Int) = "${part(part)}: $correct of $total"
    override val timeUsed = "Time used"
    override fun minutes(minutes: Long) = "$minutes min"
    override val lastExam = "Last exam"
    override fun points(difference: Int) = when {
        difference > 0 -> "+$difference points"
        difference < 0 -> "\u2212${-difference} points"
        else -> "Same score"
    }
    override fun reviewMistakes(count: Int) = if (count == 1) "See the mistake" else "See $count mistakes"
    override val correction = "Answers"
    override val allQuestions = "All"
    override val mistakes = "Mistakes"

    override val wordCards = "Word cards"
    override fun wordsKnown(known: Int, total: Int) = "$known of $total words known"
    override fun partOfSpeech(partOfSpeech: PartOfSpeech) = partOfSpeech.jsonName
    override fun wordDirection(direction: WordDirection) = when (direction) {
        WordDirection.EnglishFirst -> "English"
        WordDirection.FrenchFirst -> "French"
        WordDirection.Mixed -> "Mixed"
    }
    override val flipHint = "Tap the card to see the meaning"
    override val guessEnglishHint = "Find the English word, then tap the card"
    override val againWord = "Again"
    override val knownWord = "I know it"
    override val allWordsKnown = "Deck complete!"
    override val allWordsKnownText = "You know every word."
    override val restart = "Start over"

    override val achievements = "Achievements"
    override fun achievementCount(unlocked: Int, total: Int) = "$unlocked of $total unlocked"
    override val newAchievement = "New achievement!"
    override val wonderful = "Great"
    override val locked = "Locked"
    override fun achievementTitle(achievement: Achievement) = when (achievement) {
        Achievement.Streak3 -> "Spark"
        Achievement.Streak7 -> "On fire"
        Achievement.Streak30 -> "Unstoppable"
        Achievement.Answered100 -> "First hundred"
        Achievement.Answered500 -> "Five hundred"
        Achievement.Answered1000 -> "Thousand club"
        Achievement.FirstExam -> "Exam day"
        Achievement.Words25 -> "Word collector"
    }
    override fun achievementText(achievement: Achievement) = when (achievement) {
        Achievement.Streak3 -> "Reach your daily goal 3 days in a row."
        Achievement.Streak7 -> "Reach your daily goal 7 days in a row."
        Achievement.Streak30 -> "Reach your daily goal 30 days in a row."
        Achievement.Answered100 -> "Answer 100 questions."
        Achievement.Answered500 -> "Answer 500 questions."
        Achievement.Answered1000 -> "Answer 1,000 questions."
        Achievement.FirstExam -> "Finish a mock exam."
        Achievement.Words25 -> "Know 25 word cards."
    }

    override val yourChameleon = "Your chameleon"
    override fun mascot(color: MascotColor) = when (color) {
        MascotColor.Green -> "Green"
        MascotColor.Sun -> "Yellow"
        MascotColor.Pink -> "Pink"
        MascotColor.Wine -> "Burgundy"
        MascotColor.Violet -> "Violet"
        MascotColor.Blue -> "Blue"
    }
    override val theme = "Theme"
    override fun theme(choice: ThemeChoice) = when (choice) {
        ThemeChoice.System -> "Auto"
        ThemeChoice.Light -> "Light"
        ThemeChoice.Dark -> "Dark"
    }
    override val language = "Language"
    override fun language(choice: LanguageChoice) = when (choice) {
        LanguageChoice.System -> "Auto"
        LanguageChoice.English -> "English"
        LanguageChoice.French -> "Français"
    }
    override val textSize = "Text size"
    override fun textSize(size: TextSize) = when (size) {
        TextSize.Small -> "Small"
        TextSize.Normal -> "Normal"
        TextSize.Large -> "Large"
        TextSize.Huge -> "Huge"
    }
    override val dailyTarget = "Daily goal"
    override fun questions(count: Int) = if (count == 1) "1 question" else "${count.withThousands(',')} questions"
    override val vibrations = "Vibrations"
    override val vibrationsHint = "When you answer a question"
    override val sounds = "Sounds"
    override val soundsHint = "A short sound after each answer"
    override val animations = "Animations"
    override val animationsHint = "The chameleon and the screens move"
    override val reminder = "Streak reminder"
    override val reminderHint = "A notification on days when your goal is not reached"
    override val reminderTime = "Reminder time"
    override val reminderDenied = "Notifications are blocked. Allow them for Toecly in the phone settings."
    override val save = "Save"
    override val resetProgress = "Reset progress"
    override val resetProgressHint = "Erases statistics, history, mistakes and known words. Your settings are kept."
    override val resetTitle = "Reset all progress?"
    override val resetText = "All your progress will be erased. This cannot be undone."
    override val reset = "Reset"
    override fun version(name: String) = "Version $name"

    override fun reminderText(streak: Int) =
        if (streak == 0) "Time for a few TOEIC questions!" else "Keep your $streak-day streak alive: answer a few questions today."

    private val MONTHS = listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")
}
