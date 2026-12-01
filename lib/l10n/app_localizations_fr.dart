// ignore: unused_import
import 'package:intl/intl.dart' as intl;

import 'app_localizations.dart';

// ignore_for_file: type=lint

/// The translations for French (`fr`).
class AppLocalizationsFr extends AppLocalizations {
  AppLocalizationsFr([String locale = 'fr']) : super(locale);

  @override
  String get appTitle => 'Toecly';

  @override
  String get navHome => 'Accueil';

  @override
  String get navPractice => 'Entraînement';

  @override
  String get navMockExam => 'Examen blanc';

  @override
  String get navReview => 'Révision';

  @override
  String get navSettings => 'Réglages';

  @override
  String get comingSoon => 'Bientôt disponible';

  @override
  String get practiceDescription =>
      'Choisis tes parties et le nombre de questions.';

  @override
  String mockExamDescription(int questions, int minutes) {
    return 'Simulation complète du Reading : $questions questions en $minutes minutes, correction à la fin.';
  }

  @override
  String get reviewDescription => 'Rejoue les questions que tu as ratées.';

  @override
  String get settingsTitle => 'Réglages';

  @override
  String get themeLabel => 'Thème';

  @override
  String get themeAuto => 'Auto';

  @override
  String get themeLight => 'Clair';

  @override
  String get themeDark => 'Sombre';

  @override
  String get languageLabel => 'Langue';

  @override
  String get languageAuto => 'Système';

  @override
  String get languageEnglish => 'English';

  @override
  String get languageFrench => 'Français';

  @override
  String get estimatedScoreTitle => 'Score Reading estimé';

  @override
  String estimatedScoreRange(int min, int max) {
    return '$min–$max / 495';
  }

  @override
  String get estimatedScoreEmpty => '— / 495';

  @override
  String get estimatedScoreDisclaimer =>
      'Approximation par paliers, d\'après ton taux de réussite. Le Listening n\'est pas estimé : le total suppose le même niveau qu\'en Reading (× 2).';

  @override
  String get resumePractice => 'Reprendre l\'entraînement';

  @override
  String partLabel(int number, String name) {
    return 'Partie $number · $name';
  }

  @override
  String get part5Name => 'Phrases à compléter';

  @override
  String get part6Name => 'Textes à compléter';

  @override
  String get part7Name => 'Compréhension de textes';

  @override
  String successRatePercent(int percent) {
    return '$percent %';
  }

  @override
  String documentTab(int number) {
    return 'Document $number';
  }

  @override
  String get docEmail => 'E-mail';

  @override
  String get docLetter => 'Lettre';

  @override
  String get docMemo => 'Note de service';

  @override
  String get docNotice => 'Avis';

  @override
  String get docAdvertisement => 'Publicité';

  @override
  String get docArticle => 'Article';

  @override
  String get docTextMessage => 'SMS';

  @override
  String get docOnlineChat => 'Discussion en ligne';

  @override
  String get docForm => 'Formulaire';

  @override
  String get docInvoice => 'Facture';

  @override
  String get docSchedule => 'Planning';

  @override
  String get docJobAd => 'Offre d\'emploi';

  @override
  String get docWebPage => 'Page web';

  @override
  String get docReview => 'Avis client';

  @override
  String get categoryGrammar => 'Grammaire';

  @override
  String get categoryVocabulary => 'Vocabulaire';

  @override
  String get categoryConnector => 'Mots de liaison';

  @override
  String get categorySentenceInsertion => 'Insertion de phrase';

  @override
  String get categoryMainIdea => 'Idée principale';

  @override
  String get categoryDetail => 'Détail';

  @override
  String get categoryInference => 'Inférence';

  @override
  String get categoryPurpose => 'Objectif';

  @override
  String get categoryNotTrue => 'Faux (NOT)';

  @override
  String get categoryVocabularyInContext => 'Vocabulaire en contexte';

  @override
  String quizQuestionCounter(int current, int total) {
    return 'Question $current / $total';
  }

  @override
  String get quizNext => 'Suivant';

  @override
  String get quizFinish => 'Terminer';

  @override
  String get quizClose => 'Fermer';

  @override
  String get quizCorrect => 'Bonne réponse !';

  @override
  String get quizIncorrect => 'Mauvaise réponse';

  @override
  String get quizExplanation => 'Explication';

  @override
  String quizBlankLabel(int number) {
    return 'Blanc $number';
  }

  @override
  String get quizSummaryTitle => 'Session terminée';

  @override
  String quizSummaryScore(int correct, int total) {
    return '$correct / $total bonnes réponses';
  }

  @override
  String get quizBackToPractice => 'Retour à l\'entraînement';

  @override
  String get quizEmpty => 'Aucune question disponible pour cette sélection.';

  @override
  String get quizLoadError => 'Impossible de charger les questions.';

  @override
  String get practicePartsLabel => 'Parties';

  @override
  String get practiceCountLabel => 'Nombre de questions';

  @override
  String get practiceStart => 'Commencer';

  @override
  String get examStart => 'Commencer l\'examen';

  @override
  String get examSubmit => 'Rendre';

  @override
  String get examPrevious => 'Précédent';

  @override
  String get examKeepWorking => 'Continuer';

  @override
  String get examSubmitTitle => 'Rendre l\'examen ?';

  @override
  String examUnanswered(int count) {
    return 'Questions sans réponse : $count';
  }

  @override
  String get examFlag => 'Marquer pour revoir';

  @override
  String get examUnflag => 'Retirer la marque';

  @override
  String examFlagged(int count) {
    return 'Questions marquées : $count';
  }

  @override
  String get examResumeTitle => 'Examen en cours';

  @override
  String get examResumeBody =>
      'Tu as quitté un examen avant de le rendre. Le temps a continué de s\'écouler.';

  @override
  String get examResume => 'Reprendre';

  @override
  String get examDiscard => 'Abandonner';

  @override
  String get examQuitTitle => 'Quitter l\'examen ?';

  @override
  String get examQuitMessage => 'Votre progression sera perdue.';

  @override
  String get examQuit => 'Quitter';

  @override
  String get examResultTitle => 'Résultat de l\'examen blanc';

  @override
  String get examTimeUp => 'Temps écoulé : votre examen a été rendu.';

  @override
  String examTimeUsed(int minutes) {
    return 'Temps utilisé : $minutes min';
  }

  @override
  String get examByPart => 'Par partie';

  @override
  String get examFilterAll => 'Toutes';

  @override
  String get examFilterMistakes => 'Erreurs';

  @override
  String get examNotAnswered => 'Sans réponse';

  @override
  String get examBackToExam => 'Terminer';

  @override
  String get reviewNothing => 'Aucune question à réviser. Bravo !';

  @override
  String reviewMissedCount(int count) {
    return 'Questions à réviser : $count';
  }

  @override
  String get practiceCustom => 'Personnalisé';

  @override
  String practiceCustomLabel(int max) {
    return 'Nombre (1–$max)';
  }

  @override
  String get quizBackToReview => 'Retour à la révision';

  @override
  String dashboardAnswered(int count) {
    return 'Questions répondues : $count';
  }

  @override
  String dashboardSessions(int count) {
    return 'Séances : $count';
  }

  @override
  String get resetProgressLabel => 'Progression';

  @override
  String get resetProgressHint =>
      'Efface les statistiques, l\'historique et les questions manquées. Le thème et la langue sont conservés.';

  @override
  String get resetProgressButton => 'Réinitialiser la progression';

  @override
  String get resetProgressTitle => 'Tout réinitialiser ?';

  @override
  String get resetProgressMessage => 'Cette action est irréversible.';

  @override
  String get resetProgressCancel => 'Annuler';

  @override
  String get resetProgressConfirm => 'Réinitialiser';

  @override
  String get estimatedTotalTitle => 'Total estimé (Reading × 2)';

  @override
  String estimatedTotalRange(int min, int max) {
    return '$min–$max / 990';
  }

  @override
  String get estimatedTotalEmpty => '— / 990';

  @override
  String get partDescription5 => 'Grammaire et vocabulaire dans une phrase.';

  @override
  String get partDescription6 => 'Complétez les blancs d\'un court texte.';

  @override
  String get partDescription7 =>
      'Lisez e-mails, annonces et articles, puis répondez.';

  @override
  String questionsAvailable(int count) {
    String _temp0 = intl.Intl.pluralLogic(
      count,
      locale: localeName,
      other: '$count questions disponibles',
      one: '1 question disponible',
    );
    return '$_temp0';
  }

  @override
  String practiceSelectionAvailable(int count) {
    String _temp0 = intl.Intl.pluralLogic(
      count,
      locale: localeName,
      other: '$count questions dans votre sélection',
      one: '1 question dans votre sélection',
    );
    return '$_temp0';
  }

  @override
  String get questionBankTitle => 'Banque de questions';

  @override
  String get questionBankHint =>
      'Chargée sur cet appareil, comptée au démarrage de l\'application.';

  @override
  String get greetingMorning => 'Bonjour';

  @override
  String get greetingAfternoon => 'Bon après-midi';

  @override
  String get greetingEvening => 'Bonsoir';

  @override
  String get summaryGreat =>
      'Remarquable. C\'est une vraie performance de niveau C1.';

  @override
  String get summaryGood => 'Du bon travail. Garde ce rythme.';

  @override
  String get summaryOk => 'Tu y es presque. Rejoue tes erreurs pour les fixer.';

  @override
  String get summaryKeep =>
      'Chaque erreur est une leçon. Révise-les et réessaie.';

  @override
  String get hapticsLabel => 'Vibrations';

  @override
  String get hapticsHint =>
      'Une légère vibration quand tu réponds à une question.';

  @override
  String get textSizeLabel => 'Taille du texte';

  @override
  String get textSizeSmall => 'Petit';

  @override
  String get textSizeNormal => 'Normal';

  @override
  String get textSizeLarge => 'Grand';

  @override
  String get textSizeHuge => 'Très grand';

  @override
  String get dailyGoalLabel => 'Objectif quotidien (questions par jour)';

  @override
  String get dailyGoalTitle => 'Objectif du jour';

  @override
  String dailyGoalProgress(int done, int goal) {
    return '$done / $goal questions';
  }

  @override
  String get dailyGoalReached => 'Objectif atteint, bravo !';

  @override
  String dailyStreak(int days) {
    String _temp0 = intl.Intl.pluralLogic(
      days,
      locale: localeName,
      other: 'Série de $days jours',
      one: 'Série de 1 jour',
      zero: 'Atteins ton objectif pour lancer une série',
    );
    return '$_temp0';
  }

  @override
  String get quizLeaveTitle => 'Quitter cette session ?';

  @override
  String get quizLeaveMessage =>
      'Tes réponses sont déjà enregistrées. Tu peux reprendre là où tu t\'es arrêté depuis l\'accueil.';

  @override
  String get quizLeaveStay => 'Continuer';

  @override
  String get quizLeaveSave => 'Quitter, reprendre plus tard';

  @override
  String get quizLeaveDiscard => 'Abandonner';

  @override
  String dashboardResumeSession(int done, int total) {
    return 'Reprendre ta session ($done / $total)';
  }

  @override
  String get weakSpotsTitle => 'Points faibles';

  @override
  String get weakSpotsHint =>
      'Tes taux de réussite les plus bas (5 réponses ou plus). Touche-en un pour t\'y entraîner.';

  @override
  String weakSpotName(int part, String category) {
    return 'Partie $part · $category';
  }

  @override
  String get wordsTitle => 'Cartes de mots';

  @override
  String get wordsDescription =>
      'Apprends le vocabulaire professionnel essentiel du TOEIC.';

  @override
  String wordsProgress(int known, int total) {
    return '$known / $total mots connus';
  }

  @override
  String get wordsTapToFlip => 'Touche la carte pour voir le sens';

  @override
  String get wordsAgain => 'À revoir';

  @override
  String get wordsKnown => 'Je le sais';

  @override
  String get wordsExample => 'Exemple';

  @override
  String get wordsFrench => 'En français';

  @override
  String get wordsDone => 'Paquet terminé ! Tu connais tous les mots.';

  @override
  String get wordsRestart => 'Recommencer';

  @override
  String get wordsEmpty => 'Aucune carte de mots disponible.';

  @override
  String get wordsDirectionRandom => 'Aléatoire';

  @override
  String get wordsGuessEnglish => 'Trouve le mot anglais, puis touche la carte';

  @override
  String get achievementsTitle => 'Succès';

  @override
  String get achievementUnlocked => 'Nouveau succès !';

  @override
  String achievementsCount(int unlocked, int total) {
    return '$unlocked / $total débloqués';
  }

  @override
  String get achievement_streak3_title => 'Étincelle';

  @override
  String get achievement_streak3_text =>
      'Atteins ton objectif 3 jours de suite.';

  @override
  String get achievement_streak7_title => 'En feu';

  @override
  String get achievement_streak7_text =>
      'Atteins ton objectif 7 jours de suite.';

  @override
  String get achievement_streak30_title => 'Inarrêtable';

  @override
  String get achievement_streak30_text =>
      'Atteins ton objectif 30 jours de suite.';

  @override
  String get achievement_answered100_title => 'Les cent premières';

  @override
  String get achievement_answered100_text => 'Réponds à 100 questions.';

  @override
  String get achievement_answered500_title => 'Cinq cents';

  @override
  String get achievement_answered500_text => 'Réponds à 500 questions.';

  @override
  String get achievement_answered1000_title => 'Club des mille';

  @override
  String get achievement_answered1000_text => 'Réponds à 1 000 questions.';

  @override
  String get achievement_firstExam_title => 'Jour d\'examen';

  @override
  String get achievement_firstExam_text => 'Termine un examen blanc.';

  @override
  String get achievement_words25_title => 'Collectionneur de mots';

  @override
  String get achievement_words25_text => 'Connais 25 cartes de mots.';

  @override
  String get trendTitle => 'Progression';

  @override
  String get trendHint =>
      'Score Reading estimé, un point par jour d\'entraînement.';

  @override
  String get accentLabel => 'Couleur d\'accent';

  @override
  String get accentYellow => 'Jaune';

  @override
  String get accentBordeaux => 'Bordeaux';

  @override
  String get accentPink => 'Rose';

  @override
  String get accentViolet => 'Violet';

  @override
  String get accentBlue => 'Bleu';

  @override
  String get accentGreen => 'Vert';

  @override
  String get soundsLabel => 'Sons';

  @override
  String get soundsHint =>
      'Un petit tick pour une bonne réponse, un son doux pour une erreur.';

  @override
  String get reminderLabel => 'Rappel de série';

  @override
  String get reminderHint =>
      'Une notification quotidienne pour garder ta série. Ignorée les jours où ton objectif est déjà atteint.';

  @override
  String get reminderTime => 'Heure du rappel';

  @override
  String get reminderTitle => 'Toecly';

  @override
  String get reminderBody => 'C\'est l\'heure de quelques questions de TOEIC !';

  @override
  String reminderBodyStreak(int days) {
    String _temp0 = intl.Intl.pluralLogic(
      days,
      locale: localeName,
      other:
          'Garde ta série de $days jours : réponds à quelques questions aujourd\'hui.',
      one: 'Garde ta série d\'1 jour : réponds à quelques questions aujourd\'hui.',
    );
    return '$_temp0';
  }

  @override
  String get reminderDenied =>
      'Les notifications sont bloquées. Autorise-les pour Toecly dans les réglages du système.';
}
