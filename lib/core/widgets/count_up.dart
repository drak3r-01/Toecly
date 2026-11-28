import 'package:material_ui/material_ui.dart';

import 'replay_scope.dart';

/// A text whose numbers climb from 0 to their value. [builder] gets the progress
/// from 0.0 to 1.0 and returns the text to show, e.g. `(value * t).round()`.
/// Plays again each time the user arrives on a tab (see [ReplayScope]).
class CountUp extends StatelessWidget {
  const CountUp({super.key, required this.builder, this.style, this.textAlign});

  final String Function(double progress) builder;
  final TextStyle? style;
  final TextAlign? textAlign;

  @override
  Widget build(BuildContext context) {
    return TweenAnimationBuilder<double>(
      key: ValueKey(ReplayScope.of(context)),
      tween: Tween(begin: 0, end: 1),
      duration: const Duration(milliseconds: 900),
      curve: Curves.easeOutCubic,
      builder: (context, t, _) => Text(builder(t), style: style, textAlign: textAlign),
    );
  }
}
