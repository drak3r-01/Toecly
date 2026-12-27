package com.toecly.core.exercise

import kotlin.random.Random

/** Kind of document shown in Parts 6 and 7. Drives how it is drawn. */
enum class DocumentType(val jsonName: String) {
    Email("email"),
    Letter("letter"),
    Memo("memo"),
    Notice("notice"),
    Advertisement("advertisement"),
    Article("article"),
    TextMessage("text_message"),
    OnlineChat("online_chat"),
    Form("form"),
    Invoice("invoice"),
    Schedule("schedule"),
    JobAd("job_ad"),
    WebPage("web_page"),
    Review("review"),
    ;

    companion object {
        fun fromJsonName(name: String): DocumentType? = entries.find { it.jsonName == name }
    }
}

/** What a question tests; used for the statistics per category. */
enum class QuestionCategory(val jsonName: String) {
    Grammar("grammar"),
    Vocabulary("vocabulary"),
    Connector("connector"),
    SentenceInsertion("sentence_insertion"),
    MainIdea("main_idea"),
    Detail("detail"),
    Inference("inference"),
    Purpose("purpose"),
    NotTrue("not_true"),
    VocabularyInContext("vocabulary_in_context"),
    ;

    companion object {
        fun fromJsonName(name: String): QuestionCategory? = entries.find { it.jsonName == name }

        /** Categories accepted in [part]. */
        fun allowedIn(part: ToeicPart): Set<QuestionCategory> = when (part) {
            ToeicPart.Part5 -> setOf(Grammar, Vocabulary)
            ToeicPart.Part6 -> setOf(Grammar, Vocabulary, Connector, SentenceInsertion)
            ToeicPart.Part7 -> setOf(MainIdea, Detail, Inference, Purpose, NotTrue, VocabularyInContext, SentenceInsertion)
        }
    }
}

/** A text to read (Parts 6 and 7). */
data class ExerciseDocument(val type: DocumentType, val title: String?, val text: String)

/** One multiple-choice question. */
data class Question(
    /** Stable and unique: the exercise id in Part 5, `<exerciseId>#<n>` otherwise. */
    val id: String,
    /** Part 5: the sentence with its blank. Part 6: the blank label (`[2]`). Part 7: the question. */
    val prompt: String,
    val choices: List<String>,
    val answerIndex: Int,
    val explanation: String,
    val category: QuestionCategory?,
) {
    val answer: String get() = choices[answerIndex]

    /**
     * Copy with the choices in random order. Position markers (`[A]` to `[D]`, Part 7 sentence
     * insertion) keep their order, or the tile lettered A could read "[C]".
     */
    fun shuffled(random: Random): Question {
        if (choices.all(POSITION_MARKER::matches)) return this
        val shuffled = choices.shuffled(random)
        return copy(choices = shuffled, answerIndex = shuffled.indexOf(answer))
    }

    private companion object {
        val POSITION_MARKER = Regex("""\[[A-D]]""")
    }
}

/** A block shown together on screen: a sentence, a text with blanks, or one to three documents, with their questions. */
data class Exercise(
    val id: String,
    val part: ToeicPart,
    val documents: List<ExerciseDocument>,
    val questions: List<Question>,
) {
    fun shuffled(random: Random): Exercise = copy(questions = questions.map { it.shuffled(random) })
}
