import 'package:material_ui/material_ui.dart';

import 'replay_scope.dart';

/// Smooth line over [values] (each 0.0 to 1.0) with a soft fill underneath and a dot on
/// the last point. The line draws itself from left to right, again on each tab visit.
class TrendChart extends StatelessWidget {
  const TrendChart({super.key, required this.values, this.height = 120, this.color});

  final List<double> values;
  final double height;
  final Color? color;

  @override
  Widget build(BuildContext context) {
    final scheme = Theme.of(context).colorScheme;
    return TweenAnimationBuilder<double>(
      key: ValueKey(ReplayScope.of(context)),
      tween: Tween(begin: 0, end: 1),
      duration: const Duration(milliseconds: 1100),
      curve: Curves.easeOutCubic,
      builder: (context, progress, _) => CustomPaint(
        size: Size(double.infinity, height),
        painter: _TrendPainter(
          values: values,
          progress: progress,
          color: color ?? scheme.primary,
          grid: scheme.onSurface.withValues(alpha: 0.08),
        ),
      ),
    );
  }
}

class _TrendPainter extends CustomPainter {
  const _TrendPainter({
    required this.values,
    required this.progress,
    required this.color,
    required this.grid,
  });

  final List<double> values;
  final double progress;
  final Color color;
  final Color grid;

  @override
  void paint(Canvas canvas, Size size) {
    for (var i = 0; i <= 2; i++) {
      final y = size.height * i / 2;
      canvas.drawLine(Offset(0, y), Offset(size.width, y), Paint()..color = grid);
    }
    if (values.length < 2) return;

    const pad = 8.0;
    final points = [
      for (final (i, v) in values.indexed)
        Offset(
          pad + (size.width - 2 * pad) * i / (values.length - 1),
          pad + (size.height - 2 * pad) * (1 - v.clamp(0.0, 1.0)),
        ),
    ];
    final line = Path()..moveTo(points.first.dx, points.first.dy);
    for (var i = 1; i < points.length; i++) {
      final a = points[i - 1];
      final b = points[i];
      final mid = (a.dx + b.dx) / 2;
      line.cubicTo(mid, a.dy, mid, b.dy, b.dx, b.dy);
    }

    // Reveal left to right.
    canvas.save();
    // Once revealed, no clip: it would cost on every scrolled frame.
    if (progress < 1) {
      canvas.clipRect(Rect.fromLTWH(0, 0, size.width * progress, size.height));
    }
    final fill = Path.from(line)
      ..lineTo(points.last.dx, size.height)
      ..lineTo(points.first.dx, size.height)
      ..close();
    canvas.drawPath(
      fill,
      Paint()
        ..shader = LinearGradient(
          begin: Alignment.topCenter,
          end: Alignment.bottomCenter,
          colors: [color.withValues(alpha: 0.30), color.withValues(alpha: 0)],
        ).createShader(Offset.zero & size),
    );
    canvas.drawPath(
      line,
      Paint()
        ..color = color
        ..style = PaintingStyle.stroke
        ..strokeWidth = 3.5
        ..strokeCap = StrokeCap.round,
    );
    canvas.restore();

    if (progress >= 0.98) {
      canvas.drawCircle(points.last, 6, Paint()..color = color);
      canvas.drawCircle(points.last, 3, Paint()..color = Colors.white);
    }
  }

  @override
  bool shouldRepaint(_TrendPainter old) =>
      old.progress != progress || old.values != values || old.color != color;
}
