---
section: New
---
- **Back and Forward** ([#1142](https://github.com/parttio/unified-testing-tool/issues/1142)): `page.goBack()` and
  `page.goForward()` go through the window's history as the browser's buttons do, on every Testing Tool, as User
  Steps that read `go back` and `go forward`, with their View Diff, and Auto-Wait as `navigate` does. Browserless
  keeps a history of its own: back to a view the user reached inside the UI keeps the UI, back from a page that was
  opened loads the one before it anew
  ([ADR 0046](../adr/0046-a-test-goes-back-and-forward-in-the-history-browserless-keeps-its-own.md)).
