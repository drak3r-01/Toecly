<script lang="ts">
	import { tick } from 'svelte';
	import { ArrowRight, Check, Download, RotateCcw, X } from '@lucide/svelte';
	import { burstLeaves, rainLeaves } from '#lib/animations/flyingLeaves.ts';
	import { sprout } from '#lib/animations/sprout.ts';
	import Chameleon from '#lib/chameleon/Chameleon.svelte';
	import ChameleonHead from '#lib/chameleon/ChameleonHead.svelte';
	import { chosenSkin } from '#lib/chameleon/chosenSkin.svelte.ts';
	import LeafLink from '#lib/components/LeafLink.svelte';
	import LeafTitle from '#lib/components/LeafTitle.svelte';
	import { language } from '#lib/i18n/language.svelte.ts';
	import { demoQuestions } from '#lib/quiz/demoQuestions.ts';

	const LETTERS = ['A', 'B', 'C', 'D'];

	let index = $state(0);
	let picked = $state<number | null>(null);
	let score = $state(0);
	let isOver = $state(false);

	const text = $derived(language.text.quiz);
	const question = $derived(demoQuestions[index]!);
	const sentence = $derived(question.sentence.split('___'));
	const isAnswered = $derived(picked !== null);
	const isRight = $derived(picked === question.answerIndex);
	const progress = $derived(isOver ? 1 : (index + (isAnswered ? 1 : 0)) / demoQuestions.length);

	let chameleon: Chameleon;
	let panel: HTMLElement;
	let answers = $state<HTMLElement>();
	let feedback = $state<HTMLElement>();

	async function answer(choice: number) {
		if (isAnswered) return;
		const row = answers!.children[choice]!.getBoundingClientRect();
		picked = choice;
		if (choice === question.answerIndex) {
			score++;
			chameleon.catchAt(row.left + 24, row.top + row.height / 2, () =>
				burstLeaves(row.left + 24, row.top + row.height / 2)
			);
		} else {
			chameleon.droop();
		}
		await tick();
		feedback?.querySelector('button')?.focus({ preventScroll: true });
	}

	async function next() {
		if (index + 1 < demoQuestions.length) {
			index++;
			picked = null;
			chameleon.walk(2, 0.5);
			await tick();
			answers?.querySelector('button')?.focus({ preventScroll: true });
		} else {
			isOver = true;
			if (score > demoQuestions.length / 2) {
				rainLeaves(panel);
				chameleon.dance();
			}
			await tick();
			panel.focus({ preventScroll: true });
		}
	}

	function restart() {
		index = 0;
		score = 0;
		picked = null;
		isOver = false;
	}

	/** Same keys as the app on a computer, only while the question has the focus. */
	function onkeydown(event: KeyboardEvent) {
		if (isOver || isAnswered || event.ctrlKey || event.metaKey || event.altKey) return;
		const choice = 'abcd1234'.indexOf(event.key.toLowerCase());
		if (choice >= 0) answer(choice % 4);
	}
</script>

<section id="try">
	<div class="intro">
		<div class="title"><LeafTitle text={text.title} /></div>
		<p data-sprout style="--order:2" {@attach sprout}>{text.subtitle}</p>
	</div>

	<div class="perch">
		<Chameleon
			bind:this={chameleon}
			skin={isAnswered ? (isRight || isOver ? 'lime' : 'coral') : chosenSkin.name}
			mood={isOver ? 'happy' : !isAnswered ? 'calm' : isRight ? 'happy' : 'sad'}
			gaze={{ x: 9, y: 5 }}
		/>
		<div class="branch"></div>
	</div>

	<!-- svelte-ignore a11y_no_noninteractive_tabindex, a11y_no_noninteractive_element_interactions -->
	<div class="panel" bind:this={panel} role="group" aria-label={text.label} tabindex="-1" {onkeydown} data-sprout style="--from-y:110px" {@attach sprout}>
		<div class="progress">
			<div class="track">
				<div class="walked" style="width:{8 + progress * 92}%">
					<span class="head"><ChameleonHead skin={chosenSkin.name} /></span>
				</div>
			</div>
			<span class="count">{isOver ? demoQuestions.length : index + 1}/{demoQuestions.length}</span>
		</div>

		{#if isOver}
			<div class="result">
				<p class="score">
					<strong>{score}</strong>
					{text.outOf}
					{demoQuestions.length}
				</p>
				<p class="verdict">{score === demoQuestions.length ? text.perfect : score > 2 ? text.good : text.keepGoing}</p>
				<div class="actions">
					<LeafLink href="#download" label={text.getApp} icon={Download} />
					<LeafLink onclick={restart} label={text.restart} icon={RotateCcw} color="lime" />
				</div>
			</div>
		{:else}
			{#key index}
				<p class="sentence" lang="en">
					{sentence[0]}<span class={['blank', { filled: isAnswered }]}
						>{#if isAnswered}{question.choices[question.answerIndex]}{:else}<span class="sr-only">{text.blank}</span>{/if}</span
					>{sentence[1]}
				</p>
				<div class="answers" bind:this={answers}>
					{#each question.choices as choice, position (choice)}
						{const isGood = $derived(isAnswered && position === question.answerIndex)}
						{const isBad = $derived(isAnswered && position === picked && !isRight)}
						<button
							type="button"
							lang="en"
							class={['key', { good: isGood, bad: isBad, other: isAnswered && !isGood && !isBad }]}
							style="--row:{position}"
							aria-disabled={isAnswered}
							onclick={() => answer(position)}
						>
							<span class="letter">
								{#if isGood}<Check strokeWidth={3.5} aria-label={text.rightAnswer} />
								{:else if isBad}<X strokeWidth={3.5} aria-label={text.wrongAnswer} />
								{:else}{LETTERS[position]}{/if}
							</span>
							{choice}
						</button>
					{/each}
				</div>
			{/key}
			<div class="below" bind:this={feedback} aria-live="polite">
				{#if isAnswered}
					<div class={['feedback', { wrong: !isRight }]}>
						<div>
							<p class="said">{isRight ? text.right : text.wrong.replace('{answer}', question.choices[question.answerIndex]!)}</p>
							<p lang="en">{question.explanation}</p>
						</div>
						<LeafLink onclick={next} label={index + 1 < demoQuestions.length ? text.next : text.finish} icon={ArrowRight} />
					</div>
				{:else}
					<p class="keys">{text.keys}</p>
				{/if}
			</div>
		{/if}
	</div>
</section>

<style>
	section {
		display: grid;
		max-width: 80rem;
		margin-inline: auto;
		padding: 6.5rem 1.25rem 6rem;
	}

	.title {
		font-size: clamp(2.7rem, 6vw, 5rem);
	}

	.intro p {
		max-width: 28rem;
		margin-top: 1rem;
		font-size: 1.2rem;
		color: var(--color-soft);
	}

	.perch {
		position: relative;
		z-index: 2;
		width: min(52vw, 210px);
		margin: 1.5rem 0 -10px 1rem;
		pointer-events: none;
	}

	.branch {
		display: none;
		height: 22px;
		margin: -7px 0 0 -50vw;
		background: var(--color-branch);
		border-radius: 0 14px 4px 0;
	}

	.panel {
		position: relative;
		display: flex;
		flex-direction: column;
		overflow: clip;
		padding: 1.25rem;
		background: var(--color-card);
		border-radius: var(--leaf-large);
		outline: none;
	}

	.progress {
		display: flex;
		align-items: center;
		gap: 1rem;
		padding-left: 0.9rem;
		font-family: var(--font-display);
		font-size: 1.2rem;
	}

	.track {
		flex: 1;
		height: 14px;
		background: var(--color-muted);
		border-radius: 7px;
	}

	.walked {
		position: relative;
		height: 100%;
		background: var(--color-branch);
		border-radius: 7px;
		transition: width var(--sprout);
	}

	.head {
		position: absolute;
		right: -8px;
		bottom: 0;
		width: 36px;
		overflow: hidden;
		border-radius: 0 0 12px 0;
	}

	.sentence {
		min-height: 4.2em;
		margin-top: 1.5rem;
		font-size: clamp(1.4rem, 2.4vw, 1.9rem);
		font-weight: 800;
		line-height: 1.4;
	}

	.blank {
		display: inline-block;
		min-width: 4.2em;
		height: 1.3em;
		margin-inline: 0.15em;
		padding-inline: 0.45em;
		text-align: center;
		vertical-align: bottom;
		background: var(--color-action);
		border-radius: 0.6em 0.2em;
		transition: background-color 0.2s 0.2s;
	}

	.filled {
		color: var(--color-jungle);
		background: var(--color-lime);
		animation: pop 0.45s 0.2s backwards;
	}

	@keyframes pop {
		40% {
			transform: scale(1.18) rotate(-3deg);
		}
	}

	.answers {
		display: grid;
		gap: 0.9rem;
		margin-top: 1.25rem;
	}

	.answers .key {
		--key-color: var(--color-page);
		display: flex;
		align-items: center;
		gap: 0.9rem;
		min-height: 62px;
		padding: 0.5rem;
		font-size: 1.15rem;
		font-weight: 800;
		text-align: left;
		cursor: pointer;
		animation: row 0.45s calc(var(--row) * 60ms) cubic-bezier(0.2, 1.4, 0.4, 1) backwards;
	}

	@keyframes row {
		from {
			opacity: 0;
			transform: translateX(60px) scale(0.94);
		}
	}

	.answers .good {
		--key-color: var(--color-lime);
		color: var(--color-jungle);
	}
	.answers .bad {
		--key-color: var(--color-coral);
		color: var(--color-coral-ink);
	}
	.answers .other {
		background: none;
		box-shadow: none;
		color: var(--color-soft);
	}
	.answers [aria-disabled='true'] {
		pointer-events: none;
	}

	.letter {
		display: grid;
		flex: none;
		place-items: center;
		width: 46px;
		height: 46px;
		font-family: var(--font-display);
		font-size: 1.2rem;
		font-weight: 400;
		background: var(--color-muted);
		border-radius: 20px 6px;
	}
	.good .letter {
		background: #fff;
		animation: pop 0.4s;
	}
	.bad .letter {
		color: var(--color-card);
		background: var(--color-coral-strong);
		animation: pop 0.4s;
	}

	/* Keeps its room, so that nothing jumps when the correction comes in. */
	.below {
		display: grid;
		flex-grow: 1;
		min-height: 13.5rem;
		margin: 1.25rem -1.25rem -1.25rem;
	}

	.keys {
		align-self: center;
		padding-inline: 1.25rem;
		color: var(--color-soft);
		text-align: center;
	}

	.feedback {
		display: flex;
		flex-direction: column;
		justify-content: space-between;
		gap: 1rem;
		padding: 1.25rem 1.25rem 1.5rem;
		color: #22330a;
		background: var(--color-lime);
		border-radius: 40px 12px 0 0;
		animation: rise 0.45s cubic-bezier(0.2, 1.3, 0.4, 1);
	}
	.wrong {
		color: var(--color-coral-ink);
		background: var(--color-coral);
	}

	@keyframes rise {
		from {
			transform: translateY(60%);
		}
	}

	.said {
		margin-bottom: 0.25rem;
		font-family: var(--font-display);
		font-size: 1.5rem;
	}

	.result {
		display: grid;
		flex-grow: 1;
		align-content: center;
		justify-items: center;
		min-height: 34rem;
		text-align: center;
	}

	.score {
		font-family: var(--font-display);
		font-size: 2rem;
		color: var(--color-soft);
	}
	.score strong {
		display: block;
		font-size: 9rem;
		font-weight: 400;
		line-height: 1;
		color: var(--color-ink);
	}

	.verdict {
		max-width: 24rem;
		margin-top: 0.75rem;
		font-size: 1.2rem;
	}

	.actions {
		display: flex;
		flex-wrap: wrap;
		justify-content: center;
		gap: 1rem;
		margin-top: 2rem;
	}

	@media (pointer: coarse) {
		.keys {
			visibility: hidden;
		}
	}

	@media (min-width: 62rem) {
		section {
			grid-template: 'intro panel' auto 'perch panel' 1fr / 0.85fr 1fr;
			gap: 0 4rem;
			padding: 9rem 2rem 10rem;
		}

		.intro {
			grid-area: intro;
		}

		.perch {
			grid-area: perch;
			align-self: end;
			width: 86%;
			margin: 2rem 0 3rem auto;
		}

		.branch {
			display: block;
		}

		.panel {
			grid-area: panel;
			padding: 2rem;
			border-radius: var(--leaf-hero);
		}

		.below {
			min-height: 10.5rem;
			margin: 1.75rem -2rem -2rem;
		}

		.feedback {
			flex-direction: row;
			align-items: center;
			padding: 1.5rem 2rem;
		}

		.feedback :global(.key) {
			flex: none;
		}
	}
</style>
