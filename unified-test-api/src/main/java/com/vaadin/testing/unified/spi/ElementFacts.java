package com.vaadin.testing.unified.spi;

import com.vaadin.testing.unified.UnifiedElement;

/**
 * What a component shows a user, read for failure messages and the Findable View: the values the naming filters
 * match on, its own id, the nearest ancestor with a test id or an id, which tells several matches apart, and, when
 * the adapter reads them in the same round trip, the Flow state node it is bound to and its {@link State}. Any part
 * can be null.
 *
 * @param label the {@code label} property ({@link Filter.Kind#LABEL})
 * @param text the text, as {@link UnifiedElement#getText()} ({@link Filter.Kind#TEXT})
 * @param placeholder the {@code placeholder} property ({@link Filter.Kind#PLACEHOLDER})
 * @param testId the {@code data-testid} attribute ({@link Filter.Kind#TEST_ID})
 * @param accessibleName as {@link UnifiedElement#getAccessibleName()} ({@link Filter.Kind#ACCESSIBLE_NAME})
 * @param ancestorTestId the {@code data-testid} of the nearest ancestor that has a test id or an id
 * @param ancestorId the {@code id} of that ancestor
 * @param internalPart whether the element is an internal part of another component, which that component renders
 *        itself and the application did not create: in a browser, the {@code <vaadin-text-area>} a
 *        {@code <vaadin-message-input>} puts in its light DOM, or a {@code <vaadin-confirm-dialog>}'s own buttons.
 *        Browserless finds the application's components, and stands in for a ConfirmDialog's own buttons (#761),
 *        which are its only internal parts.
 * @param data the element's own {@code data-*} attributes but {@code data-testid}, by name: what tells alike
 *        components apart when nothing else does (#547); empty when the adapter doesn't read them
 * @param id the element's own {@code id}, as a browser reads it ({@link Filter.Kind#ID}): on Browserless also the id
 *        an {@code @Id} binding gave it in its Template (#609); null when it has none or the adapter doesn't read it
 * @param node the Flow state node the element is bound to, or its nearest bound host's when it has none of its own
 *        (an unbound part of a Template, a notification's card): what tells the same component apart in two
 *        Findable Views (ADR 0027); null when there is none or the adapter doesn't read it
 * @param state what the component shows of its state, read with the rest; null when the adapter doesn't read it,
 *        and the core then reads it through the Unified Element
 * @param gridCells how many grid rows' cells the element is in, itself included: 0 outside them, 1 in a cell or the
 *        details of a grid's row, 2 in a grid inside such a cell; never a header's or a footer's cells. In a browser,
 *        a {@code <vaadin-grid-cell-content>} slotted into a body or details cell; on Browserless, a component a
 *        Grid rendered for a row. The Findable View leaves out what is in more of them than its scope (#850); 0 when
 *        the adapter doesn't read it
 * @param ancestors the Flow state nodes of the bound elements around the element, nearest first, crossing shadow
 *        roots to their hosts, without the UI's own: what tells that a field is inside a dialog, so that a View Diff
 *        counts it on the dialog's line when both appear (ADR 0027). A notification's card is inside its
 *        notification. Empty when the adapter doesn't read them
 * @param decorative whether a screen reader skips the element as a control of its own (#1132): it, or an element
 *        around it, has {@code aria-hidden="true"}, or it is inside a control that has a name, as a button's icon
 *        or marker is ({@link #CONTROL_TAGS}, {@link #CONTROL_ROLES}). It is then no Unnamed Control (ADR 0038).
 *        False when the adapter doesn't read it
 */
public record ElementFacts(String label, String text, String placeholder, String testId, String accessibleName,
        String ancestorTestId, String ancestorId, boolean internalPart, java.util.Map<String, String> data,
        String id, Node node, State state, int gridCells, java.util.List<Node> ancestors, boolean decorative) {

    /**
     * The tags of the controls whose name a screen reader reads out for what is inside them, so that a nameless
     * element inside one that has a name is {@link #decorative()}: a button and a link, the HTML and the Vaadin ones.
     */
    public static final java.util.Set<String> CONTROL_TAGS = java.util.Set.of("button", "vaadin-button", "a",
            "vaadin-tab", "vaadin-side-nav-item", "vaadin-menu-bar-button");

    /** The roles that make an element such a control, as {@link #CONTROL_TAGS}' tags do. */
    public static final java.util.Set<String> CONTROL_ROLES = java.util.Set.of("button", "link", "tab", "menuitem",
            "menuitemcheckbox", "menuitemradio", "option");

    /** Facts that don't say whether the element is decorative. */
    public ElementFacts(String label, String text, String placeholder, String testId, String accessibleName,
            String ancestorTestId, String ancestorId, boolean internalPart, java.util.Map<String, String> data,
            String id, Node node, State state, int gridCells, java.util.List<Node> ancestors) {
        this(label, text, placeholder, testId, accessibleName, ancestorTestId, ancestorId, internalPart, data, id,
                node, state, gridCells, ancestors, false);
    }

    /** Facts without the Flow state nodes around the element. */
    public ElementFacts(String label, String text, String placeholder, String testId, String accessibleName,
            String ancestorTestId, String ancestorId, boolean internalPart, java.util.Map<String, String> data,
            String id, Node node, State state, int gridCells) {
        this(label, text, placeholder, testId, accessibleName, ancestorTestId, ancestorId, internalPart, data, id,
                node, state, gridCells, null);
    }

    /** Facts without the grid cells the element is in. */
    public ElementFacts(String label, String text, String placeholder, String testId, String accessibleName,
            String ancestorTestId, String ancestorId, boolean internalPart, java.util.Map<String, String> data,
            String id, Node node, State state) {
        this(label, text, placeholder, testId, accessibleName, ancestorTestId, ancestorId, internalPart, data, id,
                node, state, 0);
    }

    public ElementFacts {
        data = data == null ? java.util.Map.of() : java.util.Map.copyOf(data);
        ancestors = ancestors == null ? java.util.List.of() : java.util.List.copyOf(ancestors);
    }

    /**
     * A Flow state node: the UI's id, which a new UI restarts the node ids of, and the node's id in it, which stays
     * the same while the component lives, detached and attached again or not (#796).
     */
    public record Node(int ui, int id) {
        @Override
        public String toString() {
            return ui + ":" + id;
        }
    }

    /**
     * What a component shows a user of its state, as the Findable View prints it (spec 12, "Findable View"). A
     * part the component doesn't have is null or false.
     *
     * @param visible whether a user sees it, as {@link UnifiedElement#isVisible()}
     * @param enabled whether it is enabled, as {@link UnifiedElement#isEnabled()}
     * @param value what its field shows: a text or date field's {@code value}, or the labels of a selection field's
     *        selected items (combo box, multi-select combo box, radio button group, select, list box), sorted and
     *        joined with {@code ", "}; null when it shows none. Never a password field's.
     * @param checked a checkbox's {@code checked}
     * @param invalid whether the field says its value is invalid
     * @param errorMessage the error message it shows then
     * @param readOnly a field's {@code readonly}
     * @param required a field's {@code required}: its required indicator
     * @param opened whether a details, an accordion panel or a combo box's dropdown is open
     * @param selectedTab the Item Name of the selected tab of a tabs or a tab sheet
     * @param count a grid's total row count or a message list's message count, as its
     *        {@link GridAccess#rowCount()} or {@link MessageListAccess#messages()} counts them, without waiting for
     *        the grid to load; null when the adapter doesn't read it, and the core then asks the access
     * @param columnHeaders a grid's column headers, as its {@link GridAccess#columnHeaders()} reads them; null when
     *        the adapter doesn't read them, and the core then asks the access
     * @param rows a grid's loaded rows, for a View Diff (#828), read with its summary, the cells in the order of
     *        its column headers; null when the adapter doesn't read them here, and the core then asks the access's
     *        {@link GridAccess#loadedRows()}
     */
    public record State(boolean visible, boolean enabled, String value, boolean checked, boolean invalid,
            String errorMessage, boolean readOnly, boolean required, boolean opened, String selectedTab,
            Integer count, java.util.List<String> columnHeaders, GridRows rows) {

        public State {
            columnHeaders = columnHeaders == null ? null
                    : java.util.Collections.unmodifiableList(new java.util.ArrayList<>(columnHeaders));
        }

        /** A state without a grid's loaded rows. */
        public State(boolean visible, boolean enabled, String value, boolean checked, boolean invalid,
                String errorMessage, boolean readOnly, boolean required, boolean opened, String selectedTab,
                Integer count, java.util.List<String> columnHeaders) {
            this(visible, enabled, value, checked, invalid, errorMessage, readOnly, required, opened, selectedTab,
                    count, columnHeaders, null);
        }

        /** A state without a grid's or a message list's summary. */
        public State(boolean visible, boolean enabled, String value, boolean checked, boolean invalid,
                String errorMessage, boolean readOnly, boolean required, boolean opened, String selectedTab) {
            this(visible, enabled, value, checked, invalid, errorMessage, readOnly, required, opened, selectedTab,
                    null, null);
        }
    }

    /** Facts without the state node and the state. */
    public ElementFacts(String label, String text, String placeholder, String testId, String accessibleName,
            String ancestorTestId, String ancestorId, boolean internalPart, java.util.Map<String, String> data,
            String id) {
        this(label, text, placeholder, testId, accessibleName, ancestorTestId, ancestorId, internalPart, data, id,
                null, null);
    }

    /** These facts with the state node and the state read with them. */
    public ElementFacts with(Node node, State state) {
        return new ElementFacts(label, text, placeholder, testId, accessibleName, ancestorTestId, ancestorId,
                internalPart, data, id, node, state, gridCells, ancestors, decorative);
    }

    /** These facts with the number of grid rows' cells the element is in. */
    public ElementFacts withGridCells(int gridCells) {
        return new ElementFacts(label, text, placeholder, testId, accessibleName, ancestorTestId, ancestorId,
                internalPart, data, id, node, state, gridCells, ancestors, decorative);
    }

    /** These facts with the Flow state nodes around the element, nearest first. */
    public ElementFacts withAncestors(java.util.List<Node> ancestors) {
        return new ElementFacts(label, text, placeholder, testId, accessibleName, ancestorTestId, ancestorId,
                internalPart, data, id, node, state, gridCells, ancestors, decorative);
    }

    /** These facts saying whether the element is decorative: skipped by a screen reader as a control of its own. */
    public ElementFacts withDecorative(boolean decorative) {
        return new ElementFacts(label, text, placeholder, testId, accessibleName, ancestorTestId, ancestorId,
                internalPart, data, id, node, state, gridCells, ancestors, decorative);
    }

    /** Facts without the element's own id. */
    public ElementFacts(String label, String text, String placeholder, String testId, String accessibleName,
            String ancestorTestId, String ancestorId, boolean internalPart, java.util.Map<String, String> data) {
        this(label, text, placeholder, testId, accessibleName, ancestorTestId, ancestorId, internalPart, data, null);
    }

    /** Facts without {@code data-*} attributes. */
    public ElementFacts(String label, String text, String placeholder, String testId, String accessibleName,
            String ancestorTestId, String ancestorId, boolean internalPart) {
        this(label, text, placeholder, testId, accessibleName, ancestorTestId, ancestorId, internalPart, null);
    }

    /** Facts of an element the application created. */
    public ElementFacts(String label, String text, String placeholder, String testId, String accessibleName,
            String ancestorTestId, String ancestorId) {
        this(label, text, placeholder, testId, accessibleName, ancestorTestId, ancestorId, false);
    }

    /** The value a filter of this kind matches on, or null for kinds without one here. */
    public String value(Filter.Kind kind) {
        return switch (kind) {
            case LABEL -> label;
            case TEXT -> text;
            case PLACEHOLDER -> placeholder;
            case TEST_ID -> testId;
            case ACCESSIBLE_NAME -> accessibleName;
            case ID -> id;
            default -> null;
        };
    }

    /** One read per value, through the Unified Element; no ancestor, and not an internal part. */
    public static ElementFacts read(UnifiedElement e) {
        return new ElementFacts(e.getProperty("label"), e.getText(), e.getProperty("placeholder"),
                e.getAttribute("data-testid"), e.getAccessibleName(), null, null);
    }
}
