/// "mm:ss", or "h:mm:ss" from one hour; negative durations show as zero.
String formatClock(Duration d) {
  final total = d < Duration.zero ? Duration.zero : d;
  final minutes = (total.inMinutes % 60).toString().padLeft(2, '0');
  final seconds = (total.inSeconds % 60).toString().padLeft(2, '0');
  return total.inHours > 0 ? '${total.inHours}:$minutes:$seconds' : '$minutes:$seconds';
}
