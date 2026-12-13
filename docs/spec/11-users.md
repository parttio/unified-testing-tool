# 11. Users and windows

Decided in [#34](https://github.com/parttio/unified-testing-tool/issues/34). A second user without Spring Security: [ADR 0022](../adr/0022-a-second-user-signs-in-through-the-app-open-new-session.md) ([#681](https://github.com/parttio/unified-testing-tool/issues/681)).

## Running as a user

Spring Security's own `@WithMockUser` (and `@WithUserDetails`) on the test method or class:

```java
@UnifiedSpringBootTest
class AdminViewTest {
    @Test
    @WithMockUser(username = "alice", roles = "ADMIN")
    void adminSeesSettings(UnifiedPage page) {
        page.navigate(AdminView.class);
        assertThat(page).isAt(AdminView.class);
    }
}
```

`@WithMockUser` comes from Spring Security's test support, which a project tested through its login form may not have yet. Add it as a test dependency: `spring-boot-starter-security-test` on Spring Boot 4, or `org.springframework.security:spring-security-test` otherwise.

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-security-test</artifactId>
    <scope>test</scope>
</dependency>
```

| Testing Tool | How the adapter logs in |
|---|---|
| Browserless | `SpringBrowserlessApplicationContext.createSecured(..)`, then `newUser(username, roles…)` |
| Playwright, Selenium | Opens a **test-only login endpoint** once before the test; it puts the user into the HTTP session. The endpoint is the Unified API's own (`unified-test-spring`, `TestLogin`), shared by both browser tools. Dramafinder 2.0.2 has a public sign-in too ([parttio/dramafinder#236](https://github.com/parttio/dramafinder/issues/236)), but using it would make `unified-test-spring`, and so Browserless and Selenium projects, depend on Dramafinder |

```mermaid
sequenceDiagram
    participant T as Test (@WithMockUser alice/ADMIN)
    participant A as Browser adapter
    participant S as App (same JVM, random port)
    A->>S: GET /__unified-test/login?token=… (alice, ADMIN registered in the test JVM)
    S->>S: SecurityContext into the HTTP session
    S-->>A: session cookie
    T->>A: page.navigate(AdminView.class)
    A->>S: request with cookie, logged in as alice
```

The endpoint exists only in `@UnifiedSpringBootTest` test contexts: `unified-test-spring` is a test dependency and never ships with the application.

**Testing the login itself:** no annotation; navigate to the login view and use the form like any other view.

**Logout:** no API. Use the application's logout, or open another user.

## Several windows and users

`UnifiedPage` is **one window of one user**. More come from the page:

```java
UnifiedPage second = page.openWindow();             // same user, same session
UnifiedPage bob = page.openAsUser("bob", "USER");   // another user, own session
UnifiedPage other = page.openNewSession();          // own session, nobody signed in
UnifiedPage help = page.windowOpenedBy(() -> page.find(UnifiedLink.class).withText("Help").click()); // unreleased
```

| Call | Browserless | Playwright, Selenium |
|---|---|---|
| `openWindow()` | `user.newWindow()` | new page in the same browser context |
| `openAsUser(name, roles…)` | `app.newUser(name, roles…)` | new browser context, logged in through the endpoint |
| `openNewSession()` | `app.newUser()`: no security context | Playwright: new browser context, not traced. Selenium: new browser. No login |
| `windowOpenedBy(action)` *(unreleased)* | a link with a `target` to a route opens it in `user.newWindow()` | Playwright: the page's `popup`. Selenium: the browser's new window handle |

All windows and users close at the end of the test. `openAsUser` and `openNewSession` start on no view: navigate first.

### The window a link opens

> **Unreleased:** on `main`, not in `0.1.0-alpha7`. See [what is unreleased](../releases/unreleased.md).

`windowOpenedBy(action)` runs the action, such as a click on a link with `target="_blank"`, and returns the window it opened, of the same user and session, once its page has loaded. The action's own User Steps come first, then the check `see window 2 open`, which waits as a check does and fails when no window opens; the window's steps are then named `window 2`, as for `openWindow()`. A window that was open before the action isn't one. Browserless follows a link with a `target` to a route of the application into a new window of the same user while the action runs; outside `windowOpenedBy`, such a link fails on Browserless, as before. A window the application's own code opens (`Page.open(..)`, `window.open` in a script) is seen in a browser only. The Vaadin 8 Testing Tool opens one window per test ([ADR 0047](../adr/0047-a-test-checks-the-whole-url-and-follows-a-link-into-the-window-it-opens.md), [#1129](https://github.com/parttio/unified-testing-tool/issues/1129)).

### A second user without Spring Security

`openAsUser` needs Spring Security: Browserless signs the user in through `createSecured(..)`, the browsers through the test-only endpoint of `@UnifiedSpringBootTest`. Without it, `openNewSession()` gives a window in a session of its own with nobody signed in, whatever the test's `@WithMockUser`. The test signs in through the application's own login, as a user does, usually with `UnifiedLogin`. That is a User Step, with Auto-Wait, Near Misses and the password masked. A sign-in the test repeats is its own helper or User Task, not a Unified API type:

```java
UnifiedPage officer = admin.openNewSession();
officer.step("Sign in as officer", () -> {
    officer.navigate(LoginView.class);
    officer.find(UnifiedLogin.class).login("officer", password);
});
```

On Browserless, a `LoginForm` with a form `action` (Spring Security's `/login`) can't be submitted, as for the test's own page. An application that signs in through its `LoginEvent` listener works on every Testing Tool. The User Step reads `open a new session`, and the reports call the window `session 2`, `session 3`, and so on.

## Implementation status

| | Browserless | Playwright | Selenium |
|---|---|---|---|
| `@WithMockUser`, `@WithUserDetails` (method, class, `@Nested`) | done: Spring's test listener sets the user, the adapter passes it to `createSecured(..).newUser(auth)` | done: login endpoint before the test body | done: login endpoint before the test body |
| `openWindow()` | done | done (page in the same context) | done (tab in the same browser) |
| `openAsUser(..)` | done | done (new browser context, logged in) | done (new browser, logged in) |
| `openNewSession()` | done (new user, anonymous) | done (new browser context) | done (new browser) |
| `windowOpenedBy(action)` *(unreleased)* | done (a link with a `target`) | done (the page's popup) | done (the new window handle) |
| Redirects (anonymous → login view, missing role → access denied) | asserted like any navigation | same | same |

## Requirements on Testing Tool adapters

- Read `@WithMockUser` / `@WithUserDetails` from the test method, then the class.
- Browser adapters: log in through the test-only endpoint before the test body runs.
- `openWindow` shares the user's session; `openAsUser` and `openNewSession` never do.
- `openNewSession` signs nobody in, even when the test has a user.
