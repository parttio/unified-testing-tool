---
section: Migration
---
- **Dramafinder calls on `this`** ([#1240](https://github.com/parttio/unified-testing-tool/pull/1240)): the Dramafinder Migration Recipe gave a helper the page but forgot it where the test
  called the helper as `this.save()`, or passed it as `this::save`, so the test didn't compile. It now writes
  `this.save(page)` and `() -> this.save(page)`, and such a test requires Playwright when the helper does.
