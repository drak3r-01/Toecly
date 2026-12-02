import gsap from 'gsap';
import { ScrollTrigger } from 'gsap/ScrollTrigger';
import { prefersReducedMotion } from './prefersReducedMotion.ts';

/**
 * Svelte action: moves the element vertically while the page scrolls, for a depth effect.
 * `distance` is in pixels (negative moves up). Usage: <img use:parallax={-60}>.
 */
export function parallax(node: HTMLElement, distance: number) {
	if (prefersReducedMotion()) return;
	gsap.registerPlugin(ScrollTrigger);

	const tween = gsap.to(node, {
		y: distance,
		ease: 'none',
		scrollTrigger: { trigger: node, start: 'top bottom', end: 'bottom top', scrub: true }
	});

	return {
		destroy() {
			tween.scrollTrigger?.kill();
			tween.kill();
		}
	};
}
