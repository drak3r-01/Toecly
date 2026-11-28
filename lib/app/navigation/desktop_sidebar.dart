import 'package:material_ui/material_ui.dart';

import '../../core/widgets/toecly_logo.dart';
import '../../l10n/app_localizations.dart';
import '../theme/app_theme.dart';
import 'app_destination.dart';

/// Desktop side panel: same warm liquid bubble as the phone pill bar, sliding
/// vertically behind the selected entry, with a hover highlight.
class DesktopSidebar extends StatelessWidget {
  const DesktopSidebar({super.key, required this.selectedIndex, required this.onSelected});

  final int selectedIndex;
  final ValueChanged<int> onSelected;

  static const double width = 232;
  static const double _itemHeight = 52;
  static const double _gap = 4;

  @override
  Widget build(BuildContext context) {
    final l10n = AppLocalizations.of(context);
    final scheme = Theme.of(context).colorScheme;
    final isDark = Theme.of(context).brightness == Brightness.dark;
    const destinations = AppDestination.values;

    return SafeArea(
      child: Padding(
        padding: const EdgeInsets.fromLTRB(16, 16, 0, 16),
        child: Container(
          width: width,
          padding: const EdgeInsets.all(12),
          decoration: BoxDecoration(
            color: scheme.surfaceContainerLow,
            borderRadius: BorderRadius.circular(28),
            border: Border.all(color: scheme.primary.withValues(alpha: isDark ? 0.2 : 0.14)),
            boxShadow: [
              BoxShadow(
                color: scheme.primary.withValues(alpha: isDark ? 0.12 : 0.18),
                blurRadius: 28,
                offset: const Offset(0, 10),
              ),
            ],
          ),
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.stretch,
            children: [
              Padding(
                padding: const EdgeInsets.fromLTRB(8, 8, 8, 20),
                child: Row(
                  children: [
                    const ToeclyLogo(size: 40),
                    const SizedBox(width: 10),
                    Text(
                      'Toecly',
                      style: TextStyle(
                        fontFamily: AppTheme.headingFont,
                        fontSize: 22,
                        fontWeight: FontWeight.w800,
                        color: scheme.onSurface,
                      ),
                    ),
                  ],
                ),
              ),
              SizedBox(
                height: destinations.length * (_itemHeight + _gap),
                child: Stack(
                  children: [
                    AnimatedPositioned(
                      duration: const Duration(milliseconds: 450),
                      curve: Curves.easeOutBack,
                      top: selectedIndex * (_itemHeight + _gap),
                      left: 0,
                      right: 0,
                      height: _itemHeight,
                      child: DecoratedBox(
                        decoration: BoxDecoration(
                          borderRadius: BorderRadius.circular(_itemHeight),
                          gradient: LinearGradient(
                            colors: [
                              scheme.primaryContainer,
                              scheme.primary.withValues(alpha: 0.55),
                            ],
                          ),
                        ),
                      ),
                    ),
                    Column(
                      children: [
                        for (final (i, d) in destinations.indexed)
                          Padding(
                            padding: const EdgeInsets.only(bottom: _gap),
                            child: _SidebarItem(
                              icon: i == selectedIndex ? d.selectedIcon : d.icon,
                              label: d.label(l10n),
                              selected: i == selectedIndex,
                              onTap: () => onSelected(i),
                            ),
                          ),
                      ],
                    ),
                  ],
                ),
              ),
            ],
          ),
        ),
      ),
    );
  }
}

class _SidebarItem extends StatelessWidget {
  const _SidebarItem({
    required this.icon,
    required this.label,
    required this.selected,
    required this.onTap,
  });

  final IconData icon;
  final String label;
  final bool selected;
  final VoidCallback onTap;

  @override
  Widget build(BuildContext context) {
    final scheme = Theme.of(context).colorScheme;
    return Semantics(
      button: true,
      selected: selected,
      label: label,
      excludeSemantics: true,
      child: SizedBox(
        height: DesktopSidebar._itemHeight,
        child: InkWell(
          borderRadius: BorderRadius.circular(DesktopSidebar._itemHeight),
          hoverColor: scheme.primary.withValues(alpha: 0.1),
          onTap: onTap,
          child: Padding(
            padding: const EdgeInsets.symmetric(horizontal: 18),
            child: Row(
              children: [
                Icon(icon, size: 24, color: scheme.onSurface),
                const SizedBox(width: 14),
                Expanded(
                  child: Text(
                    label,
                    maxLines: 1,
                    overflow: TextOverflow.ellipsis,
                    style: TextStyle(
                      fontSize: 15,
                      fontWeight: selected ? FontWeight.w800 : FontWeight.w600,
                      color: scheme.onSurface.withValues(alpha: selected ? 1 : 0.78),
                    ),
                  ),
                ),
              ],
            ),
          ),
        ),
      ),
    );
  }
}
