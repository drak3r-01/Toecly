import 'dart:math' as math;
import 'dart:ui' as ui;

import 'package:material_ui/material_ui.dart';

import '../../app/theme/brand_colors.dart';

/// Soft yellow / peach / coral glows on a fine paper grain, behind the app.
/// Drawn once into a bitmap (again only when the window size or the theme changes):
/// redrawing thousands of grain specks and three window-wide gradients on every
/// scrolled frame kept the GPU at full load. Never animate it: that heats the PC up.
class BrandBackground extends StatefulWidget {
  const BrandBackground({super.key});

  @override
  State<BrandBackground> createState() => _BrandBackgroundState();
}

class _BrandBackgroundState extends State<BrandBackground> {
  ui.Image? _image;
  Object? _drawnFor;

  @override
  void dispose() {
    _image?.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    final isDark = Theme.of(context).brightness == Brightness.dark;
    return LayoutBuilder(
      builder: (context, constraints) {
        final size = constraints.biggest;
        if (size.isEmpty || !size.isFinite) return const SizedBox.expand();
        if (_drawnFor != (size, isDark)) {
          final old = _image;
          // The old bitmap may still be on screen until this frame is drawn.
          if (old != null) WidgetsBinding.instance.addPostFrameCallback((_) => old.dispose());
          _image = _draw(size, isDark);
          _drawnFor = (size, isDark);
        }
        return IgnorePointer(
          child: RawImage(image: _image, width: size.width, height: size.height, fit: BoxFit.fill),
        );
      },
    );
  }

  /// Rendered at logical size: the glows are soft and the grain survives the upscale.
  static ui.Image _draw(Size size, bool isDark) {
    final recorder = ui.PictureRecorder();
    final canvas = Canvas(recorder);
    final strength = isDark ? 0.16 : 0.45;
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
    canvas.drawPoints(
      ui.PointMode.points,
      [
        for (var i = 0; i < size.width * size.height / 450; i++)
          Offset(random.nextDouble() * size.width, random.nextDouble() * size.height),
      ],
      Paint()
        ..color = (isDark ? Colors.white : BrandColors.cocoa).withValues(alpha: 0.06)
        ..strokeWidth = 1.2
        ..strokeCap = StrokeCap.round,
    );
    final picture = recorder.endRecording();
    final image = picture.toImageSync(size.width.ceil(), size.height.ceil());
    picture.dispose();
    return image;
  }
}
