import 'package:flutter/services.dart';

/// Discreet feedback sounds, played by the system (no audio files, no dependency):
/// a click for a right answer, the system alert for a wrong one. What each platform plays
/// (or nothing at all, e.g. on Windows) is up to its system. Off by default.
class Sounds {
  const Sounds._();

  // shortcut: global flag set by the settings notifier, like Haptics.
  static bool enabled = false;

  static void correct() {
    if (enabled) SystemSound.play(SystemSoundType.click);
  }

  static void wrong() {
    if (enabled) SystemSound.play(SystemSoundType.alert);
  }
}
