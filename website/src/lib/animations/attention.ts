/**
 * Whether someone is there, and where their pointer is. Like the app, the page moves by itself for
 * 20 seconds after the last sign of life, then asks for no frame at all: endless animations heat computers up.
 */
const AWAKE_MILLIS = 20_000;

interface Watcher {
	onPointer(x: number, y: number): void;
	/** Called when someone comes back or leaves. */
	onChange(): void;
}

const watchers = new Set<Watcher>();
let isAwake = true;
let sleepTimer: ReturnType<typeof setTimeout> | undefined;

export const isSomeoneThere = () => isAwake && !document.hidden;

function noticeSign() {
	clearTimeout(sleepTimer);
	sleepTimer = setTimeout(() => setAwake(false), AWAKE_MILLIS);
	if (!isAwake) setAwake(true);
}

function setAwake(value: boolean) {
	isAwake = value;
	watchers.forEach((watcher) => watcher.onChange());
}

function onPointer(event: PointerEvent) {
	noticeSign();
	watchers.forEach((watcher) => watcher.onPointer(event.clientX, event.clientY));
}

function onVisibility() {
	watchers.forEach((watcher) => watcher.onChange());
}

/** Returns the function that stops watching. */
export function watchAttention(watcher: Watcher): () => void {
	if (watchers.size === 0) {
		window.addEventListener('pointermove', onPointer, { passive: true });
		window.addEventListener('pointerdown', onPointer, { passive: true });
		window.addEventListener('scroll', noticeSign, { passive: true });
		window.addEventListener('keydown', noticeSign);
		document.addEventListener('visibilitychange', onVisibility);
		noticeSign();
	}
	watchers.add(watcher);
	return () => {
		watchers.delete(watcher);
		if (watchers.size > 0) return;
		clearTimeout(sleepTimer);
		window.removeEventListener('pointermove', onPointer);
		window.removeEventListener('pointerdown', onPointer);
		window.removeEventListener('scroll', noticeSign);
		window.removeEventListener('keydown', noticeSign);
		document.removeEventListener('visibilitychange', onVisibility);
	};
}
