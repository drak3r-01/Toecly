<script lang="ts">
	import type { Component } from 'svelte';
	import { burstLeaves } from '#lib/animations/flyingLeaves.ts';

	interface Props {
		label: string;
		href?: string;
		/** Without href it is a button. */
		onclick?: () => void;
		/** Second line, smaller. */
		hint?: string;
		icon?: Component;
		color?: 'action' | 'jungle' | 'lime' | 'card';
		size?: 'small' | 'normal' | 'large';
	}

	let { label, href, onclick, hint, icon: Icon, color = 'action', size = 'normal' }: Props = $props();

	function press(event: MouseEvent) {
		const box = (event.currentTarget as HTMLElement).getBoundingClientRect();
		burstLeaves(box.left + box.width / 2, box.top + box.height / 2, size === 'small' ? 8 : 16);
		onclick?.();
	}
</script>

{#snippet content()}
	{#if Icon}<span class="key-icon"><Icon size={size === 'large' ? 34 : 24} strokeWidth={2.5} aria-hidden="true" /></span>{/if}
	<span class="text">
		<span class="label">{label}</span>
		{#if hint}<span class="hint">{hint}</span>{/if}
	</span>
{/snippet}

{#if href}
	<a {href} class="key {color} {size}" onclick={press}>{@render content()}</a>
{:else}
	<button type="button" class="key {color} {size}" onclick={press}>{@render content()}</button>
{/if}

<style>
	.key {
		display: inline-flex;
		align-items: center;
		justify-content: center;
		gap: 0.6rem;
		min-height: 60px;
		padding: 0.5rem 1.75rem;
		font-family: var(--font-display);
		font-size: 1.4rem;
		line-height: 1.1;
		text-align: center;
		cursor: pointer;
	}

	.small {
		min-height: 44px;
		padding: 0.25rem 1.1rem;
		font-size: 1.15rem;
		border-radius: var(--leaf-small);
	}

	.large {
		justify-content: flex-start;
		gap: 1.1rem;
		min-height: 104px;
		padding: 1rem 1.75rem;
		font-size: 1.75rem;
		text-align: left;
		border-radius: var(--leaf-large);
	}

	.action {
		--key-color: var(--color-action);
		color: #fff;
	}
	.jungle {
		--key-color: var(--color-jungle-leaf);
		color: #fff;
	}
	.lime {
		--key-color: var(--color-lime);
		color: var(--color-jungle);
	}
	.card {
		--key-color: var(--color-card);
		color: var(--color-ink);
	}

	.key-icon {
		flex: none;
	}

	.label,
	.hint {
		display: block;
	}

	.hint {
		margin-top: 0.3rem;
		font-family: var(--font-body);
		font-size: 1rem;
		font-weight: 700;
	}
</style>
