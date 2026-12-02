<script lang="ts">
	import '../app.css';
	import { onMount } from 'svelte';
	import { startSmoothScroll } from '#lib/animations/smoothScroll.ts';
	import { language } from '#lib/i18n/language.svelte.ts';

	let { children } = $props();

	onMount(() => {
		language.restore();
		return startSmoothScroll();
	});
</script>

<svelte:head>
	<title>Toecly</title>
	<meta
		name="description"
		content="Toecly : entraîne-toi au TOEIC Reading hors ligne sur Android et Windows."
	/>
</svelte:head>

{@render children()}
