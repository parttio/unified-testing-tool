---
section: Fixed
---
- **Vaadin 8 dialogs and notifications** ([#1232](https://github.com/parttio/unified-testing-tool/pull/1232)):
  `isOpen()` no longer answers `false` for a dialog or a notification that is still fading in, nor `true` for one that
  is fading out after it was closed. A test that read `isOpen()` right after the click that opens a dialog failed now
  and then in a Parity Check.
