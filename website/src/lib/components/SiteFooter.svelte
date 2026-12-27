<script lang="ts">
	import { RELEASES_PAGE_URL, REPOSITORY_URL } from '#lib/config/site.ts';
	import { language } from '#lib/i18n/language.svelte.ts';
	import Wordmark from './Wordmark.svelte';
</script>

<footer>
	<a href="#top" class="logo" aria-label={language.text.header.home}><Wordmark /></a>
	<p>{language.text.footer.trademark}</p>
	<ul>
		<li><a href={REPOSITORY_URL}>{language.text.footer.source}</a></li>
		<li><a href={RELEASES_PAGE_URL}>{language.text.footer.releases}</a></li>
		<li><a href="{REPOSITORY_URL}/issues">{language.text.footer.report}</a></li>
	</ul>
</footer>

<style>
	footer {
		display: grid;
		gap: 1.5rem 3rem;
		align-items: center;
		padding: 2.5rem 1.5rem;
		color: var(--color-jungle-soft);
		background: #06251f;
	}

	.logo {
		width: 7.5rem;
		color: #fff;
	}

	p {
		max-width: 34rem;
		font-size: 0.95rem;
	}

	ul {
		display: flex;
		flex-wrap: wrap;
		gap: 0.25rem 1.5rem;
	}

	li a {
		display: inline-block;
		padding-block: 0.6rem;
		font-weight: 800;
		text-decoration: underline;
		text-decoration-color: var(--color-fill);
		text-decoration-thickness: 2px;
		text-underline-offset: 5px;
	}
	li a:hover {
		color: var(--color-lime);
	}

	@media (min-width: 62rem) {
		footer {
			grid-template-columns: auto 1fr auto;
			padding-inline: max(1.5rem, calc(50vw - 37rem));
		}
	}
</style>
