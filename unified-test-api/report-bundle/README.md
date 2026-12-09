# The Unified Report's Vaadin bundle

The Unified Report opens from disk, offline, so it can't load its Vaadin web components from a CDN, and `mvn verify` runs no Node ([ADR 0039](../../docs/adr/0039-the-unified-report-is-one-offline-page-of-vaadin-components-reading-the-runs-own-files.md)). This folder builds them once into two committed files beside the report's page, in `../src/main/resources/com/vaadin/testing/unified/internal/report/`:

- `vaadin-components.js`: the components `report-components.js` imports, and the icons `ICONS` in `build.mjs` names, as one classic script (Chromium refuses a module script from a `file://` page). Load it with `defer`: it touches `document.body` as it runs.
- `aura.css`: the Aura theme, its font inlined.
- `live-components.js`: the Unified Report's live mode (#1036): the same components, those of a Replay's held step (`live-components.js` here imports them), and Lit, as `window.UnifiedLit`, which the console's modules import through `lit.js`. A Replay's console serves it from the jar; it is never copied into an evidence directory.

Rebuild them when `vaadin.version` changes, or when the page needs another component or icon:

1. Set every `@vaadin/…` version in `package.json`, `devDependencies` and `overrides`, to the BOM's (`@vaadin/vaadin-usage-statistics` and `@vaadin/vaadin-development-mode-detector` keep their own).
2. `npm install`, then check that `npm ls --all | grep @vaadin/` shows no other version; add one that does to `overrides`.
3. `npm run build`, and commit `package.json`, `package-lock.json` and the two files.

`ReportComponentsTest` fails while the lockfile or the bundle's banner names another version than the BOM. Every import grows the jar and every evidence directory: `@vaadin/tooltip` is left out because it brings a Markdown parser with it.
