import 'package:material_ui/material_ui.dart';

import '../../core/layout/desktop.dart';

/// Placeholder blocks with a soft light sweeping over them, shown while content loads.
class Skeleton extends StatefulWidget {
  const Skeleton({super.key, this.lines = 3, this.height = 120});

  /// Number of text-like bars under the main block.
  final int lines;
  final double height;

  @override
  State<Skeleton> createState() => _SkeletonState();
}

class _SkeletonState extends State<Skeleton> with SingleTickerProviderStateMixin {
  late final AnimationController _controller = AnimationController(
    vsync: this,
    duration: const Duration(milliseconds: 1400),
  )..repeat();

  @override
  void dispose() {
    _controller.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    final base = Theme.of(context).colorScheme.surfaceContainerHighest;
    final light = Theme.of(context).colorScheme.surfaceContainerLow;
    Widget block(double height, [double widthFactor = 1]) => FractionallySizedBox(
      widthFactor: widthFactor,
      child: Container(
        height: height,
        decoration: BoxDecoration(borderRadius: BorderRadius.circular(16), color: Colors.white),
      ),
    );

    return Center(
      child: ConstrainedBox(
        constraints: BoxConstraints(maxWidth: contentWidth(context, 600)),
        child: Padding(
          padding: const EdgeInsets.all(24),
          child: AnimatedBuilder(
            animation: _controller,
            builder: (context, child) => ShaderMask(
              blendMode: BlendMode.srcATop,
              shaderCallback: (rect) => LinearGradient(
                colors: [base, light, base],
                stops: const [0.25, 0.5, 0.75],
                begin: Alignment(-1.5 + 3 * _controller.value, 0),
                end: Alignment(-0.5 + 3 * _controller.value, 0),
              ).createShader(rect),
              child: child,
            ),
            child: Column(
              mainAxisSize: MainAxisSize.min,
              crossAxisAlignment: CrossAxisAlignment.stretch,
              children: [
                block(widget.height),
                for (var i = 0; i < widget.lines; i++) ...[
                  const SizedBox(height: 14),
                  block(18, i.isOdd ? 0.7 : 1),
                ],
              ],
            ),
          ),
        ),
      ),
    );
  }
}
