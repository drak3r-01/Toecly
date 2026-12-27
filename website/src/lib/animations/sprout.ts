import type { Attachment } from 'svelte/attachments';

let observer: IntersectionObserver | undefined;

function observe(node: HTMLElement) {
	observer ??= new IntersectionObserver(
		(entries) => {
			for (const entry of entries) {
				if (!entry.isIntersecting) continue;
				(entry.target as HTMLElement).dataset.sprout = 'grown';
				observer!.unobserve(entry.target);
			}
		},
		{ rootMargin: '0px 0px -7% 0px' }
	);
	observer.observe(node);
}

/**
 * Grows the element into place once, the first time it is scrolled onto the screen.
 * The element needs the data-sprout attribute; --order, --from-x, --from-y and --from-turn tune it (app.css).
 */
export const sprout: Attachment<HTMLElement> = (node) => {
	observe(node);
	return () => observer?.unobserve(node);
};
