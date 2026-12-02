/** True when the visitor asked the system for less motion: every animation must then be skipped. */
export function prefersReducedMotion(): boolean {
	return window.matchMedia('(prefers-reduced-motion: reduce)').matches;
}
