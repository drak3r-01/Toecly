import 'package:material_ui/material_ui.dart';

import '../../app/theme/brand_colors.dart';
import 'replay_scope.dart';

/// Small friendly illustration for empty states: a soft disc with orbiting dots and an
/// icon that pops in. Plays again each time the user arrives on a tab (see [ReplayScope]).
class EmptyIllustration extends StatelessWidget {
  const EmptyIllustration({super.key, required this.icon, this.size = 96});

  final IconData icon;
  final double size;

  @override
  Widget build(BuildContext context) {
    final scheme = Theme.of(context).colorScheme;
    return TweenAnimationBuilder<double>(
      key: ValueKey(ReplayScope.of(context)),
      tween: Tween(begin: 0, end: 1),
      duration: const Duration(milliseconds: 900),
      curve: Curves.elasticOut,
      builder: (context, t, _) => SizedBox.square(
        dimension: size,
        child: Stack(
          alignment: Alignment.center,
          clipBehavior: Clip.none,
          children: [
            Transform.scale(
              scale: t.clamp(0.0, 1.2),
              child: Container(
                width: size * 0.8,
                height: size * 0.8,
                decoration: BoxDecoration(
                  shape: BoxShape.circle,
                  gradient: RadialGradient(
                    colors: [BrandColors.sun.withValues(alpha: 0.7), scheme.primaryContainer],
                  ),
                ),
                child: Icon(icon, size: size * 0.4, color: scheme.primary),
              ),
            ),
            _dot(size * 0.45, -size * 0.35, 10, BrandColors.coral, t),
            _dot(-size * 0.5, size * 0.1, 7, BrandColors.teal, t),
            _dot(size * 0.4, size * 0.4, 8, BrandColors.amber, t),
          ],
        ),
      ),
    );
  }

  Widget _dot(double dx, double dy, double diameter, Color color, double t) => Transform.translate(
    offset: Offset(dx * t, dy * t),
    child: Opacity(
      opacity: t.clamp(0.0, 1.0),
      child: Container(
        width: diameter,
        height: diameter,
        decoration: BoxDecoration(shape: BoxShape.circle, color: color),
      ),
    ),
  );
}
