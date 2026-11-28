import 'package:material_ui/material_ui.dart';

/// Plain warm backdrop behind the app (cream, or cocoa in the dark theme). Kept
/// to one flat color on purpose: everything behind the content is redrawn on
/// each scrolled frame, and gradients, images or grain here cost GPU time in
/// proportion to the window size. Never animate it.
class BrandBackground extends StatelessWidget {
  const BrandBackground({super.key, required this.child});

  final Widget child;

  @override
  Widget build(BuildContext context) =>
      ColoredBox(color: Theme.of(context).colorScheme.surface, child: child);
}
