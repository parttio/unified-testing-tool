---
section: New
---
- **Unified Console: Run to here** ([#904](https://github.com/parttio/unified-testing-tool/issues/904)): click a
  step still to come in the console page's sidebar, confirm `Run to step 9?`, and every step before it runs and the
  Replay holds before it; it stops held at the first step that fails. The steps that ran aren't offered: going back
  is a new Replay. An AI Agent sends the same as `java UnifiedConsole.java run-to <index>`
  ([Replay](../guide/replay.md#the-commands)).
