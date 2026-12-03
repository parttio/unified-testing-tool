---
section: Changed behaviour
---
- **Console page components** ([#895](https://github.com/parttio/unified-testing-tool/issues/895)): the Unified API's
  jar carries the Vaadin web components and the Aura theme the Unified Console page is being rebuilt with, about
  210 KB ([ADR 0029](../adr/0029-the-console-page-is-built-from-vaadin-web-components-bundled-in-the-jar.md)). The
  console's loopback endpoint serves them with the page's token; nothing is fetched from the network. The page's
  `find` button is the first Vaadin component on it.
