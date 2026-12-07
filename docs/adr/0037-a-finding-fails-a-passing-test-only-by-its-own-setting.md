---
status: accepted
---

# A Finding fails a passing test only by its own setting, `vaadin.testing.findings.<kind>=fail`

The reports list Findings about scenarios that passed: a scenario without a check (#287) and the application's or a browser's error lines under the User Step that logged them (#289). Neither ever fails a test: `TestLifecycle.close` only reports. A team that wants a scenario without a check, or an error nobody asserted on, to break the build has to remember `assertThat(page).hasNoErrors()` in every test, and has no way at all to enforce a check. Layout Findings already have their own switch, `vaadin.testing.layout-findings=fail` (ADR 0011). We decide that each kind of Finding gets one setting, `vaadin.testing.findings.<kind>`, with the same two values for every kind: `report`, the default, and `fail`. With `fail`, a test that passed fails when it closes, after its last step and its own `@AfterEach` methods, with a failure that names the Finding and the setting (#721).

The kinds:

| Setting | Fails a passing test when | From |
|---|---|---|
| `vaadin.testing.findings.no-check` | its User Steps end without a check, and it never used the Escape Hatch | #287 |
| `vaadin.testing.findings.errors` | it logged an error line that `hasNoErrors()` would count | #289 |
| `vaadin.testing.findings.layout` | a Layout Finding was measured: fails the User Step that measured it, as today | ADR 0011 |
| `vaadin.testing.findings.unnamed`, `vaadin.testing.findings.hollow-check` | reserved for Unnamed controls (#722) and Invert the last check (#724) | later |

## Decisions

- **One setting per kind, two values, `report` and `fail`.** A team turns on what it is ready for: errors first, often, and a check in every scenario later. The values are the ones `layout-findings` already uses, so a reader learns them once. Anything else fails every test with the setting's name and the values it takes, as the other settings do. `report` is the default: turning a passing build red is the user's choice, never an upgrade's.
- **The failure comes when the test closes, not at a step.** Whether a scenario ends without a check, or which errors it logged, is only known once it has returned. The JUnit integration fails the test from `afterEach`, which JUnit reports as the test's own failure. A test that already failed keeps its failure: the Finding is still in the reports, and nothing is added to the failure. An aborted or skipped test is never failed by a Finding.
- **The failure is a failure like any other.** The scenario is `failed` in `user-steps.json`, `summary.md`, `summary.json` and `report.html`, the failure evidence and the Findable View are written, and the User Steps are printed under it when `vaadin.testing.user-steps.log=failed`. No step failed, so there is no Replay line held before a failing step; the scenario's own Replay line, held before its first step, stays.
- **The message names the Finding, the setting and the way out.** For example `No check after: click "Save" (vaadin.testing.findings.no-check=fail)`, or `2 errors logged: server ERROR OrderService: …; console ERROR: … (vaadin.testing.findings.errors=fail)`, followed by what to do: add a check, fix or assert on the error, or name the line in `vaadin.testing.user-steps.ignored-errors`. A reader who did not set the setting sees at once why a test with no failing line is red.
- **`no-check` leaves a scenario that used the Escape Hatch alone.** Its checks may be JUnit or AssertJ assertions on what the Escape Hatch read, which no User Step shows, and the reports already count those scenarios apart (#287). Failing them would fail correct tests. They stay listed under "Scenarios without a check".
- **`errors` counts exactly what `hasNoErrors()` counts, over the whole test.** The level follows `vaadin.testing.user-steps.server-log`, console errors come from Testing Tools that read the console, and a line `vaadin.testing.user-steps.ignored-errors` finds doesn't count (ADR 0023). A line logged after the test's last `hasNoErrors()` counts too. There is no per-test opt-out: a test that logs an error on purpose names the line in the run-wide regex, as #682 does for noise. A per-test form can be added later if a suite needs one.
- **Layout Findings join the vocabulary under `vaadin.testing.findings.layout`, and keep their timing.** A Layout Finding is measured at a User Step, so `fail` still fails that step, not the close. `vaadin.testing.layout-findings` keeps working as an old name for it; setting both to different values fails every test and names both.
- **A Replay applies the settings like any run.** A scenario that failed by a Finding fails the same way when replayed, so a Replay of it ends with the same verdict.

## Considered Options

- **One list setting, `vaadin.testing.fail-on=no-check,errors`**: one line to turn several kinds on, but a value that is a list of words is harder to override one kind at a time (a Maven profile, a single test class's `junit-platform.properties`), and it doesn't read like `layout-findings=fail`, which would stay apart.
- **Failing a scenario without a check that used the Escape Hatch too**: stricter, but it fails tests whose checks are plain assertions, and the only fix would be to rewrite a correct test.
- **A per-test opt-out for `errors`, such as `@ExpectsErrors`**: says the intent where the test is, but adds API before a suite has asked for it. The run-wide regex covers the known case.
- **Errors seen by a check don't count, only those after the last one**: closer to what a reader means by "an error nobody asserted on", but it needs each check to say which lines it saw, and `hasNoErrors()` already fails on any of them.
- **Failing at the step that logged the error**: an error is often logged by a background thread after the step that caused it, and the step it lands under is not always the one at fault. Failing at the close fails the scenario, which is what the reports already say.
