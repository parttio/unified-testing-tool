---
section: Changed behaviour
---
- **Every page of the guided Unified Report is in one shell** ([#1081](https://github.com/parttio/unified-testing-tool/issues/1081)):
  a top bar names the run in words (`Playwright run · 3 Dec 17:25 · commit f8cbcb2 · 25 of 28 tests passed, 1 failed,
  2 skipped`); a main menu on the left counts what each item lists, *To do* (`3 left`), *All tests* (as many as the top
  bar counts, skipped tests included), *Videos*, *Compare* when the run has something to compare, and *Help*, and
  folds into a drawer below about 50rem; a breadcrumb says where you are (`To do › 1. … › Test details`), and Back
  returns to where you came from, such as the To-do's stage a test was opened from, not to the To do list. The
  Experimental notice is part of the shell, on every page
  ([reports and failures](../guide/reports-and-failures.md#the-html-report)).
