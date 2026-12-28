---
section: Migration
---
- **Dramafinder tests with your own base class are reported** ([#1005](https://github.com/parttio/unified-testing-tool/issues/1005)):
  a test that extends a project's own base class (`OrdersIT extends AbstractIT`, `AbstractIT extends SpringPlaywrightIT`)
  was skipped without a word. `FindTestClassesToMigrate` now lists both classes as skipped with the reason, and the
  migration leaves a Migration Marker on each. They are still not converted
  ([Which classes it skips](../migrating-from-dramafinder.md#which-classes-it-skips)).
