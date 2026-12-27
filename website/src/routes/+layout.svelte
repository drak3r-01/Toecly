<script lang="ts">
	import '../app.css';
	import { onMount } from 'svelte';
	import { startSmoothScroll } from '#lib/animations/smoothScroll.ts';
	import { SITE_URL } from '#lib/config/site.ts';
	import { language } from '#lib/i18n/language.svelte.ts';

	let { children } = $props();

	onMount(() => {
		document.documentElement.classList.add('has-started');
		language.restore();
		return startSmoothScroll();
	});
</script>

<svelte:head>
	<title>{language.text.meta.title}</title>
	<meta name="description" content={language.text.meta.description} />
	<link rel="canonical" href="{SITE_URL}/" />
	<meta property="og:type" content="website" />
	<meta property="og:url" content="{SITE_URL}/" />
	<meta property="og:title" content={language.text.meta.title} />
	<meta property="og:description" content={language.text.meta.description} />
	<!-- Social networks only accept a full address. -->
	<meta property="og:image" content="{SITE_URL}/social-card.jpg" />
	<meta property="og:image:width" content="1200" />
	<meta property="og:image:height" content="630" />
	<meta name="twitter:card" content="summary_large_image" />
</svelte:head>

{@render children()}
