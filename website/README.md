# Toecly website

Static showcase site for Toecly, with buttons to download the latest Android and Windows builds.
Built with SvelteKit (static adapter), TypeScript, Tailwind CSS, GSAP + ScrollTrigger, Lenis and Lucide.

## Commands

```sh
cd website
npm install
npm run dev      # local dev server
npm run check    # type check
npm run build    # static site in website/build
```

Node 22.17 or newer is required.

## Layout

```
website/
  static/                    Files served as is (logo, favicon, app screenshots)
  src/
    app.css                  Tailwind setup, brand colours and fonts
    routes/                  The single page (+page.svelte) and its layout
    lib/
      components/            One file per page section or widget
      animations/            Scroll animations and smooth scrolling (all respect reduced motion)
      i18n/                  French and English texts, language state
      releases/              Looks up the latest GitHub release for the download buttons
      config/site.ts         Repository name and URLs
```

## Downloads

Release files are named after their tag (`toecly-v1.2.0.apk`), so a fixed `releases/latest/download/...`
link is not possible. The page asks the GitHub API for the newest release when it loads and links straight
to its `.apk` and `-windows.zip` files. If that fails, the buttons open the releases page.

## Deployment

`.github/workflows/website.yml` builds the site on each pull request and deploys it to GitHub Pages when
a change under `website/` reaches `main`. Pages must be set to the **GitHub Actions** source
(Settings > Pages > Build and deployment).
