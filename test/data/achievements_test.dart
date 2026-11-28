import 'package:flutter_test/flutter_test.dart';
import 'package:toecly/data/achievements/achievement.dart';
import 'package:toecly/data/storage/achievements_repository.dart';
import 'package:toecly/data/storage/daily_progress_repository.dart';
import 'package:toecly/data/storage/local_store.dart';

void main() {
  test('achievements unlock at their thresholds', () {
    expect(unlockedAchievements((bestStreak: 0, answered: 99, exams: 0, knownWords: 24)), isEmpty);
    expect(unlockedAchievements((bestStreak: 7, answered: 500, exams: 1, knownWords: 25)), {
      Achievement.streak3,
      Achievement.streak7,
      Achievement.answered100,
      Achievement.answered500,
      Achievement.firstExam,
      Achievement.words25,
    });
  });

  test('the best streak survives a broken streak', () async {
    final daily = DailyProgressRepository(InMemoryStore());
    for (final day in [1, 2, 3, 4, 10, 11]) {
      await daily.add(daily.goal, DateTime(2026, 11, day));
    }
    expect(daily.streak(DateTime(2026, 11, 28)), 0);
    expect(daily.bestStreak(), 4);
  });

  test('seen achievements are remembered', () async {
    final repository = AchievementsRepository(InMemoryStore());
    await repository.markSeen([Achievement.streak3]);
    await repository.markSeen([Achievement.words25]);
    expect(repository.loadSeen(), {Achievement.streak3, Achievement.words25});
  });
}
