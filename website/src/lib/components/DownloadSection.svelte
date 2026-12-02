<script lang="ts">
	import { onMount } from 'svelte';
	import { Smartphone, Monitor } from '@lucide/svelte';
	import { RELEASES_PAGE_URL } from '#lib/config/site.ts';
	import { language } from '#lib/i18n/language.svelte.ts';
	import { revealOnScroll } from '#lib/animations/revealOnScroll.ts';
	import { fetchLatestRelease, type LatestRelease } from '#lib/releases/latestRelease.ts';
	import DownloadButton from './DownloadButton.svelte';

	type ReleaseState = 'loading' | 'ready' | 'unavailable';

	let release = $state<LatestRelease | null>(null);
	let releaseState = $state<ReleaseState>('loading');

	onMount(async () => {
		release = await fetchLatestRelease();
		releaseState = release ? 'ready' : 'unavailable';
	});
</script>

<section id="download" class="mx-auto max-w-4xl px-5 py-24 text-center">
	<div use:revealOnScroll>
		<h2 class="text-4xl font-extrabold md:text-5xl">{language.text.download.title}</h2>
		<p class="mt-3 text-lg opacity-75">{language.text.download.subtitle}</p>

		<div class="mt-10 grid gap-5 md:grid-cols-2">
			<DownloadButton
				label={language.text.download.android}
				hint={language.text.download.androidHint}
				href={release?.androidUrl ?? RELEASES_PAGE_URL}
				icon={Smartphone}
				colorClasses="bg-teal text-white"
			/>
			<DownloadButton
				label={language.text.download.windows}
				hint={language.text.download.windowsHint}
				href={release?.windowsUrl ?? RELEASES_PAGE_URL}
				icon={Monitor}
				colorClasses="bg-amber text-cocoa"
			/>
		</div>

		<p class="mt-8 text-sm opacity-70" aria-live="polite">
			{#if releaseState === 'ready' && release}
				{language.text.download.latestVersion} : <strong>{release.version}</strong> ·
				<a class="underline hover:text-orange" href={RELEASES_PAGE_URL}>
					{language.text.download.allReleases}
				</a>
			{:else if releaseState === 'loading'}
				{language.text.download.loading}
			{:else}
				<a class="underline hover:text-orange" href={RELEASES_PAGE_URL}>
					{language.text.download.unavailable}
				</a>
			{/if}
		</p>
	</div>
</section>
