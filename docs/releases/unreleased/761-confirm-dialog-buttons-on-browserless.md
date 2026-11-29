---
section: Fixed
---
- **A confirm dialog's buttons on Browserless** ([#761](https://github.com/parttio/unified-testing-tool/issues/761)):
  with a `ConfirmDialog` open, `page.find(UnifiedButton.class).withText("Save")` found its Save button on Playwright
  and Selenium but nothing on Browserless, where the web component's own confirm, reject and cancel buttons are not
  Flow components. Browserless now finds each button the dialog shows, page-wide or inside the dialog, and a click
  fires the dialog's confirm, reject or cancel event and closes it, as `UnifiedConfirmDialog.confirm()` does. A
  hidden Reject or Cancel button and a closed dialog's buttons are not found. Clicking a button the application set
  with `setConfirmButton(..)` (or reject, cancel) now also fires the dialog's event on Browserless, as in a browser.
  The Findable View leaves the dialog's own buttons out on every Testing Tool, as browsers did
  ([guide](../guide/components.md)).
