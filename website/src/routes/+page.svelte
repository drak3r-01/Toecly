<script lang="ts">
	import SiteHeader from '#lib/components/SiteHeader.svelte';
	import HeroSection from '#lib/components/HeroSection.svelte';
	import FeaturesSection from '#lib/components/FeaturesSection.svelte';
	import ScreenshotsSection from '#lib/components/ScreenshotsSection.svelte';
	import DownloadSection from '#lib/components/DownloadSection.svelte';
	import SiteFooter from '#lib/components/SiteFooter.svelte';
</script>

<SiteHeader />
<main>
	<HeroSection />
	<FeaturesSection />
	<ScreenshotsSection />
	<DownloadSection />
</main>
<SiteFooter />
