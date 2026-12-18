---
section: Faster
---
- **View Diffs read Templates and side navs with fewer calls**
  ([#1197](https://github.com/parttio/unified-testing-tool/pull/1197)): inside a Template a step acted in, the view
  first asks in one script which Wrapper types can be there, and runs only their lookups, with one handle on the
  Template: on Playwright, three calls and one per type found, where it made three per Wrapper type, about 120. A side
  nav item's state is one read of it, where it was three (`SideNavItemAccess.shown()`, a default method for an
  adapter of your own). On the demo's Navigation, SideNav, Grid, Expense, Template and Login tests on Playwright, the
  views took 11.4 s, from 23.3 s ([View Diffs](../spec/12-readable-tests.md#view-diffs), "Cost").
