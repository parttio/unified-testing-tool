---
section: Faster
---
- **A View Diff's view is one call in a browser** ([#880](https://github.com/parttio/unified-testing-tool/issues/880)): on Playwright and Selenium, the view View Diffs take before every action reads the page's path in the same script as its components, instead of a second call, so it costs one call per action, down from two. The path is read from the page's address as the Testing Tool's current path reads it, so View Diffs show the same paths as before, a path change after a client-side navigation included ([View Diffs](../spec/12-readable-tests.md#view-diffs)).
