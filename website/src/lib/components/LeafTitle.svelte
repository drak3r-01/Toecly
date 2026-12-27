<script lang="ts">
	import type { Attachment } from 'svelte/attachments';

	interface Props {
		/** Words between stars stand on a leaf: "Pick *its color*". */
		text: string;
		tag?: 'h1' | 'h2' | 'h3' | 'p';
		/** Set it to choose when the words land. By default, when the title is scrolled onto the screen. */
		isShown?: boolean;
		/** Set it to choose when the leaf grows. By default, with the words. */
		hasLeaf?: boolean;
	}

	let { text, tag = 'h2', isShown, hasLeaf = true }: Props = $props();

	const parts = $derived(
		text.split('*').map((part, index) => ({ isMarked: index % 2 === 1, words: part.trim().split(/ +/).filter(Boolean) }))
	);
	/** How many words come before each part. */
	const starts = $derived(parts.map((_, index) => parts.slice(0, index).reduce((sum, part) => sum + part.words.length, 0)));

	let isSeen = $state(false);
	const watch: Attachment = (node) => {
		const observer = new IntersectionObserver(
			([entry]) => {
				if (!entry!.isIntersecting) return;
				isSeen = true;
				observer.disconnect();
			},
			{ rootMargin: '0px 0px -15% 0px' }
		);
		observer.observe(node);
		return () => observer.disconnect();
	};
</script>

{#snippet word(text: string, order: number)}<span class="word" style="--order:{order};--tilt:{order % 2 ? 7 : -7}deg">{text}</span
	>{' '}{/snippet}

<svelte:element this={tag} class={['title', { shown: isShown ?? isSeen }]} {@attach watch}>
	{#each parts as part, index (index)}
		{#if part.isMarked}
			<span class={['mark', { leafless: !hasLeaf }]} style="--order:{starts[index]}" data-mark>
				{#each part.words as text, offset (offset)}{@render word(text, starts[index]! + offset)}{/each}
			</span>{' '}
		{:else}
			{#each part.words as text, offset (offset)}{@render word(text, starts[index]! + offset)}{/each}
		{/if}
	{/each}
</svelte:element>

<style>
	.title {
		line-height: 1.04;
	}

	.word {
		display: inline-block;
	}

	.mark {
		position: relative;
		z-index: 0;
		display: inline-block;
		margin-left: -0.04em;
		padding: 0.02em 0.2em 0.16em;
		color: var(--mark-text, var(--color-jungle));
		transition: color 0.1s 0.08s;
	}
	@media (min-width: 62rem) {
		.mark {
			white-space: nowrap;
		}
	}

	.mark::before {
		content: '';
		position: absolute;
		z-index: -1;
		inset: 0;
		background: var(--mark, var(--color-lime));
		border-radius: 0.42em 0.12em;
	}

	.leafless {
		color: inherit;
	}
	.leafless::before {
		opacity: 0;
	}

	/* The words land one after the other, then the leaf unfolds behind the marked ones. */
	:global(.is-lively) .word {
		opacity: 0;
		transform: translateY(0.7em) rotate(var(--tilt)) scale(0.7);
	}
	:global(.is-lively) .shown .word {
		opacity: 1;
		transform: none;
		transition:
			opacity 0.15s calc(var(--order) * 60ms),
			transform var(--bounce) calc(var(--order) * 60ms);
	}
	:global(.is-lively) .mark::before {
		transform: scale(0, 0.5) rotate(-6deg);
		transform-origin: 0 100%;
	}
	:global(.is-lively) .shown .mark:not(.leafless)::before {
		transform: none;
		transition: transform var(--sprout) calc(var(--order) * 60ms + 40ms);
	}
</style>
