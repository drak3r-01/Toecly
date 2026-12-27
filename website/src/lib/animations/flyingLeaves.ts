import { prefersReducedMotion } from './prefersReducedMotion.ts';

const COLORS = ['#c9f24b', '#1fc98b', '#ff6fa3', '#ffcb3d', '#9b7bff'];
const STEPS = 14;

interface Flight {
	/** Position in pixels at a time from 0 to 1. */
	at(time: number): { x: number; y: number; opacity: number };
	size: number;
	millis: number;
}

function throwLeaf(host: HTMLElement, index: number, { at, size, millis }: Flight) {
	const leaf = document.createElement('div');
	leaf.setAttribute('aria-hidden', 'true');
	leaf.style.cssText = `position:absolute;left:0;top:0;width:${size}px;height:${size * 0.62}px;border-radius:90% 8%;background:${COLORS[index % COLORS.length]};pointer-events:none`;
	host.append(leaf);
	const turn = Math.random() * 360;
	const spin = (Math.random() - 0.5) * 900;
	const frames = Array.from({ length: STEPS + 1 }, (_, step) => {
		const time = step / STEPS;
		const { x, y, opacity } = at(time);
		return { transform: `translate(${x}px, ${y}px) rotate(${turn + spin * time}deg)`, opacity };
	});
	leaf.animate(frames, { duration: millis, fill: 'both' }).finished.finally(() => leaf.remove());
}

let page: HTMLElement | undefined;

function pageHost(): HTMLElement {
	if (!page) {
		page = document.createElement('div');
		page.className = 'flying-leaves';
		document.body.append(page);
	}
	return page;
}

/** Leaves thrown all around a point of the window, as when the app says "well caught". */
export function burstLeaves(clientX: number, clientY: number, count = 16) {
	if (prefersReducedMotion()) return;
	const originX = clientX + window.scrollX;
	const originY = clientY + window.scrollY;
	for (let index = 0; index < count; index++) {
		const angle = (2 * Math.PI * (index + Math.random())) / count;
		const force = 70 + Math.random() * 110;
		throwLeaf(pageHost(), index, {
			size: 14 + Math.random() * 16,
			millis: 900,
			at: (time) => {
				const way = 1 - (1 - time) ** 3;
				return {
					x: originX + Math.cos(angle) * force * 1.3 * way,
					y: originY + (Math.sin(angle) * force - 40) * way + 130 * time * time,
					opacity: Math.min(1, (1 - time) * 2.5)
				};
			}
		});
	}
}

/** Leaves falling once over the whole element, which must be positioned and clip its content. */
export function rainLeaves(host: HTMLElement, count = 40) {
	if (prefersReducedMotion()) return;
	const { width, height } = host.getBoundingClientRect();
	for (let index = 0; index < count; index++) {
		const left = Math.random() * width;
		const phase = Math.random() * 7;
		throwLeaf(host, index, {
			size: 14 + Math.random() * 16,
			millis: 2200 + Math.random() * 1600,
			at: (time) => ({
				x: left + Math.sin(time * 7 + phase) * width * 0.05,
				y: -40 + (height + 40) * time,
				opacity: Math.min(1, (1 - time) * 4)
			})
		});
	}
}
