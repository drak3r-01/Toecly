import gsap from 'gsap';
import { settle } from '#lib/animations/springs.ts';
import { TONGUE_AHEAD, type Point } from './shapes.ts';

type Timeline = gsap.core.Timeline;

/** What moves, in units of the canvas. The chameleon stands still when all are at zero. */
const REST = {
	/** 1 closes the eye. */
	lid: 0,
	/** Added to the pupil when it looks around by itself. */
	wanderX: 0,
	wanderY: 0,
	/** Positive unrolls the tail, negative rolls it tighter. */
	unroll: 0,
	/** Swings the tail, in degrees. */
	swing: 0,
	/** Tilts the head, in degrees. Positive looks down. */
	nod: 0,
	/** Height above the branch. */
	lift: 0,
	/** Positive stretches the body upwards, negative flattens it. */
	stretch: 0,
	/** Steps walked. The legs are straight at each whole number. */
	stride: 0,
	/** 0 = hidden, 1 = at tongueTarget. */
	tongue: 0,
	/** Progress of a "z" leaving the head of a sleeping chameleon. */
	dream: 0
};
type Joint = keyof typeof REST;

const pick = <T>(choices: readonly T[]): T => choices[Math.floor(Math.random() * choices.length)]!;

/**
 * The joints of a chameleon and its gestures, ported from ChameleonPose.kt in the app.
 * One gesture at a time: a new one interrupts the one before. Every gesture ends.
 */
export class ChameleonPose {
	readonly joints = { ...REST };
	tongueTarget: Point = TONGUE_AHEAD;
	hasCatch = false;
	private current?: Timeline;

	/** @param draw called on each frame while something moves. */
	constructor(private readonly draw: () => void) {}

	/** Resolves when the gesture ends or is interrupted. */
	private gesture(build: (timeline: Timeline) => void, isAsleep = false): Promise<void> {
		this.current?.kill();
		this.hasCatch = false;
		this.joints.stride = 0;
		this.joints.dream = 0;
		const timeline = gsap.timeline({ onUpdate: this.draw });
		this.current = timeline;
		// What an interrupted gesture left halfway goes back in place, unless this one moves it.
		const kept: Joint[] = isAsleep ? ['stride', 'dream', 'lid', 'nod', 'unroll'] : ['stride', 'dream'];
		for (const joint of Object.keys(REST) as Joint[]) {
			if (this.joints[joint] !== 0 && !kept.includes(joint)) this.to(timeline, joint, 0, settle.duration, 0, settle.ease);
		}
		build(timeline);
		return new Promise((resolve) => {
			timeline.eventCallback('onComplete', resolve);
			timeline.eventCallback('onInterrupt', resolve);
		});
	}

	private to(
		timeline: Timeline,
		joint: Joint,
		value: number,
		duration: number,
		position: gsap.Position = '>',
		ease: gsap.EaseString | gsap.EaseFunction = 'power2.inOut'
	) {
		timeline.to(this.joints, { [joint]: value, duration, ease, overwrite: 'auto' }, position);
	}

	/** Goes to a peak and back to rest. */
	private swingTo(timeline: Timeline, joint: Joint, peak: number, out: number, back: number, at: gsap.Position = '>') {
		this.to(timeline, joint, peak, out, at);
		this.to(timeline, joint, 0, back);
	}

	private addBlink(timeline: Timeline, at: gsap.Position = '>') {
		this.to(timeline, 'lid', 1, 0.07, at, 'none');
		this.to(timeline, 'lid', 0, 0.11, '>', 'none');
	}

	private addSteps(timeline: Timeline, steps: number, duration: number, at: gsap.Position = '>', ease = 'power2.inOut') {
		timeline.fromTo(this.joints, { stride: 0 }, { stride: steps, duration, ease }, at).set(this.joints, { stride: 0 });
	}

	private addFlick(timeline: Timeline, at: gsap.Position = '>') {
		timeline.call(() => void (this.tongueTarget = TONGUE_AHEAD), undefined, at);
		this.to(timeline, 'tongue', 1, 0.12, at, 'power2.out');
		this.to(timeline, 'tongue', 0, 0.15);
	}

	private addJump(timeline: Timeline, height: number, at: gsap.Position = '>') {
		const jump = gsap.timeline();
		this.to(jump, 'stretch', -0.07, 0.07, 0);
		this.swingTo(jump, 'unroll', 0.14, 0.17, 0.33, 0.07);
		this.to(jump, 'stretch', 0.07, 0.12, 0.07);
		this.to(jump, 'lift', height, 0.16, 0.07, 'power2.out');
		this.to(jump, 'lift', 0, 0.16, 0.23, 'power2.in');
		this.to(jump, 'stretch', -0.06, 0.06, 0.39);
		this.to(jump, 'stretch', 0, settle.duration, 0.45, settle.ease);
		timeline.add(jump, at);
	}

	/** A small gesture made while waiting. */
	fidget() {
		return this.gesture((timeline) => {
			this.to(timeline, 'stretch', 0.032, 0.7, 0);
			this.to(timeline, 'stretch', 0, 0.9, 0.7);
			switch (pick(['blink', 'blink', 'tail', 'look', 'step', 'nod', 'tongue'])) {
				case 'blink':
					this.addBlink(timeline, 0);
					if (Math.random() < 0.5) this.addBlink(timeline);
					break;
				case 'tail':
					this.swingTo(timeline, 'unroll', 0.2, 0.52, 0.9, 0);
					this.swingTo(timeline, 'swing', -14, 0.42, 0.7, 0);
					break;
				case 'look': {
					const [x, y] = pick([[-18, -4], [-8, -13]] as const);
					this.swingTo(timeline, 'nod', -6, 0.26, 0.7, 0);
					this.to(timeline, 'wanderX', x, 0.24, 0);
					this.to(timeline, 'wanderY', y, 0.24, 0);
					this.addBlink(timeline, 0.74);
					this.to(timeline, 'wanderX', 0, 0.26, 0.92);
					this.to(timeline, 'wanderY', 0, 0.26, 0.92);
					break;
				}
				case 'step':
					this.swingTo(timeline, 'swing', 12, 0.3, 0.5, 0);
					this.addSteps(timeline, 2, 0.7, 0);
					break;
				case 'nod':
					this.addBlink(timeline, 0);
					this.swingTo(timeline, 'nod', 8, 0.26, 0.46, 0);
					break;
				case 'tongue':
					this.addFlick(timeline, 0);
			}
		});
	}

	/** Walks on the spot: whoever draws the chameleon moves it. */
	walk(steps: number, seconds: number) {
		return this.gesture((timeline) => this.addSteps(timeline, steps, seconds, 0));
	}

	/** Jumps for joy, the tail unrolling in the air. */
	hop(height = 26) {
		return this.gesture((timeline) => this.addJump(timeline, height, 0));
	}

	/** For a good result: hops, swings its tail and nods in rhythm. */
	dance() {
		return this.gesture((timeline) => {
			this.addJump(timeline, 30, 0);
			this.addJump(timeline, 30, 0.55);
			[1, -1, 1].forEach((side, beat) => {
				const at = 1.15 + beat * 0.36;
				this.swingTo(timeline, 'swing', 14 * side, 0.17, 0.19, at);
				this.swingTo(timeline, 'stretch', -0.05, 0.17, 0.19, at);
				this.swingTo(timeline, 'nod', -7 * side, 0.17, 0.19, at);
			});
			this.addJump(timeline, 36, 2.23);
		});
	}

	/** The tongue shoots out to a point of the canvas, sticks to it and brings a leaf back. */
	catch(target: Point, onHit?: () => void) {
		return this.gesture((timeline) => {
			this.tongueTarget = target;
			this.joints.tongue = 0;
			this.to(timeline, 'nod', -3, 0.06, 0);
			this.to(timeline, 'tongue', 1, 0.15, 0.06, 'power2.out');
			timeline.call(() => {
				this.hasCatch = true;
				onHit?.();
			});
			this.to(timeline, 'nod', 0, settle.duration, 0.21, settle.ease);
			this.to(timeline, 'tongue', 0, 0.24, 0.25);
			timeline.call(() => void (this.hasCatch = false));
			this.addJump(timeline, 24, 0.5);
		});
	}

	/** Disappointed: the head and the tail drop, then come back up. */
	droop() {
		return this.gesture((timeline) => {
			this.swingTo(timeline, 'unroll', -0.05, 0.26, 0.9, 0);
			this.swingTo(timeline, 'stretch', -0.05, 0.22, 0.8, 0);
			this.to(timeline, 'nod', 9, 0.22, 0);
			this.to(timeline, 'nod', 0, 0.5, 0.72);
		});
	}

	/** What it does when it is touched. */
	enjoy() {
		return this.gesture((timeline) => {
			switch (pick(['jump', 'tail', 'dance'])) {
				case 'jump':
					this.addFlick(timeline, 0);
					this.addJump(timeline, 30, 0);
					break;
				case 'tail':
					this.swingTo(timeline, 'nod', -8, 0.2, 0.7, 0);
					this.to(timeline, 'unroll', 0.3, 0.36, 0);
					this.to(timeline, 'unroll', 0, 1.1, 0.36, 'elastic.out(1, 0.4)');
					break;
				case 'dance':
					[1, -1, 1, -1].forEach((side, beat) => {
						this.swingTo(timeline, 'swing', 12 * side, 0.13, 0.13, beat * 0.26);
						this.swingTo(timeline, 'nod', 6 * side, 0.13, 0.13, beat * 0.26);
					});
			}
		});
	}

	/** Closes its eye, rolls its tail and breathes a few more times before it stops moving. */
	fallAsleep() {
		return this.gesture((timeline) => {
			this.to(timeline, 'nod', 5, 0.9, 0);
			this.to(timeline, 'unroll', -0.03, 0.9, 0);
			this.to(timeline, 'lid', 1, 0.7, 0);
			[0.8, 3, 5.2].forEach((at) => {
				timeline.fromTo(this.joints, { dream: 0 }, { dream: 1, duration: 1.9, ease: 'none' }, at);
				this.swingTo(timeline, 'stretch', 0.03, 1.1, 1.1, at);
			});
			timeline.set(this.joints, { dream: 0 });
		}, true);
	}

	/** Stretches after a sleep. */
	wakeUp() {
		return this.gesture((timeline) => {
			this.swingTo(timeline, 'unroll', 0.12, 0.2, 0.4, 0);
			this.swingTo(timeline, 'stretch', 0.08, 0.18, 0.3, 0);
		});
	}

	destroy() {
		this.current?.kill();
	}
}
