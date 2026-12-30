---
section: Changed behaviour
---
- **Grid text**: headers and cells read the same on every Testing Tool, trimmed and with each run of spaces or line
  breaks as one space. A cell `"Main  street"` now passes `hasCellText("Address", "Main street")` on Browserless too, and
  a cell with two blocks, a `Div` with `1` above a `Div` with `Turku`, reads `1 Turku` on Browserless, Playwright and Selenium (not on Vaadin 8): it read `1Turku` on
  Browserless and `1\nTurku` on Playwright. The checks, `column(..)` and `withCellText(..)` read the text you give them the same way, so an
  expected `"1\nTurku"` still passes. Change an expected `"1Turku"` on Browserless, and code that compares
  `getCellText(..)`, `getCellTexts()` or `getColumnHeaders()` with a text that holds line breaks or several spaces.
