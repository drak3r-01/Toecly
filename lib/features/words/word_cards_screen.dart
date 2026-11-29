import 'dart:math' as math;

import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:material_ui/material_ui.dart';

import '../../core/layout/desktop.dart';

import '../../app/providers.dart';
import '../../app/settings/settings_providers.dart';
import '../../app/theme/brand_colors.dart';
import '../../core/haptics.dart';
import '../../core/widgets/animated_progress_bar.dart';
import '../../core/widgets/brand_hero_card.dart';
import '../../data/words/word_card.dart';
import '../../core/widgets/skeleton.dart';
import '../../l10n/app_localizations.dart';

/// Flashcards on the bundled words: tap to flip, then "Again" (back of the queue) or
/// "I know it" (saved, never shown again until a restart).
class WordCardsScreen extends ConsumerWidget {
  const WordCardsScreen({super.key});

  static const path = '/words';

  @override
  Widget build(BuildContext context, WidgetRef ref) {
    final l10n = AppLocalizations.of(context);
    final cards = ref.watch(wordCardsProvider);
    return Scaffold(
      appBar: AppBar(title: Text(l10n.wordsTitle)),
      body: SafeArea(
        child: cards.when(
          loading: () => const Skeleton(),
          error: (_, _) => Center(child: Text(l10n.quizLoadError)),
          data: (cards) =>
              cards.isEmpty ? Center(child: Text(l10n.wordsEmpty)) : _Deck(cards: cards),
        ),
      ),
    );
  }
}

class _Deck extends ConsumerStatefulWidget {
  const _Deck({required this.cards});

  final List<WordCard> cards;

  @override
  ConsumerState<_Deck> createState() => _DeckState();
}

class _DeckState extends ConsumerState<_Deck> {
  late Set<String> _known = ref.read(wordProgressProvider).loadKnown();
  late List<WordCard> _queue = _unknownShuffled();

  @override
  void initState() {
    super.initState();
    _reversed = _pickReversed(_queue.firstOrNull);
  }

  bool _flipped = false;

  /// Changes with each new card so its flip state starts fresh (no back-to-front spin).
  int _serial = 0;

  /// The card shows its French translation first (and the English word is to be guessed).
  bool _reversed = false;
  double _dx = 0;
  bool _dragging = false;

  /// The card is flying off; further input is ignored until the next card is in place.
  bool _leaving = false;

  static const _swipeDistance = 100.0;
  final _random = math.Random();

  /// A card without a French translation is always shown in English first.
  bool _pickReversed(WordCard? card) {
    if (card?.fr == null) return false;
    return switch (ref.read(wordDirectionProvider)) {
      WordDirection.enToFr => false,
      WordDirection.frToEn => true,
      WordDirection.random => _random.nextBool(),
    };
  }

  List<WordCard> _unknownShuffled() => [
    for (final c in widget.cards)
      if (!_known.contains(c.id)) c,
  ]..shuffle();

  void _next({required bool knows}) {
    Haptics.tap();
    final card = _queue.first;
    setState(() {
      _queue = [..._queue.skip(1), if (!knows) card];
      if (knows) _known = {..._known, card.id};
      _flipped = false;
      _serial++;
      _dx = 0;
      _leaving = false;
      _reversed = _pickReversed(_queue.firstOrNull);
    });
    if (knows) ref.read(wordProgressProvider).markKnown(card.id);
  }

  /// Sends the card off the screen to the right (known) or left (again), then shows the next.
  void _fly({required bool knows}) {
    if (_leaving) return;
    setState(() {
      _leaving = true;
      _dragging = false;
      _dx = knows ? 700 : -700;
    });
    Future.delayed(const Duration(milliseconds: 220), () {
      if (mounted) _next(knows: knows);
    });
  }

  Future<void> _restart() async {
    await ref.read(wordProgressProvider).clear();
    if (!mounted) return;
    setState(() {
      _known = {};
      _queue = _unknownShuffled();
      _flipped = false;
      _serial++;
      _reversed = _pickReversed(_queue.firstOrNull);
    });
  }

  @override
  Widget build(BuildContext context) {
    final l10n = AppLocalizations.of(context);
    final theme = Theme.of(context);
    final total = widget.cards.length;
    return Center(
      child: ConstrainedBox(
        constraints: BoxConstraints(maxWidth: contentWidth(context, 520)),
        child: Padding(
          padding: const EdgeInsets.all(16),
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.stretch,
            children: [
              SegmentedButton<WordDirection>(
                showSelectedIcon: false,
                segments: [
                  const ButtonSegment(value: WordDirection.enToFr, label: Text('EN → FR')),
                  const ButtonSegment(value: WordDirection.frToEn, label: Text('FR → EN')),
                  ButtonSegment(
                    value: WordDirection.random,
                    label: Text(l10n.wordsDirectionRandom),
                  ),
                ],
                selected: {ref.watch(wordDirectionProvider)},
                onSelectionChanged: (selection) async {
                  await ref.read(wordDirectionProvider.notifier).set(selection.first);
                  setState(() {
                    _flipped = false;
                    _serial++;
                    _reversed = _pickReversed(_queue.firstOrNull);
                  });
                },
              ),
              const SizedBox(height: 12),
              Text(l10n.wordsProgress(_known.length, total)),
              const SizedBox(height: 6),
              AnimatedProgressBar(value: _known.length / total, height: 8),
              const SizedBox(height: 16),
              if (_queue.isEmpty)
                Expanded(
                  child: Column(
                    mainAxisAlignment: MainAxisAlignment.center,
                    children: [
                      Text(
                        l10n.wordsDone,
                        textAlign: TextAlign.center,
                        style: theme.textTheme.headlineSmall,
                      ),
                      const SizedBox(height: 24),
                      FilledButton(onPressed: _restart, child: Text(l10n.wordsRestart)),
                    ],
                  ),
                )
              else ...[
                Expanded(
                  child: Stack(
                    children: [
                      // The next card waits behind, a little smaller.
                      if (_queue.length > 1)
                        Positioned.fill(
                          child: Transform.scale(
                            scale: 0.94,
                            child: Opacity(
                              opacity: 0.7,
                              child: _Front(card: _queue[1], reversed: false),
                            ),
                          ),
                        ),
                      Positioned.fill(
                        child: GestureDetector(
                          behavior: HitTestBehavior.opaque,
                          onTap: () => setState(() => _flipped = !_flipped),
                          // Swipe right = "I know it", left = "Again".
                          onHorizontalDragStart: (_) => setState(() => _dragging = !_leaving),
                          onHorizontalDragUpdate: (d) {
                            if (_leaving) return;
                            final wasPast = _dx.abs() >= _swipeDistance;
                            setState(() => _dx += d.delta.dx);
                            // A tick the moment the card is "armed": letting go now commits.
                            if (!wasPast && _dx.abs() >= _swipeDistance) Haptics.tap();
                          },
                          onHorizontalDragEnd: (_) {
                            if (_leaving) return;
                            if (_dx.abs() > _swipeDistance) {
                              _fly(knows: _dx > 0);
                            } else {
                              setState(() {
                                _dragging = false;
                                _dx = 0;
                              });
                            }
                          },
                          child: AnimatedContainer(
                            key: ValueKey('drag-$_serial'), // new card: no slide back from the side
                            duration: _dragging ? Duration.zero : const Duration(milliseconds: 220),
                            curve: Curves.easeOut,
                            transform: Matrix4.identity()
                              ..translateByDouble(_dx, 0, 0, 1)
                              ..rotateZ(_dx / 900),
                            transformAlignment: Alignment.bottomCenter,
                            child: Stack(
                              children: [
                                _FlipCard(
                                  key: ValueKey(_serial),
                                  flipped: _flipped,
                                  front: _Front(card: _queue.first, reversed: _reversed),
                                  back: _Back(card: _queue.first),
                                ),
                                Positioned.fill(
                                  child: _SwipeStamp(
                                    progress: (_dx / _swipeDistance).clamp(-1.0, 1.0),
                                    knownLabel: l10n.wordsKnown,
                                    againLabel: l10n.wordsAgain,
                                  ),
                                ),
                              ],
                            ),
                          ),
                        ),
                      ),
                    ],
                  ),
                ),
                const SizedBox(height: 16),
                Row(
                  children: [
                    Expanded(
                      child: OutlinedButton(
                        onPressed: _flipped ? () => _fly(knows: false) : null,
                        child: Text(l10n.wordsAgain),
                      ),
                    ),
                    const SizedBox(width: 12),
                    Expanded(
                      child: FilledButton(
                        onPressed: _flipped ? () => _fly(knows: true) : null,
                        child: Text(l10n.wordsKnown),
                      ),
                    ),
                  ],
                ),
              ],
            ],
          ),
        ),
      ),
    );
  }
}

/// Turns around its vertical axis between [front] and [back].
class _FlipCard extends StatelessWidget {
  const _FlipCard({super.key, required this.flipped, required this.front, required this.back});

  final bool flipped;
  final Widget front;
  final Widget back;

  @override
  Widget build(BuildContext context) {
    return TweenAnimationBuilder<double>(
      tween: Tween(end: flipped ? math.pi : 0),
      duration: const Duration(milliseconds: 450),
      curve: Curves.easeInOutCubic,
      builder: (context, angle, _) {
        final showBack = angle > math.pi / 2;
        return Transform(
          alignment: Alignment.center,
          transform: Matrix4.identity()
            ..setEntry(3, 2, 0.001)
            ..rotateY(angle),
          child: showBack
              ? Transform(
                  alignment: Alignment.center,
                  transform: Matrix4.rotationY(math.pi), // the back must not be mirrored
                  child: back,
                )
              : front,
        );
      },
    );
  }
}

class _Front extends StatelessWidget {
  const _Front({required this.card, required this.reversed});

  final WordCard card;

  /// Shows the French translation instead of the English word.
  final bool reversed;

  @override
  Widget build(BuildContext context) {
    final l10n = AppLocalizations.of(context);
    final theme = Theme.of(context);
    return BrandHeroCard(
      child: SizedBox.expand(
        child: Column(
          mainAxisAlignment: MainAxisAlignment.center,
          children: [
            Chip(label: Text(card.partOfSpeech.name)),
            const SizedBox(height: 16),
            Text(
              reversed ? card.fr! : card.word,
              textAlign: TextAlign.center,
              style: theme.textTheme.displaySmall,
            ),
            const SizedBox(height: 24),
            Text(
              reversed ? l10n.wordsGuessEnglish : l10n.wordsTapToFlip,
              textAlign: TextAlign.center,
              style: theme.textTheme.bodySmall,
            ),
          ],
        ),
      ),
    );
  }
}

class _Back extends StatelessWidget {
  const _Back({required this.card});

  final WordCard card;

  @override
  Widget build(BuildContext context) {
    final l10n = AppLocalizations.of(context);
    final theme = Theme.of(context);
    return BrandHeroCard(
      child: SizedBox.expand(
        child: SingleChildScrollView(
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              Text(card.word, style: theme.textTheme.headlineSmall),
              const SizedBox(height: 12),
              Text(card.definition, style: theme.textTheme.bodyLarge),
              const SizedBox(height: 16),
              Text(l10n.wordsExample, style: theme.textTheme.labelLarge),
              Text(card.example, style: theme.textTheme.bodyLarge),
              if (card.fr != null) ...[
                const SizedBox(height: 16),
                Text(l10n.wordsFrench, style: theme.textTheme.labelLarge),
                Text(card.fr!, style: theme.textTheme.bodyLarge),
              ],
            ],
          ),
        ),
      ),
    );
  }
}

/// Tinted veil and tilted stamp that grow as the card is dragged: teal "I know it" to the
/// right, coral "Again" to the left. Fully opaque with a thick border once releasing commits.
class _SwipeStamp extends StatelessWidget {
  const _SwipeStamp({
    required this.progress,
    required this.knownLabel,
    required this.againLabel,
  });

  /// -1 (full left) to 1 (full right).
  final double progress;
  final String knownLabel;
  final String againLabel;

  @override
  Widget build(BuildContext context) {
    final strength = progress.abs();
    if (strength < 0.05) return const SizedBox.shrink();
    final known = progress > 0;
    final color = known ? BrandColors.teal : BrandColors.coral;
    final armed = strength >= 1;
    return IgnorePointer(
      child: DecoratedBox(
        decoration: BoxDecoration(
          borderRadius: BorderRadius.circular(32),
          color: color.withValues(alpha: 0.22 * strength),
        ),
        child: Align(
          alignment: known ? Alignment.topLeft : Alignment.topRight,
          child: Padding(
            padding: const EdgeInsets.all(28),
            child: Opacity(
              opacity: strength,
              child: Transform.rotate(
                angle: known ? -0.25 : 0.25,
                child: Container(
                  padding: const EdgeInsets.symmetric(horizontal: 14, vertical: 6),
                  decoration: BoxDecoration(
                    color: armed ? color : null,
                    borderRadius: BorderRadius.circular(12),
                    border: Border.all(color: color, width: armed ? 5 : 3),
                  ),
                  child: Text(
                    (known ? knownLabel : againLabel).toUpperCase(),
                    style: TextStyle(
                      fontSize: 24,
                      fontWeight: FontWeight.w900,
                      letterSpacing: 1.5,
                      color: armed ? Colors.white : color,
                    ),
                  ),
                ),
              ),
            ),
          ),
        ),
      ),
    );
  }
}
