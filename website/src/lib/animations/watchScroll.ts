/**
 * Calls onScroll at once, then each time the page scrolls or changes size.
 * Not ScrollTrigger on purpose: it keeps a frame loop running for ever, even on a page nobody touches.
 */
export function watchScroll(onScroll: () => void): () => void {
	onScroll();
	window.addEventListener('scroll', onScroll, { passive: true });
	window.addEventListener('resize', onScroll, { passive: true });
	return () => {
		window.removeEventListener('scroll', onScroll);
		window.removeEventListener('resize', onScroll);
	};
}
