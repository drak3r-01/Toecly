import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:material_ui/material_ui.dart';

import '../../core/layout/desktop.dart';

import '../../app/providers.dart';
import '../../core/widgets/fade_slide_in.dart';
import '../../data/achievements/achievement.dart';
import '../../l10n/app_localizations.dart';
import '../../l10n/l10n_labels.dart';

/// Every achievement, unlocked ones in color and the others locked.
class AchievementsScreen extends ConsumerWidget {
  const AchievementsScreen({super.key});

  static const path = '/achievements';

  @override
  Widget build(BuildContext context, WidgetRef ref) {
    final l10n = AppLocalizations.of(context);
    final unlocked = readUnlockedAchievements(ref);
    return Scaffold(
      appBar: AppBar(title: Text(l10n.achievementsTitle)),
      body: SafeArea(
        child: Center(
          child: ConstrainedBox(
            constraints: BoxConstraints(maxWidth: contentWidth(context, 600)),
            child: ListView(
              padding: const EdgeInsets.all(16),
              children: [
                Text(l10n.achievementsCount(unlocked.length, Achievement.values.length)),
                const SizedBox(height: 12),
                for (final (i, a) in Achievement.values.indexed)
                  Padding(
                    padding: const EdgeInsets.only(bottom: 10),
                    child: FadeSlideIn(
                      delay: Duration(milliseconds: 50 * i),
                      child: AchievementTile(achievement: a, unlocked: unlocked.contains(a)),
                    ),
                  ),
              ],
            ),
          ),
        ),
      ),
    );
  }
}

class AchievementTile extends StatelessWidget {
  const AchievementTile({super.key, required this.achievement, required this.unlocked});

  final Achievement achievement;
  final bool unlocked;

  @override
  Widget build(BuildContext context) {
    final l10n = AppLocalizations.of(context);
    final scheme = Theme.of(context).colorScheme;
    return Opacity(
      opacity: unlocked ? 1 : 0.55,
      child: Card(
        child: ListTile(
          leading: CircleAvatar(
            backgroundColor: unlocked ? scheme.primaryContainer : scheme.surfaceContainerHighest,
            child: Icon(
              unlocked ? achievement.icon : Icons.lock_outline_rounded,
              color: unlocked ? scheme.primary : scheme.onSurface,
            ),
          ),
          title: Text(l10n.achievementTitle(achievement)),
          subtitle: Text(l10n.achievementText(achievement)),
        ),
      ),
    );
  }
}
