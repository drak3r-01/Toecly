<script lang="ts">
	import { REPOSITORY_URL } from '#lib/config/site.ts';
	import { language } from '#lib/i18n/language.svelte.ts';
</script>

<footer class="bg-cocoa py-10 text-center text-sm text-cream">
	<p class="font-display text-lg font-bold">{language.text.footer.tagline}</p>
	<p class="mt-2 opacity-70">
		<a class="underline hover:text-sun" href={REPOSITORY_URL}>{language.text.footer.source}</a>
	</p>
</footer>
