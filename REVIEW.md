# Review rules

For whoever reviews a change to this repository: a fresh Claude before the pull request opens, or a person. [`CLAUDE.md`](CLAUDE.md) says when.

## What failure looks like here

People trust this tool to tell them that their application works. Look for these first, in this order:

1. **A test that passes, or is skipped, when it should fail**: an action that silently does nothing (#1199), a Migration Recipe that skips tests without a Migration Marker (#975, #995).
2. **Testing Tools that disagree**: a lookup, a name or a value that Browserless and a browser read differently (#838, #1204). A change to one adapter needs a look at the others.
3. **A secret in clear**: a password in a User Step, a failure message, a report or a log (#990).
4. **A public change nobody asked for**: the Unified API, the adapter SPI, a `vaadin.testing.*` setting or a report's file format.

Then the rest: does the change do what its issue asks, do its tests fail without it, and does it contradict an ADR or `.out-of-scope/`?

## How to report

- Start with the count: "2 to fix, 1 nit", or "Nothing to fix".
- Give each finding a file, a line and what goes wrong, with the input that shows it. Run it when you can. Leave out a guess you couldn't confirm in the code.
- Name the kind of mistake, and look for its other places in the change.
- At most three nits. Leave out taste, formatting, and problems the change didn't cause; mention a serious old bug apart from the findings.

## Rounds

The author fixes each finding or says why not. Later rounds read only what changed since the last one and don't repeat a finding. After three rounds, stop: the approach is probably wrong, so ask the maintainer.

## Skip

- The bundles that `unified-test-api/report-bundle/build.mjs` writes; review their sources.
- `.claude/skills/`, copied from upstream.
