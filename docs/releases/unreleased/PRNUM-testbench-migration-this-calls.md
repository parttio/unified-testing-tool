---
section: Migration
---
- **TestBench calls on `this` and `super`** ([#PRNUM](https://github.com/parttio/unified-testing-tool/pull/PRNUM)): the TestBench Migration Recipe gave a helper the
  page but forgot it where the test called the helper as `this.save()` or `super.save()`, or passed it as `this::save`,
  so the test didn't compile. It now writes `this.save(page)` and `() -> this.save(page)`, and migrates `this.$(..)`
  and the other TestBench calls on `this` as it does without `this`.
