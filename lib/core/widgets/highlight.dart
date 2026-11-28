import 'package:material_ui/material_ui.dart';

import '../../app/theme/app_accent.dart';

/// A hand-drawn highlighter stroke under the lower half of [child], like in a
/// revision notebook. Painted once, no animation.
class Highlight extends StatelessWidget {
  const Highlight({super.key, required this.child, this.color});

  final Widget child;
  final Color? color;

  @override
  Widget build(BuildContext context) {
    final isDark = Theme.of(context).brightness == Brightness.dark;
    return CustomPaint(
      painter: _MarkerPainter(
        color ?? AccentColors.of(context).soft.withValues(alpha: isDark ? 0.35 : 0.7),
      ),
      child: child,
    );
  }
}

class _MarkerPainter extends CustomPainter {
  const _MarkerPainter(this.color);

  final Color color;

  @override
  void paint(Canvas canvas, Size size) {
    final w = size.width;
    final h = size.height;
    // Slightly tilted and uneven, as if drawn by hand.
    final stroke = Path()
      ..moveTo(-4, h * 0.6)
      ..quadraticBezierTo(w * 0.5, h * 0.5, w + 4, h * 0.54)
      ..lineTo(w + 2, h * 0.9)
      ..quadraticBezierTo(w * 0.5, h * 0.98, -2, h * 0.94)
      ..close();
    canvas.drawPath(
      stroke,
      Paint()
        ..color = color
        ..style = PaintingStyle.fill,
    );
  }

  @override
  bool shouldRepaint(_MarkerPainter old) => old.color != color;
}
