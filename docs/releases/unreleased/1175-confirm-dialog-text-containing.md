---
section: Changed behaviour
---
- **A confirm dialog by part of its message, as a core filter finds it**
  ([#1175](https://github.com/parttio/unified-testing-tool/issues/1175)):
  `UnifiedConfirmDialog.withTextContaining(..)` now ignores case and normalises the message's whitespace, as every
  `…Containing` filter does ([locating](../spec/04-locating.md)), so `withTextContaining("leave without")` finds a
  dialog whose message is `"Leave without saving?"`, and so does it when the application wrote the message with a
  line break or a double space. A test that relied on a case-sensitive match may now find
  another dialog too.
