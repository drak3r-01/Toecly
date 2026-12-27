<script lang="ts">
	import { scrollMotion } from '#lib/animations/scrollMotion.ts';

	interface Leaf {
		/** Position in percent of the section; may be outside of it. */
		x: number;
		y: number;
		/** Width in vmax. */
		size: number;
		turn: number;
		/** Pixels it moves while the section crosses the screen: the nearer the leaf, the more. */
		depth: number;
	}

	let { leaves, color = 'var(--color-jungle-leaf)' }: { leaves: Leaf[]; color?: string } = $props();
</script>

<div class="leaves" aria-hidden="true">
	{#each leaves as leaf, index (index)}
		<svg
			viewBox="0 0 300 150"
			style="left:{leaf.x}%;top:{leaf.y}%;width:{leaf.size}vmax;fill:{color};rotate:{leaf.turn}deg"
			{@attach scrollMotion({ y: -leaf.depth }, { y: leaf.depth })}
		>
			<path d="M0 75C60 5 170 -20 300 20C260 120 130 170 0 75Z" />
		</svg>
	{/each}
</div>

<style>
	.leaves {
		position: absolute;
		inset: 0;
		overflow: hidden;
		border-radius: inherit;
		pointer-events: none;
	}

	svg {
		position: absolute;
		overflow: visible;
	}
</style>
