# Toecly website

Showcase site of Toecly, in French and English: https://drak3r-01.github.io/Toecly/
Static SvelteKit site in TypeScript, with Tailwind CSS, GSAP, Lenis and Lucide.

## Commands

```sh
cd website
npm install
npm run dev      # local dev server
npm run check    # type check
npm test         # the sample questions are still those of the app
npm run build    # static site in website/build
```

Node 22.17 or newer is required.

## Layout

```
website/
  static/
    screens/<language>/      Screens of the app: phone-*.webp (drawn inside PhoneFrame) and window-*.webp
    clips/<language>/        Short recordings of the app, without sound
  src/
    app.css                  Colours, leaf shapes, springs, keys and entrances shared by all sections
    routes/                  The single page, its layout and the error page
    lib/
      sections/              One file per section of the page, in the order of +page.svelte
      components/            Header, footer and widgets shared by the sections
      chameleon/             The mascot: drawing, skins, joints and gestures (ported from the app)
      animations/            Scroll motion, entrances, flying leaves, springs
      quiz/                  The questions to try on the page
      i18n/                  French and English texts, language state
      releases/              Looks up the latest GitHub release for the download buttons
      config/site.ts         Repository name and URLs
```

## Animation rules

Same as in the app:

- **Nothing moves for ever.** The chameleon lives for 20 seconds after the last sign of life, then falls asleep.
  An idle page requests no frame. This is why the page does not use ScrollTrigger, whose frame loop never stops:
  use `watchScroll` and `scrollMotion` instead.
- **Reduced motion** jumps to the end states, and clips are replaced by still images.
- Everything is visible without JavaScript: entrances only hide things once `is-lively` is set (`app.html`).
- One shape, the leaf: two wide corners, two tight ones (`--leaf-*` in `app.css`).

## Images

They come from the real app, with demo progress. To replace them, export screens at 720 px wide (phone) or
1920 px wide (window) in WebP, and clips at 540 px wide in H.264, under the same names in both languages.

## Downloads

Release files are named after their tag (`toecly-v1.2.0.apk`), so a fixed `releases/latest/download/...`
link is not possible. The page asks the GitHub API for the newest release when it loads and links straight
to its `.apk` and `-windows.zip` files. If that fails, the buttons open the releases page.

## Deployment

`.github/workflows/website.yml` builds the site on each pull request and deploys it to GitHub Pages when
a change under `website/` reaches `main`. Pages must be set to the **GitHub Actions** source
(Settings > Pages > Build and deployment).
