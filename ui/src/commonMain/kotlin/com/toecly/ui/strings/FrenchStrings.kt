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

/** French, always with "tu". */
object FrenchStrings : Strings {
    override val home = "Accueil"
    override val practice = "S’entraîner"
    override val exam = "Examen"
    override val review = "Réviser"
    override val settings = "Réglages"
    override val back = "Retour"
    override val close = "Fermer"
    override val cancel = "Annuler"

    override fun part(part: ToeicPart) = "Partie ${part.number}"
    override fun partName(part: ToeicPart) = when (part) {
        ToeicPart.Part5 -> "Phrases à compléter"
        ToeicPart.Part6 -> "Textes à compléter"
        ToeicPart.Part7 -> "Compréhension de textes"
    }
    override fun category(category: QuestionCategory) = when (category) {
        QuestionCategory.Grammar -> "Grammaire"
        QuestionCategory.Vocabulary -> "Vocabulaire"
        QuestionCategory.Connector -> "Mots de liaison"
        QuestionCategory.SentenceInsertion -> "Insertion de phrase"
        QuestionCategory.MainIdea -> "Idée principale"
        QuestionCategory.Detail -> "Détail"
        QuestionCategory.Inference -> "Inférence"
        QuestionCategory.Purpose -> "Objectif"
        QuestionCategory.NotTrue -> "Faux (NOT)"
        QuestionCategory.VocabularyInContext -> "Vocabulaire en contexte"
    }
    override fun document(type: DocumentType) = when (type) {
        DocumentType.Email -> "E-mail"
        DocumentType.Letter -> "Lettre"
        DocumentType.Memo -> "Note de service"
        DocumentType.Notice -> "Avis"
        DocumentType.Advertisement -> "Publicité"
        DocumentType.Article -> "Article"
        DocumentType.TextMessage -> "SMS"
        DocumentType.OnlineChat -> "Discussion en ligne"
        DocumentType.Form -> "Formulaire"
        DocumentType.Invoice -> "Facture"
        DocumentType.Schedule -> "Planning"
        DocumentType.JobAd -> "Offre d’emploi"
        DocumentType.WebPage -> "Page web"
        DocumentType.Review -> "Avis client"
    }
    override fun percent(rate: Float) = "${(rate * 100).roundToInt()}\u00A0%"

    override val estimatedScore = "Score Reading estimé"
    override val outOf495 = "sur 495"
    override fun estimatedTotal(min: Int, max: Int) = "Total estimé : $min à $max sur 990"
    override fun estimatedRange(min: Int, max: Int) = "Entre $min et $max"
    override val scoreExplained =
        "C’est une approximation par paliers, d’après ton taux de réussite. Le Listening n’est pas estimé : le total suppose le même niveau qu’en Reading."
    override val aboutScore = "Comprendre ce score"
    override val noScoreTitle = "Ton score t’attend"
    override val noScoreText = "Réponds à quelques questions pour le voir apparaître."
    override fun resume(done: Int, total: Int) = "Reprendre, $done sur $total"
    override fun morePractice(questionCount: Int) = "Encore ${questions(questionCount)}"
    override val dailyGoal = "Objectif du jour"
    override val dailyGoalReached = "Objectif atteint, bravo !"
    override fun streak(days: Int) = when (days) {
        0 -> "Atteins ton objectif pour lancer une série"
        1 -> "Série de 1 jour"
        else -> "Série de $days jours"
    }
    override val weakSpots = "Points faibles"
    override val weakSpotsHint = "Touche une ligne pour t’y entraîner."
    override fun weakSpot(part: ToeicPart, category: QuestionCategory) = "${part(part)} · ${category(category)}"
    override val progress = "Progression"
    override val progressHint = "Score Reading estimé par jour d’entraînement"
    override fun activity(questions: Int, sessions: Int) =
        "${questions(questions)}, ${if (sessions < 2) "$sessions séance" else "${grouped(sessions)} séances"}"
    override fun dayAndMonth(day: LocalDate) = "${day.day} ${MONTHS[day.month.number - 1]}"

    override val questionCount = "Nombre de questions"
    override fun customCount(max: Int) = "Entre 1 et $max"
    override val otherCount = "Autre nombre"
    override val start = "Commencer"
    override val stopwatch = "Chronomètre"
    override val stopwatchHint = "Affiche le temps passé"
    override fun questionsToReview(count: Int) = if (count < 2) "question à réviser" else "questions à réviser"
    override val reviewHint = "Une bonne réponse retire la question de la liste."
    override val nothingToReview = "Rien à réviser"
    override val nothingToReviewText = "Tes prochaines erreurs t’attendront ici."

    override fun questionPosition(position: Int, total: Int) = "Question $position sur $total"
    override val right = "Bien attrapé !"
    override fun rightInARow(count: Int) = "$count d’affilée"
    override fun wrong(answer: String) = "Raté, c’était « $answer »"
    override fun wrongLetter(letter: Char) = "Raté, c’était la réponse $letter"
    override fun unanswered(answer: String) = "Sans réponse, c’était « $answer »"
    override fun unansweredLetter(letter: Char) = "Sans réponse, c’était la $letter"
    override val next = "Suivant"
    override val previous = "Précédent"
    override val finish = "Terminer"
    override val flag = "Marquer pour revoir"
    override val unflag = "Retirer la marque"
    override val enterKey = "Entrée"
    override val answerKeys = "Touches A, B, C, D pour répondre"
    override val leaveSessionTitle = "Quitter la session ?"
    override val leaveSessionText = "Tes réponses sont enregistrées. Tu peux reprendre depuis l’accueil."
    override val keepGoing = "Continuer"
    override val leaveAndResumeLater = "Reprendre plus tard"
    override val abandon = "Abandonner"
    override val sessionDone = "Session terminée"
    override fun outOf(total: Int) = "sur $total"
    override fun resultMessage(rate: Double) = when {
        rate >= 0.9 -> "Remarquable, un vrai niveau C1."
        rate >= 0.7 -> "Du bon travail. Garde ce rythme."
        rate >= 0.5 -> "Tu y es presque. Rejoue tes erreurs."
        else -> "Chaque erreur est une leçon. Rejoue-les."
    }
    override val noQuestion = "Aucune question pour cette sélection."
    override val loadError = "Impossible de charger les questions."
    override val questionPanel = "Panneau de la question"

    override fun examFormat(questions: Int, minutes: Int) = "$questions questions\n$minutes minutes"
    override val examHint = "Comme le vrai Reading, avec la correction à la fin."
    override val startExam = "Commencer l’examen"
    override fun questionsAvailable(count: Int) = questions(count)
    override val examInProgress = "Examen en cours"
    override val examInProgressText = "Tu as quitté un examen avant de le rendre. Le temps continue de s’écouler."
    override val resumeExam = "Reprendre"
    override val yourAnswers = "Tes réponses"
    override val answered = "Répondue"
    override val toDo = "À faire"
    override val flagged = "Marquée"
    override val submit = "Rendre"
    override val submitTitle = "Rendre l’examen ?"
    override fun submitText(unanswered: Int, flagged: Int): String {
        val left = listOfNotNull(
            "$unanswered sans réponse".takeIf { unanswered > 0 },
            (if (flagged < 2) "$flagged marquée" else "$flagged marquées").takeIf { flagged > 0 },
        )
        return if (left.isEmpty()) "Tu as répondu à tout. Tu ne pourras plus changer tes réponses."
        else "Il te reste des questions : ${left.joinToString(" et ")}."
    }
    override val quitExamTitle = "Quitter l’examen ?"
    override val quitExamText = "Tes réponses seront perdues."
    override val quit = "Quitter"
    override val timeLeft = "Temps restant"
    override val examDone = "Examen blanc terminé"
    override val timeUp = "Temps écoulé, ton examen a été rendu"
    override fun partResult(part: ToeicPart, correct: Int, total: Int) = "${part(part)} : $correct sur $total"
    override val timeUsed = "Temps utilisé"
    override fun minutes(minutes: Long) = "$minutes min"
    override val lastExam = "Dernier examen"
    override fun points(difference: Int) = when {
        difference > 0 -> "+$difference points"
        difference < 0 -> "\u2212${-difference} points"
        else -> "Même score"
    }
    override fun reviewMistakes(count: Int) = if (count < 2) "Revoir l’erreur" else "Revoir $count erreurs"
    override val correction = "Correction"
    override val allQuestions = "Toutes"
    override val mistakes = "Erreurs"

    override val wordCards = "Cartes de mots"
    override fun wordsKnown(known: Int, total: Int) = "$known ${if (known < 2) "connu" else "connus"} sur $total"
    override fun partOfSpeech(partOfSpeech: PartOfSpeech) = when (partOfSpeech) {
        PartOfSpeech.Noun -> "nom"
        PartOfSpeech.Verb -> "verbe"
        PartOfSpeech.Adjective -> "adjectif"
        PartOfSpeech.Adverb -> "adverbe"
        PartOfSpeech.Preposition -> "préposition"
        PartOfSpeech.Conjunction -> "conjonction"
        PartOfSpeech.Phrase -> "expression"
    }
    override fun wordDirection(direction: WordDirection) = when (direction) {
        WordDirection.EnglishFirst -> "Anglais"
        WordDirection.FrenchFirst -> "Français"
        WordDirection.Mixed -> "Mélangé"
    }
    override val flipHint = "Touche la carte pour voir le sens"
    override val guessEnglishHint = "Trouve le mot anglais, puis touche la carte"
    override val againWord = "À revoir"
    override val knownWord = "Je le sais"
    override val allWordsKnown = "Paquet terminé !"
    override val allWordsKnownText = "Tu connais tous les mots."
    override val restart = "Recommencer"

    override val achievements = "Succès"
    override fun achievementCount(unlocked: Int, total: Int) =
        if (unlocked < 2) "$unlocked débloqué sur $total" else "$unlocked débloqués sur $total"
    override val newAchievement = "Nouveau succès !"
    override val wonderful = "Super"
    override val locked = "À débloquer"
    override fun achievementTitle(achievement: Achievement) = when (achievement) {
        Achievement.Streak3 -> "Étincelle"
        Achievement.Streak7 -> "En feu"
        Achievement.Streak30 -> "Inarrêtable"
        Achievement.Answered100 -> "Les cent premières"
        Achievement.Answered500 -> "Cinq cents"
        Achievement.Answered1000 -> "Club des mille"
        Achievement.FirstExam -> "Jour d’examen"
        Achievement.Words25 -> "Collection de mots"
    }
    override fun achievementText(achievement: Achievement) = when (achievement) {
        Achievement.Streak3 -> "Atteins ton objectif 3 jours de suite."
        Achievement.Streak7 -> "Atteins ton objectif 7 jours de suite."
        Achievement.Streak30 -> "Atteins ton objectif 30 jours de suite."
        Achievement.Answered100 -> "Réponds à 100 questions."
        Achievement.Answered500 -> "Réponds à 500 questions."
        Achievement.Answered1000 -> "Réponds à 1\u00A0000 questions."
        Achievement.FirstExam -> "Termine un examen blanc."
        Achievement.Words25 -> "Connais 25 cartes de mots."
    }

    override val yourChameleon = "Ton caméléon"
    override fun mascot(color: MascotColor) = when (color) {
        MascotColor.Green -> "Vert"
        MascotColor.Sun -> "Jaune"
        MascotColor.Pink -> "Rose"
        MascotColor.Wine -> "Bordeaux"
        MascotColor.Violet -> "Violet"
        MascotColor.Blue -> "Bleu"
    }
    override val theme = "Thème"
    override fun theme(choice: ThemeChoice) = when (choice) {
        ThemeChoice.System -> "Auto"
        ThemeChoice.Light -> "Clair"
        ThemeChoice.Dark -> "Sombre"
    }
    override val language = "Langue"
    override fun language(choice: LanguageChoice) = when (choice) {
        LanguageChoice.System -> "Auto"
        LanguageChoice.English -> "English"
        LanguageChoice.French -> "Français"
    }
    override val textSize = "Taille du texte"
    override fun textSize(size: TextSize) = when (size) {
        TextSize.Small -> "Petit"
        TextSize.Normal -> "Normal"
        TextSize.Large -> "Grand"
        TextSize.Huge -> "Très grand"
    }
    override val dailyTarget = "Objectif quotidien"
    override fun questions(count: Int) = if (count < 2) "$count question" else "${grouped(count)} questions"
    override val vibrations = "Vibrations"
    override val vibrationsHint = "Quand tu réponds à une question"
    override val sounds = "Sons"
    override val soundsHint = "Un petit son après chaque réponse"
    override val animations = "Animations"
    override val animationsHint = "Le caméléon et les écrans bougent"
    override val reminder = "Rappel de série"
    override val reminderHint = "Une notification les jours où ton objectif n’est pas atteint"
    override val reminderTime = "Heure du rappel"
    override val reminderDenied = "Les notifications sont bloquées. Autorise-les pour Toecly dans les réglages du téléphone."
    override val save = "Enregistrer"
    override val resetProgress = "Réinitialiser la progression"
    override val resetProgressHint = "Efface les statistiques, l’historique, les erreurs et les mots connus. Tes réglages sont gardés."
    override val resetTitle = "Tout réinitialiser ?"
    override val resetText = "Toute ta progression sera effacée, sans retour possible."
    override val reset = "Réinitialiser"
    override fun version(name: String) = "Version $name"

    override fun reminderText(streak: Int) = when (streak) {
        0 -> "C’est l’heure de quelques questions de TOEIC !"
        1 -> "Garde ta série d’un jour : réponds à quelques questions aujourd’hui."
        else -> "Garde ta série de $streak jours : réponds à quelques questions aujourd’hui."
    }

    private fun grouped(number: Int) = number.withThousands('\u00A0')

    private val MONTHS = listOf("janv.", "févr.", "mars", "avr.", "mai", "juin", "juil.", "août", "sept.", "oct.", "nov.", "déc.")
}

internal fun Int.withThousands(separator: Char): String =
    toString().reversed().chunked(3).joinToString(separator.toString()).reversed()
