import Lenis from 'lenis';
import { prefersReducedMotion } from './prefersReducedMotion.ts';

/**
 * Starts Lenis smooth scrolling. Its frame loop only runs while the page scrolls: an idle page must not draw.
 * Returns a cleanup function. Does nothing when reduced motion is requested.
 */
export function startSmoothScroll(): () => void {
	if (prefersReducedMotion()) return () => {};

	const lenis = new Lenis({ anchors: true });
	let frame = 0;
	let stopAt = 0;
	const loop = (time: number) => {
		lenis.raf(time);
		if (lenis.isScrolling) stopAt = time + 500;
		frame = time < stopAt ? requestAnimationFrame(loop) : 0;
	};
	const wake = () => {
		stopAt = performance.now() + 500;
		if (!frame) frame = requestAnimationFrame(loop);
	};
	const signs = ['wheel', 'touchmove', 'keydown', 'click', 'scroll', 'resize'];
	signs.forEach((sign) => window.addEventListener(sign, wake, { passive: true }));

	return () => {
		signs.forEach((sign) => window.removeEventListener(sign, wake));
		cancelAnimationFrame(frame);
		lenis.destroy();
	};
}
