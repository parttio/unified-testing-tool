---
section: Migration
---
- **A size that becomes a class's `@Viewport` says the tests now skip on Browserless**
  ([#975](https://github.com/parttio/unified-testing-tool/issues/975),
  [#995](https://github.com/parttio/unified-testing-tool/issues/995)): `@Viewport` needs a real browser and is
  inherited, so the TestBench and Dramafinder Migration Recipes now write a marker on the class, for a window size
  and for a `resizeViewPortTo(..)` or `setViewportSize(..)` alike, saying that every test of the class, or of every
  class that extends a base class, is skipped on Browserless, and to move `@Viewport` to the tests whose layout
  depends on the size, or drop it, to keep them running there.
