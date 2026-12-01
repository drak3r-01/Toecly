// ignore: unused_import
import 'package:intl/intl.dart' as intl;

import 'app_localizations.dart';

// ignore_for_file: type=lint

/// The translations for English (`en`).
class AppLocalizationsEn extends AppLocalizations {
  AppLocalizationsEn([String locale = 'en']) : super(locale);

  @override
  String get appTitle => 'Toecly';

  @override
  String get navHome => 'Home';

  @override
  String get navPractice => 'Practice';

  @override
  String get navMockExam => 'Mock exam';

  @override
  String get navReview => 'Review';

  @override
  String get navSettings => 'Settings';

  @override
  String get comingSoon => 'Coming soon';

  @override
  String get practiceDescription =>
      'Choose your parts and the number of questions.';

  @override
  String mockExamDescription(int questions, int minutes) {
    return 'Full Reading simulation: $questions questions in $minutes minutes, with the correction at the end.';
  }

  @override
  String get reviewDescription => 'Replay the questions you missed.';

  @override
  String get settingsTitle => 'Settings';

  @override
  String get themeLabel => 'Theme';

  @override
  String get themeAuto => 'Auto';

  @override
  String get themeLight => 'Light';

  @override
  String get themeDark => 'Dark';

  @override
  String get languageLabel => 'Language';

  @override
  String get languageAuto => 'System';

  @override
  String get languageEnglish => 'English';

  @override
  String get languageFrench => 'Français';

  @override
  String get estimatedScoreTitle => 'Estimated Reading score';

  @override
  String estimatedScoreRange(int min, int max) {
    return '$min–$max / 495';
  }

  @override
  String get estimatedScoreEmpty => '— / 495';

  @override
  String get estimatedScoreDisclaimer =>
      'Approximation by tiers, based on your success rate. Listening is not estimated: the total assumes the same level as in Reading (× 2).';

  @override
  String get resumePractice => 'Resume practice';

  @override
  String partLabel(int number, String name) {
    return 'Part $number · $name';
  }

  @override
  String get part5Name => 'Incomplete sentences';

  @override
  String get part6Name => 'Text completion';

  @override
  String get part7Name => 'Reading comprehension';

  @override
  String successRatePercent(int percent) {
    return '$percent%';
  }

  @override
  String documentTab(int number) {
    return 'Document $number';
  }

  @override
  String get docEmail => 'Email';

  @override
  String get docLetter => 'Letter';

  @override
  String get docMemo => 'Memo';

  @override
  String get docNotice => 'Notice';

  @override
  String get docAdvertisement => 'Advertisement';

  @override
  String get docArticle => 'Article';

  @override
  String get docTextMessage => 'Text message';

  @override
  String get docOnlineChat => 'Online chat';

  @override
  String get docForm => 'Form';

  @override
  String get docInvoice => 'Invoice';

  @override
  String get docSchedule => 'Schedule';

  @override
  String get docJobAd => 'Job ad';

  @override
  String get docWebPage => 'Web page';

  @override
  String get docReview => 'Review';

  @override
  String get categoryGrammar => 'Grammar';

  @override
  String get categoryVocabulary => 'Vocabulary';

  @override
  String get categoryConnector => 'Connectors';

  @override
  String get categorySentenceInsertion => 'Sentence insertion';

  @override
  String get categoryMainIdea => 'Main idea';

  @override
  String get categoryDetail => 'Detail';

  @override
  String get categoryInference => 'Inference';

  @override
  String get categoryPurpose => 'Purpose';

  @override
  String get categoryNotTrue => 'NOT true';

  @override
  String get categoryVocabularyInContext => 'Vocabulary in context';

  @override
  String quizQuestionCounter(int current, int total) {
    return 'Question $current / $total';
  }

  @override
  String get quizNext => 'Next';

  @override
  String get quizFinish => 'Finish';

  @override
  String get quizClose => 'Close';

  @override
  String get quizCorrect => 'Correct!';

  @override
  String get quizIncorrect => 'Incorrect';

  @override
  String get quizExplanation => 'Explanation';

  @override
  String quizBlankLabel(int number) {
    return 'Blank $number';
  }

  @override
  String get quizSummaryTitle => 'Session complete';

  @override
  String quizSummaryScore(int correct, int total) {
    return '$correct / $total correct';
  }

  @override
  String get quizBackToPractice => 'Back to practice';

  @override
  String get quizEmpty => 'No questions available for this selection.';

  @override
  String get quizLoadError => 'The questions could not be loaded.';

  @override
  String get practicePartsLabel => 'Parts';

  @override
  String get practiceCountLabel => 'Number of questions';

  @override
  String get practiceStart => 'Start';

  @override
  String get examStart => 'Start the exam';

  @override
  String get examSubmit => 'Submit';

  @override
  String get examPrevious => 'Previous';

  @override
  String get examKeepWorking => 'Keep working';

  @override
  String get examSubmitTitle => 'Submit the exam?';

  @override
  String examUnanswered(int count) {
    return 'Unanswered questions: $count';
  }

  @override
  String get examFlag => 'Mark for review';

  @override
  String get examUnflag => 'Remove the mark';

  @override
  String examFlagged(int count) {
    return 'Marked for review: $count';
  }

  @override
  String get examResumeTitle => 'Exam in progress';

  @override
  String get examResumeBody =>
      'You left an exam before submitting it. The clock kept running.';

  @override
  String get examResume => 'Resume';

  @override
  String get examDiscard => 'Discard';

  @override
  String get examQuitTitle => 'Quit the exam?';

  @override
  String get examQuitMessage => 'Your progress will be lost.';

  @override
  String get examQuit => 'Quit';

  @override
  String get examResultTitle => 'Mock exam result';

  @override
  String get examTimeUp => 'Time is up: your exam was submitted.';

  @override
  String examTimeUsed(int minutes) {
    return 'Time used: $minutes min';
  }

  @override
  String get examByPart => 'By part';

  @override
  String get examFilterAll => 'All';

  @override
  String get examFilterMistakes => 'Mistakes';

  @override
  String get examNotAnswered => 'Not answered';

  @override
  String get examBackToExam => 'Done';

  @override
  String get reviewNothing => 'No missed question to review. Well done!';

  @override
  String reviewMissedCount(int count) {
    return 'Questions to review: $count';
  }

  @override
  String get practiceCustom => 'Custom';

  @override
  String practiceCustomLabel(int max) {
    return 'Number (1–$max)';
  }

  @override
  String get quizBackToReview => 'Back to review';

  @override
  String dashboardAnswered(int count) {
    return 'Questions answered: $count';
  }

  @override
  String dashboardSessions(int count) {
    return 'Sessions: $count';
  }

  @override
  String get resetProgressLabel => 'Progress';

  @override
  String get resetProgressHint =>
      'Erase statistics, history and missed questions. Theme and language are kept.';

  @override
  String get resetProgressButton => 'Reset progress';

  @override
  String get resetProgressTitle => 'Reset all progress?';

  @override
  String get resetProgressMessage => 'This cannot be undone.';

  @override
  String get resetProgressCancel => 'Cancel';

  @override
  String get resetProgressConfirm => 'Reset';

  @override
  String get estimatedTotalTitle => 'Estimated total (Reading × 2)';

  @override
  String estimatedTotalRange(int min, int max) {
    return '$min–$max / 990';
  }

  @override
  String get estimatedTotalEmpty => '— / 990';

  @override
  String get partDescription5 => 'Grammar and vocabulary in a single sentence.';

  @override
  String get partDescription6 => 'Fill the blanks of a short text.';

  @override
  String get partDescription7 => 'Read emails, ads and articles, then answer.';

  @override
  String questionsAvailable(int count) {
    String _temp0 = intl.Intl.pluralLogic(
      count,
      locale: localeName,
      other: '$count questions available',
      one: '1 question available',
    );
    return '$_temp0';
  }

  @override
  String practiceSelectionAvailable(int count) {
    String _temp0 = intl.Intl.pluralLogic(
      count,
      locale: localeName,
      other: '$count questions in your selection',
      one: '1 question in your selection',
    );
    return '$_temp0';
  }

  @override
  String get questionBankTitle => 'Question bank';

  @override
  String get questionBankHint =>
      'Loaded on this device, counted when the app starts.';

  @override
  String get greetingMorning => 'Good morning';

  @override
  String get greetingAfternoon => 'Good afternoon';

  @override
  String get greetingEvening => 'Good evening';

  @override
  String get summaryGreat => 'Outstanding. That is a real C1 performance.';

  @override
  String get summaryGood => 'Solid work. Keep that rhythm going.';

  @override
  String get summaryOk => 'Getting there. Replay your misses to lock them in.';

  @override
  String get summaryKeep =>
      'Every mistake is a lesson. Review them and try again.';

  @override
  String get hapticsLabel => 'Vibrations';

  @override
  String get hapticsHint => 'A light vibration when you answer a question.';

  @override
  String get textSizeLabel => 'Text size';

  @override
  String get textSizeSmall => 'Small';

  @override
  String get textSizeNormal => 'Normal';

  @override
  String get textSizeLarge => 'Large';

  @override
  String get textSizeHuge => 'Huge';

  @override
  String get dailyGoalLabel => 'Daily goal (questions per day)';

  @override
  String get dailyGoalTitle => 'Today\'s goal';

  @override
  String dailyGoalProgress(int done, int goal) {
    return '$done / $goal questions';
  }

  @override
  String get dailyGoalReached => 'Goal reached, well done!';

  @override
  String dailyStreak(int days) {
    String _temp0 = intl.Intl.pluralLogic(
      days,
      locale: localeName,
      other: '$days-day streak',
      one: '1-day streak',
      zero: 'Reach your goal to start a streak',
    );
    return '$_temp0';
  }

  @override
  String get quizLeaveTitle => 'Leave this session?';

  @override
  String get quizLeaveMessage =>
      'Your answers are already saved. You can pick up where you stopped from the home screen.';

  @override
  String get quizLeaveStay => 'Keep going';

  @override
  String get quizLeaveSave => 'Leave, resume later';

  @override
  String get quizLeaveDiscard => 'Quit for good';

  @override
  String dashboardResumeSession(int done, int total) {
    return 'Resume your session ($done / $total)';
  }

  @override
  String get weakSpotsTitle => 'Weak spots';

  @override
  String get weakSpotsHint =>
      'Your lowest success rates (5 answers or more). Tap one to train on it.';

  @override
  String weakSpotName(int part, String category) {
    return 'Part $part · $category';
  }

  @override
  String get wordsTitle => 'Word cards';

  @override
  String get wordsDescription => 'Learn essential TOEIC business vocabulary.';

  @override
  String wordsProgress(int known, int total) {
    return '$known / $total words known';
  }

  @override
  String get wordsTapToFlip => 'Tap the card to see the meaning';

  @override
  String get wordsAgain => 'Again';

  @override
  String get wordsKnown => 'I know it';

  @override
  String get wordsExample => 'Example';

  @override
  String get wordsFrench => 'In French';

  @override
  String get wordsDone => 'Deck complete! You know every word.';

  @override
  String get wordsRestart => 'Start over';

  @override
  String get wordsEmpty => 'No word cards available.';

  @override
  String get wordsDirectionRandom => 'Mixed';

  @override
  String get wordsGuessEnglish => 'Find the English word, then tap the card';

  @override
  String get achievementsTitle => 'Achievements';

  @override
  String get achievementUnlocked => 'New achievement!';

  @override
  String achievementsCount(int unlocked, int total) {
    return '$unlocked / $total unlocked';
  }

  @override
  String get achievement_streak3_title => 'Spark';

  @override
  String get achievement_streak3_text =>
      'Reach your daily goal 3 days in a row.';

  @override
  String get achievement_streak7_title => 'On fire';

  @override
  String get achievement_streak7_text =>
      'Reach your daily goal 7 days in a row.';

  @override
  String get achievement_streak30_title => 'Unstoppable';

  @override
  String get achievement_streak30_text =>
      'Reach your daily goal 30 days in a row.';

  @override
  String get achievement_answered100_title => 'First hundred';

  @override
  String get achievement_answered100_text => 'Answer 100 questions.';

  @override
  String get achievement_answered500_title => 'Five hundred';

  @override
  String get achievement_answered500_text => 'Answer 500 questions.';

  @override
  String get achievement_answered1000_title => 'Thousand club';

  @override
  String get achievement_answered1000_text => 'Answer 1,000 questions.';

  @override
  String get achievement_firstExam_title => 'Exam day';

  @override
  String get achievement_firstExam_text => 'Finish a mock exam.';

  @override
  String get achievement_words25_title => 'Word collector';

  @override
  String get achievement_words25_text => 'Know 25 word cards.';

  @override
  String get trendTitle => 'Progress';

  @override
  String get trendHint =>
      'Estimated Reading score, one point per day of practice.';

  @override
  String get accentLabel => 'Accent color';

  @override
  String get accentYellow => 'Yellow';

  @override
  String get accentBordeaux => 'Bordeaux';

  @override
  String get accentPink => 'Pink';

  @override
  String get accentViolet => 'Violet';

  @override
  String get accentBlue => 'Blue';

  @override
  String get accentGreen => 'Green';

  @override
  String get soundsLabel => 'Sounds';

  @override
  String get soundsHint =>
      'A short tick for a right answer and a soft thud for a wrong one.';

  @override
  String get reminderLabel => 'Streak reminder';

  @override
  String get reminderHint =>
      'A daily notification to keep your streak alive. Skipped on days when your goal is already reached.';

  @override
  String get reminderTime => 'Reminder time';

  @override
  String get reminderTitle => 'Toecly';

  @override
  String get reminderBody => 'Time for a few TOEIC questions!';

  @override
  String reminderBodyStreak(int days) {
    String _temp0 = intl.Intl.pluralLogic(
      days,
      locale: localeName,
      other: 'Keep your $days-day streak alive: answer a few questions today.',
      one: 'Keep your 1-day streak alive: answer a few questions today.',
    );
    return '$_temp0';
  }

  @override
  String get reminderDenied =>
      'Notifications are blocked. Allow them for Toecly in the system settings.';
}
