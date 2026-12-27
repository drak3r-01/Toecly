<script lang="ts">
	import { CirclePause, Flame, Gauge, RotateCcw, Shuffle, Target, Trophy, Type } from '@lucide/svelte';
	import { sprout } from '#lib/animations/sprout.ts';
	import Chameleon from '#lib/chameleon/Chameleon.svelte';
	import ChameleonHead from '#lib/chameleon/ChameleonHead.svelte';
	import CountUp from '#lib/components/CountUp.svelte';
	import JungleLeaves from '#lib/components/JungleLeaves.svelte';
	import LeafTitle from '#lib/components/LeafTitle.svelte';
	import { language } from '#lib/i18n/language.svelte.ts';

	const text = $derived(language.text.questions);

	// Same colours as in the app: each part has its own chameleon.
	const parts = [
		{ number: 5, count: 510, skin: 'green', background: '#1fc98b', ink: '#08332d' },
		{ number: 6, count: 980, skin: 'violet', background: '#9b7bff', ink: '#1b0a4a' },
		{ number: 7, count: 738, skin: 'pink', background: '#ff6fa3', ink: '#4a0622' }
	] as const;

	// Same order as the texts in translations.ts.
	const extraIcons = [RotateCcw, Target, Gauge, Flame, CirclePause, Shuffle, Trophy, Type];
</script>

<section id="questions">
	<div class="title"><LeafTitle text={text.title} /></div>
	<p class="subtitle" data-sprout style="--order:2" {@attach sprout}>{text.subtitle}</p>

	<ul class="parts">
		{#each parts as { number, count, skin, background, ink }, index (number)}
			<li data-sprout style="--order:{index * 1.5};--from-y:130px;--from-turn:{(index - 1) * 7}deg" {@attach sprout}>
				<div class="part" style="background:{background};color:{ink}">
					<span class="chip"><ChameleonHead {skin} /></span>
					<h3>{text.part} {number}</h3>
					<p>{text.parts[index]}</p>
					<strong><CountUp value={count} /></strong>
				</div>
			</li>
		{/each}
	</ul>

	<ul class="extras">
		{#each text.extras as extra, index (index)}
			{const Icon = $derived(extraIcons[index])}
			<li data-sprout style="--order:{index % 4};--from-y:50px" {@attach sprout}>
				<span class="tile"><Icon size={24} strokeWidth={2.4} aria-hidden="true" /></span>
				<h3>{extra.title}</h3>
				<p>{extra.text}</p>
			</li>
		{/each}
	</ul>

	<div class="private" data-sprout style="--from-y:120px" {@attach sprout}>
		<JungleLeaves
			leaves={[
				{ x: -6, y: -30, size: 30, turn: 20, depth: 30 },
				{ x: 66, y: 10, size: 38, turn: 160, depth: 50 }
			]}
		/>
		<div class="zeros">
			<div class="title"><LeafTitle text={text.private.title} /></div>
			<p>{text.private.text}</p>
		</div>
		<div class="sleeper">
			<Chameleon skin="blue" mood="asleep" />
			<div class="branch"></div>
		</div>
	</div>
</section>

<style>
	section {
		max-width: 80rem;
		margin-inline: auto;
		padding: 6.5rem 1.25rem 0;
	}

	.title {
		font-size: clamp(2.5rem, 6vw, 5rem);
	}

	.private .title {
		font-size: clamp(2.2rem, 5.2vw, 4.6rem);
	}

	.subtitle {
		max-width: 38rem;
		margin-top: 1rem;
		font-size: 1.2rem;
		color: var(--color-soft);
	}

	.parts {
		display: grid;
		gap: 1rem;
		margin-top: 2.5rem;
	}

	.part {
		position: relative;
		overflow: hidden;
		min-height: 13rem;
		padding: 1.5rem;
		border-radius: var(--leaf-hero);
		transition: border-radius var(--sprout);
	}
	@media (hover: hover) {
		.part:hover {
			border-radius: 22px 96px;
		}
		.part:hover .chip {
			transform: rotate(-6deg) scale(1.08);
		}
	}

	.chip {
		position: absolute;
		top: 1.5rem;
		right: 1.5rem;
		width: 84px;
		overflow: hidden;
		background: #fff;
		border-radius: 34px 10px;
		transition: transform var(--bounce);
	}

	.part h3 {
		padding-left: 2rem;
		font-size: 1.7rem;
	}
	.part p {
		max-width: 11rem;
		padding-left: 2rem;
		font-size: 1.1rem;
		font-weight: 700;
	}

	.part strong {
		position: absolute;
		left: 1.4rem;
		bottom: 0.6rem;
		font-family: var(--font-display);
		font-size: clamp(5rem, 9vw, 8rem);
		font-weight: 400;
		line-height: 1;
	}

	.extras {
		display: grid;
		gap: 2rem 1.5rem;
		margin-block: 4.5rem;
	}

	.extras li {
		display: grid;
		grid-template-columns: auto 1fr;
		gap: 0.1rem 1rem;
	}

	.tile {
		display: grid;
		grid-row: span 2;
		place-items: center;
		width: 52px;
		height: 52px;
		color: var(--color-jungle);
		background: var(--color-lime);
		border-radius: 22px 7px;
	}

	.extras h3 {
		font-size: 1.3rem;
	}
	.extras p {
		color: var(--color-soft);
	}

	.private {
		position: relative;
		display: grid;
		gap: 2.5rem;
		overflow: hidden;
		padding: 3rem 1.5rem 0;
		color: #fff;
		background: var(--color-jungle);
		border-radius: var(--leaf-hero);
	}

	.zeros {
		position: relative;
		padding-left: 0.5rem;
	}
	.zeros p {
		max-width: 32rem;
		margin-top: 1rem;
		font-size: 1.2rem;
		color: var(--color-jungle-soft);
	}

	.sleeper {
		--dream: #4db5ff;
		position: relative;
		justify-self: end;
		width: min(64vw, 300px);
		margin-bottom: 2.5rem;
	}

	.branch {
		height: 20px;
		margin: -7px -100vw 0 -2rem;
		background: var(--color-branch);
		border-radius: 4px 0 0 14px;
	}

	@media (min-width: 40rem) {
		.extras {
			grid-template-columns: 1fr 1fr;
		}
	}

	@media (min-width: 62rem) {
		section {
			padding: 9rem 2rem 1rem;
		}

		.parts {
			grid-template-columns: repeat(3, 1fr);
			gap: 1.25rem;
		}

		.part {
			min-height: 21rem;
			padding: 2rem;
		}

		.extras {
			grid-template-columns: repeat(4, 1fr);
			margin-block: 6rem;
		}
		.extras li {
			display: block;
		}
		.extras h3 {
			margin-top: 1rem;
		}

		.private {
			grid-template-columns: 1.3fr 1fr;
			align-items: end;
			padding: 4rem 0 0 4rem;
		}
		.zeros {
			padding-bottom: 4rem;
		}
		.sleeper {
			width: 78%;
			margin-bottom: 4rem;
		}
	}
</style>
