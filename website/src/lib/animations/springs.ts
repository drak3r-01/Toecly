/** A spring as GSAP tween settings, with the same two numbers as Compose (see ToeclyMotion.kt in the app). */
export function spring(dampingRatio: number, stiffness: number) {
	const frequency = Math.sqrt(stiffness);
	const damping = dampingRatio * frequency;
	const damped = frequency * Math.sqrt(1 - dampingRatio ** 2);
	const duration = 6 / damping;
	const ease = (progress: number) => {
		if (progress >= 1) return 1;
		const time = progress * duration;
		return 1 - Math.exp(-damping * time) * (Math.cos(damped * time) + (damping / damped) * Math.sin(damped * time));
	};
	return { duration, ease };
}

/** A joint of the chameleon going back in place. */
export const settle = spring(0.6, 320);
