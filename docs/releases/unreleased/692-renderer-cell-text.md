---
section: Fixed
---
- **Grid cells a renderer draws** ([#692](https://github.com/parttio/unified-testing-tool/issues/692)): on
  Browserless, a cell of a column drawn by a `LitRenderer` or an application's own `Renderer` read `null`, with no
  message, so a check compared `null`. `getCellText(..)`, `getCellTexts()` and `withCellText(..)` on such a column
  now fail at once, naming the column, the renderer and `@RequiresBrowser`. `describe()` and the failure evidence
  show `(renderer Browserless can't read)` in that column and still find rows by the others. Playwright and Selenium
  read the text as before ([guide](../guide/grid.md#text-a-renderer-draws),
  [gaps](../spec/appendix-gaps.md#browserless-test)).
