---
section: Fixed
---
- **Selenium: a click right after a pick from a combo box** ([#983](https://github.com/parttio/unified-testing-tool/issues/983)):
  `selectItem`, `selectItems`, `deselectItems` and `getItems` on a `ComboBox` or `MultiSelectComboBox` return once
  the drop-down is closed, its closing animation included. In a theme that animates it, such as Lumo, the closing
  drop-down covered the component below for about 140 ms, and a click on it there failed as covered.
