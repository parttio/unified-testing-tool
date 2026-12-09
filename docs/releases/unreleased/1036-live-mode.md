---
section: Changed behaviour
---
- **A Replay's console page is the Unified Report's live mode**
  ([#1036](https://github.com/parttio/unified-testing-tool/issues/1036)): the same controls on the held step (Run
  step, Simulate, Bypass, Run to here, Take over, Page now, the Conversation), in the report's layout and components,
  loaded from the Replay's endpoint instead of `cdn.jsdelivr.net`, so it works with no network. Beside the
  application's browser, below 830 px wide, the steps stack above the held step. Once the Replay has ended, the page
  names the Unified Report the Replay writes, with a button to copy its path. The status the endpoint answers carries
  that path as `report`. An AI Agent's `UnifiedConsole.java` is unchanged.
