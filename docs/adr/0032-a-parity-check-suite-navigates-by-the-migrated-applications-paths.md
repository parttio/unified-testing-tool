---
status: accepted
---

# A Parity Check suite navigates by the migrated application's paths, and the Vaadin 8 Testing Tool converts them

A Parity Check suite can't name view classes: the Vaadin 8 application has no Flow views, and the suite doesn't compile against either application. The spike (#927) navigated by path and passed on both applications, but only because its Vaadin 8 copy used `@PushStateNavigation`. Most Vaadin 8 applications use `#!` fragments, so the same view has a different URL on each side. Decided in #929.

## Decisions

- **No new API.** A parity suite navigates with `navigate("profile")` and checks where it landed with `hasPath`, `hasPathMatching` and `hasTitle`, which every Testing Tool already supports ([3. Navigation](../spec/03-navigation.md)). It uses `@UnifiedUITest`, never `@UnifiedSpringBootTest`, and does not use `navigate(View.class)`, `isAt(View.class)` or any `com.vaadin.flow` type.
- **The paths are the migrated application's.** As with component types (ADR 0031), the suite is written for the application that stays. The Vaadin 8 Testing Tool converts each path to the old application's URL: unchanged for `@PushStateNavigation`, or after `#!` for fragment navigation (`profile` opens `#!profile`, and `hasPath("profile")` reads the fragment). The conversion is a setting of the Vaadin 8 Testing Tool, not something the suite knows about. The old application isn't changed to fit the suite.
- **An opt-in style rule enforces it.** `UnifiedStyleRules.PARITY_CHECK` in `unified-test-archunit` rejects route-class navigation, `isAt`, `@UnifiedSpringBootTest` and Flow imports in the tests it checks. It is not part of `ALL`, because ordinary suites should use route classes. The Vaadin 8 Testing Tool also fails on those calls at run time, with a message that names the Parity Check.
- **A Parity Check runs against a running application, local or remote**, which the test reaches through its Base URL. How each application is started (Jetty, Spring Boot, a container or by hand) is outside the Unified API, and the two setups need not match.
- **Signing in goes through the application's own login form**, as a User Task that both applications share. Keeping the login screen's texts is a Migration Constraint like any other screen's.

## Considered Options

- **A portable path check next to `isAt`.** Rejected: `hasPath` already is one.
- **The suite uses the old application's paths, or both.** Rejected: it ties the long-lived suite to the application that goes away.
- **A Migration Constraint that switches the Vaadin 8 application to push-state first.** Rejected: it changes the application being compared against, and a Parity Check must not expect the old application to be well built.

## Consequences

- A migration that renames a path beyond the fragment conversion needs a per-path rule in the Vaadin 8 Testing Tool's conversion. That is not built until a real application needs it.
- The Parity Check guide page shows the restricted style, the conversion setting and a login User Task.
