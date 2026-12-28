# 3. Navigation

Decided in [#16](https://github.com/parttio/unified-testing-tool/issues/16).

```java
page.navigate(ProfileView.class);                              // recommended
page.navigate(OrderView.class, 42L);                           // HasUrlParameter
page.navigate(OrderView.class, new RouteParameters("id", "42"));
page.navigate(PlanView.class, QueryParameters.of("week", "2026-11-02"));
page.navigate(OrderView.class, new RouteParameters("id", "42"), QueryParameters.of("tab", "2"));
page.navigate("profile?tab=2");                                // path, relative to the base URL
page.reload();
page.goBack();                                                 // the browser's Back, and goForward()

assertThat(page).isAt(ProfileView.class);
assertThat(page).hasPath("profile").hasQueryParameter("tab", "2");
assertThat(page).hasPathMatching("products/\\d+");               // a path the test only partly knows
assertThat(page).hasTitle("Profile");
assertThat(page).hasFragment("todo=1&stage=1");                  // the whole URL: needs a browser
assertThat(page).hasUrlMatching("http://localhost:\\d+/console\\?.*");
```

| Rule | Detail |
|---|---|
| Two forms | Route class (refactor-safe, recommended) or path. Path form covers routes registered at runtime. |
| Query parameters | Either form: `QueryParameters` after the route class, with or without `RouteParameters`, as Flow's `UI.navigate(..)` takes them, or a query string in the path. The User Step names them: `open Plan with “week=2026-11-02”`. |
| Relative only | Paths are relative to the test's base URL ([2. Test setup](02-test-setup.md#the-base-url-of-a-test)). Absolute or external URLs need `@RequiresBrowser`. |
| User Step | The route class form reads `open People` (the view's name in words, without "View"); the path form reads the path as given, `open “profile?tab=2”`. The root route reads `open “/”`, whether it is spelled `""` or `"/"`, and so does a link click that navigates to it. |
| Opens the URL | `navigate(..)` opens the view as a user typing its address does, on every Testing Tool: a page load, so a new UI in the same Vaadin session. The signed-in user and the session's attributes stay; what the previous UI held, such as a dialog Flow attached to the UI, doesn't. Browserless opens a new UI too, as for `reload()`, and keeps a `@PreserveOnRefresh` view navigated to its own path, as a browser does (#749). Only the opened view is built there, not the application's home view, which Browserless Test shows in every new window. To test navigation inside the UI, follow a link (`UnifiedLink.click()`) or click what navigates. |
| Returns nothing | Auto-Waits until the view is shown and the server is idle. The view instance is available only via the Escape Hatch (Browserless). |
| Flow types | Route classes, `RouteParameters`, `QueryParameters` from `flow-server`. |
| Reload | `page.reload()` on every Testing Tool (Browserless simulates it, `@PreserveOnRefresh` respected). |
| Back / forward | `page.goBack()` and `page.goForward()` on every Testing Tool: the User Steps `go back` and `go forward`, with their View Diff, Auto-Waited as `navigate(..)`. Browsers use their own history. Browserless keeps each window's: back to a view reached inside the UI (a link, a button that navigates) keeps the UI and navigates its router as on a `popstate`; back from a page that was opened (`navigate(..)`), or forward to one, loads the other page anew, in a new UI. Nothing to go back to does nothing ([ADR 0046](../adr/0046-a-test-goes-back-and-forward-in-the-history-browserless-keeps-its-own.md), [#1142](https://github.com/parttio/unified-testing-tool/issues/1142)). |
| `isAt(view)` | Browsers match the page's current location (read in the page, so a RouterLink or `history.pushState` navigation counts) against the view's route template and each of its `@RouteAlias`es, with the layouts' prefixes: a required `:x` matches one segment, an optional `:x?` zero or one, a wildcard `:x*` the remaining ones; a regex constraint is not checked, nor are query parameters. A view with no route (an error view) is matched by the view the page's UI shows: `@UnifiedSpringBootTest` serves a test-only endpoint (`/__unified/current-view`) that answers for the caller's own Vaadin session. Browserless checks the current view's class. |
| `hasPath(path)`, `hasPathMatching(regex)` | The page's path, without a leading `/` and the query string, on every Testing Tool. `hasPath` compares it exactly. `hasPathMatching` checks it against a regular expression (a `String`, or a `java.util.regex.Pattern` for flags), which must match the whole path: `products/\d+` passes on `products/42`, not on `products` or `products/42/edit`; `products/.+` checks a prefix. A leading `/` in the pattern is ignored, as in `hasPath`. An invalid pattern throws `PatternSyntaxException` at the call, without waiting. The User Steps read `see path “profile”` and `see path matching “products/\d+”`. There is no path getter: the path is checked, not read ([ADR 0017](../adr/0017-the-page-path-is-checked-not-read.md)). |
| `hasUrl(url)`, `hasUrlContaining(text)`, `hasUrlMatching(regex)`, `hasFragment(fragment)` | The page's whole URL as the browser shows it (`location.href`),: scheme, host and port, path, query string and fragment, encoded as in the address. They see what `hasPath` doesn't: a page outside the Base URL, such as one at another port, and the fragment, where a page that routes by fragment keeps its state. `hasUrl` compares it exactly, `hasUrlContaining` looks for a text in it, `hasUrlMatching` checks it against a regular expression that must match the whole URL, and `hasFragment` compares the part after the `#` exactly (a leading `#` is ignored, `""` checks that there is none). The User Steps read `see URL “…”`, `see URL containing “…”`, `see URL matching “…”` and `see fragment “…”`. They need `@RequiresBrowser`: Browserless has no address beyond the path and query string the router sees, and the fragment never reaches the server ([ADR 0047](../adr/0047-a-test-checks-the-whole-url-and-follows-a-link-into-the-window-it-opens.md), [#1129](https://github.com/parttio/unified-testing-tool/issues/1129)). |
| `hasTitle(title)` | The page's title, exactly, on every Testing Tool: what a view's `@PageTitle`, `HasDynamicTitle` or `Page.setTitle(..)` set. Browsers read `document.title`; Browserless reads the title the UI last sent (`UI.getInternals().getTitle()`), which Flow keeps on the server. A title set by the page's own script or the HTML template, not through Flow, is seen in a browser only. |

## In a Parity Check

A Parity Check suite ([ADR 0032](../adr/0032-a-parity-check-suite-navigates-by-the-migrated-applications-paths.md)) runs on a Vaadin 8 application, which has no Flow views, so it uses only the path form:

| Rule | Detail |
|---|---|
| Paths only | `navigate("profile")`, then `hasPath`, `hasPathMatching` and `hasTitle`. No `navigate(View.class)`, no `isAt(..)`, no `@UnifiedSpringBootTest` (the test is a `@UnifiedUITest` reaching a running application through its Base URL). The `PARITY_CHECK` style rule checks it ([12. Readable tests, Style rules](12-readable-tests.md#style-rules)). |
| The migrated application's paths | The suite's paths are the migrated application's. The Vaadin 8 Testing Tool converts them to the old application's URLs: unchanged for `@PushStateNavigation`; after `#!` with `vaadin.testing.vaadin8.fragment-navigation=true`, both to open (`profile` opens `#!profile`) and to check (`hasPath("profile")` reads the fragment). The old application is not changed to fit. |
| Elsewhere | On the Vaadin 8 Testing Tool, `navigate(Class)` and `isAt(..)` fail at once with a message naming the Parity Check. |

## Route class to URL (browser Testing Tools)

Resolved **statically** from annotations, without the running app's router:

```mermaid
flowchart LR
    V["@Route(&quot;profile&quot;)<br/>ProfileView"] --> L["layout chain<br/>@RoutePrefix(&quot;app&quot;)"]
    L --> U["base URL + /app/profile"]
```

Route parameters are filled into the template; without them, optional (`:x?`) and wildcard (`:x*`) segments are
dropped: `navigate(StorefrontView.class)` on `storefront/:orderID?` opens `storefront`. A route with a required
parameter (`:x`) can't be opened without it: `navigate(view)` fails with a `UnifiedAssertionError` naming the
parameter, on every Testing Tool.

Routes registered at runtime (`RouteConfiguration`) use the path form.

## Requirements on Testing Tool adapters

- Resolve route classes from `@Route` and parent layouts' `@RoutePrefix`, plus route and URL parameters, and query
  parameters (`AdapterSession.navigate(view, parameters, query)`; its default opens the path the annotations give)
.
- After navigation, wait for the target view and an idle server.
- Read the page's title as it is now (`AdapterSession.title()`).
- Location and title assertions retry until the timeout.
