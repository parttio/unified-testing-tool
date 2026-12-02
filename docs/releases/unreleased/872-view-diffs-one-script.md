---
section: Faster
---
- **A View Diff's view is one script in a browser** ([#872](https://github.com/parttio/unified-testing-tool/issues/872)): on Playwright and Selenium, the view View Diffs take before every action runs every Wrapper type's lookup and reads every match's state in one script, instead of one call to ask which types are on the page and two per type found. With the read of the page's path, it costs two calls per action, down from 4 to 12 on the Performance Pairs, and the long form's view on Playwright takes about 26 ms instead of 59 ms; a type read through its elements, such as an open dialog named by its header title, is still found again. The view lists the same components as before ([View Diffs](../spec/12-readable-tests.md#view-diffs)).
