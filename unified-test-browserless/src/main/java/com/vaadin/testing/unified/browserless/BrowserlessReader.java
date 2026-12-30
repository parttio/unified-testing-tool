package com.vaadin.testing.unified.browserless;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.UI;
import com.vaadin.testing.unified.UnifiedElement;
import com.vaadin.testing.unified.spi.Filter;
import com.vaadin.testing.unified.spi.QuerySpec;
import java.util.ArrayList;
import java.util.List;

/**
 * Reads the components of a window as a browser reads its page: which ones a query matches, and each one's label,
 * placeholder, id and other facts. It only reads: the {@link BrowserlessSession} runs what a lookup makes the
 * application do. The accessible name is computed by {@link AccessibleNames}, the text by {@link ElementText}.
 */
final class BrowserlessReader {

    private final BrowserlessSession session;
    private final BrowserlessConfirmDialogButtons confirmDialogButtons = new BrowserlessConfirmDialogButtons();

    /**
     * What one walk found.
     *
     * @param matches the components each query matches, in document order
     * @param accordions the accordions a browser has in the page, that the walk passed
     */
    record Found(List<java.util.Set<Component>> matches,
            java.util.Set<com.vaadin.flow.component.accordion.Accordion> accordions) {}

    BrowserlessReader(BrowserlessSession session) {
        this.session = session;
    }

    /** The components under the roots each query matches, in the component tree and in the Grids' rendered cells. */
    Found find(List<Component> roots, List<QuerySpec> specs, boolean rootsIncluded) {
        java.util.Set<com.vaadin.flow.component.accordion.Accordion> accordions = new java.util.LinkedHashSet<>();
        List<java.util.Set<Component>> found = new ArrayList<>();
        specs.forEach(s -> found.add(new java.util.LinkedHashSet<>()));
        java.util.Set<com.vaadin.flow.component.grid.Grid<?>> grids = new java.util.LinkedHashSet<>();
        // one walk per root finds the matches and the Grids under it (#401)
        for (Component root : roots) {
            addAll(found, findIn(root, specs, rootsIncluded, grids, accordions));
        }
        // a Grid's cell components are not in the component tree: add those the grid rendered for the client,
        // as a browser has them in the page, and those of Grids inside them
        java.util.Set<com.vaadin.flow.component.grid.Grid<?>> seen = new java.util.HashSet<>(grids);
        for (com.vaadin.flow.component.grid.Grid<?> grid : grids) {
            addRenderedCells(grid, specs, found, seen, accordions);
        }
        return new Found(found, accordions);
    }

    private static void addAll(List<java.util.Set<Component>> into, List<List<Component>> found) {
        for (int i = 0; i < into.size(); i++) {
            into.get(i).addAll(found.get(i));
        }
    }

    /**
     * Adds the accordion, or those in the Template, which a lookup doesn't enter. Not an invisible one: Flow sends a
     * browser nothing of it until it is shown.
     */
    private static void addAccordions(Component c,
            java.util.Set<com.vaadin.flow.component.accordion.Accordion> accordions) {
        if (c instanceof com.vaadin.flow.component.accordion.Accordion accordion) {
            if (BrowserlessInternals.isEffectivelyVisible(c)) {
                accordions.add(accordion);
            }
        } else if (c instanceof com.vaadin.flow.component.littemplate.LitTemplate) {
            for (Component root : templateRoots(c)) {
                BrowserlessInternals.walkAll(root).forEach(inside -> addAccordions(inside, accordions));
            }
        }
    }

    /**
     * Where a lookup inside a Template searches (spec 04, "Templates"): the components bound to its template with
     * {@code @Id}, which Flow keeps as virtual children and Browserless Test's own walk leaves out, then its light
     * DOM children. Each is searched with what is under it, but not inside a Template nested in it.
     */
    static List<Component> templateRoots(Component template) {
        List<Component> roots = new ArrayList<>();
        com.vaadin.flow.internal.StateNode node = template.getElement().getNode();
        if (node.hasFeature(com.vaadin.flow.internal.nodefeature.VirtualChildrenList.class)) {
            var virtual = node.getFeature(com.vaadin.flow.internal.nodefeature.VirtualChildrenList.class);
            for (int i = 0; i < virtual.size(); i++) {
                com.vaadin.flow.dom.Element child = com.vaadin.flow.dom.Element.get(virtual.get(i));
                if (injectedId(child) != null) {
                    child.getComponent().ifPresent(roots::add);
                }
            }
        }
        template.getChildren().forEach(roots::add);
        return roots;
    }

    /**
     * The id a browser reads on the element: its {@code id} attribute, or the id of the template element it is bound
     * to with {@code @Id}, which Flow keeps in the binding and doesn't set as an attribute on the server.
     */
    static String idOf(com.vaadin.flow.dom.Element element) {
        String id = element.getAttribute("id");
        return id != null ? id : injectedId(element);
    }

    /** The id an {@code @Id} binding gave the element in its template, or null when it has none. */
    private static String injectedId(com.vaadin.flow.dom.Element element) {
        if (!element.isVirtualChild()) {
            return null;
        }
        com.vaadin.flow.internal.StateNode node = element.getNode();
        var payload = node.hasFeature(com.vaadin.flow.internal.nodefeature.ElementData.class)
                ? node.getFeature(com.vaadin.flow.internal.nodefeature.ElementData.class).getPayload() : null;
        return payload != null && com.vaadin.flow.internal.nodefeature.NodeProperties.INJECT_BY_ID.equals(
                payload.path(com.vaadin.flow.internal.nodefeature.NodeProperties.TYPE).asString(null))
                ? payload.path(com.vaadin.flow.internal.nodefeature.NodeProperties.PAYLOAD).asString(null) : null;
    }

    /**
     * In the JVM, so no round trips to save: the element's values, its own id as a browser reads it (that of its
     * {@code @Id} binding too), and its nearest ancestor with a test id or id.
     * Every element found is a component of the application's, so not an internal part, but for a ConfirmDialog's
     * own buttons, which the web component makes (#761).
     */
    List<com.vaadin.testing.unified.spi.ElementFacts> facts(List<UnifiedElement> elements) {
        return elements.stream().map(e -> {
            com.vaadin.testing.unified.spi.ElementFacts own = com.vaadin.testing.unified.spi.ElementFacts.read(e);
            String testId = null;
            String id = null;
            if (e instanceof BrowserlessElement b) {
                // a ConfirmDialog's own button is inside its dialog, though not in the component tree
                Component first = b.component() instanceof BrowserlessConfirmDialogButtons.BuiltInButton builtIn
                        ? builtIn.dialog() : b.component().getParent().orElse(null);
                for (Component c = first; c != null; c = c.getParent().orElse(null)) {
                    testId = c.getElement().getAttribute("data-testid");
                    id = idOf(c.getElement());
                    if (testId != null || id != null) {
                        break;
                    }
                }
            }
            String label = own.label();
            if (e instanceof BrowserlessElement field) {
                label = label(label, field.component());
            }
            java.util.Map<String, String> data = new java.util.HashMap<>();
            String ownId = null;
            if (e instanceof BrowserlessElement b3) {
                com.vaadin.flow.dom.Element el = b3.component().getElement();
                el.getAttributeNames().filter(n -> n.startsWith("data-") && !n.equals("data-testid"))
                        .forEach(n -> data.put(n, el.getAttribute(n)));
                ownId = idOf(el);
            }
            String placeholder = own.placeholder();
            if (placeholder == null && e instanceof BrowserlessElement field) {
                placeholder = placeholderOf(field.component().getElement());
            }
            return new com.vaadin.testing.unified.spi.ElementFacts(label, own.text(), placeholder,
                    own.testId(), own.accessibleName(), testId, testId == null ? id : null,
                    e instanceof BrowserlessElement b4
                            && b4.component() instanceof BrowserlessConfirmDialogButtons.BuiltInButton,
                    data, ownId).with(e instanceof BrowserlessElement b5 ? node(b5.component()) : null, state(e))
                    .withGridCells(e instanceof BrowserlessElement b6 ? gridCells(b6.component()) : 0)
                    .withAncestors(e instanceof BrowserlessElement b7 ? ancestors(b7.component()) : null)
                    .withDecorative(e instanceof BrowserlessElement b8 && decorative(b8.component()));
        }).toList();
    }

    /**
     * Whether a screen reader skips the component as a control of its own, as a browser reads it (#1132): it, or a
     * component around it, has {@code aria-hidden="true"}; or a component around it is a control, by its tag
     * ({@code <a>} with an {@code href} only) or role, that has a name: its accessible name
     * ({@link AccessibleNames}) or its text.
     */
    static boolean decorative(Component component) {
        for (Component c = component; c != null; c = c.getParent().orElse(null)) {
            String hidden = c.getElement().getAttribute("aria-hidden");
            if (hidden != null && hidden.strip().equalsIgnoreCase("true")) {
                return true;
            }
        }
        for (Component c = component.getParent().orElse(null); c != null && !(c instanceof UI);
                c = c.getParent().orElse(null)) {
            com.vaadin.flow.dom.Element el = c.getElement();
            String role = el.getAttribute("role");
            role = role == null || role.isBlank() ? null
                    : role.strip().split("\\s+")[0].toLowerCase(java.util.Locale.ROOT);
            boolean control = role != null ? com.vaadin.testing.unified.spi.ElementFacts.CONTROL_ROLES.contains(role)
                    : com.vaadin.testing.unified.spi.ElementFacts.CONTROL_TAGS.contains(el.getTag())
                            && (!el.getTag().equals("a") || el.hasAttribute("href"));
            if (control && (AccessibleNames.of(c, java.util.Optional::empty) != null
                    || !el.getTextRecursively().isBlank())) {
                return true;
            }
        }
        return false;
    }

    /**
     * The Flow state nodes of the components around this one, nearest first, without the UI's (ADR 0027): a
     * ConfirmDialog's own button is inside its dialog.
     */
    static java.util.List<com.vaadin.testing.unified.spi.ElementFacts.Node> ancestors(Component component) {
        java.util.List<com.vaadin.testing.unified.spi.ElementFacts.Node> nodes = new java.util.ArrayList<>();
        Component c = component instanceof BrowserlessConfirmDialogButtons.BuiltInButton builtIn ? builtIn.dialog()
                : component.getParent().orElse(null);
        for (; c != null && !(c instanceof UI); c = c.getParent().orElse(null)) {
            int id = c.getElement().getNode().getId();
            java.util.Optional<UI> ui = c.getUI();
            if (id >= 0 && ui.isPresent()) {
                nodes.add(new com.vaadin.testing.unified.spi.ElementFacts.Node(ui.get().getUIId(), id));
            }
        }
        return nodes;
    }

    /**
     * How many grid rows' cells the component is in, itself included (#850): each component on its way up that a
     * Grid rendered for a row, in a component column or as the row's details. Flow keeps those in a container element
     * of their own, a virtual child of the column's or the grid's element; a header's or a footer's component is a
     * virtual child of the column itself.
     */
    static int gridCells(Component component) {
        int cells = 0;
        for (Component c = component; c != null; c = c.getParent().orElse(null)) {
            com.vaadin.flow.dom.Element container = c.getElement().getParent();
            com.vaadin.flow.dom.Element owner = container == null ? null : container.getParent();
            if (owner != null && container.isVirtualChild() && container.getComponent().isEmpty()
                    && owner.getComponent().filter(o -> o instanceof com.vaadin.flow.component.grid.Grid.Column<?>
                            || o instanceof com.vaadin.flow.component.grid.Grid<?>).isPresent()) {
                cells++;
            }
        }
        return cells;
    }

    /**
     * The Flow state node of the component, or of its nearest ancestor with one: a ConfirmDialog's own button has
     * its dialog's (#796). Null when it isn't attached to a UI.
     */
    static com.vaadin.testing.unified.spi.ElementFacts.Node node(Component component) {
        Component c = component instanceof BrowserlessConfirmDialogButtons.BuiltInButton builtIn ? builtIn.dialog()
                : component;
        for (; c != null; c = c.getParent().orElse(null)) {
            int id = c.getElement().getNode().getId();
            java.util.Optional<UI> ui = c.getUI();
            if (id >= 0 && ui.isPresent()) {
                return new com.vaadin.testing.unified.spi.ElementFacts.Node(ui.get().getUIId(), id);
            }
        }
        return null;
    }

    /**
     * The component's state, read in the JVM: as the core reads it through the element, but the selected items of
     * a ListBox, which has no selection access, by its item label generator, as a browser shows them.
     */
    @SuppressWarnings({ "unchecked", "rawtypes" })
    private static com.vaadin.testing.unified.spi.ElementFacts.State state(UnifiedElement e) {
        com.vaadin.testing.unified.spi.ElementFacts.State state = com.vaadin.testing.unified.internal.ComponentStates
                .read(e);
        if (!(e instanceof BrowserlessElement b)) {
            return state;
        }
        String value = switch (b.component()) {
            case com.vaadin.flow.component.listbox.ListBoxBase<?, ?, ?> box -> labels(box.getValue(),
                    (com.vaadin.flow.component.ItemLabelGenerator) box.getItemLabelGenerator());
            default -> state.value();
        };
        return new com.vaadin.testing.unified.spi.ElementFacts.State(state.visible(), state.enabled(), value,
                state.checked(), state.invalid(), state.errorMessage(), state.readOnly(), state.required(),
                state.opened(), state.selectedTab()).withAria(state.aria()).withFocused(state.focused());
    }

    /**
     * The labels of the selected items, as {@link com.vaadin.testing.unified.internal.ComponentStates#joined}:
     * sorted, since a multi-select list box keeps its value in a {@code HashSet}, a browser in the order picked.
     */
    private static String labels(Object value, com.vaadin.flow.component.ItemLabelGenerator<Object> labels) {
        java.util.Collection<?> items = value == null ? List.of()
                : value instanceof java.util.Collection<?> c ? c : List.of(value);
        return com.vaadin.testing.unified.internal.ComponentStates.joined(items.stream()
                .map(i -> labels != null ? labels.apply(i) : String.valueOf(i)).filter(java.util.Objects::nonNull)
                .sorted().toList());
    }

    /**
     * Its placeholder: the {@code placeholder} property a Vaadin field has, else the attribute a native
     * {@code <input>} has (Flow's {@code Input.setPlaceholder}), which a browser reflects as the property (#1128).
     */
    static String placeholderOf(com.vaadin.flow.dom.Element e) {
        String property = e.getProperty("placeholder");
        return property != null ? property : e.getAttribute("placeholder");
    }

    /**
     * The label of the FormLayout item holding the component ({@code formLayout.addFormItem(field, "Name")}): the
     * text of the {@code <vaadin-form-item>}'s {@code slot="label"} child, as a browser reads it; null outside a
     * form item.
     */
    static String formItemLabel(Component c) {
        return c.getElement().getParent() == null || !"vaadin-form-item".equals(c.getElement().getParent().getTag())
                ? null
                : c.getElement().getParent().getChildren().filter(l -> "label".equals(l.getAttribute("slot")))
                        .findFirst().map(l -> com.vaadin.testing.unified.internal.BrowserQueries.normalize(ElementText.of(l))).orElse(null);
    }

    /**
     * The one label a component has, as a browser's {@code BrowserQueries.LABEL} reads it: its {@code label} property,
     * else the label of the FormLayout item holding it, else a native form field's {@code <label>}s (#1128). A
     * {@code withLabel(..)} lookup takes any of them: {@link #hasLabel}.
     */
    private static String label(String property, Component c) {
        if (property != null && !property.isBlank()) {
            return property;
        }
        String formItem = formItemLabel(c);
        return formItem != null ? formItem : AccessibleNames.nativeLabel(c);
    }

    /** The {@link #label} a component has of its own, or null when it is blank. */
    private static String ownLabel(Component c) {
        String label = label(c.getElement().getProperty("label"), c);
        return label == null || label.isBlank() ? null : label;
    }

    /**
     * Whether a {@code withLabel(..)} filter finds the component, as a browser's {@code BrowserQueries.MATCH} does: by
     * any of the labels {@link #label} picks one from, whitespace normalised (#707), by a {@code <label for>}
     * (Browserless's own check), or for a custom field by the label of its one inner field (#1203).
     */
    private static boolean hasLabel(Component c, Filter f, boolean customField) {
        return f.matches(c.getElement().getProperty("label"))
                || f.exact() && com.vaadin.browserless.ElementConditions.hasLabel(f.value()).test(c)
                || f.matches(formItemLabel(c)) || f.matches(AccessibleNames.nativeLabel(c))
                || customField && f.matches(innerFieldLabel(c));
    }

    /**
     * For a custom field without a label of its own, that of the one visible field inside it (#1203), as a browser's
     * {@code BrowserQueries.INNER_FIELD_LABEL} reads it; null when it has its own, or holds no field or several.
     */
    private static String innerFieldLabel(Component c) {
        if (ownLabel(c) != null) {
            return null;
        }
        List<Component> fields = innerFields(c).limit(2).toList();
        if (fields.size() != 1) {
            return null;
        }
        String label = ownLabel(fields.get(0));
        return label != null ? label : innerFieldLabel(fields.get(0));
    }

    /** The visible fields under {@code c}, a field inside another field left out: it is that field's own part. */
    private static java.util.stream.Stream<Component> innerFields(Component c) {
        return c.getChildren().filter(Component::isVisible)
                .flatMap(child -> isField(child) ? java.util.stream.Stream.of(child) : innerFields(child));
    }

    /** A Vaadin field, whose web component has a label and a helper text, or a native one. */
    private static boolean isField(Component c) {
        return c instanceof com.vaadin.flow.component.HasLabel && c instanceof com.vaadin.flow.component.HasHelper
                || AccessibleNames.isNativeField(c.getElement());
    }

    /**
     * Each query's matching components under {@code root}, and {@code root} itself when {@code includeRoot}, in one
     * walk that also adds to {@code grids} the Grids it passes: {@code root} if it is one, and the visible ones
     * under it, as Browserless Test's own query finds them; and to {@code accordions} the accordions.
     */
    private List<List<Component>> findIn(Component root, List<QuerySpec> specs, boolean includeRoot,
            java.util.Set<com.vaadin.flow.component.grid.Grid<?>> grids,
            java.util.Set<com.vaadin.flow.component.accordion.Accordion> accordions) {
        List<BrowserlessComponents.Support> supports = specs.stream()
                .map(spec -> BrowserlessComponents.of(spec.componentType())).toList();
        List<List<Component>> found = new ArrayList<>();
        // an open ConfirmDialog's own buttons, which are not in the component tree, follow its content (#761)
        List<List<Component>> builtIn = new ArrayList<>();
        boolean[] buttons = new boolean[specs.size()];
        // each query's tags, or null for any: read once, as the Findable View asks for some 50 types on each component
        List<List<String>> tags = new ArrayList<>();
        for (int i = 0; i < specs.size(); i++) {
            found.add(new ArrayList<>());
            builtIn.add(new ArrayList<>());
            tags.add(queriedTags(specs.get(i)));
            buttons[i] = specs.get(i).componentType()
                    .isAssignableFrom(BrowserlessConfirmDialogButtons.BuiltInButton.class);
        }
        for (Component c : BrowserlessInternals.walkAll(root)) {
            List<Component> dialogButtons = null;
            String tag = tagOf(c);
            for (int i = 0; i < specs.size(); i++) {
                QuerySpec spec = specs.get(i);
                if ((c != root || includeRoot) && spec.componentType().isInstance(c)
                        && isQueriedTag(tag, tags.get(i))
                        && supports.get(i).include(c)
                        && spec.filters().stream().allMatch(f -> matches(c, f, spec))) {
                    found.get(i).add(c);
                }
                if (buttons[i] && c instanceof com.vaadin.flow.component.confirmdialog.ConfirmDialog dialog) {
                    if (dialogButtons == null) {
                        dialogButtons = confirmDialogButtons.of(dialog);
                    }
                    for (Component b : dialogButtons) {
                        if (isQueriedTag(tagOf(b), tags.get(i))
                                && spec.filters().stream().allMatch(f -> matches(b, f, spec))) {
                            builtIn.get(i).add(b);
                        }
                    }
                }
            }
            if (c instanceof com.vaadin.flow.component.grid.Grid<?> grid
                    && (c == root || BrowserlessInternals.isEffectivelyVisible(c))) {
                grids.add(grid);
            }
            addAccordions(c, accordions);
        }
        for (int i = 0; i < specs.size(); i++) {
            found.get(i).addAll(builtIn.get(i));
        }
        return found;
    }

    /**
     * A tag the component class doesn't declare narrows the class, as it does in a browser: {@code UnifiedLink} is
     * {@code @UnifiedComponent(value = Component.class, tag = "a")}, so a RouterLink, an Anchor or any other
     * {@code <a>}. A class's own {@code @Tag} narrows it too: a subclass with another tag is not found as it, since a
     * browser finds it by its own tag; an {@code AccordionPanel} extends {@code Details} but is not a
     * {@code UnifiedDetails}, a {@code DrawerToggle} extends {@code Button} but is not a {@code UnifiedButton} (#838).
     * A tag list matches any of its tags: {@code UnifiedLogin} is a {@code LoginOverlay} or a {@code LoginForm}. A
     * {@code Text} component is a text node, with no tag, so it never matches a tag (#603).
     */
    private static boolean isQueriedTag(String tag, List<String> queried) {
        return queried == null || tag != null && queried.stream().anyMatch(tag::equalsIgnoreCase);
    }

    /** The tags a query's component may have, or null when any will do. */
    private static List<String> queriedTags(QuerySpec spec) {
        String tag = spec.tag();
        return tag == null || "*".equals(tag) ? null : com.vaadin.testing.unified.internal.BrowserQueries.tags(tag);
    }

    /** The component's tag, or null for a text node. */
    private static String tagOf(Component c) {
        com.vaadin.flow.dom.Element element = c.getElement();
        return element.isTextNode() ? null : element.getTag();
    }

    private boolean matches(Component c, Filter f, QuerySpec spec) {
        // as a browser is told: by the lookup's component type
        boolean customField = com.vaadin.flow.component.customfield.CustomField.class
                .isAssignableFrom(spec.componentType());
        com.vaadin.flow.dom.Element e = c.getElement();
        return switch (f.kind()) {
            case LABEL -> hasLabel(c, f, customField);
            // getText(), as in a browser: Browserless's own withText reads the element's own text only
            case TEXT, TEXT_MATCHING -> f.matches(new BrowserlessElement(session, c).getText());
            case PLACEHOLDER -> f.matches(placeholderOf(e));
            case TEST_ID -> f.value().equals(e.getAttribute("data-testid"));
            case ID -> f.value().equals(idOf(e));
            case CLASS_NAME -> e.getClassList().contains(f.value());
            case THEME -> {
                String theme = e.getAttribute("theme");
                yield theme != null && java.util.Arrays.asList(theme.split("\\s+")).contains(f.value());
            }
            case ATTRIBUTE -> f.value() == null ? e.hasAttribute(f.name()) : f.value().equals(e.getAttribute(f.name()));
            case WITHOUT_ATTRIBUTE -> f.value() == null ? !e.hasAttribute(f.name()) : !f.value().equals(e.getAttribute(f.name()));
            case ACCESSIBLE_NAME -> f.matches(new BrowserlessElement(session, c).getAccessibleName());
        };
    }

    /** How many rows of a grid are checked for rendered cell components, at most. */
    private static final int GRID_ROWS_CHECKED = 500;

    /**
     * Adds to {@code found} the matches among the components {@code grid} has rendered for the rows the client
     * has, in its component columns (what a browser has in the page), then those of Grids inside them.
     */
    @SuppressWarnings({ "unchecked", "rawtypes" })
    private void addRenderedCells(com.vaadin.flow.component.grid.Grid<?> grid, List<QuerySpec> specs,
            List<java.util.Set<Component>> found, java.util.Set<com.vaadin.flow.component.grid.Grid<?>> seen,
            java.util.Set<com.vaadin.flow.component.accordion.Accordion> accordions) {
        List<com.vaadin.flow.component.grid.Grid.Column<?>> columns = (List) grid.getColumns().stream()
                .filter(c -> c.isVisible() && c.getRenderer() instanceof com.vaadin.flow.data.renderer.ComponentRenderer)
                .toList();
        if (columns.isEmpty()) {
            return;
        }
        com.vaadin.flow.data.provider.DataCommunicator<Object> communicator =
                (com.vaadin.flow.data.provider.DataCommunicator<Object>) grid.getDataCommunicator();
        com.vaadin.flow.component.grid.GridTester<?, Object> tester =
                (com.vaadin.flow.component.grid.GridTester<?, Object>) (Object) session.window().test(grid);
        int size = Math.min(tester.size(), GRID_ROWS_CHECKED);
        for (int row = 0; row < size; row++) {
            Object item = tester.getRow(row);
            if (!communicator.isItemActive(item)) {
                continue;
            }
            String key = communicator.getKeyMapper().key(item);
            for (com.vaadin.flow.component.grid.Grid.Column<?> column : columns) {
                Component cell = com.vaadin.browserless.internal.RenderedComponentSupport.getRenderedComponent(column, key);
                if (cell != null) {
                    java.util.Set<com.vaadin.flow.component.grid.Grid<?>> inner = new java.util.LinkedHashSet<>();
                    addAll(found, findIn(cell, specs, true, inner, accordions));
                    for (com.vaadin.flow.component.grid.Grid<?> nested : inner) {
                        if (seen.add(nested)) {
                            addRenderedCells(nested, specs, found, seen, accordions);
                        }
                    }
                }
            }
        }
    }
}
