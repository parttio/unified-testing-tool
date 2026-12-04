---
status: accepted
---

# A Parity Check is reported as the migrated application's run compared with the Vaadin 8 run, failures sorted by side

A Parity Check has to show, test by test, that the migrated application does what the Vaadin 8 application did. `CompareRuns` and the in-run "Compared with" section ([12. Readable tests](../spec/12-readable-tests.md)) already pair two runs' scenarios by test class and method and group them by Testing Tool. With ADR 0033 the Vaadin 8 side is its own Testing Tool, `vaadin8`. Decided in #931.

## Decisions

- **No run label.** The `vaadin8` tool value tells the runs apart. When a Vaadin 8 run is among the runs compared, it is the reference, ahead of Browserless, because the question is whether the new application does what the old one did. The section is titled `Parity Check: <Testing Tool> (migrated app) compared with Vaadin 8`, in `CompareRuns` and with `vaadin.testing.user-steps.compare-dir`.
- **Only `@ParityCheck` scenarios count.** Each scenario's `user-steps.json` records whether it is marked. The section opens with a verdict line, such as `Parity: 41 of 44 scenarios pass on both apps; 2 fail on the migrated app only; 1 fails on Vaadin 8 only`. Unmarked scenarios ran only on Vaadin 25 and are not compared.
- **Failures are sorted by side**, in this order:
  1. **Fails on the migrated app only:** a regression, which is what the Parity Check exists to find.
  2. **Fails on both:** the test or the scenario is wrong.
  3. **Fails on Vaadin 8 only:** the old application, or a lookup the Vaadin 8 Testing Tool doesn't support. The "not supported on Vaadin 8" message (ADR 0031) is labelled as such, not as a regression.

  Then come the scenarios that pass on both but take different User Steps. There is no "expected failure" category: a test left out on purpose has no `@ParityCheck`.
- **Migration Constraint hints.** A failure on the migrated app only gets a hint, worked out from how it failed:

  | How it failed | Hint |
  |---|---|
  | a name or text lookup with a Near Miss | the Migration Constraint that keeps visible texts, with the Near Miss's "Did you mean" |
  | `withId` | ids |
  | `hasPath` | paths, up to the conversion (ADR 0032) |
  | `withClassName("v-label")` | Labels keep `v-label` |
  | found under another type | the type table (ADR 0031) |
  | `withAccessibleName` on a control that had a stand-in name on Vaadin 8 | the `aria-label` constraint (ADR 0034) |

  It is a hint, not a verdict. A failure that matches none of these gets none. The Near Misses come from the migrated application's run, so the hints don't depend on the Vaadin 8 Testing Tool.
- **The minimum on Vaadin 8:** User Steps, the failure screenshot, and the Step Target highlight, which needs element bounds. The Findable View and Near Misses on Vaadin 8 are nice to have, not a blocker. Replay, Viewport Comparison, Layout Findings and View Diffs are not promised. Replay is not for the old application.

## Considered Options

- **A run label, set per run, to pair two runs on one Testing Tool.** Rejected: the `vaadin8` value already separates them.
- **Browserless or the first tool by name as the reference, as now.** Rejected: the comparison would read as the old application compared with the new one.
- **Mark expected failures on Vaadin 8.** Rejected: a declared exclusion is a test without `@ParityCheck`, and the report must not make a skipped check look checked.

## Consequences

- `user-steps.json` gains a per-scenario `parityCheck` flag, and `CompareRuns` gains the parity section, its verdict line and the hints.
- [12. Readable tests](../spec/12-readable-tests.md) states the parity section next to "Compared with another Testing Tool".
