---
section: New
---
- **Typing into a combo box** ([#1225](https://github.com/parttio/unified-testing-tool/issues/1225)):
  `UnifiedComboBox.typeText("Oulu")` enters a value the combo box doesn't list, so the application's
  `CustomValueSetEvent` listener runs; the test fails when the combo box doesn't allow custom values.
  `typeFilter("Linn")` types without leaving the field, and `hasItems(..)` then checks the items offered, also those
  the server loads by what was typed. See [Typing into a combo box](../guide/components.md#typing-into-a-combo-box).
