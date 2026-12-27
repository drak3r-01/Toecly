<script lang="ts">
	import { asset } from '$app/paths';
	import { burstLeaves } from '#lib/animations/flyingLeaves.ts';
	import { sprout } from '#lib/animations/sprout.ts';
	import Chameleon from '#lib/chameleon/Chameleon.svelte';
	import ChameleonHead from '#lib/chameleon/ChameleonHead.svelte';
	import { chosenSkin } from '#lib/chameleon/chosenSkin.svelte.ts';
	import { selectableSkins, skins, type SelectableSkin } from '#lib/chameleon/skins.ts';
	import LeafTitle from '#lib/components/LeafTitle.svelte';
	import PhoneFrame from '#lib/components/PhoneFrame.svelte';
	import { language } from '#lib/i18n/language.svelte.ts';

	const text = $derived(language.text.colors);
	let chameleon: Chameleon;
	let perch: HTMLElement;

	function wear(skin: SelectableSkin) {
		if (skin === chosenSkin.name) return;
		chosenSkin.name = skin;
		chameleon.hop();
		const box = perch.getBoundingClientRect();
		burstLeaves(box.left + box.width * 0.6, box.top + box.height * 0.5, 14);
	}
</script>

<section id="colors">
	<div class="copy">
		<div class="title"><LeafTitle text={text.title} /></div>
		<p data-sprout style="--order:2" {@attach sprout}>{text.subtitle}</p>
		<fieldset>
			<legend class="sr-only">{text.legend}</legend>
			{#each selectableSkins as skin, index (skin)}
				<label data-sprout style="--order:{index};--chip:{skins[skin].chip}" {@attach sprout}>
					<input type="radio" name="skin" value={skin} checked={chosenSkin.name === skin} onchange={() => wear(skin)} />
					<span class="tile"><ChameleonHead {skin} /></span>
					<span class="sr-only">{text.names[skin]}</span>
				</label>
			{/each}
		</fieldset>
		<div class="perch" bind:this={perch}>
			<Chameleon bind:this={chameleon} skin={chosenSkin.name} />
			<div class="branch"></div>
		</div>
	</div>

	<div class="phone" data-sprout style="--from-y:160px;--from-turn:6deg" {@attach sprout}>
		<PhoneFrame>
			{#each selectableSkins as skin (skin)}
				<img
					src={asset(`screens/${language.current}/phone-home-${skin}.webp`)}
					width="720"
					height="1599"
					alt={skin === chosenSkin.name ? text.alt : ''}
					loading="lazy"
					class={{ visible: skin === chosenSkin.name }}
				/>
			{/each}
		</PhoneFrame>
	</div>
</section>

<style>
	section {
		display: grid;
		gap: 3rem;
		max-width: 80rem;
		margin-inline: auto;
		padding: 6.5rem 1.25rem 6rem;
	}

	.title {
		font-size: clamp(2.7rem, 6.4vw, 5.4rem);
	}

	p {
		max-width: 30rem;
		margin-top: 1rem;
		font-size: 1.2rem;
		color: var(--color-soft);
	}

	fieldset {
		display: grid;
		grid-template-columns: repeat(6, 1fr);
		gap: 0.6rem;
		max-width: 34rem;
		margin-top: 2rem;
	}

	label {
		position: relative;
		display: block;
		cursor: pointer;
	}

	input {
		position: absolute;
		inset: 0;
		width: 100%;
		height: 100%;
		opacity: 0;
		cursor: pointer;
	}

	.tile {
		display: block;
		overflow: hidden;
		background: var(--chip);
		border-radius: 24px 7px;
		transition:
			transform var(--bounce),
			border-radius var(--sprout),
			box-shadow 0.15s;
	}

	@media (hover: hover) {
		label:hover .tile {
			transform: translateY(-5px) rotate(-3deg);
			border-radius: 7px 24px;
		}
	}
	input:checked + .tile {
		transform: scale(1.06);
		box-shadow:
			0 0 0 3px var(--color-page),
			0 0 0 6px var(--color-ink);
	}
	input:focus-visible + .tile {
		outline: 3px solid var(--color-action);
		outline-offset: 8px;
	}

	.perch {
		width: min(76vw, 440px);
		margin-top: 2.5rem;
	}

	.branch {
		height: 22px;
		margin: -8px -8% 0 -50vw;
		background: var(--color-branch);
		border-radius: 0 14px 4px 0;
	}

	.phone {
		width: min(76vw, 320px);
		margin-inline: auto;
	}

	img {
		opacity: 0;
		transition: opacity 0.35s;
	}
	.visible {
		opacity: 1;
	}

	@media (min-width: 62rem) {
		section {
			grid-template-columns: 1.4fr 1fr;
			align-items: center;
			padding: 8rem 2rem 11rem;
		}

		.phone {
			width: 330px;
		}
	}
</style>
