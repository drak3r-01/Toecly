<script lang="ts">
	import { asset } from '$app/paths';
	import { language } from '#lib/i18n/language.svelte.ts';
	import { revealOnScroll } from '#lib/animations/revealOnScroll.ts';

	// Home screen with each accent colour of the app.
	const screenshots = [
		'screenshots/home-yellow-light.webp',
		'screenshots/home-bordeaux-light.webp',
		'screenshots/home-blue-light.webp',
		'screenshots/home-violet-light.webp',
		'screenshots/home-green-dark.webp',
		'screenshots/home-yellow-dark.webp'
	] as const;
</script>

<section id="screenshots" class="bg-peach/60 py-20">
	<div class="mx-auto max-w-6xl px-5">
		<div use:revealOnScroll class="mb-12 text-center">
			<h2 class="text-4xl font-extrabold md:text-5xl">{language.text.screenshots.title}</h2>
			<p class="mt-3 text-lg opacity-75">{language.text.screenshots.subtitle}</p>
		</div>
		<div use:revealOnScroll class="flex snap-x gap-5 overflow-x-auto px-1 pb-6 md:justify-center">
			{#each screenshots as name (name)}
				<img
					data-reveal-item
					src={asset(name)}
					alt=""
					loading="lazy"
					class="h-96 shrink-0 snap-center rounded-[1.75rem] border-4 border-white shadow-xl md:h-80"
				/>
			{/each}
		</div>
	</div>
</section>
