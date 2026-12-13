---
section: Fixed
---
- **A View Diff sees text an action adds to, or shows in, a container a step named**
  ([#1162](https://github.com/parttio/unified-testing-tool/issues/1162)): once a User Step names a plain container, a
  `UnifiedContainer` or a plain HTML Wrapper such as `UnifiedDiv`, as its target or its scope, each later view reads
  the text a user sees in it. An action whose only effect is text appearing, changing or showing in such a `div` or
  `p`, which the Findable View doesn't list, is now a View Change, `~ container (class name “g-live”): text adds “Card
  declined”`, so it no longer reads Changed nothing, nor the assertion after it on that container, or inside it,
  Misplaced. The 5 containers named last are read, a few round trips each, so a test that names none pays nothing. On
  every Testing Tool; Browserless leaves out the text of what the server hides
  ([ADR 0027](../adr/0027-view-diffs-one-cheap-view-per-action-keyed-by-flow-node-id-on-by-default.md),
  [View Diffs](../spec/12-readable-tests.md#view-diffs)).
