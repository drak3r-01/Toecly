<script lang="ts">
	import { BookOpen, Timer, Gauge, RotateCcw, Layers, ShieldCheck } from '@lucide/svelte';
	import { language } from '#lib/i18n/language.svelte.ts';
	import { revealOnScroll } from '#lib/animations/revealOnScroll.ts';

	// Same order as the texts in translations.ts.
	const featureIcons = [BookOpen, Timer, Gauge, RotateCcw, Layers, ShieldCheck];
	const featureColors = ['bg-amber', 'bg-coral', 'bg-teal', 'bg-sun', 'bg-orange', 'bg-teal'];
</script>

<section id="features" class="mx-auto max-w-6xl px-5 py-20">
	<h2 use:revealOnScroll class="mb-12 text-center text-4xl font-extrabold md:text-5xl">
		{language.text.features.title}
	</h2>
	<div use:revealOnScroll class="grid gap-6 sm:grid-cols-2 lg:grid-cols-3">
		{#each language.text.features.items as feature, index (index)}
			{@const FeatureIcon = featureIcons[index]}
			<article
				data-reveal-item
				class="rounded-3xl bg-white p-7 shadow-[0_6px_0_var(--color-peach)] transition-transform duration-200 hover:-translate-y-1"
			>
				<span
					class="mb-4 flex h-12 w-12 items-center justify-center rounded-2xl text-white {featureColors[index]}"
				>
					<FeatureIcon size={26} aria-hidden="true" />
				</span>
				<h3 class="mb-2 text-xl font-bold">{feature.title}</h3>
				<p class="opacity-75">{feature.text}</p>
			</article>
		{/each}
	</div>
</section>
