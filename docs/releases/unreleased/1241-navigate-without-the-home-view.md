---
section: Fixed
---
- **Opening a page on Browserless builds that page alone**
  ([#1241](https://github.com/parttio/unified-testing-tool/pull/1241)): each `page.navigate(..)` first built the
  application's home view (the route `""`) in the new UI, then the view it opened, since alpha7. A browser never does.
  A home view that was slow, or counted its visits, was felt in every test. **A test that relied on the home view's side
  effects at each `navigate(..)` opens it itself now**: `page.navigate(HomeView.class)`. The page a test starts with
  still shows the home view. A view that forwards to another site leaves the page empty, no longer on the home view. The View Diffs read each component's tag once, too.
