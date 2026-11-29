---
section: Fixed
---
- **`setViewport(..)` waits for the server, not for a fixed time** ([#760](https://github.com/parttio/unified-testing-tool/issues/760)):
  on a slow page, the server sometimes hadn't heard of the new size by the next User Step, so a read of what it
  renders saw the old size. With `@UnifiedSpringBootTest`, `page.setViewport(..)` now waits until the server has the
  new size (a test-only endpoint, `/__unified/window-size`, answers it from Flow's `Page.windowSizeSignal()`), then
  for server idle. Without it, it still waits Flow's 300 ms resize debounce. Adapters gain
  `AdapterSession.heardViewport()` ([ADR 0011](../adr/0011-responsive-testing-viewports-layout-findings-viewport-comparison.md)).
