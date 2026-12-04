---
section: Changed behaviour
---
- **Console page components** ([#895](https://github.com/parttio/unified-testing-tool/issues/895),
  [#932](https://github.com/parttio/unified-testing-tool/issues/932)): the Unified Console page is built from Vaadin
  web components with the Aura theme, which it loads from `cdn.jsdelivr.net` when it opens, at the Vaadin version the
  Unified API is built with ([ADR 0030](../adr/0030-the-console-page-loads-its-vaadin-web-components-from-a-cdn.md)).
  **A person's console page now needs the network**: without the CDN, it says so instead of rendering broken. It
  sends nothing to vaadin.com, nor anywhere but the console's loopback endpoint. An AI Agent's `UnifiedConsole.java`
  needs no network, as before, and the Unified API's jar carries no JavaScript bundle.
