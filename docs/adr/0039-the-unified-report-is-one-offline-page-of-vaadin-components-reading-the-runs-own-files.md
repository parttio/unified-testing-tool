---
status: accepted
---

# The Unified Report is one offline page of Vaadin web components, reading the run's own files

A run's evidence is shown by five pages built three ways: Java strings (`RunReport`, `TreePage`, `ViewportComparisonReport`), hand-written JavaScript (the Video Walkthrough's player) and Vaadin web components from a CDN (the console page, ADR 0030). Each shows one scenario's User Steps with one more thing beside them (#1030). We decide to replace them with **one page, the Unified Report: Vaadin web components with Aura, from a prebuilt bundle committed to the repository and written next to the page, reading a `data.js` the run writes**, so that it opens offline from a downloaded CI artifact, and a Java build still needs no Node. Decided in #1032, after three rounds of prototypes (`prototype-unified-report/` at commit 09fe04e00d58202d6df1686080f819bc363097e9).

## Decisions

- **Page technology: Vaadin web components and Aura, without Flow**, for every view, static and live. The report needs a grid that filters and scrolls thousands of rows, an app layout with a drawer, a side nav, details sections and badges; written by hand, they are the code ADR 0029 set out not to keep.
- **The components come from a prebuilt bundle committed to the repository**, not from a CDN and not from a JavaScript build in Maven.
  - A maintainer script, run with Node when `vaadin.version` is bumped, builds one script and one stylesheet (Aura, with its font inlined) from the exact `@vaadin` versions the BOM names, importing only the components the page uses. The two files are committed under `unified-test-api`'s resources with the components' licences.
  - `mvn verify` copies them; it installs no Node and reaches no npm registry, as ADR 0030 wanted. A test fails when the bundle's Vaadin version differs from the BOM's.
  - The run writes them into the evidence directory beside the page, once per run, not inlined into every page.
- **Data from disk: the run writes `data.js`** (`window.unifiedReport = {...}`) next to the page, loaded by a `<script>`, since a page opened from `file://` can't `fetch()` JSON. It holds what `summary.json` and each test's `user-steps.json` hold, and nothing they don't: anything the page shows is added to them first, so an AI Agent reads what the person sees. Screenshots, trees and videos stay files and are linked, not inlined (eight scenarios' pictures inlined made a 3 MB page).
- **Name and entry point: `report.html`**, at the same path in the evidence directory. The guide, the skill, the CI log and `summary.json` already name it. `<name>.tree.html` and `viewport-comparison.html` become views of it.
- **Video from disk.** The Video Walkthrough becomes the report's Video section, a `<video>` on `video.webm` beside the page. In the prototype, Chromium played it and seeked from `file://`. ADR 0036 rejected opening the player as a file because a plain file server answers no range requests; a `file://` URL needs none. #1034 checks Firefox and Safari; if both seek, the walkthrough's endpoint is removed, and if either doesn't, the endpoint stays for that browser only.
- **Terms.** *Unified Report* is a glossary term. The Unified Console stays a concept of its own, since an AI Agent uses it with no page at all; its page for a person becomes the Unified Report's **live mode**: the report served by the Replay's endpoint, with the console's controls on the held step (#1036).

## Considered Options

- **Plain HTML, CSS and JavaScript, no components.** No bundle at all, but the grid, drawer and details are written and kept by hand, and the report would look unlike the console and the applications it tests.
- **Components from the CDN, as the console page loads them (ADR 0030).** Nothing committed, but `report.html` must open from a downloaded artifact on a machine that may have no network, and a CI log's link is opened long after the run.
- **A JavaScript build in Maven (ADR 0029).** The same bundle, rebuilt on every `mvn verify`, with the Node, npm and network that ADR 0030 removed. A committed bundle changes only when Vaadin does.
- **Everything inlined into one HTML file, as `report.html` is today.** One file to send, but every page carries the bundle, and a run's pictures make it megabytes; screenshots are files already.
- **A new name for the page** (`index.html`, `unified-report.html`). Every link and document that names `report.html` would change for nothing a reader gains.

## Consequences

- The repository holds a generated bundle of several hundred kilobytes, replaced when Vaadin is bumped; its diff is not reviewed line by line. The bundle of every free component the prototypes used is 1.2 MB of script (311 KB gzipped) and 198 KB of stylesheet; the page's own set is smaller (ADR 0029 measured 414 KB and 199 KB for the console's). `unified-test-api`'s jar grows by it, and each evidence directory by one copy.
- The console page loads the same bundle from the Replay's endpoint instead of the CDN, so ADR 0030 is superseded once live mode replaces it (#1036); until then it keeps its import map.
  _Amended 2026-12-09 in [#1036](https://github.com/parttio/unified-testing-tool/issues/1036):_ done. Live mode loads `live-components.js`, a second output of the same build: the report's components, the held step's (text area, switch, tabs, confirm dialog, multi-select combo box, notification) and Lit, exposed as `window.UnifiedLit` for the console's own Lit modules, which stay plain ES modules served over the endpoint. Only the endpoint serves it; a run's evidence directory gets `vaadin-components.js` alone. In live mode the report's layout holds the console: the top bar in its navbar, the steps in its side panel (stacked above below 830 px, beside the application's browser), the held step and the Page now | Conversation tabs in its main area. When the Replay ends, the page names its report, the Unified Report the test writes as it finishes, since an `http:` page can't open a `file:` one.
- Vaadin's usage statistics are switched off in the bundle, as ADR 0029 did: opened from `file://` or `127.0.0.1`, the components take the page for development mode.
- `RunReport`, `TreePage`, `ViewportComparisonReport` and the walkthrough's player page are removed as their views land (#1033–#1036).
- _Amended 2026-12-10 by [ADR 0040](0040-a-review-server-started-by-a-build-goal-runs-only-the-runs-own-build-lines.md):_ the page can also be served, by the Review Server that `mvn unified:review` starts. Served, its buttons record a video, recheck, apply a fix and Replay; opened from disk, it is read-only, as decided here, and shows the goal's line under each button.
