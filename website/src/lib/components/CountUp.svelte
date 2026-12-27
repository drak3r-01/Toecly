<script lang="ts">
	import type { Attachment } from 'svelte/attachments';
	import gsap from 'gsap';
	import { prefersReducedMotion } from '#lib/animations/prefersReducedMotion.ts';
	import { language } from '#lib/i18n/language.svelte.ts';

	let { value }: { value: number } = $props();

	// svelte-ignore state_referenced_locally
	let shown = $state(value);
	const format = (number: number) => Math.round(number).toLocaleString(language.current);

	/** Counts from zero the first time the number is seen. */
	const count: Attachment = (node) => {
		if (prefersReducedMotion()) return;
		const counter = { value: 0 };
		const observer = new IntersectionObserver(([entry]) => {
			if (!entry!.isIntersecting) return;
			observer.disconnect();
			gsap.to(counter, { value, duration: 1.1, ease: 'power3.out', onUpdate: () => void (shown = counter.value) });
		});
		observer.observe(node);
		return () => {
			observer.disconnect();
			gsap.killTweensOf(counter);
		};
	};
</script>

<span {@attach count}>
	<span aria-hidden="true" class="tabular-nums">{format(shown)}</span>
	<span class="sr-only">{format(value)}</span>
</span>
