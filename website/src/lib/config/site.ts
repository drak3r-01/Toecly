/** GitHub repository that hosts the app and its releases. */
export const GITHUB_OWNER = 'drak3r-01';
export const GITHUB_REPOSITORY = 'Toecly';

export const REPOSITORY_URL = `https://github.com/${GITHUB_OWNER}/${GITHUB_REPOSITORY}`;
export const RELEASES_PAGE_URL = `${REPOSITORY_URL}/releases`;
export const RELEASES_API_URL = `https://api.github.com/repos/${GITHUB_OWNER}/${GITHUB_REPOSITORY}/releases?per_page=1`;

/** Where GitHub Pages publishes the site. */
export const SITE_URL = `https://${GITHUB_OWNER}.github.io/${GITHUB_REPOSITORY}`;
