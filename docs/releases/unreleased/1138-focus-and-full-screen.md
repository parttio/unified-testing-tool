---
section: New
---
- **Focus and full screen** ([#1138](https://github.com/parttio/unified-testing-tool/issues/1138)): every Wrapper
  has `focus()`, a User Step that reads `focus button “Help”`, and the checks `assertThat(wrapper).hasFocus()`,
  `isFullScreen()` and `isNotFullScreen()`, which read `see heading “Help” focused` and `see div … full screen`.
  Focus is on the focused element or a field whose own input has it, not a component focus is merely inside.
  Browserless checks its own focus tracking, the application's `focus()` included; full screen needs a browser.
  `UnifiedElement` has `hasFocus()` and `isFullScreen()`
  ([ADR 0045](../adr/0045-focus-and-full-screen-are-checks-of-every-wrapper.md)).
