---
section: Fixed
---
- **Vaadin 8 Testing Tool: a combo box without text input** ([#969](https://github.com/parttio/unified-testing-tool/issues/969)):
  `selectItem` on a `ComboBox` with `setTextInputAllowed(false)` opens its popup with its button, pages to the item
  without typing and clicks it. The popup is closed after every item picked, filterable or not, so it no longer covers
  the button below the field.
