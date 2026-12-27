<script lang="ts">
	import { EYE, shapes } from './shapes.ts';
	import { skinVariables, type SkinName } from './skins.ts';

	let { skin = 'green' }: { skin?: SkinName } = $props();
</script>

<!-- Close-up of the head, cropped like the app icon. The parent clips it with a leaf. -->
<svg viewBox="231 0 172 172" aria-hidden="true" style={skinVariables(skin)}>
	<path d={shapes.neck} style="fill:var(--body)" />
	<path d={shapes.head} style="fill:var(--body)" />
	<path d={shapes.smile} fill="none" style="stroke:var(--shade)" stroke-width="7" stroke-linecap="round" />
	<circle cx={EYE.x} cy={EYE.y} r="31" style="fill:var(--shade)" />
	<g class="eye">
		<circle cx={EYE.x} cy={EYE.y} r="23" fill="#fff" />
		<circle cx={EYE.x + 8} cy={EYE.y + 2} r="12" fill="#0b2520" />
		<circle cx={EYE.x + 12} cy={EYE.y - 3} r="4" fill="#fff" />
	</g>
</svg>

<style>
	svg {
		display: block;
		width: 100%;
	}

	path,
	circle {
		transition:
			fill 0.35s,
			stroke 0.35s;
	}

	.eye {
		transform-origin: 286px 104px;
	}

	:global(:is(a, button, label, li):hover) .eye {
		animation: blink 0.4s;
	}

	@keyframes blink {
		50% {
			transform: scaleY(0);
		}
	}
</style>
