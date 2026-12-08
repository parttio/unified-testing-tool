---
section: New
---
- **Unnamed controls** ([#722](https://github.com/parttio/unified-testing-tool/issues/722),
  [ADR 0038](../adr/0038-unnamed-controls-are-findings-read-from-the-view-diff-views.md)): a field, button or dialog
  with no label, text or accessible name, a field named only by its placeholder included, is reported once per test
  under the User Step after which it was first seen, on every Testing Tool, in the Findable View's words:
  `⚠ unnamed: text field (no name; placeholder “Nickname”)`. It shows in `user-steps.txt`, `user-steps.json`,
  `report.html`, `summary.json` and a run summary section, read from the View Diff views at no extra cost.
  `assertThat(page).hasNoUnnamedComponents()` checks a page, and `vaadin.testing.findings.unnamed=fail` fails a
  passing test that showed one ([Unnamed controls](../guide/reports-and-failures.md#unnamed-controls)).
