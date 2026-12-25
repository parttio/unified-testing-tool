# Review rules

For whoever reviews a change to this repository: a fresh Claude before the pull request opens, or a person. [`CLAUDE.md`](CLAUDE.md) says when.

## What failure looks like here

People trust this tool to tell them that their application works. Look for these first, in this order:

1. **A test that passes, or is skipped, when it should fail**: an action that silently does nothing (#1199), a Migration Recipe that makes tests skip without saying so (#975, #995).
2. **Testing Tools that disagree**: a lookup, a name or a value that Browserless and a browser read differently (#838, #1204). A change to one adapter needs a look at the others.
3. **A secret in clear**: a password in a User Step, a failure message, a report or a log (#990).
4. **A public change nobody asked for**: the Unified API, the adapter SPI, a `vaadin.testing.*` setting or a report's file format.

Then the rest: does the change do what its issue, or the request, asks, do its tests fail without it, and does it contradict an ADR or `.out-of-scope/`?

## How to report

- Start with the count: "2 to fix, 1 nit", or "Nothing to fix".
- Give each finding a file, a line and what goes wrong, with the input that shows it. Run it when you can. Leave out a guess you couldn't confirm in the code.
- Name the kind of mistake, and look for its other places in the change.
- At most three nits. Leave out taste, formatting, and problems the change didn't cause; mention a serious old bug apart from the findings.

## Rounds

The author fixes each finding or says why not. If a fix changed behaviour, or more than the lines a finding named, there is another round. It gets the last reviewed commit and the earlier findings with their answers, reads only what changed since, and doesn't repeat a finding. If the third round still has something to fix, stop: the approach is probably wrong, so ask the maintainer.

## Skip

- `vaadin-components.js`, `live-components.js` and `aura.css` in the report's resources: `unified-test-api/report-bundle/build.mjs` writes them, so review its sources.
- `.claude/skills/`, copied from upstream.
