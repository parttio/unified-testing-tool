---
section: Changed behaviour
---
- **A To-do's coach and a test's details share one set of parts in the guided Unified Report**
  ([#1083](https://github.com/parttio/unified-testing-tool/issues/1083)): the steps list, the video player, *The page
  at step N: screenshot*, *What the test could find at step N* (the Findable View), *What step N changed* and the
  failure look and are named the same on both pages, in the same order. The coach shows the test you opened it from
  (`report.html#todo=2&test=…`) and links *Open the full test details*; Test details opens with its side panel showing,
  names the To-dos the test is in, each with *Continue this to-do*, and, served, its *Replay before step N* starts a
  Replay as the coach's does ([reports and failures](../guide/reports-and-failures.md#the-html-report)).
