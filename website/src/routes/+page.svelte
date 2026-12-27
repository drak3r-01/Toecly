<script lang="ts">
	import SiteFooter from '#lib/components/SiteFooter.svelte';
	import SiteHeader from '#lib/components/SiteHeader.svelte';
	import AppTourSection from '#lib/sections/AppTourSection.svelte';
	import ColorsSection from '#lib/sections/ColorsSection.svelte';
	import DownloadSection from '#lib/sections/DownloadSection.svelte';
	import HeroSection from '#lib/sections/HeroSection.svelte';
	import QuestionsSection from '#lib/sections/QuestionsSection.svelte';
	import QuizSection from '#lib/sections/QuizSection.svelte';
	import WindowsSection from '#lib/sections/WindowsSection.svelte';
</script>

<SiteHeader />
<main>
	<HeroSection />
	<QuizSection />
	<AppTourSection />
	<QuestionsSection />
	<ColorsSection />
	<WindowsSection />
	<DownloadSection />
</main>
<SiteFooter />
