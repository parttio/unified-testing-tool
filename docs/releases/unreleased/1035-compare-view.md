---
section: Changed behaviour
---
- **`CompareRuns` writes a Unified Report; `viewport-comparison.html` is gone**
  ([#1035](https://github.com/parttio/unified-testing-tool/issues/1035)): the runs it compares open together in
  `report.html` in its `--out` directory (`target/runs-compared` without it), each run's scenarios read from its own
  evidence directory. The side panel lists each run with its counts; under **Compare**, each Testing Tool's
  comparison with the reference, or its Parity Check, and a **Viewports** view for a Testing Tool run at several
  Viewports: the matrix of scenarios against Viewports whose cell shows that size against the widest, both
  screenshots, what is lost and the User Steps forking where the runs part, with a link to the run at each size. It
  prints the page's `file:` link to stderr. `viewport-comparison.json` gains each scenario's `evidenceDirs` and
  `steps` by Viewport. A scenario's `report-texts.js` now registers under the directory the page loaded it from, so
  a run's report and a comparison share it.
