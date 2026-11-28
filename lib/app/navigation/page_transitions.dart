import 'package:go_router/go_router.dart';
import 'package:material_ui/material_ui.dart';

// The page background is shared and transparent, so two pages fading together overlap.
// Instead the old page fades out first and the new one fades in after.
const _inSecondHalf = Interval(0.4, 1, curve: Curves.easeOutCubic);

Widget _fadeOutWhenCovered(Animation<double> secondaryAnimation, Widget child) => FadeTransition(
  opacity: Tween(begin: 1.0, end: 0.0).animate(
    CurvedAnimation(parent: secondaryAnimation, curve: const Interval(0, 0.4)),
  ),
  child: child,
);

/// Fade + slight upward slide, used by every route.
CustomTransitionPage<void> fadeSlidePage({required GoRouterState state, required Widget child}) {
  return CustomTransitionPage<void>(
    key: state.pageKey,
    child: child,
    transitionDuration: const Duration(milliseconds: 300),
    transitionsBuilder: (context, animation, secondaryAnimation, child) {
      final curved = CurvedAnimation(parent: animation, curve: _inSecondHalf);
      return _fadeOutWhenCovered(
        secondaryAnimation,
        FadeTransition(
          opacity: curved,
          child: SlideTransition(
            position: Tween(begin: const Offset(0, 0.04), end: Offset.zero).animate(curved),
            child: child,
          ),
        ),
      );
    },
  );
}

/// Fade + scale up from the bottom, for screens opened from a card or a button
/// (practice, exam, review): they seem to grow out of what was tapped.
CustomTransitionPage<void> expandPage({required GoRouterState state, required Widget child}) {
  return CustomTransitionPage<void>(
    key: state.pageKey,
    child: child,
    transitionDuration: const Duration(milliseconds: 380),
    reverseTransitionDuration: const Duration(milliseconds: 260),
    transitionsBuilder: (context, animation, secondaryAnimation, child) {
      final curved = CurvedAnimation(parent: animation, curve: _inSecondHalf);
      return _fadeOutWhenCovered(
        secondaryAnimation,
        FadeTransition(
          opacity: curved,
          child: ScaleTransition(
            scale: Tween(begin: 0.92, end: 1.0).animate(curved),
            alignment: Alignment.bottomCenter,
            child: child,
          ),
        ),
      );
    },
  );
}
