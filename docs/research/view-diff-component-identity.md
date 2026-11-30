# How can the same component be recognized in two Findable Views?

Research for [#796](https://github.com/parttio/unified-testing-tool/issues/796), on the map [#795](https://github.com/parttio/unified-testing-tool/issues/795) "View Diffs" (origin [#723](https://github.com/parttio/unified-testing-tool/issues/723)). A **View Diff** compares the **Findable View** before and after one action **User Step**. To say "button “Save” → “Saving…”" rather than "− button “Save”, + button “Saving…”", the diff must know that two lines from two views are the same component.

Researched 2026-11-30 against `origin/main` at `6a2c4e8b`, Vaadin **25.3.5** (`pom.xml` L55, Flow sources read on the `25.0` branch of `vaadin/flow`), Dramafinder **2.2.4** on Playwright Java, TestBench on Selenium, and the W3C WebDriver editor's draft. Paths are relative to the repo root. `api/…` stands for `unified-test-api/src/main/java/com/vaadin/testing/unified/…`, `pw/…`, `se/…` and `bl/…` for the `playwright`, `selenium` and `browserless` adapter packages.

## Answer in short

- **The lookup text cannot be the identity.** A line's lookup is built from the component's first unique naming value (`withText("Save")`), so renaming a component changes its lookup too. Unnamed and alike components get positional or container lookups that change when siblings come and go.
- **The element handles each Testing Tool already holds are three different things.**
  - **Browserless** holds the server-side `Component` instance. `==` is a true identity and costs nothing, except for elements without a component, which get a fresh wrapper on every lookup.
  - **Selenium** holds a W3C web element reference. The spec gives one node the same reference for the whole session, so `WebElement.equals` (a local string comparison) is a true DOM-node identity. It costs nothing.
  - **Playwright** holds a *locator*, `candidates.nth(i)`. A locator is positional and lazy, so the "before" locator re-resolves to whatever is now at position *i*. **It carries no identity across two views**: this is a gap in the Playwright adapter.
- **Flow's state-node id is a key every Testing Tool can read, in the round trips the view already makes.**
  - On Browserless it is `component.getElement().getNode().getId()`.
  - In a browser it is `window.Vaadin.Flow.clients[app].getNodeId(element)`. The adapters already call it in the existing facts script (`BrowserQueries.INTERNAL_PART`, ADR 0009 amendment).
  - The id is fixed once assigned and survives detach and re-attach in the same UI.
  - It identifies the *server-side component*, which is what a View Change is about. A DOM node identity is not the same thing.
- **Where any identity breaks.**
  - The application replaces a component (`removeAll()` then `add(new …)`, `Notification.show(..)`, a Grid `refreshAll()` with a component renderer). The result is a new node id and a new DOM node, so it shows as vanished plus appeared on every key. That is the truth, not a defect.
  - Navigation that makes a new UI restarts node ids, so the key must include the UI id.
  - Elements no server node is bound to (a Lit template's own shadow DOM, a notification's client-rendered card) need the nearest bound host's id.
  - Grid rows are not lines of the page's view. Their identity is Flow's data key, not a DOM row, because `vaadin-grid` reuses its row elements.
- **Recommendation (for the grilling tickets to decide):** key each line by `(UI id, Flow node id)`, read through a new `ElementFacts` field in the existing facts round trip. Match lines by key, and treat the same key with a different description as **changed**. Lines without a key fall back to matching on `(kind, lookup)`, and then to vanished/appeared. Do not use Playwright `ElementHandle`s.

---

## 1. What a Findable View line holds today

| # | Fact | Source |
|---|---|---|
| F1 | A line is `record Line(String description, String lookup, UnifiedElement element)`. The element is kept, but `toString`/`describe()` output is text only. | `api/internal/FindableView.java` L300–304 |
| F2 | The view runs `find(Type.class)` once per Wrapper type (the built-in types, the custom Wrappers the test looked up, and clickable plain HTML). It reads every match's `ElementFacts` in one `session.facts(..)` call, then visibility, enabled state and value element by element. It reads at most 200 matches per type and lists at most 100 lines. | `FindableView.java` L136–138, L357–394, L454–519; `api/internal/LookupFailures.java` L401–409 |
| F3 | The lookup is the first naming filter whose value *only this component has* (`uniqueLookup`). If none does, it goes through a container or a `data-*` attribute (`apart`), or it says `not unique: N alike`. | `FindableView.java` L396–428, L912–1007; `docs/spec/12-readable-tests.md` "Findable View", "The lookup" |
| F4 | The description is the kind, name and state (`button “Save” (disabled)`, `text field “Name” = “Alan”`, `grid, 12 rows: Name, Email`). | `FindableView.java` L655–692, L811–826 |
| F5 | Identity is already needed *within* one view. `same(a, b)` is `a == b \|\| a.equals(b) \|\| ElementIdentity.isSameElement(b)`, used by `linesOf` and the container check (#658). | `FindableView.java` L242–246, L1018; `api/spi/ElementIdentity.java` |
| F6 | Grid rows and messages are **not** lines of the page's view. A grid is one line with a row count. `describe()` on the grid lists rows with `row().withCellText(..)` or `row(i)`. | spec 12 "Where", "The state" |

**Inference.** The lookup and the description both contain the name, so neither survives a rename. The lookup is the *more* stable of the two only when the name does not change, which is exactly the case where no "changed" line is needed for the name. Matching by lookup gets state changes right (`(disabled)`, a value) and renames wrong.

## 2. The identity each Testing Tool can give

### Browserless: the component instance

| # | Fact | Source |
|---|---|---|
| B1 | Browserless tests "look up components directly from `UI.getCurrent()`, bypassing the browser and the client-server communication bridge" and "call methods directly on your server-side view classes and Vaadin components". | [Vaadin docs, Browserless testing](https://vaadin.com/docs/latest/flow/testing/browserless) |
| B2 | `BrowserlessElement.isSameElement` is `e.component == component`. | `bl/BrowserlessElement.java` L59–62 |
| B3 | An element with no component is wrapped in a **new** `PlainElement(e)` on every lookup (`toUnified`), so `==` is never true for it across two lookups. | `bl/BrowserlessElement.java` L227–236 |
| B4 | Flow's `Node.equals` compares the state node and state provider, so two `Element` wrappers of one node are equal. | `flow-server/…/dom/Node.java` L563–580 (vaadin/flow `main`) |
| B5 | Grid cell components are found among those "the grid rendered for the client" (`addRenderedCells`, at most 500 rows). | `bl/BrowserlessSession.java` L173–183, L377–400 |

- **Cost:** none. The objects are in memory.
- **Breaks:**
  - B3, plain elements. The fix is to compare `getElement()` (B4) or the node id instead of the `Component`.
  - Components the application replaces. That is correctly a vanish and an appear.

### Selenium: the W3C web element reference

| # | Fact | Source |
|---|---|---|
| S1 | "get or create a node reference": if the session's node id map "does not contain node", a new globally unique string is made. Otherwise the stored one is returned. **The same node always yields the same reference** within the browsing context group. | W3C WebDriver editor's draft, [§ Elements](https://w3c.github.io/webdriver/#elements) ("get or create a node reference", "get or create a web element reference") |
| S2 | "An element is stale if its node document is not the active document or if it is not connected." Using a stale reference is a `stale element reference` error. | same, "is stale", "get a known element" |
| S3 | `RemoteWebElement.equals` unwraps `WrapsElement` and compares `id.equals(other.id)`. This is a local comparison with no round trip. | [`RemoteWebElement.java`](https://github.com/SeleniumHQ/selenium/blob/trunk/java/src/org/openqa/selenium/remote/RemoteWebElement.java) L239–257 |
| S4 | `SeleniumElement.isSameElement` is `o.element.equals(element)`. Lookups return `WebElement`s from one `executeScript` per root. | `se/SeleniumElement.java` L43–46; `se/SeleniumSession.java` L212–261 |

- **Cost:** none beyond the view's own queries. Equality needs no command, and it works even after the "before" element went stale, because comparing ids does not touch the browser.
- **Breaks:**
  - A DOM node the client re-creates gets a new reference, even if the server-side component is the same.
  - After a document navigation every node is new (S2).

### Playwright: a lazy locator

| # | Fact | Source |
|---|---|---|
| P1 | "Every time a locator is used for an action, an up-to-date DOM element is located in the page." `nth()`/`first()` "are **not recommended** because when your page changes, Playwright may click on an element you did not intend." | [Playwright Java, Locators](https://playwright.dev/java/docs/locators) |
| P2 | "ElementHandle represents an in-page DOM element … The use of ElementHandle is discouraged." A handle "prevents DOM element from garbage collection unless the handle is disposed", and handles "are auto-disposed when their origin frame gets navigated". | [Playwright Java, ElementHandle](https://playwright.dev/java/docs/api/class-elementhandle) |
| P3 | Every match the adapter returns is `new PlaywrightElement(this, candidates.nth(i), …, candidates, i)`, a positional locator. | `pw/PlaywrightSession.java` L203–216, L238–241, L264 |
| P4 | `PlaywrightElement.isSameElement` resolves the other locator to an `ElementHandle` and evaluates `a === b` against its own locator. That is two round trips per pair, and it compares the elements the two locators find **now**. | `pw/PlaywrightElement.java` L52–63 |

- **Inference:**
  - A `Line.element` kept from the "before" view, compared after the action, re-resolves `nth(i)` against the new page. If a component was inserted above it, it points at a different component. So on Playwright the elements the view holds give **no identity across two views**.
  - Pinning would take one `ElementHandle` per listed component (up to 100) per view. They would have to be disposed. Comparing them is O(n·m) `evaluate` calls unless batched in one script, and they die on navigation (P2).
- **Cost of handles:** high, and against Playwright's own advice.
- **Breaks:** everywhere the page shifts, today.

### Flow's state-node id, on every Testing Tool

| # | Fact | Source |
|---|---|---|
| N1 | The Flow client publishes `getNodeId(element)` (the node id of the state node bound to that DOM element, or −1), `getByNodeId(id)` and `getUIId()` on `window.Vaadin.Flow.clients[appId]`. They are in the general publication, not the dev-mode-only block. | `flow-client/…/ApplicationConnection.java` L160–222, L275–279 (vaadin/flow `25.0`); the same API in the TypeScript port, `flow-client/src/main/frontend/internal/client/publishClient.ts` L53–58 (`main`) |
| N2 | A `StateNode`'s id is assigned on first attach. A later attach with another id throws "Can't change id once it has been assigned". A detach keeps the id unless the node is removed from the tree (`reset(false)`). | `flow-server/…/internal/StateNode.java` L437–445, L870–880 (`25.0`) |
| N3 | This repo already calls `getNodeId` in the facts script, to tell an internal part (no bound node, but a bound ancestor) from a component. The client-rendered notification card under `<body>` is the documented exception. | `api/internal/BrowserQueries.java` L443–465 (`INTERNAL_PART`); ADR 0009 amendment (#517); spec 12 "What is listed" (#740) |
| N4 | Facts are read for all matches of a type in one `session.facts(..)` call on every adapter. | `LookupFailures.java` L401–409; `pw/PlaywrightSession.java` L292; `se/SeleniumSession.java` L187; `bl/BrowserlessSession.java` L256 |

- **Inference:**
  - The node id is the same identity Browserless's `Component ==` approximates, made readable in a browser. It is per UI, not per Testing Tool: ids need not match between Browserless and Playwright, and a View Diff never compares across tools.
  - Reading it as one more field of `ElementFacts` adds **no round trip**. It follows the precedent of `internalPart` (N3).
  - It also fixes B3, because a `PlainElement` has a node.

## 3. Where it breaks, case by case

| Case | Lookup text | Browserless `==` | Selenium reference | Playwright locator | Flow node id |
|---|---|---|---|---|---|
| Rename (`setText("Saving…")`) | ✗ vanished + appeared | ✓ | ✓ | ✗ unless nothing above moved | ✓ |
| State change (disabled, value, checked) | ✓ if the name is unique and unchanged | ✓ | ✓ | as above | ✓ |
| A sibling inserted above, alike components | ✗ `not unique` / container lookups shift | ✓ | ✓ | ✗ `nth(i)` shifts | ✓ |
| The application replaces the component | vanished + appeared (✓ by luck if the text matches) | new instance | new node | — | new id: vanished + appeared (truthful) |
| Element without a component (Browserless) | as above | ✗ (B3) | n/a | n/a | ✓ |
| Dialog closed then reopened, same instance | ✓ | ✓ | inference: ✓ if the host node stays in the DOM, ✗ if the client re-creates it | ✗ | ✓ (N2) |
| Notification in a browser | n/a | ✓ (component) | the card is client-rendered under `<body>` (N3) | ✗ | the card has −1; use the host `vaadin-notification`'s id |
| Grid cell component, `refreshItem` | — | new instance if the renderer recreates it | new node | ✗ | new id: `refreshData` swaps in the recreated component when its node id differs |
| Grid `refreshAll()` / new items | — | all new | all new | ✗ | all new (`destroyAllData` removes every rendered component) |
| Grid rows (not view lines, F6) | `withCellText` shifts with the data | item object | `vaadin-grid` reuses row elements, so a DOM row is a slot, not an item (inference) | ✗ | rows have no node; use the item's data key (`json.put("key", keyMapper.key(item))`) |
| Inside a Lit template, `@Id`-bound | ✓ by id | ✓ (virtual children) | ✓ | ✗ | ✓ (`@Id` elements have nodes) |
| Inside a template, not bound | ✓ by id if any | not found on Browserless | ✓ | ✗ | −1: fall back |
| Navigation in the same UI (router) | — | new view components | new nodes | ✗ | old ids are gone and new ones are fresh: vanished + appeared ✓ |
| Reload / new UI | — | new UI | new document (S2) | ✗ | ids restart: **key on `(UI id, node id)`** |
| Past the view's limits (100 lines, 200 per type) | not listed | not listed | not listed | not listed | not listed: count only |

Grid sources: `flow-data/…/provider/AbstractComponentDataGenerator.java` L45–74 (`refreshData`, `destroyData`, `destroyAllData`, `25.0`) and `flow-data/…/provider/DataCommunicator.java` L1560 (`25.0`). That a component renderer without an update function creates a new component on `refreshItem` is an inference from `refreshData` comparing old and new node ids. It was not checked against `ComponentRenderer` (the API page timed out).

## 4. Recommendation

**This is a recommendation only. Each point is material for a grilling ticket on #795.**

1. **Key = `(UI id, Flow node id)`.**
   - Add a `nodeId` field to `ElementFacts`, read in the existing facts call. In a browser it is `getNodeId(e)`, or the host's id for a client-rendered overlay part such as the notification card. On Browserless it is `getElement().getNode().getId()`, with the UI id from `UI.getUIId()`.
   - Keep the key on `Line`, not in the printed text. The view's text format is unchanged.
   - No new SPI method and no new round trip. A custom adapter that does not fill the field gets the fallback in point 3.
2. **Matching:**
   - Same key and same description: unchanged.
   - Same key and different description: **changed**, printed as `~ button “Save” → “Saving…”` and `~ button “Save”: enabled → disabled`.
   - A key only before: vanished. A key only after: appeared.
3. **Fallback for lines without a key** (custom adapters, unbound template internals): match on `(kind, lookup)`, then on `(kind, name)` when that is unique on both sides. Otherwise report vanished plus appeared. Never match on the Playwright locator.
4. **Replace `isSameElement` uses with the key where both sides have one.** That removes P4's two round trips per pair from the container check (#658) too. Keep `ElementIdentity` for keyless elements.
5. **Grid rows stay outside the page's View Diff**, as they are outside its view (F6). If a grid-level View Change is wanted, it is `grid “People”: 12 → 13 rows` from the existing summary. A row-level diff, if ever, keys on the data key through the grid access. That needs a small read on each adapter and is its own decision.
6. **A replaced component is reported as vanished plus appeared.** That is accurate and it matches what a check would see. It is worth a sentence in the glossary entry for View Change.

## Gaps found

- **Playwright adapter:** elements are positional locators (`candidates.nth(i)`, P3). A `UnifiedElement` held across a page change can re-resolve to another component, and `isSameElement` (P4) only compares current resolutions. This matters beyond View Diffs for anything that keeps a `Line.element`.
- **Browserless adapter:** `isSameElement` compares `Component` instances, so an element with no component (a fresh `PlainElement` per lookup, B3) is never the same as itself across two lookups. Comparing `getElement()` (B4) would fix it.
- **Not checked:** whether Flow's client re-creates the DOM node of a re-attached state node (it decides the Selenium "dialog reopened" cell); `ComponentRenderer`'s default `updateComponent`; the W3C and Selenium pages were read from their GitHub sources, because `w3.org`, `w3c.github.io` and `selenium.dev` were not reachable from this session.
