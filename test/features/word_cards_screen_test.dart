import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:material_ui/material_ui.dart';
import 'package:toecly/app/providers.dart';
import 'package:toecly/core/widgets/brand_hero_card.dart';
import 'package:toecly/data/storage/local_store.dart';
import 'package:toecly/data/words/word_card.dart';
import 'package:toecly/features/words/word_cards_screen.dart';
import 'package:toecly/l10n/app_localizations.dart';

const _card = WordCard(
  id: 'w-001',
  word: 'allocate',
  partOfSpeech: PartOfSpeech.verb,
  definition: 'to give out resources',
  example: 'We allocate funds.',
  fr: 'allouer',
);

const _noFr = WordCard(
  id: 'w-002',
  word: 'defer',
  partOfSpeech: PartOfSpeech.verb,
  definition: 'to delay',
  example: 'We defer it.',
);

Future<void> _pump(WidgetTester tester, InMemoryStore store, List<WordCard> cards) async {
  await tester.pumpWidget(
    ProviderScope(
      overrides: [
        localStoreProvider.overrideWithValue(store),
        wordCardsProvider.overrideWith((ref) async => cards),
      ],
      child: const MaterialApp(
        localizationsDelegates: AppLocalizations.localizationsDelegates,
        supportedLocales: AppLocalizations.supportedLocales,
        locale: Locale('en'),
        home: WordCardsScreen(),
      ),
    ),
  );
  await tester.pumpAndSettle();
}

void main() {
  testWidgets('swiping right marks the card known, even before it is flipped', (tester) async {
    final store = InMemoryStore();
    await _pump(tester, store, [_card, _noFr]);
    await tester.drag(find.byType(BrandHeroCard).first, const Offset(300, 0));
    await tester.pumpAndSettle();
    expect(find.text('1 / 2 words known'), findsOneWidget);
    // The next card is in place, not stuck off-screen where the last one flew.
    expect(tester.getTopLeft(find.byType(BrandHeroCard).first).dx, lessThan(400));
  });

  testWidgets('FR to EN shows the translation first; a card without one stays English', (
    tester,
  ) async {
    final store = InMemoryStore()..values['word_direction'] = 'frToEn';
    await _pump(tester, store, [_card]);
    expect(find.text('allouer'), findsOneWidget);
    expect(find.text('allocate'), findsNothing);
    await tester.tap(find.text('allouer'));
    await tester.pumpAndSettle();
    expect(find.text('allocate'), findsOneWidget); // the answer, on the back
  });

  testWidgets('a card without French is shown in English whatever the direction', (tester) async {
    final store = InMemoryStore()..values['word_direction'] = 'frToEn';
    await _pump(tester, store, [_noFr]);
    expect(find.text('defer'), findsOneWidget);
  });

  testWidgets('the direction can be changed and is remembered', (tester) async {
    final store = InMemoryStore();
    await _pump(tester, store, [_card]);
    expect(find.text('allocate'), findsOneWidget);
    await tester.tap(find.text('FR → EN'));
    await tester.pumpAndSettle();
    expect(store.read('word_direction'), 'frToEn');
    expect(find.text('allouer'), findsOneWidget);
  });

  testWidgets('flip the card, mark it known, finish the deck and start over', (tester) async {
    final store = InMemoryStore();
    await tester.pumpWidget(
      ProviderScope(
        overrides: [
          localStoreProvider.overrideWithValue(store),
          wordCardsProvider.overrideWith((ref) async => [_card]),
        ],
        child: const MaterialApp(
          localizationsDelegates: AppLocalizations.localizationsDelegates,
          supportedLocales: AppLocalizations.supportedLocales,
          locale: Locale('en'),
          home: WordCardsScreen(),
        ),
      ),
    );
    await tester.pumpAndSettle();

    expect(find.text('allocate'), findsOneWidget);
    expect(find.text('0 / 1 words known'), findsOneWidget);
    expect(
      tester.widget<FilledButton>(find.widgetWithText(FilledButton, 'I know it')).onPressed,
      isNull,
    );

    await tester.tap(find.text('allocate'));
    await tester.pumpAndSettle();
    expect(find.text('to give out resources'), findsOneWidget);
    expect(find.text('allouer'), findsOneWidget);

    await tester.tap(find.text('Again')); // goes back to the queue
    await tester.pumpAndSettle();
    expect(find.text('allocate'), findsOneWidget);

    await tester.tap(find.text('allocate'));
    await tester.pumpAndSettle();
    await tester.tap(find.text('I know it'));
    await tester.pumpAndSettle();
    expect(find.text('Deck complete! You know every word.'), findsOneWidget);
    expect(find.text('1 / 1 words known'), findsOneWidget);

    await tester.tap(find.text('Start over'));
    await tester.pumpAndSettle();
    expect(find.text('allocate'), findsOneWidget);
    expect(find.text('0 / 1 words known'), findsOneWidget);
  });
}
