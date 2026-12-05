---
section: Fixed
---
- **Vaadin 8 Testing Tool: a grid row drawn out of view** ([#968](https://github.com/parttio/unified-testing-tool/issues/968)):
  a cell's component, a row click, a selection or row details act on a row that a lookup left drawn but scrolled out
  of the grid's body (after reading the grid to its end) once the grid has scrolled it back into view. Before, a click
  on a button in such a cell was intercepted by whatever was above the grid.
