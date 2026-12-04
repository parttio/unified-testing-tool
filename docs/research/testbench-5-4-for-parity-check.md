# TestBench 5.4 for a Parity Check

Research for [#925](https://github.com/parttio/unified-testing-tool/issues/925), part of the map [#924](https://github.com/parttio/unified-testing-tool/issues/924) (a reduced Vaadin 8 Testing Tool on TestBench 5.4 for the Parity Check).

**Question.** What does it take to drive a Vaadin 8 application from a Unified UI Test through TestBench 5.4, in a test JVM on Java 21 next to this build? Which artifacts, can it run outside JUnit 4, how do its element classes find components by what the user reads, what does its wait check, and does it clash with TestBench 25 or `unified-test-api`?

Builds on [#822](https://github.com/parttio/unified-testing-tool/issues/822) and its note [`generation-legacy-parity.md`](https://github.com/parttio/unified-testing-tool/blob/research/generation-legacy-parity/docs/research/generation-legacy-parity.md) (legacy DOM, `aria-labelledby` captions, class names, TestBench 6 dropping Vaadin 8). Those facts are not repeated here.

Researched 2026-12-04 against:

- `vaadin/testbench` branch `5.4` at [`9d364bf`](https://github.com/vaadin/testbench/tree/9d364bf2e3a4acc7112d166f514152b65c37e29d) (2026-07-03, version `5.4-SNAPSHOT`) and tag [`5.4.0`](https://github.com/vaadin/testbench/tree/5.4.0);
- `vaadin/framework` tags [`8.14.3`](https://github.com/vaadin/framework/tree/8.14.3) and [`8.32.3`](https://github.com/vaadin/framework/tree/8.32.3) (`b167d99`);
- the published POMs and JARs on `maven.vaadin.com/vaadin-addons` and Maven Central (bytecode read with `javap`);
- `parttio/unified-testing-tool@0ee7bc5` (`origin/main`);
- the Vaadin docs pages linked below.

Labels: a **fact** has a source. **[opinion]** marks reasoning and estimates.

## Answer in short

1. **Artifacts.** `com.vaadin:vaadin-testbench:5.4.1` from `https://maven.vaadin.com/vaadin-addons` (not Maven Central). It brings `vaadin-testbench-core:5.4.1` (Selenium **4.13.0**, JUnit 4.12, Javassist, license-checker) and the Vaadin 8 element classes `vaadin-testbench-api:8.29.0` from Maven Central (F1–F3). TestBench 25.3.2, which this build gets from Vaadin 25.3.5, is on Selenium **4.52.0** (F4). The `5.4` branch has unreleased Java 21 dependency updates since 5.4.1 (F5).
2. **Vaadin 8.14 or 8.29?** The *test side* needs the 8.29+ element classes: `vaadin-testbench-api` 8.14.x was compiled against Selenium 3 and fails on 4.13 (F6). The *app side* can be the free 8.14 line [opinion, not run]: the classes only send ComponentLocator paths and read DOM class names, and the client code they talk to is the same in the public 8.14.3 and 8.32.3 sources (F7). `vaadin-testbench-api` 8.29 itself is under the Vaadin Commercial License, like TestBench (F3).
3. **Licence.** A static block in `com.vaadin.testbench.TestBench` checks the `vaadin-testbench` product the first time the class loads (F8). The key is a pro key (`~/.vaadin/proKey`, `vaadin.proKey`, `VAADIN_PRO_KEY`) or an offline key (`~/.vaadin/offlineKey`, `vaadin.offlineKey`, `VAADIN_OFFLINE_KEY`). TestBench's own CI writes a `proKey` file. Without a key on a developer machine it asks for a browser login (F8, F9).
4. **Outside JUnit 4: yes.** Only the base classes, rules and parallel runner import JUnit 4. `TestBench.createDriver(..)`, `ElementQuery` and the element classes don't. The Selenium adapter already uses TestBench 25 the same way (`TestBench.createDriver(newBrowser(..))`) (F10, F11). The JUnit 4 jar can be excluded as the adapter does today [opinion; class loading not run]. **Java 21:** the 5.4.1 release targets Java 8 and is only tested on Java 8 in TestBench's CI, against `selenium/standalone-chrome:latest`. The Java 21 dependency bumps (Javassist 3.31, EasyMock 5.6) are on the branch, not released (F5, F12). Not run on Java 21.
5. **Finding by what the user reads.** `ElementQuery` turns `$(TextFieldElement.class).caption("Name")` into a ComponentLocator path, `//com.vaadin.ui.TextField[caption="Name"]`, which the app's client resolves against **server-side connector state**. The match is exact string equality on the raw caption, so there is no whitespace normalisation, no `…Containing`, and with `setCaptionAsHtml` the caption is HTML (F13, F14). `id(..)` matches `Component.setId`, which is also the DOM `id` (F15). Vaadin 8 has nothing like `setTestId`. Mapping:
   - `withLabel` → the caption (state or `aria-labelledby`);
   - `withText` on a button → the button caption;
   - `withText` on a notification → `NotificationElement.getCaption()`/`getDescription()` (Notification is an extension, found by a special path; F16);
   - `withId` → `id(..)`;
   - `withTestId` → nothing [opinion: unsupported].
   
   [opinion] Use the element classes for *finding by type and acting*, and do the user-term filtering in the page with this project's shared `BrowserQueries` accessible-name script, which already follows `aria-labelledby` (#822 F7). That gives the spec's normalised and `…Containing` matching on both sides.
6. **Waiting.** Before every driver command except navigation, and before every element action, TestBench polls `window.vaadin.clients[*].isActive()` for at most **20 s**, then goes on **silently** (F17, F18). On Vaadin 8 `isActive()` is true while:
   - the initial UIDL is not handled;
   - a request is in flight;
   - deferred commands are queued;
   - any `DeferredWorker` has work pending. That includes a text field's pending lazy value change (the default is `LAZY`, 400 ms), the combo box and Grid.

   Vaadin's bootstrap registers a placeholder client that reports busy until the real client is up, so a page load is covered (F19, F20). The wait covers spec 05's "before the action" and, through the next command, the round trip after it. It doesn't cover three things: the address-bar change of Vaadin 8 Navigator, server push started by a background thread, or a busy app (it gives up at 20 s, not 5 s). It never fails and it busy-loops with no sleep (F17). [opinion] The adapter needs its own `settle()` (ADR 0014's cap, plus a URL check) on top, much as the Selenium adapter does on Flow.
7. **Classpath clash: confirmed.** 35 top-level classes have the same fully qualified name in TestBench 25.3.2's `vaadin-testbench-shared` and TestBench 5.4.1's `vaadin-testbench-core`, among them `com.vaadin.testbench.TestBench`, `TestBenchElement`, `ElementQuery` and `TestBenchDriverProxy`. The two also need different Selenium majors' worth of API (4.13 against 4.52) (F21). **`unified-test-api` itself has no TestBench or Selenium dependency.** But every Wrapper names a Flow class in a runtime-retained `@UnifiedComponent(TextField.class)`, so the Vaadin 8 run still needs the Flow 25 component classes (`vaadin-core`, `provided` in the API) on its test classpath. `vaadin-core` 25.3.5 brings no TestBench (F22). Whether Flow's transitive libraries and Selenium 4.13's agree was not checked.

**For the spike (#927) [opinion]:** nothing here blocks it. Plan for these:

- a separate test module or profile with `vaadin-testbench:5.4.1` (JUnit 4 excluded) and the `vaadin-addons` repository;
- a pro key on the machine;
- Java 21 smoke-tested first (Javassist proxies, Selenium Manager with current Chrome);
- user-term filters done in the page, not by `caption(..)`;
- an adapter-side settle on top of `waitForVaadin`.

The test app can stay on free Vaadin 8.14.

## Findings

### Artifacts and versions

- **F1. Coordinates and repository.** `com.vaadin:vaadin-testbench` and `vaadin-testbench-core` 5.0.0 to **5.4.1** are on [`maven.vaadin.com/vaadin-addons`](https://maven.vaadin.com/vaadin-addons/com/vaadin/vaadin-testbench/maven-metadata.xml) (metadata last updated 2025-11-11). Maven Central has no `vaadin-testbench` 5.x. The source branch `5.4` is at `5.4-SNAPSHOT`. Its last commit is 2026-07-03, and the repository has no `5.4.1` tag (`git ls-remote` shows `5.4.0` only).
- **F2. What `vaadin-testbench` 5.4.1 brings.**
  - The parent POM pins `vaadin.version` 8.29.0 and `vaadin.testbench.api.version` = `${vaadin.version}`, with Java 8 source and target (`vaadin-testbench-parent-5.4.1.pom` L49–L54).
  - `vaadin-testbench` depends on `vaadin-testbench-core` and `com.vaadin:vaadin-testbench-api:8.29.0` ([`vaadin-testbench/pom.xml`](https://github.com/vaadin/testbench/blob/9d364bf2e3a4acc7112d166f514152b65c37e29d/vaadin-testbench/pom.xml)).
  - Core 5.4.1 depends on `selenium-java` 4.13.0 ("the last one that supports Java 8"), `license-checker` 1.13.5, `junit:junit` 4.12, `easymock` 3.1, `javassist` 3.30.2-GA and `gwt-elemental` 2.8.0 (`vaadin-testbench-core-5.4.1.pom` L20, L150–L190; branch: [`vaadin-testbench-core/pom.xml` L19–L20](https://github.com/vaadin/testbench/blob/9d364bf2e3a4acc7112d166f514152b65c37e29d/vaadin-testbench-core/pom.xml#L19-L20)).
- **F3. The element classes ship with the framework, not with TestBench.** `vaadin-testbench-api` is on Maven Central for every Vaadin 8 release up to 8.32.3. From 8.29.0 on, its POM names the "Vaadin Commercial License" and depends on `vaadin-testbench-core` 5.4.0 (8.29.0) or 5.4.1 (8.32.3). 8.14.3 is Apache 2.0 and depends on TestBench 5.2.0 (`vaadin-root-8.14.3.pom` L60, L103–L104; `vaadin-root-8.29.0.pom` L21–L22, L89). The `vaadin-server` POM is under the same licence split (8.14.3 Apache 2.0, 8.29.0 Vaadin Commercial License).
- **F4. TestBench 25 is on a much newer Selenium.** This build imports `vaadin-bom` 25.3.5 (`pom.xml` L55, L70–L75). That BOM sets `vaadin.testbench.version` 25.3.2, and `vaadin-testbench-parent` 25.3.2 sets `selenium.version` 4.52.0 and `maven.compiler.release` 21 (Maven Central POMs). So the two runs drive the browser through Selenium 4.13 and 4.52.
- **F5. Unreleased Java 21 work on `5.4`.** After the 5.4.1 bumps (2025-11-11), the branch has these commits:
  - "Update project dependencies for Java 21+ compatibility" (#2236, 2026-05-08): Javassist 3.31.0-GA, EasyMock 5.6.0, gwt-elemental 2.9.0, slf4j 2.0.17, compiler plugin 3.14.0;
  - "Dependency convergence issues (V8)" (#2243): Netty 4.1.133, async-http-client 2.14.5;
  - "Update license-checker … to 2.3.0" (#2277, 2026-07-03).

  None of this is in a release yet (`git log 5.4.0..origin/5.4`).

### Which Vaadin 8 line

- **F6. `vaadin-testbench-api` 8.14.x can't run on Selenium 4.13.** In the 8.14.3 jar, `NotificationElement.close()` calls `WebDriverWait.<init>(WebDriver, long)`. In the 8.29.0 jar it calls `WebDriverWait.<init>(WebDriver, Duration)` (`javap -c`). Selenium 4.13.0's `WebDriverWait` has only the `Duration` constructors (`javap` on `selenium-support-4.13.0.jar`). The 8.14.3 class would throw `NoSuchMethodError` there. The class lists of the two jars are the same except `FlashElement` (gone in 8.29.0). The public signatures of `TextFieldElement`, `ButtonElement`, `ComboBoxElement`, `GridElement` and `WindowElement` are unchanged.
- **F7. The public source after 8.14 changes only copyright lines in the parts TestBench talks to.** Between tags `8.14.3` and `8.32.3`, `git diff` over `client/.../componentlocator/`, `ApplicationConnection.java` and `testbench-api/` changes 92 lines, all copyright headers. The 8.32.3 tag's `NotificationElement` source still has the `long` constructor ([L40](https://github.com/vaadin/framework/blob/8.32.3/testbench-api/src/main/java/com/vaadin/testbench/elements/NotificationElement.java#L40)), unlike the published 8.29.0 jar (F6). So the extended-maintenance jars are not built from the public tags as they stand, and the public source can't show what the 8.15+ client code does.

### Licence

- **F8. How TestBench 5.4 checks.**
  - `TestBench`'s static initializer calls `LicenseChecker.checkLicenseFromStaticBlock("vaadin-testbench", "5.2", null)` ([`TestBench.java` L82–L85](https://github.com/vaadin/testbench/blob/9d364bf2e3a4acc7112d166f514152b65c37e29d/vaadin-testbench-core/src/main/java/com/vaadin/testbench/TestBench.java#L82-L85)), so the check runs on the first `TestBench.createDriver(..)`.
  - In `license-checker` 1.13.5, `LocalProKey` reads `vaadin.proKey` / `VAADIN_PRO_KEY` / `~/.vaadin/proKey`, and `LocalOfflineKey` reads `vaadin.offlineKey` / `VAADIN_OFFLINE_KEY` / `offlineKey` (string constants in the classes of `license-checker-1.13.5.jar`).
  - TestBench 5.4's CI writes `{"username":…,"proKey":…}` to `~/.vaadin/proKey` before running its tests, and also passes the legacy `-Dvaadin.testbench.developer.license` ([`.github/workflows/validation.yml`](https://github.com/vaadin/testbench/blob/9d364bf2e3a4acc7112d166f514152b65c37e29d/.github/workflows/validation.yml)).
- **F9. The Vaadin docs are split.**
  - The [Vaadin 8 TestBench licence page](https://vaadin.com/docs/v8/testbench/setup/testbench-license) still describes the old `.vaadin.testbench.developer.license` file and system property, and says TestBench "requires a network access to the license server".
  - The [current licences page](https://vaadin.com/docs/latest/flow/configuration/licenses) says a CI server needs a server key (`offlineKey`, or `vaadin.offlineKey` / `VAADIN_OFFLINE_KEY`) that "can only be used for production builds". It names TestBench as a tool that needs a commercial licence.
  
  Which of these license-checker 1.13.5 accepts for a TestBench run in CI (build type `null`) was not tested.

### Outside JUnit 4, on Java 21

- **F10. JUnit 4 sits only at the edges.** In `vaadin-testbench-core/src/main`, only `TestBenchTestCase`, `RetryRule`, `ScreenshotOnFailureRule` and `parallel/Parallel{Runner,Scheduler,Test,TestSuite}` import `org.junit` (`grep` at `9d364bf`). Three classes have no JUnit import:
  - [`TestBench.createDriver(WebDriver)`](https://github.com/vaadin/testbench/blob/9d364bf2e3a4acc7112d166f514152b65c37e29d/vaadin-testbench-core/src/main/java/com/vaadin/testbench/TestBench.java#L88) builds a Javassist proxy of `TestBenchDriverProxy`;
  - `ElementQuery` needs only a `SearchContext` that is a `HasTestBenchCommandExecutor`, which the proxy is ([`ElementQuery.java` L391–L397](https://github.com/vaadin/testbench/blob/9d364bf2e3a4acc7112d166f514152b65c37e29d/vaadin-testbench-core/src/main/java/com/vaadin/testbench/ElementQuery.java#L391-L397));
  - `TestBenchElement`.

  `vaadin-testbench-api`'s only dependency is `vaadin-testbench-core` (F3).
- **F11. The Selenium adapter already works this way on TestBench 25.** It depends on `vaadin-testbench-core` with `junit:junit` excluded, "only for TestBench's own JUnit 4 base classes, which the adapter doesn't use" (`unified-test-selenium/pom.xml` L18–L29). It wraps its browser with `TestBench.createDriver(newBrowser(context))` (`SeleniumAdapter.java` L50).
- **F12. Java and browser in TestBench 5.4's own CI.**
  - The workflow sets `JAVA_VERSION: 8`.
  - It runs the integration tests against a `selenium/standalone-${browser}:latest` service for Chrome and Firefox (`validation.yml` L11–L31), so a current Chrome is exercised through a hub.
  - Since #2237 (2026-05-08), the local integration tests create `new ChromeDriver()` and let Selenium's built-in manager find the driver, in place of WebDriverManager.
  - Nothing in the repository runs on Java 21.

### Finding components

- **F13. The query is a ComponentLocator path, resolved by the app's client.**
  - `ElementQuery.generateQuery()` appends the element class's `@ServerClass` value and a `[name="value",…]` predicate per `state(..)` call. `caption(c)` is `state("caption", c)` and `id(i)` is `state("id", i).first()` ([`ElementQuery.java` L194–L232, L417–L460](https://github.com/vaadin/testbench/blob/9d364bf2e3a4acc7112d166f514152b65c37e29d/vaadin-testbench-core/src/main/java/com/vaadin/testbench/ElementQuery.java#L194-L232)).
  - `TestBenchDriverProxy` runs `window.vaadin.clients[client].getElementsByPath(..)` (or `…StartingAt(..)`) for every client on the page ([L111–L160](https://github.com/vaadin/testbench/blob/9d364bf2e3a4acc7112d166f514152b65c37e29d/vaadin-testbench-core/src/main/java/com/vaadin/testbench/TestBenchDriverProxy.java#L111-L160)).
  - The value is interpolated into the path without escaping, so a caption containing `"` breaks the query (same lines).
- **F14. The predicate compares raw connector state, exactly.** `VaadinFinderLocatorStrategy` keeps a candidate only if `p.getValue().equals(propData)`, where `propData` is the connector state's property ([`VaadinFinderLocatorStrategy.java` L515–L530 at 8.32.3](https://github.com/vaadin/framework/blob/8.32.3/client/src/main/java/com/vaadin/client/componentlocator/VaadinFinderLocatorStrategy.java#L515-L530)). The element classes also read the DOM:
  - `AbstractComponentElement.getCaption()` follows the widget's `aria-labelledby` to the caption element ([L35–L50](https://github.com/vaadin/framework/blob/8.32.3/testbench-api/src/main/java/com/vaadin/testbench/elements/AbstractComponentElement.java#L35-L50));
  - `ButtonElement.getCaption()` reads the button's caption span.
- **F15. `id` is the DOM id.** `AbstractComponentConnector` sets the widget element's `id` from the state `id` ([L420–L421 at 8.32.3](https://github.com/vaadin/framework/blob/8.32.3/client/src/main/java/com/vaadin/client/ui/AbstractComponentConnector.java#L420-L421)). Vaadin 8 has no `setTestId` and nothing writes `data-testid`.
- **F16. Notifications and windows.**
  - `Notification` is an `AbstractExtension` in Vaadin 8 ([`Notification.java` L71](https://github.com/vaadin/framework/blob/8.32.3/server/src/main/java/com/vaadin/ui/Notification.java#L71)), not a component. The locator special-cases `//com.vaadin.ui.Notification` paths and returns the `VNotification` widgets (`LocatorUtil.isNotificationElement`; `VaadinFinderLocatorStrategy.java` L285–L290).
  - `NotificationElement` reads the caption from the popup's `h1` and the description from its `p` ([L53–L70](https://github.com/vaadin/framework/blob/8.32.3/testbench-api/src/main/java/com/vaadin/testbench/elements/NotificationElement.java#L53-L70)).
  - `WindowElement` is `@ServerClass("com.vaadin.ui.Window")` with `getCaption()`, `close()` and `maximize()`.
  - `AbstractTextFieldElement.setValue(..)` clears the field on the client, focuses it, types, then sends TAB ([L41–L49](https://github.com/vaadin/framework/blob/8.32.3/testbench-api/src/main/java/com/vaadin/testbench/elements/AbstractTextFieldElement.java#L41-L49)). The blur sends the value without waiting for the lazy timer.

Mapping onto [spec 4's filters](../spec/04-locating.md#filters) [opinion]:

| Unified filter | Vaadin 8 through TestBench 5.4 | Notes |
|---|---|---|
| `withLabel` (fields) | `caption(..)`, or the `aria-labelledby` caption in the DOM | `caption(..)` is exact and raw (HTML if `setCaptionAsHtml`). Filter in the page instead to get whitespace normalisation and `…Containing`. |
| `withText` (button, link) | the button caption | Same as above. |
| `withText` (notification) | `NotificationElement.getCaption()` / `getDescription()` | Caption and description are separate texts in Vaadin 8. |
| `withHeaderTitle` (dialog) | `WindowElement.getCaption()` | |
| `withId` | `id(..)` or `By.id` | `Component.setId` |
| `withTestId` | none | Unsupported: `UnsupportedOperationException` ends the wait at once ([ADR 0019](../adr/0019-only-what-a-testing-tool-cannot-do-ends-a-wait-early.md)). A test that relies on it is a finding. |
| `withAccessibleName` | the shared `BrowserQueries` script (#822 F7) | Works on the legacy DOM as is. |

### Waiting

- **F17. What `waitForVaadin` does.** [`TestBenchCommandExecutor.waitForVaadin()` L91–L132](https://github.com/vaadin/testbench/blob/9d364bf2e3a4acc7112d166f514152b65c37e29d/vaadin-testbench-core/src/main/java/com/vaadin/testbench/commands/TestBenchCommandExecutor.java#L91-L132) returns "not finished" while any of these holds:
  - `document.readyState` isn't `complete`;
  - `window.vaadin` exists without `clients`;
  - any client's `isActive()` is true.

  It returns "finished" when there is no `window.vaadin` at all. It loops on `executeScript` with no pause, for at most 20 000 ms, and then returns without an error.
- **F18. When it runs.**
  - `DriverInvocationHandler` calls it before every driver method except `close`, `get`, `manage`, `navigate`, `quit`, `switchTo` and the wait methods themselves ([L63–L81](https://github.com/vaadin/testbench/blob/9d364bf2e3a4acc7112d166f514152b65c37e29d/vaadin-testbench-core/src/main/java/com/vaadin/testbench/DriverInvocationHandler.java#L63-L81)). That includes `findElement(s)` and `executeScript`.
  - `TestBenchElement` calls it before `click`, `sendKeys`, `clear` and its getters.
  - It can be switched off (`disableWaitForVaadin()`).
- **F19. What `isActive()` means on Vaadin 8.**
  - `ApplicationConnection.isActive()` is `!initialUidlHandled || isWorkPending() || messageSender.hasActiveRequest() || isExecutingDeferredCommands()` ([L477–L481 at 8.32.3](https://github.com/vaadin/framework/blob/8.32.3/client/src/main/java/com/vaadin/client/ApplicationConnection.java#L477-L481)).
  - `isWorkPending()` asks every connector and widget that is a `DeferredWorker`. These are `AbstractTextFieldConnector` (a scheduled lazy value change, [L161–L163](https://github.com/vaadin/framework/blob/8.32.3/client/src/main/java/com/vaadin/client/ui/textfield/AbstractTextFieldConnector.java#L161-L163)), `VComboBox`, `VPopupView`, `GridConnector`, `Grid` and `Escalator`.
  - Text fields default to `ValueChangeMode.LAZY` with a 400 ms timeout ([`AbstractTextFieldState.java` L50–L53](https://github.com/vaadin/framework/blob/8.32.3/shared/src/main/java/com/vaadin/shared/ui/textfield/AbstractTextFieldState.java#L50-L53)).
- **F20. Page loads are covered.** `vaadinBootstrap.js` registers `window.vaadin.clients[id] = { isActive: () => true, initializing: true }` before it fetches the UI ([L113–L117 at 8.32.3](https://github.com/vaadin/framework/blob/8.32.3/server/src/main/resources/VAADIN/vaadinBootstrap.js#L113-L117)). The real client replaces it once started ([`ApplicationConnection.java` L530](https://github.com/vaadin/framework/blob/8.32.3/client/src/main/java/com/vaadin/client/ApplicationConnection.java#L530)).

Against spec 05 and ADRs 0014/0019 [opinion]:

- **Before the action:** a round trip already under way is covered, because every command waits. The cap is 20 s, not 5 s.
- **After the action:** the action's own round trip is waited for only by the *next* command. That is enough for a following read or action, since the reads go through the proxy too. It isn't enough for a report or Escape Hatch read that bypasses the proxy.
- **Not covered:**
  - a Navigator view change (`#!view` in the URL);
  - server push from a background thread (not a request the client made);
  - CSS animations of windows and notifications;
  - an app that stays busy: the wait then ends silently after 20 s instead of failing or going on after 5 s.
- **The adapter should:** call `waitForVaadin()` explicitly after each action, add its own short settle for the URL, and keep the element-state wait the Selenium adapter adds today (spec 05 L27).

### Classpath

- **F21. TestBench 5.4 and 25 collide.**
  - 35 top-level class files have the same path in `vaadin-testbench-shared-25.3.2.jar` and `vaadin-testbench-core-5.4.1.jar`. Among them: `com/vaadin/testbench/TestBench`, `TestBenchElement`, `TestBenchDriverProxy`, `ElementQuery`, `DriverInvocationHandler`, `HasDriver`, `commands/TestBenchCommandExecutor`, `parallel/*`, `screenshot/*`.
  - Seven more collide with `vaadin-testbench-core-25.3.2.jar` (`TestBenchTestCase`, `RetryRule`, `ScreenshotOnFailureRule`, `parallel/Parallel*`).
  - Selenium can be on only one version too (4.13.0 against 4.52.0).

  Only one of the two TestBench versions can be on a test classpath.
- **F22. `unified-test-api` and TestBench 5.4.**
  - `unified-test-api`'s compile dependencies are `classgraph`, plus JUnit Jupiter API, Spring test/context and Logback as optional. `vaadin-core` is `provided` (`unified-test-api/pom.xml` L14–L53). None of them is TestBench or Selenium.
  - `@UnifiedComponent` is `@Retention(RUNTIME)` with `Class<? extends Component> value()` (`UnifiedComponent.java` L11–L14), and 66 main classes of the API import `com.vaadin.flow`. So reading a Wrapper's annotation loads Flow's component class, and a Vaadin 8 run needs `vaadin-core` 25 (Flow, not Vaadin 8) on the test classpath.
  - `vaadin-core` 25.3.5 has no TestBench artifact (its POM).
  - `vaadin-server` 8 isn't needed in the test JVM (F3, F10). The `com.vaadin.ui` and `com.vaadin.flow` packages don't overlap anyway.

## Recommendation

**[opinion]**

1. **Run the Vaadin 8 side in its own Maven module or profile:**
   - `com.vaadin:vaadin-testbench:5.4.1` with `junit:junit` excluded;
   - the `vaadin-addons` repository;
   - `vaadin-core` 25 only as the Wrappers' class source;
   - no `unified-test-selenium` and no `vaadin-testbench-core` 25 on that classpath.
   
   Move to a 5.4.2 when it ships, for the Java 21 bumps (F5).
2. **Keep the test app on free Vaadin 8.14.** Only the test side needs the 8.29 element classes (F6, F7). Confirm in the spike's first hour.
3. **Use TestBench 5.4 for what it does well:**
   - the driver proxy's wait (F17–F20);
   - the element classes' widget actions: combo box pop-up, Grid cells, window close, text field set and blur.
   
   Don't use `caption(..)` for Unified filters. Find candidates with `$(XElement.class).all()` and filter them in the page with the shared `BrowserQueries` script, so `withLabel`, `withText` and the `…Containing` variants match as they do on Flow.
4. **Add an adapter-side settle:** an explicit `waitForVaadin()` after every action, a URL-stable check for Navigator, and a 5 s cap of its own (ADR 0014). Treat `waitForVaadin`'s silent 20 s give-up as "busy" in the failure's `Cause` line.
5. **`withTestId` throws `UnsupportedOperationException` on Vaadin 8.** Count every parity test that needs it as an *API leak* finding in the spike.
6. **Licence:** a `proKey` file or `VAADIN_PRO_KEY` on developer machines and CI. Check in the spike whether an offline/server key is accepted for a test run.

## Not verified

- Nothing was run. In particular:
  - TestBench 5.4.1 on Java 21: Javassist 3.30.2 proxies of `TestBenchDriverProxy`, EasyMock 3.1 on the classpath;
  - Selenium 4.13's Selenium Manager finding a ChromeDriver for today's Chrome when run locally (TestBench's CI uses a `standalone-chrome:latest` hub);
  - the element classes from `vaadin-testbench-api` 8.29 against a Vaadin 8.14 app.
- The 8.15+ client source isn't public as built (F7). The `isActive()` and locator behaviour is read from the public 8.14.3/8.32.3 tags.
- Whether license-checker accepts an offline/server key for a TestBench run (`BuildType` `null`), and whether a TestBench 25 key unlocks TestBench 5.4. The commercial terms for using `vaadin-testbench-api` 8.29+ against an 8.14 app.
- Whether Flow 25's transitive libraries (in the Vaadin 8 run's test classpath) conflict with Selenium 4.13's (Guava, OpenTelemetry, Netty, SLF4J).
- `WindowElement`, `ComboBoxElement` and `GridElement` behaviour on Vaadin 8.14 vs 8.29 DOM; Valo vs other themes.
- Whether `JavascriptExecutor` reads done by a Unified report outside the TestBench proxy see a settled page.
