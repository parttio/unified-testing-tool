---
section: Changed behaviour
---
- **Closed panels on Browserless** ([#864](https://github.com/parttio/unified-testing-tool/issues/864)): what is inside
  a closed `Details` or accordion panel is hidden, as in a browser: `isVisible()` is false, `.visible()` leaves it out
  and the Findable View lists it as `(hidden)`. **A Browserless test that uses a field in a panel it never opened now
  fails**, as it already did on Playwright and Selenium. Open the panel first, as a user does:
  `page.find(UnifiedDetails.class).withSummaryText("Advanced").open()`, or the same with `UnifiedAccordionPanel`. The
  View Diffs and a grid cell's text leave the content of a closed panel out too. An accordion panel the application opens or closes with
  `panel.setOpened(..)` now reads as open or closed on Browserless too, where only the accordion's own calls counted.
