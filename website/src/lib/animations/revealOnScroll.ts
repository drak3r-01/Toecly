import gsap from 'gsap';
import { ScrollTrigger } from 'gsap/ScrollTrigger';
import { prefersReducedMotion } from './prefersReducedMotion.ts';

interface RevealOptions {
	/** Delay in seconds before the animation starts. */
	delay?: number;
}

/**
 * Svelte action: fades and slides the element (or each child marked data-reveal-item)
 * into view when it scrolls onto the screen.
 * Usage: <div use:revealOnScroll>.
 */
export function revealOnScroll(node: HTMLElement, options: RevealOptions = {}) {
	if (prefersReducedMotion()) return;
	gsap.registerPlugin(ScrollTrigger);

	const items = node.querySelectorAll('[data-reveal-item]');
	const targets = items.length > 0 ? Array.from(items) : [node];

	const tween = gsap.from(targets, {
		opacity: 0,
		y: 40,
		duration: 0.8,
		delay: options.delay ?? 0,
		ease: 'power3.out',
		stagger: 0.12,
		scrollTrigger: { trigger: node, start: 'top 85%', once: true }
	});

	return {
		destroy() {
			tween.scrollTrigger?.kill();
			tween.kill();
		}
	};
}
