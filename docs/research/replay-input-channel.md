# Where a person types commands into a held Replay

Research for [#735](https://github.com/parttio/unified-testing-tool/issues/735), from the map [Replay](https://github.com/parttio/unified-testing-tool/issues/734). Terms are the ones in `GLOSSARY.md` and in the roadmap note's [Since 2026-11-17](agentic-testing-environment-roadmap.md#since-2026-11-17), which already holds the prior-art facts D1–D6 (Playwright `PWDEBUG`, the healer, `cypress tap`, Pest `--debug`, `-Dmaven.surefire.debug`). This note does not repeat them.

**Question.** A Replay stops a test just before its failing User Step and waits for `step`, `describe`, `find <lookup>` and `resume`. Where can a person type them, given that Surefire, Failsafe, Gradle and the IDEs run the test in a JVM whose standard input is not the terminal?

Researched 2026-11-29 against `parttio/unified-testing-tool@44dc8b3`, `apache/maven-surefire` tag `surefire-3.5.4` (`88513d8`, the version this repo's `pom.xml` pins), `gradle/gradle@383f370` (`master`) and the documentation pages linked below on that day.

Labels: a **fact** has a source. **[opinion]** and the *Inferences* sections are this note's reasoning.

## Answer in short

1. **Standard input is not a channel a Replay can count on.** Under Surefire and Failsafe the forked JVM's `System.in` *is* the plugin's command pipe. Under Gradle the test worker's `System.in` carries Gradle's own bootstrap data, and the `Test` task has no `standardInput` setting. VS Code's test runner has no setting for it either, and IntelliJ runs Gradle projects' tests through Gradle by default. Stdin reaches the terminal only when the test runs in a JVM the terminal started: `forkCount=0`, the JUnit Console Launcher, or an IDE's own JUnit runner.
2. **What works under every runner is a channel the held JVM opens itself**: a loopback port (or a Unix domain socket) that a page or a small CLI connects to. Surefire's own TCP fork channel does exactly this (loopback, ephemeral port, a session id checked on connect), and `cypress tap` attaches to a running session the same way from a second terminal. Playwright's Inspector shows the other half: a window outside the test JVM, which is why `page.pause()` works under `mvn test`.
3. **[opinion] Recommendation:** the held JVM serves one loopback HTTP endpoint with a random port and a token, and writes where it is to a file in the Replay's `replay/` folder. Two front ends use it: a **console page** that the Replay opens as a second tab or window of the visible Playwright browser, for a person; and a **small CLI** for an agent or a person who prefers the terminal. Stdin is an extra, used only when `System.console()` says a terminal is attached. The JVM debugger stays the Browserless extra the map already decided, not the command channel.

## 1. What each Test Runner does with the test JVM's standard input

### Facts

| # | Fact | Source |
|---|---|---|
| R1 | Surefire's `forkCount` defaults to `1`: tests run in a forked JVM. `0` runs them "within the main process". | [Surefire `test` goal, `forkCount`](https://maven.apache.org/surefire/maven-surefire-plugin/test-mojo.html#forkCount) |
| R2 | With the default `pipe://` fork channel, the forked JVM reads the plugin's commands from `System.in` and writes its events to `System.out`: `new CommandChannelDecoder(newBufferedChannel(System.in), …)` and `newBufferedChannel(System.out)`. On the Maven side a `StreamFeeder` writes the commands into the fork's stdin. | `surefire-booter/…/booter/spi/LegacyMasterProcessChannelProcessorFactory.java` L56–64, `maven-surefire-common/…/extensions/LegacyForkChannel.java` L64–67 @ `surefire-3.5.4` |
| R3 | `forkNode` switches the channel from process pipes to TCP/IP (`SurefireForkNodeFactory`). That channel binds `InetAddress.getLoopbackAddress()` on port `0` and checks a `sessionId` the client sends first. Its `bindCommandReader` ignores the fork's stdin, so the fork's stdin is still a pipe from Maven, not the terminal. | [Process communication](https://maven.apache.org/surefire/maven-surefire-plugin/examples/process-communication.html); `maven-surefire-common/…/extensions/SurefireForkChannel.java` L99–100, L136–141, L190–202 @ `surefire-3.5.4` |
| R4 | Surefire's FAQ: the plugins "may kill forked Surefire JVM when the standard-input stream is closed", and a native library printing to STDOUT "corrupted the channel used by the plugin in order to transmit events"; with `System.setOut` "the Maven will never see the tests finished and build may hang". | [Surefire FAQ](https://maven.apache.org/surefire/maven-surefire-plugin/faq.html) ("The files cannot be deleted…", "Corrupted channel by directly writing to native stream in forked JVM") |
| R5 | `forkedProcessTimeoutInSeconds` (`surefire.timeout`) kills the fork after that many seconds; `0` waits forever. | [Surefire `test` goal](https://maven.apache.org/surefire/maven-surefire-plugin/test-mojo.html#forkedProcessTimeoutInSeconds) |
| R6 | Failsafe is built from the same repository and shares the fork code (`maven-surefire-common`). | `apache/maven-surefire` @ `surefire-3.5.4`, module `maven-failsafe-plugin` |
| R7 | Gradle's test worker reads "worker configuration and a serialized worker action from stdin" (`new EncodedStream.EncodedInput(System.in)`). | `platforms/core-execution/worker-main/…/GradleWorkerMain.java` L29–35 @ `gradle/gradle@383f370` |
| R8 | Gradle's `Test` task documents `debug` ("started in a suspended state, listening on port 5005"), `debugOptions`, `forkEvery` and `maxParallelForks`; it has no `standardInput`. Exec-style tasks have `standardInput`, which "Defaults to an empty stream". | [Gradle DSL `Test`](https://docs.gradle.org/current/dsl/org.gradle.api.tasks.testing.Test.html); [`BaseExecSpec`](https://docs.gradle.org/current/javadoc/org/gradle/process/BaseExecSpec.html) |
| R9 | IntelliJ IDEA's Gradle setting *Run tests using* offers Gradle or IntelliJ IDEA, default Gradle. Its JUnit run configuration has a *Fork mode* (none, method, class). | [IntelliJ Gradle settings](https://www.jetbrains.com/help/idea/gradle-settings.html); [JUnit run configuration](https://www.jetbrains.com/help/idea/run-debug-configuration-junit.html) |
| R10 | VS Code's Java test configuration (`java.test.config`) has `args`, `classPaths`, `env`, `envFile`, `modulePaths`, `name`, `preLaunchTask`, `sourcePaths`, `vmArgs`, `workingDirectory`, `testKind`, `filters`: nothing for standard input or a terminal. | [code.visualstudio.com/docs/java/java-testing](https://code.visualstudio.com/docs/java/java-testing) |
| R11 | The JUnit Platform ships a Console Launcher "to launch the platform from the command line". | [JUnit User Guide, Console Launcher](https://docs.junit.org/current/user-guide/#running-tests-console-launcher) |
| R12 | `mvn -Dmaven.surefire.debug test` makes forked tests "pause and await a remote debugger on port 5005"; with `forkCount=0` one debugs Maven itself with `mvnDebug`. | [Surefire, Debugging Tests](https://maven.apache.org/surefire/maven-surefire-plugin/examples/debugging.html) |

### Inferences

- Reading `System.in` in a Surefire or Failsafe fork would read the plugin's own command stream (R2). At best it blocks forever; at worst it steals bytes of the protocol. A Replay must never read stdin there.
- Under Gradle the worker's stdin is the bootstrap stream (R7), and nothing in the `Test` task connects it to the terminal (R8).
- Stdin is the terminal only where the terminal's own JVM runs the test: Surefire with `forkCount=0` (R1, R12), the Console Launcher (R11), and an IDE's built-in JUnit runner whose console forwards typed input. IntelliJ uses Gradle by default for Gradle projects (R9), and running a Maven goal from the IDE is R2 again.
- Printing a prompt is also unreliable: Surefire forwards the fork's stdout as encoded events (R2, R4), and Gradle shows test output only when its test logging asks for it.
- A held fork can be killed by `surefire.timeout` (R5). How timeouts are switched off is an open item of the map.

## 2. What other tools do

| # | Tool | Where the person types | Source |
|---|---|---|---|
| P1 | Playwright, `PWDEBUG=1` and `page.pause()` (Java) | The Inspector, "a GUI tool", outside the test JVM; documented with `mvn test`, so it works under a Surefire fork. | [playwright.dev/java/docs/debug](https://playwright.dev/java/docs/debug) |
| P2 | Playwright, `PWDEBUG=console` | The browser's own DevTools console, where a `playwright` object offers `$`, `$$`, `inspect`, `locator`, `selector`. | same page |
| P3 | `cypress tap` (beta) | A second terminal. It "drives a Cypress session started with `cypress open`", finds it by project directory or `--session <pid>`, and "The CLI and the Cypress session must run on the same machine, container, or sandbox". Commands include `status`, `run`, `command`, `pin`, `dom`, `aria`, `inspect`, each with `--json`. The page does not name the transport. | [docs.cypress.io/app/tooling/cypress-tap](https://docs.cypress.io/app/tooling/cypress-tap) |
| P4 | Pest `--debug`, `->debug()`, `->tinker()` | The terminal. PHP runs the test in the process the terminal started, so there is no fork in between; `->tinker()` opens "a Tinker session in the context of the current page". | [pestphp.com/docs/browser-testing](https://pestphp.com/docs/browser-testing) |
| P5 | JDWP (Surefire, Gradle, IDEs) | The IDE's debugger: a breakpoint, then evaluate an expression on the suspended thread. Works under every runner (R8, R12). | as cited |

## 3. Building blocks a channel would use

| # | Fact | Source |
|---|---|---|
| B1 | The JDK ships a simple HTTP server, `com.sun.net.httpserver.HttpServer`, in module `jdk.httpserver`. | [Javadoc 21](https://docs.oracle.com/en/java/javase/21/docs/api/jdk.httpserver/com/sun/net/httpserver/HttpServer.html) |
| B2 | Java 16+ has Unix domain sockets (`UnixDomainSocketAddress`, "a file-system path that Unix domain sockets bind or connect to"). The project builds for Java 21 (`pom.xml` L53). | [Javadoc 21](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/net/UnixDomainSocketAddress.html) |
| B3 | "Since websites opened in a web browser can make WebSocket and HTTP requests, they can target the debugging inspector running locally", and DNS rebinding gets around the same-origin policy. | [Node.js security best practices, DNS rebinding](https://nodejs.org/en/learn/getting-started/security-best-practices) |
| B4 | "Playwright Java is not thread safe": all its methods and those of objects it created must be called from one thread. | [playwright.dev/java/docs/multithreading](https://playwright.dev/java/docs/multithreading) |
| B5 | `Page.exposeBinding` adds a function to `window` in every frame that calls back into the Playwright client, and it survives navigations. | [Playwright Java `Page.exposeBinding`](https://playwright.dev/java/docs/api/class-page#page-expose-binding) |
| B6 | This repo's lifecycle core is `TestLifecycle` (open, then close with the failure), behind the Test Runner-neutral `AdapterContext` of ADR 0008; User Steps go through `StepRecorder`. The JUnit layer is `internal.junit.UnifiedExtension`. | `unified-test-api/…/internal/TestLifecycle.java`, `…/internal/steps/StepRecorder.java`; [ADR 0008](../adr/0008-adapter-spi-is-test-runner-neutral.md) |

### Inferences

- The hold belongs in the neutral core (B6), not in JUnit: when `StepRecorder` is about to start the failing User Step, the test thread blocks on a command queue. Whatever channel brings a command, the test thread runs it (B4; Browserless also needs the UI's session lock), so every channel is only a way to put text on that queue.
- A loopback HTTP port is reachable by every local user and by every web page in the user's browser (B3). It needs a random token on every request, a check of the `Host` header against `127.0.0.1`/`localhost`, and no CORS headers. A Unix domain socket (B2) avoids browsers entirely and uses file permissions, but a console page can't use it.
- `exposeBinding` (B5) would let a console page call the JVM without any port, but only on Playwright. Browserless and Selenium Replays need the port anyway, so one mechanism is simpler.

## 4. The channels compared

"Surefire/Failsafe" means the default fork. "CI" is out of scope for typing (map decision 1: never in CI) but a channel must not hang or open ports there; the Replay starts only on demand, so none does.

| Channel | Surefire / Failsafe fork | Gradle | IDE (IntelliJ, Eclipse, VS Code) | Agent can use it | Security | Cost |
|---|---|---|---|---|---|---|
| **Stdin** of the test JVM | No: stdin is the plugin's command pipe (R2); only with `forkCount=0` | No: stdin is the worker's bootstrap stream (R7, R8) | Only the IDE's own JUnit runner, not when it delegates to Gradle or Maven (R9, R10) | Only if it started the JVM itself | Nothing to open | Tiny, but wrong in the default setup |
| **Local socket + small CLI** (loopback TCP or Unix socket) | Yes | Yes | Yes, from the IDE's terminal | Yes, the natural fit (like `cypress tap`, P3) | Loopback bind, random port, token in a `0600` file; Unix socket uses file permissions | M: a server in the JVM and a CLI to ship (a script or `java -jar`) |
| **Console page** in the browser next to the replayed page | Yes | Yes | Yes | Through the same endpoint as the CLI | Loopback HTTP: token in the URL, `Host` check, no CORS (B3) | M: an HTML page plus the same server; the Replay can open it itself in the visible browser |
| **IDE debugger console** (JDWP) | Yes, with `-Dmaven.surefire.debug` (R12) | Yes, with `debug = true` (R8) | Yes | Poorly: needs a JDWP client | JDWP has no authentication; keep it on loopback | None to build, but the person types Java expressions, not `step`/`find`, and must set a breakpoint first |
| **A file the JVM polls** | Yes | Yes | Yes | Yes, though clumsy | File permissions only | Tiny, but slow and with no answer channel except a second file |

## 5. Recommendation [opinion]

- **One loopback HTTP endpoint in the held JVM** (JDK `HttpServer`, B1, so no new dependency), bound to `127.0.0.1` on port `0`, with a random token. The Replay writes the URL and token to `replay/console.json` (owner-only permissions) and prints the console URL to the log. This copies Surefire's own TCP channel (R3) and `cypress tap`'s discovery (P3).
- **A console page for a person**, served by that endpoint and opened by the Replay as a second window of the visible Playwright browser, next to the replayed page. The person is already looking at that browser (map decision 2), it works under every runner, and it can show `describe` and `find` output better than a terminal. On a Browserless Replay with no browser, the person opens the printed URL.
- **A small CLI for an agent**, e.g. `replay find "button 'Save'"`, which reads `replay/console.json` and returns JSON. This is also the start of the live session (#288).
- **Stdin only as an extra** when `System.console() != null`, which is false under Surefire, Failsafe and Gradle forks. It saves a step for `forkCount=0` and the Console Launcher, and it must never be read otherwise (R2).
- **The debugger** stays what map decision 4 says: an addition on Browserless, not the place for `step` and `find`.
- **Not the polled file**: it has no good way to return output.

## Not verified

- Whether IntelliJ's and Eclipse's own JUnit consoles forward typed input to the test JVM. Their documentation pages read here don't say; it is widely reported but was not tested.
- Gradle's default for `testLogging.showStandardStreams` (believed false, so a printed console URL may not show under Gradle); its DSL page does not state the default.
- How `cypress tap` talks to the running session; its page does not say.
- Whether Surefire's `enableProcessChecker` or a CI's job timeout would kill a held fork in practice. Only `forkedProcessTimeoutInSeconds` was read.
- Nothing was prototyped; whether Playwright can open a second window for the console page without disturbing the replayed page's evidence (trace, console messages) is untested.
