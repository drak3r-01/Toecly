import 'package:audioplayers/audioplayers.dart';

/// Discreet feedback sounds: a short bright ding for a right answer, a soft low thud for a
/// wrong one (bundled in `assets/sounds`, same on Android and Windows). Off by default.
class Sounds {
  const Sounds._();

  // shortcut: global flag set by the settings notifier, like Haptics.
  static bool enabled = false;

  static AudioPlayer? _player;

  static void correct() => _play('sounds/correct.wav');

  static void wrong() => _play('sounds/wrong.wav');

  static Future<void> _play(String asset) async {
    if (!enabled) return;
    try {
      final player = _player ??= AudioPlayer()..setPlayerMode(PlayerMode.lowLatency);
      await player.stop();
      await player.play(AssetSource(asset), volume: 0.6);
    } catch (_) {
      // No audio device or plugin (tests, odd setups): feedback sounds are optional.
    }
  }
}
