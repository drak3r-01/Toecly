<script lang="ts">
	import type { Attachment } from 'svelte/attachments';

	/**
	 * The leaf behind the selected option of a group, which stretches from the old option to the new one.
	 * Put it first in a positioned parent whose options carry data-leaf-spot.
	 */
	let { selected }: { selected: string | null } = $props();

	let place = $state<{ left: number; right: number; top: number; height: number } | null>(null);
	let goesRight = $state(true);

	const follow: Attachment<HTMLElement> = (leaf) => {
		const group = leaf.parentElement!;
		const option = selected === null ? null : group.querySelector<HTMLElement>(`[data-leaf-spot="${selected}"]`);
		const measure = () => {
			if (!option || option.offsetWidth === 0) return void (place = null);
			const left = option.offsetLeft;
			goesRight = left >= (place?.left ?? left);
			place = {
				left,
				right: group.clientWidth - left - option.offsetWidth,
				top: option.offsetTop,
				height: option.offsetHeight
			};
		};
		// Calls measure at once, then again when a text changes length.
		const observer = new ResizeObserver(measure);
		observer.observe(group);
		if (option) observer.observe(option);
		return () => observer.disconnect();
	};
</script>

<span
	{@attach follow}
	class={['leaf', { 'goes-right': goesRight }]}
	aria-hidden="true"
	style={place
		? `left:${place.left}px;right:${place.right}px;top:${place.top}px;height:${place.height}px`
		: 'opacity:0;left:0;right:100%'}
></span>

<style>
	/* The edge in front leaves early, the one behind catches up. */
	.leaf {
		--ahead: 0.24s cubic-bezier(0.3, 0.9, 0.4, 1.1);
		--behind: 0.5s cubic-bezier(0.4, 0.1, 0.2, 1.12);
		position: absolute;
		z-index: -1;
		background: var(--color-lime);
		border-radius: 18px 6px;
		transition:
			left var(--ahead),
			right var(--behind),
			opacity 0.2s;
	}

	.goes-right {
		transition:
			left var(--behind),
			right var(--ahead),
			opacity 0.2s;
	}
</style>
