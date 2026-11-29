# An HTTP status check in `hasNoErrors()`

`assertThat(page).hasNoErrors()` fails on the application's `ERROR` log lines and on the browser's console errors. It doesn't look at HTTP response statuses, and won't.

## Why this is out of scope

- **Most failed loads already show up.** Chromium logs a failed resource load to the console (`Failed to load resource: the server responded with a status of 500`), and `hasNoErrors()` already counts console errors.
- **Flow's own traffic doesn't need it.** Vaadin Flow's UIDL requests answer `200` even when a server-side listener throws. That failure is in the server log, which `hasNoErrors()` already reads.
- **It can't be the same on every Testing Tool.** It would need `onResponse` on Playwright and CDP or the performance log on Selenium, and Browserless has no HTTP at all. A check that only half the Testing Tools can run would make `hasNoErrors()` mean different things per tool.

[ADR 0023](../docs/adr/0023-hasnoerrors-ignores-lines-matching-one-run-wide-regex.md) left this to its own issue. That issue (#754) was declined.

## What to do instead

Rely on the console and server-log lines `hasNoErrors()` already checks, and silence known noise with `vaadin.testing.user-steps.ignored-errors`. A test that must assert a specific response (a download, a REST call the page makes) does it behind the Escape Hatch, for example a Playwright `page.waitForResponse(..)` under `@RequiresTestingTool(PLAYWRIGHT)`.

## Prior requests

- #682: "hasNoErrors(): no HTTP status check and no way to ignore a known console message" (the HTTP part; the ignore list was built in #744)
- #754: "hasNoErrors(): check HTTP error statuses (deferred from #682 / ADR 0023)"
