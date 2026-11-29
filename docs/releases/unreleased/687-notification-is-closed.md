---
section: New
---
- **`isClosed()` on notifications** ([#687](https://github.com/parttio/unified-testing-tool/issues/687)):
  `assertThat(notification).isClosed()` waits until no notification the lookup matches is open, once its duration
  elapsed or it was closed, and fails naming the open ones by their text. A notification's duration runs in the
  browser: on Browserless it stays open until the application closes it. Why the Unified API has no presence check
  that doesn't wait: `.out-of-scope/non-waiting-presence-check.md`.
