---
section: New
---
- **Answers to JavaScript calls on Browserless** ([#1226](https://github.com/parttio/unified-testing-tool/issues/1226)):
  Browserless Test's `@BrowserlessTestConfig` now works on a Unified UI Test, where it was ignored: on the test class,
  a base class or the test method. Its `javaScriptHandlers` (Vaadin 25.4) answer the JavaScript calls a view waits for,
  such as `Page.fetchCurrentURL(..)`, so the same test passes on Browserless and in a browser. Without an answer, a
  failure on Browserless names the waiting call in a new `Waiting` line. See
  [A view that waits for the browser's answer](../guide/tool-specific.md#a-view-that-waits-for-the-browsers-answer).
