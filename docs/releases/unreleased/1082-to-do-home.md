---
section: Changed behaviour
---
- **The guided Unified Report's home page is the To do list** ([#1082](https://github.com/parttio/unified-testing-tool/issues/1082)):
  a sentence of what the run found (`1 test fails and 2 tests may not check what they should. 3 things to do, in this
  order.`, also `summary.json`'s `headline`), how many are done in this session, then the To-dos in order, each a row
  with what to do (`Fix a failing test`), its kind as a word, its test and view, and one line of why, with **Start** on
  the next and **Open** on the others; below them *Done in this session*, *Later* folded, and the *Changed in this PR*
  filter. The tiles of views with numbered coloured pins move to a page of their own, *See where they are in the app*
  ([reports and failures](../guide/reports-and-failures.md#the-html-report)).
