---
section: Changed behaviour
---
- **`summary.md` and the build log follow the To do list**
  ([#1086](https://github.com/parttio/unified-testing-tool/issues/1086)): `summary.md`, and the GitHub job summary
  with it, opens with the report's sentence of what the run found, then the To-dos in the report's order and words,
  each linked to its page (`report.html#todo=N`), and Later in a line; its sections say *test*, not *scenario*
  (*Failed tests*, *Tests without a check*), and so does a Parity Check's verdict (`41 of 44 tests pass`). Every run
  now ends its log with the report's link and the next To-do (`Next to do: 1. Fix a failing test — … →
  file://…/report.html#todo=1`, or `Nothing to do.`), not only a run with videos, whose line is now `Videos: …`.
  `summary.json`'s To-dos carry their `name` ([reports and failures](../guide/reports-and-failures.md#the-run-summary)).
