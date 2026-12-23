---
section: Fixed
---
- **Browserless names controls as a browser does** ([#1204](https://github.com/parttio/unified-testing-tool/issues/1204)):
  a field with a tag of its own that extends a Vaadin field, such as an add-on's `SuperTextField`, has its label as its
  accessible name, and the pickers inside a `DateTimePicker` have the names it gives them. Unnamed Controls no longer
  list those of the root view, which Browserless shows before the test opens its first page.
