---
section: Fixed
---
- **An option of a `CheckboxGroup`** ([#1199](https://github.com/parttio/unified-testing-tool/issues/1199)): on
  Browserless, `check()`, `uncheck()` and `click()` on it change the group's value and run its value-change listeners,
  as in a browser. They ticked the option and left the group's value as it was. An option disabled by the group's
  `setItemEnabledProvider(..)`, or a `RadioButtonGroup`'s, is `isDisabled()`, and can't be ticked.
