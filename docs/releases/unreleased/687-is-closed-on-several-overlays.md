---
section: Changed behaviour
---
- **`isClosed()` with several matches** ([#687](https://github.com/parttio/unified-testing-tool/issues/687)):
  `assertThat(dialog).isClosed()` on a `UnifiedDialog`, `UnifiedConfirmDialog` or `UnifiedLogin` passed when its
  lookup matched two open overlays or more, as if they were closed. It now passes only when no overlay the lookup
  matches is open, waits while one is, and fails naming the open ones (`Found 1 open: dialog “First”`). An
  unfiltered `page.find(UnifiedDialog.class)` waits for every dialog to close; filter with `withHeaderTitle(..)` to
  check one ([Assertions and waiting](../guide/assertions-and-waiting.md#check-that-a-dialog-or-notification-closed)).
