---
status: accepted
---

# A lookup finds by a text pattern; a browser matches it as JavaScript

`hasTextMatching(..)` checks one component's text against a regular expression (#1130), but a lookup could only find a component by its whole text or a part of it. A breadcrumb "Recheck 2, 10:42", a line with a generated id or a date can't be found by its whole text, and a part of it may match others (#1149, found porting the Unified Report's tests, ADR 0043). Java's regular expressions run in the test's JVM, but a browser Testing Tool checks a lookup's text filters in the page, in one script for all candidates and in the batched view's one script (ADR 0027), so the pattern has to be matched there.

## Decisions

- **`withTextMatching(..)` is a `TextFilter`, beside `withText` and `withTextContaining`.** It takes a `String` or a compiled `Pattern`, and matches the text `withText(..)` reads, its whitespace normalised, as a whole, as `hasTextMatching(..)` does. A component a lookup found by a pattern passes `hasTextMatching(..)` with the same pattern.
- **The SPI's `Filter` has a kind of its own, `TEXT_MATCHING`.** Its value is the pattern, its flags first as an inline group, `(?i)`, so a filter stays a name, a value and an exactness, and an adapter outside this repository needs only `Filter.matches(..)` to check it on the server, as Browserless and Vaadin 8 do.
- **A browser matches the pattern as a JavaScript regular expression.** The core gives the page `^(?:…)$` and the flags. It spells the Java syntax JavaScript lacks: the leading inline flags become the flags, `\Q…\E` (from `Pattern.quote(..)`) a text escaped character by character, `\A` and `\z` the anchors. The rest is passed as it is: `\d`, `\w`, `\s`, classes, groups, alternation and quantifiers read alike in both.
- **Only the flags both have are taken:** `CASE_INSENSITIVE`, `MULTILINE` and `DOTALL`, and `LITERAL` as `\Q…\E`. Any other fails at the call, so a pattern never matches on one Testing Tool and not on another for a flag. An invalid pattern fails at the call too, without waiting.
- **A lookup by a pattern that finds none lists the texts nearby, without a "Did you mean".** A Near Miss's text is no pattern to swap in: the time or id the pattern stands for changes, and `withText(..)` with today's time would fail tomorrow.
- **Its User Steps read `text matching “…”`**, as `hasTextMatching(..)`'s do, and its step code writes the pattern as a Java string, so the Unified Console and Replay can run it again.

## Considered Options

- **Match the pattern in the JVM, reading each candidate's text from the browser.** Rejected: one round trip per candidate, on every retry of Auto-Wait, and the batched view's one script couldn't run the lookup.
- **Translate every Java construct to JavaScript, or reject those JavaScript lacks.** Rejected for now: possessive quantifiers, atomic groups and POSIX classes are rare in a test's text pattern, and a browser reports them as an invalid regular expression. The Javadoc names what reads alike.
- **Flags as a field of their own in `Filter`.** Rejected: a new component of the record changes every adapter's constructor calls, and the inline group is how Java writes flags in a pattern anyway.

## Consequences

- `Filter.Kind` has `TEXT_MATCHING`: an adapter outside this repository that switches over every kind adds it, and checks it with `Filter.matches(..)` on the text it reads for `TEXT`.
- A pattern a browser can't read fails the lookup with the browser's error, not as a lookup that finds none.
