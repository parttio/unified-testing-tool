---
section: Changed behaviour
---
- **The agent skills go where the build is** ([#705](https://github.com/parttio/unified-testing-tool/issues/705),
  [#698](https://github.com/parttio/unified-testing-tool/issues/698)): when the repository root has no build file,
  `AddUnifiedTestingSkill` writes `write-unified-ui-tests`, its `AGENTS.md` pointer and the `CLAUDE.md` import into
  each outermost build root below it, such as the directory of a multi-module build's parent POM. Before, it skipped
  such a repository silently, or wrote at the root when that had an `AGENTS.md` or `CLAUDE.md`. That root file now
  gets a line pointing to the skill below. `AddMigrationMarkersSkill` writes `resolve-migration-markers` into the same
  places. A repository whose root has a build file is handled as before, and so is a root that already holds the skill.
  See [spec 12, The agent skill](../spec/12-readable-tests.md#the-agent-skill).
