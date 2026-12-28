# Working with components

Once [found](finding-components.md), a Wrapper acts like a user: it finds its component, waits until exactly one is there, visible and enabled, acts, then waits until the server has answered (Auto-Wait). Every action is reported as a User Step, such as `fill text field “Name” with “Alice”` ([Reading reports and failures](reports-and-failures.md)). Spec: [6. Wrappers](../spec/06-wrappers.md).

Every Wrapper has:

| Method | Does |
|---|---|
| `isVisible()`, `isEnabled()` | waits until exactly one component matches, then reads its state once; a missing component fails after the timeout, it doesn't read `false`. To check that a component is gone, use `assertThat(wrapper).doesNotExist()`, or `isHidden()` for one still on the page ([Assertions and waiting](assertions-and-waiting.md)) |
| `hover()`, `doubleClick()` | rests the pointer on the component, or double-clicks it, as a user does; Auto-Wait. The User Steps read `hover span “simmer”` and `double-click heading “Lentil soup”` (below) |
| `focus()` | moves focus to the component, as a user tabbing to it; Auto-Wait. The User Step reads `focus button “Add a note”`. Check where focus is with `assertThat(wrapper).hasFocus()` (below) |
| `withTimeout(Duration)` | the same Wrapper with its own timeout |
| `element()` | the [Unified Element](../spec/06-wrappers.md#unified-element) underneath: text, properties, attributes, `click()`, `pressKey(..)` |
| `unwrap(..)`, `tryUnwrap(..)` | the Testing Tool's own object ([Escape Hatch](tool-specific.md)) |

## Hover and double-click

What shows while the pointer rests on a component shows on `hover()`, and goes when the pointer moves on, to another component:

```java
--8<-- "unified-test-demo/src/test/java/demo/PointerTest.java:hover"
```

`doubleClick()` is a real double-click in a browser, a user's gesture, so a page may enter full screen on it:

```java
--8<-- "unified-test-demo/src/test/java/demo/PointerTest.java:doubleClick"
```

Browserless has no pointer: it fires the events a browser would, so the application's listeners run (`addEventListener("mouseenter", ..)`, `addDoubleClickListener`), but CSS `:hover` and a web component's own hover, such as a Tooltip's, don't. A single `click()` runs `addSingleClickListener` and not `addDoubleClickListener` on every Testing Tool, as a browser tells them apart. A click bubbles on every Testing Tool too: a click listener on a layout or a card runs when the user clicks a word or a button inside it. Checking a checkbox, picking a radio button and turning a switch on are clicks, which their own and their ancestors' click listeners hear.

## Focus and full screen

`assertThat(wrapper).hasFocus()` checks that focus is on the component, where the keyboard types: the focused element, or a field whose own input has it. A component focus is merely inside, such as a dialog around a focused button, doesn't count:

```java
--8<-- "unified-test-demo/src/test/java/demo/FocusAndFullScreenTest.java:hasFocus"
```

Browserless has no browser focus: it checks what it last focused itself, by `focus()`, a click or typing, or what the application focused with `focus()`. Tab moving focus, and a page's own script moving it, are browser-only.

`isFullScreen()` and `isNotFullScreen()` check that the component is, or isn't, the page's full screen: the element the page called `requestFullscreen()` on, not one inside it. A browser lets a page enter full screen only on a user's gesture, such as a [double-click](#hover-and-double-click). A `click()` on Selenium is TestBench's JavaScript click, no gesture, so a page can't enter full screen on it there. They need a real browser (`@RequiresBrowser`):

```java
--8<-- "unified-test-demo/src/test/java/demo/FocusAndFullScreenTest.java:isFullScreen"
```

## Where a component is

`assertThat(wrapper).isBefore(other)` checks that the component comes before another in the page's document order, neither inside the other. It works on every Testing Tool: Browserless reads the order of the server-side components. The User Step reads `see paragraph (id “ingredients”) before paragraph (id “method”)`:

```java
--8<-- "unified-test-demo/src/test/java/demo/WhereItIsTest.java:isBefore"
```

`isPlacedAt(other, left, top, width, height)` checks that the component's box is at these fractions of another's, each edge and size give or take a pixel and a half: a box drawn over a picture, a map or a video, which must land where it means at any size. `element().getBox()` reads where a component is drawn, in CSS pixels from the top left of the Viewport, once: to compare a size before and after, or a shape. Both need a real browser (`@RequiresBrowser`): Browserless lays nothing out.

```java
--8<-- "unified-test-demo/src/test/java/demo/WhereItIsTest.java:isPlacedAt"
```

## Text fields

```java
--8<-- "unified-test-demo/src/test/java/demo/GuideExamples.java:textFields"
```

`UnifiedTextArea`, `UnifiedEmailField` and `UnifiedPasswordField` work the same way: they share the text-value
contract (`setValue`, `clear`, `getValue`, the label, helper text and validation getters) and the same checks.

```java
--8<-- "unified-test-demo/src/test/java/demo/SignUpTest.java:signsUp"
```

Whether an email address is well formed is the field's validation: `isInvalid()` and `hasErrorMessage(..)` read it
as they do on any field. What is typed into a password field reads `••••` in the User Steps, and a failed check on it
shows `“••••”` for its values, expected and found: `Expected password field “Password” to have value “••••”`.
Its label, error message, helper text, element text and CSS values are the application's, and read as they are, as
does a key that types no character: `press “Enter” on password field “Password”`. A key that types one, `a` or
`Shift+A`, reads `••••`.

A plain `<input>` a user types into, such as Flow's `Input`, is a `UnifiedNativeInput`: a Wrapper of its own, since it has none of a Vaadin field's helper text or validation ([ADR 0050](../adr/0050-a-native-input-and-a-video-are-wrappers-of-their-own.md)). It is found by its accessible name, its placeholder or its label: the `<label>`s around it or `for` its id, as `withLabel(..)` reads them on any native form field. Its User Steps read as a text field's, `fill text field “Note for the shop” with “Organic only”`, and it is listed in the Findable View with its value. A checkbox, radio button, file, range, color, password, hidden or button `<input>` is not one: no text is typed into it, and a password's would reach the reports.

```java
--8<-- "unified-test-demo/src/test/java/demo/NativeHtmlTest.java:nativeInput"
```

## Typed values

Number and date fields take and return Java types, `null` when empty:

| Wrapper | Value type |
|---|---|
| `UnifiedNumberField` | `Double` |
| `UnifiedIntegerField` | `Integer` |
| `UnifiedBigDecimalField` | `BigDecimal` |
| `UnifiedDatePicker` | `LocalDate` |
| `UnifiedDateTimePicker` | `LocalDateTime` |

```java
--8<-- "unified-test-demo/src/test/java/demo/ExpenseTest.java:fillsTheValueFields"
```

`setValue(LocalDate)` is the way to choose a date, whether the user types it or picks it in the calendar: the
calendar is the date picker's own business, tested in Vaadin. It also works on a picker whose field
is hidden, such as a week picker the application opens from a badge of its own, as long as its calendar is open:
the date is set as a pick sets it, and the calendar closes. A hidden picker whose calendar is closed can't be set,
as the user can't reach it. Browserless sees no CSS, so there the field counts as visible.

```java
--8<-- "unified-test-demo/src/test/java/demo/WeekPickerTest.java:picksAWeekFromTheOpenCalendar"
```

To check how the field handles text it can't parse, type it:

```java
--8<-- "unified-test-demo/src/test/java/demo/GuideExamples.java:unparsableText"
```

Text is typed as it is, and Browserless parses only ISO dates while a browser parses the field's locale format, so
`"2026-07-01"` is bad input in a browser. For incomplete input, a date the field can parse with no time, give the
date as a `LocalDate`: `typeText(LocalDate, String)` types it in the field's own format, on every
Testing Tool and in every locale.

```java
--8<-- "unified-test-demo/src/test/java/demo/ExpenseTest.java:typesADateWithoutATime"
```

## Checkbox

```java
--8<-- "unified-test-demo/src/test/java/demo/PreferencesTest.java:savesTypedValues"
```

`check()` and `uncheck()` do nothing when the checkbox is already in that state; `setChecked(boolean)` does either. `click()` toggles it, as a user's click does, on every Testing Tool; prefer it to `element().click()`, which in a browser misses a checkbox wider than its box and label. Assertions: `isChecked()`, `isNotChecked()`, `isIndeterminate()`.

An option of a `CheckboxGroup` is a `UnifiedCheckbox` too, found by its label. Checking it changes the group's value:

```java
--8<-- "unified-test-demo/src/test/java/demo/CheckboxGroupTest.java:checksOptions"
```

## Selection: ComboBox, RadioButtonGroup, MultiSelectComboBox

Items are named by the **label the user sees** (the item label generator's result), not by the Java object:

```java
--8<-- "unified-test-demo/src/test/java/demo/OrderTest.java:selectsByVisibleLabel"
```

| | `UnifiedComboBox`, `UnifiedRadioButtonGroup` | `UnifiedMultiSelectComboBox` |
|---|---|---|
| select | `selectItem("Germany")` | `selectItems("Olives", "Cheese")` |
| deselect | `clear()` | `deselectItems("Olives")`, `clear()` |
| read | `getSelectedItem()`, `getItems()` | `getSelectedItems()`, `getItems()` |
| assert | `hasSelectedItem(..)`, `hasNoSelectedItem()`, `hasItems(..)` | `hasSelectedItems(..)`, `hasNoSelectedItems()`, `hasItems(..)` |

`getSelectedItems()` lists a multi-select combo box's items in the order the user picked them, as its chips show them, on every Testing Tool: picking `Olives`, then `Cheese` reads `[Olives, Cheese]`. `hasSelectedItems(..)` takes them in any order.

Selecting an item that doesn't exist fails with the list of items there are, e.g. `… [Finland, Germany, France]`.

### Typing into a combo box

`typeText(..)` types a text and leaves the field, as a user does to enter a value the combo box doesn't list. The application's `CustomValueSetEvent` listener runs:

```java
--8<-- "unified-test-demo/src/test/java/demo/ComboBoxTypingTest.java:typesACustomValue"
```

A text that names an item, in any case, picks the item instead, and an empty text empties the combo box. When the combo box doesn't allow custom values and has no such item, the test fails and says so. To pick an item, prefer `selectItem(..)`.

`typeFilter(..)` types a text and stays in the field: the drop-down is open with the items the text finds, and nothing is chosen yet. Use it for a combo box that loads its items by what was typed, here from the fourth character on:

```java
--8<-- "unified-test-demo/src/test/java/demo/ComboBoxTypingTest.java:typesAFilter"
```

An action on another component, a hover included, leaves the combo box first, as a user's click does: it takes the text as `typeText(..)` does, or drops it when it doesn't allow custom values. `pressKey("Enter")` on the combo box commits the text, and `pressKey("Escape")` drops it; for a text that names an item, the first Escape only takes the highlight off the item, and a second one drops the text.

### Select

A Flow `Select`, a drop-down without text input, is a `UnifiedSelect`, with the same methods and checks as a `UnifiedComboBox`:

```java
--8<-- "unified-test-demo/src/test/java/demo/SelectTest.java:picksAnItem"
```

- An item's label is the one the select shows once it is picked: the item label generator's result, else the text of the item, also when a renderer draws it.
- `clear()` picks the empty selection item, whatever its caption, so it needs `setEmptySelectionAllowed(true)`. That item is not one of `getItems()`, and `hasNoSelectedItem()` holds while it is selected.
- Picking a disabled item, or any item of a read-only select, fails on every Testing Tool, as a user can't.

## Custom fields

An application's own field built from other fields, a `CustomField`, is a `UnifiedCustomField`. `withLabel(..)` matches the custom field's own label, and `find(..)` on it reaches the fields inside it, which often have no label of their own:

```java
--8<-- "unified-test-demo/src/test/java/demo/CustomFieldTest.java:setsTheDateInsideALabelledCustomField"
```

Setting a field inside it updates the custom field's value as a user's change does, on every Testing Tool. `UnifiedCustomField` has no value of its own to set or read: use the fields inside it. It has the getters every field has (`getLabel()`, `getHelperText()`, `isInvalid()`, `getErrorMessage()`, `isRequired()`) and their assertions (`hasLabel(..)`, `isValid()`, `isInvalid()`, `hasErrorMessage(..)`, `isRequired()`).

Some custom fields, often an add-on's, have no label of their own and put it on the field inside them. `withLabel(..)` finds such a custom field by that label when exactly one visible field is inside it. With several, look up the inner field instead. A custom field with a tag of its own (`@Tag`) is found with `findComponent(..)` and its class, not as a `UnifiedCustomField`:

```java
--8<-- "unified-test-demo/src/test/java/demo/InnerFieldLabelTest.java:findsAnAddonFieldByItsInnerLabel"
```

`find(UnifiedDatePicker.class).withLabel("Date of report")` doesn't reach up to the custom field's label: it matches the date picker's own label. When it finds nothing, the failure names the custom field with that label and suggests `find(UnifiedCustomField.class).withLabel("Date of report")`.

## Buttons and menus

```java
--8<-- "unified-test-demo/src/test/java/demo/GuideExamples.java:buttons"
```

A plain `<button>`, such as Flow's `NativeButton`, is a `UnifiedNativeButton`: a Wrapper of its own, since it has none of a `<vaadin-button>`'s prefix, suffix or theme ([ADR 0043](../adr/0043-the-unified-report-is-tested-with-the-unified-api-from-a-module-of-its-own.md)). Its User Steps read as any button's, `click button “Add oats”`:

```java
--8<-- "unified-test-demo/src/test/java/demo/NativeHtmlTest.java:nativeButton"
```

A MenuBar opens its sub-menus as a user does: give the path of item names.

```java
--8<-- "unified-test-demo/src/test/java/demo/ExpenseTest.java:clicksNestedMenuItems"
```

An icon-only item is named by its `aria-label`. `assertThat(menu).hasItems(..)` checks the top-level items and
`hasItems(List.of("File", "Export"), ..)` those of a sub-menu; `hasItem(..)`, `hasItemEnabled(..)` and
`hasItemDisabled(..)` take a path like `clickItem(..)` and check that the user sees the item, and whether they can
click it:

```java
--8<-- "unified-test-demo/src/test/java/demo/ItemNameTest.java:assertsWhetherAMenuItemIsEnabled"
```

`getItems(..)` and `isItemEnabled(..)` read the same now, without waiting.

A menu bar too narrow for its items, as on a phone, moves the trailing ones into its overflow menu,
"More options". They are still its items: `getItems()` lists them, never the overflow button, the same on every
Testing Tool. In a browser, `assertThat(menu).hasOverflowItems(..)` checks which moved, in order, and
`hasNoOverflowItems()` that they all fit; `getOverflowItems()` reads them now:

```java
--8<-- "unified-test-demo/src/test/java/demo/MenuBarOverflowTest.java:overflowItems"
```

The API works on what the user sees: in a browser, `clickItem("Print")` on an item that moved fails at once, since
the user doesn't see it on the menu bar, and says to open the overflow menu. `unfoldingOverflow()` is how a test says
it does: `menu.unfoldingOverflow().clickItem("Print")` opens "More options" first for an item that moved, and clicks it
where it is otherwise, so the same line works at every [Viewport](configuration.md#viewports). It has `isItemEnabled(..)`
too:

```java
--8<-- "unified-test-demo/src/test/java/demo/MenuBarOverflowTest.java:clicksAnOverflowedItem"
```

Only a browser lays the menu bar out: on Browserless nothing moves, `clickItem(..)` reaches every item, and the overflow
checks fail asking for `@RequiresBrowser`.

## Links

`UnifiedLink` finds a `RouterLink`, an `Anchor`, or any other `<a>`: by its text, its accessible name, or where it
goes with `withHref(..)`. `click()` follows the link as a user's click does and waits for the new page:

```java
--8<-- "unified-test-demo/src/test/java/demo/LinkTest.java:followsALink"
```

In a browser the click is a real click on the `<a>`. Browserless has no browser: a link to a route of the
application navigates to that route. A link out of the application (another host, a servlet path such as
`/logout`, a download) or one that opens another window (`target="_blank"`) fails on Browserless, saying the test
needs `@RequiresBrowser`. A disabled link fails the click, as a disabled button does. The User Steps read
`click link “Profile”`, then `open “profile”` when the click navigated.

`getHref()` and `assertThat(link).hasHref(..)` read the `href` as the application set it, the same on every Testing
Tool: `profile` for a `RouterLink` to the profile view, not the absolute URL a browser resolves it to.

```java
--8<-- "unified-test-demo/src/test/java/demo/LinkTest.java:readsALink"
```

A link is a Scope: a link made of parts, such as a menu item with its count or a card with a number
and a title, is looked in as a section or a list is. The User Steps name the link: `see span “12” (class name
“count”) in link “People 12”`.

```java
--8<-- "unified-test-demo/src/test/java/demo/LinkPartsTest.java:looksInsideALink"
```

## App layout

`UnifiedAppLayout` is an `AppLayout`, the application's frame. On a narrow [Viewport](configuration.md#viewports) its
drawer becomes an overlay over the content, closed until the user opens it. `assertThat(layout)` checks
`isOverlay()` or `isNotOverlay()`, and `isDrawerOpened()` or `isDrawerClosed()`:

```java
--8<-- "unified-test-demo/src/test/java/demo/AppLayoutTest.java:drawerIsAnOverlay"
```

`openDrawer()`, `closeDrawer()` and `toggleDrawer()` use the layout's `DrawerToggle`, as a user does; an opened
overlay drawer covers the toggle, so it is closed with Escape. `openDrawer()` and `closeDrawer()` do nothing when the
drawer already is so, and a layout without a `DrawerToggle` fails them:

```java
--8<-- "unified-test-demo/src/test/java/demo/AppLayoutTest.java:opensTheDrawer"
```

To check the toggle itself, that a user sees it, that it is named and that the keyboard reaches it, find it as a
`UnifiedDrawerToggle`, a Wrapper of its own: a `<vaadin-drawer-toggle>` is not a `UnifiedButton`. Its accessible name
is the web component's, "Toggle navigation panel", unless the application gives it an `aria-label`. A click, or Enter
or Space pressed on it, opens or closes the drawer, and reads as a User Step, `press “Enter” on drawer toggle “Toggle
navigation panel”`:

```java
--8<-- "unified-test-demo/src/test/java/demo/AppLayoutTest.java:drawerToggle"
```

Browserless reads the drawer as the server has it, and opens and closes it as the browser would tell the server.
Whether it is an overlay is up to the browser: on Browserless, `isOverlay()` fails asking for `@RequiresBrowser`. The
[Findable View](finding-components.md) lists the layout with `(overlay)` and `(drawer closed)`, and its drawer toggle by its name.

## Side navigation

`UnifiedSideNavItem` finds an item of a `SideNav` by its label, the item's own text: `withLabel("Orders")`, or by
where it goes with `withPath(..)`. `click()` clicks it as a user does. An item with a path is followed as
[`UnifiedLink.click()`](#links) follows a link, and waits for the new page:

```java
--8<-- "unified-test-demo/src/test/java/demo/SideNavTest.java:clicksASideNavItem"
```

An item is a [Scope](finding-components.md#scopes) for its child items, and `UnifiedSideNav`, found by the label
above its items, is one for its items. Either tells apart two items of the same label. A click on a nested item first
expands the collapsed items it is in, by their toggle buttons, as a user does:

```java
--8<-- "unified-test-demo/src/test/java/demo/SideNavTest.java:clicksANestedItem"
```

An item without a path expands or collapses its child items when clicked, as in a browser; `expand()` and
`collapse()` use its toggle button and do nothing when it is already so. On Browserless, an item whose path leaves the
application, or opens another window, fails the click, saying the test needs `@RequiresBrowser`. The User Steps read
`click side nav item “Users” in side nav item “Admin”`, then `open “shop/admin/users”`.

`assertThat(item)` checks `isCurrent()` (the page the user is on), `isExpanded()`, `isCollapsed()`, `hasPath(..)`
and `hasItems(..)`; `getPath()` reads the path as the application set it, the same on every Testing Tool. As in a
browser, opening a page expands the items holding its item on every Testing Tool, and the item itself when it has
child items. The [Findable View](finding-components.md) lists each item, with `(current)` and `(collapsed)`, and a
nested item in a collapsed one as `(hidden)`.

## Tabs and Details

```java
--8<-- "unified-test-demo/src/test/java/demo/GuideExamples.java:tabsAndDetails"
```

A tab holding a `RouterLink` is named by the link's text.

An accordion's panel is a `UnifiedAccordionPanel`, not a `UnifiedDetails`, though Flow's `AccordionPanel` extends
`Details`: a user sees an accordion, and a browser finds a panel by its own tag. `open()` clicks its summary, so the
accordion closes the panel that was open. The [Findable View](finding-components.md) lists each panel as
`accordion panel “Lodging”`, with `(opened)` for the open one.

What is inside a closed details or accordion panel is hidden, as a user sees it, so open the panel before using a
field in it: `setValue(..)` on a field in a closed panel waits, then fails. *(unreleased on Browserless, where it
passed)*

A `Tabs` used as a navigation menu, with a `RouterLink` or an `Anchor` in each tab, navigates: `selectTab` follows
the tab's link, as a user's click on the tab does and as [`UnifiedLink.click()`](#links) does, then waits for the new
page:

```java
--8<-- "unified-test-demo/src/test/java/demo/MenuTest.java:followsATabsLink"
```

A tab that navigated isn't checked for its selection: the tabs may be gone, or rendered again by the new view. A
tab without a link is selected and checked, as before. On Browserless, a tab whose link leaves the application
fails, saying the test needs `@RequiresBrowser`. The User Steps read `select tab “Profile” in tabs`, then
`open “profile”`.

## Dialogs and notifications

Only open dialogs and notifications are found. A dialog is a [Scope](finding-components.md#scopes):

```java
--8<-- "unified-test-demo/src/test/java/demo/GuideExamples.java:overlays"
```

When several notifications can be open at once, filter by text: an unfiltered `find(UnifiedNotification.class)` fails with "found 2".

`assertThat(dialog).isClosed()` and `assertThat(notification).isClosed()` wait until no dialog or notification the lookup matches is open, and fail naming the open ones ([Check that a dialog or notification closed](assertions-and-waiting.md#check-that-a-dialog-or-notification-closed)). A notification's duration runs in the browser: on Browserless a notification stays open until the application closes it.

A `ConfirmDialog` is a `UnifiedConfirmDialog`, found by `withHeaderTitle(..)`, or by its message with `withTextContaining(..)`, a part of it whatever its case and spacing, or `withTextMatching(..)`, a regular expression for the whole message, as a [text filter](finding-components.md) takes them. `confirm()`, `reject()` and `cancel()` press the button of that role, whatever text the application or its translation gave it, and wait for the server; the User Step reads `confirm “Delete order?”`, naming the dialog by its header, or its message when it has none, its whitespace normalised:

```java
--8<-- "unified-test-demo/src/test/java/demo/ConfirmDialogTest.java:confirms"
```

`reject()` or `cancel()` on a dialog that doesn't show that button fails, listing the buttons it has. `getHeaderTitle()`, `getText()`, `getConfirmText()`, `getRejectText()` and `getCancelText()` read what the user sees (null for a button the dialog doesn't show); `hasText(..)`, `hasTextContaining(..)` and `hasTextMatching(..)` check the message. `close()` presses Escape, which fires the dialog's cancel event, as in a browser.

While the dialog is open, its buttons are buttons too, on every Testing Tool: `page.find(UnifiedButton.class).withText("Save")` finds its Save button, and clicking it fires the confirm event and closes the dialog, as `confirm()` does. A Reject or Cancel button the dialog doesn't show is not found, and a closed dialog's buttons are not found. The dialog's own buttons are not listed in the Findable View, which lists the dialog; a button the application set with `setConfirmButton(..)` is listed like any other button.

## Login

A `LoginOverlay` or a `LoginForm` is a `UnifiedLogin`. There is normally one per page, so `page.find(UnifiedLogin.class)` needs no filter; `withTitle(..)` filters by an overlay's title. An overlay is found while it is open. `login(username, password)` signs in as a user does and waits for the server, or for the page a form post opened; the User Step reads `sign in as “barista@vaadin.com” in login`:

```java
--8<-- "unified-test-demo/src/test/java/demo/LoginTest.java:signsIn"
```

The password is never written: not in the User Steps, the reports or a failure. It isn't searched for in other texts, so a user whose password is its user name stays readable (`admin` / `admin` reads `sign in as “admin” in login`); to mask a value everywhere, use `page.secret(..)` ([Secret values](structuring-a-scenario.md#secret-values)). In a browser, `login(..)` types into the form's fields and presses its submit button, which also posts a form with an `action` (Spring Security's `/login`). On Browserless, it fires the component's `LoginEvent`, which the application's listener handles; a component with an `action` fails there, as Browserless can't submit a form post: give that test `@RequiresBrowser`, or sign in with [`@WithMockUser`](navigation-and-users.md) when the test isn't about the login itself.

`forgotPassword()` presses "Forgot password" (the `ForgotPasswordEvent`), and fails when the application hid that button. `isOpen()`, `isError()`, `isEnabled()`, `isForgotPasswordButtonVisible()`, `getTitle()` and `getDescription()` read the same on every Testing Tool (a form is open while it is on the page, and has no title or description); `assertThat(login)` checks `isOpen()`, `isClosed()`, `hasError()`, `hasNoError()` and `hasTitle(..)`.

## Upload

`upload` returns once the server has received the file:

```java
--8<-- "unified-test-demo/src/test/java/demo/ExpenseTest.java:uploadsAFile"
```

## Video

A plain `<video>` is a `UnifiedVideo`, found by its accessible name, id or test id ([ADR 0050](../adr/0050-a-native-input-and-a-video-are-wrappers-of-their-own.md)). `getSource()` reads what it plays, as the page gave it, on every Testing Tool. What only a playing browser knows needs a real browser (`@RequiresBrowser`), as Browserless plays no media: `assertThat(video).isLoaded()` waits until the browser knows its length and size, so that it can play; `getDuration()`, `getCurrentTime()`, `isPaused()` and `isSeeking()` read it once; `seek(seconds)` moves it, as dragging its position does, and reads `seek to “0.6” s in video “How to cook lentils”`.

```java
--8<-- "unified-test-demo/src/test/java/demo/NativeHtmlTest.java:video"
```

## Image

An `<img>`, such as Flow's `Image`, is a `UnifiedImage`, found by its accessible name: its `alt`, unless an `aria-label` names it. `getSource()` reads its address, as the page gave it. The [Findable View](finding-components.md) lists the images that have a name, but not one inside a link or button it names.

```java
--8<-- "unified-test-demo/src/test/java/demo/NativeHtmlTest.java:image"
```

## Chat

An app built on Vaadin's AI components has a `MessageInput` and a `MessageList`. `send` types the text and submits it as a user does; the reply is checked with an assertion, which waits for it:

```java
--8<-- "unified-test-demo/src/test/java/demo/ChatTest.java:sendsAMessage"
```

A message's text is the text the application gave it: with Markdown on, the Markdown source (`**Pancakes**`), not the rendered text, so that it reads the same on every Testing Tool. `getMessages()` gives each message's user name and text, `getMessageTexts()` the texts only. `hasMessageTexts(..)` checks every message, in order; `isEmpty()` checks there are none.

One message is a lazy lookup, as a [grid row](grid.md) is: `message(i)` by its index among all messages, from 0, or `message()` narrowed by `withUserName(..)`, `withText(..)`, `withTextContaining(..)` and `withTextMatching(..)` (a regular expression for the whole text, as a [text filter](finding-components.md) takes it), with `last()` taking the last of the matches so far. Its checks wait for a reply that comes later: `chat.describe()` lists the first 20 messages with the lookup that finds each.

```java
--8<-- "unified-test-demo/src/test/java/demo/ChatTest.java:checksOneMessage"
```

`hasText(..)`, `hasTextContaining(..)`, `hasTextMatching(..)` and `hasUserName(..)` need exactly one matching message, `exists()`, `doesNotExist()` and `hasCount(n)` count them. Use `hasMessageContaining(..)` when any message will do, and `message()` for a message at a position, from someone, the last one, or none.

## Keyboard and DOM events

```java
--8<-- "unified-test-demo/src/test/java/demo/GuideExamples.java:keysAndEvents"
```

```java
--8<-- "unified-test-demo/src/test/java/demo/KeyboardTest.java:escapeOnThePageClosesTheDialog"
```

On Browserless, key presses fire the server-side listeners and shortcuts; client-side behaviour such as Tab moving focus doesn't happen.

## Plain HTML and text

```java
--8<-- "unified-test-demo/src/test/java/demo/GuideExamples.java:withoutWrapper"
```

`getText()` is the DOM text, the same on every Testing Tool: CSS such as `text-transform` doesn't change it. In a browser, `element().getVisibleText()` gives the text as rendered.

A `Div`, `Span` or other plain HTML element with a click listener, such as a navigation tab or a wordmark, is clicked like a button. So is a layout, through `UnifiedContainer`:

```java
--8<-- "unified-test-demo/src/test/java/demo/ClickableHtmlTest.java:clicksADiv"

--8<-- "unified-test-demo/src/test/java/demo/ClickableHtmlTest.java:clicksAContainer"
```

`click()` reads as a User Step, `click div “Shop”`. A click on an element without a listener does nothing, as for a user.

Headings and lists have Wrappers of their own: `UnifiedHeading` is any `<h1>` to `<h6>` (`withLevel(..)`, `getLevel()`); `UnifiedList` is an `<ol>` or `<ul>` (`isOrdered()`, `getItems()`), a Scope for its `UnifiedListItem`s, each an `<li>`. Check its items with `assertThat(list)`: `hasItems(..)` all of them, in order, `hasItemsContaining(..)` a part of each, and `hasItemsMatching(..)` a regular expression for each, as `hasTextMatching(..)` takes; each item's text is read as `withText(..)` reads it, its whitespace normalised, and `hasItems()` checks a list without items. They retry, as a breadcrumb or a menu changes after a click, where `getItems()` reads once:

```java
--8<-- "unified-test-demo/src/test/java/demo/NativeHtmlTest.java:headingsAndLists"
```
