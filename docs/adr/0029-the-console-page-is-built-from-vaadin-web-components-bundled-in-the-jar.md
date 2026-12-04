---
status: superseded by ADR-0030
---

# The console page is built from Vaadin web components, bundled in the jar

The Unified Console's page for a person ([ADR 0026](0026-a-replay-holds-a-scenario-before-a-chosen-step-behind-a-loopback-unified-console.md)) grows from a list of answers into a working surface: the scenario's steps, an editable held step, and a grid of the page's components with filters ([#894](https://github.com/parttio/unified-testing-tool/issues/894)). We decide to build it from **Vaadin web components with the Aura theme, without Flow**. The components it uses are bundled while `unified-test-api` is built, with a Node the build installs itself, and the jar serves the bundle from the same loopback endpoint and token as the page. Nothing is fetched at runtime, so the page works offline. A Vaadin grid, tabs and dialogs do the work that hand-written HTML did badly, and the page looks like the applications its users test.

## Considered Options

- **Keep hand-written HTML and plain JavaScript.** No build step and no jar growth, but a filterable, virtualised grid, tabs and accessible dialogs would all be written and kept by hand.
- **A Flow view.** The held JVM is the application's test JVM, not an application; it has no Vaadin servlet of its own to serve a view.
- **Loading the components from a CDN.** Smallest jar, but the console then needs the network, which a loopback console and offline CI machines must not.

## Consequences

- `unified-test-api` gains a JavaScript build: a lockfile, exact versions, and the Vaadin web component version kept in step with the BOM. The jar grows by the bundle (measured in [#895](https://github.com/parttio/unified-testing-tool/issues/895)), so the bundle imports only the components the page uses.
- _Amended 2026-12-03 in [#895](https://github.com/parttio/unified-testing-tool/issues/895):_ the build is `frontend-maven-plugin`, which installs its own Node (cached in the local Maven repository) and runs `npm ci` from the committed lockfile, then **esbuild** from a short `build.mjs` in `unified-test-api/src/main/frontend`. esbuild rather than Vite: one script and one stylesheet, no dev server or HTML entry to configure, and the same bytes on every build. The theme's font is inlined in the stylesheet, so the page asks the console's endpoint for two files, each with the page's token, and the page's Content-Security-Policy allows only `'self'` and `data:`. Vaadin's development-time usage statistics, which its components would send from a page on `127.0.0.1`, are replaced by the package's own opt-out at build time. Every `@vaadin` package is pinned, transitive ones by `overrides`, and `ConsoleComponentsTest` fails when one differs from the version the Vaadin BOM names.
- _Amended 2026-12-03 in [#895](https://github.com/parttio/unified-testing-tool/issues/895):_ measured, the bundle is 414 KB of script and 199 KB of stylesheet (88 KB of it the Instrument Sans font), and `unified-test-api`'s jar grows from 853 KB to 1,064 KB, **+211 KB (+25%)**. The first build downloads Node (about 58 MB, then cached in the local Maven repository) and the npm packages; after that the bundle step takes a few seconds.
- AI Agents are unaffected: `UnifiedConsole.java` gets the same JSON answers as before.
- _Superseded 2026-12-04 in [#932](https://github.com/parttio/unified-testing-tool/issues/932) by [ADR 0030](0030-the-console-page-loads-its-vaadin-web-components-from-a-cdn.md):_ the page keeps its Vaadin web components and Aura, but loads them from a CDN; the bundle, Node and npm leave the build.
