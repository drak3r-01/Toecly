<script lang="ts">
	import { language } from '#lib/i18n/language.svelte.ts';
</script>

<button
	type="button"
	onclick={() => language.toggle()}
	class="rounded-full border-2 border-cocoa/15 px-3 py-1 text-sm font-bold uppercase transition-colors hover:bg-peach"
	aria-label={language.current === 'fr' ? 'Switch to English' : 'Passer en français'}
>
	{language.current === 'fr' ? 'EN' : 'FR'}
</button>
