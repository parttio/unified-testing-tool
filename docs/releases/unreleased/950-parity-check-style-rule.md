---
section: New
---
- **The Parity Check style rule** ([#950](https://github.com/parttio/unified-testing-tool/issues/950)):
  `UnifiedStyleRules.PARITY_CHECK` in `unified-test-archunit` checks the tests marked `@ParityCheck`, which run
  unchanged on a Vaadin 8 application ([ADR 0032](../adr/0032-a-parity-check-suite-navigates-by-the-migrated-applications-paths.md)).
  It fails on `navigate(View.class)` and its overloads, `isAt(..)`, `@UnifiedSpringBootTest`, any use of a class
  annotated `@Route` or `@RouteAlias`, and Escape Hatches (`unwrap(..)`, `tryUnwrap(..)`, `…EscapeHatch`, the
  Testing Tools' own packages), following the test into its class's own helpers. Each failure says the test is in
  the Parity Check and what to use instead: a path, `hasPath(..)` or `hasPathMatching(..)`, `@UnifiedUITest`. It is
  not part of `ALL`; check it on its own.
