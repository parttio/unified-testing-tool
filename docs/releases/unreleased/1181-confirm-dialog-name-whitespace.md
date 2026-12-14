---
section: Fixed
---
- **A confirm dialog's name in a User Step reads as the user reads it**
  ([#1181](https://github.com/parttio/unified-testing-tool/issues/1181)): answering a `UnifiedConfirmDialog`
  names it in the User Step by its header, else its message, now stripped and with each run of whitespace one space,
  as the text filters compare it ([locating](../spec/04-locating.md)). A message the application wrote as
  `" Leave  the\npage? "` reads `confirm “Leave the page?”`, no longer with its padding, double space and line break.
