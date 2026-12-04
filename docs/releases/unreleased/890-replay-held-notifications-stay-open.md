---
section: Fixed
---
- **Replay: open notifications stay open while held** ([#890](https://github.com/parttio/unified-testing-tool/issues/890)):
  on Playwright and Selenium, a Replay held longer than a notification's duration before an assertion on it no longer
  finds it closed. Whenever the Replay holds, open notifications stop their auto-close, so `find`, `describe` and the
  held step still see them; once it lets the test go again (`step`, `run`, `run-to`, `finish`, `bypass`, `resume`,
  `end`, the idle timeout, the browser closed), each closes its whole duration later. The page's other timers keep running
  ([Replay](../guide/replay.md#timeouts), [ADR 0026](../adr/0026-a-replay-holds-a-scenario-before-a-chosen-step-behind-a-loopback-unified-console.md)).
