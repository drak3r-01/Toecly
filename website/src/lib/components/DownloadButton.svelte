<script lang="ts">
	import type { Component } from 'svelte';
	import { Download } from '@lucide/svelte';

	interface Props {
		label: string;
		hint: string;
		href: string;
		icon: Component;
		/** Tailwind classes for the colour of the button. */
		colorClasses: string;
	}

	let { label, hint, href, icon: PlatformIcon, colorClasses }: Props = $props();
</script>

<a
	{href}
	class="group flex items-center gap-4 rounded-3xl px-6 py-5 text-left shadow-[0_6px_0_rgb(0_0_0/0.12)] transition-transform duration-200 hover:-translate-y-1 active:translate-y-0.5 {colorClasses}"
>
	<PlatformIcon size={36} aria-hidden="true" />
	<span class="flex-1">
		<span class="block font-display text-xl font-bold">{label}</span>
		<span class="block text-sm opacity-80">{hint}</span>
	</span>
	<Download size={24} aria-hidden="true" class="transition-transform group-hover:translate-y-0.5" />
</a>
