---
section: Fixed
---
- **A Template made ambiguous is still read where the step acted in it** ([#1014](https://github.com/parttio/unified-testing-tool/issues/1014)):
  once a second panel of the same class is added, the View Diffs keep reading inside the panel a User Step acted in,
  so a change inside it is still seen. When they can't tell which panel it was, the action lists
  `? orders panel: not read (2 match)` after its View Changes, in `user-steps.txt`, `report.html`
  and `user-steps.json` (`templatesNotRead`), instead of reading as Changed nothing.
