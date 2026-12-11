---
section: New
---
- **The served report opens the full console, and more problems count as fixed**
  ([#1068](https://github.com/parttio/unified-testing-tool/issues/1068)): the live Replay panel's *Open the full
  console* opens the held Replay's own console page in a new window, and what the panel sends shows in its
  Conversation as your own lines. A test that may prove nothing, or Unnamed Controls, moves under *fixed in this
  session* when the recheck's own evidence no longer has it after a change; a recheck with nothing changed moves
  neither ([reports and failures](../guide/reports-and-failures.md#the-review-server)).
