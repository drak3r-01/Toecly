import 'dart:ui';

import 'package:clock/clock.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';

import '../../data/reminders/reminder_scheduler.dart';
import '../../data/storage/reminder_settings_repository.dart';
import '../../l10n/app_localizations.dart';
import '../providers.dart';
import 'settings_providers.dart';

final reminderSchedulerProvider = Provider<ReminderScheduler>(
  (ref) => LocalNotificationsScheduler(),
);

final reminderSettingsRepositoryProvider = Provider(
  (ref) => ReminderSettingsRepository(ref.watch(localStoreProvider)),
);

class ReminderSettingsNotifier extends Notifier<ReminderSettings> {
  @override
  ReminderSettings build() => ref.read(reminderSettingsRepositoryProvider).load();

  /// Switching on asks the system for permission; without it the reminder stays off.
  Future<bool> setEnabled(bool enabled) async {
    if (enabled && !await ref.read(reminderSchedulerProvider).requestPermission()) return false;
    await _save((enabled: enabled, minutesOfDay: state.minutesOfDay));
    return true;
  }

  Future<void> setMinutes(int minutesOfDay) =>
      _save((enabled: state.enabled, minutesOfDay: minutesOfDay));

  Future<void> _save(ReminderSettings settings) async {
    state = settings;
    await ref.read(reminderSettingsRepositoryProvider).save(settings);
    await ref.read(reminderControllerProvider).refresh();
  }
}

final reminderSettingsProvider = NotifierProvider<ReminderSettingsNotifier, ReminderSettings>(
  ReminderSettingsNotifier.new,
);

/// Keeps the scheduled notification in line with the settings and today's progress.
class ReminderController {
  ReminderController(this._ref);

  final Ref _ref;

  /// Call at startup and after each change of progress: when today's goal is already
  /// reached the first reminder moves to tomorrow, so nobody is nagged for nothing.
  Future<void> refresh() async {
    final scheduler = _ref.read(reminderSchedulerProvider);
    if (!scheduler.isSupported) return;
    final settings = _ref.read(reminderSettingsRepositoryProvider).load();
    if (!settings.enabled) return scheduler.cancel();

    final daily = _ref.read(dailyProgressProvider);
    final now = clock.now();
    final today = DateTime(
      now.year,
      now.month,
      now.day,
      settings.minutesOfDay ~/ 60,
      settings.minutesOfDay % 60,
    );
    final goalReached = daily.answeredOn(now) >= daily.goal;
    final firstOn = goalReached || !today.isAfter(now) ? today.add(const Duration(days: 1)) : today;

    final l10n = _l10n();
    final streak = daily.streak(now);
    await scheduler.schedule(
      firstOn: firstOn,
      title: l10n.reminderTitle,
      body: streak > 0 ? l10n.reminderBodyStreak(streak) : l10n.reminderBody,
    );
  }

  AppLocalizations _l10n() {
    final locale = _ref.read(localeProvider) ?? PlatformDispatcher.instance.locale;
    final supported = LocaleNotifier.supportedLanguageCodes.contains(locale.languageCode);
    return lookupAppLocalizations(supported ? Locale(locale.languageCode) : const Locale('en'));
  }
}

final reminderControllerProvider = Provider((ref) => ReminderController(ref));
