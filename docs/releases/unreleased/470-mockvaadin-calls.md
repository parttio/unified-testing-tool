---
section: Migration
---
- **`MockVaadin` calls** ([#470](https://github.com/parttio/unified-testing-tool/issues/470)): the Browserless
  Migration Recipe left them in place without a word, so a migrated test passed on Browserless and failed in a browser.
  `MockVaadin.clientRoundtrip()` is now dropped, as `roundTrip()` is; any other `MockVaadin` call gets a Migration
  Marker, and the tests making it `@RequiresTestingTool(BROWSERLESS)`, also through a base class or an outer class.
  A Browserless-only call in a static helper, or in a method such as `@BeforeEach` or `@BeforeAll`, now counts for the
  tests too, `UI.getCurrent()` included, and `@ParameterizedTest` and `@RepeatedTest` get the annotation.
