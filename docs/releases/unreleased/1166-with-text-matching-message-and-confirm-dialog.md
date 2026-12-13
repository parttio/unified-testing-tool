---
section: New
---
- **A chat message and a confirm dialog by a text pattern**
  ([#1166](https://github.com/parttio/unified-testing-tool/issues/1166)):
  `chat.message().withTextMatching("Here is a recipe for \\*\\*\\w+\\*\\*\\.")` and
  `page.find(UnifiedConfirmDialog.class).withTextMatching("Delete \\d+ orders\\?")` find a message by its text and a
  dialog by its message, matched as a whole, as `hasTextMatching(..)` checks them, on every Testing Tool. They take a
  compiled `Pattern` too, and reject at the call what `withTextMatching(..)` rejects
  ([ADR 0051](../adr/0051-a-lookup-finds-by-a-text-pattern-a-browser-matches-it-as-javascript.md)). They read
  `see message with text matching “…”` and `confirm “Delete orders?” (text matching “…”)` in the User Steps. A
  custom filter's step code now writes its argument as a Java string, so a backslash or a quote in it runs again,
  and a call that fails on its argument before it reads the page is no longer a failed User Step.
