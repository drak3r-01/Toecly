import '../achievements/achievement.dart';
import 'local_store.dart';

/// Achievements the user has already been told about, so each celebration plays once.
class AchievementsRepository {
  AchievementsRepository(this._store);

  final LocalStore _store;

  static const _key = 'achievements_seen';

  Set<Achievement> loadSeen() {
    final data = _store.readJson(_key);
    final names = data is List ? data.whereType<String>().toSet() : <String>{};
    return {
      for (final a in Achievement.values)
        if (names.contains(a.name)) a,
    };
  }

  Future<void> markSeen(Iterable<Achievement> achievements) => _store.writeJson(_key, [
    for (final a in {...loadSeen(), ...achievements}) a.name,
  ]);

  Future<void> clear() => _store.writeJson(_key, <String>[]);
}
