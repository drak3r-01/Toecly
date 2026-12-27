import { shapes } from './shapes.ts';

const SEGMENTS = 60;

interface TailChain {
	start: DOMPoint;
	step: number;
	firstAngle: number;
	bends: number[];
}

let chain: TailChain | undefined;

/** Cuts the drawn tail into short segments. Bending all of them less unrolls the spiral without breaking it. */
function measure(): TailChain {
	const path = document.createElementNS('http://www.w3.org/2000/svg', 'path');
	path.setAttribute('d', shapes.tail);
	const step = path.getTotalLength() / SEGMENTS;
	const points = Array.from({ length: SEGMENTS + 1 }, (_, index) => path.getPointAtLength(index * step));
	const angles = Array.from({ length: SEGMENTS }, (_, index) =>
		Math.atan2(points[index + 1]!.y - points[index]!.y, points[index + 1]!.x - points[index]!.x)
	);
	const bends = angles.map((angle, index) => {
		if (index === 0) return 0;
		const bend = angle - angles[index - 1]!;
		return bend > Math.PI ? bend - 2 * Math.PI : bend < -Math.PI ? bend + 2 * Math.PI : bend;
	});
	return { start: points[0]!, step, firstAngle: angles[0]!, bends };
}

/** @param swing degrees, spread over the first third of the tail. */
export function tailPath(unroll: number, swing: number): string {
	if (unroll === 0 && swing === 0) return shapes.tail;
	const { start, step, firstAngle, bends } = (chain ??= measure());
	const push = (swing * Math.PI) / 180 / (SEGMENTS / 3);
	let { x, y } = start;
	let angle = firstAngle;
	let path = `M${x} ${y}`;
	bends.forEach((bend, index) => {
		angle += bend * (1 - unroll) + (index < SEGMENTS / 3 ? push : 0);
		x += Math.cos(angle) * step;
		y += Math.sin(angle) * step;
		path += `L${x.toFixed(1)} ${y.toFixed(1)}`;
	});
	return path;
}
