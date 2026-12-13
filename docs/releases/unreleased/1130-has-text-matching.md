---
section: New
---
- **A text by a pattern** ([#1130](https://github.com/parttio/unified-testing-tool/issues/1130)):
  `assertThat(wrapper).hasTextMatching("Recheck 2, \\d\\d:\\d\\d")` checks a text the test only partly knows, such
  as a time, a date or a generated id: the regular expression matches the whole text, as `hasPathMatching(..)` does
  for the path. It retries like `hasText(..)`, reads the same text (a button's, a notification's, a confirm dialog's
  message, a chat message's), takes a compiled `Pattern` with flags too, and reads
  `see … with text matching “Recheck 2, \d\d:\d\d”` in the User Steps. An invalid pattern fails at the call, without
  waiting. `exists()` already checks one or more matches; its Javadoc and the guide now say so.
