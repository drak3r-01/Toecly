import type { Attachment } from 'svelte/attachments';
import gsap from 'gsap';
import { prefersReducedMotion } from './prefersReducedMotion.ts';
import { watchScroll } from './watchScroll.ts';

/** Moves the element from one state to another while its parent crosses the screen: a depth effect tied to the scroll. */
export function scrollMotion(from: gsap.TweenVars, to: gsap.TweenVars): Attachment<HTMLElement | SVGElement> {
	return (node) => {
		if (prefersReducedMotion()) return;
		const motion = gsap.fromTo(node, from, { ...to, duration: 1, ease: 'none', paused: true });
		const parent = node.parentElement!;
		const stopWatching = watchScroll(() => {
			const { top, height } = parent.getBoundingClientRect();
			const progress = (window.innerHeight - top) / (window.innerHeight + height);
			motion.progress(gsap.utils.clamp(0, 1, progress));
		});
		return () => {
			stopWatching();
			motion.kill();
		};
	};
}
