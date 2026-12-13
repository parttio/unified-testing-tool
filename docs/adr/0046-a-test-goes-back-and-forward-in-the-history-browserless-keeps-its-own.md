---
status: accepted
---

# A test goes back and forward in the browser's history; Browserless keeps a history of its own

`UnifiedPage` could open an address and reload, but couldn't press the browser's Back or Forward. A test couldn't check what a person gets from the history: a single-page view that keeps its state in the URL, such as the Unified Report's Compare page, or a view that must come back as it was (#1142, found porting the report's tests, ADR 0043). The port clicked the report's own Back link instead, which checks the link, not the history.

## Decisions

- **`page.goBack()` and `page.goForward()`.** User Steps that read `go back` and `go forward`, actions with a View Diff, which Auto-Wait as `navigate` does and measure the layout after, when the automatic layout checks are on.
- **Browsers use their own history.** Playwright's `goBack()` and `goForward()`, Selenium's and the Vaadin 8 Testing Tool's `navigate().back()` and `forward()`, then the wait for Vaadin each Testing Tool has after `navigate`.
- **Browserless keeps each window's history, as a browser does.** Each navigation of the window's UIs adds an entry, except one to the location already shown, which Flow doesn't push either. An entry remembers whether it began a page load: `navigate(..)` does, a link or a button that navigates inside the UI doesn't. Back from an entry that began a page load, or forward to one, loads the other page anew, in a new UI, as `navigate(..)` opens it: what the previous UI held, such as a dialog, is gone. Otherwise the UI stays and its router navigates with Flow's `HISTORY` trigger, as Flow handles a browser's `popstate`: a dialog attached to the UI stays.
- **Nothing to go back to does nothing.** A browser's Back is then disabled. Before the test's first page, a browser Testing Tool may still have one of its own (a reused Selenium browser shows a blank page between tests): a test starts by opening a page, and doesn't go back past it.

## Considered Options

- **Back and Forward need a browser (`@RequiresBrowser`) on Browserless.** Rejected: most tests run on Browserless, and the history of a Flow application is the router's, which Browserless runs. A test that goes back would need a browser for no check of the browser's own.
- **Fail when there is nothing to go back to.** Rejected: no browser Testing Tool can tell, so the Testing Tools would differ.

## Consequences

- `AdapterSession` gets `goBack()` and `goForward()`, defaults that throw, so that an adapter outside this repository keeps compiling.
- Browserless sees the history through the router's navigations only. A page that changes the history otherwise, with `history.pushState` from its own script or with Flow's `Page.getHistory().pushState(..)` or `replaceState(..)` from Java, which run in the browser, is seen in a browser only.
- Browserless follows every link inside the UI, also one that loads a page in a browser (`router-ignore`): only `navigate(..)` opens a page there, so back from such a link keeps the UI on Browserless.
- The Unified Report's tests press the browser's Back on the Compare page, where the port clicked the report's Back link.
