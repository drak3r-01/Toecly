<script lang="ts">
	import { onMount } from 'svelte';
	import gsap from 'gsap';
	import { asset } from '$app/paths';
	import { burstLeaves } from '#lib/animations/flyingLeaves.ts';
	import { prefersReducedMotion } from '#lib/animations/prefersReducedMotion.ts';
	import { watchScroll } from '#lib/animations/watchScroll.ts';
	import Chameleon from '#lib/chameleon/Chameleon.svelte';
	import type { SkinName } from '#lib/chameleon/skins.ts';
	import LeafTitle from '#lib/components/LeafTitle.svelte';
	import PhoneFrame from '#lib/components/PhoneFrame.svelte';
	import { language } from '#lib/i18n/language.svelte.ts';

	interface Scene {
		id: 'catch' | 'reading-right' | 'exam-sheet' | 'words' | 'celebration';
		skin: SkinName;
		background: string;
		leaves: string;
		ink: string;
		softInk: string;
		mark: string;
		markText: string;
		isDarkScreen?: boolean;
		/** Recorded in the app, played once when the scene comes in. */
		hasClip?: boolean;
	}

	// The backgrounds are the skins of the chameleon, like on the posters of the app.
	const scenes: Scene[] = [
		{ id: 'catch', skin: 'green', background: '#c9f24b', leaves: '#b7e233', ink: '#08332d', softInk: '#22330a', mark: '#08332d', markText: '#c9f24b', hasClip: true },
		{ id: 'reading-right', skin: 'pink', background: '#9b7bff', leaves: '#8a67f7', ink: '#1b0a4a', softInk: '#1b0a4a', mark: '#c9f24b', markText: '#08332d' },
		{ id: 'exam-sheet', skin: 'violet', background: '#06251f', leaves: '#0b3c33', ink: '#ffffff', softInk: '#c4eadd', mark: '#c9f24b', markText: '#08332d', isDarkScreen: true },
		{ id: 'words', skin: 'lime', background: '#ff6fa3', leaves: '#fa5c95', ink: '#4a0622', softInk: '#4a0622', mark: '#4a0622', markText: '#ffdce8', hasClip: true },
		{ id: 'celebration', skin: 'green', background: '#ffcb3d', leaves: '#f8be20', ink: '#08332d', softInk: '#3a2800', mark: '#f0337a', markText: '#ffffff', isDarkScreen: true, hasClip: true }
	];

	let current = $state(0);
	let previous = $state(0);
	let isStarted = $state(false);
	const scene = $derived(scenes[current]!);

	let section: HTMLElement;
	let stage: HTMLElement;
	let wave: HTMLElement;
	let phone: HTMLElement;
	let perch: HTMLElement;
	let chameleon: Chameleon;
	const clips: HTMLVideoElement[] = $state([]);

	onMount(() => {
		const stopWatching = watchScroll(() => {
			const { top, height } = section.getBoundingClientRect();
			if (!isStarted && top < window.innerHeight * 0.45) {
				isStarted = true;
				play();
			}
			const progress = -top / (height - window.innerHeight);
			show(gsap.utils.clamp(0, scenes.length - 1, Math.floor(progress * scenes.length)));
		});
		return () => {
			stopWatching();
			gsap.killTweensOf([wave, phone]);
		};
	});

	/** The new colour spreads from the chameleon over the whole screen, as a new skin does over its body. */
	function show(index: number) {
		if (index === current) return;
		previous = current;
		current = index;
		clips.forEach((clip) => clip?.pause());
		play();
		if (prefersReducedMotion()) return;
		const box = perch.getBoundingClientRect();
		const place = stage.getBoundingClientRect();
		const x = box.left - place.left + box.width * 0.55;
		const y = box.top - place.top + box.height * 0.6;
		const radius = Math.hypot(Math.max(x, place.width - x), Math.max(y, place.height - y));
		gsap.fromTo(
			wave,
			{ clipPath: `circle(0px at ${x}px ${y}px)` },
			{ clipPath: `circle(${radius}px at ${x}px ${y}px)`, duration: 0.75, ease: 'power2.inOut', overwrite: true }
		);
		gsap.fromTo(phone, { rotation: index % 2 ? 5 : -5, scale: 0.94 }, { rotation: 0, scale: 1, duration: 1, ease: 'elastic.out(1, 0.5)', overwrite: true });
		if (scenes[index]!.id === 'celebration') {
			chameleon.dance();
			burstLeaves(box.left + box.width / 2, box.top + box.height / 2, 26);
		} else {
			chameleon.hop();
		}
	}

	function play() {
		const clip = clips[current];
		if (!clip || prefersReducedMotion()) return;
		clip.currentTime = 0;
		// Refused in power saving mode: the still image stays.
		clip.play().catch(() => {});
	}
</script>

<section id="app" bind:this={section} style="--count:{scenes.length}">
	<div class="stage" bind:this={stage} style="color:{scene.ink};background:{scenes[previous]!.background}">
		<div class="wave" bind:this={wave} style="background:{scene.background}">
			<svg viewBox="0 0 1600 900" preserveAspectRatio="xMidYMid slice" aria-hidden="true" fill={scene.leaves}>
				<path transform="translate(-160 20) scale(2.4) rotate(15)" d="M0 75C60 5 170 -20 300 20C260 120 130 170 0 75Z" />
				<path transform="translate(1800 520) scale(2.4) rotate(170)" d="M0 75C60 5 170 -20 300 20C260 120 130 170 0 75Z" />
				<path transform="translate(260 700) scale(2.6) rotate(-10)" d="M0 75C60 5 170 -20 300 20C260 120 130 170 0 75Z" />
			</svg>
		</div>

		<ol>
			{#each scenes as { id, mark, markText, softInk }, index (id)}
				<li class={{ shown: index === current }} style="--mark:{mark};--mark-text:{markText}">
					<div class="title"><LeafTitle text={language.text.tour[id].title} isShown={isStarted && index === current} /></div>
					<p style="color:{softInk}">{language.text.tour[id].text}</p>
				</li>
			{/each}
		</ol>

		<div class="device">
			<div class="perch" bind:this={perch}>
				<Chameleon bind:this={chameleon} skin={scene.skin} mood={scene.id === 'celebration' ? 'happy' : 'calm'} gaze={{ x: 2, y: 9 }} />
			</div>
			<div class="phone" bind:this={phone}>
				<PhoneFrame isDark={scene.isDarkScreen ?? false}>
					{#each scenes as { id, hasClip }, index (id)}
						<img
							src={asset(`screens/${language.current}/phone-${id}.webp`)}
							width="720"
							height="1599"
							alt={language.text.tour[id].alt}
							loading="lazy"
							class={{ visible: index === current }}
						/>
						{#if hasClip}
							<video
								bind:this={clips[index]}
								src={asset(`clips/${language.current}/${id as 'catch' | 'words' | 'celebration'}.mp4`)}
								class={{ visible: index === current }}
								muted
								playsinline
								preload="none"
								aria-hidden="true"
								tabindex="-1"
							></video>
						{/if}
					{/each}
				</PhoneFrame>
			</div>
		</div>
	</div>
</section>

<style>
	section {
		height: calc(var(--count) * 90svh + 40svh);
	}

	.stage {
		position: sticky;
		top: 0;
		display: grid;
		height: 100svh;
		overflow: clip;
		border-radius: clamp(72px, 14vw, 200px) 22px 0 0;
		transition: color 0.4s 0.2s;
	}

	.wave,
	.wave svg {
		position: absolute;
		inset: 0;
		width: 100%;
		height: 100%;
	}

	ol {
		position: relative;
		z-index: 2;
	}

	li {
		position: absolute;
		inset: 0;
		padding: 6.5rem 1.5rem 0;
		text-align: center;
		pointer-events: none;
	}

	.title {
		font-size: clamp(1.9rem, 9.2vw, 3.4rem);
	}

	li p {
		max-width: 30rem;
		margin: 0.7rem auto 0;
		font-size: clamp(1.05rem, 1.7vw, 1.4rem);
		font-weight: 700;
		opacity: 0;
		transition: opacity 0.15s;
	}
	li.shown p {
		opacity: 1;
		transition: opacity 0.4s 0.35s;
	}
	/* Without JavaScript or motion, titles are not hidden by LeafTitle. */
	li:not(.shown) .title {
		opacity: 0;
	}

	.device {
		position: absolute;
		top: clamp(18rem, 38svh, 25rem);
		left: 50%;
		width: min(68vw, 300px);
		translate: -50% 0;
	}

	.perch {
		position: relative;
		z-index: 2;
		width: 46%;
		margin: 0 auto -1.6%;
	}

	.phone {
		transform-origin: 50% 100%;
	}

	img,
	video {
		opacity: 0;
		transition: opacity 0.25s 0.15s;
	}
	.visible {
		opacity: 1;
	}
	video:not(:global(.is-lively *)) {
		display: none;
	}

	@media (min-width: 62rem) {
		.stage {
			grid-template-columns: 1.4fr 1fr;
			max-width: none;
			padding-inline: max(2rem, calc(50vw - 38rem));
		}

		li {
			display: flex;
			flex-direction: column;
			justify-content: center;
			padding: 5rem 2rem 0 0;
			text-align: left;
		}

		li p {
			margin-inline: 0;
			margin-top: 1.4rem;
		}

		.title {
			font-size: clamp(3.4rem, 5.7vw, 6.4rem);
		}

		.device {
			position: relative;
			top: auto;
			left: auto;
			align-self: end;
			justify-self: center;
			width: min(26vw, 38svh);
			margin-bottom: -10svh;
			translate: none;
		}

		.perch {
			width: 58%;
		}
	}
</style>
