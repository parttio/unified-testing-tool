---
section: New
---
- **Replay** ([#734](https://github.com/parttio/unified-testing-tool/issues/734),
  [ADR 0026](../adr/0026-a-replay-holds-a-scenario-before-a-chosen-step-behind-a-loopback-unified-console.md)):
  every failure prints a Replay line, a build command that runs the scenario again with every kind of evidence on
  and holds it before the failing step. A person gets the page in a visible browser, the step's target
  spotlighted, and a console page beside it; an AI Agent adds `-Dvaadin.testing.replay.headless=true` and sends
  commands with `java …/UnifiedConsole.java`. The Unified Console's commands are `step`, `finish`, `describe`,
  `find '<lookup>'`, `resume` and `end`. A Replay writes its own report, with a verdict (`flaky`,
  `fails-at-same-step`, …); `report.html` copies a Replay line from any step; and
  `-Dvaadin.testing.replay.failed=true` replays the last run's failed scenarios one after another. The
  `write-unified-ui-tests` skill teaches AI Agents when and how to replay. See
  [Replaying a failure](../guide/replay.md) and [14. Replay](../spec/14-replay.md).
