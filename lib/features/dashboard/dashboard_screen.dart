import 'package:clock/clock.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:go_router/go_router.dart';
import 'package:material_ui/material_ui.dart';

import '../../core/layout/desktop.dart';

import '../../app/navigation/app_destination.dart';
import '../../app/providers.dart';
import '../../core/scoring/toeic_score_estimator.dart';
import '../../core/toeic_part.dart';
import '../../app/theme/app_accent.dart';
import '../../app/theme/brand_colors.dart';
import '../../core/widgets/highlight.dart';
import '../../core/widgets/ink_stamp.dart';
import '../../core/widgets/animated_progress_bar.dart';
import '../../core/widgets/brand_hero_card.dart';
import '../../core/widgets/confetti_burst.dart';
import '../../core/widgets/count_up.dart';
import '../../core/widgets/fade_slide_in.dart';
import '../../core/widgets/score_gauge.dart';
import '../../core/widgets/trend_chart.dart';
import '../../data/storage/session_record.dart';
import '../../data/achievements/achievement.dart';
import '../../data/exercises/models.dart';
import '../achievements/achievements_screen.dart';
import '../../data/quiz/quiz_request.dart';
import '../../data/storage/part_stats_repository.dart';
import '../../l10n/app_localizations.dart';
import '../../l10n/l10n_labels.dart';

/// Home: estimated Reading score, success rate per part and per question
/// category, and a button to resume the last practice.
class DashboardScreen extends ConsumerWidget {
  const DashboardScreen({super.key});

  @override
  Widget build(BuildContext context, WidgetRef ref) {
    ref.watch(dataRevisionProvider); // re-read the statistics after each session
    final stats = ref.watch(partStatsProvider);
    final sessions = ref.watch(sessionHistoryListProvider).length;
    final last = ref.watch(lastPracticeProvider).load();
    final unfinished = ref.watch(quizProgressProvider).load();
    final l10n = AppLocalizations.of(context);
    final theme = Theme.of(context);
    final readingParts = ToeicPart.readingParts;

    final totals = [for (final part in readingParts) stats.forPart(part)];
    final answered = totals.fold(0, (sum, c) => sum + c.answered);
    final correct = totals.fold(0, (sum, c) => sum + c.correct);
    final range = answered == 0
        ? null
        : ToeicScoreEstimator.estimateReadingRange(correct / answered);

    return Center(
      child: ConstrainedBox(
        constraints: BoxConstraints(maxWidth: contentWidth(context, 720)),
        child: ListView(
          padding: const EdgeInsets.all(24),
          children: [
            const _AchievementCelebrator(),
            FadeSlideIn(
              child: Text(switch (clock.now().hour) {
                < 5 || >= 18 => l10n.greetingEvening,
                < 12 => l10n.greetingMorning,
                _ => l10n.greetingAfternoon,
              }, style: theme.textTheme.titleMedium?.copyWith(color: theme.colorScheme.primary)),
            ),
            FadeSlideIn(
              delay: const Duration(milliseconds: 40),
              child: Align(
                alignment: AlignmentDirectional.centerStart,
                child: Highlight(
                  child: Text(l10n.estimatedScoreTitle, style: theme.textTheme.headlineMedium),
                ),
              ),
            ),
            const SizedBox(height: 16),
            FadeSlideIn(
              delay: const Duration(milliseconds: 80),
              child: _ScoreHero(range: range, answered: answered, sessions: sessions),
            ),
            const SizedBox(height: 16),
            FadeSlideIn(delay: const Duration(milliseconds: 120), child: const _DailyGoalCard()),
            const SizedBox(height: 16),
            FadeSlideIn(
              delay: const Duration(milliseconds: 160),
              child: unfinished == null
                  ? FilledButton.icon(
                      onPressed: () => last == null
                          ? context.go(AppDestination.practice.path)
                          : context.push(last.location),
                      icon: const Icon(Icons.play_arrow),
                      label: Text(l10n.resumePractice),
                    )
                  : FilledButton.icon(
                      onPressed: () => context.push('${unfinished.location}&resume=1'),
                      icon: const Icon(Icons.play_circle_outline),
                      label: Text(
                        l10n.dashboardResumeSession(
                          unfinished.answeredCount,
                          unfinished.totalQuestions,
                        ),
                      ),
                    ),
            ),
            const SizedBox(height: 16),
            FadeSlideIn(
              delay: const Duration(milliseconds: 200),
              child: _WeakSpotsCard(stats: stats),
            ),
            FadeSlideIn(delay: const Duration(milliseconds: 180), child: const _TrendCard()),
            const _AchievementsEntry(),
            for (final (i, part) in readingParts.indexed)
              Padding(
                padding: const EdgeInsets.only(bottom: 12),
                child: FadeSlideIn(
                  delay: Duration(milliseconds: 240 + 80 * i),
                  child: _PartCard(
                    part: part,
                    stats: stats,
                    accent: BrandColors.partAccents[i % 3],
                  ),
                ),
              ),
          ],
        ),
      ),
    );
  }
}

/// Success rate of a part, then the rate of each category already answered.
class _PartCard extends StatelessWidget {
  const _PartCard({required this.part, required this.stats, required this.accent});

  final Color accent;

  final ToeicPart part;
  final PartStatsRepository stats;

  @override
  Widget build(BuildContext context) {
    final l10n = AppLocalizations.of(context);
    final theme = Theme.of(context);
    final total = stats.forPart(part);
    final categories = [
      for (final category in QuestionCategory.allowedByPart[part] ?? const <QuestionCategory>{})
        if (stats.forCategory(part, category).answered > 0) category,
    ];

    final partNumber = part.name.replaceAll(RegExp(r'\D'), '');
    return Card(
      child: Padding(
        padding: const EdgeInsets.all(18),
        child: Row(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            ScoreGauge(
              value: total.rate,
              size: 64,
              stroke: 8,
              colors: [accent.withValues(alpha: 0.55), accent],
              child: Text(partNumber, style: theme.textTheme.titleLarge),
            ),
            const SizedBox(width: 16),
            Expanded(
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  _RateRow(
                    label: l10n.partTitle(part),
                    count: total,
                    style: theme.textTheme.titleMedium,
                    height: 12,
                    color: accent,
                  ),
                  if (categories.isNotEmpty) const SizedBox(height: 8),
                  for (final category in categories)
                    Padding(
                      padding: const EdgeInsets.only(top: 6),
                      child: _RateRow(
                        label: l10n.categoryName(category),
                        count: stats.forCategory(part, category),
                        style: theme.textTheme.bodyMedium,
                        height: 6,
                        color: accent,
                      ),
                    ),
                ],
              ),
            ),
          ],
        ),
      ),
    );
  }
}

class _RateRow extends StatelessWidget {
  const _RateRow({
    required this.label,
    required this.count,
    required this.style,
    required this.height,
    required this.color,
  });

  final Color color;

  final String label;
  final AnswerCount count;
  final TextStyle? style;
  final double height;

  @override
  Widget build(BuildContext context) {
    final percent = (count.rate * 100).round();
    return Column(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        Row(
          children: [
            Expanded(child: Text(label, style: style)),
            Text(AppLocalizations.of(context).successRatePercent(percent), style: style),
          ],
        ),
        const SizedBox(height: 4),
        AnimatedProgressBar(value: count.rate, height: height, color: color),
      ],
    );
  }
}

/// Gradient hero card: estimated score range with an animated gauge.
class _ScoreHero extends StatelessWidget {
  const _ScoreHero({required this.range, required this.answered, required this.sessions});

  final ScoreRange? range;
  final int answered;
  final int sessions;

  @override
  Widget build(BuildContext context) {
    final l10n = AppLocalizations.of(context);
    final theme = Theme.of(context);
    final middle = range == null ? 0.0 : (range!.min + range!.max) / 2 / 495;

    final texts = Column(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        AnimatedSwitcher(
          duration: const Duration(milliseconds: 400),
          child: range == null
              ? Text(
                  l10n.estimatedScoreEmpty,
                  key: const ValueKey('empty'),
                  style: theme.textTheme.displaySmall,
                )
              : CountUp(
                  key: ValueKey(range),
                  builder: (t) =>
                      l10n.estimatedScoreRange((range!.min * t).round(), (range!.max * t).round()),
                  style: theme.textTheme.displaySmall,
                ),
        ),
        const SizedBox(height: 8),
        Text(l10n.estimatedTotalTitle, style: theme.textTheme.labelLarge),
        Text(
          range == null
              ? l10n.estimatedTotalEmpty
              : l10n.estimatedTotalRange(range!.doubled.min, range!.doubled.max),
          style: theme.textTheme.headlineSmall,
        ),
        const SizedBox(height: 4),
        Text(l10n.estimatedScoreDisclaimer, style: theme.textTheme.bodySmall),
        const SizedBox(height: 16),
        Wrap(
          spacing: 8,
          runSpacing: 8,
          children: [
            _HeroChip(icon: Icons.check_circle_outline, label: l10n.dashboardAnswered(answered)),
            _HeroChip(icon: Icons.history, label: l10n.dashboardSessions(sessions)),
          ],
        ),
      ],
    );

    return BrandHeroCard(
      child: LayoutBuilder(
        builder: (context, constraints) {
          final gauge = ScoreGauge(value: middle, size: 120, stroke: 16);
          if (constraints.maxWidth < 440) {
            return Column(
              children: [
                Center(child: gauge),
                const SizedBox(height: 16),
                texts,
              ],
            );
          }
          return Row(
            children: [
              Expanded(child: texts),
              const SizedBox(width: 24),
              gauge,
            ],
          );
        },
      ),
    );
  }
}

class _HeroChip extends StatelessWidget {
  const _HeroChip({required this.icon, required this.label});

  final IconData icon;
  final String label;

  @override
  Widget build(BuildContext context) {
    return DecoratedBox(
      decoration: BoxDecoration(
        color: AccentColors.of(context).strong.withValues(alpha: 0.18),
        borderRadius: BorderRadius.circular(100),
      ),
      child: Padding(
        padding: const EdgeInsets.symmetric(horizontal: 12, vertical: 8),
        child: Row(
          mainAxisSize: MainAxisSize.min,
          children: [
            Icon(icon, size: 18, color: Theme.of(context).colorScheme.primary),
            const SizedBox(width: 6),
            Flexible(
              child: Text(label, style: const TextStyle(fontWeight: FontWeight.w600)),
            ),
          ],
        ),
      ),
    );
  }
}

/// Progress of the day towards the daily goal, and the current streak.
class _DailyGoalCard extends ConsumerWidget {
  const _DailyGoalCard();

  @override
  Widget build(BuildContext context, WidgetRef ref) {
    ref.watch(dataRevisionProvider);
    final daily = ref.watch(dailyProgressProvider);
    final l10n = AppLocalizations.of(context);
    final theme = Theme.of(context);
    final now = clock.now();
    final goal = daily.goal;
    final done = daily.answeredOn(now);
    final streak = daily.streak(now);
    final reached = done >= goal;

    return Card(
      child: Padding(
        padding: const EdgeInsets.all(18),
        child: Row(
          children: [
            ScoreGauge(
              value: done / goal,
              size: 64,
              stroke: 8,
              child: Icon(
                reached ? Icons.check_rounded : Icons.flag_rounded,
                color: theme.colorScheme.primary,
              ),
            ),
            const SizedBox(width: 16),
            Expanded(
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  Text(l10n.dailyGoalTitle, style: theme.textTheme.titleMedium),
                  Text(
                    reached ? l10n.dailyGoalReached : l10n.dailyGoalProgress(done, goal),
                    style: theme.textTheme.bodyMedium,
                  ),
                  const SizedBox(height: 8),
                  Row(
                    children: [
                      Icon(
                        Icons.local_fire_department_rounded,
                        size: 20,
                        color: streak > 0 ? BrandColors.coral : theme.disabledColor,
                      ),
                      const SizedBox(width: 6),
                      Flexible(
                        child: Text(
                          l10n.dailyStreak(streak),
                          style: theme.textTheme.bodyMedium?.copyWith(fontWeight: FontWeight.w700),
                        ),
                      ),
                    ],
                  ),
                ],
              ),
            ),
          ],
        ),
      ),
    );
  }
}

/// The three (part, category) pairs with the lowest success rate, 5 answers minimum.
/// Tapping one starts a practice session on that category.
class _WeakSpotsCard extends StatelessWidget {
  const _WeakSpotsCard({required this.stats});

  final PartStatsRepository stats;

  static const _minAnswers = 5;

  @override
  Widget build(BuildContext context) {
    final spots = [
      for (final part in ToeicPart.readingParts)
        for (final category in QuestionCategory.allowedByPart[part] ?? const <QuestionCategory>{})
          if (stats.forCategory(part, category).answered >= _minAnswers)
            (part: part, category: category, count: stats.forCategory(part, category)),
    ]..sort((a, b) => a.count.rate.compareTo(b.count.rate));
    if (spots.isEmpty) return const SizedBox.shrink();

    final l10n = AppLocalizations.of(context);
    final theme = Theme.of(context);
    return Padding(
      padding: const EdgeInsets.only(bottom: 12),
      child: Card(
        child: Padding(
          padding: const EdgeInsets.all(18),
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              Text(l10n.weakSpotsTitle, style: theme.textTheme.titleMedium),
              Text(l10n.weakSpotsHint, style: theme.textTheme.bodySmall),
              for (final spot in spots.take(3))
                InkWell(
                  borderRadius: BorderRadius.circular(12),
                  onTap: () => context.push(
                    QuizRequest(
                      parts: [spot.part],
                      questionCount: QuizRequest.defaultQuestionCount,
                      category: spot.category,
                    ).location,
                  ),
                  child: Padding(
                    padding: const EdgeInsets.only(top: 12),
                    child: Row(
                      children: [
                        Expanded(
                          child: _RateRow(
                            label: l10n.weakSpotName(
                              spot.part.number,
                              l10n.categoryName(spot.category),
                            ),
                            count: spot.count,
                            style: theme.textTheme.bodyMedium,
                            height: 8,
                            color: BrandColors.coral,
                          ),
                        ),
                        const SizedBox(width: 8),
                        Icon(Icons.chevron_right, color: theme.colorScheme.primary),
                      ],
                    ),
                  ),
                ),
            ],
          ),
        ),
      ),
    );
  }
}

/// Opens the achievements list.
class _AchievementsEntry extends ConsumerWidget {
  const _AchievementsEntry();

  @override
  Widget build(BuildContext context, WidgetRef ref) {
    final l10n = AppLocalizations.of(context);
    final unlocked = readUnlockedAchievements(ref);
    return Padding(
      padding: const EdgeInsets.only(bottom: 12),
      child: Card(
        child: ListTile(
          leading: Icon(Icons.emoji_events_rounded, color: Theme.of(context).colorScheme.primary),
          title: Text(l10n.achievementsTitle),
          subtitle: Text(l10n.achievementsCount(unlocked.length, Achievement.values.length)),
          trailing: const Icon(Icons.chevron_right),
          onTap: () => context.push(AchievementsScreen.path),
        ),
      ),
    );
  }
}

/// Shows a celebration once for achievements unlocked since the last time.
class _AchievementCelebrator extends ConsumerStatefulWidget {
  const _AchievementCelebrator();

  @override
  ConsumerState<_AchievementCelebrator> createState() => _AchievementCelebratorState();
}

class _AchievementCelebratorState extends ConsumerState<_AchievementCelebrator> {
  bool _showing = false;

  @override
  Widget build(BuildContext context) {
    final fresh = readUnlockedAchievements(ref)
        .difference(ref.read(achievementsProvider).loadSeen());
    if (fresh.isNotEmpty && !_showing) {
      _showing = true;
      ref.read(achievementsProvider).markSeen(fresh); // told once, even if the dialog is dismissed
      WidgetsBinding.instance.addPostFrameCallback((_) async {
        if (!mounted) return;
        await showDialog<void>(
          context: context,
          builder: (context) => _CelebrationDialog(achievements: fresh.toList()),
        );
        _showing = false;
      });
    }
    return const SizedBox.shrink();
  }
}

class _CelebrationDialog extends StatelessWidget {
  const _CelebrationDialog({required this.achievements});

  final List<Achievement> achievements;

  @override
  Widget build(BuildContext context) {
    final l10n = AppLocalizations.of(context);
    return AlertDialog(
      title: Center(child: InkStamp(label: l10n.achievementUnlocked)),
      content: Stack(
        alignment: Alignment.center,
        children: [
          const Positioned.fill(child: ConfettiBurst(spread: 140)),
          Column(
            mainAxisSize: MainAxisSize.min,
            children: [
              for (final a in achievements) AchievementTile(achievement: a, unlocked: true),
            ],
          ),
        ],
      ),
      actions: [
        TextButton(onPressed: () => Navigator.pop(context), child: const Icon(Icons.check)),
      ],
    );
  }
}

/// Estimated Reading score per day of practice, over the most recent days.
class _TrendCard extends ConsumerWidget {
  const _TrendCard();

  static const _maxDays = 30;

  /// One value (0..1, share of the 495 points) per day that has sessions, oldest first.
  static List<double> series(List<SessionRecord> sessions) {
    final perDay = <DateTime, ({int correct, int total})>{};
    for (final s in sessions) {
      final day = DateTime(s.finishedAt.year, s.finishedAt.month, s.finishedAt.day);
      final before = perDay[day] ?? (correct: 0, total: 0);
      perDay[day] = (
        correct: before.correct + s.correctAnswers,
        total: before.total + s.totalQuestions,
      );
    }
    final days = perDay.keys.toList()..sort();
    final recent = days.length > _maxDays ? days.sublist(days.length - _maxDays) : days;
    double share(({int correct, int total}) day) {
      final range = ToeicScoreEstimator.estimateReadingRange(day.correct / day.total);
      return (range.min + range.max) / 2 / 495;
    }

    return [
      for (final day in recent)
        if (perDay[day]!.total > 0) share(perDay[day]!),
    ];
  }

  @override
  Widget build(BuildContext context, WidgetRef ref) {
    ref.watch(dataRevisionProvider);
    final values = series(ref.watch(sessionHistoryListProvider));
    if (values.length < 2) return const SizedBox.shrink();
    final l10n = AppLocalizations.of(context);
    final theme = Theme.of(context);
    return Padding(
      padding: const EdgeInsets.only(bottom: 12),
      child: Card(
        child: Padding(
          padding: const EdgeInsets.all(18),
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              Text(l10n.trendTitle, style: theme.textTheme.titleMedium),
              Text(l10n.trendHint, style: theme.textTheme.bodySmall),
              const SizedBox(height: 12),
              TrendChart(values: values),
            ],
          ),
        ),
      ),
    );
  }
}
