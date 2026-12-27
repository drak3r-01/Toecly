<script lang="ts">
	import { onMount } from 'svelte';
	import gsap from 'gsap';
	import { asset } from '$app/paths';
	import { Download, Hand } from '@lucide/svelte';
	import { burstLeaves } from '#lib/animations/flyingLeaves.ts';
	import { prefersReducedMotion } from '#lib/animations/prefersReducedMotion.ts';
	import { scrollMotion } from '#lib/animations/scrollMotion.ts';
	import { sprout } from '#lib/animations/sprout.ts';
	import Chameleon from '#lib/chameleon/Chameleon.svelte';
	import { chosenSkin } from '#lib/chameleon/chosenSkin.svelte.ts';
	import JungleLeaves from '#lib/components/JungleLeaves.svelte';
	import LeafLink from '#lib/components/LeafLink.svelte';
	import LeafTitle from '#lib/components/LeafTitle.svelte';
	import PhoneFrame from '#lib/components/PhoneFrame.svelte';
	import { language } from '#lib/i18n/language.svelte.ts';

	let chameleon: Chameleon;
	let perch: HTMLElement;
	let title: HTMLElement;
	/** The word of the title becomes a leaf once the tongue has touched it. */
	let isCaught = $state(true);

	/** The opening of the app: it walks in on its branch, then its tongue shoots at the title. */
	onMount(() => {
		if (prefersReducedMotion()) return;
		isCaught = false;
		const walkIn = gsap.fromTo(
			perch,
			{ x: () => -perch.getBoundingClientRect().right - 40 },
			{ x: 0, duration: 1, delay: 0.25, ease: 'power2.out', onComplete: catchTitle }
		);
		const walking = gsap.delayedCall(0.25, () => chameleon.walk(6, 1));
		return () => {
			walkIn.kill();
			walking.kill();
		};
	});

	function catchTitle() {
		const word = title.querySelector('[data-mark]')!.getBoundingClientRect();
		const mouth = perch.getBoundingClientRect();
		// Beside the word on a wide screen, above it on a phone: it touches the nearest side.
		const isBeside = word.left > mouth.left + mouth.width * 0.7;
		const x = isBeside ? word.left + 14 : Math.min(word.right - 30, mouth.right + 12);
		const y = isBeside ? word.top + word.height * 0.6 : word.top + 12;
		chameleon.catchAt(x, y, () => {
			isCaught = true;
			burstLeaves(x, y, 18);
		});
	}
</script>

<section id="top">
	<JungleLeaves
		leaves={[
			{ x: -12, y: -4, size: 46, turn: 18, depth: 40 },
			{ x: 70, y: -6, size: 48, turn: 150, depth: 90 },
			{ x: -10, y: 62, size: 44, turn: -36, depth: 120 },
			{ x: 72, y: 52, size: 50, turn: 196, depth: 60 }
		]}
	/>
	<div class="opening">
		<div class="copy">
			<div bind:this={title} class="title">
				<LeafTitle tag="h1" text={language.text.hero.title} isShown hasLeaf={isCaught} />
			</div>
			<p data-sprout style="--order:5" {@attach sprout}>{language.text.hero.subtitle}</p>
			<div class="actions" data-sprout style="--order:7" {@attach sprout}>
				<LeafLink href="#download" label={language.text.hero.download} icon={Download} />
				<LeafLink href="#try" label={language.text.hero.try} icon={Hand} color="jungle" />
			</div>
		</div>
		<div class="branch-side">
			<div class="perch" bind:this={perch}>
				<Chameleon bind:this={chameleon} skin={chosenSkin.name} gaze={{ x: 7, y: -7 }} isWaiting />
			</div>
			<div class="branch"></div>
		</div>
	</div>

	<div class="stage">
		<div class="window" data-sprout style="--from-y:80px;--order:4" {@attach sprout}>
			<img
				src={asset(`screens/${language.current}/window-home.webp`)}
				width="1920"
				height="1248"
				alt={language.text.hero.windowAlt}
				{@attach scrollMotion({ y: 50 }, { y: -50 })}
			/>
		</div>
		<div class="phone-place" data-sprout style="--from-y:60px;--from-turn:8deg;--order:7" {@attach sprout}>
			<div {@attach scrollMotion({ y: 70 }, { y: -130 })}>
				<PhoneFrame>
					<img src={asset(`screens/${language.current}/phone-home-green.webp`)} width="720" height="1599" alt={language.text.hero.phoneAlt} />
				</PhoneFrame>
			</div>
		</div>
	</div>
</section>

<style>
	section {
		position: relative;
		overflow: clip;
		color: #fff;
		background: var(--color-jungle);
		border-radius: 0 0 clamp(72px, 14vw, 200px) 22px;
	}

	.opening {
		position: relative;
		display: flex;
		flex-direction: column-reverse;
		padding-top: 6.25rem;
	}

	.copy {
		padding: 1.5rem 1.25rem 0;
	}

	.title {
		font-size: clamp(3.6rem, 19vw, 6.5rem);
	}

	p {
		max-width: 34rem;
		margin-top: 1rem;
		font-size: clamp(1.15rem, 1.6vw, 1.4rem);
		font-weight: 700;
		color: var(--color-jungle-soft);
	}

	.actions {
		display: flex;
		flex-wrap: wrap;
		gap: 1rem;
		margin-top: 1.75rem;
	}

	.perch {
		position: relative;
		z-index: 2;
		width: min(56vw, 250px);
		margin-left: 6vw;
	}

	/* The feet of the chameleon stop a little above the bottom of its canvas. */
	.branch {
		position: relative;
		z-index: 1;
		width: 88%;
		height: clamp(16px, 2vw, 24px);
		margin-top: -5px;
		background: var(--color-branch);
		border-radius: 0 14px 4px 0;
	}

	.stage {
		position: relative;
		display: grid;
		padding: 2.25rem 1.25rem 5rem;
	}

	.window {
		display: none;
	}

	.phone-place {
		width: min(72vw, 320px);
		margin-inline: auto;
	}

	@media (min-width: 62rem) {
		.opening {
			flex-direction: row-reverse;
			align-items: flex-end;
			max-width: 110rem;
			min-height: min(72svh, 46rem);
			margin-inline: auto;
			padding-block: 7rem 0;
		}

		.copy {
			flex: 0 0 54%;
			align-self: center;
			padding: 0 2rem 0 1rem;
		}

		.title {
			font-size: clamp(5.5rem, 9.4vw, 10.5rem);
		}

		.branch-side {
			flex: 1;
			align-self: center;
			margin-top: 7rem;
		}

		.perch {
			width: min(34vw, 540px);
			margin-left: auto;
			margin-right: 9%;
		}

		.branch {
			width: calc(96% + 50vw);
			margin: -9px 0 0 -50vw;
		}

		.stage {
			max-width: 84rem;
			margin-inline: auto;
			padding: 0 2rem 9rem;
		}

		.window,
		.phone-place {
			grid-area: 1 / 1;
		}

		.window {
			display: block;
			width: 84%;
		}

		.window img {
			width: 100%;
			height: auto;
			border-radius: 0.9% / 1.4%;
			box-shadow: 0 40px 80px -10px rgb(2 20 17 / 0.55);
		}

		.phone-place {
			width: 24%;
			margin: 12% 0 0 auto;
		}
	}
</style>
