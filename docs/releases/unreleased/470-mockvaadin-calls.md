---
section: Migration
---
- **`MockVaadin` calls** ([#470](https://github.com/parttio/unified-testing-tool/issues/470)): the Browserless
  Migration Recipe left them in place without a word, so a migrated test passed on Browserless and failed in a browser.
  `MockVaadin.clientRoundtrip()` is now dropped, as `roundTrip()` is; any other `MockVaadin` call gets a Migration
  Marker, and the tests making it `@RequiresTestingTool(BROWSERLESS)`. That now also holds for a Browserless-only call
  in a static helper, or in a `@BeforeEach` or `@AfterEach`, `UI.getCurrent()` included.
