import '../core/toeic_part.dart';
import '../data/achievements/achievement.dart';
import '../data/exercises/models.dart';
import 'app_localizations.dart';

/// Localized display names for the domain enums.
extension PartLabel on AppLocalizations {
  String partName(ToeicPart part) => switch (part) {
    ToeicPart.part5 => part5Name,
    ToeicPart.part6 => part6Name,
    ToeicPart.part7 => part7Name,
    _ => 'Part ${part.number}',
  };

  String partDescription(ToeicPart part) => switch (part) {
    ToeicPart.part5 => partDescription5,
    ToeicPart.part6 => partDescription6,
    _ => partDescription7,
  };

  String partTitle(ToeicPart part) => partLabel(part.number, partName(part));

  String documentTypeName(DocumentType type) => switch (type) {
    DocumentType.email => docEmail,
    DocumentType.letter => docLetter,
    DocumentType.memo => docMemo,
    DocumentType.notice => docNotice,
    DocumentType.advertisement => docAdvertisement,
    DocumentType.article => docArticle,
    DocumentType.textMessage => docTextMessage,
    DocumentType.onlineChat => docOnlineChat,
    DocumentType.form => docForm,
    DocumentType.invoice => docInvoice,
    DocumentType.schedule => docSchedule,
    DocumentType.jobAd => docJobAd,
    DocumentType.webPage => docWebPage,
    DocumentType.review => docReview,
  };

  String categoryName(QuestionCategory category) => switch (category) {
    QuestionCategory.grammar => categoryGrammar,
    QuestionCategory.vocabulary => categoryVocabulary,
    QuestionCategory.connector => categoryConnector,
    QuestionCategory.sentenceInsertion => categorySentenceInsertion,
    QuestionCategory.mainIdea => categoryMainIdea,
    QuestionCategory.detail => categoryDetail,
    QuestionCategory.inference => categoryInference,
    QuestionCategory.purpose => categoryPurpose,
    QuestionCategory.notTrue => categoryNotTrue,
    QuestionCategory.vocabularyInContext => categoryVocabularyInContext,
  };
}

extension AchievementLabel on AppLocalizations {
  String achievementTitle(Achievement a) => switch (a) {
    Achievement.streak3 => achievement_streak3_title,
    Achievement.streak7 => achievement_streak7_title,
    Achievement.streak30 => achievement_streak30_title,
    Achievement.answered100 => achievement_answered100_title,
    Achievement.answered500 => achievement_answered500_title,
    Achievement.answered1000 => achievement_answered1000_title,
    Achievement.firstExam => achievement_firstExam_title,
    Achievement.words25 => achievement_words25_title,
  };

  String achievementText(Achievement a) => switch (a) {
    Achievement.streak3 => achievement_streak3_text,
    Achievement.streak7 => achievement_streak7_text,
    Achievement.streak30 => achievement_streak30_text,
    Achievement.answered100 => achievement_answered100_text,
    Achievement.answered500 => achievement_answered500_text,
    Achievement.answered1000 => achievement_answered1000_text,
    Achievement.firstExam => achievement_firstExam_text,
    Achievement.words25 => achievement_words25_text,
  };
}
