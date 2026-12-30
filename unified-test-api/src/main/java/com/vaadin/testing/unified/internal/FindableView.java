package com.vaadin.testing.unified.internal;

import com.vaadin.flow.component.Component;
import com.vaadin.testing.unified.Scope;
import com.vaadin.testing.unified.UnifiedComponent;
import com.vaadin.testing.unified.UnifiedElement;
import com.vaadin.testing.unified.component.UnifiedBigDecimalField;
import com.vaadin.testing.unified.component.UnifiedButton;
import com.vaadin.testing.unified.component.UnifiedCheckbox;
import com.vaadin.testing.unified.component.UnifiedComboBox;
import com.vaadin.testing.unified.component.UnifiedContainer;
import com.vaadin.testing.unified.component.UnifiedCustomField;
import com.vaadin.testing.unified.component.UnifiedDatePicker;
import com.vaadin.testing.unified.component.UnifiedDateTimePicker;
import com.vaadin.testing.unified.component.UnifiedAccordionPanel;
import com.vaadin.testing.unified.component.UnifiedDetails;
import com.vaadin.testing.unified.component.UnifiedDrawerToggle;
import com.vaadin.testing.unified.component.UnifiedHeading;
import com.vaadin.testing.unified.component.UnifiedLink;
import com.vaadin.testing.unified.component.UnifiedList;
import com.vaadin.testing.unified.component.UnifiedListItem;
import com.vaadin.testing.unified.component.UnifiedConfirmDialog;
import com.vaadin.testing.unified.component.UnifiedLogin;
import com.vaadin.testing.unified.component.UnifiedDialog;
import com.vaadin.testing.unified.component.UnifiedOverlayDialog;
import com.vaadin.testing.unified.component.UnifiedGrid;
import com.vaadin.testing.unified.component.UnifiedNav;
import com.vaadin.testing.unified.component.UnifiedMain;
import com.vaadin.testing.unified.component.UnifiedFooter;
import com.vaadin.testing.unified.component.UnifiedHeader;
import com.vaadin.testing.unified.component.UnifiedAside;
import com.vaadin.testing.unified.component.UnifiedArticle;
import com.vaadin.testing.unified.component.UnifiedSection;
import com.vaadin.testing.unified.component.UnifiedNativeButton;
import com.vaadin.testing.unified.component.UnifiedNativeInput;
import com.vaadin.testing.unified.component.UnifiedVideo;
import com.vaadin.testing.unified.component.UnifiedImage;
import com.vaadin.testing.unified.component.UnifiedParagraph;
import com.vaadin.testing.unified.component.UnifiedSpan;
import com.vaadin.testing.unified.component.UnifiedDiv;
import com.vaadin.testing.unified.component.UnifiedIntegerField;
import com.vaadin.testing.unified.component.UnifiedMenuBar;
import com.vaadin.testing.unified.component.UnifiedMessageInput;
import com.vaadin.testing.unified.component.UnifiedMessageList;
import com.vaadin.testing.unified.component.UnifiedMultiSelectComboBox;
import com.vaadin.testing.unified.component.UnifiedNotification;
import com.vaadin.testing.unified.component.UnifiedNumberField;
import com.vaadin.testing.unified.component.UnifiedRadioButtonGroup;
import com.vaadin.testing.unified.component.UnifiedAppLayout;
import com.vaadin.testing.unified.component.UnifiedSideNav;
import com.vaadin.testing.unified.component.UnifiedSideNavItem;
import com.vaadin.testing.unified.component.UnifiedTabSheet;
import com.vaadin.testing.unified.component.UnifiedTabs;
import com.vaadin.testing.unified.component.UnifiedTextArea;
import com.vaadin.testing.unified.component.UnifiedEmailField;
import com.vaadin.testing.unified.component.UnifiedPasswordField;
import com.vaadin.testing.unified.component.UnifiedSelect;
import com.vaadin.testing.unified.component.UnifiedTextField;
import com.vaadin.testing.unified.component.UnifiedUpload;
import com.vaadin.testing.unified.internal.grid.GridSupport;
import com.vaadin.testing.unified.internal.steps.StepTarget;
import com.vaadin.testing.unified.query.LabelFilter;
import com.vaadin.testing.unified.query.PlaceholderFilter;
import com.vaadin.testing.unified.query.TextFilter;
import com.vaadin.testing.unified.spi.ElementFacts;
import com.vaadin.testing.unified.spi.ElementIdentity;
import com.vaadin.testing.unified.spi.Filter;
import com.vaadin.testing.unified.spi.GridAccess;
import com.vaadin.testing.unified.spi.GridRows;
import com.vaadin.testing.unified.spi.MessageListAccess;
import com.vaadin.testing.unified.spi.QuerySpec;
import com.vaadin.testing.unified.spi.AppLayoutAccess;
import com.vaadin.testing.unified.spi.SideNavItemAccess;
import com.vaadin.testing.unified.spi.StandInNameSource;
import java.io.IOException;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * The Findable View (spec chapter 12, "Findable View"): the components a Unified UI Test can find in a scope, one
 * line each, with its kind, name and state in User Step words and the lookup that singles it out.
 *
 * <pre>
 * text field “Name” = “Alan Turing”     page.find(UnifiedTextField.class).withLabel("Name")
 * button “Save” (disabled)              page.find(UnifiedButton.class).withText("Save")
 * grid, 12 rows: Name, Email            page.find(UnifiedGrid.class)
 * message list, 3 messages              page.find(UnifiedMessageList.class)
 * button (no name; test id “close”)     page.find(UnifiedButton.class).withTestId("close")
 * </pre>
 *
 * Every Wrapper type's {@code find(Type.class)} in the scope is asked of the Testing Tool at once
 * ({@link com.vaadin.testing.unified.spi.AdapterSession#findEach}), and the naming values and state of each type's
 * matches are read at once, as for Near Misses ({@link com.vaadin.testing.unified.spi.AdapterSession#facts}). A
 * lookup is printed when its filter's value is that of exactly one match, compared as the exact filters compare. A
 * match that is an internal part of another component ({@link ElementFacts#internalPart()}), such as the text area inside a
 * message input in a browser, is left out, so the view lists the same components on every Testing Tool; so is one
 * in a grid row's cell, which the grid's line sums up, unless the scope is that cell (#850). A component
 * no filter of its own tells apart is printed with the container that does, and that lookup is run before it is
 * printed. Reads only: nothing is recorded as a User Step, a read that fails leaves its part out, and the test's
 * secrets are masked, as in the reports.
 */
public final class FindableView {
    private FindableView() {}

    /** The Wrapper types listed, in this order, before the custom Wrappers the test has looked up. */
    static final List<Class<?>> BUILT_IN = List.of(UnifiedDialog.class, UnifiedConfirmDialog.class, UnifiedLogin.class, UnifiedNotification.class,
            UnifiedTextField.class, UnifiedTextArea.class, UnifiedEmailField.class, UnifiedPasswordField.class, UnifiedNativeInput.class,
            UnifiedNumberField.class, UnifiedIntegerField.class, UnifiedBigDecimalField.class, UnifiedComboBox.class, UnifiedMultiSelectComboBox.class,
            UnifiedSelect.class, UnifiedDatePicker.class, UnifiedDateTimePicker.class, UnifiedRadioButtonGroup.class, UnifiedCustomField.class,
            UnifiedCheckbox.class, UnifiedButton.class, UnifiedNativeButton.class, UnifiedLink.class, UnifiedGrid.class, UnifiedTabs.class,
            UnifiedTabSheet.class, UnifiedMenuBar.class, UnifiedSideNav.class, UnifiedSideNavItem.class, UnifiedDetails.class,
            UnifiedAccordionPanel.class, UnifiedUpload.class,
            UnifiedMessageList.class, UnifiedMessageInput.class, UnifiedAppLayout.class, UnifiedDrawerToggle.class,
            UnifiedVideo.class, UnifiedImage.class);

    /**
     * Plain HTML Wrappers listed only for the components that say they are clickable (#523): a role a user
     * activates, or a {@code tabindex} of 0 or more; or that show a message by their role (#1135). A click
     * listener alone can't be seen the same way on every Testing Tool, so it doesn't count; a type the test has
     * looked up is listed in full.
     */
    static final List<Class<?>> CLICKABLE_PLAIN = List.of(UnifiedDiv.class, UnifiedSpan.class,
            UnifiedParagraph.class, UnifiedSection.class, UnifiedArticle.class, UnifiedAside.class,
            UnifiedHeader.class, UnifiedFooter.class, UnifiedMain.class, UnifiedNav.class, UnifiedHeading.class,
            UnifiedList.class, UnifiedListItem.class);

    /** The ARIA roles a user activates by clicking. */
    static final Set<String> CLICKABLE_ROLES = Set.of("button", "link", "tab", "menuitem", "menuitemcheckbox",
            "menuitemradio", "checkbox", "radio", "switch", "option");

    /**
     * The ARIA roles of plain HTML that shows the user a message, listed like a clickable one though no user clicks
     * it (#1135): a tooltip shown on focus or hover, an alert, a status. What it says appearing, changing or
     * vanishing is a View Change.
     */
    static final Set<String> MESSAGE_ROLES = Set.of("tooltip", "alert", "status");

    /**
     * The listed Wrapper types a user acts on (#898): the built-in ones but those that hold or show what is acted on.
     * Not {@code LayoutMeasurement}'s set, which asks whether an overlap counts: a login form is acted on here, though
     * as an overlay over the page it is no overlap.
     */
    static final List<Class<?>> INTERACTIVE = BUILT_IN.stream().filter(type -> !List.of(UnifiedDialog.class,
            UnifiedConfirmDialog.class, UnifiedNotification.class, UnifiedMessageList.class, UnifiedAppLayout.class,
            UnifiedSideNav.class, UnifiedVideo.class, UnifiedImage.class).contains(type)).toList();

    /** Last words of a custom filter's name that make it a name, as in the User Steps: {@code withHeaderTitle}. */
    private static final Set<String> NAMING_WORDS = Set.of("title", "text", "name", "label", "caption");

    /** At most this many components are listed; the rest are counted. */
    static final int MAX_LINES = 100;
    /** At most this many components of one Wrapper type are read. */
    private static final int MAX_PER_TYPE = 200;
    /** At most this many column headers are named for a grid. */
    private static final int MAX_HEADERS = 6;
    /** The lookup column starts here, unless a description is longer. */
    private static final int COLUMN = 38;
    /** Values longer than this are cut. */
    private static final int MAX_VALUE = 40;

    // ---------------------------------------------------------------- entry points

    /** How the view marks a Replay's held step's target (#763), after its lookup. */
    public static final String HELD_STEP_MARK = "← held step";

    /** The view of the whole page, lookups starting with {@code page.}. */
    public static String ofPage(TestRun run) {
        return ofPage(run, null);
    }

    /**
     * The view of the whole page, with the line of {@code marked}, a Replay's held step's target, marked
     * {@value #HELD_STEP_MARK} after its lookup: where there is no live page to spotlight it on (Browserless).
     */
    public static String ofPage(TestRun run, UnifiedElement marked) {
        return ofPage(run, marked, null).text();
    }

    /**
     * The page's view as {@link #ofPage(TestRun)} prints it, and the batched view read from the same lookups
     * ({@link #batched}), with no read of its own; null unless asked for.
     */
    record PageView(String text, com.vaadin.testing.unified.internal.steps.ViewDiff.View view) {}

    private static PageView ofPage(TestRun run, UnifiedElement marked,
            java.util.function.Consumer<com.vaadin.testing.unified.internal.steps.ViewDiff.View> batchedView) {
        Header header = header(run);
        String path = header.path();
        List<ViewComponent> batched = new ArrayList<>();
        Listing listing = components(run, null, false, "page.",
                batchedView == null ? null : all -> batched.addAll(batched(run, all)));
        if (marked != null) {
            listing = new Listing(listing.lines().stream().map(l -> l.element() != null && same(l.element(), marked)
                    ? new Line(l.description(), l.lookup() + "   " + HELD_STEP_MARK, l.element(), l.parts()) : l)
                    .toList(),
                    listing.notListed());
        }
        Map<String, String> notRead = new java.util.LinkedHashMap<>();
        com.vaadin.testing.unified.internal.steps.ViewDiff.View view = batchedView == null ? null
                : new com.vaadin.testing.unified.internal.steps.ViewDiff.View(
                        path == null ? null : run.steps().mask(path), batched, insideTemplates(run, notRead), notRead);
        return new PageView(run.steps().mask(render(header.text(), listing)), view);
    }

    /** {@code Findable view of “/people” on playwright at Viewport phone 375 × 667}, and the path it names, or null. */
    private record Header(String text, String path) {}

    private static Header header(TestRun run) {
        String where;
        String path;
        try {
            path = run.session().currentPath();
            where = "“/" + (path == null ? "" : path) + "”";
        } catch (RuntimeException e) {
            path = null;
            where = "the page";
        }
        com.vaadin.testing.unified.ViewportSize viewport = run.tool().hasRealBrowser()
                ? run.steps().currentViewport(run.window()) : null;
        return new Header("Findable view of " + where + " on " + run.toolName()
                + (viewport == null ? "" : " at Viewport " + viewport), path);
    }

    /**
     * One component of the page's view as a row of the Unified Console page's grid (#898): what its line says, in
     * parts.
     *
     * @param kind {@code text field}, a custom Wrapper's own kind, or {@code Template}
     * @param name the name it is known by; null when it has none
     * @param state everything its line says after the kind and name, {@code value “Alan”; required}; empty when none
     * @param lookup the lookup its line prints: the code that singles it out, or what tells it apart when nothing does
     * @param depth how many listed components it is inside: a field in a dialog is at 1
     * @param interactive whether a user acts on it: not a dialog, a notification, or plain HTML listed in full
     * @param held whether it is a Replay's held step's target, which the text view marks {@value #HELD_STEP_MARK}
     */
    public record Row(String kind, String name, String state, String lookup, int depth, boolean interactive,
            boolean held) {}

    /**
     * The page's view as rows: its header, every component it lists (not cut as the text is), each after the
     * component it is inside, and the kinds it could not list, with their errors.
     */
    public record Rows(String header, List<Row> rows, List<String> notListed) {
        public Rows {
            rows = List.copyOf(rows);
            notListed = List.copyOf(notListed);
        }

        /**
         * The rows with the test's secrets masked: as they are when read, and again as they are when rows kept
         * from before a value was declared secret are answered.
         */
        public Rows masked(java.util.function.UnaryOperator<String> mask) {
            java.util.function.UnaryOperator<String> m = v -> v == null ? null : mask.apply(v);
            return new Rows(m.apply(header), rows.stream().map(r -> new Row(m.apply(r.kind()), m.apply(r.name()),
                    m.apply(r.state()), m.apply(r.lookup()), r.depth(), r.interactive(), r.held())).toList(),
                    notListed.stream().map(m).toList());
        }
    }

    /**
     * The page's view as rows, for the Unified Console page's grid (#898): the components {@link #ofPage(TestRun,
     * UnifiedElement)} lists, with the same lookups, each after the listed component it is inside and one level
     * deeper. {@code marked}, a Replay's held step's target, is {@link Row#held}. Reads only, and the test's secrets
     * are masked.
     */
    public static Rows rowsOfPage(TestRun run, UnifiedElement marked) {
        return rowsOfPage(run, marked, null);
    }

    /**
     * {@link #rowsOfPage(TestRun, UnifiedElement)}, and each row's component into {@code elements}, in the same order:
     * what a person can pick in the browser (#903); null for a row whose component isn't known.
     */
    public static Rows rowsOfPage(TestRun run, UnifiedElement marked, List<UnifiedElement> elements) {
        return run.steps().unrecorded(() -> {
            Header header = header(run);
            return rows(run, header, components(run, null, false, "page."), marked, elements);
        });
    }

    /** At most this many grids get a section in a Replay's {@code describe}. */
    static final int MAX_GRID_SECTIONS = 3;

    /**
     * For a Replay's {@code describe} (#808): a section per grid on the page, at most {@value #MAX_GRID_SECTIONS},
     * each after an empty line, with its columns and rows and their lookups from {@code page.}, as
     * {@code failure.view.txt} lists the grid a failed row step was about. Empty when there is none.
     */
    public static String gridSections(TestRun run) {
        List<UnifiedElement> elements = new ArrayList<>();
        Rows rows = rowsOfPage(run, null, elements);
        StringBuilder sections = new StringBuilder();
        int grids = 0;
        for (int i = 0; i < rows.rows().size() && grids < MAX_GRID_SECTIONS; i++) {
            UnifiedElement element = elements.get(i);
            Row row = rows.rows().get(i);
            if (element == null || element.tryUnwrap(com.vaadin.testing.unified.spi.GridAccess.class).isEmpty()) {
                continue;
            }
            String scope = row.kind() + (row.name() == null || row.name().isEmpty() ? "" : " “" + row.name() + "”");
            try {
                String section = ItemsView.ofGridOnPage(run, element, scope, row.lookup());
                sections.append('\n').append(section);
                grids++;
            } catch (RuntimeException e) {
                // the page's view without this grid's section
            }
        }
        return sections.toString();
    }

    /**
     * The page's view as a Replay keeps it after each step (#902): the text {@link #ofPage(TestRun)} prints, for
     * {@code steps/<number>.view.txt}, and the rows {@link #rowsOfPage} answers, which the console page shows as the
     * page right after that step. Both from one read of the page.
     */
    public record TextAndRows(String text, Rows rows) {}

    /** The page's view as text and as rows, read once. Reads only; secrets are masked. */
    public static TextAndRows textAndRowsOfPage(TestRun run) {
        return run.steps().unrecorded(() -> {
            Header header = header(run);
            Listing listing = components(run, null, false, "page.");
            return new TextAndRows(run.steps().mask(render(header.text(), listing)), rows(run, header, listing, null, null));
        });
    }

    /** The listing's rows; each row's component into {@code elements}, in the same order, unless it is null. */
    private static Rows rows(TestRun run, Header header, Listing listing, UnifiedElement marked,
            List<UnifiedElement> elements) {
        List<Row> rows = new ArrayList<>();
        for (Nested n : nested(listing.lines())) {
            Line l = n.line();
            Parts p = l.parts() != null ? l.parts()
                    : new Parts(l.description(), null, "", false, null, List.of());
            rows.add(new Row(p.kind(), p.name(), p.state(), l.lookup(), n.depth(), p.interactive(),
                    marked != null && l.element() != null && same(l.element(), marked)));
            if (elements != null) {
                elements.add(l.element());
            }
        }
        return new Rows(header.text(), rows, listing.notListed()).masked(run.steps()::mask);
    }

    /** A line, and how many listed components it is inside. */
    private record Nested(Line line, int depth) {}

    /**
     * The lines in tree order: each after the nearest listed component around it, in the order they were listed.
     * A line whose node isn't known, or that is inside none, is at the top.
     */
    private static List<Nested> nested(List<Line> lines) {
        Map<ElementFacts.Node, Integer> byNode = new HashMap<>();
        for (int i = 0; i < lines.size(); i++) {
            Parts p = lines.get(i).parts();
            if (p != null && p.node() != null) {
                byNode.putIfAbsent(p.node(), i);
            }
        }
        Map<Integer, List<Integer>> children = new HashMap<>();
        List<Integer> top = new ArrayList<>();
        for (int i = 0; i < lines.size(); i++) {
            Parts p = lines.get(i).parts();
            Integer container = null;
            if (p != null) {
                for (ElementFacts.Node n : p.ancestors()) {
                    Integer c = byNode.get(n);
                    if (c != null && c != i) {
                        container = c;
                        break;
                    }
                }
            }
            (container == null ? top : children.computeIfAbsent(container, k -> new ArrayList<>())).add(i);
        }
        List<Nested> ordered = new ArrayList<>();
        boolean[] seen = new boolean[lines.size()];
        top.forEach(i -> addNested(lines, children, i, 0, seen, ordered));
        // a line in a cycle of containers, which can't be: listed at the top rather than lost
        for (int i = 0; i < lines.size(); i++) {
            addNested(lines, children, i, 0, seen, ordered);
        }
        return ordered;
    }

    private static void addNested(List<Line> lines, Map<Integer, List<Integer>> children, int i, int depth,
            boolean[] seen, List<Nested> ordered) {
        if (seen[i]) {
            return;
        }
        seen[i] = true;
        ordered.add(new Nested(lines.get(i), depth));
        children.getOrDefault(i, List.of()).forEach(c -> addNested(lines, children, c, depth + 1, seen, ordered));
    }

    /**
     * The view inside a container, lookups relative to it ({@code find(..)} on the container). Waits, as any use
     * of the container does, until it can be singled out.
     */
    public static String ofScope(LazyElement container) {
        UnifiedElement scope = container.concrete();
        return container.run().steps().mask(render("Findable view inside " + StepTarget.scopeOf(container) + " on "
                + container.run().toolName() + "; lookups are on it", components(container.run(), scope, ElementSource.entersTemplate(container), "")));
    }

    /**
     * Writes the page's view as {@code <name>.view.txt} into {@code directory}, for the failure evidence.
     *
     * @return the file written
     */
    static Path write(TestRun run, Path directory, String name) throws IOException {
        return write(run, directory, name, null);
    }

    /** {@link #write(TestRun, Path, String)}, followed by {@code more} (a view of items) when not null. */
    static Path write(TestRun run, Path directory, String name, String more) throws IOException {
        return write(run, directory, name, more, null);
    }

    /**
     * {@link #write(TestRun, Path, String, String)}, giving {@code batchedView} the page's batched view read with it
     * (ADR 0027): a failure's {@code Changed by} compares it, with no read of its own (#832). It is given only once the
     * view could be read; null asks for none.
     */
    static Path write(TestRun run, Path directory, String name, String more,
            java.util.function.Consumer<com.vaadin.testing.unified.internal.steps.ViewDiff.View> batchedView)
            throws IOException {
        PageView page = ofPage(run, null, batchedView);
        String view = page.text() + (more == null ? "" : "\n" + more);
        Files.createDirectories(directory);
        Path file = directory.resolve(name + ".view.txt");
        Files.writeString(file, view, StandardCharsets.UTF_8);
        if (batchedView != null) {
            batchedView.accept(page.view());
        }
        return file;
    }

    /**
     * For the Unified Console's {@code find} (ADR 0026): each component the lookup matches now, as the view of the
     * lookup's scope lists it, with that scope's lookups; no waiting. A match the view doesn't list (past its limit)
     * gets its kind and the lookup as given.
     *
     * @param element the lookup
     * @param prefix what the scope's lookups start with: {@code page.}, or the scope's own lookup and a dot
     * @param lookup the lookup as given, for a match the view doesn't list
     */
    public static List<String> linesOf(LazyElement element, String prefix, String lookup) {
        TestRun run = element.run();
        return run.steps().unrecorded(() -> {
            if (!(element.source() instanceof ElementSource source)) {
                return List.<String>of();
            }
            List<UnifiedElement> matches = source.resolveNow();
            if (matches.isEmpty()) {
                return List.<String>of();
            }
            UnifiedElement scope = source.parent() == null ? null : source.parent().tryConcrete().orElse(null);
            List<Line> listed = components(run, scope, ElementSource.entersTemplate(source.parent()), prefix).lines();
            String kind = StepTarget.kindOf(source);
            List<Line> lines = new ArrayList<>();
            for (UnifiedElement match : matches) {
                lines.add(listed.stream().filter(l -> l.element() != null && same(l.element(), match)).findFirst()
                        .orElseGet(() -> new Line(kind, matches.size() == 1 ? lookup
                                : "not unique: " + matches.size() + " alike")));
            }
            StringBuilder sb = new StringBuilder();
            appendLines(sb, lines);
            return run.steps().mask(sb.toString()).lines().toList();
        });
    }

    /**
     * One component of the batched view: its key, its kind ({@code button}; a clickable plain one's with why,
     * {@code div (role tab)}), its name, the value its field shows, and its states, as the Findable View prints
     * them: a grid's or message list's summary, {@code checked}, then {@code invalid: “…”}, {@code disabled},
     * {@code hidden} and the rest. Name and value are null when it shows none.
     *
     * @param key the Flow state node it is bound to (ADR 0027), or null without one: such a component is matched
     *        by its kind and name instead
     * @param container the key of the nearest component of the view it is inside, such as the dialog a field is in;
     *        null when it is in none, or the adapter doesn't read the nodes around it
     * @param grid a grid's loaded rows, for a View Diff to compare one by one (#828); null for anything else, or
     *        when its Testing Tool doesn't read them
     * @param lookup what the Findable View's lookup of it is made of, computed only when a line needs one, such as a
     *        suggested assertion (#831); null when it is not known
     * @param unnamed for an Unnamed Control (ADR 0038), shown and of a kind that should have a name but has none, what
     *        the Findable View says in its place: {@code no name; placeholder “Nickname”}, {@code no name}; null
     *        for any other component
     */
    public record ViewComponent(ElementFacts.Node key, String kind, String name, String value, List<String> states,
            ElementFacts.Node container, ViewGrid grid, Lookup lookup, String unnamed) {
        public ViewComponent {
            states = List.copyOf(states);
        }

        /** A component that is no Unnamed Control. */
        public ViewComponent(ElementFacts.Node key, String kind, String name, String value, List<String> states,
                ElementFacts.Node container, ViewGrid grid, Lookup lookup) {
            this(key, kind, name, value, states, container, grid, lookup, null);
        }

        /** An Unnamed Control as the reports show it, {@code button (no name; test id “close”)}; null for none. */
        public String unnamedLine() {
            return unnamed == null ? null : kind + " (" + unnamed + ")";
        }

        /** A component whose lookup is not known. */
        public ViewComponent(ElementFacts.Node key, String kind, String name, String value, List<String> states,
                ElementFacts.Node container, ViewGrid grid) {
            this(key, kind, name, value, states, container, grid, null);
        }

        /** A component that isn't a grid with its rows. */
        public ViewComponent(ElementFacts.Node key, String kind, String name, String value, List<String> states,
                ElementFacts.Node container) {
            this(key, kind, name, value, states, container, null);
        }

        /** A component inside no other of the view. */
        public ViewComponent(ElementFacts.Node key, String kind, String name, String value, List<String> states) {
            this(key, kind, name, value, states, null, null);
        }
    }

    /**
     * What the Findable View's lookup of one component of the batched view is made of: its Wrapper type, and the
     * values its filters would name it by, with those of the other components of its type that were found. The
     * batched view keeps them, already read, and computes no lookup (ADR 0027); {@link #code} computes one when a line
     * needs it, without a round trip.
     *
     * @param ofType the components of its type that were found
     * @param index which of them it is
     */
    public record Lookup(Lookups ofType, int index) {

        /** Its Wrapper type: {@code UnifiedTextField}. */
        public Class<?> type() {
            return ofType.type;
        }

        /**
         * The page-level lookup the Findable View prints for it, {@code page.find(UnifiedTextField.class)
         * .withLabel("Total")}: the best filter whose value only it has among the components of its type, or the bare
         * lookup when it is the only one. Inside a Template it starts with the code that enters it,
         * {@code page.findTemplate(OrdersPanel.class).find(..)} (#943). A value {@code mask} changes is a Secret
         * Value, never printed. Null when nothing of its own singles it out, only the clickable ones of a plain HTML
         * type were read, or its Template can't be entered by a lookup of its own.
         */
        public String code(java.util.function.UnaryOperator<String> mask) {
            if (ofType.partial || ofType.prefix == null) {
                return null;
            }
            String find = ofType.prefix + "find(" + type().getSimpleName() + ".class)";
            for (Namer namer : ofType.namers) {
                String value = ofType.values.get(index).get(namer);
                if (value != null && value.equals(mask.apply(value)) && count(namer, value) == 1) {
                    return find + "." + namer.code(value);
                }
            }
            return ofType.values.size() == 1 ? find : null;
        }

        /**
         * Its best filter, the first it has a value for, as {@code find(..)} inside a container would name it:
         * {@code find(UnifiedTextField.class).withLabel("Name")}; null without one, or with a Secret Value.
         */
        public String inner(java.util.function.UnaryOperator<String> mask) {
            for (Namer namer : ofType.namers) {
                String value = ofType.values.get(index).get(namer);
                if (value != null) {
                    return value.equals(mask.apply(value))
                            ? "find(" + type().getSimpleName() + ".class)." + namer.code(value) : null;
                }
            }
            return null;
        }

        /** Its id, as the Findable View's {@code withId(..)} names it; null without one. */
        public String id() {
            for (Namer namer : ofType.namers) {
                if (namer.kind() == Filter.Kind.ID) {
                    return ofType.values.get(index).get(namer);
                }
            }
            return null;
        }

        private long count(Namer namer, String value) {
            return ofType.values.stream().filter(v -> value.equals(v.get(namer))).count();
        }
    }

    /** The components of one Wrapper type the batched view found: each one's values for the type's filters. */
    public static final class Lookups {
        private final Class<?> type;
        private final List<Namer> namers;
        private final List<Map<Namer, String>> values;
        private final boolean partial;
        /** What its lookups start with: {@code page.}, or the code that enters their Template; null for none. */
        private final String prefix;

        private Lookups(OfType t, String prefix) {
            this.type = t.type();
            this.namers = t.namers();
            this.values = t.reads().stream().map(Read::values).toList();
            this.partial = t.partial();
            this.prefix = prefix;
        }
    }

    /**
     * What the batched view reads of a grid for a View Diff (#828): its loaded rows, with what names them.
     *
     * @param testId its test id, which names it in a View Change when it has no name, as User Steps name it:
     *        {@code grid (test id “users”)}; null without one
     * @param total its row count, loaded or not
     * @param headers its column headers, as {@link com.vaadin.testing.unified.spi.GridAccess#columnHeaders()} reads
     *        them; the rows' cells are in this order
     * @param rows its loaded rows and sort order, cells masked
     */
    public record ViewGrid(String testId, int total, List<String> headers, GridRows rows) {
        public ViewGrid {
            headers = List.copyOf(headers);
        }
    }

    /**
     * The batched view of the page (ADR 0027): the components {@link #ofPage} lists, in its order, with the same
     * names and states, but without lookups, Reach or Templates, which cost lookups and a layout script. In a
     * browser, every type's components and their facts are read with one call to the Testing Tool
     * ({@link com.vaadin.testing.unified.spi.AdapterSession#viewFacts}), one round trip (#872), and only a type read
     * through its elements is found again ({@link #viewTypes}). Elsewhere every type is found with one call, and
     * each type's components are read with its facts. Reads only, and the test's secrets are masked.
     */
    public static List<ViewComponent> batched(TestRun run) {
        return run.steps().unrecorded(() -> batched(run, viewTypes(run).types()));
    }

    /**
     * The page as View Diffs see it: its path and its {@link #batched} view. In a browser the path is read in the
     * same call as the facts, so that the view costs one round trip (#880); elsewhere, and when that call fails, with
     * {@link com.vaadin.testing.unified.spi.AdapterSession#currentPath}. A path that can't be read is null. Reads
     * only, and the test's secrets are masked.
     */
    public static com.vaadin.testing.unified.internal.steps.ViewDiff.View view(TestRun run) {
        return run.steps().unrecorded(() -> {
            ViewTypes read = viewTypes(run);
            Map<String, String> notRead = new java.util.LinkedHashMap<>();
            Map<String, List<ViewComponent>> inside = insideTemplates(run, notRead);
            return new com.vaadin.testing.unified.internal.steps.ViewDiff.View(
                    read.path() == null ? null : run.steps().mask(read.path()), batched(run, read.types()),
                    inside, notRead, namedContainers(run));
        });
    }

    /**
     * Each plain container a User Step named so far in the run's window (#1162), a {@code div} or {@code p} the view
     * doesn't list: whether its lookup finds it, whether it is shown, and the text a user sees in it, whitespace
     * collapsed, as {@code innerText} has it, or on Browserless without its hidden components' text. A few round
     * trips each, outside the page's one, so a test that names none pays nothing. One whose lookup matches several,
     * or that can't be read, is left out: what is in it is no change. Reads only.
     */
    private static Map<String, com.vaadin.testing.unified.internal.steps.ViewDiff.Container> namedContainers(
            TestRun run) {
        Map<String, LazyElement> named = run.steps().namedContainers(run.window());
        Map<String, com.vaadin.testing.unified.internal.steps.ViewDiff.Container> read =
                new java.util.LinkedHashMap<>();
        for (Map.Entry<String, LazyElement> c : named.entrySet()) {
            try {
                String kind = StepTarget.of(c.getValue()).kind();
                LazyElement.Now now = c.getValue().concreteNow((lookup, several) -> null);
                if (now.ambiguous()) {
                    continue;
                }
                UnifiedElement element = now.element();
                read.put(c.getKey(), element == null
                        ? com.vaadin.testing.unified.internal.steps.ViewDiff.Container.absent(kind)
                        : !element.isVisible()
                                ? com.vaadin.testing.unified.internal.steps.ViewDiff.Container.hidden(kind)
                                : com.vaadin.testing.unified.internal.steps.ViewDiff.Container.shown(kind,
                                        visibleText(element)));
            } catch (RuntimeException | AssertionError e) {
                // not read: what is in it is no change
            }
        }
        return read;
    }

    /**
     * The text a user sees in the element, whitespace collapsed: its {@code innerText}, or on a Testing Tool without
     * rendering its {@link com.vaadin.testing.unified.spi.ShownText}, else its text.
     */
    private static String visibleText(UnifiedElement element) {
        String text;
        if (element instanceof com.vaadin.testing.unified.spi.ShownText shown) {
            text = shown.shownText();
        } else {
            try {
                text = element.getVisibleText();
            } catch (UnsupportedOperationException e) {
                text = element.getText();
            }
        }
        return text == null ? "" : text.strip().replaceAll("\\s+", " ");
    }

    /**
     * Inside each Template a User Step acted in so far in the run's window (#943): its components as
     * {@code describe()} on it lists them, read as {@link #batched} reads the page's, each with the lookup that
     * enters the Templates around it. Read only for those Templates, so a test that acts in none pays nothing, and
     * with the Testing Tool's lookups in a Template ({@link #listTypes}), not in the page's one round trip. A
     * Template the page doesn't have now has nothing inside. Where a lookup matches several, the one it last singled
     * out is read while it is still one of them (#1014); else the Template is left out (#1001) and named in
     * {@code notRead}, as one whose lookups inside it throw is, so that what is inside it is no change and the View
     * Diff says it wasn't seen. Reads only.
     */
    private static Map<String, List<ViewComponent>> insideTemplates(TestRun run, Map<String, String> notRead) {
        Map<String, LazyElement> actedIn = run.steps().templatesActedIn(run.window());
        if (actedIn.isEmpty() && !run.steps().allTemplates()) {
            return Map.of();
        }
        return run.steps().unrecorded(() -> {
            Map<String, List<ViewComponent>> inside = new java.util.LinkedHashMap<>();
            List<UnifiedElement> read = new ArrayList<>();
            for (Map.Entry<String, LazyElement> t : actedIn.entrySet()) {
                LazyElement.Now template = t.getValue().concreteNow((lookup, several) -> pinned(run, lookup, several));
                if (template.ambiguous()) {
                    // which of them the step acted in is unknown, and none is the empty one (#1001): said (#1014)
                    notRead.put(inWords(t.getValue()), template.matches() + " match");
                    continue;
                }
                if (template.element() != null && template.matches() == 1) {
                    ElementFacts.Node node = nodeOf(run, template.element());
                    if (node != null) {
                        run.steps().pin(run.window(), t.getKey(), node);
                    }
                }
                if (template.element() == null) {
                    inside.put(t.getKey(), List.of());
                    continue;
                }
                read.add(template.element());
                try {
                    List<OfType> types = listTypes(run, template.element(), true, new ArrayList<>(), new HashSet<>());
                    inside.put(t.getKey(), batched(run, types, enteredBy(run, t.getValue())));
                } catch (RuntimeException | AssertionError e) {
                    // not read: what is inside it is no change, and the View Diff says so
                    notRead.put(inWords(t.getValue()), "couldn't read it");
                }
            }
            if (run.steps().allTemplates()) {
                otherTemplates(run, read, inside);
            }
            return inside;
        });
    }

    /**
     * Of the several a Template's lookup matches, the one it singled out when it last matched one, by its Flow state
     * node (#1014): an element a browser's lookup found before may now be another. Null when none is.
     */
    private static UnifiedElement pinned(TestRun run, LazyElement lookup, List<UnifiedElement> several) {
        ElementFacts.Node pin = run.steps().pinned(run.window(), lookup.describe());
        if (pin == null) {
            return null;
        }
        List<ElementFacts> facts = LookupFailures.facts(run, several);
        for (int i = 0; i < Math.min(facts.size(), several.size()); i++) {
            if (facts.get(i) != null && pin.equals(facts.get(i).node())) {
                return several.get(i);
            }
        }
        return null;
    }

    /** The element's Flow state node; null when it can't be read. */
    private static ElementFacts.Node nodeOf(TestRun run, UnifiedElement element) {
        List<ElementFacts> facts = LookupFailures.facts(run, List.of(element));
        return facts.isEmpty() || facts.get(0) == null ? null : facts.get(0).node();
    }

    /** A Template as its User Steps name it, with the Templates around it: {@code search bar in orders panel}. */
    private static String inWords(LazyElement template) {
        try {
            return StepTarget.of(template).renderWithScope();
        } catch (RuntimeException e) {
            return template.describe();
        }
    }

    /**
     * Inside the page's Templates no User Step acted in, with {@code vaadin.testing.view-diffs.templates=all}
     * (#1000): the first {@value com.vaadin.testing.unified.internal.steps.StepRecorder#MAX_OTHER_TEMPLATES} on the
     * page, not those in another Template, each keyed by its tag and, among several of that tag, its position:
     * {@code template <demo-status-panel>}, {@code template <demo-order-row> 2}. A Template that can't be read is left
     * out, unsaid: no step asked for it.
     */
    private static void otherTemplates(TestRun run, List<UnifiedElement> read, Map<String, List<ViewComponent>> inside) {
        List<Templates.Found> found = Templates.in(run, null, false);
        Map<String, Integer> seen = new java.util.HashMap<>();
        int others = 0;
        for (Templates.Found t : found) {
            int position = seen.merge(t.tag(), 1, Integer::sum);
            if (read.stream().anyMatch(r -> same(r, t.element()))) {
                continue;
            }
            if (others++ >= com.vaadin.testing.unified.internal.steps.StepRecorder.MAX_OTHER_TEMPLATES) {
                break;
            }
            long alike = found.stream().filter(o -> o.tag().equals(t.tag())).count();
            String key = "template <" + t.tag() + ">" + (alike == 1 ? "" : " " + position);
            try {
                List<OfType> types = listTypes(run, t.element(), true, new ArrayList<>(), new HashSet<>());
                inside.put(key, batched(run, types, alike == 1 && t.known() ? "page." + t.enter() + "." : null));
            } catch (RuntimeException | AssertionError e) {
                // not read: what is inside it is no change
            }
        }
    }

    /**
     * The code that enters a Template from the page, before a lookup inside it:
     * {@code page.findTemplate(OrdersPanel.class).findTemplate(SearchBar.class).}; null when one of the Templates
     * has no lookup of its own to enter it, or was singled out by its position.
     */
    private static String enteredBy(TestRun run, LazyElement template) {
        List<LazyElement> chain = new ArrayList<>(template.templatesAround());
        chain.add(template);
        StringBuilder code = new StringBuilder("page.");
        for (LazyElement t : chain) {
            String enter = t.index() < 0 && t.source() instanceof ElementSource s && s.tag() != null
                    ? Templates.enter(run, s.tag()) : null;
            if (enter == null) {
                return null;
            }
            code.append(enter).append('.');
        }
        return code.toString();
    }

    /** The batched view of the page from its components of every type, {@code all}, as the page's view lists them. */
    private static List<ViewComponent> batched(TestRun run, List<OfType> all) {
        return batched(run, all, "page.");
    }

    /**
     * The batched view from the components of every type, each lookup starting with {@code prefix}: {@code page.},
     * or the code that enters the Template they are in; null when there is none.
     */
    private static List<ViewComponent> batched(TestRun run, List<OfType> all, String prefix) {
        List<ViewComponent> view = new ArrayList<>();
        List<List<ElementFacts.Node>> ancestors = new ArrayList<>();
        for (OfType t : all) {
            Lookups lookups = new Lookups(t, prefix);
            for (int index = 0; index < t.reads().size(); index++) {
                Read r = t.reads().get(index);
                if (!listed(t, r, 0)) {
                    continue;
                }
                List<String> states = new ArrayList<>();
                if (r.summary() != null) {
                    states.add(r.summary());
                }
                if (r.state().checked()) {
                    states.add("checked");
                }
                // each of its own states apart: a side nav item's "current; collapsed" is two
                states(r).forEach(state -> states.addAll(state.equals(r.own()) ? List.of(state.split("; "))
                        : List.of(state)));
                if (r.state().focused()) {
                    // where focus is, for a View Diff only (#1170): describe() doesn't print it, since a click
                    // focuses its component on one Testing Tool and not on another
                    states.add("focused");
                }
                if (r.hidden()) {
                    states.add("hidden");
                }
                String name = name(t, r);
                String value = value(r);
                view.add(new ViewComponent(r.facts().node(),
                        kind(t) + (r.clickable() == null ? "" : " (" + r.clickable() + ")"),
                        name == null ? null : run.steps().mask(name),
                        value == null ? null : run.steps().mask(value),
                        states.stream().map(run.steps()::mask).toList(), null,
                        UnifiedGrid.class.isAssignableFrom(t.type()) ? viewGrid(run, r) : null,
                        new Lookup(lookups, index),
                        r.hidden() || name != null ? null : noName(t, r).map(run.steps()::mask).orElse(null)));
                ancestors.add(r.facts().ancestors());
            }
        }
        return containers(view, ancestors);
    }

    /**
     * A grid's loaded rows for its View Diff (#828): a browser's as its facts script read them, with the row count
     * and headers it read too, so they cost no round trip; else its Testing Tool's grid access's, read in the JVM.
     * Null when neither reads them; the View Diff then compares the grid's summary. The cells are masked.
     */
    private static ViewGrid viewGrid(TestRun run, Read r) {
        ElementFacts.State state = r.state();
        GridRows rows = state.rows();
        Integer total = state.count();
        List<String> headers = state.columnHeaders();
        if (rows == null || total == null || headers == null) {
            Optional<GridAccess> access = r.element().tryUnwrap(GridAccess.class);
            rows = access.map(a -> safely(a::loadedRows, null)).orElse(null);
            if (rows == null) {
                return null;
            }
            total = safely(access.get()::rowCount, null);
            headers = safely(() -> GridSupport.columnHeaders(access.get()), null);
            if (total == null || headers == null) {
                return null;
            }
        }
        List<GridRows.Row> masked = rows.rows().stream().map(row -> new GridRows.Row(row.key(), row.index(),
                row.cells().stream().map(c -> c == null ? null : run.steps().mask(Texts.asRead(c)))
                        .toList(), row.selected(), row.detailsOpen())).toList();
        return new ViewGrid(r.facts().testId(), total, headers.stream().map(run.steps()::mask).toList(),
                new GridRows(masked, rows.sortOrder()));
    }

    /**
     * The view, each component with its container: the nearest of the Flow state nodes around it that is another
     * component of the view.
     */
    private static List<ViewComponent> containers(List<ViewComponent> view, List<List<ElementFacts.Node>> ancestors) {
        Set<ElementFacts.Node> keys = new HashSet<>();
        view.stream().map(ViewComponent::key).filter(java.util.Objects::nonNull).forEach(keys::add);
        List<ViewComponent> withContainers = new ArrayList<>();
        for (int i = 0; i < view.size(); i++) {
            ViewComponent c = view.get(i);
            ElementFacts.Node container = ancestors.get(i).stream().filter(n -> !n.equals(c.key()) && keys.contains(n))
                    .findFirst().orElse(null);
            withContainers.add(new ViewComponent(c.key(), c.kind(), c.name(), c.value(), c.states(), container,
                    c.grid(), c.lookup(), c.unnamed()));
        }
        return withContainers;
    }

    /** Whether two elements, found by different lookups, are the same component. */
    private static boolean same(UnifiedElement a, UnifiedElement b) {
        return a == b || a.equals(b) || a instanceof ElementIdentity identity && safely(() -> identity.isSameElement(b),
                false);
    }

    /**
     * The Wrapper type a lookup the view prints names by its simple name, {@code UnifiedTextField}: one of the
     * Unified API's, or a custom Wrapper the test has looked up; or a class by its qualified name. None otherwise.
     */
    public static Optional<Class<?>> wrapperType(TestRun run, String name) {
        Optional<Class<?>> known = wrapperTypes(run).stream()
                .filter(t -> t.getSimpleName().equals(name) || t.getName().equals(name)).findFirst();
        if (known.isPresent()) {
            return known;
        }
        String qualified = name.contains(".") ? name : UnifiedButton.class.getPackageName() + "." + name;
        try {
            return Optional.of(Class.forName(qualified, false, Thread.currentThread().getContextClassLoader()));
        } catch (ClassNotFoundException | LinkageError e) {
            return Optional.empty();
        }
    }

    /** The Wrapper types the view lists: the Unified API's, then the custom Wrappers the test has looked up. */
    public static List<Class<?>> wrapperTypes(TestRun run) {
        Set<Class<?>> types = new LinkedHashSet<>(BUILT_IN);
        types.addAll(CLICKABLE_PLAIN);
        types.addAll(run.steps().wrapperTypes());
        return List.copyOf(types);
    }

    /**
     * The component class a {@code findTemplate(..)} or {@code findComponent(..)} the view prints names by its
     * simple name: one the test has looked up, else the only one in the application's packages that declares a tag;
     * or a class by its qualified name. None otherwise.
     */
    public static Optional<Class<?>> componentClass(TestRun run, String name) {
        if (name.contains(".")) {
            try {
                return Optional.of(Class.forName(name, false, Thread.currentThread().getContextClassLoader()));
            } catch (ClassNotFoundException | LinkageError e) {
                return Optional.empty();
            }
        }
        Optional<Class<?>> used = run.steps().templateTypes().stream().filter(t -> t.getSimpleName().equals(name))
                .findFirst();
        return used.isPresent() ? used : TemplateClasses.forSimpleName(name, run.steps().applicationPackages());
    }

    // ---------------------------------------------------------------- model

    /**
     * One line of the view.
     *
     * @param description kind, name, state: {@code text field “Name” = “Alan”}
     * @param lookup the code that singles it out, or what tells it apart when nothing does
     */
    record Line(String description, String lookup, UnifiedElement element, Parts parts) {
        Line(String description, String lookup, UnifiedElement element) {
            this(description, lookup, element, null);
        }

        Line(String description, String lookup) {
            this(description, lookup, null);
        }
    }

    /**
     * What a line's description is made of, for the console page's grid ({@link #rowsOfPage}), and where its component
     * is: its Flow state node and those around it, nearest first; null and empty when not known.
     */
    record Parts(String kind, String name, String state, boolean interactive, ElementFacts.Node node,
            List<ElementFacts.Node> ancestors) {}

    /**
     * The lines of a view, and the kinds it could not list because their lookup threw, each with its error:
     * {@code link (UnsupportedOperationException: …)}.
     */
    record Listing(List<Line> lines, List<String> notListed) {}

    /**
     * A filter a lookup of one Wrapper type can name a component by: one the Testing Tools match ({@code kind}),
     * or one of the Wrapper's own, read with its getter ({@code withHeaderTitle} and {@code getHeaderTitle()}).
     */
    private record Namer(Filter.Kind kind, String method, Method getter) {
        String code(String value) {
            if (kind != null) {
                String code = new Filter(kind, null, value, true).toString();
                return code.substring(0, code.indexOf('(') + 1) + javaString(value) + ")";
            }
            return method + "(" + javaString(value) + ")";
        }

        /** Shown as the component's name: not placeholders, test ids and ids, which say "(no name)". */
        boolean names() {
            return kind != Filter.Kind.PLACEHOLDER && kind != Filter.Kind.TEST_ID && kind != Filter.Kind.ID;
        }
    }

    /**
     * One component as read. {@code values} are its namers' values, normalized, null when it has none;
     * {@code state} what it shows of its state (ADR 0027), {@code summary} and {@code own} what its Testing Tool's
     * access reads of a grid, message list, side nav item or app layout.
     */
    private record Read(UnifiedElement element, ElementFacts facts, Map<Namer, String> values,
            ElementFacts.State state, String summary, String clickable, String own, int position) {
        String valueOf(Namer namer) {
            return values.get(namer);
        }

        boolean hidden() {
            return !state.visible();
        }

        /** This read, listed because it says it is clickable: {@code role button}, {@code focusable}. */
        Read clickable(String why) {
            return new Read(element, facts, values, state, summary, why, own, position);
        }
    }

    /** The components of one Wrapper type in the scope. */
    /**
     * The components of one Wrapper type in the scope; {@code partial} when only the clickable ones of a plain
     * HTML type were read, so that a value unique among them may not be unique in the scope.
     */
    private record OfType(Class<?> type, UnifiedComponent annotation, String tag, List<Filter> selector,
            List<Namer> namers, List<Read> reads, boolean partial, int foundCount) {}

    /** A container listed with a unique lookup, through which an ambiguous component may be singled out. */
    private record Container(String words, String lookup, UnifiedElement element) {}

    // ---------------------------------------------------------------- reading

    /**
     * The components of every Wrapper type in the scope; the types whose lookup threw go to {@code notListed}. Every
     * type's lookups are asked of the Testing Tool at once ({@link com.vaadin.testing.unified.spi.AdapterSession#findEach}),
     * and one by one when that fails, so that a type whose lookup throws is named with its error.
     */
    private static List<OfType> listTypes(TestRun run, UnifiedElement scope, boolean inTemplate, List<String> notListed,
            Set<String> listed) {
        List<Listed> toList = toList(run, scope, inTemplate, listed);
        List<List<UnifiedElement>> found = findEach(run, toList);
        List<OfType> all = new ArrayList<>();
        int at = 0;
        for (Listed l : toList) {
            try {
                List<List<UnifiedElement>> own = found != null ? found.subList(at, at + l.specs().size())
                        : l.specs().stream().map(run.session()::find).toList();
                OfType t = ofLookups(run, l, own, inTemplate);
                if (t != null) {
                    all.add(t);
                }
            } catch (RuntimeException | AssertionError e) {
                notListed.add(notListed(l.type(), e));
            }
            at += l.specs().size();
        }
        return all;
    }

    /**
     * The types of the batched view (ADR 0027). In a browser, the facts of every type's matches from one call to
     * the Testing Tool ({@link com.vaadin.testing.unified.spi.AdapterSession#viewFacts}, #872): a type is read from
     * its facts alone, unless it is read through its elements ({@link #readThroughElements}), and only then, when the
     * facts found any of it, are its lookups run again. Elsewhere, and when that call fails, {@link #listTypes}: one
     * call finds every type's elements, which Browserless reads in the JVM. A type whose lookup throws is left out.
     */
    private static ViewTypes viewTypes(TestRun run) {
        if (!run.tool().hasRealBrowser()) {
            String path = currentPath(run);
            return new ViewTypes(path, listTypes(run, null, false, new ArrayList<>(), new HashSet<>()));
        }
        List<Listed> toList = toList(run, null, false, new HashSet<>());
        List<QuerySpec> specs = toList.stream().flatMap(l -> l.specs().stream()).toList();
        com.vaadin.testing.unified.spi.ViewFacts read;
        try {
            read = run.session().viewFacts(specs);
        } catch (RuntimeException | AssertionError e) {
            read = null;
        }
        List<List<ElementFacts>> facts = read == null ? null : read.facts();
        if (facts == null || facts.size() != specs.size() || facts.contains(null)) {
            String path = currentPath(run);
            return new ViewTypes(path, listTypes(run, null, false, new ArrayList<>(), new HashSet<>()));
        }
        List<OfType> all = new ArrayList<>();
        int at = 0;
        for (Listed l : toList) {
            List<List<ElementFacts>> own = facts.subList(at, at + l.specs().size());
            at += l.specs().size();
            if (own.stream().allMatch(List::isEmpty)) {
                continue;
            }
            try {
                OfType t = readThroughElements(l, own)
                        ? ofLookups(run, l, l.specs().stream().map(run.session()::find).toList(), false)
                        : ofType(run, l, null, LookupFailures.withoutFlowRoot(own.get(0)), own.get(0).size(), false);
                if (t != null) {
                    all.add(t);
                }
            } catch (RuntimeException | AssertionError e) {
                // not listed, as in listTypes
            }
        }
        return new ViewTypes(read.path(), all);
    }

    /** The batched view's types, and the page's path read with them; null when it can't be read. */
    private record ViewTypes(String path, List<OfType> types) {}

    /** The page's path as {@code currentPath} reads it; null when it can't be read. */
    private static String currentPath(TestRun run) {
        try {
            return run.session().currentPath();
        } catch (RuntimeException e) {
            return null;
        }
    }

    /**
     * Whether the view reads a type through its elements, not from its facts alone: a clickable plain type, by the
     * role and tabindex of each, a type named by a Wrapper getter ({@code getHeaderTitle()}), a side nav item's and
     * an app layout's own state, which their access reads, and a type whose facts lack its state, or a grid's or a
     * message list's summary or a grid's rows.
     */
    private static boolean readThroughElements(Listed l, List<List<ElementFacts>> facts) {
        Class<?> type = l.type();
        if (l.clickable() || UnifiedSideNavItem.class.isAssignableFrom(type)
                || UnifiedAppLayout.class.isAssignableFrom(type)
                || namers(type, false).stream().anyMatch(n -> n.kind() == null)) {
            return true;
        }
        boolean grid = UnifiedGrid.class.isAssignableFrom(type);
        boolean messageList = UnifiedMessageList.class.isAssignableFrom(type);
        return facts.stream().flatMap(List::stream).anyMatch(f -> f == null || f.state() == null
                || (grid || messageList) && f.state().count() == null
                || grid && (f.state().columnHeaders() == null || f.state().rows() == null));
    }

    /** Every Wrapper type to list in the scope, with its lookups. */
    private static List<Listed> toList(TestRun run, UnifiedElement scope, boolean inTemplate, Set<String> listed) {
        Set<Class<?>> types = new LinkedHashSet<>(BUILT_IN);
        types.addAll(run.steps().wrapperTypes());
        List<Listed> toList = new ArrayList<>();
        for (Class<?> type : types) {
            UnifiedComponent annotation = type.getAnnotation(UnifiedComponent.class);
            if (annotation == null || !listed.add(Wrappers.tagOf(annotation.value(), annotation.tag()) + " "
                    + annotation.selector().strip())) {
                continue; // a custom Wrapper of the same components as one listed already
            }
            String tag = Wrappers.tagOf(annotation.value(), annotation.tag());
            if (tag == null || tag.equals("*")) {
                continue;
            }
            List<Filter> selector = Wrappers.typeFilters(type, annotation, tag);
            toList.add(new Listed(type, annotation, tag, selector, false, List.of(new QuerySpec(annotation.value(),
                    tag, selector, scope, inTemplate))));
        }
        for (Class<?> type : CLICKABLE_PLAIN) {
            UnifiedComponent annotation = type.getAnnotation(UnifiedComponent.class);
            if (types.contains(type) || !listed.add(Wrappers.tagOf(annotation.value(), annotation.tag()) + " "
                    + annotation.selector().strip())) {
                continue; // the test looked this type up: listed in full above
            }
            String tag = Wrappers.tagOf(annotation.value(), annotation.tag());
            // those with a role, then those with a tabindex
            toList.add(new Listed(type, annotation, tag, List.of(), true, List.of(
                    new QuerySpec(annotation.value(), tag, List.of(new Filter(Filter.Kind.ATTRIBUTE, "role", null,
                            true)), scope, inTemplate),
                    new QuerySpec(annotation.value(), tag, List.of(new Filter(Filter.Kind.ATTRIBUTE, "tabindex", null,
                            true)), scope, inTemplate))));
        }
        return toList;
    }

    /** A type's components from each of its lookups' matches. */
    private static OfType ofLookups(TestRun run, Listed l, List<List<UnifiedElement>> found, boolean inTemplate) {
        return l.clickable() ? clickable(run, l, found.get(0), found.get(1), inTemplate)
                : ofType(run, l, found.get(0), inTemplate);
    }

    /** A Wrapper type to list, with its lookups: its own, or a clickable plain type's by role and by tabindex. */
    private record Listed(Class<?> type, UnifiedComponent annotation, String tag, List<Filter> selector,
            boolean clickable, List<QuerySpec> specs) {}

    /** Every lookup's matches from one call to the Testing Tool, in order; null when it fails. */
    private static List<List<UnifiedElement>> findEach(TestRun run, List<Listed> toList) {
        List<QuerySpec> specs = toList.stream().flatMap(l -> l.specs().stream()).toList();
        try {
            List<List<UnifiedElement>> found = run.session().findEach(specs);
            return found != null && found.size() == specs.size() ? found : null;
        } catch (RuntimeException | AssertionError e) {
            return null; // one by one, naming the type whose lookup throws
        }
    }

    static Listing components(TestRun run, UnifiedElement scope, boolean inTemplate, String prefix) {
        return components(run, scope, inTemplate, prefix, null);
    }

    /** {@link #components(TestRun, UnifiedElement, boolean, String)}, giving {@code alsoRead} what it found. */
    private static Listing components(TestRun run, UnifiedElement scope, boolean inTemplate, String prefix,
            java.util.function.Consumer<List<OfType>> alsoRead) {
        return run.steps().unrecorded(() -> {
            List<String> notListed = new ArrayList<>();
            Set<String> listed = new HashSet<>();
            List<OfType> all = listTypes(run, scope, inTemplate, notListed, listed);
            if (alsoRead != null) {
                alsoRead.accept(all);
            }
            int cells = gridCells(run, scope, all);
            List<Container> containers = new ArrayList<>();
            Map<Read, String> lookups = new IdentityHashMap<>();
            for (OfType t : all) {
                for (Read r : listed(t, cells)) {
                    String lookup = t.partial() ? checkedLookup(run, t, r, scope, inTemplate, prefix)
                            : uniqueLookup(t, r, prefix);
                    if (lookup != null) {
                        lookups.put(r, lookup);
                        if (Scope.class.isAssignableFrom(t.type())) {
                            containers.add(new Container(words(t, r), lookup, r.element()));
                        }
                    }
                }
            }
            Map<Read, String> reach = scope == null && !inTemplate && run.tool().hasRealBrowser() ? reach(run, all)
                    : Map.of();
            List<Line> lines = new ArrayList<>();
            for (OfType t : all) {
                for (Read r : listed(t, cells)) {
                    String lookup = lookups.get(r);
                    lines.add(new Line(description(t, r, reach.get(r)), lookup != null ? lookup
                            : apart(run, t, r, scope, inTemplate, prefix, containers), r.element(),
                            new Parts(kind(t), name(t, r), String.join("; ", rowState(t, r, reach.get(r))),
                                    interactive(t, r), r.facts().node(), r.facts().ancestors())));
                }
            }
            lines.addAll(templates(run, scope, inTemplate, prefix, listed));
            return new Listing(lines, notListed);
        });
    }

    /** {@code link (UnsupportedOperationException: Browserless …)}: the kind and its error's first line. */
    /**
     * The components of a type the view lists: not those in more grid rows' cells than its scope, which the grid's
     * line sums up (#850). A browser has only the rows it draws in the page, Browserless every row the grid has sent,
     * so they can't be listed alike. They still count when a lookup is checked for being unique, as they are found.
     */
    private static List<Read> listed(OfType t, int cells) {
        return t.reads().stream().filter(r -> listed(t, r, cells)).toList();
    }

    /**
     * Whether the view lists the component, in a scope that is in {@code cells} grid rows' cells: an image only when
     * it has a name and a screen reader doesn't skip it, as the image that names a link (#1200).
     */
    private static boolean listed(OfType t, Read r, int cells) {
        return r.facts().gridCells() <= cells
                && (t.type() != UnifiedImage.class || name(t, r) != null && !r.facts().decorative());
    }

    /**
     * How many grid rows' cells the scope is in, the page none: a cell's or a row's details' view lists what is in
     * it. Read only when something found is in a cell.
     */
    private static int gridCells(TestRun run, UnifiedElement scope, List<OfType> all) {
        if (scope == null || all.stream().flatMap(t -> t.reads().stream()).noneMatch(r -> r.facts().gridCells() > 0)) {
            return 0;
        }
        List<ElementFacts> facts = LookupFailures.facts(run, List.of(scope));
        return facts.get(0) == null ? 0 : facts.get(0).gridCells();
    }

    private static String notListed(Class<?> type, Throwable error) {
        return StepTarget.kindOf(type) + " (" + com.vaadin.testing.unified.internal.failures.FailureParts.oneLine(error)
                + ")";
    }

    /**
     * The Templates in the scope, one line each with the lookup that enters it (spec 12, "Findable View"); what is
     * inside them is listed by {@code describe()} on the Template. A Template the test's own Wrapper lists already
     * is left out.
     */
    private static List<Line> templates(TestRun run, UnifiedElement scope, boolean inTemplate, String prefix,
            Set<String> listed) {
        List<Templates.Found> found = Templates.in(run, scope, inTemplate).stream()
                .filter(t -> listed.stream().noneMatch(key -> key.startsWith(t.tag() + " "))).toList();
        List<Line> lines = new ArrayList<>();
        for (Templates.Found t : found) {
            long alike = found.stream().filter(o -> o.tag().equals(t.tag())).count();
            lines.add(new Line("Template <" + t.tag() + ">", alike == 1 ? prefix + t.enter()
                    : "not unique: " + alike + " alike", null,
                    new Parts("Template", "<" + t.tag() + ">", "", false, null, List.of())));
        }
        return lines;
    }

    private static OfType ofType(TestRun run, Listed l, List<UnifiedElement> found, boolean inTemplate) {
        if (found.isEmpty()) {
            return null;
        }
        int foundCount = found.size();
        found = found.subList(0, Math.min(found.size(), MAX_PER_TYPE));
        return ofType(run, l, found, LookupFailures.facts(run, found), foundCount, inTemplate);
    }

    /**
     * A type's components from their facts, and their elements, or none when the facts are all the view reads
     * ({@link #viewTypes}): only the first {@link #MAX_PER_TYPE} are read, of the {@code foundCount} found.
     */
    private static OfType ofType(TestRun run, Listed l, List<UnifiedElement> found, List<ElementFacts> allFacts,
            int foundCount, boolean inTemplate) {
        Class<?> type = l.type();
        if (allFacts.isEmpty()) {
            return null;
        }
        List<ElementFacts> facts = allFacts.subList(0, Math.min(allFacts.size(), MAX_PER_TYPE));
        List<Namer> namers = namers(type, inTemplate);
        TestRun quick = run.withTimeout(Duration.ZERO);
        List<Read> reads = new ArrayList<>();
        for (int i = 0; i < facts.size(); i++) {
            if (facts.get(i) != null && facts.get(i).internalPart()) {
                continue; // another component's own part, which the application didn't create: not listed (#517)
            }
            reads.add(read(quick, type, namers, found != null ? found.get(i) : null, facts.get(i), i));
        }
        if (reads.isEmpty()) {
            return null;
        }
        return new OfType(type, l.annotation(), l.tag(), l.selector(), namers, reads, false, foundCount);
    }

    private static Read read(TestRun quick, Class<?> type, List<Namer> namers, UnifiedElement e,
            ElementFacts facts, int position) {
        ElementFacts f = facts != null ? facts : new ElementFacts(null, null, null, null, null, null, null);
        Map<Namer, String> values = new HashMap<>();
        Object wrapper = null;
        for (Namer namer : namers) {
            String value;
            if (namer.kind() == null) {
                if (wrapper == null) {
                    wrapper = Wrappers.newWrapper(type, new LazyElement(fixed(e), -1, quick));
                }
                Object w = wrapper;
                value = safely(() -> (String) namer.getter().invoke(w), null);
            } else if (namer.kind() == Filter.Kind.ACCESSIBLE_NAME) {
                // a name of its own: not the text a component named by its content is named by (#641)
                String name = normalize(f.accessibleName());
                value = name != null && !name.equals(normalize(f.text())) ? name : null;
            } else {
                value = f.value(namer.kind());
            }
            values.put(namer, normalize(value));
        }
        // read with the facts in one round trip, or else one by one
        ElementFacts.State state = f.state() != null ? f.state() : ComponentStates.read(e);
        // a browser reads the summary with the state; else the Testing Tool's access does
        String summary = UnifiedGrid.class.isAssignableFrom(type)
                ? state.count() != null && state.columnHeaders() != null
                        ? grid(state.count(), state.columnHeaders()) : safely(() -> grid(e), null)
                : UnifiedMessageList.class.isAssignableFrom(type)
                        ? state.count() != null ? messages(state.count()) : safely(() -> messageList(e), null)
                : null;
        String own = UnifiedSideNavItem.class.isAssignableFrom(type) ? safely(() -> sideNavItem(e), null)
                : UnifiedAppLayout.class.isAssignableFrom(type) ? safely(() -> appLayout(e), null) : null;
        return new Read(e, f, values, state, summary, null, own, position);
    }

    /**
     * {@code current}, {@code collapsed}: what a user sees of a side nav item. An item without child items is neither
     * expanded nor collapsed.
     */
    private static String sideNavItem(UnifiedElement e) {
        Optional<SideNavItemAccess> access = e.tryUnwrap(SideNavItemAccess.class);
        if (access.isEmpty()) {
            return null;
        }
        SideNavItemAccess.Shown shown = access.get().shown(); // one read on a browser
        List<String> state = new ArrayList<>();
        if (shown.current()) {
            state.add("current");
        }
        if (shown.hasItems() && !shown.expanded()) {
            state.add("collapsed");
        }
        return state.isEmpty() ? null : String.join("; ", state);
    }

    /**
     * {@code overlay; drawer closed}: what a user sees of an app layout, when it isn't the desktop's drawer beside the
     * content. Only a browser lays the drawer out as an overlay.
     */
    private static String appLayout(UnifiedElement e) {
        Optional<AppLayoutAccess> access = e.tryUnwrap(AppLayoutAccess.class);
        if (access.isEmpty()) {
            return null;
        }
        List<String> state = new ArrayList<>();
        if (Boolean.TRUE.equals(e.getPropertyBoolean("overlay"))) {
            state.add("overlay");
        }
        if (!access.get().drawerOpened()) {
            state.add("drawer closed");
        }
        return state.isEmpty() ? null : String.join("; ", state);
    }

    /** {@code 3 messages}, from the Testing Tool's message list access. */
    private static String messageList(UnifiedElement e) {
        Optional<MessageListAccess> access = e.tryUnwrap(MessageListAccess.class);
        if (access.isEmpty()) {
            return null;
        }
        return messages(access.get().messages().size());
    }

    private static String messages(int count) {
        return count + (count == 1 ? " message" : " messages");
    }

    /** {@code 12 rows: Name, Email}, from the Testing Tool's grid access. */
    private static String grid(UnifiedElement e) {
        Optional<GridAccess> access = e.tryUnwrap(GridAccess.class);
        if (access.isEmpty()) {
            return null;
        }
        return grid(access.get().rowCount(), GridSupport.columnHeaders(access.get()));
    }

    /** {@code 12 rows: Name, Email}: the row count, and the column headers that have text. */
    private static String grid(int rows, List<String> columnHeaders) {
        List<String> headers = columnHeaders.stream().filter(h -> h != null && !h.isBlank()).toList();
        String text = rows + (rows == 1 ? " row" : " rows");
        if (!headers.isEmpty()) {
            text += ": " + String.join(", ", headers.subList(0, Math.min(MAX_HEADERS, headers.size())))
                    + (headers.size() > MAX_HEADERS ? ", …" : "");
        }
        return text;
    }

    /**
     * The filters a lookup of this type can single a component out by, best first: the Wrapper's own naming
     * filters, then label, text, accessible name, placeholder, test id and id, as far as the type has them. Inside a
     * Template the id comes first: text written in the template's HTML is empty on Browserless, so {@code withId}
     * is the lookup that works on every Testing Tool there (ADR 0012, #609).
     */
    private static List<Namer> namers(Class<?> type, boolean inTemplate) {
        List<Namer> namers = new ArrayList<>();
        Namer id = new Namer(Filter.Kind.ID, null, null);
        if (inTemplate) {
            namers.add(id);
        }
        // the Wrapper's own filters, sorted by name among themselves: the id has none (#942)
        List<Namer> own = new ArrayList<>();
        for (Method filter : type.getMethods()) {
            Method getter = namingGetter(type, filter);
            if (getter != null) {
                own.add(new Namer(null, filter.getName(), getter));
            }
        }
        own.sort(java.util.Comparator.comparing(Namer::method));
        namers.addAll(own);
        if (LabelFilter.class.isAssignableFrom(type)) {
            namers.add(new Namer(Filter.Kind.LABEL, null, null));
        }
        if (TextFilter.class.isAssignableFrom(type)) {
            namers.add(new Namer(Filter.Kind.TEXT, null, null));
        }
        namers.add(new Namer(Filter.Kind.ACCESSIBLE_NAME, null, null));
        if (PlaceholderFilter.class.isAssignableFrom(type)) {
            namers.add(new Namer(Filter.Kind.PLACEHOLDER, null, null));
        }
        namers.add(new Namer(Filter.Kind.TEST_ID, null, null));
        if (!inTemplate) {
            namers.add(id);
        }
        return namers;
    }

    /** {@code withHeaderTitle(String)} returning the Wrapper → its {@code String getHeaderTitle()}, or null. */
    private static Method namingGetter(Class<?> type, Method filter) {
        String name = filter.getName();
        if (!filter.isDefault() || !name.startsWith("with") || name.length() <= 4 || filter.getParameterCount() != 1
                || filter.getParameterTypes()[0] != String.class || !returnsWrapper(type, filter)) {
            return null;
        }
        List<String> words = StepTarget.splitWords(name.substring(4));
        if (words.isEmpty() || !NAMING_WORDS.contains(words.get(words.size() - 1).toLowerCase(Locale.ROOT))) {
            return null;
        }
        try {
            Method getter = type.getMethod("get" + name.substring(4));
            return getter.getReturnType() == String.class && getter.isDefault() ? getter : null;
        } catch (NoSuchMethodException e) {
            return null;
        }
    }

    /** The filter returns the Wrapper: its own type, or {@code SELF} of a shared mixin ({@code UnifiedOverlayDialog}). */
    private static boolean returnsWrapper(Class<?> type, Method filter) {
        return type.isAssignableFrom(filter.getReturnType())
                || filter.getGenericReturnType() instanceof java.lang.reflect.TypeVariable<?> self
                        && self.getGenericDeclaration() instanceof Class<?>;
    }

    // ---------------------------------------------------------------- one line

    /**
     * {@code text field “Name” = “Alan”}, {@code button (no name; test id “close”)},
     * {@code button (no name; id “save”)}, {@code grid, 3 rows},
     * {@code message list, 2 messages}.
     */
    private static String description(OfType t, Read r, String reach) {
        StringBuilder sb = new StringBuilder(words(t, r));
        List<String> state = bracketed(t, r, reach);
        String value = value(r);
        if (value != null) {
            sb.append(" = ").append(quote(value));
        }
        if (r.state().checked()) {
            sb.append(" (checked)");
        }
        if (r.summary() != null) {
            sb.append(", ").append(r.summary());
        }
        if (!state.isEmpty()) {
            sb.append(" (").append(String.join("; ", state)).append(')');
        }
        return sb.toString();
    }

    /**
     * What a line prints in brackets after the kind, name, value and summary: {@code no name; test id “close”},
     * its states, why a plain one is clickable, and its Reach.
     */
    private static List<String> bracketed(OfType t, Read r, String reach) {
        List<String> state = new ArrayList<>();
        noName(t, r).ifPresent(state::add);
        state.addAll(states(r));
        if (r.clickable() != null) {
            state.add(r.clickable());
        }
        if (r.hidden()) {
            state.add(reach != null && reach.startsWith("hidden in ") ? reach : "hidden");
        } else if (reach != null && !reach.startsWith("hidden")) {
            state.add(reach);
        }
        return state;
    }

    /**
     * What a component that should have a name and has none says in its place: {@code no name; placeholder “Nickname”},
     * {@code no name; test id “close”}, {@code no name; id “save”} or {@code no name}; empty when it has a name, or
     * is of a kind that needs none, or is decorative: hidden from assistive technology, or inside a control that has
     * a name, such as a button's icon (#1132). An Unnamed Control when it is shown (ADR 0038).
     */
    private static Optional<String> noName(OfType t, Read r) {
        if (name(t, r) != null || !nameable(t) || r.facts().decorative()) {
            return Optional.empty();
        }
        String placeholder = normalize(r.facts().placeholder());
        String testId = normalize(r.facts().testId());
        String id = normalize(r.facts().id());
        return Optional.of(placeholder != null ? "no name; placeholder " + quote(placeholder)
                : testId != null ? "no name; test id " + quote(testId)
                : id != null ? "no name; id " + quote(id) : "no name");
    }

    /**
     * A component that should have a name, so that one without says {@code (no name)}, an accessibility finding: a
     * field or button, named by its label or text, and a dialog, which a screen reader announces by its name (#942).
     */
    private static boolean nameable(OfType t) {
        return LabelFilter.class.isAssignableFrom(t.type()) || TextFilter.class.isAssignableFrom(t.type())
                || UnifiedOverlayDialog.class.isAssignableFrom(t.type());
    }

    /**
     * A line's state for the console page's grid: everything its description says after the kind and name, {@code
     * value “Alan”; required}, {@code 3 rows: Name, Email}; empty when it says nothing.
     */
    private static List<String> rowState(OfType t, Read r, String reach) {
        List<String> state = new ArrayList<>();
        String value = value(r);
        if (value != null) {
            state.add("value " + quote(value));
        }
        if (r.state().checked()) {
            state.add("checked");
        }
        if (r.summary() != null) {
            state.add(r.summary());
        }
        state.addAll(bracketed(t, r, reach));
        return state;
    }

    /**
     * Whether a user acts on the component (#898): a field, button, link, grid, tabs and the like, or plain HTML that
     * says it is clickable; not a dialog, notification, message list, app layout or side nav, which hold or show
     * what is acted on, nor plain HTML listed in full, nor a custom Wrapper of none of the Unified API's interactive
     * types.
     */
    private static boolean interactive(OfType t, Read r) {
        String why = r.clickable();
        return why != null && !(why.startsWith("role ") && isMessage(why.substring("role ".length())))
                || INTERACTIVE.stream().anyMatch(type -> type.isAssignableFrom(t.type()));
    }

    /** What its field shows, {@code Alan}, {@code Finland}: never empty, and null when it shows nothing. */
    private static String value(Read r) {
        String value = r.state().value();
        return value == null || value.isEmpty() ? null : value;
    }

    /**
     * Its states but Reach, a clickable plain component's why and hidden, in the order they are printed:
     * {@code current}, {@code selected tab “Profile”}, {@code opened}, the ARIA states the page marks
     * ({@code pressed}, {@code selected}, {@code expanded}, {@code current page}), {@code invalid: “Enter a valid
     * email”}, {@code required}, {@code read-only}, {@code disabled}.
     */
    private static List<String> states(Read r) {
        List<String> states = new ArrayList<>();
        ElementFacts.State s = r.state();
        if (r.own() != null) {
            states.add(r.own());
        }
        // a stand-in name the Testing Tool gave a nameless control: where it came from (ADR 0034)
        StandInNameSource.describe(r.element()).ifPresent(states::add);
        if (s.selectedTab() != null && !s.selectedTab().isEmpty()) {
            states.add("selected tab " + quote(s.selectedTab()));
        }
        if (s.opened()) {
            states.add("opened");
        }
        states.addAll(s.aria()); // the states the page marks with ARIA (#1135)
        if (s.invalid()) {
            String message = normalize(s.errorMessage());
            states.add(message == null ? "invalid" : "invalid: " + quote(message));
        }
        if (s.required()) {
            states.add("required");
        }
        if (s.readOnly()) {
            states.add("read-only");
        }
        if (!s.enabled()) {
            states.add("disabled");
        }
        return states;
    }

    /**
     * Each component's Reach in words, from one run of the layout script with every listed type's own lookup
     * (ADR 0011, #494): {@code clipped}, {@code behind the AppLayout drawer}, {@code hidden in the MenuBar overflow};
     * none when it is visible or a user scrolls to it. A type whose matches the script counts differently, or one
     * read only in part, gets none: a read never fails the view.
     */
    private static Map<Read, String> reach(TestRun run, List<OfType> all) {
        Map<Read, String> words = new IdentityHashMap<>();
        rawReach(run, all).forEach((r, reach) -> {
            String word = switch (reach.reach()) {
                case "clipped" -> "clipped";
                case "behind" -> reach.by() == null ? "behind" : "behind " + reach.by();
                case "hidden" -> reach.by() == null ? null : "hidden in " + reach.by();
                default -> null;
            };
            if (word != null) {
                words.put(r, word);
            }
        });
        return words;
    }

    /**
     * Each component's Reach as the layout script reports it, with a cover that is itself listed named as its line
     * names it ({@code button “Menu”}); none for a type whose count disagrees, or that was read only in part.
     */
    private static Map<Read, LayoutMeasurement.Reach> rawReach(TestRun run, List<OfType> all) {
        List<OfType> measured = measured(all);
        List<List<LayoutMeasurement.Reach>> matches;
        try {
            matches = LayoutMeasurement.matches(run, targets(measured));
        } catch (RuntimeException e) {
            return Map.of();
        }
        return rawReach(measured, matches);
    }

    /**
     * The types the layout script measures: those read in full, in document order. Not images, which are cropped and
     * covered by design ({@link LayoutMeasurement#TYPES}).
     */
    private static List<OfType> measured(List<OfType> all) {
        return all.stream().filter(t -> !t.partial() && t.type() != UnifiedImage.class).toList();
    }

    /** The layout script's targets for these types: each one's own lookup. */
    private static List<com.vaadin.testing.unified.spi.LayoutScript.Target> targets(List<OfType> measured) {
        return measured.stream().map(t -> new com.vaadin.testing.unified.spi.LayoutScript.Target(
                BrowserQueries.cssSelector(t.tag(), t.selector()), LayoutMeasurement.interactive(t.type()))).toList();
    }

    /** A match of {@code measured}'s target {@code at[0]}, position {@code at[1]}, as its line names it; or null. */
    private static String named(List<OfType> measured, int target, int position) {
        if (target < 0 || target >= measured.size()) {
            return null;
        }
        OfType t = measured.get(target);
        return t.reads().stream().filter(r -> r.position() == position).findFirst().map(r -> words(t, r)).orElse(null);
    }

    private static Map<Read, LayoutMeasurement.Reach> rawReach(List<OfType> measured,
            List<List<LayoutMeasurement.Reach>> matches) {
        java.util.function.Function<int[], String> named = at -> at == null ? null : named(measured, at[0], at[1]);
        Map<Read, LayoutMeasurement.Reach> reaches = new IdentityHashMap<>();
        for (int k = 0; k < measured.size() && k < matches.size(); k++) {
            OfType t = measured.get(k);
            List<LayoutMeasurement.Reach> list = matches.get(k);
            if (list.size() != t.foundCount()) {
                continue;
            }
            for (Read r : t.reads()) {
                LayoutMeasurement.Reach reach = list.get(r.position());
                String cover = named.apply(reach.byMatch());
                reaches.put(r, cover == null ? reach : new LayoutMeasurement.Reach(reach.reach(), cover, null));
            }
        }
        return reaches;
    }

    /**
     * The page's components with their Reach, for a step the layout checks measured (ADR 0011): what a Viewport
     * Comparison compares across sizes. In a browser only; empty when nothing can be read.
     */
    static List<com.vaadin.testing.unified.internal.steps.StepRecorder.LayoutComponent> measuredComponents(TestRun run) {
        return measurePoint(run).components();
    }

    /** A measurement point's findings and components, from one run of the layout script (ADR 0011). */
    record Point(List<LayoutMeasurement.Finding> findings,
            List<com.vaadin.testing.unified.internal.steps.StepRecorder.LayoutComponent> components) {}

    /**
     * Measures the page for the layout checks: the Findable View's types, one run of the layout script for their
     * findings and Reach, and each finding's components named as their lines name them. Needs a real browser.
     */
    static Point measurePoint(TestRun run) {
        run.requireBrowser("Checking the layout");
        return run.steps().unrecorded(() -> {
            List<OfType> all = listTypes(run, null, false, new ArrayList<>(), new HashSet<>());
            List<OfType> measured = measured(all);
            String json = run.session().measureLayout(targets(measured), null);
            List<LayoutMeasurement.Finding> findings = LayoutMeasurement.parse(json, (t, i) -> {
                String name = t instanceof Number n && i instanceof Number p ? named(measured, n.intValue(),
                        p.intValue()) : null;
                return name != null ? name : "a component";
            }).findings();
            Map<Read, LayoutMeasurement.Reach> reaches = rawReach(measured, LayoutMeasurement.matches(json));
            List<com.vaadin.testing.unified.internal.steps.StepRecorder.LayoutComponent> components = new ArrayList<>();
            for (OfType t : all) {
                for (Read r : listed(t, 0)) {
                    LayoutMeasurement.Reach reach = reaches.get(r);
                    String raw = reach != null ? reach.reach() : r.hidden() ? "hidden" : "visible";
                    components.add(new com.vaadin.testing.unified.internal.steps.StepRecorder.LayoutComponent(
                            words(t, r), raw, reach == null ? null : reach.by()));
                }
            }
            return new Point(findings, components);
        });
    }

    /** The kind and name: {@code dialog “Edit person”}. */
    private static String words(OfType t, Read r) {
        String kind = kind(t);
        String name = name(t, r);
        return name == null ? kind : kind + " " + quote(name);
    }

    /** The kind in User Step words: {@code text field}, or a custom Wrapper's own. */
    private static String kind(OfType t) {
        return t.annotation().kind().isBlank() ? StepTarget.kindOf(t.type()) : t.annotation().kind();
    }

    /** The name a reader knows the component by: the first naming value it has. */
    private static String name(OfType t, Read r) {
        for (Namer namer : t.namers()) {
            if (namer.names() && r.valueOf(namer) != null) {
                return r.valueOf(namer);
            }
        }
        return null;
    }

    /**
     * The components of a plain HTML type that say they are clickable: those with a role ({@code [role]}) a user
     * activates or that shows a message ({@link #MESSAGE_ROLES}), then those with a {@code tabindex}
     * ({@code [tabindex]}) of 0 or more and no such role.
     */
    private static OfType clickable(TestRun run, Listed l, List<UnifiedElement> withRole,
            List<UnifiedElement> withTabIndex, boolean inTemplate) {
        Class<?> type = l.type();
        List<UnifiedElement> found = new ArrayList<>();
        List<String> why = new ArrayList<>();
        for (UnifiedElement e : withRole) {
            String role = role(e);
            if (isClickable(role) || isMessage(role)) {
                found.add(e);
                why.add("role " + role);
            }
        }
        for (UnifiedElement e : withTabIndex) {
            String role = role(e);
            if (!isClickable(role) && !isMessage(role) && tabIndex(e) >= 0) {
                found.add(e);
                why.add("focusable");
            }
        }
        if (found.isEmpty()) {
            return null;
        }
        found = found.subList(0, Math.min(found.size(), MAX_PER_TYPE));
        List<ElementFacts> facts = LookupFailures.facts(run, found);
        List<Namer> namers = namers(type, inTemplate);
        TestRun quick = run.withTimeout(Duration.ZERO);
        List<Read> reads = new ArrayList<>();
        for (int i = 0; i < found.size(); i++) {
            if (facts.get(i) != null && facts.get(i).internalPart()) {
                continue;
            }
            reads.add(read(quick, type, namers, found.get(i), facts.get(i), -1).clickable(why.get(i)));
        }
        return reads.isEmpty() ? null : new OfType(type, l.annotation(), l.tag(), List.of(), namers, reads, true, -1);
    }

    private static boolean isClickable(String role) {
        return role != null && CLICKABLE_ROLES.contains(role);
    }

    /** Whether a plain component with this role shows the user a message ({@link #MESSAGE_ROLES}). */
    private static boolean isMessage(String role) {
        return role != null && MESSAGE_ROLES.contains(role);
    }

    /** The element's first role, lower case, or null. */
    private static String role(UnifiedElement e) {
        String role = safely(() -> e.getAttribute("role"), null);
        return role == null || role.isBlank() ? null : role.strip().split("\\s+")[0].toLowerCase(Locale.ROOT);
    }

    private static int tabIndex(UnifiedElement e) {
        String value = safely(() -> e.getAttribute("tabindex"), null);
        try {
            return value == null ? -1 : Integer.parseInt(value.strip());
        } catch (NumberFormatException ex) {
            return -1;
        }
    }

    /**
     * For a clickable plain HTML component, whose type was read only in part: the best filter whose value only it
     * has among the clickable ones and that, run, finds exactly one component of its type in the scope.
     */
    private static String checkedLookup(TestRun run, OfType t, Read r, UnifiedElement scope, boolean inTemplate,
            String prefix) {
        for (Namer namer : t.namers()) {
            String value = r.valueOf(namer);
            if (value == null || namer.kind() == null || count(t.reads(), namer, value) != 1) {
                continue;
            }
            List<Filter> filters = List.of(new Filter(namer.kind(), null, value, true));
            int matches = safely(() -> run.session().find(new QuerySpec(t.annotation().value(), t.tag(), filters,
                    scope, inTemplate)).size(), 0);
            if (matches == 1) {
                return prefix + "find(" + t.type().getSimpleName() + ".class)." + namer.code(value);
            }
        }
        return null;
    }

    /**
     * The best filter whose value only this component has, or the bare lookup when it is the only one of its
     * type and has no such value; null when nothing of its own singles it out.
     */
    private static String uniqueLookup(OfType t, Read r, String prefix) {
        String find = prefix + "find(" + t.type().getSimpleName() + ".class)";
        for (Namer namer : t.namers()) {
            String value = r.valueOf(namer);
            if (value != null && count(t.reads(), namer, value) == 1) {
                return find + "." + namer.code(value);
            }
        }
        return t.reads().size() == 1 ? find : null;
    }

    /**
     * For a component nothing of its own singles out: the lookup through its nearest container with a test id or
     * an id, or through a listed container (a dialog), once run and found to match exactly one; else how many
     * are alike, and how many of them its container holds when that container is the only one with its test id
     * or id (a container every row shares tells nothing apart, #522).
     */
    private static String apart(TestRun run, OfType t, Read r, UnifiedElement scope, boolean inTemplate, String prefix,
            List<Container> containers) {
        Namer best = null;
        for (Namer namer : t.namers()) {
            if (r.valueOf(namer) != null) {
                best = namer;
                break;
            }
        }
        long alike = best == null ? t.reads().size() : count(t.reads(), best, r.valueOf(best));
        if (t.partial() && best != null && best.kind() != null) {
            // only the clickable ones were read: count every component of the type with this value (#523)
            List<Filter> same = List.of(new Filter(best.kind(), null, r.valueOf(best), true));
            alike = Math.max(alike, safely(() -> run.session().find(new QuerySpec(t.annotation().value(), t.tag(),
                    same, scope, inTemplate)).size(), 0));
        }
        String notUnique = "not unique: " + alike + " alike";
        if (best == null) {
            return notUnique;
        }
        String inner = ".find(" + t.type().getSimpleName() + ".class)." + best.code(r.valueOf(best));
        Filter.Kind kind = r.facts().ancestorTestId() != null ? Filter.Kind.TEST_ID
                : r.facts().ancestorId() != null ? Filter.Kind.ID : null;
        if (kind != null) {
            String value = kind == Filter.Kind.TEST_ID ? r.facts().ancestorTestId() : r.facts().ancestorId();
            Filter filter = new Filter(kind, null, value, true);
            Optional<UnifiedElement> container = safely(() -> single(run.session().find(
                    new QuerySpec(Component.class, "*", List.of(filter), scope, inTemplate))), Optional.empty());
            int inside = container.isPresent() ? countIn(run, t, best, r, container.get()) : 0;
            if (inside == 1) {
                return prefix + "find(" + UnifiedContainer.class.getSimpleName() + ".class)."
                        + new Namer(kind, null, null).code(value) + inner;
            }
            if (inside > 1) {
                String byData = byDataAttribute(run, t, best, r, scope, inTemplate, prefix);
                return byData != null ? byData
                        : notUnique + "; " + inside + " in container (" + StepTarget.words(filter) + ")";
            }
        }
        for (Container container : containers) {
            if (container.element() != r.element() && isOnlyOneIn(run, t, best, r, container.element())) {
                return notUnique + "; one in " + container.words() + ": " + container.lookup() + inner;
            }
        }
        String byData = byDataAttribute(run, t, best, r, scope, inTemplate, prefix);
        return byData != null ? byData : notUnique;
    }

    /**
     * The last resort for alike components (#547): the name, then the first of the component's {@code data-*}
     * attributes, by name, whose value none of the alike has, once run and found to match exactly one.
     */
    private static String byDataAttribute(TestRun run, OfType t, Namer best, Read r, UnifiedElement scope,
            boolean inTemplate, String prefix) {
        String name = r.valueOf(best);
        if (best.kind() == null || name == null) {
            return null;
        }
        List<Read> alike = t.reads().stream().filter(o -> name.equals(o.valueOf(best))).toList();
        for (Map.Entry<String, String> attribute : new java.util.TreeMap<>(r.facts().data()).entrySet()) {
            String value = attribute.getValue();
            if (value == null || alike.stream().filter(o -> value.equals(o.facts().data().get(attribute.getKey())))
                    .count() != 1) {
                continue;
            }
            List<Filter> filters = new ArrayList<>(t.selector());
            filters.add(new Filter(best.kind(), null, name, true));
            filters.add(new Filter(Filter.Kind.ATTRIBUTE, attribute.getKey(), value, true));
            int found = safely(() -> run.session().find(new QuerySpec(t.annotation().value(), t.tag(),
                    List.copyOf(filters), scope, inTemplate)).size(), 0);
            if (found == 1) {
                return prefix + "find(" + t.type().getSimpleName() + ".class)." + best.code(name)
                        + ".withAttribute(\"" + attribute.getKey() + "\", \"" + value + "\")";
            }
        }
        return null;
    }

    /** How many components the lookup by {@code namer} finds inside {@code container}; 0 when it can't be run. */
    private static int countIn(TestRun run, OfType t, Namer namer, Read r, UnifiedElement container) {
        return matchesIn(run, t, namer, r, container).size();
    }

    /**
     * Whether the container holds exactly one component of this name, and it is {@code r}'s: one alike elsewhere in
     * the scope may be the one it holds.
     */
    private static boolean isOnlyOneIn(TestRun run, OfType t, Namer namer, Read r, UnifiedElement container) {
        List<UnifiedElement> matches = matchesIn(run, t, namer, r, container);
        return matches.size() == 1 && matches.get(0) instanceof ElementIdentity identity
                && safely(() -> identity.isSameElement(r.element()), false);
    }

    private static List<UnifiedElement> matchesIn(TestRun run, OfType t, Namer namer, Read r,
            UnifiedElement container) {
        if (namer.kind() == null) {
            // a Wrapper's own filter runs in the core: its getter, read on each of the type in the container
            String value = r.valueOf(namer);
            TestRun quick = run.withTimeout(Duration.ZERO);
            List<UnifiedElement> found = safely(() -> run.session().find(new QuerySpec(t.annotation().value(), t.tag(),
                    t.selector(), container)), List.of());
            return found.stream().filter(e -> {
                Object w = Wrappers.newWrapper(t.type(), new LazyElement(fixed(e), -1, quick));
                return value.equals(normalize(safely(() -> (String) namer.getter().invoke(w), null)));
            }).toList();
        }
        List<Filter> filters = new ArrayList<>(t.selector());
        filters.add(new Filter(namer.kind(), null, r.valueOf(namer), true));
        return safely(() -> run.session().find(new QuerySpec(t.annotation().value(), t.tag(), List.copyOf(filters),
                container)), List.<UnifiedElement>of());
    }

    private static Optional<UnifiedElement> single(List<UnifiedElement> found) {
        return found.size() == 1 ? Optional.of(found.get(0)) : Optional.empty();
    }

    private static long count(List<Read> reads, Namer namer, String value) {
        return reads.stream().filter(o -> value.equals(o.valueOf(namer))).count();
    }

    // ---------------------------------------------------------------- rendering

    static String render(String header, Listing listing) {
        StringBuilder sb = new StringBuilder(header).append(": ");
        List<Line> lines = listing.lines();
        if (lines.isEmpty()) {
            sb.append("no component a Unified UI Test can find\n");
            notListed(sb, listing);
            return sb.toString();
        }
        sb.append(lines.size()).append(lines.size() == 1 ? " component\n" : " components\n");
        List<Line> shown = lines.subList(0, Math.min(MAX_LINES, lines.size()));
        appendLines(sb, shown);
        if (lines.size() > shown.size()) {
            sb.append("… and ").append(lines.size() - shown.size())
                    .append(" more: describe a container to see them\n");
        }
        notListed(sb, listing);
        return sb.toString();
    }

    /** {@code Not listed: link (UnsupportedOperationException: …)}, for each kind whose lookup threw (#611). */
    private static void notListed(StringBuilder sb, Listing listing) {
        listing.notListed().forEach(n -> sb.append("Not listed: ").append(n).append('\n'));
    }

    /** The lines, each description padded so the lookups line up. */
    static void appendLines(StringBuilder sb, List<Line> lines) {
        int width = Math.min(COLUMN, lines.stream().mapToInt(l -> l.description().length()).max().orElse(0));
        for (Line line : lines) {
            sb.append(line.description());
            sb.append(" ".repeat(Math.max(2, width + 2 - line.description().length())));
            sb.append(line.lookup()).append('\n');
        }
    }

    // ---------------------------------------------------------------- helpers

    /** Whitespace collapsed and trimmed, as the exact filters compare; null when blank. */
    private static String normalize(String value) {
        if (value == null) {
            return null;
        }
        String normalized = value.strip().replaceAll("\\s+", " ");
        return normalized.isEmpty() ? null : normalized;
    }

    private static String quote(String value) {
        return "“" + (value.length() > MAX_VALUE ? value.substring(0, MAX_VALUE) + "…" : value) + "”";
    }

    private static String javaString(String value) {
        return "\"" + value.replace("\\", "\\\\").replace("\"", "\\\"") + "\"";
    }

    private static ElementResolver fixed(UnifiedElement e) {
        return new ElementResolver() {
            @Override
            public List<UnifiedElement> resolve() {
                return List.of(e);
            }

            @Override
            public String describe() {
                return "a component of the Findable View";
            }
        };
    }

    private interface Reader<T> {
        T read() throws Exception;
    }

    private static <T> T safely(Reader<T> reader, T fallback) {
        try {
            return reader.read();
        } catch (Exception | AssertionError e) {
            return fallback;
        }
    }
}
