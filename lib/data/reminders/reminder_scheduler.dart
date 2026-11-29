import 'dart:io';

import 'package:flutter_local_notifications/flutter_local_notifications.dart';
import 'package:flutter_timezone/flutter_timezone.dart';
import 'package:timezone/data/latest_all.dart' as tz_data;
import 'package:timezone/timezone.dart' as tz;

/// Schedules one daily reminder. Behind an interface so the rest of the app (and the tests)
/// never touch the notification plugin.
abstract interface class ReminderScheduler {
  /// Whether this platform can show reminders at all.
  bool get isSupported;

  /// Asks the system for the right to notify. Returns whether it was granted.
  Future<bool> requestPermission();

  /// Schedules the reminder every day at [hour]:[minute], the first one being [firstOn]
  /// (a date at that time of day), replacing any previous one.
  Future<void> schedule({required DateTime firstOn, required String title, required String body});

  Future<void> cancel();
}

/// Reminders through `flutter_local_notifications`, on Android only for now.
// shortcut: Windows toasts do not repeat and need a packaged app, so no reminders there yet.
class LocalNotificationsScheduler implements ReminderScheduler {
  final _plugin = FlutterLocalNotificationsPlugin();
  Future<void>? _ready;

  static const _id = 1;

  @override
  bool get isSupported => Platform.isAndroid;

  // A failed start (unknown time zone, plugin error) is retried next time, not cached.
  Future<void> _init() => _ready ??=
      () async {
        tz_data.initializeTimeZones();
        final zone = await FlutterTimezone.getLocalTimezone();
        tz.setLocalLocation(tz.getLocation(zone.identifier));
        await _plugin.initialize(
          settings: const InitializationSettings(
            android: AndroidInitializationSettings('@mipmap/ic_launcher'),
          ),
        );
      }().catchError((Object error) {
        _ready = null;
        throw error;
      });

  @override
  Future<bool> requestPermission() async {
    if (!isSupported) return false;
    await _init();
    final android = _plugin
        .resolvePlatformSpecificImplementation<AndroidFlutterLocalNotificationsPlugin>();
    return await android?.requestNotificationsPermission() ?? false;
  }

  @override
  Future<void> schedule({
    required DateTime firstOn,
    required String title,
    required String body,
  }) async {
    if (!isSupported) return;
    await _init();
    await _plugin.zonedSchedule(
      id: _id,
      title: title,
      body: body,
      scheduledDate: tz.TZDateTime.from(firstOn, tz.local),
      notificationDetails: const NotificationDetails(
        android: AndroidNotificationDetails(
          'streak_reminder',
          'Streak reminder',
          importance: Importance.defaultImportance,
        ),
      ),
      // Inexact: no special permission, a few minutes of drift is fine for a daily nudge.
      androidScheduleMode: AndroidScheduleMode.inexactAllowWhileIdle,
      matchDateTimeComponents: DateTimeComponents.time,
    );
  }

  @override
  Future<void> cancel() async {
    if (!isSupported) return;
    await _init();
    await _plugin.cancel(id: _id);
  }
}
