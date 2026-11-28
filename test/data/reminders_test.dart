import 'package:clock/clock.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:toecly/app/providers.dart';
import 'package:toecly/app/settings/reminder_providers.dart';
import 'package:toecly/data/reminders/reminder_scheduler.dart';
import 'package:toecly/data/storage/local_store.dart';

class _FakeScheduler implements ReminderScheduler {
  bool granted = true;
  bool cancelled = false;
  ({DateTime firstOn, String title, String body})? scheduled;

  @override
  bool get isSupported => true;

  @override
  Future<bool> requestPermission() async => granted;

  @override
  Future<void> schedule({
    required DateTime firstOn,
    required String title,
    required String body,
  }) async {
    cancelled = false;
    scheduled = (firstOn: firstOn, title: title, body: body);
  }

  @override
  Future<void> cancel() async {
    cancelled = true;
    scheduled = null;
  }
}

void main() {
  late InMemoryStore store;
  late _FakeScheduler scheduler;
  late ProviderContainer container;

  setUp(() {
    store = InMemoryStore();
    scheduler = _FakeScheduler();
    container = ProviderContainer(
      overrides: [
        localStoreProvider.overrideWithValue(store),
        reminderSchedulerProvider.overrideWithValue(scheduler),
      ],
    );
    addTearDown(container.dispose);
  });

  Future<void> refreshAt(DateTime now) =>
      withClock(Clock.fixed(now), () => container.read(reminderControllerProvider).refresh());

  test('off by default: nothing is scheduled', () async {
    await refreshAt(DateTime(2026, 11, 28, 10));
    expect(scheduler.scheduled, isNull);
    expect(scheduler.cancelled, isTrue);
  });

  test('turning it on asks permission, and a refusal keeps it off', () async {
    scheduler.granted = false;
    final notifier = container.read(reminderSettingsProvider.notifier);
    expect(await notifier.setEnabled(true), isFalse);
    expect(container.read(reminderSettingsProvider).enabled, isFalse);
  });

  test('before the chosen time the first reminder is today, after it tomorrow', () async {
    await container.read(reminderSettingsProvider.notifier).setEnabled(true); // 19:00
    await refreshAt(DateTime(2026, 11, 28, 10));
    expect(scheduler.scheduled!.firstOn, DateTime(2026, 11, 28, 19));
    await refreshAt(DateTime(2026, 11, 28, 20));
    expect(scheduler.scheduled!.firstOn, DateTime(2026, 11, 29, 19));
  });

  test('a goal already reached today moves the first reminder to tomorrow', () async {
    await container.read(reminderSettingsProvider.notifier).setEnabled(true);
    final daily = container.read(dailyProgressProvider);
    await daily.add(daily.goal, DateTime(2026, 11, 28, 9));
    await refreshAt(DateTime(2026, 11, 28, 10));
    expect(scheduler.scheduled!.firstOn, DateTime(2026, 11, 29, 19));
  });

  test('the text mentions the streak when there is one', () async {
    final notifier = container.read(reminderSettingsProvider.notifier);
    await notifier.setEnabled(true);
    await notifier.setMinutes(8 * 60 + 30);
    await refreshAt(DateTime(2026, 11, 28, 7));
    expect(scheduler.scheduled!.firstOn, DateTime(2026, 11, 28, 8, 30));
    expect(scheduler.scheduled!.body, isNot(contains('streak')));

    final daily = container.read(dailyProgressProvider);
    for (final day in [26, 27]) {
      await daily.add(daily.goal, DateTime(2026, 11, day));
    }
    await refreshAt(DateTime(2026, 11, 28, 7));
    expect(scheduler.scheduled!.body, contains('2-day streak'));
  });

  test('switching it off cancels the notification', () async {
    final notifier = container.read(reminderSettingsProvider.notifier);
    await notifier.setEnabled(true);
    await notifier.setEnabled(false);
    expect(scheduler.cancelled, isTrue);
  });
}
