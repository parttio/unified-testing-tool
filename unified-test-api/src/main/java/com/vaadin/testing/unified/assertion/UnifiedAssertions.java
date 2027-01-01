package com.vaadin.testing.unified.assertion;

import com.vaadin.flow.component.Component;
import com.vaadin.testing.unified.Box;
import com.vaadin.testing.unified.UnifiedPage;
import com.vaadin.testing.unified.UnifiedWrapper;
import com.vaadin.testing.unified.component.UnifiedButton;
import com.vaadin.testing.unified.component.UnifiedConfirmDialog;
import com.vaadin.testing.unified.component.UnifiedDialog;
import com.vaadin.testing.unified.component.UnifiedLogin;
import com.vaadin.testing.unified.component.UnifiedOverlayDialog;
import com.vaadin.testing.unified.component.UnifiedGrid;
import com.vaadin.testing.unified.component.UnifiedList;
import com.vaadin.testing.unified.internal.grid.GridSupport;
import com.vaadin.testing.unified.internal.messages.MessageSupport;
import com.vaadin.testing.unified.component.UnifiedMessageList;
import java.util.List;
import com.vaadin.testing.unified.component.UnifiedNotification;
import com.vaadin.testing.unified.component.UnifiedCheckbox;
import com.vaadin.testing.unified.component.UnifiedComboBox;
import com.vaadin.testing.unified.component.UnifiedMultiSelectComboBox;
import com.vaadin.testing.unified.component.UnifiedRadioButtonGroup;
import com.vaadin.testing.unified.component.UnifiedSelect;
import com.vaadin.testing.unified.component.UnifiedTabSheet;
import com.vaadin.testing.unified.component.UnifiedDatePicker;
import com.vaadin.testing.unified.component.UnifiedField;
import com.vaadin.testing.unified.component.UnifiedNumberField;
import com.vaadin.testing.unified.component.UnifiedTextField;
import java.time.LocalDate;
import com.vaadin.testing.unified.internal.LazyElement;
import com.vaadin.testing.unified.internal.LayoutMeasurement;
import com.vaadin.testing.unified.internal.TestRun;
import com.vaadin.testing.unified.internal.Texts;
import com.vaadin.testing.unified.internal.UnifiedPageImpl;
import com.vaadin.testing.unified.internal.Wrappers;
import com.vaadin.testing.unified.internal.steps.Phrase;
import com.vaadin.testing.unified.internal.steps.Phrases;
import com.vaadin.testing.unified.internal.steps.StepTarget;
import com.vaadin.testing.unified.internal.steps.ViewDiff;
import com.vaadin.testing.unified.UnifiedAssertionError;
import java.util.Objects;
import java.util.LinkedHashSet;
import java.util.Set;
import com.vaadin.testing.unified.internal.failures.FailureMessage;
import com.vaadin.testing.unified.internal.failures.FailureParts;
import java.util.function.Predicate;
import java.util.function.Supplier;

/**
 * Retrying assertions: each check retries until the timeout (10 s default), then fails with the
 * expected and actual values. On Browserless, UI.access tasks and signals are flushed between tries.
 */
public final class UnifiedAssertions {
    private UnifiedAssertions() {}

    public static PageAssert assertThat(UnifiedPage page) {
        if (!(page instanceof UnifiedPageImpl impl)) {
            throw new IllegalArgumentException("Not an injected UnifiedPage: " + page);
        }
        return new PageAssert(impl.run());
    }

    public static TextFieldAssert assertThat(UnifiedTextField field) { return new TextFieldAssert(field); }
    public static NumberFieldAssert assertThat(UnifiedNumberField field) { return new NumberFieldAssert(field); }
    public static DatePickerAssert assertThat(UnifiedDatePicker field) { return new DatePickerAssert(field); }
    public static CustomFieldAssert assertThat(com.vaadin.testing.unified.component.UnifiedCustomField field) { return new CustomFieldAssert(field); }
    public static CheckboxAssert assertThat(UnifiedCheckbox checkbox) { return new CheckboxAssert(checkbox); }
    public static SingleSelectAssert assertThat(UnifiedComboBox field) {
        return new SingleSelectAssert(field, field::getSelectedItem, field::getItems);
    }
    public static SingleSelectAssert assertThat(UnifiedRadioButtonGroup field) {
        return new SingleSelectAssert(field, field::getSelectedItem, field::getItems);
    }

    public static SingleSelectAssert assertThat(UnifiedSelect field) {
        return new SingleSelectAssert(field, field::getSelectedItem, field::getItems);
    }
    public static MultiSelectAssert assertThat(UnifiedMultiSelectComboBox field) { return new MultiSelectAssert(field); }
    public static TabSheetAssert assertThat(UnifiedTabSheet tabSheet) { return new TabSheetAssert(tabSheet); }
    public static TextAreaAssert assertThat(com.vaadin.testing.unified.component.UnifiedTextArea field) { return new TextAreaAssert(field); }
    public static EmailFieldAssert assertThat(com.vaadin.testing.unified.component.UnifiedEmailField field) { return new EmailFieldAssert(field); }
    /** Its values read {@code “••••”} in a failure, as they do in the User Steps. */
    public static PasswordFieldAssert assertThat(com.vaadin.testing.unified.component.UnifiedPasswordField field) { return new PasswordFieldAssert(field); }
    public static IntegerFieldAssert assertThat(com.vaadin.testing.unified.component.UnifiedIntegerField field) { return new IntegerFieldAssert(field); }
    public static BigDecimalFieldAssert assertThat(com.vaadin.testing.unified.component.UnifiedBigDecimalField field) { return new BigDecimalFieldAssert(field); }
    public static DateTimePickerAssert assertThat(com.vaadin.testing.unified.component.UnifiedDateTimePicker field) { return new DateTimePickerAssert(field); }
    public static TabsAssert assertThat(com.vaadin.testing.unified.component.UnifiedTabs tabs) { return new TabsAssert(tabs); }
    public static DetailsAssert assertThat(com.vaadin.testing.unified.component.UnifiedDetails details) { return new DetailsAssert(details); }
    public static AccordionPanelAssert assertThat(com.vaadin.testing.unified.component.UnifiedAccordionPanel panel) { return new AccordionPanelAssert(panel); }
    public static AppLayoutAssert assertThat(com.vaadin.testing.unified.component.UnifiedAppLayout layout) { return new AppLayoutAssert(layout); }
    public static MenuBarAssert assertThat(com.vaadin.testing.unified.component.UnifiedMenuBar menuBar) { return new MenuBarAssert(menuBar); }
    public static SideNavAssert assertThat(com.vaadin.testing.unified.component.UnifiedSideNav sideNav) { return new SideNavAssert(sideNav); }
    public static SideNavItemAssert assertThat(com.vaadin.testing.unified.component.UnifiedSideNavItem item) { return new SideNavItemAssert(item); }
    public static ButtonAssert assertThat(UnifiedButton button) { return new ButtonAssert(button); }
    public static LinkAssert assertThat(com.vaadin.testing.unified.component.UnifiedLink link) { return new LinkAssert(link); }
    public static NotificationAssert assertThat(UnifiedNotification notification) { return new NotificationAssert(notification); }
    public static DialogAssert assertThat(UnifiedDialog dialog) { return new DialogAssert(dialog); }
    public static ConfirmDialogAssert assertThat(UnifiedConfirmDialog dialog) { return new ConfirmDialogAssert(dialog); }
    public static LoginAssert assertThat(UnifiedLogin login) { return new LoginAssert(login); }
    public static GridAssert assertThat(UnifiedGrid grid) { return new GridAssert(grid); }
    public static GridRowAssert assertThat(UnifiedGrid.UnifiedGridRow row) { return new GridRowAssert(row); }
    public static GridColumnAssert assertThat(UnifiedGrid.UnifiedGridColumn column) { return new GridColumnAssert(column); }
    public static MessageListAssert assertThat(com.vaadin.testing.unified.component.UnifiedMessageList list) { return new MessageListAssert(list); }
    public static MessageAssert assertThat(com.vaadin.testing.unified.component.UnifiedMessageList.UnifiedMessage message) { return new MessageAssert(message); }
    public static ListAssert assertThat(UnifiedList list) { return new ListAssert(list); }
    public static NativeInputAssert assertThat(com.vaadin.testing.unified.component.UnifiedNativeInput input) { return new NativeInputAssert(input); }
    public static VideoAssert assertThat(com.vaadin.testing.unified.component.UnifiedVideo video) { return new VideoAssert(video); }
    public static GenericAssert assertThat(UnifiedWrapper wrapper) { return new GenericAssert(wrapper); }

    // ---------------------------------------------------------------- shared retry

    /** Every retrying assertion ends here, and records one User Step: "see …" or "see no …". */
    static void check(TestRun run, Supplier<Phrase> step, Supplier<String> subject, String expectation,
            Object expected, Supplier<?> actual, Predicate<Object> ok) {
        check(run, step, subject, expectation, expected, actual, ok, false);
    }

    /**
     * @param closesByItself whether the target may close on its own while the check waits, as a notification does
     *     in a Flow page once its duration is up
     *     ({@link com.vaadin.testing.unified.spi.AdapterSession#notificationsCloseOnATimer}): the check then takes
     *     one view of the page while the target is there
     *     and not yet as expected, which {@code Changed by} compares with if the target is gone by the failure
     *     (#1072). Any other check reads no view of its own (#832).
     */
    static void check(TestRun run, Supplier<Phrase> step, Supplier<String> subject, String expectation,
            Object expected, Supplier<?> actual, Predicate<Object> ok, boolean closesByItself) {
        run.steps().check(step, run.window(), () -> {
            // the distinct values seen while waiting, in order: "Found “Saving…”, then “Saved Alan Turing”"
            Set<String> seen = new LinkedHashSet<>();
            // Once a read found the target, a later read that finds it gone is one "not yet" of this wait, not a wait
            // of its own: a notification that closes while the check waits fails on the text it showed, not on a
            // lookup that waited out a second timeout (#1072). The first read still waits for the target, so a
            // target that never shows fails on its lookup, with its Near Misses.
            boolean[] read = {false};
            // the page while a target that closes by itself was there and not yet as expected: Changed by, if the
            // target is gone by the failure's own view (#1072)
            ViewDiff.View[] whileShown = {null};
            try {
                return run.pollFor(() -> {
                    Object value = read[0] ? TestRun.asOneAttempt(actual) : actual.get();
                    read[0] = true;
                    String shown = shown(value);
                    seen.remove(shown); // the latest last
                    seen.add(shown);
                    if (ok.test(value)) {
                        return Boolean.TRUE;
                    }
                    if (closesByItself && whileShown[0] == null) {
                        whileShown[0] = run.steps().viewWhileChecking(run.window());
                    }
                    return null;
                }, () -> FailureParts.of(subject.get() + " " + expectation + (expected == null ? "" : " " + shown(expected)),
                        seen.isEmpty() ? null : FailureMessage.sequence(List.copyOf(seen))));
            } catch (UnifiedAssertionError e) {
                if (e.getCause() instanceof TestRun.NotYetException && whileShown[0] != null) {
                    e.parts().viewWhileShown(whileShown[0]);
                }
                throw e;
            }
        });
    }

    /** A value as a failure shows it: text quoted (“Saved”), lists in brackets, the rest as it prints. */
    static String shown(Object value) {
        if (value == null) {
            return "nothing";
        }
        if (value instanceof CharSequence text) {
            return "“" + Phrase.cut(text.toString()) + "”";
        }
        if (value instanceof java.util.Collection<?> values) {
            return "[" + String.join(", ", values.stream().map(UnifiedAssertions::shown).toList()) + "]";
        }
        return String.valueOf(value);
    }

    /** {@link #check} with the step worded from the expectation: "see text field “Name” with value “Alan”". */
    static void checkTarget(TestRun run, Supplier<StepTarget> target, String subject, String expectation,
            Object expected, Supplier<?> actual, Predicate<Object> ok) {
        checkTarget(run, target, subject, expectation, expected, actual, ok, false);
    }

    /** {@link #checkTarget}; {@code closesByItself} as for {@link #check}. */
    static void checkTarget(TestRun run, Supplier<StepTarget> target, String subject, String expectation,
            Object expected, Supplier<?> actual, Predicate<Object> ok, boolean closesByItself) {
        check(run, () -> Phrases.forCheck(target.get(), expectation, expected), () -> {
            try {
                return target.get().renderWithScope();
            } catch (RuntimeException e) {
                return subject;
            }
        }, expectation, expected, actual, ok, closesByItself);
    }

    /**
     * The overlays a lookup matches that are open right now ({@code opened} is true), named as a failure shows them:
     * {@code dialog “First”, dialog “Second”}; {@code none open} when there are none.
     */
    record OpenMatches(List<String> names) {
        boolean none() {
            return names.isEmpty();
        }

        @Override
        public String toString() {
            return names.isEmpty() ? "none open" : names.size() + " open: " + String.join(", ", names);
        }
    }

    static OpenMatches openMatches(LazyElement element, String kind,
            java.util.function.Function<com.vaadin.testing.unified.UnifiedElement, String> name) {
        return new OpenMatches(element.candidatesNow().stream()
                .filter(e -> Boolean.TRUE.equals(e.getPropertyBoolean("opened")))
                .map(e -> {
                    String shown = name.apply(e);
                    return shown == null || shown.isBlank() ? kind : kind + " " + shown(Texts.asRead(shown));
                })
                .toList());
    }

    /** A Dialog's {@code headerTitle}, a ConfirmDialog's {@code header}; null if it has none. */
    static String headerTitleOf(com.vaadin.testing.unified.UnifiedElement e) {
        String title = e.getProperty("headerTitle");
        return title == null || title.isEmpty() ? e.getProperty("header") : title;
    }

    /** A match count, read as "2 matches" in a failure. */
    private record Matches(int count) {
        @Override
        public String toString() {
            return count + (count == 1 ? " match" : " matches");
        }
    }

    static Object matches(int count) {
        return new Matches(count);
    }

    /** A text the user reads is {@code expected}, whitespace normalised, as the Wrapper's filter for it matches. */
    static boolean reads(Object actual, String expected) {
        return actual instanceof String text && com.vaadin.testing.unified.internal.Texts.reads(text, expected);
    }

    /** The texts a test expects in a grid, whitespace normalised as the grid's own texts are. */
    static List<String> asRead(List<String> expected) {
        return expected.stream().map(Texts::asRead).toList();
    }

    static int count(Object matches) {
        return ((Matches) matches).count();
    }

    /** A component's Reach as a failure shows it: {@code after scroll}, {@code clipped by div#box}. */
    record ReachShown(LayoutMeasurement.Reach reach) {
        @Override
        public String toString() {
            return reach.reach() + (reach.by() == null ? "" : " by " + reach.by());
        }
    }

    /** Layout Findings as a failure shows them: one after the other, or none. */
    record LayoutFindings(List<LayoutMeasurement.Finding> findings) {
        boolean none() {
            return findings.isEmpty();
        }

        @Override
        public String toString() {
            return findings.isEmpty() ? "no Layout Findings"
                    : String.join("; ", findings.stream().map(LayoutMeasurement.Finding::text).toList());
        }
    }

    /** Unnamed Controls as a failure shows them, in the Findable View's words: one after the other, or none. */
    record UnnamedControls(List<String> lines) {
        boolean none() {
            return lines.isEmpty();
        }

        @Override
        public String toString() {
            return lines.isEmpty() ? "no Unnamed Controls" : String.join("; ", lines);
        }
    }

    // ---------------------------------------------------------------- page

    public static final class PageAssert {
        private final TestRun run;

        PageAssert(TestRun run) { this.run = run; }

        public PageAssert isAt(Class<? extends Component> view) {
            check(run, () -> Phrases.page("see", "see " + Phrases.viewName(view)), () -> "the page", "to show",
                    view.getSimpleName(), () -> run.session().currentPath(), any -> run.session().isAt(view));
            return this;
        }

        /**
         * Nothing on the page scrolls sideways at the current Viewport: neither the page itself nor a container in it,
         * such as AppLayout's content area. Grid, Tabs, TabSheet and VirtualList scroll sideways by design and don't
         * count (ADR 0011). Retries until the timeout. Needs {@link com.vaadin.testing.unified.RequiresBrowser}.
         */
        public PageAssert hasNoHorizontalScroll() {
            run.requireBrowser("hasNoHorizontalScroll");
            check(run, () -> Phrases.page("see", "see no sideways scroll"), () -> "the page",
                    "to have no sideways scroll", null,
                    () -> new LayoutFindings(LayoutMeasurement.measure(run, null).findings("scroll")),
                    v -> ((LayoutFindings) v).none());
            return this;
        }

        /**
         * No Layout Finding on the page at the current Viewport: nothing scrolls sideways
         * ({@link #hasNoHorizontalScroll()}), no component is clipped out of reach, and no component a user acts on
         * overlaps another (ADR 0011). Retries until the timeout. Needs
         * {@link com.vaadin.testing.unified.RequiresBrowser}.
         */
        public PageAssert hasNoLayoutFindings() {
            run.requireBrowser("hasNoLayoutFindings");
            check(run, () -> Phrases.page("see", "see no Layout Findings"), () -> "the page",
                    "to have no Layout Findings", null,
                    () -> new LayoutFindings(LayoutMeasurement.measure(run, null).findings()),
                    v -> ((LayoutFindings) v).none());
            return this;
        }

        /**
         * No Unnamed Control on the page: every field, button and dialog shown has a label, text or accessible name, so
         * users of a screen reader can name it too. A placeholder, test id or id is no name (ADR 0038). Works on every
         * Testing Tool, with or without View Diffs, and retries until the timeout.
         */
        public PageAssert hasNoUnnamedComponents() {
            check(run, () -> Phrases.page("see no", "see no unnamed components"), () -> "the page",
                    "to have no Unnamed Controls", null,
                    () -> new UnnamedControls(com.vaadin.testing.unified.internal.FindableView.view(run).whole()
                            .components().stream()
                            .map(com.vaadin.testing.unified.internal.FindableView.ViewComponent::unnamedLine)
                            .filter(java.util.Objects::nonNull).toList()),
                    v -> ((UnnamedControls) v).none());
            return this;
        }

        public PageAssert hasPath(String path) {
            String expected = path.startsWith("/") ? path.substring(1) : path;
            check(run, () -> Phrase.template("see", "see path {value}", null, List.of(expected)), () -> "the page",
                    "to have path", expected, () -> run.session().currentPath(), expected::equals);
            return this;
        }

        /**
         * The page's path matches this regular expression as a whole, for a path the test only partly knows, such
         * as {@code "products/\\d+"} after opening an item whose id it doesn't know. The path is the one
         * {@link #hasPath(String)} compares: no leading {@code /}, no query string. Retries until the timeout.
         *
         * @throws java.util.regex.PatternSyntaxException at once, if {@code regex} is not a regular expression
         */
        public PageAssert hasPathMatching(String regex) {
            return hasPathMatching(java.util.regex.Pattern.compile(regex));
        }

        /**
         * {@link #hasPathMatching(String)} with a compiled pattern, e.g. one with
         * {@link java.util.regex.Pattern#CASE_INSENSITIVE}. The User Step shows the pattern's text.
         */
        public PageAssert hasPathMatching(java.util.regex.Pattern pattern) {
            java.util.regex.Pattern relative = pattern.pattern().startsWith("/")
                    ? java.util.regex.Pattern.compile(pattern.pattern().substring(1), pattern.flags()) : pattern;
            String regex = relative.pattern();
            check(run, () -> Phrase.template("see", "see path matching {value}", null, List.of(regex)),
                    () -> "the page", "to have path matching", regex, () -> run.session().currentPath(),
                    v -> v != null && relative.matcher(withoutLeadingSlash(v.toString())).matches());
            return this;
        }

        /**
         * The page's whole URL is exactly this, as the browser shows it ({@code location.href}): scheme, host and port,
         * path, query string and fragment, as they are encoded in the address. Unlike {@link #hasPath(String)}, it
         * also sees a page outside the Base URL, and the fragment, where a page keeps its state or an anchor's target.
         * Retries until the timeout. Needs {@link com.vaadin.testing.unified.RequiresBrowser}: Browserless has no
         * address beyond the path and query string the application's router sees.
         */
        public PageAssert hasUrl(String url) {
            run.requireBrowser("hasUrl");
            check(run, () -> Phrase.template("see", "see URL {value}", null, List.of(url)), () -> "the page",
                    "to have URL", url, () -> run.session().currentUrl(), url::equals);
            return this;
        }

        /**
         * The page's whole URL, as {@link #hasUrl(String)} reads it, holds this text, such as the directory a page
         * was opened from. Retries until the timeout. Needs {@link com.vaadin.testing.unified.RequiresBrowser}.
         */
        public PageAssert hasUrlContaining(String text) {
            run.requireBrowser("hasUrlContaining");
            check(run, () -> Phrase.template("see", "see URL containing {value}", null, List.of(text)),
                    () -> "the page", "to have URL containing", text, () -> run.session().currentUrl(),
                    v -> v != null && v.toString().contains(text));
            return this;
        }

        /**
         * The page's whole URL, as {@link #hasUrl(String)} reads it, matches this regular expression as a whole, for
         * a URL the test only partly knows, such as one at another port: {@code "http://localhost:\\d+/console\\?.*"}.
         * Retries until the timeout. Needs {@link com.vaadin.testing.unified.RequiresBrowser}.
         *
         * @throws java.util.regex.PatternSyntaxException at once, if {@code regex} is not a regular expression
         */
        public PageAssert hasUrlMatching(String regex) {
            return hasUrlMatching(java.util.regex.Pattern.compile(regex));
        }

        /**
         * {@link #hasUrlMatching(String)} with a compiled pattern, e.g. one with
         * {@link java.util.regex.Pattern#CASE_INSENSITIVE}. The User Step shows the pattern's text.
         */
        public PageAssert hasUrlMatching(java.util.regex.Pattern pattern) {
            run.requireBrowser("hasUrlMatching");
            String regex = pattern.pattern();
            check(run, () -> Phrase.template("see", "see URL matching {value}", null, List.of(regex)),
                    () -> "the page", "to have URL matching", regex, () -> run.session().currentUrl(),
                    v -> v != null && pattern.matcher(v.toString()).matches());
            return this;
        }

        /**
         * The fragment of the page's URL, after the {@code #}, is exactly this, as it is encoded in the address: where
         * a page that routes by fragment keeps its state ({@code "todo=1&stage=1"}), or the anchor a link went to. A
         * leading {@code #} is ignored; {@code ""} checks that the URL has no fragment. Retries until the timeout.
         * Needs {@link com.vaadin.testing.unified.RequiresBrowser}: the fragment never reaches the server.
         */
        public PageAssert hasFragment(String fragment) {
            run.requireBrowser("hasFragment");
            String expected = fragment.startsWith("#") ? fragment.substring(1) : fragment;
            check(run, () -> Phrase.template("see", "see fragment {value}", null, List.of(expected)),
                    () -> "the page", "to have fragment", expected, () -> fragmentOf(run.session().currentUrl()),
                    expected::equals);
            return this;
        }

        /** The fragment of {@code url}, without its {@code #}: empty for none. */
        static String fragmentOf(String url) {
            if (url == null) {
                return null;
            }
            int hash = url.indexOf('#');
            return hash < 0 ? "" : url.substring(hash + 1);
        }

        private static String withoutLeadingSlash(String path) {
            return path.startsWith("/") ? path.substring(1) : path;
        }

        /**
         * The page's title is exactly this: what the browser shows on the tab, set by the view's
         * {@code @PageTitle}, {@code HasDynamicTitle} or {@code Page.setTitle(..)}. On Browserless, the title the
         * UI last set.
         */
        public PageAssert hasTitle(String title) {
            check(run, () -> Phrase.template("see", "see title {value}", null, List.of(title)), () -> "the page",
                    "to have title", title, () -> run.session().title(), v -> Objects.equals(v, title));
            return this;
        }

        /**
         * Nothing went wrong behind the user's back so far in this test: the application logged no error, and no
         * browser console of the test's windows got one. What was logged is in the failure, and under the User
         * Step during which it was logged in the reports. It doesn't wait: put it after the check that shows the
         * action is over.
         * <p>
         * Which lines count follows {@code vaadin.testing.user-steps.server-log}; with {@code off} only the
         * console is checked. Console errors are known on Testing Tools that can read the console. A line that
         * {@code vaadin.testing.user-steps.ignored-errors}, one regex for the run, finds in the line's printed text
         * ({@code console ERROR: …}) doesn't count, and still shows in the reports.
         */
        public PageAssert hasNoErrors() {
            // checked once: an error that was logged doesn't go away by waiting
            run.steps().check(() -> Phrases.page("see no", "see no errors"), run.window(), () -> {
                List<String> errors = run.steps().errors().stream()
                        .map(com.vaadin.testing.unified.internal.steps.StepRecorder.LogLine::text).toList();
                if (!errors.isEmpty()) {
                    throw run.failure(com.vaadin.testing.unified.internal.failures.FailureParts.of(
                            "no error in the application's log or a browser's console",
                            errors.size() + ": " + String.join("; ", errors)), null);
                }
                return null;
            });
            return this;
        }

        /**
         * No request left the application so far in this test: every URL the browsers of the test's windows requested
         * since the test started is under the Base URL. For an application that must work offline, or keep what its
         * users do to itself: no CDN, no web font, no analytics. The URLs requested elsewhere are in the failure. It
         * doesn't wait: put it after the check that shows the page is done. A request counts whether or not it was
         * answered. A {@code data:}, {@code blob:} or {@code about:} URL never leaves the browser and doesn't count.
         * Needs {@link com.vaadin.testing.unified.RequiresBrowser}: Browserless has no browser to request anything.
         */
        public PageAssert hasNoRequestsOutside() {
            return noRequestsOutside(List.of());
        }

        /**
         * {@link #hasNoRequestsOutside()}, where the pages may also request the URLs that start with one of these, such
         * as {@code "file:"} for a page opened from disk, or {@code "https://cdn.example.com/"} for a CDN of the
         * application's own. A prefix is compared as it is written, so end a host with its {@code /}.
         */
        public PageAssert hasNoRequestsOutside(String urlPrefix, String... moreUrlPrefixes) {
            List<String> prefixes = new java.util.ArrayList<>();
            prefixes.add(Objects.requireNonNull(urlPrefix, "urlPrefix"));
            for (String more : moreUrlPrefixes) {
                prefixes.add(Objects.requireNonNull(more, "moreUrlPrefixes"));
            }
            return noRequestsOutside(List.copyOf(prefixes));
        }

        private PageAssert noRequestsOutside(List<String> prefixes) {
            run.requireBrowser("hasNoRequestsOutside");
            String words = prefixes.isEmpty() ? "see no requests outside the application"
                    : "see no requests outside the application and {value}";
            // checked once, as hasNoErrors(): a request that was sent doesn't go away by waiting
            run.steps().check(() -> Phrase.template("see no", words, null, prefixes), run.window(), () -> {
                String baseUrl = run.steps().baseUrl();
                List<String> allowed = new java.util.ArrayList<>(prefixes);
                if (baseUrl != null) {
                    allowed.add(baseUrl.endsWith("/") ? baseUrl : baseUrl + "/");
                }
                List<String> outside = run.steps().requestedUrls().stream()
                        .filter(url -> !requestedInside(url, baseUrl, allowed)).toList();
                if (!outside.isEmpty()) {
                    String application = baseUrl == null ? "the application" : "the application (" + baseUrl + ")";
                    String expected = "no request outside " + application + (prefixes.isEmpty() ? ""
                            : " and " + prefixes.stream().map(p -> "“" + p + "”")
                                    .collect(java.util.stream.Collectors.joining(", ")));
                    throw run.failure(com.vaadin.testing.unified.internal.failures.FailureParts.of(expected,
                            outside.size() + ": " + String.join("; ", outside)), null);
                }
                return null;
            });
            return this;
        }

        /** Whether {@code url} stays in the browser, is the Base URL itself, or starts with one of {@code allowed}. */
        static boolean requestedInside(String url, String baseUrl, List<String> allowed) {
            if (url.startsWith("data:") || url.startsWith("blob:") || url.startsWith("about:") || url.equals(baseUrl)) {
                return true;
            }
            return allowed.stream().anyMatch(url::startsWith);
        }

        public PageAssert hasQueryParameter(String name, String value) {
            check(run, () -> Phrase.template("see", "see query parameter “" + name + "” with {value}", null,
                            value == null ? List.of() : List.of(value)), () -> "query parameter “" + name + "”", "to be", value,
                    () -> run.session().queryParameter(name).orElse(null), v -> Objects.equals(v, value));
            return this;
        }
    }

    // ---------------------------------------------------------------- wrappers

    public abstract static class WrapperAssert<SELF extends WrapperAssert<SELF>> {
        final UnifiedWrapper wrapper;
        final LazyElement element;
        final TestRun run;

        WrapperAssert(UnifiedWrapper wrapper) {
            this.wrapper = wrapper;
            this.element = Wrappers.lazyElementOf(wrapper);
            this.run = element.run();
        }

        @SuppressWarnings("unchecked")
        SELF self() { return (SELF) this; }

        SELF check(String expectation, Object expected, Supplier<?> actual, Predicate<Object> ok) {
            // asked for by a Replay held before this step, while the assertion the test called is on the stack
            element.aim(() -> com.vaadin.testing.unified.internal.StepCode.assertion(element, expected));
            // a notification closes by itself in a Flow page, maybe while this waits (#1072)
            UnifiedAssertions.checkTarget(run, () -> StepTarget.of(element), element.describe(), expectation, expected,
                    actual, ok, wrapper instanceof UnifiedNotification && run.session().notificationsCloseOnATimer());
            return self();
        }

        /**
         * {@link #check} on what a user typed, or a value that may hold it: on a password field its text never reaches
         * the failure, as it never reaches the User Steps, and reads {@code “••••”}, expected and found.
         */
        SELF checkTyped(String expectation, Object expected, Supplier<?> actual, Predicate<Object> ok) {
            if (!secret()) {
                return check(expectation, expected, actual, ok);
            }
            return check(expectation, Hidden.of(expected), () -> Hidden.of(actual.get()), v -> ok.test(Hidden.reveal(v)));
        }

        /** Whether what is typed into the component is hidden in the reports (a password field). */
        private boolean secret() {
            try {
                return StepTarget.of(element).secret();
            } catch (RuntimeException e) {
                return false;
            }
        }

        /**
         * One or more components match the lookup (for a Wrapper from {@code all()}: one at its position). For an exact
         * number, {@link #hasCount(int)}.
         */
        public SELF exists() {
            int needed = Math.max(element.index(), 0) + 1;
            return check("to exist", null, () -> matches(element.countNow()), v -> count(v) >= needed);
        }

        /** No component matches the lookup, e.g. after it was removed. */
        public SELF doesNotExist() {
            int needed = Math.max(element.index(), 0) + 1;
            return check("not to exist", null, () -> matches(element.countNow()), v -> count(v) < needed);
        }

        /** Exactly this many components match the lookup. */
        public SELF hasCount(int expected) {
            return check("to have count", expected, element::countNow, v -> Objects.equals(v, expected));
        }

        /**
         * On screen at the current Viewport without scrolling, whether or not something covers it (ADR 0011). Retries
         * until the timeout. Needs {@link com.vaadin.testing.unified.RequiresBrowser}.
         */
        public SELF isInViewport() {
            run.requireBrowser("isInViewport");
            return check("to be in the viewport", null, this::reach,
                    v -> Set.of("visible", "behind").contains(((ReachShown) v).reach().reach()));
        }

        /**
         * Not cut off: neither a box with hidden overflow nor the page keeps a user from it, though they may have to
         * scroll to it (ADR 0011). Retries until the timeout. Needs {@link com.vaadin.testing.unified.RequiresBrowser}.
         */
        public SELF isNotClipped() {
            run.requireBrowser("isNotClipped");
            return check("not to be clipped", null, this::reach,
                    v -> !Set.of("clipped", "hidden").contains(((ReachShown) v).reach().reach()));
        }

        private ReachShown reach() {
            return new ReachShown(LayoutMeasurement.measure(run, element.concrete()).subject());
        }

        public SELF isVisible() { return check("to be visible", null, wrapper::isVisible, Boolean.TRUE::equals); }
        public SELF isHidden() { return check("to be hidden", null, wrapper::isVisible, Boolean.FALSE::equals); }
        public SELF isEnabled() { return check("to be enabled", null, wrapper::isEnabled, Boolean.TRUE::equals); }
        public SELF isDisabled() { return check("to be disabled", null, wrapper::isEnabled, Boolean.FALSE::equals); }

        /**
         * Focus is on the component, where the keyboard types: it is the focused element, or a web component whose own
         * part has it, such as a text field's input. Not a component focus is merely inside, such as a dialog around
         * a focused button. Retries until the timeout. The User Step reads "see heading “Help” focused". Browserless
         * has no browser focus: it reads its own focus tracking ({@link com.vaadin.testing.unified.UnifiedElement#hasFocus()}).
         */
        public SELF hasFocus() { return check("to be focused", null, element::hasFocus, Boolean.TRUE::equals); }

        /**
         * The component is the page's full screen ({@code document.fullscreenElement}): it fills the screen, as after
         * its {@code requestFullscreen()}. Retries until the timeout. The User Step reads "see div … full screen".
         * Needs {@link com.vaadin.testing.unified.RequiresBrowser}.
         */
        public SELF isFullScreen() {
            run.requireBrowser("isFullScreen");
            return check("to be full screen", null, element::isFullScreen, Boolean.TRUE::equals);
        }

        /**
         * The component is not the page's full screen: the page left it, or another element has it. Retries until the
         * timeout. The User Step reads "see div … not full screen". Needs
         * {@link com.vaadin.testing.unified.RequiresBrowser}.
         */
        public SELF isNotFullScreen() {
            run.requireBrowser("isNotFullScreen");
            return check("not to be full screen", null, element::isFullScreen, Boolean.FALSE::equals);
        }

        /**
         * The component comes before {@code other} in the page's document order: it starts earlier, and neither is
         * inside the other. Retries until the timeout. The User Step reads
         * "see paragraph (id “changed-filter”) before list (id “todos”)". On every Testing Tool: Browserless reads the order
         * of the server-side elements ({@link com.vaadin.testing.unified.UnifiedElement#isBefore}).
         */
        public SELF isBefore(UnifiedWrapper other) {
            com.vaadin.testing.unified.UnifiedElement them = Objects.requireNonNull(other, "other").element();
            return check("to be before", otherTarget(them), () -> order(them), v -> v == Order.BEFORE);
        }

        /**
         * The component's box is at these fractions of {@code other}'s, its left and top edges, its width and its
         * height each give or take a pixel and a half for rounding:
         * {@code isPlacedAt(video, 0.25, 0.5, 0.5, 0.25)} for a box whose left edge is a quarter of the way across the video,
         * its top halfway down, half as wide and a quarter as high. For a box drawn over a picture, a map or a video,
         * which must land where it means, at any size. Retries until the timeout. The User Step reads
         * "see span (class name “target”) at left 25%, top 50%, 50% × 25% of video". Needs
         * {@link com.vaadin.testing.unified.RequiresBrowser}: Browserless lays nothing out.
         *
         * @param left the left edge's distance from {@code other}'s, as a fraction of its width
         * @param top the top edge's distance from {@code other}'s, as a fraction of its height
         * @param width a fraction of {@code other}'s width
         * @param height a fraction of {@code other}'s height
         */
        public SELF isPlacedAt(UnifiedWrapper other, double left, double top, double width, double height) {
            run.requireBrowser("isPlacedAt");
            com.vaadin.testing.unified.UnifiedElement them = Objects.requireNonNull(other, "other").element();
            Box fractions = new Box(left, top, width, height);
            return check("to be at", percents(fractions) + " of " + otherTarget(them),
                    () -> new Placed(element.getBox(), them.getBox()), v -> ((Placed) v).isAt(fractions));
        }

        /** How {@code other} reads in the User Step: {@code list (id “todos”)}. */
        private static String otherTarget(com.vaadin.testing.unified.UnifiedElement other) {
            try {
                return other instanceof LazyElement lazy ? StepTarget.of(lazy).render(false) : other.getTag();
            } catch (RuntimeException e) {
                return "the other component";
            }
        }

        /** Where the component is next to {@code other}. */
        private Order order(com.vaadin.testing.unified.UnifiedElement other) {
            if (element.isBefore(other)) {
                return Order.BEFORE;
            }
            return other.isBefore(element) ? Order.AFTER : Order.NEITHER;
        }

        /** Where a component is next to another, as a failure says it: {@code after}. */
        private enum Order {
            BEFORE("before"), AFTER("after"), NEITHER("inside or around it, or apart from it");

            private final String words;

            Order(String words) {
                this.words = words;
            }

            @Override
            public String toString() {
                return words;
            }
        }

        /** {@code left 25%, top 50%, 50% × 25%}. */
        private static String percents(Box fractions) {
            return "left " + percent(fractions.x()) + ", top " + percent(fractions.y()) + ", "
                    + percent(fractions.width()) + " × " + percent(fractions.height());
        }

        private static String percent(double fraction) {
            return java.math.BigDecimal.valueOf(Math.round(fraction * 10000) / 100.0).stripTrailingZeros().toPlainString()
                    + "%";
        }

        /** A box and the box it is placed in, read together; a failure shows where it is, in fractions. */
        private record Placed(Box box, Box outer) {
            /** A pixel and a half: browsers round a box's edges to device pixels. */
            static final double TOLERANCE = 1.5;

            boolean isAt(Box f) {
                return outer.width() > 0 && outer.height() > 0
                        && Math.abs(box.x() - (outer.x() + f.x() * outer.width())) <= TOLERANCE
                        && Math.abs(box.y() - (outer.y() + f.y() * outer.height())) <= TOLERANCE
                        && Math.abs(box.width() - f.width() * outer.width()) <= TOLERANCE
                        && Math.abs(box.height() - f.height() * outer.height()) <= TOLERANCE;
            }

            @Override
            public String toString() {
                return outer.width() > 0 && outer.height() > 0 ? percents(box.within(outer)) + " (" + box + " in " + outer + ")"
                        : box + ", in an empty box";
            }
        }

        /**
         * The text {@code hasText(..)}, {@code hasTextContaining(..)} and {@code hasTextMatching(..)} read: the
         * element's ({@link com.vaadin.testing.unified.UnifiedElement#getText()}), unless the Wrapper reads its own,
         * as a confirm dialog reads its message.
         */
        Supplier<?> shownText() {
            return element::getText;
        }

        /** The element's text ({@link com.vaadin.testing.unified.UnifiedElement#getText()}), exactly. */
        public SELF hasText(String expected) {
            return check("to have text", expected, shownText(), v -> Objects.equals(v, expected));
        }

        public SELF hasTextContaining(String part) {
            return check("to have text containing", part, shownText(), v -> v != null && v.toString().contains(part));
        }

        /**
         * The text {@link #hasText(String)} reads matches this regular expression as a whole, for a text the test
         * only partly knows: a time, a date or a generated id, such as {@code "Recheck 2, \\d\\d:\\d\\d"}.
         * Retries until the timeout. The User Step shows the pattern.
         *
         * @throws java.util.regex.PatternSyntaxException at once, if {@code regex} is not a regular expression
         */
        public SELF hasTextMatching(String regex) {
            return hasTextMatching(java.util.regex.Pattern.compile(regex));
        }

        /**
         * {@link #hasTextMatching(String)} with a compiled pattern, e.g. one with
         * {@link java.util.regex.Pattern#CASE_INSENSITIVE}. The User Step shows the pattern's text.
         */
        public SELF hasTextMatching(java.util.regex.Pattern pattern) {
            return check("to have text matching", pattern.pattern(), shownText(),
                    v -> v != null && pattern.matcher(v.toString()).matches());
        }

        /**
         * The element's property {@code name} reads {@code value}. On a password field the failure hides both values,
         * whatever the property, as its User Step does: a property check can read what the user typed.
         */
        public SELF hasProperty(String name, Object value) {
            String expected = String.valueOf(value);
            return checkTyped("to have property " + name, expected, () -> element.getProperty(name), expected::equals);
        }

        /** Needs {@code @RequiresBrowser}. */
        public SELF hasCssValue(String property, String value) {
            run.requireBrowser("hasCssValue");
            return check("to have CSS " + property, value, () -> element.getCssValue(property),
                    value::equals);
        }
    }

    /** A text, as a failure shows a secret one: {@code “••••”}. Empty text stays as it is: it hides nothing. */
    private record Hidden(CharSequence text) {
        static Object of(Object value) {
            return value instanceof CharSequence text && !text.isEmpty() ? new Hidden(text) : value;
        }

        static Object reveal(Object value) {
            return value instanceof Hidden hidden ? hidden.text : value;
        }

        @Override
        public String toString() {
            return "“" + com.vaadin.testing.unified.internal.steps.Phrase.MASK + "”";
        }
    }

    public static final class GenericAssert extends WrapperAssert<GenericAssert> {
        GenericAssert(UnifiedWrapper wrapper) { super(wrapper); }
    }

    /**
     * A list, {@code <ol>} or {@code <ul>}: its own items' texts, as {@link UnifiedList#getItems()} reads them, each read as a user reads it, as
     * {@code withText(..)} compares it: stripped, each run of whitespace one space. Every check is of all its items,
     * in order, and retries until the timeout, as a breadcrumb or a menu changes after a click.
     */
    public static final class ListAssert extends WrapperAssert<ListAssert> {
        private final UnifiedList list;

        ListAssert(UnifiedList list) { super(list); this.list = list; }

        /**
         * Exactly these items, in this order, such as a breadcrumb's {@code "To do", "2. Fix a failing test"}; none
         * for a list without items. The User Step reads {@code see list … with items “To do”, “2. Fix a failing test”}.
         */
        public ListAssert hasItems(String... expected) {
            List<String> items = List.of(expected);
            if (items.isEmpty()) {
                return check("to have no items", null, this::items, v -> ((List<?>) v).isEmpty());
            }
            return check("to have items", items, this::items, v -> each(v, items, Texts::reads));
        }

        /**
         * As many items as parts, in this order, each containing its part, for items the test only partly knows,
         * such as a main menu's {@code "To do", "All tests"} with their counts after them. A part is read as an item
         * is, stripped and its whitespace normalised.
         */
        public ListAssert hasItemsContaining(String... parts) {
            List<String> expected = List.of(parts);
            return check("to have items containing", expected, this::items,
                    v -> each(v, expected, (item, part) -> item.contains(Texts.asRead(part))));
        }

        /**
         * As many items as regular expressions, in this order, each matching its own as a whole, as
         * {@link #hasTextMatching(String)} does: {@code "To do", "1\\. .+", "Replay before step 2, \\d\\d:\\d\\d"}.
         *
         * @throws java.util.regex.PatternSyntaxException at once, if one is not a regular expression
         */
        public ListAssert hasItemsMatching(String... regexes) {
            List<java.util.regex.Pattern> patterns = java.util.Arrays.stream(regexes).map(java.util.regex.Pattern::compile).toList();
            return check("to have items matching", List.of(regexes), this::items,
                    v -> each(v, patterns, (item, pattern) -> pattern.matcher(item).matches()));
        }

        private List<String> items() {
            return list.getItems().stream().map(Texts::asRead).toList();
        }

        /** As many items as expected, each one {@code fits} the expected one at its place. */
        private static <T> boolean each(Object items, List<T> expected, java.util.function.BiPredicate<String, T> fits) {
            List<?> read = (List<?>) items;
            if (read.size() != expected.size()) {
                return false;
            }
            for (int i = 0; i < read.size(); i++) {
                if (!fits.test((String) read.get(i), expected.get(i))) {
                    return false;
                }
            }
            return true;
        }
    }

    /**
     * A plain {@code <input>} a user types into ({@link com.vaadin.testing.unified.component.UnifiedNativeInput}): the
     * text it holds. Each check retries until the timeout.
     */
    public static final class NativeInputAssert extends WrapperAssert<NativeInputAssert> {
        private final com.vaadin.testing.unified.component.UnifiedNativeInput input;

        NativeInputAssert(com.vaadin.testing.unified.component.UnifiedNativeInput input) { super(input); this.input = input; }

        /** It holds exactly this text. The User Step reads {@code see text field “City” with value “Turku”}. */
        public NativeInputAssert hasValue(String expected) {
            return check("to have value", expected, input::getValue, v -> Objects.equals(v, expected));
        }

        /** It holds no text. */
        public NativeInputAssert isEmpty() {
            return check("to be empty", null, input::getValue, v -> ((String) v).isEmpty());
        }
    }

    /**
     * A plain {@code <video>} ({@link com.vaadin.testing.unified.component.UnifiedVideo}). Each check retries until
     * the timeout. Needs {@link com.vaadin.testing.unified.RequiresBrowser}: Browserless plays no media.
     */
    public static final class VideoAssert extends WrapperAssert<VideoAssert> {
        private final com.vaadin.testing.unified.component.UnifiedVideo video;

        VideoAssert(com.vaadin.testing.unified.component.UnifiedVideo video) { super(video); this.video = video; }

        /**
         * The browser has loaded enough of it to know its length and size, so that it can play
         * ({@link com.vaadin.testing.unified.component.UnifiedVideo#isLoaded()}): for a video the page has just
         * recorded or opened. The User Step reads {@code see video loaded}.
         */
        public VideoAssert isLoaded() {
            run.requireBrowser("isLoaded");
            return check("to be loaded", null, video::isLoaded, Boolean.TRUE::equals);
        }
    }

    /** Label and validation checks shared by input fields. */
    public abstract static class FieldAssert<SELF extends FieldAssert<SELF>> extends WrapperAssert<SELF> {
        final UnifiedField field;

        FieldAssert(UnifiedField field) { super(field); this.field = field; }

        public SELF isValid() { return check("to be valid", null, field::isInvalid, Boolean.FALSE::equals); }
        public SELF isInvalid() { return check("to be invalid", null, field::isInvalid, Boolean.TRUE::equals); }

        public SELF hasErrorMessage(String expected) {
            return check("to have error message", expected, field::getErrorMessage, v -> Objects.equals(v, expected));
        }

        public SELF isRequired() { return check("to be required", null, field::isRequired, Boolean.TRUE::equals); }

        public SELF hasLabel(String expected) {
            return check("to have label", expected, field::getLabel, v -> reads(v, expected));
        }
    }

    /** Value checks shared by the text fields ({@link com.vaadin.testing.unified.component.UnifiedTextInput}). */
    public abstract static class TextValueAssert<SELF extends TextValueAssert<SELF>> extends FieldAssert<SELF> {
        private final com.vaadin.testing.unified.component.UnifiedTextInput input;

        TextValueAssert(com.vaadin.testing.unified.component.UnifiedTextInput field) { super(field); this.input = field; }

        public SELF hasValue(String expected) {
            return checkTyped("to have value", expected, input::getValue, v -> Objects.equals(v, expected));
        }

        public SELF isEmpty() {
            return checkTyped("to be empty", null, input::getValue, v -> v == null || v.toString().isEmpty());
        }
    }

    public static final class TextFieldAssert extends TextValueAssert<TextFieldAssert> {
        TextFieldAssert(UnifiedTextField field) { super(field); }
    }

    public static final class EmailFieldAssert extends TextValueAssert<EmailFieldAssert> {
        EmailFieldAssert(com.vaadin.testing.unified.component.UnifiedEmailField field) { super(field); }
    }

    public static final class PasswordFieldAssert extends TextValueAssert<PasswordFieldAssert> {
        PasswordFieldAssert(com.vaadin.testing.unified.component.UnifiedPasswordField field) { super(field); }
    }

    public static final class NumberFieldAssert extends FieldAssert<NumberFieldAssert> {
        private final UnifiedNumberField numberField;

        NumberFieldAssert(UnifiedNumberField field) { super(field); this.numberField = field; }

        public NumberFieldAssert hasValue(double expected) {
            return check("to have value", expected, numberField::getValue,
                    v -> v != null && Double.compare((Double) v, expected) == 0);
        }

        public NumberFieldAssert isEmpty() {
            return check("to be empty", null, numberField::getValue, Objects::isNull);
        }
    }

    public static final class DatePickerAssert extends FieldAssert<DatePickerAssert> {
        private final UnifiedDatePicker datePicker;

        DatePickerAssert(UnifiedDatePicker field) { super(field); this.datePicker = field; }

        public DatePickerAssert hasValue(LocalDate expected) {
            return check("to have value", expected, datePicker::getValue, v -> Objects.equals(v, expected));
        }

        public DatePickerAssert isEmpty() {
            return check("to be empty", null, datePicker::getValue, Objects::isNull);
        }
    }

    /** A CustomField: its label and validation state; its value is checked on the fields inside it. */
    public static final class CustomFieldAssert extends FieldAssert<CustomFieldAssert> {
        CustomFieldAssert(com.vaadin.testing.unified.component.UnifiedCustomField field) { super(field); }
    }

    /** A ComboBox, Select or RadioButtonGroup. */
    public static final class SingleSelectAssert extends FieldAssert<SingleSelectAssert> {
        private final Supplier<String> selected;
        private final Supplier<List<String>> items;

        SingleSelectAssert(UnifiedField field, Supplier<String> selected, Supplier<List<String>> items) {
            super(field);
            this.selected = selected;
            this.items = items;
        }

        public SingleSelectAssert hasSelectedItem(String expected) {
            return check("to have selected item", expected, selected, v -> Objects.equals(v, expected));
        }

        public SingleSelectAssert hasNoSelectedItem() {
            return check("to have no selected item", null, selected, Objects::isNull);
        }

        /** Exactly these items, in this order. */
        public SingleSelectAssert hasItems(String... expected) {
            List<String> list = List.of(expected);
            return check("to have items", list, items, list::equals);
        }
    }

    public static final class MultiSelectAssert extends FieldAssert<MultiSelectAssert> {
        private final UnifiedMultiSelectComboBox multi;

        MultiSelectAssert(UnifiedMultiSelectComboBox field) { super(field); this.multi = field; }

        /** Exactly these items are selected, in any order. */
        @SuppressWarnings("unchecked")
        public MultiSelectAssert hasSelectedItems(String... expected) {
            // in the test's order: the User Step reads the same in every run, which Set.of doesn't promise
            java.util.Set<String> set = new java.util.LinkedHashSet<>(List.of(expected));
            return check("to have selected items", set, multi::getSelectedItems,
                    v -> v != null && ((List<String>) v).size() == set.size() && set.containsAll((List<String>) v));
        }

        public MultiSelectAssert hasNoSelectedItems() {
            return check("to have no selected items", List.of(), multi::getSelectedItems, v -> ((List<?>) v).isEmpty());
        }

        /** Exactly these items, in this order. */
        public MultiSelectAssert hasItems(String... expected) {
            List<String> list = List.of(expected);
            return check("to have items", list, multi::getItems, list::equals);
        }
    }

    public static final class TabSheetAssert extends WrapperAssert<TabSheetAssert> {
        private final UnifiedTabSheet tabSheet;

        TabSheetAssert(UnifiedTabSheet tabSheet) { super(tabSheet); this.tabSheet = tabSheet; }

        public TabSheetAssert hasSelectedTab(String expected) {
            return check("to have selected tab", expected, tabSheet::getSelectedTab, v -> Objects.equals(v, expected));
        }

        /** Exactly these tabs, in this order. */
        public TabSheetAssert hasTabs(String... expected) {
            List<String> list = List.of(expected);
            return check("to have tabs", list, tabSheet::getTabs, list::equals);
        }
    }

    public static final class CheckboxAssert extends WrapperAssert<CheckboxAssert> {
        private final UnifiedCheckbox checkbox;

        CheckboxAssert(UnifiedCheckbox checkbox) { super(checkbox); this.checkbox = checkbox; }

        public CheckboxAssert isChecked() { return check("to be checked", null, checkbox::isChecked, Boolean.TRUE::equals); }
        public CheckboxAssert isNotChecked() { return check("not to be checked", null, checkbox::isChecked, Boolean.FALSE::equals); }

        public CheckboxAssert isIndeterminate() {
            return check("to be indeterminate", null, checkbox::isIndeterminate, Boolean.TRUE::equals);
        }

        public CheckboxAssert hasLabel(String expected) {
            return check("to have label", expected, checkbox::getLabel, v -> reads(v, expected));
        }
    }

    public static final class ButtonAssert extends WrapperAssert<ButtonAssert> {
        private final UnifiedButton button;

        ButtonAssert(UnifiedButton button) { super(button); this.button = button; }

        @Override
        Supplier<?> shownText() {
            return button::getText;
        }
    }

    public static final class LinkAssert extends WrapperAssert<LinkAssert> {
        private final com.vaadin.testing.unified.component.UnifiedLink link;

        LinkAssert(com.vaadin.testing.unified.component.UnifiedLink link) { super(link); this.link = link; }

        /** The {@code href} as the application set it ({@code UnifiedLink.getHref()}), exactly. */
        public LinkAssert hasHref(String expected) {
            return check("to have href", expected, link::getHref, v -> Objects.equals(v, expected));
        }
    }

    /** The checks of every {@link UnifiedOverlayDialog}: open or closed, and its header. */
    public abstract static class OverlayDialogAssert<SELF extends OverlayDialogAssert<SELF>> extends WrapperAssert<SELF> {
        private final UnifiedOverlayDialog<?> dialog;

        OverlayDialogAssert(UnifiedOverlayDialog<?> dialog) { super(dialog); this.dialog = dialog; }

        public SELF isOpen() {
            return check("to be open", null, dialog::isOpen, Boolean.TRUE::equals);
        }

        /**
         * No dialog the lookup matches is open: each is closed, or none is on the page any more (Flow removes closed
         * dialogs). Waits while one is open, and fails naming the open ones by their header. With several matches,
         * a filter such as {@code withHeaderTitle(..)} checks one dialog.
         */
        public SELF isClosed() {
            return check("to be closed", null, () -> openMatches(element, "dialog", UnifiedAssertions::headerTitleOf),
                    v -> ((OpenMatches) v).none());
        }

        public SELF hasHeaderTitle(String expected) {
            return check("to have header title", expected, dialog::getHeaderTitle, v -> reads(v, expected));
        }
    }

    public static final class DialogAssert extends OverlayDialogAssert<DialogAssert> {
        DialogAssert(UnifiedDialog dialog) { super(dialog); }
    }

    /**
     * {@code hasText(..)}, {@code hasTextContaining(..)} and {@code hasTextMatching(..)} check the message
     * ({@link UnifiedConfirmDialog#getText()}).
     */
    public static final class ConfirmDialogAssert extends OverlayDialogAssert<ConfirmDialogAssert> {
        private final UnifiedConfirmDialog dialog;

        ConfirmDialogAssert(UnifiedConfirmDialog dialog) { super(dialog); this.dialog = dialog; }

        @Override
        Supplier<?> shownText() {
            return dialog::getText;
        }
    }

    /** A login overlay or form: open or closed, its error state and its title. */
    public static final class LoginAssert extends WrapperAssert<LoginAssert> {
        private final UnifiedLogin login;

        LoginAssert(UnifiedLogin login) { super(login); this.login = login; }

        /** A {@code LoginOverlay} is open; a {@code LoginForm} is on the page. */
        public LoginAssert isOpen() {
            return check("to be open", null, login::isOpen, Boolean.TRUE::equals);
        }

        /**
         * No login overlay the lookup matches is open: each is closed, or none is on the page any more. Waits while
         * one is open, and fails naming the open ones by their title.
         */
        public LoginAssert isClosed() {
            return check("to be closed", null, () -> openMatches(element, "login overlay", e -> e.getProperty("title")),
                    v -> ((OpenMatches) v).none());
        }

        /** Shows its error message: the application called {@code setError(true)}, e.g. for a wrong password. */
        public LoginAssert hasError() {
            return check("to have an error", null, login::isError, Boolean.TRUE::equals);
        }

        public LoginAssert hasNoError() {
            return check("not to have an error", null, login::isError, Boolean.FALSE::equals);
        }

        public LoginAssert hasTitle(String expected) {
            return check("to have title", expected, login::getTitle, v -> reads(v, expected));
        }
    }

    public static final class GridAssert extends WrapperAssert<GridAssert> {
        private final UnifiedGrid grid;

        GridAssert(UnifiedGrid grid) { super(grid); this.grid = grid; }

        public GridAssert hasRowCount(int expected) {
            return check("to have row count", expected, grid::getRowCount, v -> Objects.equals(v, expected));
        }

        public GridAssert isEmpty() {
            return check("to be empty", null, grid::getRowCount, v -> Objects.equals(v, 0));
        }

        /** A column with this header text, among others: for a column the application adds while the test runs. */
        public GridAssert hasColumn(String header) {
            return check("to have column", header, grid::getColumnHeaders, v -> ((List<?>) v).contains(Texts.asRead(header)));
        }

        /** No column with this header text, e.g. after the application removed it. */
        public GridAssert doesNotHaveColumn(String header) {
            return check("not to have column", header, grid::getColumnHeaders, v -> !((List<?>) v).contains(Texts.asRead(header)));
        }

        /** Exactly these column headers, in display order ({@link UnifiedGrid#getColumnHeaders()}). */
        public GridAssert hasColumnHeaders(String... expected) {
            List<String> list = List.of(expected);
            return check("to have column headers", list, grid::getColumnHeaders, asRead(list)::equals);
        }
    }

    public static final class GridRowAssert {
        private final UnifiedGrid.UnifiedGridRow row;
        private final TestRun run;

        GridRowAssert(UnifiedGrid.UnifiedGridRow row) { this.row = row; this.run = GridSupport.runOf(row.grid()); }

        private GridRowAssert check(String expectation, Supplier<?> actual, Predicate<Object> ok) {
            UnifiedAssertions.checkTarget(run, () -> GridSupport.targetOf(row), GridSupport.codeOf(row), expectation, null,
                    actual, ok);
            return this;
        }

        /** At least one row matches. */
        public GridRowAssert exists() {
            UnifiedAssertions.checkTarget(run, () -> GridSupport.targetOf(row), GridSupport.codeOf(row),
                    "to exist", null,
                    () -> matches(GridSupport.countNow(row)), v -> count(v) > 0);
            return this;
        }

        /** No row matches, e.g. after it was deleted. */
        public GridRowAssert doesNotExist() {
            UnifiedAssertions.checkTarget(run, () -> GridSupport.targetOf(row), GridSupport.codeOf(row),
                    "not to exist", null,
                    () -> matches(GridSupport.countNow(row)), v -> count(v) == 0);
            return this;
        }

        /** Exactly this many rows match. */
        public GridRowAssert hasCount(int expected) {
            UnifiedAssertions.checkTarget(run, () -> GridSupport.targetOf(row), GridSupport.codeOf(row),
                    "to have count", expected,
                    () -> GridSupport.countNow(row), v -> Objects.equals(v, expected));
            return this;
        }

        public GridRowAssert isSelected() { return check("to be selected", row::isSelected, Boolean.TRUE::equals); }
        public GridRowAssert isNotSelected() { return check("not to be selected", row::isSelected, Boolean.FALSE::equals); }
        public GridRowAssert hasDetailsOpen() { return check("to have details open", row::isDetailsOpen, Boolean.TRUE::equals); }
        public GridRowAssert hasDetailsClosed() { return check("to have details closed", row::isDetailsOpen, Boolean.FALSE::equals); }

        public GridRowAssert hasCellText(String columnHeader, String expected) {
            UnifiedAssertions.check(run,
                    () -> Phrase.of("see", GridSupport.targetOf(row), List.of(expected)).withValueLabel("with " + columnHeader),
                    () -> "cell “" + columnHeader + "” of " + GridSupport.targetOf(row).renderWithScope(), "to have text", expected,
                    () -> row.getCellText(columnHeader), v -> Objects.equals(v, Texts.asRead(expected)));
            return this;
        }
    }

    public static final class GridColumnAssert {
        private final UnifiedGrid.UnifiedGridColumn column;
        private final TestRun run;

        GridColumnAssert(UnifiedGrid.UnifiedGridColumn column) {
            this.column = column;
            this.run = GridSupport.runOf(column.grid());
        }

        public GridColumnAssert isSortedAscending() {
            UnifiedAssertions.checkTarget(run, () -> GridSupport.targetOf(column), GridSupport.codeOf(column),
                    "to be sorted",
                    "ASCENDING", column::getSortDirection,
                    v -> v == com.vaadin.flow.data.provider.SortDirection.ASCENDING);
            return this;
        }

        public GridColumnAssert isSortedDescending() {
            UnifiedAssertions.checkTarget(run, () -> GridSupport.targetOf(column), GridSupport.codeOf(column),
                    "to be sorted",
                    "DESCENDING", column::getSortDirection,
                    v -> v == com.vaadin.flow.data.provider.SortDirection.DESCENDING);
            return this;
        }

        public GridColumnAssert hasCellTexts(String... expected) {
            List<String> list = List.of(expected);
            UnifiedAssertions.checkTarget(run, () -> GridSupport.targetOf(column), GridSupport.codeOf(column),
                    "to have cell texts",
                    list, column::getCellTexts, asRead(list)::equals);
            return this;
        }
    }

    public static final class NotificationAssert extends WrapperAssert<NotificationAssert> {
        private final UnifiedNotification notification;

        NotificationAssert(UnifiedNotification notification) { super(notification); this.notification = notification; }

        public NotificationAssert isOpen() {
            return check("to be open", null, notification::isOpen, Boolean.TRUE::equals);
        }

        /**
         * No notification the lookup matches is open: its duration elapsed, or it was closed. Waits while one is
         * open, and fails naming the open ones by their text. Lookups find open notifications only, so this passes
         * when {@code doesNotExist()} would, but says what the test means.
         */
        public NotificationAssert isClosed() {
            return check("to be closed", null,
                    () -> openMatches(element, "notification", com.vaadin.testing.unified.UnifiedElement::getText),
                    v -> ((OpenMatches) v).none());
        }

        @Override
        Supplier<?> shownText() {
            return notification::getText;
        }
    }

    public static final class TextAreaAssert extends TextValueAssert<TextAreaAssert> {
        TextAreaAssert(com.vaadin.testing.unified.component.UnifiedTextArea field) { super(field); }
    }

    public static final class IntegerFieldAssert extends FieldAssert<IntegerFieldAssert> {
        private final com.vaadin.testing.unified.component.UnifiedIntegerField integerField;

        IntegerFieldAssert(com.vaadin.testing.unified.component.UnifiedIntegerField field) { super(field); this.integerField = field; }

        public IntegerFieldAssert hasValue(int expected) {
            return check("to have value", expected, integerField::getValue, v -> Objects.equals(v, expected));
        }

        public IntegerFieldAssert isEmpty() {
            return check("to be empty", null, integerField::getValue, Objects::isNull);
        }
    }

    public static final class BigDecimalFieldAssert extends FieldAssert<BigDecimalFieldAssert> {
        private final com.vaadin.testing.unified.component.UnifiedBigDecimalField decimalField;

        BigDecimalFieldAssert(com.vaadin.testing.unified.component.UnifiedBigDecimalField field) { super(field); this.decimalField = field; }

        /** Numerically equal: {@code 54.2} and {@code 54.20} match. */
        public BigDecimalFieldAssert hasValue(java.math.BigDecimal expected) {
            return check("to have value", expected, decimalField::getValue,
                    v -> v != null && ((java.math.BigDecimal) v).compareTo(expected) == 0);
        }

        public BigDecimalFieldAssert isEmpty() {
            return check("to be empty", null, decimalField::getValue, Objects::isNull);
        }
    }

    public static final class DateTimePickerAssert extends FieldAssert<DateTimePickerAssert> {
        private final com.vaadin.testing.unified.component.UnifiedDateTimePicker picker;

        DateTimePickerAssert(com.vaadin.testing.unified.component.UnifiedDateTimePicker field) { super(field); this.picker = field; }

        public DateTimePickerAssert hasValue(java.time.LocalDateTime expected) {
            return check("to have value", expected, picker::getValue, v -> Objects.equals(v, expected));
        }

        public DateTimePickerAssert isEmpty() {
            return check("to be empty", null, picker::getValue, Objects::isNull);
        }
    }

    public static final class TabsAssert extends WrapperAssert<TabsAssert> {
        private final com.vaadin.testing.unified.component.UnifiedTabs tabs;

        TabsAssert(com.vaadin.testing.unified.component.UnifiedTabs tabs) { super(tabs); this.tabs = tabs; }

        public TabsAssert hasSelectedTab(String expected) {
            return check("to have selected tab", expected, tabs::getSelectedTab, v -> Objects.equals(v, expected));
        }

        /** Exactly these tabs, in this order. */
        public TabsAssert hasTabs(String... expected) {
            List<String> list = List.of(expected);
            return check("to have tabs", list, tabs::getTabs, list::equals);
        }
    }

    public static final class DetailsAssert extends WrapperAssert<DetailsAssert> {
        private final com.vaadin.testing.unified.component.UnifiedDetails details;

        DetailsAssert(com.vaadin.testing.unified.component.UnifiedDetails details) { super(details); this.details = details; }

        public DetailsAssert isOpen() { return check("to be open", null, details::isOpen, Boolean.TRUE::equals); }
        public DetailsAssert isClosed() { return check("to be closed", null, details::isOpen, Boolean.FALSE::equals); }

        public DetailsAssert hasSummaryText(String expected) {
            return check("to have summary text", expected, details::getSummaryText, v -> reads(v, expected));
        }
    }

    public static final class AccordionPanelAssert extends WrapperAssert<AccordionPanelAssert> {
        private final com.vaadin.testing.unified.component.UnifiedAccordionPanel panel;

        AccordionPanelAssert(com.vaadin.testing.unified.component.UnifiedAccordionPanel panel) { super(panel); this.panel = panel; }

        public AccordionPanelAssert isOpen() { return check("to be open", null, panel::isOpen, Boolean.TRUE::equals); }
        public AccordionPanelAssert isClosed() { return check("to be closed", null, panel::isOpen, Boolean.FALSE::equals); }

        public AccordionPanelAssert hasSummaryText(String expected) {
            return check("to have summary text", expected, panel::getSummaryText, v -> reads(v, expected));
        }
    }

    /** Retrying checks of an app layout's drawer (ADR 0011). */
    public static final class AppLayoutAssert extends WrapperAssert<AppLayoutAssert> {
        private final com.vaadin.testing.unified.component.UnifiedAppLayout layout;

        AppLayoutAssert(com.vaadin.testing.unified.component.UnifiedAppLayout layout) { super(layout); this.layout = layout; }

        /** The drawer is shown ({@code UnifiedAppLayout.isDrawerOpened()}). */
        public AppLayoutAssert isDrawerOpened() { return check("to have the drawer opened", null, layout::isDrawerOpened, Boolean.TRUE::equals); }
        public AppLayoutAssert isDrawerClosed() { return check("to have the drawer closed", null, layout::isDrawerOpened, Boolean.FALSE::equals); }

        /** The drawer is an overlay over the content, as on a narrow Viewport. Needs {@code @RequiresBrowser}. */
        public AppLayoutAssert isOverlay() {
            run.requireBrowser("isOverlay");
            return check("to have an overlay drawer", null, layout::isOverlay, Boolean.TRUE::equals);
        }

        /** The drawer sits beside the content. Needs {@code @RequiresBrowser}. */
        public AppLayoutAssert isNotOverlay() {
            run.requireBrowser("isNotOverlay");
            return check("not to have an overlay drawer", null, layout::isOverlay, Boolean.FALSE::equals);
        }
    }

    /** Retrying checks of a side nav's top-level items. */
    public static final class SideNavAssert extends WrapperAssert<SideNavAssert> {
        private final com.vaadin.testing.unified.component.UnifiedSideNav sideNav;

        SideNavAssert(com.vaadin.testing.unified.component.UnifiedSideNav sideNav) { super(sideNav); this.sideNav = sideNav; }

        /** Exactly these top-level items, by their labels, in this order. */
        public SideNavAssert hasItems(String... expected) {
            List<String> list = List.of(expected);
            return check("to have items", list, sideNav::getItems, list::equals);
        }
    }

    /** Retrying checks of a side nav item: the page the user is on, its path, its child items. */
    public static final class SideNavItemAssert extends WrapperAssert<SideNavItemAssert> {
        private final com.vaadin.testing.unified.component.UnifiedSideNavItem item;

        SideNavItemAssert(com.vaadin.testing.unified.component.UnifiedSideNavItem item) { super(item); this.item = item; }

        /** It is the page the user is on ({@code UnifiedSideNavItem.isCurrent()}). */
        public SideNavItemAssert isCurrent() { return check("to be current", null, item::isCurrent, Boolean.TRUE::equals); }
        public SideNavItemAssert isNotCurrent() { return check("not to be current", null, item::isCurrent, Boolean.FALSE::equals); }

        /** Its child items are shown. */
        public SideNavItemAssert isExpanded() { return check("to be expanded", null, item::isExpanded, Boolean.TRUE::equals); }
        public SideNavItemAssert isCollapsed() { return check("to be collapsed", null, item::isExpanded, Boolean.FALSE::equals); }

        /** The path as the application set it ({@code UnifiedSideNavItem.getPath()}), exactly. */
        public SideNavItemAssert hasPath(String expected) {
            return check("to have path", expected, item::getPath, v -> Objects.equals(v, expected));
        }

        /** Exactly these child items, by their labels, in this order. */
        public SideNavItemAssert hasItems(String... expected) {
            List<String> list = List.of(expected);
            return check("to have items", list, item::getItems, list::equals);
        }
    }

    /** Retrying checks of a menu bar's items, named by their Item Names from the top level down. */
    public static final class MenuBarAssert extends WrapperAssert<MenuBarAssert> {
        private final com.vaadin.testing.unified.component.UnifiedMenuBar menuBar;

        MenuBarAssert(com.vaadin.testing.unified.component.UnifiedMenuBar menuBar) { super(menuBar); this.menuBar = menuBar; }

        /**
         * Exactly these top-level items, in this order, are in the overflow menu ("More options") for lack of room
         * (ADR 0011). Needs {@code @RequiresBrowser}.
         */
        public MenuBarAssert hasOverflowItems(String... expected) {
            run.requireBrowser("hasOverflowItems");
            List<String> list = List.of(expected);
            return check("to have overflow items", list, menuBar::getOverflowItems, list::equals);
        }

        /** Every top-level item fits: the overflow menu is not shown. Needs {@code @RequiresBrowser}. */
        public MenuBarAssert hasNoOverflowItems() {
            run.requireBrowser("hasNoOverflowItems");
            return check("to have no overflow items", null, menuBar::getOverflowItems, v -> ((List<?>) v).isEmpty());
        }

        /** Exactly these top-level items, in this order. */
        public MenuBarAssert hasItems(String... expected) {
            List<String> list = List.of(expected);
            return check("to have items", list, menuBar::getItems, list::equals);
        }

        /**
         * Exactly these items, in this order, in the sub-menu at this path:
         * {@code hasItems(List.of("File", "Export"), "PDF", "CSV")}. Opens the menus along the path in a browser.
         */
        public MenuBarAssert hasItems(List<String> path, String... expected) {
            List<String> list = List.of(expected);
            return check("to have items under " + shown(String.join(" › ", path)), list, () -> itemsUnder(path),
                    list::equals);
        }

        /** The menu offers the item at this path: {@code hasItem("File", "Export", "CSV")}. Opens its menus in a browser. */
        public MenuBarAssert hasItem(String topLevel, String... nested) {
            List<String> path = path(topLevel, nested);
            String item = path.get(path.size() - 1);
            return check("to have item", String.join(" › ", path), () -> itemsUnder(path.subList(0, path.size() - 1)),
                    v -> ((List<?>) v).contains(item));
        }

        /** The user can click the item at this path. Opens the menus along it in a browser. */
        public MenuBarAssert hasItemEnabled(String topLevel, String... nested) {
            return check("to have enabled item", String.join(" › ", path(topLevel, nested)),
                    () -> menuBar.isItemEnabled(topLevel, nested), Boolean.TRUE::equals);
        }

        /** The item at this path is shown but can't be clicked. Opens the menus along it in a browser. */
        public MenuBarAssert hasItemDisabled(String topLevel, String... nested) {
            return check("to have disabled item", String.join(" › ", path(topLevel, nested)),
                    () -> menuBar.isItemEnabled(topLevel, nested), Boolean.FALSE::equals);
        }

        private static List<String> path(String topLevel, String... nested) {
            List<String> path = new java.util.ArrayList<>();
            path.add(topLevel);
            path.addAll(List.of(nested));
            return List.copyOf(path);
        }

        private List<String> itemsUnder(List<String> path) {
            return path.isEmpty() ? menuBar.getItems()
                    : menuBar.getItems(path.get(0), path.subList(1, path.size()).toArray(String[]::new));
        }
    }

    /** Retrying checks of a chat's messages: a reply the application adds later is waited for. */
    public static final class MessageListAssert extends WrapperAssert<MessageListAssert> {
        private final com.vaadin.testing.unified.component.UnifiedMessageList list;

        MessageListAssert(com.vaadin.testing.unified.component.UnifiedMessageList list) { super(list); this.list = list; }

        public MessageListAssert hasMessageCount(int expected) {
            return check("to have message count", expected, list::getMessageCount, v -> Objects.equals(v, expected));
        }

        public MessageListAssert isEmpty() {
            return check("to have no messages", null, list::getMessageCount, v -> Objects.equals(v, 0));
        }

        /** Exactly these message texts, in this order. */
        public MessageListAssert hasMessageTexts(String... expected) {
            List<String> texts = List.of(expected);
            return check("to have messages", texts, list::getMessageTexts, texts::equals);
        }

        /** Some message's text contains this part. */
        public MessageListAssert hasMessageContaining(String part) {
            return check("to have a message containing", part, list::getMessageTexts,
                    v -> ((List<?>) v).stream().anyMatch(text -> text != null && text.toString().contains(part)));
        }
    }

    /**
     * Retrying checks of one message of a chat, or of the messages a lookup matches: a reply the application adds
     * later is waited for.
     */
    public static final class MessageAssert {
        private final com.vaadin.testing.unified.component.UnifiedMessageList.UnifiedMessage message;
        private final TestRun run;

        MessageAssert(com.vaadin.testing.unified.component.UnifiedMessageList.UnifiedMessage message) {
            this.message = message;
            this.run = MessageSupport.runOf(message.list());
        }

        private MessageAssert check(String expectation, Object expected, Supplier<?> actual, Predicate<Object> ok) {
            UnifiedAssertions.checkTarget(run, () -> MessageSupport.targetOf(message), message.toString(), expectation,
                    expected, actual, ok);
            return this;
        }

        /** One or more messages match. */
        public MessageAssert exists() {
            return check("to exist", null, () -> matches(MessageSupport.countNow(message)), v -> count(v) > 0);
        }

        /** No message matches, e.g. a prompt the application must not echo. */
        public MessageAssert doesNotExist() {
            return check("not to exist", null, () -> matches(MessageSupport.countNow(message)), v -> count(v) == 0);
        }

        /** Exactly this many messages match. */
        public MessageAssert hasCount(int expected) {
            return check("to have count", expected, () -> MessageSupport.countNow(message),
                    v -> Objects.equals(v, expected));
        }

        /** The one matching message's text, exactly. */
        public MessageAssert hasText(String expected) {
            return check("to have text", expected,
                    () -> MessageSupport.readNow(message, UnifiedMessageList.Message::text),
                    v -> Objects.equals(v, expected));
        }

        /** The one matching message's text contains this part. */
        public MessageAssert hasTextContaining(String part) {
            return check("to have text containing", part,
                    () -> MessageSupport.readNow(message, UnifiedMessageList.Message::text),
                    v -> v instanceof String text && text.contains(part));
        }

        /**
         * The one matching message's text matches this regular expression as a whole, as
         * {@link WrapperAssert#hasTextMatching(String)} does.
         *
         * @throws java.util.regex.PatternSyntaxException at once, if {@code regex} is not a regular expression
         */
        public MessageAssert hasTextMatching(String regex) {
            return hasTextMatching(java.util.regex.Pattern.compile(regex));
        }

        /** {@link #hasTextMatching(String)} with a compiled pattern. The User Step shows the pattern's text. */
        public MessageAssert hasTextMatching(java.util.regex.Pattern pattern) {
            return check("to have text matching", pattern.pattern(),
                    () -> MessageSupport.readNow(message, UnifiedMessageList.Message::text),
                    v -> v instanceof String text && pattern.matcher(text).matches());
        }

        /** The one matching message is from this user name, exactly. */
        public MessageAssert hasUserName(String expected) {
            return check("to have user name", expected,
                    () -> MessageSupport.readNow(message, UnifiedMessageList.Message::userName),
                    v -> Objects.equals(v, expected));
        }
    }
}
