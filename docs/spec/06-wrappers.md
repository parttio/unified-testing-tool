# 6. Wrappers

Decided in [#6](https://github.com/parttio/unified-testing-tool/issues/6) (Core Set), [#12](https://github.com/parttio/unified-testing-tool/issues/12) (wrapper shape) and [#18](https://github.com/parttio/unified-testing-tool/issues/18) (custom and add-on wrappers) and #199 (filters on the Wrapper); see [ADR 0002](../adr/0002-unified-wrapper-names-and-class-literal-lookups.md), [ADR 0003](../adr/0003-wrappers-are-interfaces-shipped-in-the-addon-jar.md) and [ADR 0007](../adr/0007-wrappers-carry-their-filters.md).

## Core Set

One component per interaction pattern. Every other component follows the same pattern.

| Pattern | Wrapper | Status |
|---|---|---|
| Text value | `UnifiedTextField`, `UnifiedTextArea`, `UnifiedEmailField`, `UnifiedPasswordField` | implemented; `UnifiedEmailField` and `UnifiedPasswordField` ([#555](https://github.com/parttio/unified-testing-tool/issues/555)) share the text-value contract `UnifiedTextInput` (`setValue`, `clear`, `getValue`, `getPlaceholder`, and `UnifiedField`'s getters) with the other two; what is typed into a password field, and its values in a failed check, read `••••`, its label, error message, helper text, element text and CSS values read as they are, and so does a key pressed on it that types no character, `Enter` or `Control+A` ([#944](https://github.com/parttio/unified-testing-tool/issues/944), [#991](https://github.com/parttio/unified-testing-tool/issues/991), [#1016](https://github.com/parttio/unified-testing-tool/issues/1016),), and the Findable View shows no value for it |
| Typed value | `UnifiedNumberField`, `UnifiedIntegerField`, `UnifiedBigDecimalField`, `UnifiedDatePicker`, `UnifiedDateTimePicker` | implemented; `UnifiedDatePicker.typeText(..)` and `UnifiedDateTimePicker.typeText(date, time)` type unparsed text; `UnifiedDateTimePicker.typeText(LocalDate, time)` types the date in the field's own format, for incomplete input on every Testing Tool; `UnifiedDatePicker.setValue(..)` is ready when the field is visible and enabled or its calendar is open (`opened`), so it sets a picker whose field is hidden but whose calendar the application opened, through its `value`, and closes the calendar as a pick does ([#516](https://github.com/parttio/unified-testing-tool/issues/516)) |
| Boolean value | `UnifiedCheckbox` | implemented |
| Single selection | `UnifiedComboBox`, `UnifiedRadioButtonGroup`, `UnifiedSelect` | implemented; `UnifiedSelect` ([#1224](https://github.com/parttio/unified-testing-tool/issues/1224)): Flow's `Select`, its items read from the same item elements on every Testing Tool: an item's `label` attribute (the item label generator's result), else its text, a renderer's included; the empty selection item is no item, whatever its caption: `clear()` picks it, and fails when there is none; a disabled item and a read-only select are refused on every Testing Tool; no Vaadin 8 counterpart; `UnifiedComboBox.typeText(..)` *(unreleased)* types a text and leaves the field: a custom value, or the item it names in any case; it fails when the combo box takes neither; `typeFilter(..)` *(unreleased)* types without leaving, so `getItems()` and `hasItems(..)` read what the text finds; the next action on another component leaves the combo box first, on every Testing Tool ([#1225](https://github.com/parttio/unified-testing-tool/issues/1225)) |
| Custom field | `UnifiedCustomField` | implemented: an application's `CustomField`; `withLabel(..)` matches its own label, or that of its one inner field when it has none, a Scope whose `find(..)` reaches the fields inside it; the field getters and assertions, no value of its own; a value set on a field inside it reaches the custom field as a user's change does ([#693](https://github.com/parttio/unified-testing-tool/issues/693)) |
| Multi selection | `UnifiedMultiSelectComboBox` | implemented |
| Action | `UnifiedButton`, `UnifiedMenuBar` | implemented: `clickItem("File", "Export", "PDF")` opens the menus as a user does; items by Item Name (an icon-only item by its `aria-label`); `isItemEnabled(..)`; a top-level item folded into the overflow menu is still an item, but `clickItem` / `isItemEnabled` on it fail in a browser, pointing to `unfoldingOverflow()`, which reaches it through "More options" ([#664](https://github.com/parttio/unified-testing-tool/issues/664)); `getOverflowItems()`, `hasOverflowItems(..)`, `hasNoOverflowItems()` in a browser ([#493](https://github.com/parttio/unified-testing-tool/issues/493)) |
| Layout | `UnifiedAppLayout` | implemented ([#493](https://github.com/parttio/unified-testing-tool/issues/493)): `isDrawerOpened()`, `isOverlay()` (browser only: the browser decides it from the layout); `openDrawer()`, `closeDrawer()`, `toggleDrawer()` with the layout's DrawerToggle, or Escape on an opened overlay drawer, which covers the toggle; on Browserless the drawer is opened and closed as the browser tells the server, when the layout has a DrawerToggle |
| Layout | `UnifiedDrawerToggle` | implemented ([#1140](https://github.com/parttio/unified-testing-tool/issues/1140), ADR 0043): a `DrawerToggle`, bound to `<vaadin-drawer-toggle>` on every Testing Tool, not a `UnifiedButton`; named by its `aria-label`, else the web component's "Toggle navigation panel" (Browserless gives the same); `click()`, or Enter or Space pressed on it, opens or closes the drawer of the AppLayout it is in: on Browserless the server hears the button's click, then is told the drawer's new state, as the browser would tell it; reads as "drawer toggle" in the User Steps and is listed in the Findable View |
| Links | `UnifiedLink` | implemented ([#561](https://github.com/parttio/unified-testing-tool/issues/561)): a `RouterLink`, an `Anchor` or any other `<a>`, bound to the tag; `withHref(..)`; `click()` follows the link and waits for the new page: a real click in a browser, the link's route on Browserless, where a link out of the application (another host, a servlet path, a download) or into another window (`target="_blank"`) fails asking for `@RequiresBrowser`; a click that navigated is followed by the `open` User Step; `getHref()` and `hasHref(..)` read the `href` as the application set it (relative for a `RouterLink`) on every Testing Tool; a Scope, so the parts of a link made of parts, such as a menu item's count, are found inside it ([#1134](https://github.com/parttio/unified-testing-tool/issues/1134)) |
| Side navigation | `UnifiedSideNav`, `UnifiedSideNavItem` | implemented ([#658](https://github.com/parttio/unified-testing-tool/issues/658)): an item by its label (`withLabel`, its own text, not its child items') or `withPath(..)`; both are Scopes, so a nested item is found in its parent item or its side nav; `click()` expands the collapsed items it is in by their toggle buttons, then follows the item's path as `UnifiedLink.click()` follows a link (a click on the item's own `<a>` in a browser, the path's route on Browserless, where a path out of the application or into another window fails asking for `@RequiresBrowser`), or toggles an item without a path, as the web component does, after its click bubbles to the item's ancestors' click listeners ([#1177](https://github.com/parttio/unified-testing-tool/issues/1177)); `expand()`, `collapse()`; `isCurrent()`, `isExpanded()`, `getPath()` (as the application set it), `getItems()`; on Browserless, an item is current when its path or an alias matches the page's location, hidden in a collapsed item, and the current item's parents expand after a navigation, as the web component does in a browser |
| Overlays | `UnifiedDialog`, `UnifiedConfirmDialog`, `UnifiedNotification` | implemented |
| Login | `UnifiedLogin` | implemented ([#564](https://github.com/parttio/unified-testing-tool/issues/564)): a `LoginOverlay` (found while open) or a `LoginForm`, bound to `AbstractLogin` with both tags; `withTitle(..)`; `login(username, password)` types and submits in a browser, which also follows a form `action`, and fires the `LoginEvent` on Browserless, where a component with an `action` fails asking for `@RequiresBrowser` or `@WithMockUser`; the password is never written, and not searched for in other texts ([ADR 0025](../adr/0025-a-login-password-is-hidden-where-it-is-written-not-searched-for.md), [#683](https://github.com/parttio/unified-testing-tool/issues/683)); `forgotPassword()`; `isOpen()`, `isError()`, `getTitle()`, `getDescription()` |
| Disclosure | `UnifiedDetails`, `UnifiedAccordionPanel` | implemented: `open()`, `close()`, `content()` Scope; an accordion's panel is a `UnifiedAccordionPanel` only, though Flow's `AccordionPanel` extends `Details`, since a browser finds it by its own tag; opening one closes the accordion's open panel; on Browserless a panel is open when its accordion says so, as a browser shows it, so the accordion's first panel is open from the start ([#838](https://github.com/parttio/unified-testing-tool/issues/838)) |
| Files | `UnifiedUpload` | implemented: `upload(name, type, bytes)` waits until the server has the file |
| Chat | `UnifiedMessageInput`, `UnifiedMessageList` | implemented: `send(text)` types and submits as a user does; a message's text is the one the application gave it (the Markdown source, not the rendered text), so every Testing Tool reads the same; `hasMessageCount(n)` and `hasMessageContaining(..)` wait for a reply ([#357](https://github.com/parttio/unified-testing-tool/issues/357)); one message is a lazy `message(i)` (0-based) or `message()` with `withUserName`, `withText`, `withTextContaining`, `withTextMatching` *([#1166](https://github.com/parttio/unified-testing-tool/issues/1166))* and `last()`, checked with `exists`, `doesNotExist`, `hasCount`, `hasText`, `hasTextContaining` and `hasUserName` ([#515](https://github.com/parttio/unified-testing-tool/issues/515)) |
| Data | `UnifiedGrid` | in the sketch: [07-grid.md](07-grid.md) |
| Navigation | `UnifiedTabSheet`, `UnifiedTabs` | implemented: `selectTab(name)`, `getSelectedTab()`; a tab's name is its Item Name (the text of a tab holding a `RouterLink`); `selectTab` on a tab holding a link (a `RouterLink` or `Anchor`, its only `<a>`) follows the link as `UnifiedLink.click()` does ([#531](https://github.com/parttio/unified-testing-tool/issues/531)): a click on the `<a>` in a browser; on Browserless the tab is selected, then the link's route opened, and a link out of the application fails asking for `@RequiresBrowser`; a selection that navigated isn't read back, and is followed by the `open` User Step; a TabSheet's `content()` Scope follows the selected tab |
| (layouts, for scoping) | `UnifiedContainer` | implemented: any component, found by test id or id; `click()` for a layout with a click listener ([#358](https://github.com/parttio/unified-testing-tool/issues/358)) |
| (plain HTML, for scoping, text and clicks) | `UnifiedDiv`, `UnifiedSpan`, `UnifiedParagraph`, `UnifiedSection`, `UnifiedNav`, `UnifiedHeader`, `UnifiedFooter`, `UnifiedMain`, `UnifiedArticle`, `UnifiedAside` | implemented: bound to their tag on every Testing Tool, so one browser query, and on Browserless any component whose root has that tag, such as an `Html` (`new Html("<div>..")` is a `UnifiedDiv`) ([#741](https://github.com/parttio/unified-testing-tool/issues/741)); Scopes; `click()`, as each is a Flow `ClickNotifier` ([#358](https://github.com/parttio/unified-testing-tool/issues/358)) |
| (native HTML) | `UnifiedNativeButton`, `UnifiedHeading`, `UnifiedList`, `UnifiedListItem` | implemented ([#1114](https://github.com/parttio/unified-testing-tool/issues/1114), ADR 0043): bound to their tags (`button`; `h1`–`h6`; `ol`, `ul`; `li`) on every Testing Tool, and on Browserless any component whose root has that tag (`NativeButton`, `H1`–`H6`, `OrderedList`, `UnorderedList`, `ListItem`); a native button is not a `UnifiedButton` (no prefix, suffix or theme) and reads as "button" in the User Steps, is listed in the Findable View and waits until it is enabled; a heading has `withLevel(..)` and `getLevel()`; a list is a Scope with `isOrdered()` and `getItems()` (the text of its own items); headings, lists and items are listed in the Findable View when clickable or looked up, as the plain HTML Wrappers are |
| (native form fields and media) | `UnifiedNativeInput`, `UnifiedVideo` | implemented ([#1128](https://github.com/parttio/unified-testing-tool/issues/1128), ADR 0050): bound to `input` (but `checkbox`, `radio`, `file`, `range`, `color`, `password`, `hidden`, `submit`, `reset`, `button` and `image`, left out with the selector's `:not([type="…"])`) and `video` on every Testing Tool, and on Browserless any component whose root has that tag (Flow's `Input`; an `Html` video); a native input is not a `UnifiedTextField` (no helper text or validation), reads as "text field" in the User Steps, is listed in the Findable View with its value, and is found by its accessible name, placeholder or label (a native form field's `<label>`s, around it or `for` its id: `withLabel(..)` on every Testing Tool); `setValue`, `clear`, `getValue`, `hasValue`, `isEmpty`; a video has `getSource()` on every Testing Tool, and `isLoaded()` (`readyState` ≥ 1, also a check), `getDuration()`, `getCurrentTime()`, `isPaused()`, `isSeeking()` and `seek(seconds)` (a User Step) in a real browser only; it is listed in the Findable View, not as a component a user acts on |
| `Image` | `UnifiedImage` | implemented ([#1200](https://github.com/parttio/unified-testing-tool/issues/1200)): bound to `img` on every Testing Tool; found by its accessible name, its `alt`; `getSource()`; listed in the Findable View when it has a name, not as a component a user acts on; the layout checks leave it out, as a page crops and covers images by design |

Input fields share `UnifiedField` (label, helper text, validation getters). Typed values are Java types: `Double` for a NumberField, `Integer`, `BigDecimal` (compare with `compareTo`: the scale is what the user typed), `LocalDate` for a DatePicker, `LocalDateTime` for a DateTimePicker, `null` when empty. Selection fields identify items by the label the user sees (the item label generator's result): `selectItem("Germany")`, `getSelectedItem()`, `getItems()`. A select fails when the item doesn't exist (listing the items) or isn't selected afterwards. A combo box's `getItems()` returns every item, paging through a lazy data provider; on Selenium only the items its drop-down loads at once (first page, 50 by default; [#127](https://github.com/parttio/unified-testing-tool/issues/127)).

Rules: a Core Set component is supported by Browserless, Playwright and Selenium (the Vaadin 8 Testing Tool supports a declared subset, [below](#on-the-vaadin-8-testing-tool)); no commercial components (Grid Pro, Charts, Spreadsheet, Board, Crud); no layouts.

## On the Vaadin 8 Testing Tool

The Vaadin 8 Testing Tool exists only to run a Parity Check, so it supports a **declared subset**: each Wrapper with a Vaadin 8 core counterpart ([ADR 0031](../adr/0031-the-vaadin-8-testing-tool-supports-a-declared-subset-mapped-many-to-one.md)).

| Wrapper | Vaadin 8 |
|---|---|
| `UnifiedTextField`, `UnifiedTextArea`, `UnifiedPasswordField`, `UnifiedEmailField`, `UnifiedNumberField`, `UnifiedIntegerField`, `UnifiedBigDecimalField` | `TextField` (`TextArea`, `PasswordField` where they fit) |
| `UnifiedDatePicker`, `UnifiedDateTimePicker` | `DateField`, `DateTimeField` |
| `UnifiedCheckbox`, `UnifiedRadioButtonGroup`, `UnifiedComboBox` | `CheckBox`, `RadioButtonGroup`, `ComboBox` |
| `UnifiedButton`, `UnifiedMenuBar`, `UnifiedLink` | `Button`, `MenuBar`, `Link` |
| `UnifiedDialog` | `Window` |
| `UnifiedNotification` | `Notification` |
| `UnifiedTabSheet`, `UnifiedAccordionPanel` | `TabSheet`, `Accordion` |
| `UnifiedUpload`, `UnifiedLogin` | `Upload`, `LoginForm` |
| `UnifiedGrid` | `Grid`: rows, cells, headers, lazy rows, selection, clicks, sorting, row details; no column ids |
| `UnifiedContainer` | any component, by id |
| `UnifiedSpan`, `UnifiedDiv` with `withClassName("v-label")` | `Label` (`div.v-label`) |

| Rule | Detail |
|---|---|
| Many-to-one | The suite names the migrated application's types; the Vaadin 8 Testing Tool finds the widget a migration turns into them (`UnifiedIntegerField` finds a `TextField`). A type may change in the migration only along the table, a Migration Constraint. |
| What it lacks fails | A Wrapper, filter (`withTheme`) or read (`columnWithId`) outside the subset fails at once, saying it is not supported on Vaadin 8 and can't be part of a Parity Check. It is never skipped and never finds nothing. Only the Findable View's sweep passes unsupported types by quietly. |
| Ids | `withId` matches `setId` on both sides; on Vaadin 8, `withTestId` matches the id too. |
| Labels | A Vaadin 8 `Label` becomes a `Span` or `Div` that keeps the class `v-label` during the Parity Migration, found with `withClassName("v-label")`. Without that filter, `UnifiedSpan` and `UnifiedDiv` are outside the subset. |
| Nameless controls | A control Vaadin 8 renders no name for (an icon-only button, an unlabelled field) takes a stand-in name on the Vaadin 8 Testing Tool, in order: its image icon's `alt`, its tooltip (`setDescription`, read without hovering, for the nameless candidates of the asked type), then the Name Map, a test resource mapping a name to a lookup in the old application. The migrated application gives such a control an `aria-label` with the same text, a Migration Constraint; the old application is not changed. The Findable View and Near Misses say where a stand-in name came from ([ADR 0034](../adr/0034-a-nameless-vaadin-8-control-is-named-by-its-tooltip-or-the-name-map.md)). An unlabelled field with a placeholder is found by `withPlaceholder`. |

A Wrapper added to the Core Set says whether it has a Vaadin 8 counterpart.

## Naming

Prefix `Unified`. The plain and suffixed names are taken by classes a test may import at the same time:

| Name | Taken by |
|---|---|
| `TextField` | Flow component |
| `TextFieldElement` | Dramafinder **and** TestBench |
| `TextFieldTester`, `TextFieldLocator` | Browserless |

## Shape

```mermaid
flowchart TD
    W["UnifiedTextField<br/>(interface, default methods)"] --> E[UnifiedElement]
    E --> B[Browserless: server-side component]
    E --> P[Playwright: DOM]
    E --> S[Selenium: DOM]
```

A wrapper is an **interface with default methods** over `element()`. The Unified API implements it at runtime. Authors write no implementation class. A Wrapper carries its own filters: it lists the filter mixins it accepts, with itself as the type parameter, and the Unified API implements them too.

```java
@UnifiedComponent(TextField.class)
public interface UnifiedTextField extends UnifiedField,
        CommonFilters<UnifiedTextField>, LabelFilter<UnifiedTextField>, PlaceholderFilter<UnifiedTextField> {

    default void setValue(String value) { element().setValueAsUser(value); }          // action, Auto-Wait
    default String getValue() { return element().getProperty("value"); }             // getter, immediate
}
```

| Part | Rule |
|---|---|
| Filters | Mixins in `com.vaadin.testing.unified.query`: `CommonFilters<W>` (every Wrapper: accessible name, test id, id, `visible()`, `where(..)`, `all()`, …), `LabelFilter<W>`, `TextFilter<W>`, `PlaceholderFilter<W>`. Each filter returns a new Wrapper of type `W` and leaves the one it was called on unchanged. Type-specific filters are default methods built from `where(..)` or `withProperty(..)` ([Custom filters](#custom-filters)). |
| Actions | Auto-Wait (`setValue`, `clear`, `click`, …) |
| Getters | Immediate, no retry |
| Assertions | Static `assertThat(wrapper)` in `UnifiedAssertions`, retrying |
| Every wrapper | `element()`, `unwrap`, `tryUnwrap`, `withTimeout`, `isVisible`, `isEnabled` |
| Scopes | `UnifiedDialog`, `UnifiedDetails`, `UnifiedAccordionPanel`, `UnifiedContainer`, `UnifiedSideNav`, `UnifiedSideNavItem`, `UnifiedLink`, the plain HTML wrappers and any `findComponent(..)` result also have `find` |

## Unified Element

The portable layer every wrapper is written on:

| Group | Operations |
|---|---|
| Read | `getTag`, `getText`, `getAccessibleName`, `getProperty…`, `getAttribute`, `getInlineStyle`, `isVisible`, `isEnabled`, `hasFocus`, `isBefore`, `getVisibleText`, `getCssValue`, `isFullScreen` and `getBox` (browser only) |
| Write | `setProperty` |
| User actions (Auto-Wait) | `click`, `hover`, `doubleClick`, `setValueAsUser`, `focus`, `blur`, `pressKey`, `dispatchEvent` |
| Structure | `findChildren(tag)`, `children()`, `findDescendants(tag)` |

| Operation | Meaning on every Testing Tool |
|---|---|
| `getText()` | the DOM text (`textContent`), whitespace collapsed and trimmed. CSS doesn't change it: `text-transform`, hidden descendants and line breaks between flex items don't count. A tooltip (`setTooltipText`) isn't part of it, though its text sits in the DOM in a browser. A child in a named slot, such as a button's `prefix` or `suffix`, is a child like any other and counts, in DOM order: `new Button("Save")` with `setPrefixComponent(new Span("1."))` reads `Save1.`, since Flow puts the prefix after the button's own text; "prefix" says where the web component draws it, not where it sits in the DOM. `withText(..)` and `withTextContaining(..)` match this text on every Testing Tool, Playwright included ([#283](https://github.com/parttio/unified-testing-tool/issues/283)); to find a button by its own text without its slotted children, icon or tooltip, use `withAccessibleName(..)`. Browserless reads the same text from the server-side elements. A notification built from components reads its components' text, joined as `textContent` joins it: a `Span("Saved")` and a `Button("Undo")` read `SavedUndo` on every Testing Tool, so `withTextContaining("Saved")` finds it ([#690](https://github.com/parttio/unified-testing-tool/issues/690)). Markup set as the `innerHTML` property (Flow's `Html`, `setProperty("innerHTML", ..)`) counts as a browser renders it: `<div><b>Total</b> 42</div>` reads `Total 42` on Browserless too, text inside `<style>` and `<script>` included, as in `textContent`. The same text feeds `withText(..)`, accessible names taken from content, and the Findable View ([#691](https://github.com/parttio/unified-testing-tool/issues/691)). |
| `getVisibleText()` | the text as rendered (`innerText`); browser only |
| `getAccessibleName()` | what a screen reader announces, in [4. Locating](04-locating.md#filters)'s order: what `withAccessibleName(..)` matches. Read for Near Misses and by tests |
| `getInlineStyle(name)` | the value the inline style declares, as written (`var(--gap)`), or null |
| `findChildren(tag)` | direct light-DOM children with this tag (`*`: any), in order; text nodes don't count; never a web component's shadow DOM. `children()` is `findChildren("*")`. |
| `findDescendants(tag)` | every light-DOM element below, in document order. Web components add light DOM of their own in a browser (a text field's input and label), which Browserless doesn't have. |
| `hover()`, `doubleClick()` | a real pointer in a browser: a hover applies `:hover` and the component the pointer was on hears it leave; a double-click is a user's gesture, so a page may enter full screen on it. Browserless has no pointer and fires the events one would: `mouseover` and `mouseenter`, with `mouseout` and `mouseleave` on the component hovered before; two `click`s (`detail` 1, then 2, so `addDoubleClickListener` runs) and a `dblclick`. Every Wrapper has both ([ADR 0044](../adr/0044-hover-and-double-click-are-actions-of-every-wrapper.md), [#1137](https://github.com/parttio/unified-testing-tool/issues/1137)). A single `click()` on Browserless is a DOM `click` with `detail` 1, after the tester's usability checks, so it runs `addSingleClickListener` and not `addDoubleClickListener` ([#1155](https://github.com/parttio/unified-testing-tool/issues/1155)), and bubbles to its ancestors' click listeners ([#1168](https://github.com/parttio/unified-testing-tool/issues/1168)). Checking a checkbox, picking a radio button and turning a switch on is a click too, on every Testing Tool: the component's and its ancestors' click listeners hear it, then the value changes ([#1178](https://github.com/parttio/unified-testing-tool/issues/1178)) |
| `focus()`, `hasFocus()`, `isFullScreen()` | `focus()` moves focus to the element, a Vaadin field's own input for a field; every Wrapper has it, as a User Step `focus button “Help”`. `hasFocus()`: focus is on the element, the page's `activeElement` through shadow roots, or a web component whose own part has it (a field's input); not an element focus is merely inside. Browserless reads its own focus tracking: what `focus()`, a click or typing, or the application's `focus()` last focused. `isFullScreen()`: the element is the page's `fullscreenElement`, through shadow roots; browser only. Checked with `assertThat(wrapper).hasFocus()`, `isFullScreen()` and `isNotFullScreen()` ([ADR 0045](../adr/0045-focus-and-full-screen-are-checks-of-every-wrapper.md), [#1138](https://github.com/parttio/unified-testing-tool/issues/1138)) |
| `isBefore(other)`, `getBox()` | `isBefore(other)`: the element comes before `other` in the page's document order, neither inside the other; in a browser elements in shadow trees compare as their hosts, a host's shadow root before its light children; Browserless reads the server-side elements, a virtual child after its parent's children. `getBox()`: the border box (`getBoundingClientRect()`) in CSS pixels from the Viewport's top left, read once; browser only. Checked with `assertThat(wrapper).isBefore(other)` and `isPlacedAt(other, left, top, width, height)`, the box at fractions of `other`'s, its left, top, width and height each within 1.5 px ([ADR 0049](../adr/0049-where-a-component-is-its-order-on-every-testing-tool-its-box-in-a-browser.md), [#1136](https://github.com/parttio/unified-testing-tool/issues/1136)) |
| `setValueAsUser` on a native `<input>` | sets the value and fires `input` and `change`, for Flow's `Input` and a bare `Element("input")` |
| `setValueAsUser` on a text input, number field or date picker | the value arrives as a user's does: the field's `setModelValue(.., fromClient)` runs with `fromClient` true, which an application's own field may override. Browserless sends it as the element's property update from the client (a number as the browser's text, a date as its ISO value), after the tester's checks; a field that doesn't synchronize its value only shows it, as in a browser |

Browserless acts on the server-side element and component, firing events as from the browser. Browser Testing Tools act on the DOM. **Limitation:** on Browserless a property is the server-side value; it equals the browser value only for properties Flow synchronises.

## Custom and add-on components

### Identifying the component

`@UnifiedComponent(Rating.class)`: the Flow class for Browserless; the tag for browsers is read from its `@Tag`. Add `tag = "…"` only for `Composite`-based components.

A component built from a common one (`MetricCard extends VerticalLayout`) has that one's tag: a browser can't tell it apart by class. `selector` adds what tells it apart, applied by every Testing Tool:

```java
@UnifiedComponent(value = MetricCard.class, selector = ".metric-card")
public interface UnifiedMetricCard extends UnifiedWrapper, CommonFilters<UnifiedMetricCard>,
        TextFilter<UnifiedMetricCard> { … }
```

`selector` is a compound CSS selector of `.class`, `#id`, `[attribute="value"]` and `[theme~="value"]`, without spaces. Wrapper interfaces must be public, and so must the classes they are nested in.

### Per-tool overrides

When the Unified Element is not enough (canvas, overlays, content written by client-side JavaScript, which Browserless doesn't run):

```java
@UnifiedComponent(value = Badge.class,
        overrides = @ToolImplementation(tool = TestingTool.BROWSERLESS, value = UnifiedBadgeBrowserless.class))
public interface UnifiedBadge extends UnifiedWrapper, CommonFilters<UnifiedBadge> {
    default int getCount() { return Integer.parseInt(element().getText().split(" ")[0]); }  // "3 new"
}

public interface UnifiedBadgeBrowserless extends UnifiedBadge {
    @Override
    default int getCount() { return unwrap(Badge.class).getCount(); }   // Escape Hatch: the Java component
}
```

| Rule | Detail |
|---|---|
| Shape | an **interface extending the wrapper**; it redefines only the methods that need the tool's own API, the rest is inherited |
| When used | on that Testing Tool, the wrapper returned by `find(..)` implements the override (`instanceof UnifiedBadgeBrowserless`) |
| Wrong shape | a class, or an interface not extending the wrapper: fails at the first `find(..)` with a message |

Implemented; demo: `demo.addon` (component) and `demo.addon.testing` (wrappers, in the main jar).

### Templates

A Wrapper for a [Template](04-locating.md#templates) extends the `TemplateScope` mixin. It is then a Scope whose lookups search the Template's shadow root and light DOM:

```java
@UnifiedComponent(SearchBar.class)                  // SearchBar extends LitTemplate, @Tag("search-bar")
public interface UnifiedSearchBar extends UnifiedWrapper, CommonFilters<UnifiedSearchBar>, TemplateScope {
}

page.find(UnifiedSearchBar.class).find(UnifiedButton.class).withId("new").click();
```

Without a Wrapper, `findTemplate(SearchBar.class)` on any Scope does the same.

### Custom filters

Default methods on the Wrapper, returning the Wrapper, built from `withProperty`, `withAttribute` or `where(Predicate<UnifiedElement>)`:

```java
@UnifiedComponent(Rating.class)
public interface UnifiedRating extends UnifiedWrapper, CommonFilters<UnifiedRating>, LabelFilter<UnifiedRating> {
    default UnifiedRating withValue(int stars) {
        return where(e -> Integer.valueOf(stars).equals(e.getPropertyInteger("value")));
    }
}
```

A custom filter reads as itself in User Steps and failures (`dialog with header title “Edit person”`, `Did you mean find(UnifiedDialog.class).withHeaderTitle("Edit person")`), not as `where(..)`. A `where(..)` the test calls directly is opaque: it shows as a gap line in the reports ([12. Readable tests](12-readable-tests.md#user-steps)).

### In the reports

Every action of an add-on Wrapper is a User Step ([12. Readable tests](12-readable-tests.md#user-steps)). Its wording comes from the Wrapper:

| Part | Default | Override |
|---|---|---|
| Component kind | the Wrapper's name in words, without `Unified` (`UnifiedRating` → “rating”) | `@UnifiedComponent(value = Rating.class, kind = "star rating")` |
| Verb | the core verb table (`click`, `setValue` → “fill”, …), else the method name in words (`setRating(4)` → `set rating rating “Food” with “4”`) | `@UserStepVerb("rate")` on the method: `rate star rating “Food” with “4”`; `{value}` places the arguments: `@UserStepVerb("give {value} stars to")` reads `give “4” stars to star rating “Food”` |

### Three ways to test an add-on

| Effort | How | When |
|---|---|---|
| none | `page.findComponent(Rating.class)`: shared filters + Unified Element | any add-on, today |
| low (recommended) | wrapper interface **in the add-on's own jar**, Unified API as `optional` dependency | add-on authors; works with single-module Vaadin Directory add-ons |
| shared | community bundle (e.g. `unified-addons`) | popular add-ons without their own wrapper |

The Core Set is built with this same mechanism, with overrides where needed.

## Requirements on Testing Tool adapters

- Implement every Unified Element operation with the same meaning.
- Implement Wrapper interfaces and their filter mixins at runtime (`InvocationHandler.invokeDefault`) and honour `@ToolImplementation` overrides.
- Expose the accessible name through the Unified Element (`getAccessibleName()`).
- Read the tag from `@Tag` unless `@UnifiedComponent.tag` is set.
