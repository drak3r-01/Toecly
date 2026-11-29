import 'package:go_router/go_router.dart';
import 'package:material_ui/material_ui.dart';

import '../../core/layout/desktop.dart';
import '../../core/widgets/replay_scope.dart';
import '../../core/widgets/toecly_logo.dart';
import '../../l10n/app_localizations.dart';
import 'app_destination.dart';
import 'desktop_sidebar.dart';
import 'floating_nav_bar.dart';

/// Common frame: floating pill bar at the bottom on phones,
/// side panel/rail on wide landscape screens (PC, landscape tablet).
class ResponsiveShell extends StatefulWidget {
  const ResponsiveShell({super.key, required this.navigationShell});

  final StatefulNavigationShell navigationShell;

  /// Width from which the bottom bar becomes a side rail.
  static const double wideLayoutMinWidth = 600;

  @override
  State<ResponsiveShell> createState() => _ResponsiveShellState();
}

class _ResponsiveShellState extends State<ResponsiveShell> {
  StatefulNavigationShell get navigationShell => widget.navigationShell;

  /// Bumped on each tab change so the bars and gauges of the new tab replay.
  int _epoch = 0;

  @override
  void didUpdateWidget(ResponsiveShell oldWidget) {
    super.didUpdateWidget(oldWidget);
    if (oldWidget.navigationShell.currentIndex != widget.navigationShell.currentIndex) {
      _epoch++;
    }
  }

  void _goToDestination(int index) => navigationShell.goBranch(
    index,
    // Tapping the active tab again goes back to its root.
    initialLocation: index == navigationShell.currentIndex,
  );

  @override
  Widget build(BuildContext context) => ReplayScope(epoch: _epoch, child: _frame(context));

  Widget _frame(BuildContext context) {
    final l10n = AppLocalizations.of(context);
    final size = MediaQuery.sizeOf(context);
    // A portrait tablet keeps the bottom bar; desktop windows always use the side panel.
    final isWide =
        size.width >= ResponsiveShell.wideLayoutMinWidth &&
        (size.width > size.height || isDesktop(context));
    final selectedIndex = navigationShell.currentIndex;

    if (isDesktop(context) && isWide) {
      return Scaffold(
        body: Row(
          children: [
            DesktopSidebar(selectedIndex: selectedIndex, onSelected: _goToDestination),
            Expanded(child: navigationShell),
          ],
        ),
      );
    }

    if (isWide) {
      return Scaffold(
        body: Row(
          children: [
            NavigationRail(
              selectedIndex: selectedIndex,
              onDestinationSelected: _goToDestination,
              labelType: NavigationRailLabelType.all,
              leading: const Padding(
                padding: EdgeInsets.symmetric(vertical: 16),
                child: ToeclyLogo(size: 48),
              ),
              destinations: [
                for (final d in AppDestination.values)
                  NavigationRailDestination(
                    icon: Icon(d.icon),
                    selectedIcon: Icon(d.selectedIcon),
                    label: Text(d.label(l10n)),
                  ),
              ],
            ),
            const VerticalDivider(width: 1),
            Expanded(child: navigationShell),
          ],
        ),
      );
    }

    return Scaffold(
      body: navigationShell,
      bottomNavigationBar: FloatingNavBar(
        selectedIndex: selectedIndex,
        onSelected: _goToDestination,
      ),
    );
  }
}
