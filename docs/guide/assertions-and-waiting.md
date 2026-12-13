# Assertions and waiting

In a browser, the page updates a moment after the server answers. A test that reads a value too early fails now and then. The Unified API removes the waits from your test: actions wait, Wrappers wait, and assertions retry. Spec: [5. Waiting](../spec/05-waiting.md).

## Assert with `assertThat`

```java
import static com.vaadin.testing.unified.assertion.UnifiedAssertions.assertThat;

--8<-- "unified-test-demo/src/test/java/demo/GuideExamples.java:assertions"
```

Each assertion retries until it holds or the timeout (10 s by default) passes, then fails with a `UnifiedAssertionError` that names what it expected and the values it saw while waiting ([Reading reports and failures](reports-and-failures.md#the-failure-message)). Chained assertions each retry. Each assertion is reported as a User Step: `see notification “Saved Alice”`.

| Wrapper | Assertions (besides the common ones) |
|---|---|
| every Wrapper | `exists()`, `doesNotExist()`, `hasCount(n)`, `isVisible()`, `isHidden()`, `isEnabled()`, `isDisabled()`, `hasText(..)`, `hasTextContaining(..)`, `hasTextMatching(regex)` *(unreleased)* ([a text the test only partly knows](#a-text-the-test-only-partly-knows)), `hasProperty(name, value)`, `hasCssValue(..)` (browser only), `isInViewport()`, `isNotClipped()` (browser only, [Layout](#layout)), `hasFocus()` *(unreleased)*, `isFullScreen()` and `isNotFullScreen()` (browser only) *(unreleased)* ([Focus and full screen](components.md#focus-and-full-screen)), `isBefore(other)`, `isPlacedAt(other, ..)` (browser only) *(unreleased)* ([Where a component is](components.md#where-a-component-is)) |
| fields | `hasValue(..)`, `isEmpty()`, `isValid()`, `isInvalid()`, `hasErrorMessage(..)`, `isRequired()`, `hasLabel(..)` |
| `UnifiedCheckbox` | `isChecked()`, `isNotChecked()`, `isIndeterminate()`, `hasLabel(..)` |
| `UnifiedComboBox`, `UnifiedRadioButtonGroup` | `hasSelectedItem(..)`, `hasNoSelectedItem()`, `hasItems(..)` |
| `UnifiedMultiSelectComboBox` | `hasSelectedItems(..)`, `hasNoSelectedItems()`, `hasItems(..)` |
| `UnifiedLink` | `hasHref(..)` |
| `UnifiedDialog`, `UnifiedConfirmDialog` | `isOpen()`, `isClosed()`, `hasHeaderTitle(..)` ([closed](#check-that-a-dialog-or-notification-closed)) |
| `UnifiedNotification` | `isOpen()`, `isClosed()`, `hasText(..)`, `hasTextMatching(regex)` *(unreleased)* |
| `UnifiedTabSheet`, `UnifiedTabs` | `hasSelectedTab(..)`, `hasTabs(..)` |
| `UnifiedDetails` | `isOpen()`, `isClosed()`, `hasSummaryText(..)` |
| `UnifiedMenuBar` | `hasItems(..)`, `hasItems(path, ..)`, `hasItem(..)`, `hasItemEnabled(..)`, `hasItemDisabled(..)` |
| `UnifiedList` | `hasItems(..)`, `hasItemsContaining(..)`, `hasItemsMatching(..)` *(unreleased)* ([plain HTML](components.md#plain-html-and-text)) |
| `UnifiedGrid` | `hasRowCount(..)`, `isEmpty()`, `hasColumn(..)`, `doesNotHaveColumn(..)`, `hasColumnHeaders(..)` |
| grid row | `exists()`, `doesNotExist()`, `hasCount(n)`, `hasCellText(column, text)`, `isSelected()`, `isNotSelected()`, `hasDetailsOpen()`, `hasDetailsClosed()` |
| grid column | `hasCellTexts(..)`, `isSortedAscending()`, `isSortedDescending()` |
| `UnifiedPage` | `isAt(View.class)`, `hasPath(..)`, `hasPathMatching(regex)`, `hasQueryParameter(..)`, `hasTitle(..)`, `hasNoErrors()` ([what the application logged](reports-and-failures.md#what-the-application-logged)), `hasNoRequestsOutside(..)` *(unreleased, browser only)* ([requests outside the application](reports-and-failures.md#requests-outside-the-application)), `hasNoUnnamedComponents()` *(unreleased)* ([Unnamed controls](reports-and-failures.md#unnamed-controls)), `hasNoHorizontalScroll()`, `hasNoLayoutFindings()` (browser only, [Layout](#layout)) |

## A text the test only partly knows

> **Unreleased:** on `main`, not in `0.1.0-alpha7`. See [what is unreleased](../releases/unreleased.md).

`hasText(..)` needs the whole text. When part of it isn't known in advance, such as a time, a date or a generated id, use `hasTextMatching(..)` with a regular expression that matches the whole text, as `hasPathMatching(..)` does for the path. It retries like `hasText`, and reads `see paragraph (id “showing”) with text matching “Shipment \d+”` in the reports. A compiled `Pattern` takes flags, such as `Pattern.CASE_INSENSITIVE`:

```java
--8<-- "unified-test-demo/src/test/java/demo/NavigationTest.java:hasTextMatching"
```

A lookup finds a component the same way with `withTextMatching(..)`, a filter of every Wrapper with a text. In a browser the page matches the pattern as a JavaScript regular expression: write what both read alike, `\d`, `\w`, `\s`, classes, groups, alternation, quantifiers and `Pattern.quote(..)`, with the flags `CASE_INSENSITIVE`, `MULTILINE`, `DOTALL` or `LITERAL` ([ADR 0051](../adr/0051-a-lookup-finds-by-a-text-pattern-a-browser-matches-it-as-javascript.md)). A lookup that finds none lists the texts nearby, without a "Did you mean": a pattern stands for a text that changes.

```java
--8<-- "unified-test-demo/src/test/java/demo/NavigationTest.java:withTextMatching"
```

## Layout

In a browser, four assertions check the layout at the current [Viewport](configuration.md#viewports), as a user sees it ([ADR 0011](../adr/0011-responsive-testing-viewports-layout-findings-viewport-comparison.md)):

- `assertThat(page).hasNoHorizontalScroll()`: neither the page nor a container in it, such as AppLayout's content area, scrolls sideways. Grid, Tabs, TabSheet and VirtualList scroll sideways by design and don't count.
- `assertThat(page).hasNoLayoutFindings()`: no **Layout Finding**: nothing scrolls sideways, no component is clipped out of reach, and no component a user acts on overlaps another. What an open dialog or popover covers is meant to be covered.
- `assertThat(wrapper).isInViewport()`: on screen without scrolling, even if something covers it.
- `assertThat(wrapper).isNotClipped()`: no box with hidden overflow, and not the page, cuts it off. A user may have to scroll to it.

Two Wrappers say how Vaadin adapts to a narrow Viewport: `assertThat(appLayout).isOverlay()` and `isDrawerClosed()` ([App layout](components.md#app-layout)), and `assertThat(menuBar).hasOverflowItems("Share", "Print")` ([Buttons and menus](components.md#buttons-and-menus)).

Each measures the page in one round trip, waits for AppLayout's drawer to finish sliding, and retries until the timeout like any assertion. The failure says what it found: `the page scrolls sideways by 325 px`, `after scroll`, `clipped by div#box`.

To check every page a test visits, turn on the **automatic layout checks** with `vaadin.testing.layout-checks=on` ([Configuration](configuration.md)). The layout is then measured after every navigation, reload and `setViewport`, and at `page.checkLayout()`, a User Step of its own for any other moment, such as after opening the drawer. Each Layout Finding shows in amber under the User Step that measured it, in `report.html` and `user-steps.json`. They only report, unless `vaadin.testing.findings.layout=fail` (formerly `vaadin.testing.layout-findings`) makes the step fail, and `vaadin.testing.layout-checks.screenshots=on` keeps a screenshot per measurement with the finding's box on it. With the checks off, the default, nothing is measured: no extra round trip.

```java
@Test
@Viewport(width = 375, height = 667, name = "phone")
void fitsAPhone(UnifiedPage page) {
    page.navigate(ProfileView.class);
    assertThat(page).hasNoLayoutFindings();
    assertThat(page.find(UnifiedButton.class).withText("Save")).isInViewport();
}
```

## Getters don't retry

`getValue()`, `getText()`, `getItems()` and `all()` read the state **now**. Use them to get a value you need, not to check one:

```java
--8<-- "unified-test-demo/src/test/java/demo/GuideExamples.java:assertThatNotGetters"
```

## Waiting for anything else

`page.waitUntil(..)` polls a condition with the same timeout. Use it for what no assertion covers, such as a value of your own Wrapper:

```java
--8<-- "unified-test-demo/src/test/java/demo/AddonTest.java:wrapperWithoutOverride"
```

On Browserless, retrying assertions and `waitUntil` also run pending `UI.access` tasks and signal effects between attempts, so views updated from background threads behave as in a browser.

The condition is retried as a whole. A lookup or a read inside it doesn't wait on its own: when it would wait, such as a read of an element from `all()` that has gone since, the attempt counts as "not yet" and the condition runs again. So a condition over `all()` holds as soon as it is true, rather than one read waiting out the timeout. Only what the Testing Tool can't do ends the wait at once ([ADR 0019](../adr/0019-only-what-a-testing-tool-cannot-do-ends-a-wait-early.md)). To wait for overlays to close, [`isClosed()`](#check-that-a-dialog-or-notification-closed) needs no loop.

## Checking outside the UI

Some checks are not about what the user sees: an order stored in the database, a file written, a mail sent. Put them in a Backend Step, so the reports show them among the User Steps and the run summary counts them as a check ([Tests without a check](reports-and-failures.md#tests-without-a-check)):

```java
page.find(UnifiedButton.class).withText("Place order").click();
page.backendStep("order is stored", () -> assertThat(orders.findByCustomer("Alan")).hasSize(1));
```

The report shows it as `backend: order is stored`. Its work runs once, with plain JUnit or AssertJ assertions: the action before it already waited for the server to be idle. If the application stores the result later, from a background thread, wait for it first with `page.waitUntil(..)`. If the work throws, the Backend Step fails, and so does the test. A check of what the user sees still belongs in `assertThat(..)`, which retries.

## Timeouts

| Scope | How |
|---|---|
| the whole run | `vaadin.testing.timeout=20s` in `junit-platform.properties`, or `-Dvaadin.testing.timeout=20s` |
| one Wrapper | `wrapper.withTimeout(Duration.ofSeconds(30))` |

`withTimeout` returns the same Wrapper type, so its own methods chain after it:

```java
--8<-- "unified-test-demo/src/test/java/demo/GuideExamples.java:ownTimeout"
```

## Checking that something is there, or gone

Whether a component is there, and how many are, are assertions too: they retry like the others. There is no boolean `exists()`, and `all().isEmpty()` or `all().size()` reads once, without waiting, so a check built on it races the server ([A pause before a read](common-mistakes.md#waiting-with-a-sleep)). `exists()` passes with one or more matches, and `hasCount(n)` checks an exact number:

```java
--8<-- "unified-test-demo/src/test/java/demo/GuideExamples.java:counting"
```

A lookup includes hidden components. To check that a component is no longer shown:

```java
--8<-- "unified-test-demo/src/test/java/demo/GuideExamples.java:gone"
```

`doesNotExist()` reads as `see no button “Approve” (visible)` in the reports.

## Check that a dialog or notification closed

`isClosed()` waits until no dialog or notification the lookup matches is open: each one closed, or none is on the page any more. With a filter, it checks the one the test means while others stay open:

```java
--8<-- "unified-test-demo/src/test/java/demo/OverlayClosedTest.java:filteredDialogClosed"
```

Without a filter, `assertThat(page.find(UnifiedDialog.class)).isClosed()` waits until every dialog has closed, and fails naming the ones still open: `Found 1 open: dialog “First”`. `UnifiedConfirmDialog` and `UnifiedLogin` check the same way. Prefer the filtered lookup (`withHeaderTitle(..)` for a dialog, `withText(..)` for a notification): it says which overlay the test expects to close.

A notification is closed once its duration has elapsed or the application or the user closed it:

```java
--8<-- "unified-test-demo/src/test/java/demo/OverlayClosedTest.java:notificationClosed"
```

A notification's duration runs in the browser: on Browserless it stays open until the application closes it, so a check that waits for the duration declares `@RequiresBrowser`.

`isClosed()` or `doesNotExist()`? Lookups find open dialogs and notifications only, so both pass once the overlay closed. `isClosed()` says what the test means, and its failure names the open overlays. Use `doesNotExist()` for what is gone from the page, and `isHidden()` for what is still there but not shown.
