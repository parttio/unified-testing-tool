# A Vaadin 8 application for the Parity Check spike

Research for [#926](https://github.com/parttio/unified-testing-tool/issues/926), part of the map [#924](https://github.com/parttio/unified-testing-tool/issues/924) (reduced Vaadin 8 Testing Tool). It feeds the spike [#927](https://github.com/parttio/unified-testing-tool/issues/927), which needs a small Vaadin 8 copy of a form view and a grid view of `unified-test-demo`.

**Question.** What Vaadin 8 application setup can the spike run on, beside this Java 21 / Vaadin 25 Maven build, with the least friction? Which Vaadin 8 release, which Java, how it starts as a Base URL, and where it lives.

Researched 2026-12-04 against `parttio/unified-testing-tool@0ee7bc5` (`main`), the `vaadin/framework` `8.14` and `master` branches on `raw.githubusercontent.com`, Maven Central and `maven.vaadin.com/vaadin-addons` as of that day, the `vaadin.com/vaadin-8` page, and the Jetty plugins' own descriptors (`META-INF/maven/plugin.xml` in the plugin jars). jetty.org was not reachable from this session.

Labels: a **fact** has a source (a file, a URL, or a run below). **[opinion]** marks this note's reasoning. **Run** marks something checked by building and starting a throwaway app (see [The check that was run](#the-check-that-was-run)).

## Answer in short

1. **Use Vaadin 8.14.5, the latest free (Apache 2.0) release, on Maven Central.** Every 8.15+ release is the commercial extended maintenance line: it carries `license-checker`, and without a key it refuses to start in development mode and logs a `SEVERE` error in production mode (F3–F5).
2. **It compiles with `--release 8` on the local JDK 21 and runs on Java 21** (run), although Vaadin documents only Java 8 and 11 for 8.14 (F6). With the precompiled `com.vaadin.DefaultWidgetSet` (`vaadin-client-compiled`) there is no GWT compile and no `vaadin-maven-plugin` at all (F7, run). Form, Binder, Grid, Button and Notification all render in Chrome from the default widget set (run).
3. **Start it with Jetty from Maven:** `jetty:start` in `pre-integration-test` and `jetty:stop` in `post-integration-test`, the port from a property. Both `org.eclipse.jetty:jetty-maven-plugin:9.4.58.v20250814` and `org.eclipse.jetty.ee8:jetty-ee8-maven-plugin:12.1.15` work, no Docker (F8–F10, run). No Spring Boot 2: the Vaadin 8 starter was built against Spring Boot 1.4 and would fight the reactor's Spring Boot 4 BOM (F12).
4. **It can join the reactor without tripping the enforcer or the BOMs:** the root has no dependency-convergence rule, and importing the root's `vaadin-bom` 25.3.5 and `spring-boot-dependencies` 4.1.1 changes none of the Vaadin 8 app's resolved dependencies (F13–F14, run). It must override `maven.compiler.release` and skip deploy, and the Release workflow's `-pl '!unified-test-demo'` would need it added (F15). **[opinion]** For the spike, keep it as a standalone pom (no parent, not in `<modules>`), then decide.
5. **TestBench 5.4 is test side only** and doesn't constrain the app's version: 5.4.1 (on `maven.vaadin.com/vaadin-addons`) is built against Vaadin 8.29.0's `vaadin-testbench-api`, which sits on the test classpath; the app can be 8.14.5. Whether its element classes all work against an 8.14.5 client was not verified (F11).

## Findings

### Which Vaadin 8 release

- **F1. 8.14.3 is the last release Vaadin's site calls free.** "8.14.3 is the last free version (Apache 2.0)"; free support ended February 21, 2022; "Extended Maintenance is part of Vaadin Enterprise Edition" and runs "until 2032"; the newest release is "8.32.3 from October 2026, available with Enterprise Edition" ([vaadin.com/vaadin-8](https://vaadin.com/vaadin-8)).
- **F2. But 8.14.4 and 8.14.5 exist on Maven Central under Apache 2.0**, published 2024-11-08 and 2026-03-03 (`com/vaadin/vaadin-server/8.14.{4,5}/*.pom`, `Last-Modified` headers; `vaadin-root` 8.14.5 names "Apache License Version 2.0"). Neither depends on `license-checker`. The `8.14` branch's release notes list security dependency updates and "a development-time warning message to the logs to notify users that this is an unmaintained release" ([`8.14` `all/src/main/templates/release-notes.html`](https://raw.githubusercontent.com/vaadin/framework/8.14/all/src/main/templates/release-notes.html)), and 8.14.5 prints that warning at startup (run). The tag `8.14.4` is in the public repository; `8.14.5` is not (raw `pom.xml` at that tag: 404). **There is no `vaadin-bom` 8.14.5** (404; the BOM stops at 8.14.4), so the app names its versions directly. All the other 8.14.5 artifacts are there: `vaadin-server`, `-shared`, `-themes`, `-push`, `-client`, `-client-compiled`, `-client-compiler`, `-maven-plugin`, `-testbench-api`, `-compatibility-server`.
- **F3. 8.15.0 and later depend on `com.vaadin:license-checker`** (`vaadin-server` 8.15.0 and 8.32.3 poms; 8.14.x poms don't). 8.15.0 (2022-03-18) still names Apache 2.0 in its root pom; 8.32.3 (2026-10-30) names the "Vaadin Commercial License". All of them are on Maven Central, so no extra repository is needed, only a key.
- **F4. What 8.32.3 checks.** `VaadinServletService.verifyLicense(productionMode)`: in production mode it calls `LicenseChecker.checkLicense("vaadin-framework", version, BuildType.RUNTIME, null)` and, on a `LicenseException`, only logs `SEVERE` "No valid license found for this Vaadin version, which requires an extended maintenance subscription…"; in development mode it calls `checkLicense(..., BuildType.DEVELOPMENT)` and lets the exception through (`vaadin-server-8.32.3.jar`, `com/vaadin/server/VaadinServletService.java` L58–L82).
- **F5. Run, 8.32.3 without a key, on this machine:** with `productionMode = true` the app started and served its bootstrap page, after the `SEVERE` log and a `MissingLicenseKeyException` stack trace; with `productionMode = false` servlet start failed with `LicenseException: Unable to validate the license…` ("For CI/CD build servers, you need to download a server license key"), and the probe got no page.

### Java and the widget set

- **F6. Vaadin documents Java 8 and 11 and Servlet 3.0+.** "The server-side Vaadin Framework 8 is compatible with Java 8 and 11"; client-side Java for GWT "only supports language features up to Java 9"; "requires Java Servlet API 3.0 but also supports later versions"; supported servers include "Jetty 8-9" and "Apache Tomcat 7-9" (`8.14` release notes, L342–L370; the same text on `master`, L338–L366). The framework builds with `maven.compiler.source/target` 1.8, GWT 2.8.2, and tests on Jetty `9.4.56.v20240826` (`8.14` `pom.xml` L20–L53). For the paid line, "Extended Maintenance releases add fixes for newer Java versions, including Java 21" ([vaadin.com/vaadin-8](https://vaadin.com/vaadin-8)). So 8.14.x on Java 21 is outside what Vaadin documents.
- **F7. The default widget set needs no GWT compile.** The release notes list `vaadin-client-compiled` as the "Precompiled widget set … for server-side development" and say to recompile "unless using the precompiled widget set" (`8.14` release notes, Package Contents and L280). Run: an app with `vaadin-server`, `vaadin-client-compiled` and `vaadin-themes` 8.14.5 and no `vaadin-maven-plugin` served `widgetset: "com.vaadin.DefaultWidgetSet"`, `widgetsetReady: true`, the `nocache.js` and `VAADIN/themes/valo/styles.css` (all HTTP 200). A custom widget set or an add-on with client code would bring the GWT compile back.
- **Run: `--release 8` on JDK 21.** `maven.compiler.release=8` with OpenJDK 21.0.13 compiled the app (javac warns that source/target 8 is obsolete). The app then ran on that same Java 21 inside Jetty, and headless Chrome rendered the form (`v-formlayout`, two `v-caption`s with `aria-labelledby`), the Save `v-button` and a `v-grid` with its rows.

### Starting it as a Base URL

- **F8. `jetty:start` is the goal meant for a build.** Jetty 9.4: "similar to the jetty:run goal, EXCEPT that it is designed to be bound to an execution inside your pom"; `stop` "stops a running instance of jetty. The stopPort and stopKey parameters can be used to configure which jetty to stop"; `run-forked` deploys into a forked JVM (`jetty-maven-plugin-9.4.58.v20250814.jar`, `plugin.xml`). Jetty 12's EE8 plugin has the same `start`/`stop`, plus `start-war` for a prebuilt war and `deployMode` "EMBED, FORK, EXTERNAL" (`jetty-ee8-maven-plugin-12.1.15.jar`, `plugin.xml`). `start` runs Jetty in the Maven JVM by default, so the app runs on the Java that runs Maven (Java 21 here). Latest versions on Central: `jetty-maven-plugin` 9.4.58.v20250814; `jetty-ee8-maven-plugin` 12.1.15.
- **F9. Run, the build lifecycle.** A `war` module with `jetty:start` bound to `pre-integration-test`, an Ant `get` of `http://localhost:${v8.port}/` in `integration-test`, and `jetty:stop` in `post-integration-test` passed `mvn verify -Dv8.port=18093` with Jetty 9.4.58: started on 18093, served `vaadinVersion: 8.14.5`, stopped. The same with `jetty-ee8-maven-plugin` 12.1.15 on port 18095 passed too, and `jetty:run` on Jetty 12 rendered the form and grid in Chrome. The port comes from `<httpConnector><port>${v8.port}</port></httpConnector>`, so any fixed or reserved port works. No Docker anywhere.
- **F10. Jetty and Servlet versions.** Vaadin 8 is `javax.servlet` (F6). Jetty 9.4 is javax; Jetty 12 serves javax webapps through its EE8 environment, which is what `org.eclipse.jetty.ee8` is. Jetty 11 (jakarta) can't host it. **[opinion]** Jetty 9.4 matches Vaadin's own test server; Jetty 12 EE8 is the one still in active development. Either is fine for a spike; the support status of 9.4 was not checked at the source (jetty.org unreachable).
- **F11. TestBench 5.4 is the test side and pins nothing in the app.** `com.vaadin:vaadin-testbench` 5.0.0 to 5.4.1 are on `maven.vaadin.com/vaadin-addons` (metadata last updated 2025-11-11), not on Maven Central (Central's `vaadin-testbench` starts at 10.0.0). 5.4.1's parent sets `vaadin.version` 8.29.0 and `vaadin.testbench.api.version` `${vaadin.version}`; `vaadin-testbench` depends on `vaadin-testbench-core` and `com.vaadin:vaadin-testbench-api` (the Vaadin 8 element classes, "Vaadin Commercial License" at 8.29.0). `vaadin-testbench-core` 5.4.1 is compiled for 1.8, depends on `license-checker` 1.13.5 and `selenium-java`, under the commercial licence (poms at `maven.vaadin.com/vaadin-addons/com/vaadin/…/5.4.1`). So the TestBench run needs the `vaadin-addons` repository and a TestBench key on the test side; the app can stay on 8.14.5.
- **F12. Spring Boot is the heavier path.** The last Vaadin 8 starter, `com.vaadin:vaadin-spring-boot-starter` 3.2.1 (2019-07-29), is built against `spring.boot.version` 1.4.7.RELEASE, Spring 4.3.9 and Vaadin 8.8.0 (`vaadin-spring-parent-3.2.1.pom`). Running it on Spring Boot 2 is not something these poms promise.

### Where it lives

- **F13. The root pom enforces no dependency convergence.** Its only enforcer execution is `no-junit-imports` (`RestrictImports` for `com.vaadin.testing.unified.**`), in `pluginManagement`, so it runs only in modules that list the plugin (`pom.xml` L118–L160). No module needs `dependencyConvergence`. The root sets `maven.compiler.release` 21 and imports `unified-test-bom`, `vaadin-bom` 25.3.5 and `spring-boot-dependencies` 4.1.1 into `dependencyManagement` (`pom.xml` L52–L96).
- **F14. Run: the root's BOMs don't touch a Vaadin 8 app.** The same app with `vaadin-bom` 25.3.5 and `spring-boot-dependencies` 4.1.1 imported resolved exactly the same dependencies (`vaadin-*` 8.14.5, `vaadin-sass-compiler` 0.9.13, `jsoup` 1.14.3, `javassist` 3.30.2-GA, `gwt-elemental` 2.8.2.vaadin2, `gentyref`, `flute`, `sac`, `javax.servlet-api` 3.1.0 provided), built and passed the `jetty:start` lifecycle. A Spring Boot 2 app would not get off so lightly: `spring-boot-dependencies` 4.1.1 manages every `org.springframework.boot` and `org.springframework` artifact. **[opinion]**
- **F15. What a reactor module would have to do.** Override `maven.compiler.release` to 8 (or 11); set `maven.deploy.skip` and friends as `unified-test-demo` does (`unified-test-demo/pom.xml` L19–L24); and be excluded in the Release workflow, which deploys `-pl '!unified-test-demo'` (`.github/workflows/release.yml` L31). CI's `mvn install` jobs (`tests.yml`) would build it on every run.
- **F16. How a test reaches it.** The Base URL ranking is `@BaseUrl`, then the test's Spring web server port, then `vaadin.testing.base-url`, then `http://localhost:8080` ([ADR 0021](../adr/0021-the-base-url-is-chosen-per-test-class-by-base-url.md); `BaseUrl.java`). The getting-started guide already names "Failsafe and `jetty:start`" for an application without Spring Boot (`docs/guide/getting-started.md` L137).

## Options for the app

| Option | Release / licence | Starts with | In this repo | Friction |
|---|---|---|---|---|
| A. `war` + Jetty plugin, Vaadin 8.14.5 | free, Apache 2.0, Central | `jetty:start`/`stop` or `jetty:run` | standalone pom or reactor module | lowest (run) |
| B. as A, on 8.15+ / 8.32.3 | commercial; key needed (dev mode fails without one, prod mode logs `SEVERE`) | same | same | a key in CI, or production mode |
| C. Spring Boot 2 + `vaadin-spring-boot-starter` 3.2.1 | as A or B | `spring-boot:start` | outside the reactor (Spring Boot 4 BOM) | a dead starter on Boot 1.4, more deps |
| D. `war` in a container (Tomcat 9 / Jetty 9 image) | as A or B | Docker | outside Maven | Docker in CI, not needed |

## Recommendation [opinion]

Option A. For the spike, a standalone Maven project, for example `unified-test-demo-v8/pom.xml` with no parent and not listed in the root `<modules>`, so it can't affect the reactor, the enforcer or the release:

- `packaging` `war`, `maven.compiler.release` 8, `failOnMissingWebXml` false;
- `com.vaadin:vaadin-server`, `vaadin-client-compiled`, `vaadin-themes` at 8.14.5 (no BOM exists for 8.14.5), `javax.servlet:javax.servlet-api` 3.1.0 `provided`; no `vaadin-maven-plugin`, no custom widget set, no add-ons;
- one `UI` with a `@WebServlet` + `@VaadinServletConfiguration` (`DefaultWidgetSet`, theme `valo`), and a `Navigator` with two views, a form (`FormLayout`, `TextField`s, `Binder`, a Save `Button`, a `Notification`) and a grid (`Grid<T>`), copying the captions and texts of the chosen `unified-test-demo` views word for word, because the tests find things by those words;
- Jetty: `jetty-maven-plugin` 9.4.58.v20250814 (or `jetty-ee8-maven-plugin` 12.1.15), port from a property, `stopPort`/`stopKey` set; `jetty:start` in `pre-integration-test`, `jetty:stop` in `post-integration-test` when the parity run is wired in, `jetty:run` by hand meanwhile;
- the tests reach it through `vaadin.testing.base-url` for the Vaadin 8 run, not a fixed `@BaseUrl` on the test class, so the same class can point at the Vaadin 25 app in the other run.

Pick a reactor module only once the parity run is a CI job; then add `maven.deploy.skip`, the Release `-pl` exclusion and the `release` override. Don't use 8.15+ for the spike: it adds a licence key to every CI run for nothing the spike measures. Run it on Java 21 like everything else; if a Java-21-only failure shows up, Jetty 12's `deployMode` FORK or a Java 11 toolchain is the fallback.

## The check that was run

In a scratch directory outside the repo, on OpenJDK 21.0.13 and Maven 3.9.11: a one-class Vaadin 8 app (`FormLayout` with two `TextField`s bound by `Binder`, one `asRequired`; a Save `Button` that shows a `Notification`; a `Grid<Person>` with two rows), `--release 8`, `war` packaging.

1. 8.14.5, Jetty 9.4.58: `mvn package`, `jetty:run`, HTTP 200 on the page, the bootstrap script, the default widget set and the Valo theme; headless Chrome rendered the form, the button and the grid rows.
2. The same with the root's two BOMs imported: identical dependency list; `mvn verify` with `jetty:start`/an HTTP probe/`jetty:stop` on a port from `-Dv8.port` passed.
3. The same on `jetty-ee8-maven-plugin` 12.1.15: `mvn verify` passed; `jetty:run` rendered in Chrome.
4. 8.32.3 without a key: production mode started with a `SEVERE` licence error; development mode failed to start.

## Not verified

- TestBench 5.4.1 (built on 8.29.0's element API) against an 8.14.5 client: no TestBench test was run, and its licence check in CI was not tried.
- A user interaction through the browser (typing, clicking Save, the server round trip); the check stopped at rendering.
- Vaadin 8.14.5 on Java 21 beyond this small app (Vaadin documents 8 and 11 only); 8.15.0's own licence behaviour (only 8.32.3 was read and run); whether an 8.15+ trial or a TestBench key also unlocks the framework.
- Jetty 9.4's support status and the jetty.org plugin docs (host unreachable from this session; the plugin descriptors were read instead).
- `build-helper-maven-plugin:reserve-network-port` for a free port in CI; Spring Boot 2 with the 3.2.1 starter; a container setup.
