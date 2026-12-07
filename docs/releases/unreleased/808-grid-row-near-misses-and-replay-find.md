---
section: New
---
- **Grid rows: Near Misses, and in a Replay** ([#808](https://github.com/parttio/unified-testing-tool/issues/808)): a row lookup no row matches now fails with the grid's
  texts as Near Misses, `Nearby  row where Name is “Alan Turing”, …`, and `Did you mean  row().withCellText("Name",
  "Alan Turing")` when one is clearly best. In a Replay, `find` runs a grid's row and column lookups,
  `page.find(UnifiedGrid.class).row().withCellText("Name", "Alan Turing")`, and `describe` lists each grid's rows
  with their lookups, so you no longer have to step the held step and read `failure.view.txt` to see them.
