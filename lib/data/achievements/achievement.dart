import 'package:material_ui/material_ui.dart' show IconData, Icons;

/// Milestones derived from data already stored (no extra counters to keep in sync).
enum Achievement {
  streak3(Icons.local_fire_department_rounded),
  streak7(Icons.whatshot_rounded),
  streak30(Icons.workspace_premium_rounded),
  answered100(Icons.bolt_rounded),
  answered500(Icons.rocket_launch_rounded),
  answered1000(Icons.emoji_events_rounded),
  firstExam(Icons.timer_rounded),
  words25(Icons.style_rounded);

  const Achievement(this.icon);

  final IconData icon;
}

/// What the achievements are computed from.
typedef AchievementProgress = ({int bestStreak, int answered, int exams, int knownWords});

Set<Achievement> unlockedAchievements(AchievementProgress p) => {
  if (p.bestStreak >= 3) Achievement.streak3,
  if (p.bestStreak >= 7) Achievement.streak7,
  if (p.bestStreak >= 30) Achievement.streak30,
  if (p.answered >= 100) Achievement.answered100,
  if (p.answered >= 500) Achievement.answered500,
  if (p.answered >= 1000) Achievement.answered1000,
  if (p.exams >= 1) Achievement.firstExam,
  if (p.knownWords >= 25) Achievement.words25,
};
