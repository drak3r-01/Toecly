import 'dart:math' as math;
import 'dart:ui' show PointMode;

import 'package:material_ui/material_ui.dart';

import '../../app/theme/brand_colors.dart';

/// Soft yellow / peach / coral glows on a fine paper grain, behind the app. Static on purpose: an endless
/// drift repainted the whole window every frame and kept the GPU busy (heat, battery).
class BrandBackground extends StatelessWidget {
  const BrandBackground({super.key});

  @override
  Widget build(BuildContext context) {
    final isDark = Theme.of(context).brightness == Brightness.dark;
    return IgnorePointer(
      child: RepaintBoundary(
        child: CustomPaint(
          painter: _GlowPainter(strength: isDark ? 0.16 : 0.45, isDark: isDark),
          size: Size.infinite,
        ),
      ),
    );
  }
}

class _GlowPainter extends CustomPainter {
  const _GlowPainter({required this.strength, required this.isDark});

  final double strength;
  final bool isDark;

  @override
  void paint(Canvas canvas, Size size) {
    void glow(Offset center, double radius, Color color) {
      final rect = Rect.fromCircle(center: center, radius: radius);
      canvas.drawCircle(
        center,
        radius,
        Paint()
          ..shader = RadialGradient(
            colors: [
              color.withValues(alpha: strength),
              color.withValues(alpha: 0),
            ],
          ).createShader(rect),
      );
    }

    final longest = size.longestSide;
    glow(Offset(size.width * 0.1, 0), longest * 0.45, BrandColors.sun);
    glow(Offset(size.width, size.height * 0.55), longest * 0.35, BrandColors.peach);
    glow(Offset(size.width * 0.2, size.height), longest * 0.35, BrandColors.coral);

    // Paper grain: fixed random specks (same seed, so it never shimmers on resize).
    final random = math.Random(7);
    final specks = [
      for (var i = 0; i < size.width * size.height / 450; i++)
        Offset(random.nextDouble() * size.width, random.nextDouble() * size.height),
    ];
    canvas.drawPoints(
      PointMode.points,
      specks,
      Paint()
        ..color = (isDark ? Colors.white : BrandColors.cocoa).withValues(alpha: 0.06)
        ..strokeWidth = 1.2
        ..strokeCap = StrokeCap.round,
    );
  }

  @override
  bool shouldRepaint(_GlowPainter old) => old.strength != strength || old.isDark != isDark;
}
