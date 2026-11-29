---
section: Fixed
---
- **Content of a closed dialog** ([#706](https://github.com/parttio/unified-testing-tool/issues/706)): on
  Playwright and Selenium, a page-wide lookup matched the content of a closed `Dialog` or `ConfirmDialog` that the
  view had added to its layout: Flow keeps such a dialog in the page after it closes, content and all. Opening a
  second dialog with a "Save" button failed with `Found 2: button “Save” (hidden), button “Save”`, and
  `doesNotExist()` failed after the dialogs closed. A closed overlay host and everything inside it are now left out
  of the page on every Testing Tool, as on Browserless ([Locating](../spec/04-locating.md#what-a-lookup-sees)).
