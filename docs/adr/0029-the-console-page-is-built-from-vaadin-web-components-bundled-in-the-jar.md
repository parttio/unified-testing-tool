---
status: proposed
---

# The console page is built from Vaadin web components, bundled in the jar

The Unified Console's page for a person ([ADR 0026](0026-a-replay-holds-a-scenario-before-a-chosen-step-behind-a-loopback-unified-console.md)) grows from a list of answers into a working surface: the scenario's steps, an editable held step, and a grid of the page's components with filters ([#894](https://github.com/parttio/unified-testing-tool/issues/894)). We decide to build it from **Vaadin web components with the Aura theme, without Flow**. The components it uses are bundled while `unified-test-api` is built, with a Node the build installs itself, and the jar serves the bundle from the same loopback endpoint and token as the page. Nothing is fetched at runtime, so the page works offline. A Vaadin grid, tabs and dialogs do the work that hand-written HTML did badly, and the page looks like the applications its users test.

## Considered Options

- **Keep hand-written HTML and plain JavaScript.** No build step and no jar growth, but a filterable, virtualised grid, tabs and accessible dialogs would all be written and kept by hand.
- **A Flow view.** The held JVM is the application's test JVM, not an application; it has no Vaadin servlet of its own to serve a view.
- **Loading the components from a CDN.** Smallest jar, but the console then needs the network, which a loopback console and offline CI machines must not.

## Consequences

- `unified-test-api` gains a JavaScript build: a lockfile, exact versions, and the Vaadin web component version kept in step with the BOM. The jar grows by the bundle (measured in [#895](https://github.com/parttio/unified-testing-tool/issues/895)), so the bundle imports only the components the page uses.
- AI Agents are unaffected: `UnifiedConsole.java` gets the same JSON answers as before.
