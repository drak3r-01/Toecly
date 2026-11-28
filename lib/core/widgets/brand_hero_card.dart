import 'package:material_ui/material_ui.dart';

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
                  Color.alphaBlend(
                    BrandColors.sun.withValues(alpha: 0.14),
                    BrandColors.cocoaRaised,
                  ),
                ]
              : [
                  Colors.white,
                  const Color(0xFFFFF3E1),
                  Color.alphaBlend(BrandColors.sun.withValues(alpha: 0.4), const Color(0xFFFFF3E1)),
                ],
          stops: const [0, 0.6, 1],
        ),
        border: Border.all(color: BrandColors.amber.withValues(alpha: isDark ? 0.25 : 0.35)),
        boxShadow: [
          BoxShadow(
            color: BrandColors.amber.withValues(alpha: isDark ? 0.4 : 0.55),
            offset: const Offset(0, 5),
          ),
        ],
      ),
      child: Padding(padding: padding, child: child),
    );
  }
}
