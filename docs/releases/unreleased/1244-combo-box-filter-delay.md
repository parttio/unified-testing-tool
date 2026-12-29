---
section: Faster
---
- **Combo boxes on Playwright** ([#1244](https://github.com/parttio/unified-testing-tool/issues/1244)): `typeText(..)`,
  `typeFilter(..)` and `selectItem(..)` no longer wait out the 500 ms Flow leaves after the last key before it asks the
  server for the items, when the server filters them. Each such call takes about half a second less.
