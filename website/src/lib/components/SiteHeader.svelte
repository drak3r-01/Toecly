<script lang="ts">
	import { asset } from '$app/paths';
	import { language } from '#lib/i18n/language.svelte.ts';
	import LanguageToggle from './LanguageToggle.svelte';
</script>

<header class="fixed inset-x-0 top-0 z-20 bg-cream/85 backdrop-blur-sm">
	<nav class="mx-auto flex max-w-6xl items-center justify-between px-5 py-3">
		<a href="#top" class="flex items-center gap-2 font-display text-2xl font-extrabold">
			<img src={asset('logo.svg')} alt="" class="h-9 w-9" />
			Toecly
		</a>
		<div class="flex items-center gap-5 text-sm font-semibold">
			<a href="#features" class="hidden hover:text-orange sm:inline">{language.text.nav.features}</a>
			<a href="#screenshots" class="hidden hover:text-orange sm:inline">
				{language.text.nav.screenshots}
			</a>
			<a href="#download" class="rounded-full bg-sun px-4 py-1.5 hover:bg-amber">
				{language.text.nav.download}
			</a>
			<LanguageToggle />
		</div>
	</nav>
</header>
