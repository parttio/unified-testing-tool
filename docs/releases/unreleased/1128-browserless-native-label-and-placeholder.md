---
section: Fixed
---
- **A native field's `<label for>` and placeholder on Browserless** ([#1128](https://github.com/parttio/unified-testing-tool/issues/1128)):
  a field labelled by a `NativeLabel` with `setFor(..)` had its label twice in its accessible name ("Note Note"), and
  `withPlaceholder(..)` didn't find a Flow `Input`, whose placeholder is an attribute. Both now read as in a browser.
