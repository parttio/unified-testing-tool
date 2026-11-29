---
section: Fixed
---
- **`waitUntil(..)` over `all()`** ([#687](https://github.com/parttio/unified-testing-tool/issues/687)): a condition
  that read an element from `all()` which had gone since waited out the timeout on that read, then escaped
  `waitUntil` as a failure (`Expected a 2nd dialog, found none`), even when the condition would have held on the
  next attempt. A wait inside the condition now tries once and counts as "not yet", and the condition is retried
  as a whole ([5. Waiting](../spec/05-waiting.md#timeouts-and-generic-waits)).
