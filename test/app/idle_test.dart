import 'package:flutter/foundation.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:go_router/go_router.dart';
import 'package:material_ui/material_ui.dart';
import 'package:toecly/app/providers.dart';
import 'package:toecly/app/toecly_app.dart';
import 'package:toecly/data/exercises/exercise_repository.dart';
import 'package:toecly/data/storage/local_store.dart';
import 'package:toecly/data/words/word_card.dart';

/// An app left open must not draw anything: an endless animation once kept the GPU
/// busy and heated the PC up.
void main() {
  testWidgets('every screen goes fully idle (no frame scheduled, no ticker)', (tester) async {
    debugDefaultTargetPlatformOverride = TargetPlatform.windows;
    addTearDown(() => debugDefaultTargetPlatformOverride = null);
    tester.view.physicalSize = const Size(1600, 900);
    tester.view.devicePixelRatio = 1;
    addTearDown(tester.view.reset);
    tester.platformDispatcher.localesTestValue = [const Locale('en')];
    addTearDown(tester.platformDispatcher.clearLocalesTestValue);
    await tester.pumpWidget(
      ProviderScope(
        overrides: [
          localStoreProvider.overrideWithValue(InMemoryStore()),
          exerciseRepositoryProvider.overrideWithValue(ExerciseRepository(() async => [])),
          wordCardsProvider.overrideWith(
            (ref) async => [
              for (var i = 0; i < 3; i++)
                WordCard(
                  id: 'w-$i',
                  word: 'word$i',
                  partOfSpeech: PartOfSpeech.noun,
                  definition: 'd',
                  example: 'e',
                ),
            ],
          ),
        ],
        child: const ToeclyApp(showSplash: true), // as in main()
      ),
    );

    Future<void> expectIdle(String screen) async {
      await tester.pumpAndSettle();
      await tester.pump(const Duration(seconds: 10));
      expect(tester.binding.hasScheduledFrame, isFalse, reason: screen);
      expect(tester.binding.transientCallbackCount, 0, reason: screen);
    }

    await expectIdle('Home');
    for (final tab in ['Practice', 'Mock exam', 'Review', 'Settings', 'Home']) {
      await tester.tap(find.text(tab).first);
      await expectIdle(tab);
    }
    GoRouter.of(tester.element(find.byType(Scaffold).first)).push('/words');
    await expectIdle('Word cards');
    // Cards are shuffled: swipe whichever is on top.
    await tester.drag(find.textContaining('word').first, const Offset(400, 0));
    await expectIdle('Word cards after a swipe');
  });
}
