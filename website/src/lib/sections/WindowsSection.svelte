<script lang="ts">
	import { asset } from '$app/paths';
	import { scrollMotion } from '#lib/animations/scrollMotion.ts';
	import { sprout } from '#lib/animations/sprout.ts';
	import Chameleon from '#lib/chameleon/Chameleon.svelte';
	import JungleLeaves from '#lib/components/JungleLeaves.svelte';
	import LeafTitle from '#lib/components/LeafTitle.svelte';
	import { language } from '#lib/i18n/language.svelte.ts';

	const text = $derived(language.text.windows);
</script>

<section id="windows">
	<JungleLeaves
		color="#38a7f5"
		leaves={[
			{ x: -12, y: -4, size: 44, turn: 16, depth: 50 },
			{ x: 74, y: 2, size: 40, turn: 150, depth: 90 },
			{ x: 14, y: 76, size: 56, turn: -10, depth: 70 }
		]}
	/>
	<div class="copy">
		<div class="title"><LeafTitle text={text.title} /></div>
		<div>
			<p data-sprout style="--order:2" {@attach sprout}>{text.subtitle}</p>
			<dl data-sprout style="--order:3" {@attach sprout}>
				{#each text.keys as { keys, action } (action)}
					<div>
						<dt>
							{#each keys as key (key)}<kbd>{key}</kbd>{/each}
						</dt>
						<dd>{action}</dd>
					</div>
				{/each}
			</dl>
		</div>
	</div>

	<div class="desk">
		<div class="front" {@attach scrollMotion({ y: 90, scale: 0.86 }, { y: -40, scale: 1.04 })}>
			<div class="perch"><Chameleon skin="sun" gaze={{ x: 6, y: 8 }} /></div>
			<img src={asset(`screens/${language.current}/window-home.webp`)} width="1920" height="1248" alt={text.homeAlt} loading="lazy" />
		</div>
		<div class="back" {@attach scrollMotion({ y: 260 }, { y: -90 })}>
			<img
				src={asset(`screens/${language.current}/window-reading-right.webp`)}
				width="1920"
				height="1248"
				alt={text.readingAlt}
				loading="lazy"
			/>
		</div>
	</div>
</section>

<style>
	section {
		position: relative;
		overflow: clip;
		color: var(--color-jungle);
		background: #4db5ff;
		border-radius: clamp(72px, 14vw, 200px) 22px;
	}

	.copy {
		position: relative;
		display: grid;
		gap: 1.5rem 4rem;
		max-width: 80rem;
		margin-inline: auto;
		padding: 6rem 1.5rem 0;
	}

	.title {
		font-size: clamp(2.7rem, 6.6vw, 5.8rem);
	}

	p {
		max-width: 28rem;
		font-size: 1.25rem;
		font-weight: 700;
	}

	dl {
		display: flex;
		flex-wrap: wrap;
		gap: 1rem 1.75rem;
		margin-top: 1.5rem;
	}

	dl div {
		display: flex;
		align-items: center;
		gap: 0.7rem;
		font-weight: 800;
	}

	dt {
		display: flex;
		gap: 0.35rem;
	}

	kbd {
		display: grid;
		place-items: center;
		min-width: 44px;
		height: 42px;
		padding-inline: 0.7rem;
		font-family: var(--font-display);
		font-size: 1.1rem;
		background: #fff;
		border-radius: 16px 5px;
		box-shadow: 0 5px 0 #0e4c86;
		transition:
			transform var(--press),
			box-shadow var(--press);
	}
	@media (hover: hover) {
		kbd:hover {
			transform: translateY(4px);
			box-shadow: 0 1px 0 #0e4c86;
		}
	}

	.desk {
		position: relative;
		max-width: 88rem;
		margin-inline: auto;
		padding: 7rem 0 4rem 1rem;
	}

	img {
		width: 100%;
		height: auto;
		border-radius: 0.9% / 1.4%;
		box-shadow: 0 30px 70px -10px rgb(6 48 79 / 0.5);
	}

	.front {
		position: relative;
		width: 150%;
	}

	.perch {
		position: absolute;
		z-index: 2;
		bottom: calc(100% - 0.6%);
		left: 8%;
		width: 21%;
	}

	.back {
		position: relative;
		width: 128%;
		margin: -22% 0 0 -44%;
	}

	@media (min-width: 62rem) {
		.copy {
			grid-template-columns: 1.25fr 1fr;
			align-items: end;
			padding: 9rem 2rem 0;
		}

		.desk {
			padding: 11rem 2rem 9rem;
		}

		.front {
			width: 78%;
		}

		.back {
			width: 56%;
			margin: -30% 0 0 auto;
		}
	}
</style>
