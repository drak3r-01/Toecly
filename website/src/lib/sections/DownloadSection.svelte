<script lang="ts">
	import { onMount } from 'svelte';
	import { Monitor, Smartphone } from '@lucide/svelte';
	import { sprout } from '#lib/animations/sprout.ts';
	import Chameleon from '#lib/chameleon/Chameleon.svelte';
	import { chosenSkin } from '#lib/chameleon/chosenSkin.svelte.ts';
	import JungleLeaves from '#lib/components/JungleLeaves.svelte';
	import LeafLink from '#lib/components/LeafLink.svelte';
	import LeafTitle from '#lib/components/LeafTitle.svelte';
	import { RELEASES_PAGE_URL } from '#lib/config/site.ts';
	import { language } from '#lib/i18n/language.svelte.ts';
	import { fetchLatestRelease, type LatestRelease } from '#lib/releases/latestRelease.ts';

	const text = $derived(language.text.download);

	let release = $state<LatestRelease | null>(null);
	let releaseState = $state<'loading' | 'ready' | 'unavailable'>('loading');
	let chameleon: Chameleon;

	onMount(async () => {
		release = await fetchLatestRelease();
		releaseState = release ? 'ready' : 'unavailable';
	});

	function catchButton(event: MouseEvent) {
		const box = (event.currentTarget as HTMLElement).getBoundingClientRect();
		chameleon.catchAt(box.left + 24, box.top + 24);
	}
</script>

<section id="download">
	<JungleLeaves
		leaves={[
			{ x: -14, y: 0, size: 44, turn: 20, depth: 40 },
			{ x: 72, y: -8, size: 46, turn: 150, depth: 90 },
			{ x: 60, y: 62, size: 52, turn: 200, depth: 60 }
		]}
	/>
	<div class="content">
		<div class="title"><LeafTitle text={text.title} /></div>
		<p class="subtitle" data-sprout style="--order:2" {@attach sprout}>{text.subtitle}</p>

		<div class="perch">
			<Chameleon bind:this={chameleon} skin={chosenSkin.name} gaze={{ x: 8, y: 6 }} />
			<div class="branch"></div>
		</div>

		<ul>
			{#each [{ os: text.android, icon: Smartphone, href: release?.androidUrl, color: 'action' as const }, { os: text.windows, icon: Monitor, href: release?.windowsUrl, color: 'lime' as const }] as { os, icon, href, color }, index (color)}
				<li data-sprout style="--order:{index * 2};--from-y:120px" {@attach sprout}>
					<!-- The link inside does the work; the tongue only follows the click. -->
					<!-- svelte-ignore a11y_click_events_have_key_events, a11y_no_static_element_interactions -->
					<div class="button" onclick={catchButton}>
						<LeafLink href={href ?? RELEASES_PAGE_URL} label={os.label} hint={os.hint} {icon} {color} size="large" />
					</div>
					<ol>
						{#each os.steps as step (step)}<li>{step}</li>{/each}
					</ol>
				</li>
			{/each}
		</ul>

		<p class="version" aria-live="polite">
			{#if releaseState === 'ready' && release}
				{text.latestVersion} <strong>{release.version}</strong>.
				<a href={RELEASES_PAGE_URL}>{text.allReleases}</a>
			{:else if releaseState === 'loading'}
				{text.loading}
			{:else}
				<a href={RELEASES_PAGE_URL}>{text.unavailable}</a>
			{/if}
		</p>
	</div>
</section>

<style>
	section {
		position: relative;
		overflow: clip;
		margin-top: 6rem;
		color: #fff;
		background: var(--color-jungle);
		border-radius: clamp(72px, 14vw, 200px) 22px 0 0;
	}

	.content {
		position: relative;
		display: grid;
		max-width: 80rem;
		margin-inline: auto;
		padding: 6rem 1.25rem 4rem;
	}

	.title {
		font-size: clamp(3rem, 8vw, 7.4rem);
	}

	.subtitle {
		max-width: 32rem;
		margin-top: 1rem;
		font-size: 1.25rem;
		color: var(--color-jungle-soft);
	}

	.perch {
		z-index: 2;
		width: min(58vw, 260px);
		margin-top: 2rem;
		pointer-events: none;
	}

	.branch {
		height: 20px;
		margin: -5px -12% 0 -50vw;
		background: var(--color-branch);
		border-radius: 0 14px 4px 0;
	}

	ul {
		display: grid;
		gap: 2.5rem 1.5rem;
		margin-top: 2.5rem;
	}

	.button > :global(.key) {
		width: 100%;
	}

	ol {
		display: grid;
		gap: 0.5rem;
		margin-top: 1.5rem;
		padding-left: 2.1rem;
		list-style: decimal;
		color: var(--color-jungle-soft);
	}
	ol li::marker {
		font-family: var(--font-display);
		color: var(--color-lime);
	}

	.version {
		margin-top: 3rem;
		color: var(--color-jungle-soft);
	}

	a {
		display: inline-block;
		padding-block: 0.5rem;
		font-weight: 800;
		text-decoration: underline;
		text-decoration-color: var(--color-fill);
		text-decoration-thickness: 2px;
		text-underline-offset: 5px;
	}
	a:hover {
		color: var(--color-lime);
	}

	@media (min-width: 62rem) {
		.content {
			grid-template-columns: 1fr 1.7fr;
			column-gap: 4rem;
			padding: 9rem 2rem 5rem;
		}

		.title,
		.subtitle {
			grid-column: 1 / -1;
		}

		.perch {
			align-self: start;
			width: 88%;
			margin-top: 3rem;
		}

		ul {
			grid-template-columns: 1fr 1fr;
			margin-top: 5rem;
		}

		.version {
			grid-column: 2;
		}
	}
</style>
