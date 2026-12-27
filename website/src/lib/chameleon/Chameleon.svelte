<script lang="ts">
	import { onMount } from 'svelte';
	import gsap from 'gsap';
	import { isSomeoneThere, watchAttention } from '#lib/animations/attention.ts';
	import { prefersReducedMotion } from '#lib/animations/prefersReducedMotion.ts';
	import { ChameleonPose } from './ChameleonPose.ts';
	import { EYE, MOUTH, shapes, type Point } from './shapes.ts';
	import { skinVariables, type SkinName } from './skins.ts';
	import { tailPath } from './tail.ts';

	interface Props {
		skin?: SkinName;
		mood?: 'calm' | 'happy' | 'sad' | 'asleep';
		/** Resting position of the pupil, from the centre of the eye, at most 11 long. */
		gaze?: Point;
		/** Keeps it still at first: call one of its gestures to start its life. */
		isWaiting?: boolean;
	}

	let { skin = 'green', mood = 'calm', gaze = { x: 8, y: 2 }, isWaiting = false }: Props = $props();

	const MAX_GAZE = 11;
	const drawing = $props.id();

	let canvas: SVGSVGElement;
	let figure: SVGGElement;
	let tail: SVGPathElement;
	let farBackLeg: SVGPathElement;
	let farFrontLeg: SVGPathElement;
	let nearBackLeg: SVGPathElement;
	let nearFrontLeg: SVGPathElement;
	let head: SVGGElement;
	let tongue: SVGGElement;
	let tongueLine: SVGPathElement;
	let tongueTip: SVGCircleElement;
	let prey: SVGPathElement;
	let openEye: SVGGElement;
	let pupil: SVGGElement;
	let closedEye: SVGPathElement;
	let dreams: SVGGElement;
	let waveCircle: SVGCircleElement;

	// The first skin is drawn below, the new one spreads over it from the chest.
	// svelte-ignore state_referenced_locally
	let wornSkin = $state<SkinName>(skin);
	// svelte-ignore state_referenced_locally
	let newSkin = $state<SkinName>(skin);

	const look = { x: 0, y: 0 };
	let pose: ChameleonPose | undefined;
	let isPetted = $state(false);
	const shownMood = $derived(isPetted ? 'happy' : mood);

	const degrees = (angle: number, x: number, y: number) => `rotate(${angle.toFixed(2)} ${x} ${y})`;

	function draw() {
		if (!pose || !canvas) return;
		const { joints } = pose;
		// Legs go by pairs, like those of a real lizard.
		const step = Math.sin(joints.stride * Math.PI * 2);
		const leg = step * 15;
		const top = -joints.lift - Math.abs(step) * 4;
		const wide = 1 - joints.stretch * 0.6;
		const high = 1 + joints.stretch;
		figure.setAttribute('transform', `translate(${212 * (1 - wide)} ${top + 250 * (1 - high)}) scale(${wide} ${high})`);
		tail.setAttribute('d', tailPath(joints.unroll, joints.swing));
		farBackLeg.setAttribute('transform', degrees(-leg, 190, 205));
		farFrontLeg.setAttribute('transform', degrees(leg, 262, 196));
		nearBackLeg.setAttribute('transform', degrees(leg, 206, 206));
		nearFrontLeg.setAttribute('transform', degrees(-leg, 244, 204));
		head.setAttribute('transform', degrees(joints.nod, 262, 150));
		drawTongue(joints.tongue, pose.tongueTarget, pose.hasCatch);
		drawEye(joints.lid, joints.wanderX, joints.wanderY);
		drawDream(joints.dream);
	}

	function drawTongue(reach: number, target: Point, hasCatch: boolean) {
		tongue.style.display = reach > 0.01 ? '' : 'none';
		if (reach <= 0.01) return;
		const way = { x: (target.x - MOUTH.x) * reach, y: (target.y - MOUTH.y) * reach };
		const end = { x: MOUTH.x + way.x, y: MOUTH.y + way.y };
		// Upwards it curls a little; downwards it leaves the mouth forwards, then falls.
		const curve =
			target.y < MOUTH.y
				? `${MOUTH.x + way.x * 0.36} ${end.y + 34 * reach} ${MOUTH.x + way.x * 0.69} ${end.y + 12 * reach}`
				: `${MOUTH.x + 34 * reach} ${MOUTH.y - 4} ${end.x + 26 * reach} ${end.y - way.y * 0.4}`;
		tongueLine.setAttribute('d', `M${MOUTH.x} ${MOUTH.y}C${curve} ${end.x} ${end.y}`);
		tongueTip.setAttribute('transform', `translate(${end.x} ${end.y})`);
		prey.style.display = hasCatch ? '' : 'none';
		prey.setAttribute('transform', `translate(${end.x - 34} ${end.y + 14}) scale(1.8)`);
	}

	function drawEye(lid: number, wanderX: number, wanderY: number) {
		const x = gaze.x + look.x + wanderX;
		const y = gaze.y + look.y + wanderY;
		const inside = Math.min(1, MAX_GAZE / Math.max(1, Math.hypot(x, y)));
		const isClosed = shownMood === 'happy' || shownMood === 'asleep' || lid > 0.9;
		openEye.style.display = isClosed ? 'none' : '';
		closedEye.style.display = isClosed ? '' : 'none';
		openEye.setAttribute('transform', `translate(0 ${EYE.y * lid}) scale(1 ${1 - lid})`);
		pupil.setAttribute('transform', `translate(${(x * inside).toFixed(2)} ${(y * inside).toFixed(2)})`);
	}

	function drawDream(progress: number) {
		[...dreams.children].forEach((letter, index) => {
			const shown = Math.min(1, Math.max(0, progress * 1.6 - index * 0.45));
			letter.setAttribute('opacity', String(Math.sin(shown * Math.PI)));
			letter.setAttribute(
				'transform',
				`translate(${312 + shown * 34 + index * 8} ${40 - shown * 62}) scale(${0.6 + shown * 0.7})`
			);
		});
	}

	/** From a position in the window to one on the canvas. */
	function toCanvas(x: number, y: number): Point {
		const box = canvas.getBoundingClientRect();
		const scale = 400 / box.width;
		return { x: (x - box.left) * scale, y: (y - box.top) * scale };
	}

	let isWaitingForHost = false;
	let isBusy = false;
	let performed = 0;

	/** Runs a gesture asked by the page, then lets the chameleon live its life again. */
	async function perform(gesture: (pose: ChameleonPose) => Promise<void>) {
		if (!pose || prefersReducedMotion()) return;
		isWaitingForHost = false;
		isBusy = true;
		clearTimeout(nextFidget);
		const turn = ++performed;
		await gesture(pose);
		if (turn !== performed) return; // interrupted by another one
		isBusy = false;
		live();
	}

	export const walk = (steps: number, seconds: number) => perform((pose) => pose.walk(steps, seconds));
	export const hop = () => perform((pose) => pose.hop());
	export const dance = () => perform((pose) => pose.dance());
	export const droop = () => perform((pose) => pose.droop());

	/** Catches something at a position of the window. */
	export function catchAt(x: number, y: number, onHit?: () => void) {
		if (prefersReducedMotion()) return onHit?.();
		return perform((pose) => pose.catch(toCanvas(x, y), onHit));
	}

	let nextFidget: ReturnType<typeof setTimeout> | undefined;
	let isOnScreen = false;
	let isAsleep = false;

	/** Small gestures one after the other while someone is there, then it falls asleep and nothing moves. */
	function live() {
		clearTimeout(nextFidget);
		if (!pose || !isOnScreen || isWaitingForHost || isBusy || prefersReducedMotion()) return;
		if (mood === 'asleep') {
			if (isSomeoneThere()) pose.fallAsleep().then(live);
			return;
		}
		if (!isSomeoneThere()) {
			if (!isAsleep && mood === 'calm') pose.fallAsleep();
			isAsleep = true;
			return;
		}
		if (isAsleep) {
			isAsleep = false;
			pose.wakeUp().then(live);
			return;
		}
		nextFidget = setTimeout(() => pose?.fidget().then(live), 500 + Math.random() * 1900);
	}

	function pet() {
		isPetted = true;
		perform((pose) => pose.enjoy()).then(() => (isPetted = false));
	}

	onMount(() => {
		pose = new ChameleonPose(draw);
		isWaitingForHost = isWaiting;
		draw();
		const followEye = { duration: 0.3, ease: 'power3.out', onUpdate: draw };
		const lookX = gsap.quickTo(look, 'x', followEye);
		const lookY = gsap.quickTo(look, 'y', followEye);
		const stopWatching = watchAttention({
			onPointer(x, y) {
				if (!isOnScreen || prefersReducedMotion()) return;
				const point = toCanvas(x, y);
				const way = { x: point.x - EYE.x, y: point.y - EYE.y };
				// The nearer the pointer, the smaller the move of the pupil.
				const reach = MAX_GAZE / Math.max(120, Math.hypot(way.x, way.y));
				lookX(way.x * reach - gaze.x);
				lookY(way.y * reach - gaze.y);
			},
			onChange: live
		});
		const observer = new IntersectionObserver(([entry]) => {
			isOnScreen = entry!.isIntersecting;
			live();
		});
		observer.observe(canvas);
		return () => {
			clearTimeout(nextFidget);
			observer.disconnect();
			stopWatching();
			gsap.killTweensOf([look, waveCircle]);
			pose?.destroy();
			pose = undefined;
		};
	});

	$effect(() => {
		void shownMood;
		draw();
	});

	$effect(() => {
		if (skin === newSkin) return;
		wornSkin = newSkin;
		newSkin = skin;
		if (prefersReducedMotion()) {
			wornSkin = skin;
			return;
		}
		const next = skin;
		gsap.fromTo(
			waveCircle,
			{ attr: { r: 0 } },
			{
				attr: { r: 340 },
				duration: 0.55,
				ease: 'power2.inOut',
				overwrite: true,
				onComplete: () => void (wornSkin = next)
			}
		);
	});
</script>

<!-- Decorative: the text next to it says what it means. Petting it is a wink, not a control. -->
<!-- svelte-ignore a11y_click_events_have_key_events, a11y_no_static_element_interactions -->
<svg bind:this={canvas} viewBox="0 0 400 270" aria-hidden="true" class="chameleon" onclick={pet}>
	<defs>
		<clipPath id="{drawing}-wave"><circle bind:this={waveCircle} cx="230" cy="150" r="0" /></clipPath>
		<g id="{drawing}-figure" fill="none" stroke-linecap="round" stroke-linejoin="round">
			<g bind:this={figure}>
				<path bind:this={tail} d={shapes.tail} style="stroke:var(--body)" stroke-width="18" />
				<path bind:this={farBackLeg} d={shapes.farBackLeg} style="stroke:var(--shade)" stroke-width="20" />
				<path bind:this={farFrontLeg} d={shapes.farFrontLeg} style="stroke:var(--shade)" stroke-width="20" />
				<path d={shapes.body} style="fill:var(--body)" />
				<path d={shapes.stripes} style="stroke:var(--stripe)" stroke-width="11" />
				<path bind:this={nearBackLeg} d={shapes.nearBackLeg} style="stroke:var(--body)" stroke-width="22" />
				<path bind:this={nearFrontLeg} d={shapes.nearFrontLeg} style="stroke:var(--body)" stroke-width="22" />
				<g bind:this={head}>
					<g bind:this={tongue} style="display:none">
						<path bind:this={tongueLine} style="stroke:var(--tongue)" stroke-width="11" />
						<circle bind:this={tongueTip} r="13" style="fill:var(--tongue)" />
						<path bind:this={prey} d={shapes.leaf} fill="#c9f24b" style="display:none" />
					</g>
					<path d={shapes.head} style="fill:var(--body)" />
					<path d={shownMood === 'sad' ? shapes.frown : shapes.smile} style="stroke:var(--shade)" stroke-width="7" />
					<circle cx={EYE.x} cy={EYE.y} r="31" style="fill:var(--shade)" />
					<g bind:this={openEye} style:display={mood === 'asleep' || mood === 'happy' ? 'none' : ''}>
						<circle cx={EYE.x} cy={EYE.y} r="23" fill="#fff" />
						<g bind:this={pupil} transform="translate({gaze.x} {gaze.y})">
							<circle cx={EYE.x} cy={EYE.y} r="12" fill="#0b2520" />
							<circle cx={EYE.x + 4} cy={EYE.y - 5} r="4" fill="#fff" />
						</g>
					</g>
					<path
						bind:this={closedEye}
						d={shownMood === 'happy' ? shapes.happyEye : shapes.closedEye}
						stroke="#fff"
						stroke-width="7"
						style:display={mood === 'asleep' || mood === 'happy' ? '' : 'none'}
					/>
				</g>
			</g>
		</g>
	</defs>
	<use href="#{drawing}-figure" style={skinVariables(wornSkin)} />
	{#if newSkin !== wornSkin}
		<use href="#{drawing}-figure" style={skinVariables(newSkin)} clip-path="url(#{drawing}-wave)" />
	{/if}
	<g bind:this={dreams} fill="none" stroke-width="6" stroke-linecap="round" stroke-linejoin="round">
		<path d="M0 0H16L0 18H16" opacity="0" style="stroke:var(--dream, currentColor)" />
		<path d="M0 0H16L0 18H16" opacity="0" style="stroke:var(--dream, currentColor)" />
	</g>
</svg>

<style>
	.chameleon {
		display: block;
		width: 100%;
		overflow: visible;
		pointer-events: none;
	}

	/* Only the drawing reacts, not the empty corners of its canvas. */
	.chameleon use {
		pointer-events: visiblePainted;
	}
</style>
