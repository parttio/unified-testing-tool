---
section: New
---
- **Find a component by a text pattern** ([#1149](https://github.com/parttio/unified-testing-tool/issues/1149)):
  `crumbs.find(UnifiedListItem.class).withTextMatching("Recheck \\d+, \\d\\d:\\d\\d")` finds a component whose
  text, as `withText(..)` reads it, matches a regular expression as a whole, as `hasTextMatching(..)` checks it, on
  every Testing Tool, Vaadin 8 included. It takes a compiled `Pattern` too, with the flags `CASE_INSENSITIVE`,
  `MULTILINE`, `DOTALL` or `LITERAL`. A browser matches it as a JavaScript regular expression
  ([ADR 0051](../adr/0051-a-lookup-finds-by-a-text-pattern-a-browser-matches-it-as-javascript.md)), so an invalid
  pattern, another flag, and the syntax JavaScript reads otherwise (an inline flag group past the start, an atomic
  group, a possessive quantifier, `\p{L}`, `\h`) fail at the call, on every Testing Tool.
  It reads `click list item (text matching “…”)` in the User Steps, and a lookup that finds none lists the texts
  nearby, without a suggestion. An adapter outside this repository adds the SPI's new `Filter.Kind.TEXT_MATCHING`,
  checked with `Filter.matches(..)`.
