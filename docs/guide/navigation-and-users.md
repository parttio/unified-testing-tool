# Navigation, users and windows

Spec: [3. Navigation](../spec/03-navigation.md), [11. Users](../spec/11-users.md).

## Opening a view

```java
--8<-- "unified-test-demo/src/test/java/demo/GuideExamples.java:navigate"
```

`navigate` returns once the view is shown and the server is idle. The route class form survives renaming a route; use the path form for routes registered at runtime. Query parameters go after the route class, as in Flow's `UI.navigate(..)`:

```java
--8<-- "unified-test-demo/src/test/java/demo/NavigationTest.java:navigatesByClassWithQuery"
```

`navigate` opens the address, as a user typing it does: a new page, on every Testing Tool. The user stays signed in, but a dialog left open on the previous view is gone. To test what the app keeps while the user moves around in it, follow a link instead. That stays in the same UI:

```java
--8<-- "unified-test-demo/src/test/java/demo/NavigationTest.java:followingALinkKeepsTheDialogOfTheUi"
```

## Back and forward

> **Unreleased:** on `main`, not in `0.1.0-alpha7`. See [what is unreleased](../releases/unreleased.md).

`page.goBack()` and `page.goForward()` press the browser's Back and Forward, on every Testing Tool, and wait as `navigate` does. Their User Steps read `go back` and `go forward`:

```java
--8<-- "unified-test-demo/src/test/java/demo/NavigationTest.java:goesBackAndForward"
```

Back to a view the user reached by a link or a button stays in the same UI, so a dialog attached to the UI is still open. Back from a page that `navigate` opened loads the page before it anew, as a browser does. Browserless keeps a history of its own the same way, but follows every link inside the UI, also one that loads a page in a browser.

## Checking where the page is

```java
--8<-- "unified-test-demo/src/test/java/demo/NavigationTest.java:navigatesByPathWithQuery"
```

`isAt(..)` also follows navigation the app does itself: a button that navigates, a `RouterLink`, a redirect to the login view:

```java
--8<-- "unified-test-demo/src/test/java/demo/GuideExamples.java:redirected"
```

`isAt(..)` matches the route template, so it can't tell `shipment` from `shipment/42`, and `hasPath(..)` needs the whole path. When part of the path isn't known in advance, such as the id of an item the test just created, use `hasPathMatching(..)` with a regular expression that matches the whole path. It retries like `hasPath`:

```java
--8<-- "unified-test-demo/src/test/java/demo/NavigationTest.java:hasPathMatching"
```

### The whole URL

> **Unreleased:** on `main`, not in `0.1.0-alpha7`. See [what is unreleased](../releases/unreleased.md).

`hasPath(..)` sees the path under the Base URL. To check what else the address holds, such as the fragment where a page keeps its state, or a page at another host or port, check the whole URL with `hasUrl(..)`, `hasUrlContaining(..)`, `hasUrlMatching(..)` or `hasFragment(..)`. They read the address as the browser shows it, so they need `@RequiresBrowser`:

```java
--8<-- "unified-test-demo/src/test/java/demo/LinkTest.java:checksTheWholeUrl"
```

## Running as a user

With Spring Security, put Spring's own `@WithMockUser` or `@WithUserDetails` on the test or the class. On Browserless it sets the security context; on Playwright and Selenium the browser logs in through a test-only endpoint. The test is the same:

```java
--8<-- "unified-test-demo/src/test/java/demo/UsersTest.java:adminSeesTheAdminArea"
```

`@WithMockUser` comes from Spring Security's test support, which a project tested through its login form may not have yet. Add it as a test dependency: `spring-boot-starter-security-test` on Spring Boot 4, or `org.springframework.security:spring-security-test` otherwise.

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-security-test</artifactId>
    <scope>test</scope>
</dependency>
```

## Several windows and users

| Need | Write | Session |
|---|---|---|
| a second tab of the same user | `page.openWindow()` | shared |
| another user at the same time | `page.openAsUser("bob", "USER")` | its own |
| another user, signing in through the app's login | `page.openNewSession()` | its own, nobody signed in |

```java
--8<-- "unified-test-demo/src/test/java/demo/UsersTest.java:openWindowSharesTheSession"
```

```java
--8<-- "unified-test-demo/src/test/java/demo/GuideExamples.java:anotherUser"
```

Each page is used on its own; there is no switching. All windows close at the end of the test.

### The window a link opens

> **Unreleased:** on `main`, not in `0.1.0-alpha7`. See [what is unreleased](../releases/unreleased.md).

A link with `target="_blank"` opens a window of its own. `page.windowOpenedBy(..)` runs the click and returns that window, once its page has loaded, on Browserless, Playwright and Selenium:

```java
--8<-- "unified-test-demo/src/test/java/demo/LinkTest.java:followsALinkIntoTheWindowItOpens"
```

The click is a User Step as usual, followed by the check `see window 2 open`, which fails if no window opens. Browserless follows a link with a `target` to a route of the application into a new window of the same user. A window the application's own code opens, such as with `Page.open(..)`, is seen in a browser only.

### A second user without Spring Security

`openAsUser(..)` signs the user in through Spring Security. An application without it (or a test that should go through the real login) opens a new session with nobody signed in, and signs in through the application's own login form with [`UnifiedLogin`](components.md). Put the sign-in in a helper of the test, so each user is one User Task:

```java
--8<-- "unified-test-demo/src/test/java/demo/UsersTest.java:openNewSessionSignsIn"
```

The new session ignores the test's `@WithMockUser`, and starts on no view. On Browserless it is a new user of the same application; on Playwright a new browser context, which isn't traced; on Selenium a new browser. On Browserless, a login form that posts (`setAction(..)`, Spring Security's `/login`) can't be submitted: give that test `@RequiresBrowser`.

## Spring beans

`@UnifiedSpringBootTest` is a `@SpringBootTest`, so the usual Spring test tools work, such as `@MockitoBean`:

```java
--8<-- "unified-test-demo/src/test/java/demo/MockedServiceTest.java:usesTheMock"
```

On Playwright and Selenium the app runs in a server thread, not in the test's thread: `@Transactional` on a test can't roll back what the app did there, so the Unified API refuses it on those tools.
