// Generates the screenshots shown in README.md (docs/screenshots/).
//
// Not part of the regular suite: run it on purpose with
//   flutter test test/readme_screenshots_test.dart --update-goldens
// The "goldens" here are just PNG captures of the real screens.
import 'dart:io';

import 'package:flutter/foundation.dart';
import 'package:flutter/services.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:material_ui/material_ui.dart';
import 'package:toecly/app/providers.dart';
import 'package:toecly/app/theme/app_accent.dart';
import 'package:toecly/app/toecly_app.dart';
import 'package:toecly/core/toeic_part.dart';
import 'package:toecly/data/exercises/exercise_parser.dart';
import 'package:toecly/data/exercises/exercise_repository.dart';
import 'package:toecly/data/exercises/models.dart';
import 'package:toecly/data/storage/local_store.dart';

Future<void> _loadFonts() async {
  for (final entry in {
    'BricolageGrotesque': 'assets/fonts/BricolageGrotesque-VF.ttf',
    'Figtree': 'assets/fonts/Figtree-VF.ttf',
    // Material icons are not bundled in widget tests: point MATERIAL_ICONS_OTF at the
    // SDK's MaterialIcons-Regular.otf (bin/cache/artifacts/material_fonts/).
    'MaterialIcons': Platform.environment['MATERIAL_ICONS_OTF'] ?? '',
  }.entries) {
    if (!File(entry.value).existsSync()) continue;
    final bytes = File(entry.value).readAsBytesSync();
    final loader = FontLoader(entry.key)
      ..addFont(Future<ByteData>.value(ByteData.view(Uint8List.fromList(bytes).buffer)));
    await loader.load();
  }
}

// The real question lots, read from disk (asset bundles are not available in tests).
late List<Exercise> _lots;

Future<List<Exercise>> _readLots() async {
  final exercises = <Exercise>[];
  for (final part in ToeicPart.readingParts) {
    final files = Directory(part.assetFolder)
        .listSync()
        .whereType<File>()
        .where((f) => f.path.endsWith('.json') && !f.uri.pathSegments.last.startsWith('sample'));
    for (final file in files) {
      exercises.addAll(parseBatch(part, file.readAsStringSync()).exercises);
    }
  }
  return exercises;
}

void main() {
  // Only regenerates the PNGs; in a normal run it is skipped so CI never compares pixels.
  if (!autoUpdateGoldenFiles) {
    test('README screenshots are regenerated with --update-goldens', () {}, skip: true);
    return;
  }

  setUpAll(() async {
    await _loadFonts();
    _lots = await _readLots();
  });

  Future<void> pumpApp(
    WidgetTester tester, {
    required AppAccent accent,
    required ThemeMode mode,
    Size size = const Size(400, 800),
    TargetPlatform platform = TargetPlatform.android,
  }) async {
    debugDefaultTargetPlatformOverride = platform;
    addTearDown(() => debugDefaultTargetPlatformOverride = null);
    tester.view.physicalSize = size * 2;
    tester.view.devicePixelRatio = 2;
    addTearDown(tester.view.reset);
    tester.platformDispatcher.localesTestValue = [const Locale('en')];
    addTearDown(tester.platformDispatcher.clearLocalesTestValue);

    final store = InMemoryStore()
      ..values['accent'] = accent.name
      ..values['theme_mode'] = mode.name
      ..values['language'] = 'en'
      ..values['haptics'] = 'false';
    await tester.pumpWidget(
      ProviderScope(
        overrides: [
          localStoreProvider.overrideWithValue(store),
          exerciseRepositoryProvider.overrideWithValue(ExerciseRepository(() async => _lots)),
        ],
        child: const ToeclyApp(),
      ),
    );
    await tester.pump(const Duration(seconds: 2));
    await tester.pump(const Duration(seconds: 1));
  }

  Future<void> capture(WidgetTester tester, String name) async {
    await expectLater(find.byType(ToeclyApp), matchesGoldenFile('../docs/screenshots/$name.png'));
  }

  for (final accent in AppAccent.values) {
    for (final mode in [ThemeMode.light, ThemeMode.dark]) {
      testWidgets('home ${accent.name} ${mode.name}', (tester) async {
        await pumpApp(tester, accent: accent, mode: mode);
        await capture(tester, 'home-${accent.name}-${mode.name}');
      });
    }
  }

  testWidgets('practice setup, yellow light', (tester) async {
    await pumpApp(tester, accent: AppAccent.yellow, mode: ThemeMode.light);
    await tester.tap(find.text('Practice').last);
    await tester.pump(const Duration(seconds: 1));
    await capture(tester, 'practice-light');
  });

  testWidgets('practice setup, bordeaux dark', (tester) async {
    await pumpApp(tester, accent: AppAccent.bordeaux, mode: ThemeMode.dark);
    await tester.tap(find.text('Practice').last);
    await tester.pump(const Duration(seconds: 1));
    await capture(tester, 'practice-dark');
  });

  testWidgets('desktop layout, Windows', (tester) async {
    await pumpApp(
      tester,
      accent: AppAccent.yellow,
      mode: ThemeMode.light,
      size: const Size(1200, 760),
      platform: TargetPlatform.windows,
    );
    await capture(tester, 'windows-light');
  });
}
