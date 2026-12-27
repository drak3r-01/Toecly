<script lang="ts">
	import { resolve } from '$app/paths';
	import { House } from '@lucide/svelte';
	import Chameleon from '#lib/chameleon/Chameleon.svelte';
	import LeafLink from '#lib/components/LeafLink.svelte';
	import LeafTitle from '#lib/components/LeafTitle.svelte';
	import { language } from '#lib/i18n/language.svelte.ts';
</script>

<main class="mx-auto grid min-h-svh max-w-md content-center gap-8 px-6 text-center">
	<div>
		<Chameleon skin="coral" mood="sad" gaze={{ x: -4, y: 9 }} />
		<div class="-mt-2 h-5 rounded-sm bg-branch"></div>
	</div>
	<div class="text-5xl"><LeafTitle tag="h1" text={language.text.notFound.title} /></div>
	<div><LeafLink href={resolve('/')} label={language.text.notFound.home} icon={House} /></div>
</main>
