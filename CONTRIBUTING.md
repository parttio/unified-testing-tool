# Contributing

How to build this repository, preview its documentation and cut a release. To use the Unified API in your own project, start from the [README](README.md).

## Build and run

Java 21, Maven.

```
mvn install                                              # everything; demo tests on Browserless
mvn test -pl unified-test-demo -Dvaadin.testing.tool=playwright
VAADIN_OFFLINE_KEY=... mvn test -pl unified-test-demo -Dvaadin.testing.tool=selenium   # installed Chrome
```

The Unified Console page loads its Vaadin web components and the Aura theme from `cdn.jsdelivr.net` when it opens ([ADR 0030](docs/adr/0030-the-console-page-loads-its-vaadin-web-components-from-a-cdn.md)); the build has no Node or npm. The versions are in the import map at the top of `unified-test-api/src/main/resources/com/vaadin/testing/unified/internal/console/console-page.html`. When `vaadin.version` changes, change every `@vaadin/…@<version>` there to the new one (not `@vaadin/vaadin-usage-statistics`, which has its own), and Lit's and the other packages' to the versions that Vaadin version installs (`npm install @vaadin/button@<version>` in an empty directory lists them); `ConsoleComponentsTest` fails until the `@vaadin` ones match, and the console page tests in `unified-test-api` and `unified-test-playwright`, which need the CDN, fail on a file the map misses. Where `cdn.jsdelivr.net` can't be reached (a sandbox, a proxy that blocks it, no internet), those console page tests are skipped, with a reason naming the host, after a check of a few seconds (`@NeedsConsoleCdn`). On CI (`CI=true`, as GitHub Actions sets it) they fail instead, so a runner that loses the CDN can't leave the console page untested in a green build; `-DrequireConsoleCdn=true` or `false` decides it either way ([#1015](https://github.com/parttio/unified-testing-tool/issues/1015)).

The Unified Report ships its Vaadin web components and Aura as a prebuilt bundle, committed under `unified-test-api/src/main/resources/com/vaadin/testing/unified/internal/report/` ([ADR 0039](docs/adr/0039-the-unified-report-is-one-offline-page-of-vaadin-components-reading-the-runs-own-files.md)), so the report opens offline from disk and the Maven build still runs no Node. When `vaadin.version` changes, rebuild it as [`unified-test-api/report-bundle/README.md`](unified-test-api/report-bundle/README.md) says and commit what it writes; `ReportComponentsTest` fails until the bundle and its lockfile match the BOM.

The page itself is a shell, `console-page.html`, whose regions are small [Lit](https://lit.dev) components, plain ES modules in `console/page/` beside it, with no build step (#933): `store.js` holds the one state every component renders from (the last `status`, the held step's code and edits, the History, the Page now rows), `commands.js` is the page's only way to the endpoint, and each area has its own component (`top-bar.js`, `scenario.js`, `held-step.js`, `tabs.js` with `page-now.js` and `history.js`, `pick.js`, `unsaved.js`). A feature hands something to another through the state, never through the other's DOM or events. The components render into the page, not a shadow root, so `console-page.css` styles them all. `boot.js` loads the Vaadin components, listed there, then the page's own: a new Vaadin component goes in its list, and a new module in `ConsolePage.FILES`, which the endpoint serves and maps.

TestBench checks its license when it loads: on CI, the `selenium`, `selenium-firefox`, `parity-vaadin8` and `parity-petclinic` jobs read the `VAADIN_OFFLINE_KEY` secret. Browserless and Playwright runs never load TestBench, even with the Selenium adapter on the classpath.

The Playwright run downloads the one browser it launches, the first time: Chromium's headless shell, about 280 MB. To use an installed Chromium instead, which skips the download:

```
mvn test -pl unified-test-demo \
    -Dvaadin.testing.tool=playwright \
    -Dvaadin.testing.playwright.executable=/path/to/chrome
```

## Documentation site

The `Docs` workflow publishes `docs/`, `README.md` and `GLOSSARY.md` to GitHub Pages on every push to `main`. To preview it locally:

```
pip install 'mkdocs-material==9.*'
scripts/build-docs.sh        # builds target/site
```

The `Links` workflow checks the links to other sites, on pull requests that change the documentation and weekly. The build fails on a broken link between pages, a missing snippet, or pages that name different release versions ([Cutting a release](#cutting-a-release)).

### Code examples

Put a Java example in a test of `unified-test-demo` and include it with `--8<--`, so that CI compiles it and runs it on every Testing Tool:

```java
// in unified-test-demo/src/test/java/demo/ProfileViewTest.java
// --8<-- [start:savesName]
@Test
void savesName(UnifiedPage page) { ... }
// --8<-- [end:savesName]
```

````markdown
```java
--8<-- "unified-test-demo/src/test/java/demo/ProfileViewTest.java:savesName"
```
````

A short example that the demo app can't run, because it shows buttons or views the demo doesn't have, goes in [`GuideExamples`](unified-test-demo/src/test/java/demo/GuideExamples.java) instead: CI compiles it but doesn't run it, so an API change still breaks the build rather than the guide.

The guide's rules of thumb are in `docs/snippets/rules-of-thumb.md`, included by the guide overview and written at the top of `llms.txt` by `scripts/llms_txt.py`. Change them there, and keep the `write-unified-ui-tests` skill in line with them.

Write an example inline only when it can't compile: a signature, a class skeleton, or a mistake to avoid.

### Release notes

A change a user of the Unified API would notice gets a release note: a file of its own in `docs/releases/unreleased/`, named `<issue>-<slug>.md`, with its section (`New`, `Changed behaviour`, `Fixed`, …) and the note as one bullet. [`docs/releases/unreleased/README.md`](docs/releases/unreleased/README.md) shows the format. Don't edit `docs/releases/unreleased.md`: the documentation build assembles the site's Unreleased page from the files, so that parallel pull requests don't conflict on one file.

### What is unreleased

The site documents `main`, so mark what the latest release doesn't have, where a reader of that release meets it. Mark the item, not its surroundings: a row, a bullet or a sentence gets `*(unreleased)*` next to its name. Only a section whose every line is new gets the banner instead:

```markdown
> **Unreleased:** on `main`, not in `0.1.0-alpha7`. See [what is unreleased](../releases/unreleased.md).
```

A section that keeps released content under a new heading, or a sentence that names a released and an unreleased item, is marked per item, so a reader of the release can tell which half they have.

## Cutting a release

1. Make sure the build passes locally and in the Tests workflow on `main`.
2. Write the release's notes from the notes in `docs/releases/unreleased/`:

   ```
   scripts/release_notes.py release <version>
   ```

   It writes `docs/releases/<version>.md`, adds it to `mkdocs.yml`'s nav and deletes the notes. Write what the release is about, its "Get it" section and its known limitations at the top, as in the previous release. Then take out the marks of what the release now has: `grep -rni "unreleased" README.md docs/guide docs/spec scripts`.
3. Point the documentation at the new version, then commit and push the notes and the pages to `main`:

   ```
   scripts/doc_version.py --update
   ```

   The version the README, the migration guides and the developer guide name comes from the newest file in `docs/releases/`, so the release's tag names the release itself. Until the release reaches Maven Central, about half an hour after the tag, the site names a version that can't be downloaded yet.

4. From an up-to-date `main` with push rights:

   ```
   mvn release:prepare release:clean -DreleaseVersion=<version> -DdevelopmentVersion=0.1.0-SNAPSHOT "-DpreparationGoals=clean install"
   ```

   This sets the version in every module, runs the tests, commits, tags `unified-test-<version>`, moves to the next snapshot and pushes. The preparation build installs the release version: the Migration Recipes' tests resolve the `unified-test-*` artifacts at that version, which are on neither Central nor the local repository yet, and fail with `Unable to download POM` under the default `verify`. `release:perform` is not needed: the tag starts the Release workflow, which publishes every module except the demo to Maven Central (`mvn -Prelease deploy`, the same secrets as Dramafinder). Releases appear on Central within about half an hour.
