---
status: accepted
---

# A test checks that no request leaves the application

The Unified Report must work offline: no CDN, no web font, no analytics. The Direct Tests it was first tested with failed on any request to a host other than the Review Server's, or, for a report opened from disk, on anything but `file:` and `data:`. The Unified API recorded failed requests and console errors (`hasNoErrors()`), but not where a page sends its requests, so the Unified API ports of `ReviewPageTest`, `UnifiedReportPageTest` and `ComparedRunsPageTest` (ADR 0043) dropped the check (#1131). Any application with an offline or privacy requirement wants the same check.

## Decisions

- **`assertThat(page).hasNoRequestsOutside()`** fails when the browsers of the test's windows requested a URL outside the Base URL since the test started, and lists those URLs. **`hasNoRequestsOutside(prefix, more…)`** lets the pages also request the URLs that start with one of the prefixes, such as `"file:"` for a page opened from disk or `"https://cdn.example.com/"` for a CDN of the application's own. The Base URL is always allowed: the check is about leaving the application. A prefix is compared as written, so a host ends with its `/`, and the Base URL is compared with its `/`, so `http://localhost:80801/` is outside `http://localhost:8080`.
- **It is checked once, as `hasNoErrors()` is** (ADR 0023): a request that was sent doesn't go away by waiting. It reads `see no requests outside the application`, and `see no requests outside the application and “file:”` with prefixes. The words name the application, not the Base URL itself, whose port changes from run to run and would make the steps of two runs differ; the failure names it.
- **Every request counts, answered or not,** from every window of the test, the windows a page opened and the other users' browsers included: an offline page that asks a CDN and gets no answer still asked. A `data:`, `blob:` or `about:` URL never leaves the browser and doesn't count. WebSocket connections are not requests here.
- **It needs a browser (`@RequiresBrowser`).** Browserless has no browser to request anything.
- **Each Testing Tool records from the start of the test,** as the SPI `AdapterSession.requestedUrls()`: Playwright from the browser context's `request` event, for all its pages and workers; Selenium from WebDriver BiDi's `network.beforeRequestSent`, for all the browser's windows, which the adapter already starts with `webSocketUrl` for the Viewport (ADR 0011). A browser without BiDi, such as an old grid, fails the check saying why. The Vaadin 8 Testing Tool records none, and fails as a Testing Tool that can't tell.

## Considered Options

- **A Finding, reported on every test.** Rejected for now: most applications load something from elsewhere on purpose, and only the test knows what is allowed. A setting with its allowed prefixes could make one later, as `vaadin.testing.findings.*` do (ADR 0037).
- **A getter of the requests.** Rejected, as for the path (ADR 0017): the reports would show no User Step, and each test would filter them its own way.
- **Only the explicit prefixes, without the Base URL.** Rejected: the Base URL of a Spring test has a random port, which a test would have to read and pass to say "the application".
- **Each window's own requests.** Rejected: a page that opens a window, or a worker, can send what the page itself doesn't. The windows of one test are checked together, as `hasNoErrors()` checks their consoles.

## Consequences

- `AdapterSession` gets `requestedUrls()`, a default that throws, so that an adapter outside this repository keeps compiling. The core gets the Base URL from the Test Runner's context when the test opens.
- Selenium tells the requests through events that reach the test on their own thread: the check waits until none came for 100 ms, at most 1 s, so a request sent just before it is counted, and costs at least 100 ms. Playwright delivers its events with the round trip the check makes. After a browser closes, what it recorded until then still counts. As for `hasNoErrors()`, put the check after the one that shows the page is done.
- Every browser test records its requests' URLs, once each, whether or not it checks them. On Selenium, the browser sends a BiDi event per request.
- The Unified Report's tests check its requests again where the Direct Tests they were ported from did: nothing but the Review Server and `file:`.
