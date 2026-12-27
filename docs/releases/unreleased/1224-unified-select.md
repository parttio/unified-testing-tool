---
section: New
---
- **Select** ([#1224](https://github.com/parttio/unified-testing-tool/issues/1224)): `page.find(UnifiedSelect.class)`
  finds Flow's `Select`, with the actions and checks of `UnifiedComboBox`: `selectItem("Price")`, `clear()`,
  `getSelectedItem()`, `getItems()`, `hasSelectedItem(..)`, `hasNoSelectedItem()`, `hasItems(..)`. A disabled item and
  a read-only select can't be picked, on every Testing Tool. Failures and reports now list a page's selects too, so
  `hasNoUnnamedComponents()` fails on a select without a label or an `aria-label`
  ([Select](../guide/components.md#select)).
