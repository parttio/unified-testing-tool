---
section: New
---
- **The Vaadin 8 Testing Tool, for a Parity Check** ([#948](https://github.com/parttio/unified-testing-tool/issues/948)):
  `unified-test-vaadin8` runs the tests marked `@ParityCheck` on a Vaadin 8 application through TestBench 5.4, with
  `vaadin.testing.tool=vaadin8`, from a Maven profile of its own (never with `unified-test-selenium`). A vaadin8 run
  skips the other tests, saying they are not part of the Parity Check. It supports text fields, Button,
  Notification, Grid (rows, cells, headers, lazy rows, selection, row clicks), a layout found by its id, and Labels
  (`withClassName("v-label")`). A nameless button is named by its image icon's alt text, then by its tooltip. Paths
  are the migrated application's: push-state as they are, or after `#!` with
  `vaadin.testing.vaadin8.fragment-navigation=true`. Everything else, `navigate(View.class)`, `isAt` and Escape
  Hatches fail with "… is not supported on Vaadin 8". Sorting, row details and column ids come later.
