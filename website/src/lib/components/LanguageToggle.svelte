<script lang="ts">
	import { language } from '#lib/i18n/language.svelte.ts';
	import type { Language } from '#lib/i18n/translations.ts';
	import SlidingLeaf from './SlidingLeaf.svelte';

	const options: { code: Language; name: string }[] = [
		{ code: 'fr', name: 'Français' },
		{ code: 'en', name: 'English' }
	];
</script>

<div class="group" role="group" aria-label={language.text.header.language}>
	<SlidingLeaf selected={language.current} />
	{#each options as { code, name } (code)}
		<button
			type="button"
			lang={code}
			data-leaf-spot={code}
			aria-label={name}
			aria-pressed={language.current === code}
			onclick={() => language.set(code)}>{code.toUpperCase()}</button
		>
	{/each}
</div>

<style>
	.group {
		position: relative;
		z-index: 0;
		display: flex;
		background: var(--color-muted);
		border-radius: 18px 6px;
	}

	button {
		min-width: 40px;
		height: 44px;
		font-weight: 800;
		cursor: pointer;
		transition: color 0.2s;
	}

	button[aria-pressed='true'] {
		color: var(--color-jungle);
	}
</style>
