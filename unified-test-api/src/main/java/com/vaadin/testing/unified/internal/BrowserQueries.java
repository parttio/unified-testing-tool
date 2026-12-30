package com.vaadin.testing.unified.internal;

import com.vaadin.testing.unified.spi.Filter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * What the browser adapters share to find elements in one round trip: filters that CSS can express go into
 * the selector; the others are checked by {@link #MATCH} in the page, over every candidate at once.
 */
public final class BrowserQueries {
    private BrowserQueries() {}

    /**
     * Resolves once Flow has changed the address bar for a navigation it has handled (#233), waiting for the
     * navigation flag at most {@code cap} ms. Without React, Flow's {@code History} sends
     * {@code setTimeout(() => history.pushState(..))}: the first timeout runs after it. In React mode, Flow.tsx
     * sets {@code Vaadin.Flow.navigation} on {@code vaadin-navigate} and deletes it in a timeout once React Router
     * has moved: wait while it is set, then one more timeout. The flag is Flow's internal, not an API.
     */
    public static final String SETTLE_NAVIGATION = """
            async (cap) => {
              const tick = (ms) => new Promise(r => setTimeout(r, ms));
              await tick(0);
              for (let t = 0; window.Vaadin?.Flow?.navigation && t < cap; t += 10) {
                await tick(10);
              }
              await tick(0);
            }""";

    /** How long {@link #SETTLE_NAVIGATION} waits for the navigation flag at most, in ms. */
    public static final int SETTLE_NAVIGATION_CAP = 2000;

    private static final Pattern ATTRIBUTE_NAME = Pattern.compile("[A-Za-z_][-A-Za-z0-9_]*");

    /** The selector part for a filter CSS can express, or null. */
    public static String selectorPart(Filter f) {
        if (!f.exact()) {
            return null;
        }
        return switch (f.kind()) {
            case ID -> "[id=" + quote(f.value()) + "]";
            case TEST_ID -> "[data-testid=" + quote(f.value()) + "]";
            case CLASS_NAME -> f.value().isBlank() || f.value().matches(".*\\s.*") ? null
                    : "[class~=" + quote(f.value()) + "]";
            case THEME -> f.value().isBlank() || f.value().matches(".*\\s.*") ? null
                    : "[theme~=" + quote(f.value()) + "]";
            // without a value, "has the attribute": checked in the page (MATCH), as Dramafinder's queries take a value
            case ATTRIBUTE -> f.value() != null && ATTRIBUTE_NAME.matcher(f.name()).matches()
                    ? "[" + f.name() + "=" + quote(f.value()) + "]" : null;
            // checked in the page (MATCH): Dramafinder's queries have no negation
            case WITHOUT_ATTRIBUTE -> null;
            default -> null;
        };
    }

    /** The selector with every filter CSS can express. */
    public static String selector(String tag, List<Filter> filters) {
        StringBuilder selector = new StringBuilder(tagSelector(tag));
        for (Filter f : filters) {
            String part = selectorPart(f);
            if (part != null) {
                selector.append(part);
            }
        }
        return selector.toString();
    }

    /**
     * {@link #selector}, with the filters that leave elements out as CSS negations, {@code :not([type="checkbox"])}:
     * for a page's own {@code querySelectorAll}, such as the layout script's, not for Dramafinder's queries, which
     * have none.
     */
    public static String cssSelector(String tag, List<Filter> filters) {
        StringBuilder selector = new StringBuilder(selector(tag, filters));
        for (Filter f : filters) {
            if (f.kind() == Filter.Kind.WITHOUT_ATTRIBUTE && ATTRIBUTE_NAME.matcher(f.name()).matches()) {
                selector.append(":not([").append(f.name()).append(f.value() == null ? "" : "=" + quote(f.value()))
                        .append("])");
            }
        }
        return selector.toString();
    }

    /**
     * Whether {@code tag} lists several tags, comma-separated, as a Wrapper bound to several components declares
     * it ({@code UnifiedLogin}: {@code "vaadin-login-overlay, vaadin-login-form"}).
     */
    public static boolean isTagList(String tag) {
        return tag != null && tag.indexOf(',') >= 0;
    }

    /** The tags of {@code tag}: itself, or those it lists ({@link #isTagList}). */
    public static List<String> tags(String tag) {
        return isTagList(tag) ? java.util.Arrays.stream(tag.split(",")).map(String::strip).filter(t -> !t.isEmpty())
                .toList() : List.of(tag);
    }

    /** The CSS selector for {@code tag}: itself, or {@code :is(a,b)} for a tag list, so filters can follow it. */
    public static String tagSelector(String tag) {
        return isTagList(tag) ? ":is(" + String.join(",", tags(tag)) + ")" : tag;
    }

    /**
     * {@link #MATCH}'s argument: the filters the selector can't express ({@link #remaining}), and the tags of the
     * adapter's overlay hosts, whose content is not part of the page while they are closed (spec 04). Whether the
     * lookup is for a {@code CustomField} is said by its component type, since an add-on's has a tag of its own
     * ({@link #INNER_FIELD_LABEL}).
     */
    public static Map<String, Object> match(Class<? extends com.vaadin.flow.component.Component> componentType,
            List<Filter> filters, java.util.Collection<String> overlayHosts) {
        Map<String, Object> arg = new LinkedHashMap<>();
        arg.put("filters", remaining(filters));
        arg.put("overlayHosts", overlayHosts.isEmpty() ? "" : String.join(",", overlayHosts));
        arg.put("customField",
                com.vaadin.flow.component.customfield.CustomField.class.isAssignableFrom(componentType));
        return arg;
    }

    /** The filters the selector can't express, as {@link #match} passes them to {@link #MATCH}. */
    public static List<Map<String, Object>> remaining(List<Filter> filters) {
        List<Map<String, Object>> rest = new ArrayList<>();
        for (Filter f : filters) {
            if (selectorPart(f) == null) {
                Map<String, Object> m = new LinkedHashMap<>();
                m.put("kind", f.kind().name());
                m.put("name", f.name() == null ? "" : f.name());
                m.put("value", f.value());
                m.put("exact", f.exact());
                if (f.kind() == Filter.Kind.TEXT_MATCHING) {
                    JsRegex regex = jsRegex(f.value());
                    m.put("value", regex.source());
                    m.put("flags", regex.flags());
                }
                rest.add(m);
            }
        }
        return rest;
    }

    private static final Pattern INLINE_FLAGS = Pattern.compile("^\\(\\?([ims]+)\\)");

    /**
     * A {@link Filter.Kind#TEXT_MATCHING} filter's regular expression as {@code new RegExp(source, flags)} takes it,
     * matching the whole text as {@link java.util.regex.Matcher#matches()} does: {@code [source, flags]}. Its leading
     * inline flags ({@link Filter#textMatching}) become the flags; {@code \Q..\E} (from {@link Pattern#quote}) a
     * text escaped character by character; {@code \A}, {@code \z} and {@code \Z} the anchors {@code ^} and
     * {@code $}, as the text has no line breaks. Any other syntax is passed as it is: {@link Filter#textMatching}
     * rejected what JavaScript reads otherwise (#1149).
     */
    static JsRegex jsRegex(String regex) {
        String flags = "";
        Matcher inline = INLINE_FLAGS.matcher(regex);
        if (inline.find()) {
            flags = inline.group(1);
            regex = regex.substring(inline.end());
        }
        StringBuilder js = new StringBuilder();
        for (int i = 0; i < regex.length(); i++) {
            char c = regex.charAt(i);
            if (c != '\\' || i + 1 == regex.length()) {
                js.append(c);
                continue;
            }
            char next = regex.charAt(++i);
            switch (next) {
                case 'Q' -> {
                    int end = regex.indexOf("\\E", i + 1);
                    String quoted = end < 0 ? regex.substring(i + 1) : regex.substring(i + 1, end);
                    for (char q : quoted.toCharArray()) {
                        js.append("\\^$.|?*+()[]{}/-".indexOf(q) >= 0 ? "\\" + q : String.valueOf(q));
                    }
                    i = end < 0 ? regex.length() : end + 1;
                }
                case 'A' -> js.append('^');
                case 'z', 'Z' -> js.append('$');
                default -> js.append(c).append(next);
            }
        }
        return new JsRegex("^(?:" + js + ")$", flags);
    }

    /** A regular expression as JavaScript's {@code new RegExp(source, flags)} takes it. */
    record JsRegex(String source, String flags) {}

    /**
     * XPath for light-DOM children ({@code descendants}: every level) with this tag, {@code *} for any. XPath,
     * unlike CSS in Playwright, never enters shadow roots.
     */
    public static String lightDomXPath(String tag, boolean descendants) {
        String axis = descendants ? ".//*" : "./*";
        if ("*".equals(tag)) {
            return axis;
        }
        if (!tag.matches("[A-Za-z][-A-Za-z0-9_.]*")) {
            throw new IllegalArgumentException("Not a tag name: " + tag);
        }
        return axis + "[local-name()='" + tag.toLowerCase(java.util.Locale.ROOT) + "']";
    }

    /** Dash-separated CSS property name ({@code backgroundColor} becomes {@code background-color}). */
    public static String cssName(String name) {
        return name.startsWith("--") ? name : name.replaceAll("([a-z0-9])([A-Z])", "$1-$2").toLowerCase(java.util.Locale.ROOT);
    }

    /** Browser function {@code (element, name) => value}: the inline style's declared value, or null. */
    public static final String INLINE_STYLE = """
            (e, n) => {
              const v = e.style.getPropertyValue(n);
              if (v && v.trim() !== '') return v.trim();
              for (const part of (e.getAttribute('style') || '').split(';')) {
                const i = part.indexOf(':');
                if (i > 0 && part.substring(0, i).trim() === n) return part.substring(i + 1).trim();
              }
              return null;
            }""";

    /**
     * The text a user types for a value: a BigDecimal as it is ({@code 54.20}, its scale is what the user
     * typed), other numbers without trailing zeros ({@code 3.0} as {@code 3}), null as empty.
     */
    public static String typedText(Object value) {
        if (value == null) {
            return "";
        }
        if (value instanceof java.math.BigDecimal decimal) {
            return decimal.toPlainString();
        }
        if (value instanceof Number n) {
            return new java.math.BigDecimal(n.toString()).stripTrailingZeros().toPlainString();
        }
        return String.valueOf(value);
    }

    /** Whitespace collapsed and trimmed, as {@link #TEXT} does in the browser. */
    public static String normalize(String text) {
        return text == null ? "" : text.replaceAll("\\s+", " ").strip();
    }

    private static String quote(String value) {
        return "\"" + value.replace("\\", "\\\\").replace("\"", "\\\"") + "\"";
    }

    /**
     * The element's text: its DOM text ({@code textContent}), whitespace collapsed, leaving out the text of a
     * tooltip ({@code setTooltipText}: a {@code <vaadin-tooltip slot="tooltip">} child, its text in the DOM
     * only in a browser). The same on every Testing Tool: Browserless reads the same text from the server-side
     * elements.
     */
    public static final String TEXT = """
            e => {
              // as textContent: text nodes only, comments (Lit's markers) left out
              const tooltip = n => n.localName === 'vaadin-tooltip' && n.getAttribute('slot') === 'tooltip';
              const textOf = n => n.nodeType === 3 ? n.data
                  : n.nodeType === 1 && !tooltip(n) ? [...n.childNodes].map(textOf).join('') : '';
              return [...e.childNodes].map(textOf).join('').replace(/\\s+/g, ' ').trim();
            }""";

    /**
     * Focus is on the element ({@link com.vaadin.testing.unified.UnifiedElement#hasFocus()}): it is the page's
     * {@code activeElement}, followed through shadow roots down to the focused one, or a shadow host on the way whose
     * focused part below it is its own, bound to no Flow node (a grid's cell), not the application's component (a
     * button bound in a Template by {@code @Id}); or the focused one is the element's own part in its light DOM: a
     * Vaadin field's {@code focusElement} or {@code inputElement}, or a part inside an element that says it is
     * focused, by Vaadin's {@code focused} attribute. The parts are read, not only the attribute: Chrome under
     * WebDriver fires no focus events while its window isn't focused, and the attribute follows them.
     */
    public static final String HAS_FOCUS = """
            el => {
              const clients = Object.values((window.Vaadin && window.Vaadin.Flow && window.Vaadin.Flow.clients) || {})
                  .filter(c => c && typeof c.getNodeId === 'function');
              const bound = n => clients.some(c => c.getNodeId(n) >= 0);
              const chain = [];
              for (let a = document.activeElement; a && !chain.includes(a); a = a.shadowRoot && a.shadowRoot.activeElement) {
                chain.push(a);
              }
              const at = chain.indexOf(el);
              if (at >= 0) {
                return !chain.slice(at + 1).some(bound);
              }
              const focused = chain[chain.length - 1];
              return !!focused && (el.focusElement === focused || el.inputElement === focused
                  || el.hasAttribute('focused') && el.contains(focused));
            }""";

    /**
     * The element is the page's full screen ({@link com.vaadin.testing.unified.UnifiedElement#isFullScreen()}): its
     * {@code fullscreenElement}, followed through shadow roots, as {@link #HAS_FOCUS} follows focus: a shadow host
     * counts only when what is in full screen inside it is its own part, bound to no Flow node.
     */
    public static final String IS_FULL_SCREEN = """
            el => {
              const clients = Object.values((window.Vaadin && window.Vaadin.Flow && window.Vaadin.Flow.clients) || {})
                  .filter(c => c && typeof c.getNodeId === 'function');
              const bound = n => clients.some(c => c.getNodeId(n) >= 0);
              const chain = [];
              for (let f = document.fullscreenElement; f && !chain.includes(f); f = f.shadowRoot && f.shadowRoot.fullscreenElement) {
                chain.push(f);
              }
              const at = chain.indexOf(el);
              return at >= 0 && !chain.slice(at + 1).some(bound);
            }""";

    /**
     * The element's border box ({@link com.vaadin.testing.unified.UnifiedElement#getBox()}) as
     * {@code [x, y, width, height]}, in CSS pixels from the top left of the Viewport.
     */
    public static final String BOX = """
            el => { const r = el.getBoundingClientRect(); return [r.x, r.y, r.width, r.height]; }""";

    /**
     * Whether {@code a} comes before {@code b} in the page's document order
     * ({@link com.vaadin.testing.unified.UnifiedElement#isBefore}), neither inside the other nor apart from the page. Each is followed up
     * to the document through shadow roots to their hosts, so that elements in different shadow trees compare as
     * the hosts they lie in; where the two ways meet, a shadow root, the host's own parts, comes before its light
     * DOM children.
     */
    public static final String IS_BEFORE = """
            (a, b) => {
              const path = n => { const p = []; for (let x = n; x; x = x.parentNode || x.host) p.unshift(x); return p; };
              const pa = path(a), pb = path(b);
              let i = 0;
              while (i < pa.length && i < pb.length && pa[i] === pb[i]) i++;
              if (i === 0 || i === pa.length || i === pb.length) return false;
              const x = pa[i], y = pb[i];
              if (x instanceof ShadowRoot || y instanceof ShadowRoot) return x instanceof ShadowRoot;
              return !!(x.compareDocumentPosition(y) & Node.DOCUMENT_POSITION_FOLLOWING);
            }""";

    /** {@link #BOX}'s {@code [x, y, width, height]} as a Box. */
    public static com.vaadin.testing.unified.Box box(Object read) {
        List<?> r = (List<?>) read;
        return new com.vaadin.testing.unified.Box(((Number) r.get(0)).doubleValue(), ((Number) r.get(1)).doubleValue(),
                ((Number) r.get(2)).doubleValue(), ((Number) r.get(3)).doubleValue());
    }

    /**
     * A confirm dialog's buttons as {@code [[role, text], ...]}: the button in each role's slot of the host, the
     * application's own or the web component's, with its text as {@link #TEXT} reads it. Reject and Cancel only
     * while the web component shows them ({@code rejectButtonVisible}, {@code cancelButtonVisible}).
     */
    public static final String CONFIRM_DIALOG_BUTTONS = """
            e => {
              const textOf = %s;
              return ['confirm', 'reject', 'cancel']
                  .filter(role => role === 'confirm' || e[role + 'ButtonVisible'] === true)
                  .map(role => {
                    const button = e.querySelector(':scope > [slot="' + role + '-button"]');
                    return [role, button ? textOf(button) : (e[role + 'Text'] || '')];
                  });
            }""".formatted(TEXT.strip());

    /** {@link #CONFIRM_DIALOG_BUTTONS}' result, by role. */
    public static java.util.Map<com.vaadin.testing.unified.spi.ConfirmDialogAccess.Role, String> confirmDialogButtons(
            Object result) {
        java.util.Map<com.vaadin.testing.unified.spi.ConfirmDialogAccess.Role, String> buttons =
                new java.util.EnumMap<>(com.vaadin.testing.unified.spi.ConfirmDialogAccess.Role.class);
        for (Object pair : (List<?>) result) {
            List<?> roleAndText = (List<?>) pair;
            buttons.put(com.vaadin.testing.unified.spi.ConfirmDialogAccess.Role.valueOf(
                    String.valueOf(roleAndText.get(0)).toUpperCase(java.util.Locale.ROOT)),
                    String.valueOf(roleAndText.get(1)));
        }
        return buttons;
    }

    /** The CSS selector, from the confirm dialog's host, of the button in the role's slot. */
    public static String confirmDialogButton(com.vaadin.testing.unified.spi.ConfirmDialogAccess.Role role) {
        return ":scope > [slot='" + role.name().toLowerCase(java.util.Locale.ROOT) + "-button']";
    }

    /**
     * The Item Name of a tab or a menu item: its text, whitespace collapsed, leaving out children in a named
     * slot (a tooltip); when it shows no text, its {@code aria-label}, or that of the component it holds (a
     * menu-bar button holds the app's item). Browserless reads the same from the server-side elements.
     */
    /**
     * A message list's messages as {@code [userName, text]} pairs, from its {@code items}: the text the server gave
     * each one, as Browserless reads it, rather than the rendered Markdown.
     */
    /**
     * A DateTimePicker's date in the text its date half shows for it, from the date picker's own
     * {@code i18n.formatDate}: the format of the field's locale. Takes {@code [year, month, day]}.
     */
    public static final String FORMAT_DATE = """
            (e, [year, month, day]) => {
              const datePicker = e.querySelector('[slot="date-picker"]');
              const i18n = datePicker.__effectiveI18n || datePicker.i18n;
              return i18n.formatDate({ year, month: month - 1, day });
            }""";

    /** The {@code [year, month, day]} argument of {@link #FORMAT_DATE}. */
    public static java.util.List<Integer> formatDateArgument(java.time.LocalDate date) {
        return java.util.List.of(date.getYear(), date.getMonthValue(), date.getDayOfMonth());
    }

    public static final String MESSAGES = """
            e => (e.items || []).map(i => [i.userName == null ? null : String(i.userName),
                i.text == null ? '' : String(i.text)])""";

    /** {@link #MESSAGES}, read as a list of messages. */
    public static java.util.List<com.vaadin.testing.unified.component.UnifiedMessageList.Message> messages(Object read) {
        return ((java.util.List<?>) read).stream().map(m -> (java.util.List<?>) m)
                .map(m -> new com.vaadin.testing.unified.component.UnifiedMessageList.Message(
                        (String) m.get(0), (String) m.get(1)))
                .toList();
    }

    public static final String ITEM_NAME = """
            e => {
              // text and elements only: comments (Lit's markers) have a textContent too
              const text = [...e.childNodes]
                  .filter(n => n.nodeType === 3 || (n.nodeType === 1 && !n.hasAttribute('slot')))
                  .map(n => n.textContent).join('').replace(/\\s+/g, ' ').trim();
              if (text) return text;
              const named = e.hasAttribute('aria-label') ? e : e.querySelector('[aria-label]');
              return named ? named.getAttribute('aria-label').trim() : '';
            }""";

    /**
     * A {@code <vaadin-menu-bar>}'s top-level items as Selenium's {@code MenuBarAccess} reads them (#493; TestBench's
     * {@code getButtons()} leaves the folded ones out, and Playwright reads Dramafinder's, #666): {@code {items,
     * overflow, overflowButton}}, the Item Names ({@link #ITEM_NAME}) of all its items, of those it has moved into its
     * overflow menu, which it hides with {@code visibility: hidden}, and of the overflow button itself
     * ({@code slot="overflow"}, "More options" in English), which is none of its items.
     */
    public static final String MENU_BAR_ITEMS = """
            e => {
              const label = %s;
              // opening the overflow menu moves a folded item's content into it, until the next relayout: the
              // button is empty then, so the name is read from the item's content, wherever it sits
              const name = b => label(b) || (b.item && b.item.component ? label(b.item.component) : '')
                  || (b.item && b.item.text) || '';
              const buttons = [...e.querySelectorAll(':scope > vaadin-menu-bar-button:not([slot="overflow"]):not([hidden])')];
              return {
                items: buttons.map(name),
                overflow: buttons.filter(b => b.style.visibility === 'hidden').map(name),
                overflowButton: label(e.querySelector(':scope > vaadin-menu-bar-button[slot="overflow"]'))
              };
            }""".formatted(ITEM_NAME);

    /**
     * A {@code <vaadin-side-nav>} as {@code SideNavAccess} reads it (#658): {@code {label, items}}, its label the
     * text of its {@code slot="label"} child or null, its items its top-level items' labels ({@link #ITEM_NAME}).
     */
    public static final String SIDE_NAV = """
            e => {
              const name = %s;
              const label = e.querySelector(':scope > [slot="label"]');
              return {
                label: label ? label.textContent.replace(/\\s+/g, ' ').trim() : null,
                items: [...e.querySelectorAll(':scope > vaadin-side-nav-item')].map(name)
              };
            }""".formatted(ITEM_NAME);

    /**
     * A {@code <vaadin-side-nav-item>} as {@code SideNavItemAccess} reads it (#658): {@code {label, items, current,
     * expanded, inCollapsedItem}}.
     */
    public static final String SIDE_NAV_ITEM = """
            e => {
              const name = %s;
              let inCollapsedItem = false;
              for (let p = e.parentElement; p && p.localName === 'vaadin-side-nav-item'; p = p.parentElement) {
                if (!p.expanded) inCollapsedItem = true;
              }
              return {
                label: name(e),
                items: [...e.querySelectorAll(':scope > vaadin-side-nav-item')].map(name),
                current: !!e.current,
                expanded: !!e.expanded,
                inCollapsedItem
              };
            }""".formatted(ITEM_NAME);

    /**
     * The tags of the components named by their content (#641): ARIA's name-from-content roles among what Vaadin
     * renders, as Dramafinder reads them ({@code ButtonElement}, {@code TabElement}, {@code BadgeElement},
     * {@code MenuItemElement}, {@code BreadcrumbsItemElement}, {@code NotificationElement}), plus links, native
     * buttons and headings. A Notification is its card in a browser and its host on Browserless. Any other
     * component has no accessible name unless it is labelled.
     */
    public static final java.util.Set<String> NAMED_BY_CONTENT = java.util.Set.of("vaadin-button", "vaadin-tab",
            "vaadin-badge", "vaadin-menu-bar-button", "vaadin-menu-bar-item", "vaadin-context-menu-item",
            "vaadin-breadcrumbs-item", "vaadin-notification-card", "vaadin-notification", "a", "button", "h1", "h2",
            "h3", "h4", "h5", "h6");

    /** Whether a component with this tag is named by its content ({@link #NAMED_BY_CONTENT}). */
    public static boolean namedByContent(String tag) {
        return tag != null && NAMED_BY_CONTENT.contains(tag.toLowerCase(java.util.Locale.ROOT));
    }

    /**
     * The accessible name, as browsers and Dramafinder's {@code getAccessibleName()} compute it (#641), the same on
     * every Testing Tool. Dramafinder's {@code AccessibleNames} scripts, verbatim, chosen by tag:
     * <ul>
     * <li>every component: the texts of its {@code aria-labelledby} targets (several ids: joined with a space),
     * else a non-blank {@code aria-label}, else its native {@code <label>}s; read on the host, then on its own
     * input ({@code slot="input"}, {@code "textarea"} or {@code "value"}), so a field's label,
     * {@code accessibleName} and {@code accessibleNameRef} count. A placeholder doesn't.</li>
     * <li>a component named by its content ({@link #NAMED_BY_CONTENT}): its {@code aria-labelledby} or
     * {@code aria-label} name when either is set, else its own text, without slotted children such as an icon or a
     * tooltip.</li>
     * </ul>
     * When nothing of these names it, {@link #ACCESSIBLE_NAME_FALLBACK}'s (#1146). Whitespace normalized; null when
     * nothing names it. Playwright reads the same with Dramafinder's {@code AccessibleNames} and then the fallback;
     * Browserless computes it from the server-side elements.
     */
    public static final String ACCESSIBLE_NAME;

    /** Dramafinder's {@code AccessibleNames} scripts, verbatim: {@link #ACCESSIBLE_NAME} without its fallback. */
    private static final String DRAMAFINDER_ACCESSIBLE_NAME = """
            e => {
              const text = node => {
                let full = '';
                for (let child = node.firstChild; child; child = child.nextSibling) {
                  if (child.nodeType === Node.TEXT_NODE) {
                    full += child.nodeValue || '';
                  } else if (child.nodeType === Node.ELEMENT_NODE
                      && !['SCRIPT', 'NOSCRIPT', 'STYLE'].includes(child.nodeName)) {
                    full += child instanceof HTMLInputElement
                        && ['submit', 'button', 'reset'].includes(child.type) ? child.value : text(child);
                  }
                }
                if (node.shadowRoot) {
                  full += text(node.shadowRoot);
                }
                return full;
              };
              const labels = el => {
                const ref = el.getAttribute('aria-labelledby');
                if (ref !== null) {
                  const root = el.getRootNode();
                  const targets = [];
                  for (const id of ref.split(' ').filter(id => !!id)) {
                    const target = root.querySelector('#' + CSS.escape(id));
                    if (target && !targets.includes(target)) {
                      targets.push(target);
                    }
                  }
                  if (targets.length) {
                    return targets.map(text);
                  }
                }
                const ariaLabel = el.getAttribute('aria-label');
                if (ariaLabel !== null && ariaLabel.trim()) {
                  return [ariaLabel];
                }
                const labelable = ['BUTTON', 'METER', 'OUTPUT', 'PROGRESS', 'SELECT', 'TEXTAREA'].includes(el.nodeName)
                    || (el.nodeName === 'INPUT' && el.type !== 'hidden');
                return labelable && el.labels ? [...el.labels].map(text) : [];
              };
              const join = texts => texts.map(t => t.replace(/\\s+/g, ' ').trim()).filter(t => t).join(' ') || null;
              if (!%s.includes(e.localName)) {
                const own = [...e.children].find(c => ['input', 'textarea', 'value'].includes(c.getAttribute('slot')));
                return join(labels(e)) ?? (own ? join(labels(own)) : null);
              }
              if (e.hasAttribute('aria-label') || e.hasAttribute('aria-labelledby')) {
                return join(labels(e));
              }
              const children = [...e.childNodes];
              const hasText = node => !!(node.textContent || '').trim();
              if (!children.some(c => c.nodeType === Node.ELEMENT_NODE && c.hasAttribute('slot') && hasText(c))) {
                return join([e.textContent || '']);
              }
              return join(children
                  .filter(c => c.nodeType === Node.TEXT_NODE
                      || (c.nodeType === Node.ELEMENT_NODE && !c.hasAttribute('slot')))
                  .map(c => c.textContent || ''));
            }""".formatted(NAMED_BY_CONTENT.stream().sorted().map(t -> "'" + t + "'")
                    .collect(java.util.stream.Collectors.joining(", ", "[", "]")));

    /**
     * Browser function {@code e => name}: the accessible name that browsers give an element Dramafinder's read leaves
     * unnamed (#1146, ADR 0016): for an image, its own {@code alt} (#1200); for a component named by its content
     * ({@link #NAMED_BY_CONTENT}), the {@code alt} texts of the images inside it, as a screenshot link
     * {@code <a><img alt="…"></a>} is named; else the element's {@code title}. Whitespace normalized; null when
     * none of these names it, as a decorative image, {@code alt=""}.
     */
    public static final String ACCESSIBLE_NAME_FALLBACK = """
            e => {
              const join = texts => texts.map(t => (t || '').replace(/\\s+/g, ' ').trim()).filter(t => t).join(' ') || null;
              if (e.localName === 'img') {
                const alt = join([e.getAttribute('alt')]);
                if (alt) return alt;
              }
              if (%s.includes(e.localName)) {
                const alts = join([...e.querySelectorAll('img[alt]')].map(i => i.getAttribute('alt')));
                if (alts) return alts;
              }
              return join([e.getAttribute('title')]);
            }""".formatted(NAMED_BY_CONTENT.stream().sorted().map(t -> "'" + t + "'")
                    .collect(java.util.stream.Collectors.joining(", ", "[", "]")));

    static {
        ACCESSIBLE_NAME = "e => (" + DRAMAFINDER_ACCESSIBLE_NAME + ")(e) ?? (" + ACCESSIBLE_NAME_FALLBACK + ")(e)";
    }

    /**
     * The label of the FormLayout item holding the element ({@code formLayout.addFormItem(field, "Name")}): the
     * text of the {@code <vaadin-form-item>}'s {@code slot="label"} child; null outside a form item. Browserless
     * reads the same from the server-side elements.
     */
    public static final String FORM_ITEM_LABEL = """
            e => {
              const item = e.parentElement;
              if (!item || item.localName !== 'vaadin-form-item') return null;
              const label = item.querySelector(':scope > [slot="label"]');
              return label ? (label.textContent || '').replace(/\s+/g, ' ').trim() : null;
            }""";

    /**
     * Browser function {@code e => label}: the texts of a native form field's {@code <label>}s, those around it and
     * those {@code for} its id ({@code e.labels}), joined with a space, whitespace normalized; null for any other
     * element or when none labels it (#1128). A form field is an {@code <input>} but a hidden one, a
     * {@code <select>} or a {@code <textarea>}.
     */
    public static final String NATIVE_LABEL = """
            e => {
              const field = ['SELECT', 'TEXTAREA'].includes(e.nodeName) || (e.nodeName === 'INPUT' && e.type !== 'hidden');
              if (!field || !e.labels) return null;
              return [...e.labels].map(l => (l.textContent || '').replace(/\\s+/g, ' ').trim()).filter(t => t).join(' ') || null;
            }""";

    /**
     * The label {@code withLabel(..)} matches and a failure shows: the {@code label} property, else the form item's,
     * else a native form field's {@code <label>}s ({@link #NATIVE_LABEL}).
     */
    public static final String LABEL = """
            e => {
              const formItemLabel = %s;
              const nativeLabel = %s;
              return e.label != null && String(e.label).trim() !== '' ? String(e.label) : formItemLabel(e) ?? nativeLabel(e);
            }""".formatted(FORM_ITEM_LABEL, NATIVE_LABEL);

    /**
     * Browser function {@code e => label}: for a custom field without a {@link #LABEL} of its own, that of the one
     * field inside it (#1203); null when it has its own, or when it holds no field or several. A field is a Vaadin
     * field (its web component has a {@code label} and a {@code helperText}) or a native one; a field inside a field
     * is that field's own part, and what is {@code hidden}, as Flow renders an invisible component, doesn't count.
     * Browserless reads the same from the server-side components.
     */
    public static final String INNER_FIELD_LABEL = """
            e => {
              const label = %s;
              const isField = c => 'label' in c && 'helperText' in c || ['SELECT', 'TEXTAREA'].includes(c.nodeName)
                  || (c.nodeName === 'INPUT' && c.type !== 'hidden');
              const fields = c => [...c.children].filter(n => !n.hidden).flatMap(n => isField(n) ? [n] : fields(n));
              const labelOf = c => {
                const own = label(c);
                if (own != null && own.trim() !== '') return own;
                const inner = fields(c);
                return inner.length === 1 ? labelOf(inner[0]) : null;
              };
              const own = label(e);
              return own != null && own.trim() !== '' ? null : labelOf(e);
            }""".formatted(LABEL);

    /**
     * Browser function {@code e => taken}: whether a combo box takes the text typed into it, when its user leaves it:
     * an empty text, a custom value where they are allowed, the label of an item it offers or has selected, in any
     * case, or part of one where its {@code partialMatchMode} picks that item. Otherwise it drops the text (#1225).
     * Read once its items are loaded.
     */
    public static final String TAKES_TYPED_TEXT = """
            e => {
              const text = String(e.inputElement.value).toLowerCase();
              if (text === '' || e.allowCustomValue) return true;
              const path = e.itemLabelPath || 'label';
              const items = (e.filteredItems || []).filter(i => typeof i !== 'object' || (i && Object.keys(i).length));
              const label = i => String(typeof i === 'object' ? i[path] ?? '' : i).toLowerCase();
              return items.concat(e.selectedItem || []).some(i => label(i) === text)
                  || (e.opened && (e.partialMatchMode === 'first-match' && items.length > 0
                      || e.partialMatchMode === 'only-match' && items.length === 1));
            }""";

    /**
     * Fails when a combo box's input doesn't hold the text just typed into it, as when its allowed characters block
     * some of it (#1225): the test would go on with another text, or none.
     */
    public static void requireTyped(String text, Object typed) {
        if (!text.equals(typed)) {
            throw new IllegalStateException("The combo box didn't let the user type “" + text + "”: its input reads “"
                    + typed + "”. Does it allow these characters (setAllowedCharPattern)?");
        }
    }

    /**
     * Browser function {@code (combos, actedOn) => left}: closes the combo box, if it is still in the page, as a click
     * outside it does, which commits the text typed into it or drops it (#1225). False, doing nothing, when what is
     * acted on is the combo box or in it.
     */
    public static final String LEAVE_COMBO_BOX = """
            (combos, actedOn) => {
              const e = combos[0];
              if (e && actedOn && e.contains(actedOn)) return false;
              if (e && e.opened) e.close();
              else if (e) e.inputElement.blur();
              return true;
            }""";

    /**
     * Browser function {@code e => internalPart}: whether the element is an internal part of another component,
     * one that component rendered itself rather than the application: Flow's client has bound no server-side
     * element to it, but has bound one of its ancestors in the same DOM tree (the {@code <vaadin-text-area>} a
     * {@code <vaadin-message-input>} puts in its light DOM). The UI's own element, {@code <body>}, doesn't count as
     * that ancestor: it is the page, not a component rendering its parts, so an element a component's client side
     * renders straight under it (the {@code <vaadin-notification-card>} in {@code <vaadin-notification-container>})
     * is not one (#740). An element in an application's own template, whose shadow root holds no bound element
     * above it, is not one either; without Flow's client, nothing is.
     */
    public static final String INTERNAL_PART = """
            e => {
              const clients = window.Vaadin && window.Vaadin.Flow && window.Vaadin.Flow.clients;
              const bound = n => Object.values(clients || {}).some(c => c && typeof c.getNodeId === 'function'
                  && c.getNodeId(n) >= 0);
              if (!clients || bound(e)) return false;
              for (let a = e.parentElement; a && a !== document.body; a = a.parentElement) {
                if (bound(a)) return true;
              }
              return false;
            }""";

    /**
     * Browser function {@code e => [uiId, nodeId]}: the Flow state node the element is bound to, through Flow's
     * client ({@code getNodeId}, as {@link #INTERNAL_PART} asks it), or its nearest bound host's, crossing shadow
     * roots: an unbound part of a Template has its Template's (#796). A notification's card, which its notification
     * renders apart from itself, has its notification's. The UI id is the client's, -1 when it doesn't say; null
     * without Flow's client or a bound host.
     */
    public static final String NODE = """
            e => {
              const clients = Object.values((window.Vaadin && window.Vaadin.Flow && window.Vaadin.Flow.clients) || {})
                  .filter(c => c && typeof c.getNodeId === 'function');
              const key = n => {
                for (const c of clients) {
                  const id = c.getNodeId(n);
                  if (id >= 0) return [typeof c.getUIId === 'function' ? c.getUIId() : -1, id];
                }
                return null;
              };
              if (e.localName === 'vaadin-notification-card') {
                e = [...document.querySelectorAll('vaadin-notification')].find(n => n._card === e) || e;
              }
              const up = n => n.parentElement || (n.getRootNode() instanceof ShadowRoot ? n.getRootNode().host : null);
              for (let n = e; n; n = up(n)) {
                const found = key(n);
                if (found) return found;
              }
              return null;
            }""";

    /**
     * Browser function {@code e => [[uiId, nodeId], …]}: the Flow state nodes of the bound elements around the
     * element, nearest first, crossing shadow roots to their hosts, up to but without {@code <body>}, the UI's own
     * ({@link com.vaadin.testing.unified.spi.ElementFacts#ancestors()}). A notification's card, which its notification
     * renders under {@code <body>}, is inside its notification, as for {@link #NODE}. Empty without Flow's client.
     */
    public static final String ANCESTORS = """
            e => {
              const clients = Object.values((window.Vaadin && window.Vaadin.Flow && window.Vaadin.Flow.clients) || {})
                  .filter(c => c && typeof c.getNodeId === 'function');
              const key = n => {
                for (const c of clients) {
                  const id = c.getNodeId(n);
                  if (id >= 0) return [typeof c.getUIId === 'function' ? c.getUIId() : -1, id];
                }
                return null;
              };
              const up = n => n.localName === 'vaadin-notification-card'
                  ? [...document.querySelectorAll('vaadin-notification')].find(x => x._card === n) || null
                  : n.parentElement || (n.getRootNode() instanceof ShadowRoot ? n.getRootNode().host : null);
              const found = [];
              if (clients.length === 0) return found;
              for (let n = up(e); n && n !== document.body; n = up(n)) {
                const k = key(n);
                if (k) found.push(k);
              }
              return found;
            }""";

    /**
     * Browser function {@code e => cells}: how many grid rows' cells the element is in, itself included, crossing
     * shadow roots to their hosts ({@link com.vaadin.testing.unified.spi.ElementFacts#gridCells()}): each
     * {@code <vaadin-grid-cell-content>} slotted into a grid's body cell or details cell (a grid pro's and a crud's
     * too); a header's or a footer's cells don't count.
     */
    public static final String GRID_CELLS = """
            e => {
              const up = n => n.parentElement || (n.getRootNode() instanceof ShadowRoot ? n.getRootNode().host : null);
              let cells = 0;
              for (let n = e; n; n = up(n)) {
                if (n.localName === 'vaadin-grid-cell-content' && n.assignedSlot
                    && n.assignedSlot.closest('[part~="body-cell"], [part~="details-cell"]')) {
                  cells++;
                }
              }
              return cells;
            }""";

    /**
     * Browser function {@code e => decorative}: whether a screen reader skips the element as a control of its own
     * ({@link com.vaadin.testing.unified.spi.ElementFacts#decorative()}, #1132): it, or an element around it,
     * crossing shadow roots to their hosts, has {@code aria-hidden="true"}; or an element around it is a control, by
     * its tag ({@code <a>} with an {@code href} only) or role, that has a name, its accessible name or its text.
     */
    public static final String DECORATIVE = """
            e => {
              const accessibleName = %s;
              const tags = %s;
              const roles = %s;
              const up = n => n.parentElement || (n.getRootNode() instanceof ShadowRoot ? n.getRootNode().host : null);
              for (let n = e; n; n = up(n)) {
                if ((n.getAttribute('aria-hidden') || '').trim().toLowerCase() === 'true') return true;
              }
              const control = n => {
                const role = (n.getAttribute('role') || '').trim().split(/\\s+/)[0].toLowerCase();
                return role ? roles.includes(role)
                    : tags.includes(n.localName) && (n.localName !== 'a' || n.hasAttribute('href'));
              };
              const named = n => !!(accessibleName(n) || (n.textContent || '').trim());
              for (let n = up(e); n && n !== document.body; n = up(n)) {
                if (control(n) && named(n)) return true;
              }
              return false;
            }""".formatted(ACCESSIBLE_NAME, jsList(com.vaadin.testing.unified.spi.ElementFacts.CONTROL_TAGS),
                    jsList(com.vaadin.testing.unified.spi.ElementFacts.CONTROL_ROLES));

    /** A grid summary function that reads none: {@link #FACTS}' one. */
    public static final String NO_GRID_SUMMARY = "g => null";

    /**
     * Browser function {@code e => [visible, enabled, value, checked, invalid, errorMessage, readOnly, required,
     * opened, selectedTab]}: what {@link com.vaadin.testing.unified.spi.ElementFacts.State} holds, by the element's
     * tag as {@link ComponentStates} reads it one by one. Visible is Playwright's rule (a box, {@code visibility:
     * visible}, {@code display: contents} by its children), or an overlay host's {@code opened}; enabled is no
     * {@code disabled}. A selection field's value is the labels of its selected items as a user sees them: a combo
     * box's by its {@code itemLabelPath}, a radio button's label, a select's value button, a list box's items'
     * Item Names ({@link #ITEM_NAME}); a selected tab is its Item Name.
     * <p>
     * Then {@code count, columnHeaders}: a message list's message count, as {@link #MESSAGES} counts them, or a
     * grid's {@code [rowCount, headerCandidates]} as {@code gridSummary}, the Testing Tool's grid summary function,
     * reads them; both null for anything else, or when the grid can't be read so (#840). With
     * {@link #NO_GRID_SUMMARY}, a grid's are null. Then a grid's loaded rows ({@link #GRID_ROWS}), the states the
     * page marks on the element with ARIA ({@link #ARIA}), and last whether it has focus ({@link #HAS_FOCUS}, #1170).
     * <p>
     * {@code gridSummary} is {@code g => [rowCount, headerCandidates] | null} for an element with
     * {@code _getColumns()}, a grid. {@code headerCandidates} holds, for each column its
     * {@link com.vaadin.testing.unified.spi.GridAccess#columnHeaders()} lists, the raw header texts that column's
     * header may be read from: the Testing Tool's header rule then picks one
     * ({@link #facts(Object, java.util.function.Function)}). Null, or a throw, when the grid can't be read the way
     * its access reads it, such as a header cell that isn't rendered; the core then asks the access (#840).
     */
    public static String stateScript(String gridSummary) {
        return STATE_TEMPLATE.formatted(ITEM_NAME, jsList(ComponentStates.VALUE), jsList(ComponentStates.NOT_TEXT_INPUT),
                jsList(ComponentStates.SELECTION),
                jsList(ComponentStates.FIELD), jsList(ComponentStates.OPENS), gridSummary, GRID_ROWS, ARIA, HAS_FOCUS);
    }

    /**
     * Browser function {@code g => [rows, sortOrder]}: a grid's loaded rows for a View Diff (ADR 0027, #828), read
     * in the facts script after its summary, so they cost no round trip of their own. It never scrolls or loads.
     * <ul>
     * <li>The rows are the items vaadin-grid holds in its cache, what Flow has sent, each
     * {@code [key, index, cells, selected, detailsOpen]} with Flow's data key ({@code item.key}); the rendered rows
     * when the cache can't be reached. A tree grid's child rows are left out.</li>
     * <li>The cells are those of the columns {@code columnHeaders()} lists: the visible ones in display order, the
     * selection column left out. A column with a {@code path}, Flow's value column, is read from the item, as the
     * cell shows it, whether the row is rendered or not; any other from the rendered row's cell content
     * ({@code innerText}), and null in a row that isn't rendered.</li>
     * <li>{@code sortOrder} is {@code [[column, "asc" | "desc"], ...]}, the first sorted by first: each sorter in
     * a header cell of the column or a column group around it.</li>
     * </ul>
     */
    static final String GRID_ROWS = """
            g => {
              const columns = g._getColumns().filter(c => !c.hidden).sort((a, b) => a._order - b._order)
                  .filter(c => !c.localName.endsWith('selection-column'));
              const content = cell => {
                const slot = cell && cell.querySelector('slot');
                return slot ? g.querySelector(':scope > vaadin-grid-cell-content[slot="' + CSS.escape(slot.name) + '"]')
                    : null;
              };
              const rendered = new Map();
              for (const tr of (g._getRenderedRows ? g._getRenderedRows() : [])) {
                if (!tr.hidden && !tr.hasAttribute('loading') && tr._item) rendered.set(tr._item.key, tr);
              }
              const cellText = (item, column) => {
                if (column.path) {
                  const v = item[column.path];
                  return v == null ? '' : String(v);
                }
                const tr = rendered.get(item.key);
                const cell = tr && [...tr.children].find(td => td._column === column);
                const c = cell && content(cell);
                return c ? c.innerText : null;
              };
              const row = (item, index) => [String(item.key), index, columns.map(c => cellText(item, c)),
                  !!(g._isSelected && g._isSelected(item)), !!(g._isDetailsOpened && g._isDetailsOpened(item))];
              const rows = [];
              const cache = g._dataProviderController && g._dataProviderController.rootCache;
              if (cache && Array.isArray(cache.items)) {
                cache.items.forEach((item, i) => { if (item && item.key != null) rows.push(row(item, i)); });
              } else {
                for (const tr of rendered.values()) rows.push(row(tr._item, tr.index));
                rows.sort((a, b) => a[1] - b[1]);
              }
              const sorted = [];
              columns.forEach((column, i) => {
                for (let c = column; c && c.localName && c.localName.startsWith('vaadin-grid-column'); c = c.parentElement) {
                  const sorter = content(c._headerCell) && content(c._headerCell).querySelector('vaadin-grid-sorter');
                  if (sorter) {
                    if (sorter.direction) sorted.push([i, sorter.direction, sorter]);
                    break;
                  }
                }
              });
              const order = Array.isArray(g._sorters) ? g._sorters : [];
              const rank = s => order.indexOf(s) < 0 ? order.length : order.indexOf(s);
              sorted.sort((a, b) => rank(a[2]) - rank(b[2]));
              return [rows, sorted.map(s => [s[0], s[1]])];
            }""";

    private static final String STATE_TEMPLATE = """
            e => {
              const itemName = %s;
              const tag = e.localName;
              const VALUE = %s;
              const NOT_TEXT_INPUT = %s;
              const SELECTION = %s;
              const FIELD = %s;
              const OPENS = %s;
              const gridSummary = %s;
              const gridRows = %s;
              const aria = %s;
              const hasFocus = %s;
              const OVERLAY_HOSTS = ['vaadin-dialog', 'vaadin-confirm-dialog', 'vaadin-login-overlay', 'vaadin-notification'];
              const norm = t => (t || '').replace(/\\s+/g, ' ').trim();
              const textVisible = node => {
                const range = document.createRange();
                range.selectNode(node);
                const r = range.getBoundingClientRect();
                return r.width > 0 && r.height > 0;
              };
              const boxVisible = el => {
                const style = getComputedStyle(el);
                if (!style) return true;
                if (style.display === 'contents') {
                  for (let c = el.firstChild; c; c = c.nextSibling) {
                    if (c.nodeType === 1 && boxVisible(c)) return true;
                    if (c.nodeType === 3 && textVisible(c)) return true;
                  }
                  return false;
                }
                if (el.checkVisibility && !el.checkVisibility()) return false;
                if (style.visibility !== 'visible') return false;
                const r = el.getBoundingClientRect();
                return r.width > 0 && r.height > 0;
              };
              // a notification's card, rendered apart from it, is shown while its notification is open: its box can
              // measure as not shown while it animates in
              const owner = tag === 'vaadin-notification-card'
                  ? [...document.querySelectorAll('vaadin-notification')].find(n => n._card === e) : null;
              const visible = e.isConnected && (owner ? owner.opened === true
                  : OVERLAY_HOSTS.includes(tag) ? e.opened === true : boxVisible(e));
              const enabled = !(e.disabled === true || e.hasAttribute('disabled'));
              const label = i => i == null ? null : typeof i === 'string' ? i : String(i[e.itemLabelPath || 'label'] ?? '');
              const joined = labels => { const l = labels.filter(x => x != null && x !== ''); return l.length ? l.join(', ') : null; };
              let value = null;
              if (VALUE.includes(tag) || (tag === 'input' && !NOT_TEXT_INPUT.includes((e.getAttribute('type') || '').toLowerCase()))) {
                value = e.value == null ? null : String(e.value);
              } else if (tag === 'vaadin-combo-box') {
                value = joined([label(e.selectedItem)]);
              } else if (tag === 'vaadin-multi-select-combo-box') {
                value = joined((e.selectedItems || []).map(label));
              } else if (tag === 'vaadin-radio-group') {
                const r = e.querySelector('vaadin-radio-button[checked]');
                const l = r && r.querySelector(':scope > [slot="label"]');
                value = r ? joined([norm(l ? l.textContent : r.label)]) : null;
              } else if (tag === 'vaadin-select') {
                const b = e.querySelector(':scope > vaadin-select-value-button') || e._valueButton;
                // the text the closed select shows, without the hidden parts of a rendered item (#1224)
                const shown = n => n.nodeType === 3 ? n.data : n.nodeType !== 1 || n.hidden
                    || (n.style && n.style.display === 'none') ? '' : [...n.childNodes].map(shown).join('');
                value = e.value == null || e.value === '' || !b ? null
                    : joined([norm([...b.childNodes].map(shown).join(''))]);
              } else if (tag === 'vaadin-list-box') {
                const items = e.items || [...e.querySelectorAll(':scope > vaadin-item')];
                const selected = Array.isArray(e.selectedValues) ? e.selectedValues
                    : e.selected != null && e.selected >= 0 ? [e.selected] : [];
                value = joined(selected.map(i => items[i] ? itemName(items[i]) : null).sort());
              }
              let selectedTab = null;
              if (tag === 'vaadin-tabs' || tag === 'vaadin-tabsheet') {
                const bar = tag === 'vaadin-tabs' ? e : e.querySelector(':scope > vaadin-tabs');
                const tabs = bar ? bar.items || [...bar.querySelectorAll(':scope > vaadin-tab')] : [];
                const t = bar && bar.selected != null && bar.selected >= 0 ? tabs[bar.selected] : null;
                selectedTab = t ? itemName(t) : null;
              }
              const field = FIELD.includes(tag);
              const str = v => v == null ? null : String(v);
              let count = null;
              let headers = null;
              let rows = null;
              if (tag === 'vaadin-message-list') {
                count = (e.items || []).length;
              } else if (typeof e._getColumns === 'function') {
                let grid = null;
                try {
                  grid = gridSummary(e);
                } catch (error) {
                  grid = null;
                }
                if (grid && typeof grid[0] === 'number' && Array.isArray(grid[1])) {
                  [count, headers] = grid;
                  try {
                    rows = gridRows(e);
                  } catch (error) {
                    rows = null;
                  }
                }
              }
              return [visible, enabled, value, tag === 'vaadin-checkbox' && e.checked === true,
                  field && e.invalid === true, field ? str(e.errorMessage) : null, field && e.readonly === true,
                  field && e.required === true, OPENS.includes(tag) && e.opened === true, selectedTab,
                  count, headers, rows, aria(e), hasFocus(e)];
            }""";

    /**
     * Browser function {@code e => words}: the states the page marks on the element with ARIA, as
     * {@link com.vaadin.testing.unified.spi.ElementFacts#ariaStates} reads them (#1135).
     */
    static final String ARIA = """
            e => {
              const tag = e.localName;
              if (tag.startsWith('vaadin-') && tag !== 'vaadin-button') return [];
              const states = [];
              for (const name of %s) {
                const value = (e.getAttribute(name) || '').trim().toLowerCase();
                const word = name.substring('aria-'.length);
                if (name === 'aria-current') {
                  if (value !== '' && value !== 'false') states.push(value === 'true' ? word : word + ' ' + value);
                } else if (value === 'true') {
                  states.push(word);
                }
              }
              return states;
            }""".formatted(com.vaadin.testing.unified.spi.ElementFacts.ARIA_STATES.stream().map(v -> "'" + v + "'")
            .collect(java.util.stream.Collectors.joining(", ", "[", "]")));

    private static String jsList(java.util.Set<String> values) {
        return values.stream().sorted().map(v -> "'" + v + "'")
                .collect(java.util.stream.Collectors.joining(", ", "[", "]"));
    }

    /**
     * Browser function
     * {@code e => [label, text, placeholder, testId, accessibleName, ancestorTestId, ancestorId, internalPart, data,
     * id, node, state, gridCells, ancestors, decorative]}: what {@link com.vaadin.testing.unified.spi.ElementFacts} holds, for failure
     * messages and the Findable View; the text is {@link #TEXT}'s, without a tooltip. The ancestor is the
     * nearest one with a {@code data-testid} or an {@code id}, crossing shadow roots to their hosts. Whether it is
     * an internal part is {@link #INTERNAL_PART}'s, the node {@link #NODE}'s, the state
     * {@link #stateScript}'s with {@link #NO_GRID_SUMMARY} ({@link #factsScript} reads a grid summary), the grid
     * cells {@link #GRID_CELLS}', the nodes around it {@link #ANCESTORS}' and whether it is decorative {@link #DECORATIVE}'s.
     */
    public static final String FACTS = factsScript(NO_GRID_SUMMARY);

    /** {@link #FACTS}, with the state read by {@link #stateScript}{@code (gridSummary)}. */
    public static String factsScript(String gridSummary) {
        return FACTS_TEMPLATE.formatted(TEXT, ACCESSIBLE_NAME, LABEL, INTERNAL_PART, NODE, stateScript(gridSummary),
                GRID_CELLS, ANCESTORS, DECORATIVE);
    }

    private static final String FACTS_TEMPLATE = """
            e => {
              const text = %s;
              const accessibleName = %s;
              const label = %s;
              const internalPart = %s;
              const node = %s;
              const state = %s;
              const gridCells = %s;
              const ancestors = %s;
              const decorative = %s;
              const str = v => v == null ? null : String(v);
              const up = n => n.parentElement || (n.getRootNode() instanceof ShadowRoot ? n.getRootNode().host : null);
              let a = up(e);
              while (a && !a.getAttribute('data-testid') && !a.getAttribute('id')) a = up(a);
              return [str(label(e)), text(e), str(e.placeholder), e.getAttribute('data-testid'), accessibleName(e),
                  a ? a.getAttribute('data-testid') : null, a && !a.getAttribute('data-testid') ? a.getAttribute('id') : null,
                  internalPart(e),
                  Object.fromEntries([...e.attributes].filter(x => x.name.startsWith('data-') && x.name !== 'data-testid')
                      .map(x => [x.name, x.value])),
                  e.getAttribute('id'), node(e), state(e), gridCells(e), ancestors(e), decorative(e)];
            }""";

    /** {@link #FACTS}' result as {@link com.vaadin.testing.unified.spi.ElementFacts}, without column headers. */
    public static com.vaadin.testing.unified.spi.ElementFacts facts(Object result) {
        return facts(result, null);
    }

    /**
     * {@link #factsScript}'s result as {@link com.vaadin.testing.unified.spi.ElementFacts}: each grid column's
     * header is the one {@code header} picks of its candidates, as the Testing Tool's grid access picks it. With no
     * rule, a grid's state has no column headers, so the core asks the grid access for its summary.
     */
    public static com.vaadin.testing.unified.spi.ElementFacts facts(Object result,
            java.util.function.Function<List<String>, String> header) {
        List<?> values = (List<?>) result;
        String[] s = new String[8];
        for (int i = 0; i < s.length && i < values.size(); i++) {
            s[i] = values.get(i) == null ? null : String.valueOf(values.get(i));
        }
        java.util.Map<String, String> data = new java.util.HashMap<>();
        if (values.size() > 8 && values.get(8) instanceof java.util.Map<?, ?> m) {
            m.forEach((k, v) -> data.put(String.valueOf(k), v == null ? "" : String.valueOf(v)));
        }
        String id = values.size() > 9 && values.get(9) != null ? String.valueOf(values.get(9)) : null;
        return new com.vaadin.testing.unified.spi.ElementFacts(s[0], s[1], s[2], s[3], s[4], s[5], s[6],
                Boolean.parseBoolean(s[7]), data, id).with(values.size() > 10 ? node(values.get(10)) : null,
                values.size() > 11 ? state(values.get(11), header) : null)
                .withGridCells(values.size() > 12 && values.get(12) instanceof Number n ? n.intValue() : 0)
                .withAncestors(values.size() > 13 && values.get(13) instanceof List<?> nodes
                        ? nodes.stream().map(BrowserQueries::node).filter(java.util.Objects::nonNull).toList() : null)
                .withDecorative(values.size() > 14 && Boolean.TRUE.equals(values.get(14)));
    }

    /** {@link #NODE}'s result, or null. */
    static com.vaadin.testing.unified.spi.ElementFacts.Node node(Object result) {
        return result instanceof List<?> l && l.size() == 2 && l.get(0) instanceof Number ui
                && l.get(1) instanceof Number id ? new com.vaadin.testing.unified.spi.ElementFacts.Node(ui.intValue(),
                        id.intValue()) : null;
    }

    /** {@link #stateScript}'s result, or null; the column headers picked by {@code header}, whitespace normalised; none without it. */
    static com.vaadin.testing.unified.spi.ElementFacts.State state(Object result,
            java.util.function.Function<List<String>, String> header) {
        if (!(result instanceof List<?> l) || l.size() < 10) {
            return null;
        }
        java.util.function.IntPredicate flag = i -> Boolean.TRUE.equals(l.get(i));
        java.util.function.IntFunction<String> text = i -> l.get(i) == null ? null : String.valueOf(l.get(i));
        Integer count = l.size() > 10 && l.get(10) instanceof Number n ? n.intValue() : null;
        List<String> headers = null;
        if (header != null && l.size() > 11 && l.get(11) instanceof List<?> columns) {
            headers = new ArrayList<>();
            for (Object candidates : columns) {
                headers.add(Texts.asRead(header.apply(candidates instanceof List<?> c
                        ? c.stream().map(t -> t == null ? "" : String.valueOf(t)).toList() : List.of())));
            }
        }
        return new com.vaadin.testing.unified.spi.ElementFacts.State(flag.test(0), flag.test(1), text.apply(2),
                flag.test(3), flag.test(4), text.apply(5), flag.test(6), flag.test(7), flag.test(8), text.apply(9),
                count, headers, headers == null || l.size() <= 12 ? null : gridRows(l.get(12)),
                l.size() > 13 && l.get(13) instanceof List<?> aria ? aria.stream().map(String::valueOf).toList() : null,
                l.size() > 14 && flag.test(14));
    }

    /** {@link #GRID_ROWS}' result, or null when it isn't one. */
    static com.vaadin.testing.unified.spi.GridRows gridRows(Object result) {
        if (!(result instanceof List<?> read) || read.size() < 2 || !(read.get(0) instanceof List<?> rows)
                || !(read.get(1) instanceof List<?> sorted)) {
            return null;
        }
        List<com.vaadin.testing.unified.spi.GridRows.Row> parsed = new ArrayList<>();
        for (Object o : rows) {
            if (o instanceof List<?> r && r.size() >= 5 && r.get(1) instanceof Number index
                    && r.get(2) instanceof List<?> cells) {
                parsed.add(new com.vaadin.testing.unified.spi.GridRows.Row(String.valueOf(r.get(0)), index.intValue(),
                        cells.stream().map(c -> c == null ? null : String.valueOf(c)).toList(),
                        Boolean.TRUE.equals(r.get(3)), Boolean.TRUE.equals(r.get(4))));
            }
        }
        List<com.vaadin.testing.unified.spi.GridRows.Sort> order = new ArrayList<>();
        for (Object o : sorted) {
            if (o instanceof List<?> s && s.size() == 2 && s.get(0) instanceof Number column) {
                order.add(new com.vaadin.testing.unified.spi.GridRows.Sort(column.intValue(),
                        "asc".equals(s.get(1)) ? com.vaadin.flow.data.provider.SortDirection.ASCENDING
                                : com.vaadin.flow.data.provider.SortDirection.DESCENDING));
            }
        }
        return new com.vaadin.testing.unified.spi.GridRows(parsed, order);
    }

    /**
     * Browser function {@code selectors => booleans}: for each CSS selector, whether anything in the page can match
     * it, in the document or in the shadow root of an application's own element (a Template), at any depth; never
     * in the shadow roots of Vaadin's components and dev tools ({@link #APP_CONTENT}). One call tells which of
     * many lookups to run at all (ADR 0027): it may say yes for a lookup that then finds nothing, never no for one
     * that finds something. A selector the page can't parse says yes.
     */
    public static final String PRESENT = """
            selectors => {
              const roots = [document];
              for (let i = 0; i < roots.length; i++) {
                for (const el of roots[i].querySelectorAll('*')) {
                  if (el.shadowRoot && !/^(vaadin-|copilot-)/.test(el.localName)) roots.push(el.shadowRoot);
                }
              }
              return selectors.map(s => {
                try {
                  return roots.some(r => r.querySelector(s) !== null);
                } catch (error) {
                  return true;
                }
              });
            }""";

    /**
     * Browser function {@code (hosts, selectors) => booleans}: {@link #PRESENT} inside one Template, the only element
     * of {@code hosts}: for each CSS selector, whether anything can match it where a lookup inside the Template
     * searches ({@link #IN_TEMPLATE}, spec 04, "Templates"), its own shadow root and its light DOM, without the
     * {@code id} that the lookup then asks for. It may say yes for a lookup that then finds nothing, never no for
     * one that finds something. A selector it can't parse says yes; null when {@code hosts} isn't one element.
     */
    public static final String PRESENT_IN_TEMPLATE = """
            (hosts, selectors) => {
              if (hosts.length !== 1) return null;
              const host = hosts[0];
              const roots = host.shadowRoot ? [host.shadowRoot, host] : [host];
              return selectors.map(s => {
                try {
                  return roots.some(r => r.querySelector(s) !== null);
                } catch (error) {
                  return true;
                }
              });
            }""";

    /**
     * Whether {@link #PRESENT_IN_TEMPLATE} can tell which of these lookups to run: each searches inside the same
     * Template, {@code parent}, by a tag. The selectors to ask it are {@link #presenceSelectors}.
     */
    public static boolean canAskPresenceInTemplate(List<com.vaadin.testing.unified.spi.QuerySpec> specs,
            com.vaadin.testing.unified.UnifiedElement parent) {
        return !specs.isEmpty() && parent != null && specs.stream().allMatch(s -> s.parent() == parent
                && s.inTemplate() && s.tag() != null && !s.tag().isBlank() && !"*".equals(s.tag()));
    }

    /**
     * Whether {@link #PRESENT} can tell which of these lookups to run: each searches the whole page, by a tag. The
     * selectors to ask it are {@link #selector}s.
     */
    public static boolean canAskPresence(List<com.vaadin.testing.unified.spi.QuerySpec> specs) {
        return !specs.isEmpty() && specs.stream().allMatch(s -> s.parent() == null && !s.inTemplate()
                && s.tag() != null && !s.tag().isBlank() && !"*".equals(s.tag()));
    }

    /**
     * Each lookup's matches, run only when {@code present}, {@link #PRESENT}'s result for their {@link #selector}s,
     * says the page can have one; none for the others.
     */
    public static List<List<com.vaadin.testing.unified.UnifiedElement>> findPresent(
            List<com.vaadin.testing.unified.spi.QuerySpec> specs, Object present,
            java.util.function.Function<com.vaadin.testing.unified.spi.QuerySpec,
                    List<com.vaadin.testing.unified.UnifiedElement>> find) {
        List<?> flags = present instanceof List<?> l && l.size() == specs.size() ? l : null;
        List<List<com.vaadin.testing.unified.UnifiedElement>> found = new ArrayList<>();
        for (int i = 0; i < specs.size(); i++) {
            found.add(flags != null && Boolean.FALSE.equals(flags.get(i)) ? List.of() : find.apply(specs.get(i)));
        }
        return found;
    }

    /**
     * The selectors to ask {@link #PRESENT} about these lookups: {@link #selector}, with an attribute the lookup
     * wants without a value as {@code [name]}, so that {@code div[role]} isn't asked as any {@code div}.
     */
    public static List<String> presenceSelectors(List<com.vaadin.testing.unified.spi.QuerySpec> specs) {
        return specs.stream().map(s -> {
            StringBuilder selector = new StringBuilder(selector(s.tag(), s.filters()));
            for (Filter f : s.filters()) {
                if (f.kind() == Filter.Kind.ATTRIBUTE && f.value() == null && f.name() != null
                        && ATTRIBUTE_NAME.matcher(f.name()).matches()) {
                    selector.append('[').append(f.name()).append(']');
                }
            }
            return selector.toString();
        }).toList();
    }

    /**
     * Browser function {@code (host, selector) => elements}: where a lookup inside a Template searches (spec 04,
     * "Templates"). First the matches in the Template's shadow root that have an {@code id} or are under an element
     * that has one, as the {@code @Id} components the server knows are; {@code closest} stays in the shadow root,
     * and {@code querySelectorAll} doesn't enter the shadow roots of Templates nested in it. Then the matches in its
     * light DOM.
     */
    public static final String IN_TEMPLATE = """
            (host, selector) => {
              const shadow = host.shadowRoot
                  ? Array.from(host.shadowRoot.querySelectorAll(selector)).filter(e => e.closest('[id]'))
                  : [];
              return shadow.concat(Array.from(host.querySelectorAll(selector)));
            }""";

    /**
     * Whether an element is the app's content: false inside the shadow root of Vaadin's own components and dev
     * tools (Copilot), at any depth. Lookups don't enter shadow roots by themselves; a test enters a Template
     * explicitly (ADR 0012).
     */
    public static final String APP_CONTENT = """
            e => {
              for (let r = e.getRootNode(); r instanceof ShadowRoot; r = r.host.getRootNode()) {
                if (/^(vaadin-|copilot-)/.test(r.host.localName)) return false;
              }
              return true;
            }""";

    /**
     * Browser function {@code (element, overlayHosts) => boolean}: whether an element is inside an overlay host
     * that is closed, its nearest one among the {@code overlayHosts} selector (spec 04, "What a lookup sees"). A
     * dialog added to a layout stays in the page after it closes, with its content in its light DOM (#706). The
     * search goes up out of the shadow roots it is in, as a Template's content is the Template's host's.
     */
    public static final String IN_CLOSED_OVERLAY = """
            (e, overlayHosts) => {
              if (!overlayHosts) return false;
              const up = n => n.parentElement
                  || (n.parentNode instanceof ShadowRoot ? n.parentNode.host : null);
              for (let n = up(e); n; n = up(n)) {
                if (n.matches(overlayHosts)) return n.opened !== true;
              }
              return false;
            }""";

    /**
     * Browser function {@code (root, selector, overlayHosts) => elements}: the elements under {@code root} (the
     * whole document when null) that match a CSS selector, leaving out the content of closed overlay hosts
     * ({@link #IN_CLOSED_OVERLAY}). For a Testing Tool that queries with plain CSS, in the one call that finds the
     * candidates.
     */
    public static final String FIND = """
            (root, selector, overlayHosts) => {
              const inClosedOverlay = %s;
              return Array.from((root || document).querySelectorAll(selector))
                  .filter(e => !inClosedOverlay(e, overlayHosts));
            }""".formatted(IN_CLOSED_OVERLAY);

    /**
     * Browser function {@code (host, selector, overlayHosts) => elements}: {@link #IN_TEMPLATE}, leaving out the
     * content of closed overlay hosts ({@link #IN_CLOSED_OVERLAY}).
     */
    public static final String FIND_IN_TEMPLATE = """
            (host, selector, overlayHosts) => {
              const inClosedOverlay = %s;
              return (%s)(host, selector).filter(e => !inClosedOverlay(e, overlayHosts));
            }""".formatted(IN_CLOSED_OVERLAY, IN_TEMPLATE);

    /**
     * Browser function {@code (elements, {filters, overlayHosts, customField}) => indices} ({@link #match}): the
     * indices of the elements matching every filter, leaving out the shadow DOM of Vaadin's components and dev tools and the
     * content of closed overlay hosts ({@link #IN_CLOSED_OVERLAY}). Matching is as in {@link Filter#matches}.
     */
    public static final String MATCH = """
            (elements, arg) => {
              const filters = arg.filters;
              const text = %s;
              const accessibleName = %s;
              const formItemLabel = %s;
              const nativeLabel = %s;
              const innerFieldLabel = %s;
              const norm = v => v == null ? null : String(v).replace(/\\s+/g, ' ').trim();
              const matches = (actual, f) => {
                const a = norm(actual);
                if (a == null) return false;
                return f.exact ? a === f.value : a.toLowerCase().includes(f.value.toLowerCase());
              };
              const patterns = new Map();
              const pattern = f => {
                if (!patterns.has(f)) patterns.set(f, new RegExp(f.value, f.flags));
                return patterns.get(f);
              };
              const check = (e, f) => {
                switch (f.kind) {
                  case 'TEXT': return matches(text(e), f);
                  case 'TEXT_MATCHING': { const a = norm(text(e)); return a != null && pattern(f).test(a); }
                  // its own label, or the label of the FormLayout item holding it
                  // or a native form field's <label>s (#1128), or a custom field's one inner field's label (#1203)
                  case 'LABEL': return matches(e.label, f) || matches(formItemLabel(e), f) || matches(nativeLabel(e), f)
                      || arg.customField && matches(innerFieldLabel(e), f);
                  case 'PLACEHOLDER': return matches(e.placeholder, f);
                  case 'ACCESSIBLE_NAME': return matches(accessibleName(e), f);
                  case 'TEST_ID': return e.getAttribute('data-testid') === f.value;
                  case 'ID': return e.getAttribute('id') === f.value;
                  case 'CLASS_NAME': return e.classList.contains(f.value);
                  case 'THEME': return (e.getAttribute('theme') || '').split(/\\s+/).includes(f.value);
                  case 'ATTRIBUTE': return f.value == null ? e.hasAttribute(f.name) : e.getAttribute(f.name) === f.value;
                  case 'WITHOUT_ATTRIBUTE': return f.value == null ? !e.hasAttribute(f.name) : e.getAttribute(f.name) !== f.value;
                  default: return false;
                }
              };
              const appContent = %s;
              const inClosedOverlay = %s;
              const found = [];
              elements.forEach((e, i) => {
                if (appContent(e) && !inClosedOverlay(e, arg.overlayHosts) && filters.every(f => check(e, f))) {
                  found.push(i);
                }
              });
              return found;
            }""".formatted(TEXT, ACCESSIBLE_NAME, FORM_ITEM_LABEL, NATIVE_LABEL, INNER_FIELD_LABEL, APP_CONTENT,
                    IN_CLOSED_OVERLAY);

    /**
     * Browser function {@code (elements, {host, filters, overlayHosts, customField}) => indices}: {@link #MATCH}
     * for candidates a query found under a Template with CSS that enters every shadow root (Playwright's), keeping first only those
     * {@link #IN_TEMPLATE} would find: in the Template's own shadow root with an {@code id} on them or an ancestor
     * there, or in its light DOM.
     */
    public static final String MATCH_IN_TEMPLATE = """
            (elements, arg) => {
              const host = arg.host;
              const inside = e => e !== host && (host.shadowRoot && e.getRootNode() === host.shadowRoot
                  ? e.closest('[id]') !== null : host.contains(e));
              const kept = [];
              elements.forEach((e, i) => { if (inside(e)) kept.push(i); });
              const match = %s;
              return match(kept.map(i => elements[i]), arg).map(j => kept[j]);
            }""".formatted(MATCH);

    /** Whether an element is a Template: an element of the application's own with a shadow root. */
    private static final String IS_TEMPLATE = """
            e => !!e.shadowRoot && e.localName.includes('-') && !/^(vaadin-|copilot-)/.test(e.localName)""";

    /**
     * Browser function {@code (scope, inTemplate) => elements}: the Templates in a scope, not entering them; the
     * whole page when {@code scope} is null. {@code querySelectorAll} doesn't enter shadow roots, so Templates nested
     * in another are not found.
     */
    public static final String TEMPLATES = """
            (scope, inTemplate) => {
              const all = scope === null || scope === undefined ? Array.from(document.querySelectorAll('*'))
                  : inTemplate ? (%s)(scope, '*') : Array.from(scope.querySelectorAll('*'));
              return all.filter(%s);
            }""".formatted(IN_TEMPLATE, IS_TEMPLATE);

    /**
     * Browser function {@code (elements, {scope, inTemplate}) => indices}: {@link #TEMPLATES} for candidates found
     * with CSS that enters every shadow root (Playwright's): those in the scope's own tree, or as
     * {@link #MATCH_IN_TEMPLATE} keeps them inside a Template.
     */
    public static final String TEMPLATES_AMONG = """
            (elements, arg) => {
              const scope = arg.scope;
              const inside = e => scope === null || scope === undefined ? e.getRootNode() === document
                  : arg.inTemplate ? e !== scope && (scope.shadowRoot && e.getRootNode() === scope.shadowRoot
                      ? e.closest('[id]') !== null : scope.contains(e))
                  : e !== scope && scope.contains(e);
              const isTemplate = %s;
              const found = [];
              elements.forEach((e, i) => { if (inside(e) && isTemplate(e)) found.push(i); });
              return found;
            }""".formatted(IS_TEMPLATE);

    // ---------------------------------------------------------------- the batched view in one script (#872)

    /**
     * Which of a lookup's candidates count as matches at all, as its Testing Tool's support says, decided in the page
     * so that the batched view's script decides it as the lookup does ({@link ViewLookup}).
     */
    public enum Inclusion {
        /** Every candidate. */
        ALL,
        /** An overlay host whose overlay is open: its {@code opened} property is {@code true}. */
        OPENED,
        /** A {@code <vaadin-login-form>}, or an overlay host whose overlay is open ({@code UnifiedLogin}'s). */
        FORM_OR_OPENED
    }

    /**
     * One lookup of the whole page as the batched view's script runs it ({@link #viewFactsScript}), built by the
     * Testing Tool so that it finds what its own {@code find} finds, in the same order: the elements of the document
     * matching {@code selector} ({@code pierce}: also in every open shadow root, as Playwright's CSS finds them, the
     * document's first, then each shadow root's in the order of their hosts), without those inside a closed overlay
     * host of {@code outsideClosedOverlays} (a selector, or empty), that {@code include} includes, and that pass
     * {@link #MATCH} with {@code match} ({@link #match}; none to skip it), checked on their {@code content}
     * property's element when there is one (Selenium's notification card).
     */
    public record ViewLookup(String selector, boolean pierce, String outsideClosedOverlays, Inclusion include,
            Map<String, Object> match, String content) {

        /** The lookup as the script takes it. */
        public Map<String, Object> arg() {
            Map<String, Object> arg = new LinkedHashMap<>();
            arg.put("selector", selector);
            arg.put("pierce", pierce);
            arg.put("outsideClosedOverlays", outsideClosedOverlays == null ? "" : outsideClosedOverlays);
            arg.put("include", include.name());
            arg.put("match", match);
            arg.put("content", content == null ? "" : content);
            return arg;
        }
    }

    /**
     * The batched view's lookups as {@link #viewFactsScript}'s function takes them: {@code {lookups: [...]}}, null for
     * a lookup the Testing Tool runs on its own.
     */
    public static Map<String, Object> viewArg(List<ViewLookup> lookups) {
        List<Map<String, Object>> args = new ArrayList<>();
        for (ViewLookup lookup : lookups) {
            args.add(lookup == null ? null : lookup.arg());
        }
        Map<String, Object> arg = new LinkedHashMap<>();
        arg.put("lookups", args);
        return arg;
    }

    /**
     * Browser function {@code {lookups} => {href, lookups: [[facts, …] | null, …]}}: the batched view of View Diffs
     * in one round trip (ADR 0027, #872). The page's address, {@code location.href}, from which the Testing Tool reads
     * the path as its {@code currentPath} does (#880); and for each {@link ViewLookup}, its matches' facts as
     * {@link #factsScript}{@code (gridSummary)} reads them, the text and accessible name on the {@code content}
     * element when there is one; null for a lookup given as null, or whose selector the page can't parse, which the
     * Testing Tool then runs on its own. It returns facts only, no elements.
     */
    public static String viewFactsScript(String gridSummary) {
        return VIEW_FACTS_TEMPLATE.formatted(factsScript(gridSummary), MATCH, IN_CLOSED_OVERLAY);
    }

    private static final String VIEW_FACTS_TEMPLATE = """
            arg => {
              const facts = %s;
              const match = %s;
              const inClosedOverlay = %s;
              const query = (selector, pierce) => {
                if (!pierce) return Array.from(document.querySelectorAll(selector));
                let result = [];
                const inRoot = root => {
                  result = result.concat([...root.querySelectorAll(selector)]);
                  if (root.shadowRoot) inRoot(root.shadowRoot);
                  for (const el of root.querySelectorAll('*')) {
                    if (el.shadowRoot) inRoot(el.shadowRoot);
                  }
                };
                inRoot(document);
                return result;
              };
              const included = (include, e) => include === 'OPENED' ? e.opened === true
                  : include === 'FORM_OR_OPENED' ? e.localName === 'vaadin-login-form' || e.opened === true
                  : true;
              return {href: location.href, lookups: arg.lookups.map(l => {
                if (!l) return null;
                let found;
                try {
                  found = query(l.selector, l.pierce);
                } catch (error) {
                  return null;
                }
                const content = e => l.content ? e[l.content] || null : e;
                found = found.filter(e => !(l.outsideClosedOverlays && inClosedOverlay(e, l.outsideClosedOverlays))
                    && included(l.include, e));
                if (l.match) {
                  found = found.filter(e => content(e) !== null && match([content(e)], l.match).length === 1);
                }
                return found.map(e => {
                  const f = facts(e);
                  const c = content(e);
                  if (c && c !== e) {
                    const s = facts(c);
                    f[1] = s[1];
                    f[4] = s[4];
                  }
                  return f;
                });
              })};
            }""";

    /**
     * {@link #viewFactsScript}'s result for {@code lookups} lookups: the page's path, which {@code path} reads from
     * the page's address ({@code location.href}) the way the Testing Tool's {@code currentPath} reads it, null when
     * it can't (#880); and each lookup's facts, the grid headers picked by {@code header} as in
     * {@link #facts(Object, java.util.function.Function)}, and null for one the script didn't run. Null when the
     * result isn't one, so that the Testing Tool finds them all on its own.
     */
    public static com.vaadin.testing.unified.spi.ViewFacts viewFacts(Object result, int lookups,
            java.util.function.Function<List<String>, String> header,
            java.util.function.Function<String, String> path) {
        if (!(result instanceof Map<?, ?> view)) {
            return null;
        }
        List<List<com.vaadin.testing.unified.spi.ElementFacts>> facts = viewFacts(view.get("lookups"), lookups, header);
        if (facts == null) {
            return null;
        }
        String read;
        try {
            read = view.get("href") instanceof String href ? path.apply(href) : null;
        } catch (RuntimeException e) {
            read = null;
        }
        return new com.vaadin.testing.unified.spi.ViewFacts(read, facts);
    }

    private static List<List<com.vaadin.testing.unified.spi.ElementFacts>> viewFacts(Object result, int lookups,
            java.util.function.Function<List<String>, String> header) {
        if (!(result instanceof List<?> each) || each.size() != lookups) {
            return null;
        }
        List<List<com.vaadin.testing.unified.spi.ElementFacts>> facts = new ArrayList<>();
        for (Object one : each) {
            if (one == null) {
                facts.add(null);
                continue;
            }
            if (!(one instanceof List<?> matches) || !matches.stream().allMatch(List.class::isInstance)) {
                return null;
            }
            facts.add(matches.stream().map(m -> facts(m, header)).toList());
        }
        return facts;
    }
}
