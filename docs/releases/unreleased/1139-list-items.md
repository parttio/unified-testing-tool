---
section: New
---
- **A list's items** ([#1139](https://github.com/parttio/unified-testing-tool/issues/1139)):
  `assertThat(list).hasItems("To do", "2. Fix a failing test")` checks all the items of a `UnifiedList`, in order,
  and retries, where `getItems()` reads them once: a breadcrumb or a menu that changes after a click. Each item's
  text is read as `withText(..)` reads it, its whitespace normalised. `hasItemsContaining(..)` checks a part of each
  item, `hasItemsMatching(..)` a regular expression for each, such as `"Recheck 2, \\d\\d:\\d\\d"`, and `hasItems()`
  a list without items. They read `see list … with items “To do”, “2. Fix a failing test”` in the User Steps.
