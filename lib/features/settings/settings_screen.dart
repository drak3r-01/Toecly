import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:material_ui/material_ui.dart';

import '../../app/providers.dart';
import '../../app/settings/reminder_providers.dart';
import '../../app/settings/settings_providers.dart';
import '../../app/theme/app_accent.dart';
import '../../core/widgets/fade_slide_in.dart';
import '../../data/storage/daily_progress_repository.dart';
import '../../l10n/app_localizations.dart';

/// Settings: theme (light / dark / system) and language (system / English / French).
class SettingsScreen extends ConsumerWidget {
  const SettingsScreen({super.key});

  @override
  Widget build(BuildContext context, WidgetRef ref) {
    final l10n = AppLocalizations.of(context);
    final themeMode = ref.watch(themeModeProvider);
    final locale = ref.watch(localeProvider);
    final haptics = ref.watch(hapticsProvider);
    final sounds = ref.watch(soundsProvider);
    final textSize = ref.watch(textSizeProvider);
    final accent = ref.watch(accentProvider);
    ref.watch(dataRevisionProvider); // the goal is stored outside a notifier
    final daily = ref.watch(dailyProgressProvider);

    return ListView(
      padding: const EdgeInsets.all(24),
      children: [
        Text(l10n.settingsTitle, style: Theme.of(context).textTheme.headlineMedium),
        const SizedBox(height: 16),
        _SettingCard(
          label: l10n.themeLabel,
          child: SegmentedButton<ThemeMode>(
            segments: [
              ButtonSegment(
                value: ThemeMode.system,
                label: Text(l10n.themeAuto),
                icon: const Icon(Icons.brightness_auto),
              ),
              ButtonSegment(
                value: ThemeMode.light,
                label: Text(l10n.themeLight),
                icon: const Icon(Icons.light_mode),
              ),
              ButtonSegment(
                value: ThemeMode.dark,
                label: Text(l10n.themeDark),
                icon: const Icon(Icons.dark_mode),
              ),
            ],
            selected: {themeMode},
            onSelectionChanged: (selection) =>
                ref.read(themeModeProvider.notifier).set(selection.first),
          ),
        ),
        const SizedBox(height: 16),
        _SettingCard(
          label: l10n.languageLabel,
          child: SegmentedButton<String>(
            segments: [
              ButtonSegment(value: 'system', label: Text(l10n.languageAuto)),
              ButtonSegment(value: 'en', label: Text(l10n.languageEnglish)),
              ButtonSegment(value: 'fr', label: Text(l10n.languageFrench)),
            ],
            selected: {locale?.languageCode ?? 'system'},
            onSelectionChanged: (selection) => ref
                .read(localeProvider.notifier)
                .set(selection.first == 'system' ? null : Locale(selection.first)),
          ),
        ),
        const SizedBox(height: 16),
        _SettingCard(
          label: l10n.accentLabel,
          child: Wrap(
            spacing: 12,
            runSpacing: 12,
            children: [
              for (final option in AppAccent.values)
                _AccentDot(
                  accent: option,
                  label: _accentName(l10n, option),
                  selected: option == accent,
                  onTap: () => ref.read(accentProvider.notifier).set(option),
                ),
            ],
          ),
        ),
        const SizedBox(height: 16),
        _SettingCard(
          label: l10n.dailyGoalLabel,
          child: SegmentedButton<int>(
            showSelectedIcon: false,
            segments: [
              for (final goal in DailyProgressRepository.goalChoices)
                ButtonSegment(value: goal, label: Text('$goal')),
            ],
            selected: {daily.goal},
            onSelectionChanged: (selection) async {
              await daily.setGoal(selection.first);
              ref.read(dataRevisionProvider.notifier).bump();
            },
          ),
        ),
        const SizedBox(height: 16),
        _SettingCard(
          label: l10n.textSizeLabel,
          child: SegmentedButton<TextSize>(
            showSelectedIcon: false,
            segments: [
              ButtonSegment(value: TextSize.small, label: Text(l10n.textSizeSmall)),
              ButtonSegment(value: TextSize.normal, label: Text(l10n.textSizeNormal)),
              ButtonSegment(value: TextSize.large, label: Text(l10n.textSizeLarge)),
              ButtonSegment(value: TextSize.huge, label: Text(l10n.textSizeHuge)),
            ],
            selected: {textSize},
            onSelectionChanged: (selection) =>
                ref.read(textSizeProvider.notifier).set(selection.first),
          ),
        ),
        const SizedBox(height: 16),
        _SettingCard(
          label: l10n.hapticsLabel,
          child: SwitchListTile(
            contentPadding: EdgeInsets.zero,
            title: Text(l10n.hapticsHint),
            value: haptics,
            onChanged: ref.read(hapticsProvider.notifier).set,
          ),
        ),
        const SizedBox(height: 16),
        _SettingCard(
          label: l10n.soundsLabel,
          child: SwitchListTile(
            contentPadding: EdgeInsets.zero,
            title: Text(l10n.soundsHint),
            value: sounds,
            onChanged: ref.read(soundsProvider.notifier).set,
          ),
        ),
        if (ref.watch(reminderSchedulerProvider).isSupported) ...[
          const SizedBox(height: 16),
          const _ReminderCard(),
        ],
        const SizedBox(height: 16),
        _SettingCard(
          label: l10n.resetProgressLabel,
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              Text(l10n.resetProgressHint, style: Theme.of(context).textTheme.bodySmall),
              const SizedBox(height: 12),
              OutlinedButton.icon(
                icon: const Icon(Icons.delete_outline),
                label: Text(l10n.resetProgressButton),
                onPressed: () => _confirmReset(context, ref),
              ),
            ],
          ),
        ),
        // Set by `flutter build --build-name`, so anyone can tell which release runs.
        if (const String.fromEnvironment('FLUTTER_BUILD_NAME') case final version
            when version.isNotEmpty)
          Padding(
            padding: const EdgeInsets.only(top: 24),
            child: Text(
              'Toecly $version',
              textAlign: TextAlign.center,
              style: Theme.of(context).textTheme.bodySmall,
            ),
          ),
      ],
    );
  }
}

Future<void> _confirmReset(BuildContext context, WidgetRef ref) async {
  final l10n = AppLocalizations.of(context);
  final confirmed =
      await showDialog<bool>(
        context: context,
        builder: (context) => AlertDialog(
          title: Text(l10n.resetProgressTitle),
          content: Text(l10n.resetProgressMessage),
          actions: [
            TextButton(
              onPressed: () => Navigator.pop(context, false),
              child: Text(l10n.resetProgressCancel),
            ),
            FilledButton(
              onPressed: () => Navigator.pop(context, true),
              child: Text(l10n.resetProgressConfirm),
            ),
          ],
        ),
      ) ??
      false;
  if (!confirmed) return;
  await ref.read(partStatsProvider).clear();
  await ref.read(missedQuestionsProvider).clear();
  await ref.read(sessionHistoryProvider).clear();
  await ref.read(lastPracticeProvider).clear();
  await ref.read(seenQuestionsProvider).clear();
  await ref.read(examProgressProvider).clear();
  await ref.read(quizProgressProvider).clear();
  await ref.read(wordProgressProvider).clear();
  await ref.read(achievementsProvider).clear();
  await ref.read(dailyProgressProvider).clear();
  ref.read(dataRevisionProvider.notifier).bump(); // theme and language are kept
}

class _SettingCard extends StatelessWidget {
  const _SettingCard({required this.label, required this.child});

  final String label;
  final Widget child;

  @override
  Widget build(BuildContext context) => FadeSlideIn(
    child: Card(
      child: Padding(
        padding: const EdgeInsets.all(24),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            Text(label, style: Theme.of(context).textTheme.titleMedium),
            const SizedBox(height: 12),
            child,
          ],
        ),
      ),
    ),
  );
}

class _ReminderCard extends ConsumerWidget {
  const _ReminderCard();

  @override
  Widget build(BuildContext context, WidgetRef ref) {
    final l10n = AppLocalizations.of(context);
    final settings = ref.watch(reminderSettingsProvider);
    final time = TimeOfDay(hour: settings.minutesOfDay ~/ 60, minute: settings.minutesOfDay % 60);
    return _SettingCard(
      label: l10n.reminderLabel,
      child: Column(
        children: [
          SwitchListTile(
            contentPadding: EdgeInsets.zero,
            title: Text(l10n.reminderHint),
            value: settings.enabled,
            onChanged: (enabled) async {
              final done = await ref.read(reminderSettingsProvider.notifier).setEnabled(enabled);
              if (!done && context.mounted) {
                ScaffoldMessenger.of(context)
                    .showSnackBar(SnackBar(content: Text(l10n.reminderDenied)));
              }
            },
          ),
          if (settings.enabled)
            ListTile(
              contentPadding: EdgeInsets.zero,
              leading: const Icon(Icons.schedule_rounded),
              title: Text(l10n.reminderTime),
              trailing: Text(time.format(context), style: Theme.of(context).textTheme.titleMedium),
              onTap: () async {
                final picked = await showTimePicker(context: context, initialTime: time);
                if (picked != null) {
                  await ref
                      .read(reminderSettingsProvider.notifier)
                      .setMinutes(picked.hour * 60 + picked.minute);
                }
              },
            ),
        ],
      ),
    );
  }
}

String _accentName(AppLocalizations l10n, AppAccent accent) => switch (accent) {
  AppAccent.yellow => l10n.accentYellow,
  AppAccent.bordeaux => l10n.accentBordeaux,
  AppAccent.pink => l10n.accentPink,
  AppAccent.violet => l10n.accentViolet,
  AppAccent.blue => l10n.accentBlue,
  AppAccent.green => l10n.accentGreen,
};

class _AccentDot extends StatelessWidget {
  const _AccentDot({
    required this.accent,
    required this.label,
    required this.selected,
    required this.onTap,
  });

  final AppAccent accent;
  final String label;
  final bool selected;
  final VoidCallback onTap;

  @override
  Widget build(BuildContext context) {
    final scheme = Theme.of(context).colorScheme;
    return Semantics(
      button: true,
      selected: selected,
      label: label,
      child: Tooltip(
        message: label,
        child: GestureDetector(
          onTap: onTap,
          child: Container(
            width: 44,
            height: 44,
            decoration: BoxDecoration(
              shape: BoxShape.circle,
              color: accent.swatch,
              border: Border.all(color: selected ? scheme.onSurface : Colors.transparent, width: 3),
            ),
            child: selected ? Icon(Icons.check_rounded, color: scheme.onSurface) : null,
          ),
        ),
      ),
    );
  }
}
