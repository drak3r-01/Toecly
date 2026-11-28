import 'dart:math' as math;

import 'package:material_ui/material_ui.dart';

import '../../app/theme/app_theme.dart';
import '../../app/theme/brand_colors.dart';

/// A tilted ink stamp (double border, bold condensed letters) that lands once
/// with a short thump. Used for results and achievements.
class InkStamp extends StatelessWidget {
  const InkStamp({super.key, required this.label, this.caption, this.color});

  final String label;
  final String? caption;
  final Color? color;

  @override
  Widget build(BuildContext context) {
    final ink = color ?? BrandColors.coral;
    final stamp = Transform.rotate(
      angle: -8 * math.pi / 180,
      child: Container(
        padding: const EdgeInsets.all(3),
        decoration: BoxDecoration(
          border: Border.all(color: ink, width: 2.5),
          borderRadius: BorderRadius.circular(12),
        ),
        child: Container(
          padding: const EdgeInsets.symmetric(horizontal: 12, vertical: 6),
          decoration: BoxDecoration(
            border: Border.all(color: ink.withValues(alpha: 0.7)),
            borderRadius: BorderRadius.circular(8),
          ),
          child: Column(
            mainAxisSize: MainAxisSize.min,
            children: [
              Text(
                label,
                style: TextStyle(
                  fontFamily: AppTheme.headingFont,
                  fontSize: 22,
                  fontWeight: FontWeight.w800,
                  letterSpacing: 1,
                  height: 1.1,
                  color: ink,
                  fontVariations: const [FontVariation('wdth', 75)],
                ),
              ),
              if (caption != null)
                Text(
                  caption!,
                  style: TextStyle(
                    fontSize: 10,
                    fontWeight: FontWeight.w800,
                    letterSpacing: 1.5,
                    color: ink,
                  ),
                ),
            ],
          ),
        ),
      ),
    );
    if (MediaQuery.disableAnimationsOf(context)) return stamp;
    // Comes down from above the page and presses in.
    return TweenAnimationBuilder<double>(
      tween: Tween(begin: 0, end: 1),
      duration: const Duration(milliseconds: 420),
      curve: Curves.easeOutBack,
      builder: (context, t, child) => Opacity(
        opacity: t.clamp(0.0, 1.0),
        child: Transform.scale(scale: 1.8 - 0.8 * t, child: child),
      ),
      child: stamp,
    );
  }
}
