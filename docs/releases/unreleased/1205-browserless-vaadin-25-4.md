---
section: Fixed
---
- **Browserless on Vaadin 25.4** ([#1205](https://github.com/parttio/unified-testing-tool/issues/1205)): every lookup
  failed with `NoClassDefFoundError: TestingLifecycleHookKt`, because Browserless Test 25.4 renamed the internal
  classes the adapter calls. The adapter now runs on Browserless Test 25.3 and 25.4, and a click or a double-click
  runs the listeners of Flow 25.4's click-count filters. Holding Browserless Test at 25.3.3 is no longer needed.
