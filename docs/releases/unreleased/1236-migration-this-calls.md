---
section: Migration
---
- **Calls on `this` and `super`** ([#1236](https://github.com/parttio/unified-testing-tool/pull/1236)): the Browserless Migration Recipe took `this` for a Browserless window, so a test that
  called its own helper as `this.open()`, or used `this` at all, got stray `BrowserlessUIContext` lines and didn't
  compile, and one with `this.$(..)` or `super.navigate(..)` could stop the recipe. They now migrate as the same calls
  without `this`, and a helper passed as `this::open` becomes `() -> this.open(page)`.
