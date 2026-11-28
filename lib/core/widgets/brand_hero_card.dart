import 'package:material_ui/material_ui.dart';

import '../../app/theme/app_accent.dart';
import '../../app/theme/brand_colors.dart';

/// Rounded card for the key figure of a screen (score, result): a soft white to
/// cream gradient warming to sun in the top-right corner (warm dark in the dark
/// theme). One gradient, no clip and no extra layer: it is redrawn on every
/// scrolled frame.
class BrandHeroCard extends StatelessWidget {
  const BrandHeroCard({super.key, required this.child, this.padding = const EdgeInsets.all(24)});

  final Widget child;
  final EdgeInsetsGeometry padding;

  @override
  Widget build(BuildContext context) {
    final isDark = Theme.of(context).brightness == Brightness.dark;
    final accent = AccentColors.of(context);
    return Container(
      decoration: BoxDecoration(
        borderRadius: BorderRadius.circular(32),
        gradient: LinearGradient(
          begin: Alignment.bottomLeft,
          end: Alignment.topRight,
          colors: isDark
              ? [
                  BrandColors.cocoa,
                  BrandColors.cocoaRaised,
                  Color.alphaBlend(accent.soft.withValues(alpha: 0.14), BrandColors.cocoaRaised),
                ]
              : [
                  Colors.white,
                  accent.cream,
                  Color.alphaBlend(accent.soft.withValues(alpha: 0.4), accent.cream),
                ],
          stops: const [0, 0.6, 1],
        ),
        border: Border.all(color: accent.strong.withValues(alpha: isDark ? 0.25 : 0.35)),
        boxShadow: [
          BoxShadow(
            color: accent.strong.withValues(alpha: isDark ? 0.4 : 0.55),
            offset: const Offset(0, 5),
          ),
        ],
      ),
      child: Padding(padding: padding, child: child),
    );
  }
}
