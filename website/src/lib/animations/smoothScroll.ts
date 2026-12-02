import Lenis from 'lenis';
import gsap from 'gsap';
import { ScrollTrigger } from 'gsap/ScrollTrigger';
import { prefersReducedMotion } from './prefersReducedMotion.ts';

/**
 * Starts Lenis smooth scrolling and keeps GSAP ScrollTrigger in sync with it.
 * Returns a cleanup function. Does nothing when reduced motion is requested.
 */
export function startSmoothScroll(): () => void {
	gsap.registerPlugin(ScrollTrigger);
	if (prefersReducedMotion()) return () => {};

	const lenis = new Lenis();
	lenis.on('scroll', ScrollTrigger.update);

	const onTick = (time: number) => lenis.raf(time * 1000);
	gsap.ticker.add(onTick);
	gsap.ticker.lagSmoothing(0);

	return () => {
		gsap.ticker.remove(onTick);
		lenis.destroy();
	};
}
