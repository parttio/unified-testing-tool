---
section: New
---
- **No request outside the application** ([#1131](https://github.com/parttio/unified-testing-tool/issues/1131)):
  `assertThat(page).hasNoRequestsOutside()` fails when the browsers of the test's windows requested a URL outside the
  Base URL since the test started, and lists those URLs: for an application that must work offline, or load nothing
  from a CDN, a web font or analytics. `hasNoRequestsOutside("file:", "https://cdn.example.com/")` also lets the pages
  request the URLs that start with these. A request counts whether or not it was answered. It reads
  `see no requests outside the application`, is checked once as `hasNoErrors()` is, and needs `@RequiresBrowser`:
  Playwright records the browser context's requests, Selenium WebDriver BiDi's `network.beforeRequestSent`. An adapter
  outside this repository implements `AdapterSession.requestedUrls()`
  ([ADR 0048](../adr/0048-a-test-checks-that-no-request-leaves-the-application.md)).
