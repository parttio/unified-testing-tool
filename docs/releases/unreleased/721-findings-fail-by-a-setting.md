---
section: New settings
---
- **Fail by a setting** ([#721](https://github.com/parttio/unified-testing-tool/issues/721),
  [ADR 0037](../adr/0037-a-finding-fails-a-passing-test-only-by-its-own-setting.md)): each kind of Finding has a
  setting, `report` (the default) or `fail`. `vaadin.testing.findings.no-check=fail` fails a passing test that ends
  without a check (not one that used the Escape Hatch), and `vaadin.testing.findings.errors=fail` one that logged an
  error `hasNoErrors()` would count, both when the test closes, with a failure that names the Finding and the
  setting. `vaadin.testing.findings.layout` is the new name of `vaadin.testing.layout-findings`, which still works
  ([Failing on a Finding](../guide/reports-and-failures.md#failing-on-a-finding)).
