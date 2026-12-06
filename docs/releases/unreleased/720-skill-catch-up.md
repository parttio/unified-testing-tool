---
section: Changed behaviour
---
- **The `write-unified-ui-tests` skill uses the newer outputs** ([#720](https://github.com/parttio/unified-testing-tool/issues/720)):
  it lists the scenarios before writing tests (and shows an inferred list first), reports what the tests don't cover,
  and says when to use `summary.json`, the comparison with another Testing Tool (`compare-dir`), the scenarios without
  a check, the server and console lines under a User Step with `hasNoErrors()`, the `ApplyDidYouMean` recipe and the
  Step Target of a failure. Its description says it applies wherever the project depends on `unified-test`, and the
  section `AddUnifiedTestingSkill` writes in `AGENTS.md` (or `CLAUDE.md`) says to write UI tests with it ahead of any
  other testing skill, such as Vaadin's `vaadin-browserless-testing`. Run the recipe again to update both.
