<script lang="ts">
	import { onMount } from 'svelte';
	import { Download } from '@lucide/svelte';
	import { watchScroll } from '#lib/animations/watchScroll.ts';
	import ChameleonHead from '#lib/chameleon/ChameleonHead.svelte';
	import { chosenSkin } from '#lib/chameleon/chosenSkin.svelte.ts';
	import { language } from '#lib/i18n/language.svelte.ts';
	import LanguageToggle from './LanguageToggle.svelte';
	import LeafLink from './LeafLink.svelte';
	import SlidingLeaf from './SlidingLeaf.svelte';
	import Wordmark from './Wordmark.svelte';

	const links = $derived(
		(['try', 'app', 'questions', 'colors', 'windows'] as const).map((id) => ({ id, label: language.text.header[id] }))
	);

	let currentSection = $state<string | null>(null);
	let walker: HTMLElement;
	let head: HTMLElement;

	onMount(() => {
		// The section crossing the middle of the window is the current one.
		const observer = new IntersectionObserver(
			(entries) => {
				for (const { target, isIntersecting } of entries) {
					if (isIntersecting) currentSection = target.id;
					else if (currentSection === target.id) currentSection = null;
				}
			},
			{ rootMargin: '-49% 0px -50% 0px' }
		);
		links.forEach(({ id }) => observer.observe(document.getElementById(id)!));

		const stopWatching = watchScroll(() => {
			const progress = window.scrollY / (document.documentElement.scrollHeight - window.innerHeight);
			walker.style.transform = `translateX(${(progress - 1) * 96}%)`;
			head.style.transform = `rotate(${Math.sin(progress * 160) * 7}deg)`;
		});
		return () => {
			observer.disconnect();
			stopWatching();
		};
	});
</script>

<header>
	<div class="bar">
		<a href="#top" class="logo" aria-label={language.text.header.home}><Wordmark /></a>
		<nav aria-label={language.text.header.menu}>
			<SlidingLeaf selected={currentSection} />
			{#each links as { id, label } (id)}
				<a href="#{id}" data-leaf-spot={id} aria-current={currentSection === id ? 'location' : undefined}>{label}</a>
			{/each}
		</nav>
		<LanguageToggle />
		<div class="download"><LeafLink href="#download" label={language.text.header.download} icon={Download} size="small" /></div>

		<!-- Like the top of a session in the app: the chameleon walks along its branch as the page goes by. -->
		<div class="track" aria-hidden="true">
			<div class="walker" bind:this={walker}>
				<div class="head" bind:this={head}><ChameleonHead skin={chosenSkin.name} /></div>
			</div>
		</div>
	</div>
</header>

<style>
	header {
		position: fixed;
		z-index: 40;
		inset: 0.75rem 0.75rem auto;
	}

	.bar {
		position: relative;
		display: flex;
		align-items: center;
		gap: 0.75rem;
		max-width: 76rem;
		margin-inline: auto;
		padding: 0.6rem 0.75rem 0.85rem 1.4rem;
		background: var(--color-card);
		border-radius: 30px 10px 10px 10px;
	}

	.logo {
		display: block;
		width: 6.6rem;
		margin-right: auto;
	}

	nav {
		position: relative;
		z-index: 0;
		display: none;
	}

	nav a {
		padding: 0.6rem 0.9rem;
		font-weight: 800;
		transition: color 0.2s;
	}

	nav a[aria-current] {
		color: var(--color-jungle);
	}

	@media (hover: hover) {
		nav a:not([aria-current]):hover {
			text-decoration: underline;
			text-decoration-thickness: 3px;
			text-underline-offset: 5px;
			text-decoration-color: var(--color-fill);
		}
	}

	@media (min-width: 62rem) {
		nav {
			display: flex;
		}
	}

	/* From here there is room for a bigger head, which starts after the logo. */
	@media (min-width: 62rem) {
		.bar > .track {
			left: 9.5rem;
			border-radius: 7px 0 10px 7px;
		}
		.track .head {
			right: -14px;
			width: 34px;
		}
	}

	@media (max-width: 26rem) {
		.download :global(.key-icon) {
			display: none;
		}
	}

	/* The head passes behind everything else. */
	.logo,
	.bar > :global(.group),
	.download {
		position: relative;
		z-index: 1;
	}
	nav {
		z-index: 1;
	}

	.track {
		position: absolute;
		inset: auto 0 0;
		height: 7px;
		overflow-x: clip;
		background: var(--color-muted);
		border-radius: 0 0 10px 10px;
	}

	.walker {
		height: 100%;
		transform: translateX(-96%);
		background: var(--color-branch);
		border-radius: 7px;
	}

	.head {
		position: absolute;
		right: -10px;
		bottom: 0;
		width: 24px;
		overflow: hidden;
		border-radius: 0 0 10px 0;
		transform-origin: 40% 100%;
	}
</style>
