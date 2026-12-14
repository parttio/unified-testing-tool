---
status: accepted
---

# The Unified Report is tested with the Unified API, from a module of its own

The Unified Report is an application of Vaadin web components (ADR 0039), served by the Review Server (ADR 0040). It is tested today by about 3,000 lines of raw Playwright (`UnifiedReportPageTest`, `ReviewPageTest`, `ComparedRunsPageTest`): the kind of test this project tells others not to write. We decide to test it with the Unified API, as any application, so the project uses its own API. Every check the API can't express is then a finding about the API. Its Product Videos (#1110) are recorded from the same tests. Decided in [#1113](https://github.com/parttio/unified-testing-tool/issues/1113), from the prototype in [#1112](https://github.com/parttio/unified-testing-tool/issues/1112). The map is [#1111](https://github.com/parttio/unified-testing-tool/issues/1111).

The prototype drove the report's "fix a failing test" flow on Playwright, with 10 User Steps in 4.9 s, and recorded it as a Product Video. It needed no Escape Hatch. It needed one Custom Wrapper, for the report's plain `<button>`s, and it found three more things to decide.

## Decisions

- **Its own module, `unified-test-report-it`, not published.** It depends on `unified-test-api`, `unified-test-playwright` and `unified-test-product-video`.
  - Not the demo module, which shows users how to test their own application.
  - Not `unified-test-api`'s tests, which can't use the Playwright adapter, since the adapter depends on the API.
- **Its setup uses the internal classes directly.** A class in the module starts a Review Server on a canned run, with a stand-in build launcher, and gives its address through `@BaseUrl(provider = ..)`. It uses `ReviewServer`, `ReviewJobs.Launcher` and `UnifiedReport.write`. They're in the same repository and versioned together, and no user needs this setup, so there is no public test-support API.
- **Playwright only.** Product Videos need Playwright. Browserless has no Flow server to run against. Selenium can be added if a browser difference ever matters.
- **Native HTML elements are supported by the library, not worked around.**
  - `div`, `span`, `p`, `a` and the sectioning elements already have Wrappers.
  - A plain `<button>` gets a Wrapper of its own, `UnifiedNativeButton`, with no prefix or suffix, since it has none. Its steps read as any button's ("click button “Recheck now”"). This is Flow's own split between `Button` and `NativeButton`. `UnifiedButton` stays bound to `<vaadin-button>`.
  - Headings and lists (`ol`, `ul`, `li`) get Wrappers in the same change, which the report's tests wait for.
  - Native form fields, `img` and `table` are looked at separately.
- **`getText()` and `withText(..)` stay the DOM's `textContent`.** Text that runs together ("To do1 left") is a bug in the page's markup, not the API's: `textContent` is the same on every Testing Tool, and spacing blocks apart needs the CSS that Browserless doesn't have. So the report's markup is fixed instead:
  - a space between pieces that are separate words;
  - an `aria-label` where an element's name should differ from its text;
  - the "?" help marker moved out of the text it sits in.

  The report gets better for screen readers too.
- **`page.navigate(page.secret(..))`.** A path with a secret in it, like the Review Server's `?token=`, is shown masked in the User Steps, as `setValue(page.secret(..))` is. The token is a per-server key that dies with the test's server, so it does no harm in evidence. The addition is general, for magic-link logins too, and the report's tests use it once it exists.
- **Step wording stays the path.** A page without Flow views is described by its path (`/report.html`), and its hash routes aren't shown. The steps read well without a view name, which is a later idea.
- **The raw Playwright tests are the reference until they are all gone.** Each raw test class is ported to Unified UI Tests and removed once its checks are covered. When the Unified API can't express a check:
  - a report-specific one, such as the To-do wizard's state, gets a Custom Wrapper in the module, never the Escape Hatch;
  - one that any application could hit gets an API ticket, which blocks that port.

## Considered Options

- **`UnifiedButton` also matches a plain `<button>`.** Rejected: its prefix, suffix and theme mean nothing on a native button, and the match would be a hack around a missing Wrapper.
- **The report switches to `<vaadin-button>`.** Rejected: the report would change to suit the API, instead of the API covering a common element.
- **A space between blocks in `getText()`.** Rejected: the tools would no longer agree, and `withText(..)` and `getText()` would no longer be the same text.
- **A public API to start a Review Server on a canned run.** Rejected: nobody outside this repository needs one.
- **The tests in the demo module, or next to the raw ones in the Playwright adapter.** Rejected, as above.
- **Keep the raw tests forever and add Unified tests only for the videos.** Rejected: the point is to find out what the API can't do.

## Consequences

- The report's tests and its videos are the same code. A change to the report that breaks a video breaks a test.
- A bug in the Unified API could hide a bug in the report. The raw tests keep catching it until each is ported.
- The library gains `UnifiedNativeButton`, heading and list Wrappers, and `navigate(Secret)`. They have users outside the report.
- _Amended 2026-12-13 in [#1119](https://github.com/parttio/unified-testing-tool/issues/1119), [#1120](https://github.com/parttio/unified-testing-tool/issues/1120), [#1121](https://github.com/parttio/unified-testing-tool/issues/1121):_ the ports are done. `ReviewPageTest`, `UnifiedReportPageTest` and `ComparedRunsPageTest` are removed, and the Unified Report has no raw Playwright tests left. `unified-test-report-it` tests it in three setups:
  - a Review Server on a canned run (`CannedReview`, `LiveReview`);
  - a report opened from disk (`DiskReport`);
  - runs compared by `CompareRuns` (`ComparedRuns`).

  None uses the Escape Hatch. Report-specific gaps have Custom Wrappers in the module. Some of these stand in for native elements the library doesn't wrap yet: `NativeTable`, `NativeTableRow`, `NativeDetails`, `NativeImage`, `NativeSelect`, `NativeTextInput` and `NativeVideo` (#1115, #1128). `DrawerToggle` stands in for a Vaadin component (#1140). Each is replaced when its ticket lands.

  Unlike the rule above, a general gap didn't block its port. The port landed with the check expressed another way, or dropped, and the gap was filed as a ticket under [#1111](https://github.com/parttio/unified-testing-tool/issues/1111) that names the check it would restore:
  - the page's URL, and a link that opens a new window (#1129);
  - a text matching a pattern (#1130);
  - no request leaving the application (#1131);
  - an `aria-hidden` decoration flagged as an Unnamed Control (#1132);
  - looking inside a link (#1134);
  - a View Diff that misses a change of pressed, selected or current state, so the assertion after it reads as Misplaced (#1135);
  - geometry and element order (#1136);
  - hover and double-click (#1137);
  - focus and full screen (#1138);
  - a retried assertion on a list's items (#1139);
  - the browser's Back and Forward (#1142).

  Blocking the ports would have kept the raw tests, and kept the API's gaps unlisted, for as long as the slowest ticket. So the Consequence above, "the raw tests keep catching it", no longer holds: until those tickets land, those checks are weaker than the raw tests were. Product Videos from these tests (#1110) are still to come.
- _Amended 2026-12-14 in [#1110](https://github.com/parttio/unified-testing-tool/issues/1110):_ the Product Videos from these tests have come: `FixAFailingTestTest` and `ComparedToolsTest#comparesTwoRuns` are recorded on each release (ADR 0042).
- _Amended 2026-12-14 in [#1111](https://github.com/parttio/unified-testing-tool/issues/1111):_ the general gaps listed above have all landed, and each restored the check it named (#1129, #1130, #1131, #1132, #1134, #1135, #1136, #1137, #1138, #1139, #1142). So did the gaps found while fixing them:
  - an image's `alt` and a `title` in the accessible name (#1146);
  - `withTextMatching(..)` on any component, then on a chat message and a confirm dialog (#1149, #1166);
  - a click on Browserless that runs no double-click listener (#1155), and bubbles to its ancestors, also from a SideNav item and a checkbox (#1168, #1177, #1178);
  - hover, double-click and focus on the Vaadin 8 Testing Tool (#1157);
  - a View Diff that sees plain HTML text and focus moves (#1162, #1170);
  - a confirm dialog's text filters and step name, compared and read with their whitespace normalised (#1175, #1181).

  No test in `unified-test-report-it` ends with a Misplaced assertion. `NativeTextInput` and `NativeVideo` gave way to the library's Wrappers (#1128), and `DrawerToggle` to `UnifiedDrawerToggle` (#1140). `NativeTable`, `NativeTableRow`, `NativeDetails`, `NativeImage` and `NativeSelect` stay as Custom Wrappers: the research on native Wrappers (#1115) is deferred. Apart from those five, the Consequence "the raw tests keep catching it" holds again: the Unified tests check what the raw tests did.
