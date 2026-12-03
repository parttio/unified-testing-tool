---
section: New
---
- **Unified Console: a collapsed History with Clear** ([#901](https://github.com/parttio/unified-testing-tool/issues/901)):
  the console page's **History** tab keeps one collapsed line per command, newest first: ✓ or ✗, the command, the
  step it was sent at and the code. Expanding a line shows the whole answer, with a step's View Changes as `+`, `-`
  and `~` lines. The tab shows the count, and **Clear history** empties it; nothing else removes a line. It lives as
  long as the console page and is written nowhere, the console token included
  ([Replay](../guide/replay.md#what-a-person-sees)).
