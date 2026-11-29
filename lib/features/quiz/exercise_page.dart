import 'package:material_ui/material_ui.dart';

import '../../core/layout/desktop.dart';

import '../../core/toeic_part.dart';
import '../../data/exercises/models.dart';
import '../../l10n/app_localizations.dart';
import '../exercise/document_view.dart';
import 'question_card.dart';

/// One exercise on screen: the question alone (Part 5), or the document(s) with
/// the current question beside them (wide) or above them (narrow).
class ExercisePage extends StatelessWidget {
  const ExercisePage({
    super.key,
    required this.exercise,
    required this.questionIndex,
    required this.answers,
    required this.revealed,
    required this.onSelect,
    this.showCorrectAnswers = true,
  });

  final Exercise exercise;
  final int questionIndex;

  /// Choice already picked per question id.
  final Map<String, int> answers;
  final bool revealed;
  final ValueChanged<int> onSelect;

  /// Part 6: answered blanks show the right answer in green. False while an exam runs,
  /// where they show the user's own pick, uncoloured.
  final bool showCorrectAnswers;

  /// Width from which documents and question are shown side by side.
  static const double wideMinWidth = 1000;

  Question get _question => exercise.questions[questionIndex];

  @override
  Widget build(BuildContext context) {
    final questionPane = AnimatedSwitcher(
      duration: const Duration(milliseconds: 360),
      // Old question fades out in the first half, new one in the second: never both at once.
      switchOutCurve: const Interval(0.5, 1),
      switchInCurve: const Interval(0.5, 1, curve: Curves.easeOutCubic),
      transitionBuilder: (child, animation) => FadeTransition(
        opacity: animation,
        child: SlideTransition(
          position: Tween(begin: const Offset(0.05, 0), end: Offset.zero).animate(animation),
          child: child,
        ),
      ),
      child: SingleChildScrollView(
        key: ValueKey('${exercise.id}/$questionIndex'),
        padding: const EdgeInsets.all(16),
        child: Center(
          child: ConstrainedBox(
            constraints: BoxConstraints(maxWidth: contentWidth(context, 720)),
            child: QuestionCard(
              question: _question,
              prompt: _prompt(context),
              selectedIndex: answers[_question.id],
              revealed: revealed,
              onSelect: onSelect,
            ),
          ),
        ),
      ),
    );

    if (exercise.documents.isEmpty) return questionPane;

    final documents = Padding(
      padding: const EdgeInsets.all(12),
      child: DocumentsPane(
        key: ValueKey(exercise.id),
        documents: exercise.documents,
        spanBuilder: exercise.part == ToeicPart.part6
            ? (base) => _blankedText(context, base)
            : null,
      ),
    );

    return LayoutBuilder(
      builder: (context, constraints) {
        if (constraints.maxWidth >= wideMinWidth) {
          return Row(
            children: [
              Expanded(flex: 3, child: documents),
              const VerticalDivider(width: 1),
              Expanded(flex: 2, child: questionPane),
            ],
          );
        }
        return Column(
          children: [
            Expanded(flex: 5, child: documents),
            const Divider(height: 1),
            Expanded(flex: 6, child: questionPane),
          ],
        );
      },
    );
  }

  Widget _prompt(BuildContext context) => switch (exercise.part) {
    ToeicPart.part6 => Text(AppLocalizations.of(context).quizBlankLabel(questionIndex + 1)),
    _ => Text(_question.prompt),
  };

  /// Part 6 text with `[n]` replaced by the blank to fill: the current one is
  /// highlighted, answered ones show the right choice.
  TextSpan _blankedText(BuildContext context, TextStyle? base) {
    final scheme = Theme.of(context).colorScheme;
    final colors = FeedbackColors.of(context);
    final text = exercise.documents.single.text;
    final spans = <InlineSpan>[];
    var cursor = 0;
    for (final match in RegExp(r'\[(\d)\]').allMatches(text)) {
      spans.add(TextSpan(text: text.substring(cursor, match.start)));
      cursor = match.end;
      final blank = int.parse(match.group(1)!) - 1;
      if (blank >= exercise.questions.length) {
        spans.add(TextSpan(text: match.group(0)));
        continue;
      }
      final question = exercise.questions[blank];
      final isCurrent = blank == questionIndex;
      final picked = answers[question.id];
      final answered = picked != null && (!isCurrent || revealed);
      final shown = showCorrectAnswers ? question.answerIndex : picked;
      spans.add(
        TextSpan(
          text: answered ? ' ${question.choices[shown!]} ' : ' (${blank + 1}) ______ ',
          style: TextStyle(
            fontWeight: FontWeight.bold,
            color: answered
                ? (showCorrectAnswers ? colors.correct : null)
                : (isCurrent ? scheme.primary : null),
            backgroundColor: isCurrent ? scheme.primaryContainer : null,
          ),
        ),
      );
    }
    spans.add(TextSpan(text: text.substring(cursor)));
    return TextSpan(style: base, children: spans);
  }
}
