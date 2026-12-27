package com.vaadin.testing.unified.vaadin8;

import com.vaadin.testbench.TestBenchElement;
import com.vaadin.testbench.elements.GridElement;
import com.vaadin.testbench.elements.PasswordFieldElement;
import com.vaadin.testbench.elements.TextAreaElement;
import com.vaadin.testbench.elements.TextFieldElement;
import com.vaadin.testing.unified.UnifiedElement;
import com.vaadin.testing.unified.internal.BrowserQueries;
import com.vaadin.testing.unified.spi.DateTimePickerAccess;
import com.vaadin.testing.unified.spi.DetailsAccess;
import com.vaadin.testing.unified.spi.ElementIdentity;
import com.vaadin.testing.unified.spi.GridAccess;
import com.vaadin.testing.unified.spi.LoginAccess;
import com.vaadin.testing.unified.spi.MenuBarAccess;
import com.vaadin.testing.unified.spi.SelectionAccess;
import com.vaadin.testing.unified.spi.StaleElementException;
import com.vaadin.testing.unified.spi.StandInNameSource;
import com.vaadin.testing.unified.spi.TabSheetAccess;
import com.vaadin.testing.unified.spi.UploadAccess;
import com.vaadin.testing.unified.spi.UsabilityCheck;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.function.Supplier;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;

/**
 * One Vaadin 8 widget behind a Unified Element. The Wrappers read Flow's property names ({@code value},
 * {@code label}, {@code invalid}, {@code errorMessage}, {@code opened}, {@code checked}, {@code headerTitle}); each
 * is read from what the Vaadin 8 widget has in the page. A read with no Vaadin 8 counterpart fails with
 * {@link NotSupportedOnVaadin8}.
 */
final class Vaadin8Element implements UnifiedElement, UsabilityCheck, ElementIdentity, StandInNameSource {

    /** How a date and time is given to a Vaadin 8 date field's client, as TestBench's DateTimeFieldElement does. */
    private static final DateTimeFormatter ISO_DATE_TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");

    private final Vaadin8Session session;
    /** The widget's kind; null for an element found inside one ({@link #findChildren}, a grid's cell). */
    private final Kind kind;
    private final String flowTag;
    private final TestBenchElement element;
    /** The name the lookup or the facts read, and where it came from; null until one of them read it. */
    private StandInName standIn;
    /** The name the lookup that found it matched by an accessible-name filter; null when it had none. */
    private final StandInName matched;

    Vaadin8Element(Vaadin8Session session, Kind kind, String flowTag, TestBenchElement element) {
        this(session, kind, flowTag, element, null);
    }

    Vaadin8Element(Vaadin8Session session, Kind kind, String flowTag, TestBenchElement element, StandInName standIn) {
        this.session = session;
        this.kind = kind;
        this.flowTag = flowTag;
        this.element = element;
        this.standIn = standIn;
        this.matched = standIn;
    }

    TestBenchElement element() {
        return element;
    }

    Kind kind() {
        return kind;
    }

    StandInName standIn() {
        return standIn;
    }

    void standIn(StandInName name) {
        this.standIn = name;
    }

    Vaadin8Session session() {
        return session;
    }

    private <T> T on(Supplier<T> read) {
        try {
            return read.get();
        } catch (StaleElementReferenceException e) {
            throw new StaleElementException("The Vaadin 8 widget went away: " + this, e);
        }
    }

    private void act(Runnable action) {
        on(() -> {
            action.run();
            session.waitForVaadin();
            return null;
        });
    }

    private Map<?, ?> facts() {
        return on(() -> (Map<?, ?>) ((List<?>) session.js(Scripts.FACTS, List.of(element.getWrappedElement()),
                null)).get(0));
    }

    private Object js(String script, Object... args) {
        return on(() -> session.js(script, args));
    }

    private Object jsProperty(String name) {
        return js("return arguments[0][arguments[1]];", element.getWrappedElement(), name);
    }

    /**
     * The element a user types into and that carries a field's state: a date field's or a combo box's input, a
     * checkbox's; the widget itself otherwise.
     */
    private WebElement field() {
        if (kind != null && (kind.wrapsInput() || kind == Kind.CHECKBOX)) {
            List<WebElement> inputs = on(() -> element.findElements(By.tagName("input")));
            if (!inputs.isEmpty()) {
                return inputs.get(0);
            }
        }
        return element.getWrappedElement();
    }

    private NotSupportedOnVaadin8 unsupportedRead(String read) {
        return new NotSupportedOnVaadin8(read + " of " + describe(), "the Vaadin 8 widget has no counterpart for it");
    }

    String describe() {
        return kind == null ? "<" + flowTag + ">" : "a " + kind.words() + " (" + flowTag + ")";
    }

    // ---------------------------------------------------------------- reading

    @Override
    public boolean isSameElement(UnifiedElement other) {
        return other instanceof Vaadin8Element v8 && v8.element.getWrappedElement().equals(element.getWrappedElement());
    }

    /** The Flow tag the Wrapper asked for, so that reports and checks see the component type they know. */
    @Override
    public String getTag() {
        return flowTag;
    }

    @Override
    public String getText() {
        Object text = facts().get("text");
        return text == null ? "" : (String) text;
    }

    @Override
    public String getVisibleText() {
        return getText();
    }

    /**
     * What Vaadin 8 renders as the name, else a stand-in: the image icon's alt, then the tooltip, then the Name Map
     * (ADR 0034).
     */
    @Override
    public String getAccessibleName() {
        StandInName name = on(() -> session.name(facts(), element, kind));
        standIn = name;
        return name.name();
    }

    /** Where the stand-in name the lookup or the facts read came from; empty for a name Vaadin 8 renders. */
    @Override
    public Optional<String> standInNameSource() {
        StandInName name = standIn;
        return name == null || !name.isStandIn() ? Optional.empty() : Optional.ofNullable(name.sourceInWords());
    }

    /**
     * Where the stand-in name the lookup matched it by came from ({@code alt}, {@code tooltip}, {@code nameMap}),
     * for the User Step's Step Target; empty when the lookup matched no name, or one Vaadin 8 renders.
     */
    @Override
    public Optional<String> matchedNameFrom() {
        return matched == null || !matched.isStandIn() ? Optional.empty() : Optional.ofNullable(matched.nameFrom());
    }

    @Override
    public String getProperty(String name) {
        switch (name) {
            case "label":
                return (String) facts().get("label");
            case "placeholder":
                return on(() -> field().getAttribute("placeholder"));
            default:
        }
        if (kind != null && kind.isField()) {
            switch (name) {
                case "value":
                    if (kind.isText() || kind == Kind.COMBO_BOX) {
                        Object value = kind.isText() ? jsProperty("value")
                                : on(() -> field().getAttribute("value"));
                        return value == null ? "" : String.valueOf(value);
                    }
                    if (kind == Kind.DATE_PICKER || kind == Kind.DATE_TIME_PICKER) {
                        Object iso = js("return arguments[0].getISOValue ? arguments[0].getISOValue() : null;",
                                element.getWrappedElement());
                        return iso == null ? "" : String.valueOf(iso);
                    }
                    break;
                case "errorMessage":
                    return errorMessage();
                case "helperText":
                    return null; // Vaadin 8 fields have no helper text
                default:
            }
        }
        if ("text".equals(name) && (kind == Kind.BUTTON || kind == Kind.LABEL || kind == Kind.NOTIFICATION
                || kind == Kind.LINK)) {
            return getText();
        }
        if (kind == Kind.DIALOG && ("headerTitle".equals(name) || "header".equals(name))) {
            // a Window's caption is its header title; it has no header of its own
            return "headerTitle".equals(name) ? on(() -> (String) session.js(HEADER, element.getWrappedElement()))
                    : "";
        }
        if (kind == Kind.LOGIN && ("title".equals(name) || "description".equals(name) || "action".equals(name))) {
            // a Vaadin 8 LoginForm has no title or description, and posts to its own connector, not to an action
            return null;
        }
        throw unsupportedRead("The property \"" + name + "\"");
    }

    /** A window's caption, without the assistive parts. */
    private static final String HEADER = """
            const h = arguments[0].querySelector('.v-window-header');
            if (!h) return '';
            const c = h.cloneNode(true);
            c.querySelectorAll('.v-assistive-device-only').forEach(x => x.remove());
            return c.textContent.replace(/\\s+/g, ' ').trim();""";

    @Override
    public Integer getPropertyInteger(String name) {
        throw unsupportedRead("The property \"" + name + "\"");
    }

    @Override
    public Boolean getPropertyBoolean(String name) {
        switch (name) {
            case "invalid":
                return Boolean.TRUE.equals(js(INVALID, element.getWrappedElement(), field()));
            case "required":
                return "true".equals(on(() -> field().getAttribute("aria-required")))
                        || "true".equals(getAttribute("aria-required"));
            case "readonly":
                return kind != null && kind.isField() && Boolean.TRUE.equals(js(READ_ONLY,
                        element.getWrappedElement(), field()));
            case "disabled":
                return !isEnabled();
            case "checked":
                if (kind == Kind.CHECKBOX) {
                    return Boolean.TRUE.equals(js("return arguments[0].checked;", field()));
                }
                break;
            case "indeterminate":
                if (kind == Kind.CHECKBOX) {
                    return false; // a Vaadin 8 CheckBox has no third state
                }
                break;
            case "opened":
                if (kind == Kind.NOTIFICATION || kind == Kind.DIALOG || kind == Kind.LOGIN) {
                    // a Vaadin 8 notification or window is in the page only while it shows; a login form always shows
                    return Boolean.TRUE.equals(js(OPEN, element.getWrappedElement()));
                }
                if (kind == Kind.DATE_PICKER || kind == Kind.DATE_TIME_PICKER || kind == Kind.COMBO_BOX) {
                    return Boolean.TRUE.equals(js(POPUP_OPEN, kind == Kind.COMBO_BOX ? ".v-filterselect-suggestpopup"
                            : ".v-datefield-popup"));
                }
                if (kind == Kind.ACCORDION_PANEL) {
                    return on(() -> String.valueOf(element.getAttribute("class")).contains("v-accordion-item-open"));
                }
                break;
            case "noForgotPassword":
                if (kind == Kind.LOGIN) {
                    return true; // a Vaadin 8 LoginForm has no "Forgot password" button
                }
                break;
            default:
        }
        throw unsupportedRead("The property \"" + name + "\"");
    }

    /** Invalid: {@code aria-invalid} on the field, or the widget's {@code v-…-error} class. */
    private static final String INVALID = """
            const e = arguments[0], f = arguments[1];
            if (f.getAttribute('aria-invalid') === 'true' || e.getAttribute('aria-invalid') === 'true') return true;
            return [...e.classList].some(c => /^v-[a-z]+-error$/.test(c));""";

    private static final String READ_ONLY = """
            const e = arguments[0], f = arguments[1];
            return f.readOnly === true || f.hasAttribute('readonly') || e.classList.contains('v-readonly');""";

    /**
     * Shown and not on its way out. Not Selenium's {@code isDisplayed()}, which takes an overlay for hidden while it
     * is transparent: Valo fades windows and notifications in from opacity 0. A closed one stays in the page, with
     * the class {@code v-…-animate-out}, until it has faded out; one closed while it fades in stays without that class
     * until the fade in ends, and reads as open until then.
     */
    private static final String OPEN = """
            const e = arguments[0];
            return e.getClientRects().length > 0 && getComputedStyle(e).visibility !== 'hidden'
              && ![...e.classList].some(c => c.endsWith('-animate-out'));""";

    /** Whether a popup of the selector is shown: Vaadin 8 has one at a time, at the page's end. */
    private static final String POPUP_OPEN = """
            return [...document.querySelectorAll(arguments[0])].some(p => p.style.visibility !== 'hidden'
              && p.getBoundingClientRect().height > 0);""";

    /**
     * Vaadin 8 shows a component's error only in a tooltip, on hover: the field itself carries just
     * {@code aria-invalid}. The message is read from the tooltip without hovering ({@link Scripts#TOOLTIPS}).
     */
    private String errorMessage() {
        if (!Boolean.TRUE.equals(getPropertyBoolean("invalid"))) {
            return "";
        }
        return on(() -> session.tooltip(element).error());
    }

    @Override
    public String getAttribute(String name) {
        return on(() -> session.attribute(kind, element, name));
    }

    @Override
    public String getCssValue(String property) {
        return on(() -> element.getCssValue(property));
    }

    @Override
    public String getInlineStyle(String name) {
        return on(() -> (String) session.js("return arguments[0].style.getPropertyValue(arguments[1]) || null;",
                element.getWrappedElement(), name));
    }

    @Override
    public boolean isVisible() {
        return on(element::isDisplayed);
    }

    @Override
    public boolean isEnabled() {
        return on(() -> Boolean.TRUE.equals(session.js(ENABLED, element.getWrappedElement())));
    }

    /** Not disabled: no {@code v-disabled} class, {@code aria-disabled} or {@code disabled}, on it or around it. */
    private static final String ENABLED = """
            const e = arguments[0];
            if (e.disabled || e.getAttribute('aria-disabled') === 'true') return false;
            return !e.closest('.v-disabled');""";

    @Override
    public boolean isVisibleAndEnabled() {
        return isVisible() && isEnabled();
    }

    /** Focus on the widget, or on the input it wraps, which {@link #focus()} focuses. */
    @Override
    public boolean hasFocus() {
        return Boolean.TRUE.equals(js("return (" + BrowserQueries.HAS_FOCUS + ")(arguments[0]);", field()));
    }

    @Override
    public boolean isFullScreen() {
        return Boolean.TRUE.equals(js("return (" + BrowserQueries.IS_FULL_SCREEN + ")(arguments[0]);",
                element.getWrappedElement()));
    }

    @Override
    public com.vaadin.testing.unified.Box getBox() {
        return BrowserQueries.box(js("return (" + BrowserQueries.BOX + ")(arguments[0]);", element.getWrappedElement()));
    }

    @Override
    public boolean isBefore(UnifiedElement other) {
        if (!(other instanceof Vaadin8Element v8)) {
            throw new IllegalArgumentException("Not an element of the Vaadin 8 Testing Tool: " + other);
        }
        return Boolean.TRUE.equals(js("return (" + BrowserQueries.IS_BEFORE + ")(arguments[0], arguments[1]);",
                element.getWrappedElement(), v8.element.getWrappedElement()));
    }

    @Override
    public List<UnifiedElement> findChildren(String tag) {
        return on(() -> element.findElements(By.xpath("./*")).stream()
                .filter(e -> "*".equals(tag) || e.getTagName().equalsIgnoreCase(tag))
                .<UnifiedElement>map(e -> new Vaadin8Element(session, null, e.getTagName(), session.wrap(e)))
                .toList());
    }

    @Override
    public List<UnifiedElement> findDescendants(String tag) {
        return on(() -> element.findElements(By.cssSelector(tag)).stream()
                .<UnifiedElement>map(e -> new Vaadin8Element(session, null, e.getTagName(), session.wrap(e)))
                .toList());
    }

    // ---------------------------------------------------------------- acting, each followed by waitForVaadin

    @Override
    public void setProperty(String name, Object value) {
        throw new NotSupportedOnVaadin8("Setting the property \"" + name + "\" of " + describe(),
                "the Vaadin 8 widget has no counterpart for it");
    }

    @Override
    public void click() {
        if (kind == Kind.LINK) {
            act(() -> {
                List<WebElement> anchors = element.findElements(By.tagName("a"));
                (anchors.isEmpty() ? element : anchors.get(0)).click();
            });
            return;
        }
        if (kind == Kind.CHECKBOX) {
            act(this::toggleCheckbox);
            return;
        }
        act(element::click);
    }

    /** A real pointer over the widget: WebDriver's actions move the mouse to its centre. */
    @Override
    public void hover() {
        act(() -> new Actions(session.driver()).moveToElement(element).perform());
    }

    /** A real double-click on the widget, as its grid's rows get. */
    @Override
    public void doubleClick() {
        act(() -> new Actions(session.driver()).doubleClick(element).perform());
    }

    /** A click on the checkbox's label, which a user clicks with its box; on the box itself when it has none. */
    private void toggleCheckbox() {
        List<WebElement> labels = element.findElements(By.tagName("label"));
        if (!labels.isEmpty() && labels.get(0).isDisplayed() && labels.get(0).getSize().getWidth() > 0) {
            labels.get(0).click();
        } else {
            session.js("arguments[0].click();", field());
        }
    }

    @Override
    public void setValueAsUser(Object value) {
        if (kind == Kind.CHECKBOX) {
            boolean checked = Boolean.TRUE.equals(value) || "true".equals(String.valueOf(value));
            if (checked != Boolean.TRUE.equals(getPropertyBoolean("checked"))) {
                act(this::toggleCheckbox);
            }
            return;
        }
        if (kind == Kind.DATE_PICKER || kind == Kind.DATE_TIME_PICKER) {
            setDate(value);
            return;
        }
        if (kind == null || !kind.isText()) {
            throw new NotSupportedOnVaadin8("Setting the value of " + describe(),
                    "the Vaadin 8 Testing Tool sets the values of text, date and date-time fields and checkboxes;"
                            + " a selection field's through its items");
        }
        String text = text(value);
        act(() -> {
            switch (kind) {
                case TEXT_AREA -> element.wrap(TextAreaElement.class).setValue(text);
                case PASSWORD_FIELD -> element.wrap(PasswordFieldElement.class).setValue(text);
                default -> element.wrap(TextFieldElement.class).setValue(text);
            }
            // Vaadin 8 sends a text field's value on change: leave the field so it is sent, as a user tabbing on
            session.js("arguments[0].blur();", element.getWrappedElement());
        });
    }

    /**
     * A date or a date and time as a user types it (#970): in the field's own format, read from its widget, and
     * leaving the field, so that the server checks the text as it checks a user's, its range included. The client's
     * ISO setter, which TestBench's date field elements use, skips that: the server rejects an out-of-range date, and
     * the field is left with no text. The ISO setter remains for a field whose format can't be read. Null clears the
     * field, a text is typed as it is.
     */
    private void setDate(Object value) {
        if (value == null || value instanceof String) {
            typeText(value == null ? "" : (String) value);
            return;
        }
        String iso;
        if (value instanceof LocalDateTime dateTime) {
            iso = ISO_DATE_TIME.format(dateTime);
        } else if (value instanceof LocalDate date) {
            iso = kind == Kind.DATE_TIME_PICKER ? ISO_DATE_TIME.format(date.atStartOfDay()) : date.toString();
        } else {
            throw new IllegalArgumentException("A date field takes a LocalDate or a LocalDateTime, not " + value);
        }
        Object format = session.js(Scripts.DATE_FORMAT, element.getWrappedElement());
        String text = format instanceof Map<?, ?> f
                ? typedDate((String) f.get("format"), (String) f.get("locale"), value) : null;
        if (text != null) {
            typeText(text);
            return;
        }
        act(() -> session.js("arguments[0].setISOValue(arguments[1]);", element.getWrappedElement(), iso));
    }

    /**
     * The date as a user types it in a Vaadin 8 date field's format, a GWT {@code DateTimeFormat} pattern such as
     * {@code M/d/yy} or {@code yyyy-MM-dd hh:mm aaa}, in the field's locale ({@code en_US}); null when the pattern
     * can't format it. The year is typed in full: GWT reads a year of more than two digits as it is, also for a
     * two-letter year pattern, so a date far from today keeps its century.
     */
    static String typedDate(String pattern, String locale, Object value) {
        if (pattern == null || pattern.isBlank()) {
            return null;
        }
        LocalDateTime at = value instanceof LocalDate date ? date.atStartOfDay() : (LocalDateTime) value;
        StringBuilder javaPattern = new StringBuilder();
        boolean quoted = false;
        for (int i = 0; i < pattern.length(); i++) {
            char c = pattern.charAt(i);
            if (c == '\'') {
                quoted = !quoted;
                javaPattern.append(c);
                continue;
            }
            int run = 1;
            while (!quoted && i + run < pattern.length() && pattern.charAt(i + run) == c) {
                run++;
            }
            if (!quoted && c == 'y') {
                javaPattern.append("yyyy");
            } else if (!quoted && c == 'a') {
                javaPattern.append('a'); // GWT's aaa: java.time takes one letter for AM/PM
            } else {
                javaPattern.append(String.valueOf(c).repeat(run));
            }
            i += run - 1;
        }
        try {
            Locale in = locale == null || locale.isBlank() ? Locale.US
                    : Locale.forLanguageTag(locale.replace('_', '-'));
            return DateTimeFormatter.ofPattern(javaPattern.toString(), in).format(at);
        } catch (RuntimeException e) {
            return null;
        }
    }

    /**
     * Types the text into the field's input, replacing what it holds, and leaves it, as a user tabbing on: Vaadin 8
     * reads a date field's text when it changes.
     */
    void typeText(String text) {
        act(() -> {
            WebElement input = field();
            input.click();
            input.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
            if (!text.isEmpty()) {
                input.sendKeys(text);
            }
            input.sendKeys(Keys.TAB);
        });
    }

    /** A typed value as a user types it into a Vaadin 8 text field: {@code 12} for {@code 12.0}. */
    static String text(Object value) {
        if (value == null) {
            return "";
        }
        if (value instanceof Double d && !d.isNaN() && !d.isInfinite()) {
            return BigDecimal.valueOf(d).stripTrailingZeros().toPlainString();
        }
        if (value instanceof BigDecimal b) {
            return b.toPlainString();
        }
        return String.valueOf(value);
    }

    @Override
    public void focus() {
        act(() -> session.js("arguments[0].focus();", field()));
    }

    @Override
    public void blur() {
        act(() -> session.js("arguments[0].blur();", field()));
    }

    @Override
    public void pressKey(String key) {
        if (kind == Kind.DIALOG) {
            // a window takes keys while its content has the focus: Escape closes it, as a Dialog's does
            act(() -> {
                session.js("const c = arguments[0].querySelector('.v-window-contents [tabindex]')"
                        + " || arguments[0].querySelector('[tabindex]'); if (c) c.focus();",
                        element.getWrappedElement());
                new Actions(session.driver()).sendKeys(seleniumKey(key)).perform();
            });
            return;
        }
        act(() -> field().sendKeys(seleniumKey(key)));
    }

    static CharSequence seleniumKey(String key) {
        return switch (key) {
            case "Enter" -> Keys.ENTER;
            case "Escape" -> Keys.ESCAPE;
            case "Tab" -> Keys.TAB;
            case "ArrowDown" -> Keys.ARROW_DOWN;
            case "ArrowUp" -> Keys.ARROW_UP;
            case "ArrowLeft" -> Keys.ARROW_LEFT;
            case "ArrowRight" -> Keys.ARROW_RIGHT;
            case "Backspace" -> Keys.BACK_SPACE;
            case "Delete" -> Keys.DELETE;
            case "Home" -> Keys.HOME;
            case "End" -> Keys.END;
            case "Space", " " -> Keys.SPACE;
            default -> key;
        };
    }

    @Override
    public void dispatchEvent(String eventName) {
        act(() -> session.js("arguments[0].dispatchEvent(new Event(arguments[1], {bubbles: true}));",
                element.getWrappedElement(), eventName));
    }

    // ---------------------------------------------------------------- the Testing Tool's accesses

    /**
     * The access of this widget's kind for the core: a grid's, a selection field's, a menu bar's, a tab sheet's, an
     * accordion panel's, an upload's, a login form's, a date-time field's. There is no Escape Hatch (ADR 0033):
     * {@code unwrap} of anything else fails, naming the Parity Check, and {@code tryUnwrap} finds nothing, as on any
     * Testing Tool that lacks the type.
     */
    @Override
    public <T> T unwrap(Class<T> type) {
        return tryUnwrap(type).orElseThrow(() -> new NotSupportedOnVaadin8("unwrap(" + type.getSimpleName()
                + ".class)", "the Vaadin 8 Testing Tool has no Escape Hatch"));
    }

    @Override
    public <T> Optional<T> tryUnwrap(Class<T> type) {
        Object access = null;
        if (type == GridAccess.class && kind == Kind.GRID) {
            access = new Vaadin8GridAccess(session, element.wrap(GridElement.class));
        } else if (type == SelectionAccess.class && (kind == Kind.COMBO_BOX || kind == Kind.RADIO_GROUP)) {
            access = new Vaadin8Selection(this);
        } else if (type == DateTimePickerAccess.class && kind == Kind.DATE_TIME_PICKER) {
            access = new DateTimePickerAccess() {
                @Override
                public void typeText(String date, String time) {
                    Vaadin8Element.this.typeText((date + " " + time).strip());
                }

                @Override
                public String formatDate(LocalDate date) {
                    throw new NotSupportedOnVaadin8("Typing a LocalDate into a date-time field",
                            "a Vaadin 8 DateTimeField's format comes from its locale on the server, which the page"
                                    + " doesn't show; type the text, typeText(\"12/24/26\", \"10:30 AM\"), or set"
                                    + " the value");
                }
            };
        } else if (type == MenuBarAccess.class && kind == Kind.MENU_BAR) {
            access = new Vaadin8MenuBar(this);
        } else if (type == TabSheetAccess.class && kind == Kind.TAB_SHEET) {
            access = new Vaadin8TabSheet(this);
        } else if (type == DetailsAccess.class && kind == Kind.ACCORDION_PANEL) {
            access = new Vaadin8AccordionPanel(this);
        } else if (type == UploadAccess.class && kind == Kind.UPLOAD) {
            access = new Vaadin8Upload(this);
        } else if (type == LoginAccess.class && kind == Kind.LOGIN) {
            access = new Vaadin8Login(this);
        }
        return Optional.ofNullable(type.cast(access));
    }

    /** A part of this widget, as a Unified Element: a tab sheet's content, an accordion panel's. */
    Vaadin8Element part(WebElement part) {
        return new Vaadin8Element(session, null, part.getTagName(), session.wrap(part));
    }

    /** Runs the script with this widget as {@code arguments[0]}, then the arguments. */
    Object script(String script, Object... args) {
        Object[] all = new Object[args.length + 1];
        all[0] = element.getWrappedElement();
        System.arraycopy(args, 0, all, 1, args.length);
        return js(script, all);
    }

    /** Runs the action, then waits for Vaadin; a widget gone meanwhile is a stale element. */
    void acting(Runnable action) {
        act(action);
    }

    @Override
    public String toString() {
        return "Vaadin8Element[" + (kind == null ? flowTag : kind + " " + flowTag) + "]";
    }
}
