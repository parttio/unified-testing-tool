---
section: Changed behaviour
---
- **Console page components** ([#895](https://github.com/parttio/unified-testing-tool/issues/895),
  [#932](https://github.com/parttio/unified-testing-tool/issues/932),
  [#1036](https://github.com/parttio/unified-testing-tool/issues/1036)): the Unified Console page is built from Vaadin
  web components with the Aura theme, at the Vaadin version the Unified API is built with. It is the Unified Report's
  **live mode**: the report's layout, with the scenario's steps in its side panel and the held step and its tabs in
  its main area, and its components come from the Unified API's jar, served by the Replay's own endpoint. It needs no
  network and sends nothing to vaadin.com, nor anywhere but that endpoint. When the Replay ends, the page names its
  report.
