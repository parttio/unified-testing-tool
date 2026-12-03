---
section: New
---
- **Unified Console: Pick in browser** ([#903](https://github.com/parttio/unified-testing-tool/issues/903)):
  on Playwright and Selenium, the console page's **Page now** tab has a **Pick in browser** button. Hover the
  replayed browser, which outlines the component under the pointer with its kind and name, and click it: its row is
  selected and scrolled to, and its lookup offered to the held step, as clicking the row does. The application never
  receives the click. Esc or a second press cancels. The new `pick` command answers the picked row; there is none on
  Browserless ([Replay](../guide/replay.md#what-a-person-sees)).
