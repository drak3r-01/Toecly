import 'local_store.dart';

typedef ReminderSettings = ({bool enabled, int minutesOfDay});

/// Whether the daily streak reminder is on, and at what time (minutes since midnight).
class ReminderSettingsRepository {
  ReminderSettingsRepository(this._store);

  final LocalStore _store;

  static const _key = 'reminder';
  static const defaultMinutes = 19 * 60;

  ReminderSettings load() {
    final data = _store.readJson(_key);
    if (data is! Map) return (enabled: false, minutesOfDay: defaultMinutes);
    final minutes = data['minutes'];
    return (
      enabled: data['enabled'] == true,
      minutesOfDay: minutes is int && minutes >= 0 && minutes < 24 * 60 ? minutes : defaultMinutes,
    );
  }

  Future<void> save(ReminderSettings settings) =>
      _store.writeJson(_key, {'enabled': settings.enabled, 'minutes': settings.minutesOfDay});
}
