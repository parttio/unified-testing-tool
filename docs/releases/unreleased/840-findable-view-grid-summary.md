---
section: Faster
---
- **The Findable View reads a grid's summary with the rest of the page** ([#840](https://github.com/parttio/unified-testing-tool/issues/840)): in a browser, a grid's row count and column headers are read in the script that reads every component's state, without waiting for the grid to load, so a page with grids costs no extra round trip per grid. On Playwright, the view of a page with eight grids is read about 270 ms faster ([Findable View](../spec/12-readable-tests.md#findable-view)).
