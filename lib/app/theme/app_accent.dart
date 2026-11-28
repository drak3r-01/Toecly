import 'package:material_ui/material_ui.dart';

import 'brand_colors.dart';

/// Accent colors the user can pick in the settings. Yellow is the original brand look;
/// the others are soft pastel versions built from a hue, so none of them burns.
enum AppAccent {
  yellow(null),
  bordeaux(350, depth: 0.1),
  pink(335),
  violet(265),
  blue(210),
  green(145);

  const AppAccent(this.hue, {this.depth = 0});

  /// `null` for the original yellow, which keeps its hand-picked colors.
  final double? hue;

  /// Lightness taken off, for the deeper wine red.
  final double depth;

  Color _hsl(double s, double l) =>
      HSLColor.fromAHSL(1, hue!, s, (l - depth).clamp(0, 1)).toColor();

  /// Swatch shown in the picker.
  Color get swatch => hue == null ? BrandColors.sun : _hsl(0.75, 0.68);

  Color primary(bool dark) => hue == null
      ? (dark ? const Color(0xFFFFB454) : const Color(0xFFF28A0F))
      : _hsl(0.72, dark ? 0.72 : 0.62);

  Color container(bool dark) => hue == null
      ? (dark ? const Color(0xFF5A3A1E) : BrandColors.peach)
      : _hsl(dark ? 0.3 : 0.8, dark ? 0.22 : 0.9);

  Color onContainer(bool dark) => hue == null
      ? (dark ? const Color(0xFFFFE3C4) : const Color(0xFF4A2A06))
      : _hsl(dark ? 0.8 : 0.6, dark ? 0.9 : 0.18);

  /// Highlighter / glow tint (the old `sun`) and its stronger sibling (the old `amber`).
  AccentColors colors() => AccentColors(
    soft: hue == null ? BrandColors.sun : _hsl(0.85, 0.7),
    strong: hue == null ? BrandColors.amber : _hsl(0.8, 0.6),
    cream: hue == null ? const Color(0xFFFFF3E1) : _hsl(0.6, 0.96),
  );
}

/// The accent tints that widgets use outside the [ColorScheme].
@immutable
class AccentColors extends ThemeExtension<AccentColors> {
  const AccentColors({required this.soft, required this.strong, required this.cream});

  final Color soft;
  final Color strong;

  /// Very light tint for the hero card gradient.
  final Color cream;

  static const AccentColors yellow = AccentColors(
    soft: BrandColors.sun,
    strong: BrandColors.amber,
    cream: Color(0xFFFFF3E1),
  );

  static AccentColors of(BuildContext context) =>
      Theme.of(context).extension<AccentColors>() ?? yellow;

  @override
  AccentColors copyWith({Color? soft, Color? strong, Color? cream}) => AccentColors(
    soft: soft ?? this.soft,
    strong: strong ?? this.strong,
    cream: cream ?? this.cream,
  );

  @override
  AccentColors lerp(AccentColors? other, double t) => other == null
      ? this
      : AccentColors(
          soft: Color.lerp(soft, other.soft, t)!,
          strong: Color.lerp(strong, other.strong, t)!,
          cream: Color.lerp(cream, other.cream, t)!,
        );
}
