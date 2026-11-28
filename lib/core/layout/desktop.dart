import 'package:material_ui/material_ui.dart';

/// True on Windows, macOS and Linux (never on Android/iOS, whose look is unchanged).
bool isDesktop(BuildContext context) => switch (Theme.of(context).platform) {
  TargetPlatform.windows || TargetPlatform.macOS || TargetPlatform.linux => true,
  _ => false,
};

/// Max content width of a screen: wider on desktop, [base] on mobile.
double contentWidth(BuildContext context, double base) => isDesktop(context) ? base * 1.5 : base;
