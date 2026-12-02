import { RELEASES_API_URL } from '#lib/config/site.ts';

export interface LatestRelease {
	/** Release tag, for example "v0.1.0". */
	version: string;
	/** Direct link to the Android .apk, if the release has one. */
	androidUrl: string | null;
	/** Direct link to the Windows .zip, if the release has one. */
	windowsUrl: string | null;
}

interface GithubAsset {
	name: string;
	browser_download_url: string;
}

interface GithubRelease {
	tag_name: string;
	assets: GithubAsset[];
}

/**
 * Release files are named after their tag (toecly-v0.1.0.apk), so a fixed
 * "releases/latest/download/<file>" link cannot work. We ask GitHub for the newest
 * release instead (pre-releases included). Returns null when there is no release
 * yet or GitHub is unreachable: the caller then links to the releases page.
 */
export async function fetchLatestRelease(): Promise<LatestRelease | null> {
	try {
		const response = await fetch(RELEASES_API_URL, {
			headers: { Accept: 'application/vnd.github+json' }
		});
		if (!response.ok) return null;

		const [release] = (await response.json()) as GithubRelease[];
		if (!release) return null;

		const findAssetUrl = (fileSuffix: string) =>
			release.assets.find((asset) => asset.name.endsWith(fileSuffix))?.browser_download_url ??
			null;

		return {
			version: release.tag_name,
			androidUrl: findAssetUrl('.apk'),
			windowsUrl: findAssetUrl('-windows.zip')
		};
	} catch {
		return null;
	}
}
