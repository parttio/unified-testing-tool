---
section: Changed behaviour
---
- **One page per test** ([#1227](https://github.com/parttio/unified-testing-tool/issues/1227)): the `UnifiedPage` of a
  `@BeforeEach`, an `@AfterEach` or the constructor is the test's own page, so a view opened in `@BeforeEach` is where
  the test starts. Each parameter used to open a page of its own: the test started on the home view, and only the last
  page was closed. A test method with two `UnifiedPage` parameters now gets the same page twice: for a second user,
  call `openAsUser(..)` or `openNewSession()`. With `@WithMockUser` or `@WithUserDetails`, a page opened before Spring
  sets the user stays signed out for the whole test: don't take it in the constructor, nor in `@BeforeEach` with
  `setupBefore = TEST_EXECUTION` ([Test setup](../spec/02-test-setup.md#marking-a-test)).
