<script lang="ts">
	import { onMount } from 'svelte';
	import gsap from 'gsap';
	import { asset } from '$app/paths';
	import { ArrowDown } from '@lucide/svelte';
	import { language } from '#lib/i18n/language.svelte.ts';
	import { parallax } from '#lib/animations/parallax.ts';
	import { prefersReducedMotion } from '#lib/animations/prefersReducedMotion.ts';

	let hero: HTMLElement;

	onMount(() => {
		if (prefersReducedMotion()) return;
		const context = gsap.context(() => {
			gsap.from('[data-hero-item]', {
				opacity: 0,
				y: 30,
				duration: 0.9,
				ease: 'power3.out',
				stagger: 0.12
			});
			gsap.from('[data-hero-phone]', {
				opacity: 0,
				y: 80,
				rotate: 6,
				duration: 1.2,
				ease: 'power3.out',
				stagger: 0.2,
				delay: 0.3
			});
		}, hero);
		return () => context.revert();
	});
</script>

<section
	id="top"
	bind:this={hero}
	class="relative mx-auto grid max-w-6xl items-center gap-10 px-5 pt-32 pb-20 md:grid-cols-2 md:pt-40"
>
	<div>
		<p
			data-hero-item
			class="mb-5 inline-block rounded-full bg-peach px-4 py-1.5 text-sm font-bold text-orange"
		>
			{language.text.hero.badge}
		</p>
		<h1 data-hero-item class="text-5xl leading-[1.05] font-extrabold md:text-7xl">
			{language.text.hero.title}
			<span class="highlight">{language.text.hero.highlight}</span>
		</h1>
		<p data-hero-item class="mt-6 max-w-xl text-lg opacity-80">{language.text.hero.subtitle}</p>
		<div data-hero-item class="mt-8 flex flex-wrap gap-3">
			<a
				href="#download"
				class="rounded-full bg-orange px-7 py-3 font-display text-lg font-bold text-white shadow-[0_5px_0_rgb(0_0_0/0.15)] transition-transform hover:-translate-y-1"
			>
				{language.text.hero.cta}
			</a>
			<a
				href="#features"
				class="flex items-center gap-2 rounded-full border-2 border-cocoa/15 px-6 py-3 font-bold hover:bg-peach"
			>
				{language.text.hero.more}
				<ArrowDown size={18} aria-hidden="true" />
			</a>
		</div>
	</div>

	<div class="relative mx-auto flex h-[26rem] w-full max-w-md justify-center md:h-[32rem]" aria-hidden="true">
		<div class="absolute inset-0 -z-10 m-auto h-72 w-72 rounded-full bg-sun/50 blur-2xl md:h-96 md:w-96"></div>
		<img
			data-hero-phone
			use:parallax={-40}
			src={asset('screenshots/home-yellow-light.webp')}
			alt=""
			class="absolute left-2 top-8 h-[22rem] -rotate-6 rounded-[2rem] border-4 border-white shadow-2xl md:h-[28rem]"
		/>
		<img
			data-hero-phone
			use:parallax={-90}
			src={asset('screenshots/home-yellow-dark.webp')}
			alt=""
			class="absolute top-0 right-2 h-[22rem] rotate-6 rounded-[2rem] border-4 border-white shadow-2xl md:h-[28rem]"
		/>
	</div>
</section>

<style>
	/* Marker-style underline, like the titles of the app. */
	.highlight {
		background: linear-gradient(transparent 62%, var(--color-sun) 62% 92%, transparent 92%);
		padding: 0 0.15em;
	}
</style>
