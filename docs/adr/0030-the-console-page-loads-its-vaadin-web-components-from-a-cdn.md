---
status: superseded by ADR-0039
---

# The console page loads its Vaadin web components from a CDN

The Unified Console's page for a person is built from Vaadin web components with the Aura theme, without Flow ([ADR 0029](0029-the-console-page-is-built-from-vaadin-web-components-bundled-in-the-jar.md)). We decide to **load them from a CDN when the page opens**, instead of bundling them into `unified-test-api`'s jar, which ADR 0029 decided: **no JavaScript toolchain in a Java library's build**, for now. Bundling made every build of `unified-test-api` install Node, run `npm ci` and esbuild, and reach `nodejs.org` and the npm registry, to serve one debugging page. The cost is that **the person's console page needs the network**; an AI Agent's `UnifiedConsole.java` never did, and is unchanged.

## Considered Options

- **Keep the bundle (ADR 0029).** Works offline, but a JavaScript build in a Java library, and +211 KB in its jar.
- **Load each package pre-bundled by the CDN** (jsDelivr's `+esm`, esm.sh). Fewer requests, but the CDN resolves each component's own dependencies from version ranges (`@vaadin/component-base@~25.3.5`, `lit@^3`), so the page would get whatever is newest within them, not the BOM's version, and shared dependencies resolved apart can define a custom element twice.
- **Self-host or cache the CDN's files.** Out of scope for now.

## Consequences

- The page loads the components' own ES modules, unbundled, from **one CDN, `cdn.jsdelivr.net`**, through an import map in its head: one URL prefix per package, at exact versions. The `@vaadin` packages are the version the Vaadin BOM names; Lit and the components' other dependencies are the versions that Vaadin version installs. Each module has one URL, so each custom element is defined once. The stylesheet is Aura's own `dist/aura.css`, which loads its font from beside it. About 230 small files on the first load, then from the browser's cache: the versioned URLs never change.
- `ConsoleComponentsTest` fails when a `@vaadin` version on the page differs from the BOM's, when a package is loaded at two versions, or when the page names a site other than the CDN.
- Vaadin's usage statistics stay off: served from `127.0.0.1`, the components take the page for development mode, so the import map points `@vaadin/vaadin-usage-statistics` at the package's own opt-out. The page's Content-Security-Policy allows scripts, styles and fonts from the CDN only, and `connect-src 'self'`: it sends nothing anywhere but the console's endpoint. `Referrer-Policy: no-referrer` keeps the page's URL, which holds the token, from the CDN.
  _Amended 2026-12-04 in [#933](https://github.com/parttio/unified-testing-tool/issues/933):_ the page's own script is a handful of small Lit components, plain ES modules in the jar that the endpoint serves under `/console/` with the token, mapped in the same import map so that their imports of one another carry it. They use the Lit the components use, from the same map: one Lit instance. The page has no inline script but the import map, which the Content-Security-Policy allows by its hash instead of `'unsafe-inline'`.
- The page stays hidden until its components are defined, so nothing on it is clicked or read before it is one. Without the CDN (a file that fails, or no answer in 20 s), the page says so plainly (`The console page needs cdn.jsdelivr.net to load its components, and can't reach it.`) instead of rendering broken.
- `unified-test-api`'s build has no Node, npm, lockfile or esbuild, and its jar no bundle: a plain `mvn verify` needs no npm registry or `nodejs.org`. Bumping `vaadin.version` means bumping the versions in the page's import map (CONTRIBUTING.md, "Build and run").
- _Amended 2026-12-08 in [#1032](https://github.com/parttio/unified-testing-tool/issues/1032), [ADR 0039](0039-the-unified-report-is-one-offline-page-of-vaadin-components-reading-the-runs-own-files.md):_ the Unified Report needs its components offline, from a prebuilt bundle committed to the repository, still with no Node in the build. Once the console page becomes the report's live mode ([#1036](https://github.com/parttio/unified-testing-tool/issues/1036)), it loads that bundle instead of the CDN, and this ADR is superseded.
- _Superseded 2026-12-09 in [#1036](https://github.com/parttio/unified-testing-tool/issues/1036):_ the console page is the Unified Report's live mode, served by the Replay's endpoint with `live-components.js`, the report's committed bundle with the held step's components and Lit, out of the jar. It loads nothing from the network: no import map of CDN URLs, no message for a missing CDN, and no `@NeedsConsoleCdn` to skip its tests. The build still runs no Node.
