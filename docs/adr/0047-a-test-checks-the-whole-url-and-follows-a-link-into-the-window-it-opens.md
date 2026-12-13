---
status: accepted
---

# A test checks the page's whole URL, and follows a link into the window it opens

`assertThat(page).hasPath(..)` sees the path under the Base URL, without the query string or the fragment, so a test couldn't check where a page outside the Base URL is, such as a page at another port, nor what a page keeps in the fragment. A click on a link with `target="_blank"` opened a window the test couldn't reach. The Unified Report needs all three (#1129, found porting its tests, ADR 0043): it keeps its state in the fragment (`report.html#todo=1&stage=1`), and its "Open the full console" link opens the held Replay's own page, at the Replay's own port, in a new tab. The ports checked what the page shows instead, opened a window of their own and navigated it to the link's address, or dropped the check.

## Decisions

- **The whole URL is checked, not read,** as the path is (ADR 0017): `hasUrl(url)` exactly, `hasUrlContaining(text)`, `hasUrlMatching(regex)` against the whole URL, and `hasFragment(fragment)` for the part after the `#`, exactly. They retry until the timeout, and read `see URL “…”`, `see URL containing “…”`, `see URL matching “…”` and `see fragment “…”`. The URL is the browser's `location.href`, encoded as in the address. A leading `#` in `hasFragment` is ignored, as `hasPath` ignores a leading `/`, and `""` checks that there is no fragment.
- **They need a browser (`@RequiresBrowser`).** Browserless has no address beyond the path and query string the router sees, and the fragment never reaches the server: a whole URL made up from them would pass a check a browser fails.
- **`page.windowOpenedBy(action)` returns the window the action opens,** of the same user and session, once its page has loaded. The action records its own User Steps; then the check `see window 2 open` waits for the window as a check does, and fails when none opens. The window is named as `openWindow()` names one, and closes with the test. A window that was open before the action isn't one.
- **Each Testing Tool watches while the action runs** (`AdapterSession.watchWindows()`): Playwright takes the page's `popup`, which also reports a page opened with `noopener`; Selenium takes the browser's new window handle; Browserless follows a link with a `target` to a route of the application into a new window of the same user, opened as `navigate(..)` opens a page. The Vaadin 8 Testing Tool opens one window per test, so it fails as `openWindow()` does there.

## Considered Options

- **A getter, `page.url()`.** Rejected, as for the path (ADR 0017): a test would compare it once, without waiting for the page to get there, and the reports would show no User Step.
- **Only `hasUrlMatching`.** Rejected: the Unified Report's checks are mostly "the fragment is this" and "the URL holds this directory", which a regular expression makes harder to read, and to get right with the `?`, `.` and `&` a URL holds.
- **Whole-URL checks on Browserless, from the path and query string.** Rejected: the scheme, host and fragment would be made up.
- **`UnifiedLink.clickIntoNewWindow()`.** Rejected: a button, a menu item or a page's own script opens windows too. An action the test writes covers them all, in a browser.
- **Switch the test's page to the new window.** Rejected: a `UnifiedPage` is one window, as `openWindow()` returns one (11. Users and windows).

## Consequences

- `AdapterSession` gets `currentUrl()` and `watchWindows()`, defaults that throw, so that an adapter outside this repository keeps compiling.
- On Browserless, a link with a `target` still fails outside `windowOpenedBy`, as before, and a window the application's own code opens (`Page.open(..)`) is seen in a browser only.
- Selenium can't tell which page opened a window: a window another of the test's pages opens while the action runs would be taken. The core runs one action while it watches.
- The Unified Report's tests check the fragment again where the Direct Tests they were ported from checked the URL, and follow "Open the full console" into the tab it opens, at the Replay's own port.
