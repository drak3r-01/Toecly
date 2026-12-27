<script lang="ts">
	import type { Snippet } from 'svelte';

	interface Props {
		/** A screen of the app, 412 x 915. */
		children: Snippet;
		/** The top of the screen is dark. */
		isDark?: boolean;
	}

	let { children, isDark = true }: Props = $props();
</script>

<div class={['phone', { dark: isDark }]}>
	<div class="body">
		<div class="screen">
			{@render children()}
			<svg class="status" viewBox="0 0 412 40" aria-hidden="true">
				<text x="28" y="26">10:26</text>
				<circle cx="206" cy="20" r="9" fill="#050a09" />
				<path d="M326 26h3v-4h-3zM331 26h3v-7h-3zM336 26h3V16h-3zM341 26h3V13h-3z" />
				<path d="M357 26l3.200-4a5 5 0 0 0-6.400 0zM351.600 19.400a8.600 8.600 0 0 1 10.800 0l1.600-2a11.200 11.200 0 0 0-14 0z" />
				<rect x="369.700" y="14.700" width="15" height="9.600" rx="2.800" fill="none" stroke="currentColor" stroke-width="1.400" />
				<rect x="371.600" y="16.600" width="10" height="5.800" rx="1.200" />
			</svg>
		</div>
	</div>
</div>

<style>
	.phone {
		container-type: inline-size;
		width: 100%;
		aspect-ratio: 440 / 943;
		color: #08332d;
	}

	.dark {
		color: #fff;
	}

	/* Sizes are those of a 440 px wide phone, in hundredths of its width. */
	.body {
		position: relative;
		height: 100%;
		border-radius: 14.1cqw;
		background: linear-gradient(135deg, #3b4a47, #0c1513 30%, #0a1210 70%, #42524e);
		box-shadow: 0 11cqw 20cqw -5cqw rgb(2 20 17 / 0.5);
	}

	.body::before {
		content: '';
		position: absolute;
		inset: 0.9cqw;
		border-radius: 13.2cqw;
		background: #050a09;
	}

	.screen {
		position: absolute;
		inset: 3.18cqw;
		overflow: hidden;
		border-radius: 10.9cqw;
	}

	.screen > :global(:is(img, video)) {
		position: absolute;
		inset: 0;
		width: 100%;
		height: 100%;
		object-fit: cover;
	}

	.status {
		position: absolute;
		inset: 0 0 auto;
		width: 100%;
		fill: currentColor;
		transition: color 0.3s;
	}

	.status text {
		font: 800 15px var(--font-body);
	}
</style>
