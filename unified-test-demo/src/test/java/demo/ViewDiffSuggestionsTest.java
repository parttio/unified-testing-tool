package demo;

import static com.vaadin.testing.unified.assertion.UnifiedAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.platform.engine.discovery.DiscoverySelectors.selectClass;

import com.vaadin.testing.unified.TestingTool;
import com.vaadin.testing.unified.UnifiedPage;
import com.vaadin.testing.unified.component.UnifiedButton;
import com.vaadin.testing.unified.component.UnifiedCheckbox;
import com.vaadin.testing.unified.component.UnifiedDialog;
import com.vaadin.testing.unified.component.UnifiedGrid;
import com.vaadin.testing.unified.component.UnifiedIntegerField;
import com.vaadin.testing.unified.component.UnifiedNotification;
import com.vaadin.testing.unified.component.UnifiedTabSheet;
import com.vaadin.testing.unified.component.UnifiedTabs;
import com.vaadin.testing.unified.component.UnifiedTextField;
import com.vaadin.testing.unified.spring.UnifiedSpringBootTest;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.platform.launcher.LauncherDiscoveryRequest;
import org.junit.platform.launcher.core.LauncherDiscoveryRequestBuilder;
import org.junit.platform.launcher.core.LauncherFactory;
import org.junit.platform.launcher.listeners.SummaryGeneratingListener;
import org.junit.platform.launcher.listeners.TestExecutionSummary;

/**
 * The assertion a View Diff suggests for each View Change no assertion reads, in the files of a real run (ADR 0027,
 * #831): the same on every Testing Tool, and each one passes when pasted after the line it names.
 */
class ViewDiffSuggestionsTest {

    /** Changes the page in each way a View Diff tells, and asserts none of it; tagged so Surefire skips it. */
    @UnifiedSpringBootTest
    @Tag("launched-only")
    static class AssertsNothing {
        @Test
        @DisplayName("Changing everything on a page and asserting nothing")
        void changesEverything(UnifiedPage page) {
            page.navigate(ChangesView.class);
            page.find(UnifiedButton.class).withText("Fill in").click();
            page.find(UnifiedButton.class).withText("Next").click();
            page.find(UnifiedButton.class).withText("Receipt").click();
            page.find(UnifiedButton.class).withText("Close").click();
            page.find(UnifiedButton.class).withText("Change rows").click();
            page.find(UnifiedButton.class).withText("Select Ada").click();
            page.find(UnifiedButton.class).withText("Sort").click();
            page.find(UnifiedTextField.class).withLabel("Nickname").element().click();
            assertThat(page.find(UnifiedButton.class).withText("Next")).isEnabled();
        }
    }

    /** The same actions, each followed by the assertions suggested for it, pasted as they are. */
    @UnifiedSpringBootTest
    @Tag("launched-only")
    static class AssertsWhatWasSuggested {
        @Test
        @DisplayName("Changing everything on a page and asserting what the View Diffs suggest")
        void changesEverything(UnifiedPage page) {
            page.navigate(ChangesView.class);
            page.find(UnifiedButton.class).withText("Fill in").click();
            assertThat(page.find(UnifiedNotification.class).withText("Filled in")).isOpen();
            assertThat(page.find(UnifiedTextField.class).withLabel("Nickname")).hasValue("Ada");
            assertThat(page.find(UnifiedTextField.class).withLabel("Email")).isInvalid();
            assertThat(page.find(UnifiedCheckbox.class).withLabel("Newsletter")).isChecked();
            assertThat(page.find(UnifiedButton.class).withText("Fill in")).isDisabled();
            assertThat(page.find(UnifiedButton.class).withText("Undo")).exists();
            assertThat(page.find(UnifiedButton.class).withText("Help")).isHidden();
            assertThat(page.find(UnifiedButton.class).withText("Restart")).exists();
            assertThat(page.find(UnifiedButton.class).withText("Skip")).doesNotExist();
            page.find(UnifiedButton.class).withText("Next").click();
            assertThat(page.find(UnifiedIntegerField.class).withLabel("Clicks")).hasValue(1);
            assertThat(page.find(UnifiedTabs.class)).hasSelectedTab("Invoices");
            assertThat(page.find(UnifiedTabSheet.class)).hasSelectedTab("Invoices");
            page.find(UnifiedButton.class).withText("Receipt").click();
            page.find(UnifiedButton.class).withText("Close").click();
            assertThat(page.find(UnifiedDialog.class).withHeaderTitle("Receipt")).isClosed();
            page.find(UnifiedButton.class).withText("Change rows").click();
            assertThat(page.find(UnifiedGrid.class).row().withCellText("Name", "Ada")).hasCellText("Email", "ada@lovelace.org");
            assertThat(page.find(UnifiedGrid.class).row().withCellText("Name", "Grace")).exists();
            assertThat(page.find(UnifiedGrid.class).row().withCellText("Name", "Alan")).doesNotExist();
            page.find(UnifiedButton.class).withText("Select Ada").click();
            assertThat(page.find(UnifiedGrid.class).row().withCellText("Name", "Ada")).isSelected();
            page.find(UnifiedButton.class).withText("Sort").click();
            assertThat(page.find(UnifiedGrid.class).column("Name")).isSortedDescending();
        }
    }

    private static TestingTool tool() {
        return TestingTool.parse(System.getProperty("vaadin.testing.tool", "browserless"));
    }

    private static TestExecutionSummary run(Class<?> testClass, Path evidenceDir) {
        LauncherDiscoveryRequest request = LauncherDiscoveryRequestBuilder.request()
                .selectors(selectClass(testClass))
                .configurationParameter("vaadin.testing.tool", tool().name().toLowerCase())
                .configurationParameter("vaadin.testing.evidence-dir", evidenceDir.toString())
                .configurationParameter("vaadin.testing.user-steps.server-log", "off")
                .configurationParameter("vaadin.testing.view-diffs", "on")
                .build();
        SummaryGeneratingListener listener = new SummaryGeneratingListener();
        LauncherFactory.create().execute(request, listener);
        return listener.getSummary();
    }

    private static final Path SOURCE = Path.of("src/test/java/demo/ViewDiffSuggestionsTest.java");

    /**
     * The suggested assertions, in the order of the View Changes they are under, without where to paste them: the
     * same on every Testing Tool. Each one but the Misplaced Assertion's, the last, is pasted in
     * {@link AssertsWhatWasSuggested}. The dialog that appeared has none: the click on its Close button reads its
     * appearance.
     */
    private static final List<String> SUGGESTIONS = List.of(
            "assertThat(page.find(UnifiedNotification.class).withText(\"Filled in\")).isOpen()",
            "assertThat(page.find(UnifiedTextField.class).withLabel(\"Nickname\")).hasValue(\"Ada\")",
            "assertThat(page.find(UnifiedTextField.class).withLabel(\"Email\")).isInvalid()",
            "assertThat(page.find(UnifiedCheckbox.class).withLabel(\"Newsletter\")).isChecked()",
            "assertThat(page.find(UnifiedButton.class).withText(\"Fill in\")).isDisabled()",
            "assertThat(page.find(UnifiedButton.class).withText(\"Undo\")).exists()",
            "assertThat(page.find(UnifiedButton.class).withText(\"Help\")).isHidden()",
            "assertThat(page.find(UnifiedButton.class).withText(\"Restart\")).exists()",
            "assertThat(page.find(UnifiedButton.class).withText(\"Skip\")).doesNotExist()",
            "assertThat(page.find(UnifiedIntegerField.class).withLabel(\"Clicks\")).hasValue(1)",
            "assertThat(page.find(UnifiedTabs.class)).hasSelectedTab(\"Invoices\")",
            "assertThat(page.find(UnifiedTabSheet.class)).hasSelectedTab(\"Invoices\")",
            "assertThat(page.find(UnifiedDialog.class).withHeaderTitle(\"Receipt\")).isClosed()",
            "assertThat(page.find(UnifiedGrid.class).row().withCellText(\"Name\", \"Ada\"))"
                    + ".hasCellText(\"Email\", \"ada@lovelace.org\")",
            "assertThat(page.find(UnifiedGrid.class).row().withCellText(\"Name\", \"Grace\")).exists()",
            "assertThat(page.find(UnifiedGrid.class).row().withCellText(\"Name\", \"Alan\")).doesNotExist()",
            "assertThat(page.find(UnifiedGrid.class).row().withCellText(\"Name\", \"Ada\")).isSelected()",
            "assertThat(page.find(UnifiedGrid.class).column(\"Name\")).isSortedDescending()",
            "move it before step 9, or assert what click text field “Nickname” changed");

    private static Path evidence(Path dir, String testClass) {
        return dir.resolve("ViewDiffSuggestionsTest$" + testClass).resolve("changesEverything");
    }

    @Test
    void eachViewChangeWithNoAssertionSuggestsAnAssertionAfterTheActionsLine(@TempDir Path dir) throws Exception {
        TestExecutionSummary summary = run(AssertsNothing.class, dir);
        assertEquals(1, summary.getTestsSucceededCount(), () -> summary.getFailures().toString());
        String text = Files.readString(evidence(dir, "AssertsNothing").resolve("user-steps.txt"));

        List<String> lines = text.lines().map(String::strip).filter(l -> l.startsWith("suggest: ")).toList();
        assertEquals(SUGGESTIONS, lines.stream().map(l -> l.substring("suggest: ".length())
                .replaceFirst(" {3}after .*", "")).toList(), text);
        List<String> source = Files.readAllLines(SOURCE);
        for (String line : lines.subList(0, lines.size() - 1)) {
            Matcher after = Pattern.compile(" {3}after ViewDiffSuggestionsTest\\.java:(\\d+)$").matcher(line);
            assertTrue(after.find(), "names where to paste it: " + line);
            assertTrue(source.get(Integer.parseInt(after.group(1)) - 1).strip().endsWith(".click();"),
                    "after the action's line: " + line);
        }
        assertTrue(text.contains("   10  see button “Next” enabled   ⚠ Misplaced assertion: click text field “Nickname” "
                + "didn't change it\n        suggest: move it before step 9, or assert what click text field "
                + "“Nickname” changed\n"), text);
    }

    @Test
    void eachSuggestionPassesWhenPastedAfterTheLineItNames(@TempDir Path dir) throws Exception {
        String pasted = Files.readString(SOURCE);
        pasted = pasted.substring(pasted.indexOf("static class AssertsWhatWasSuggested"));
        for (String suggestion : SUGGESTIONS.subList(0, SUGGESTIONS.size() - 1)) {
            assertTrue(pasted.contains("\n            " + suggestion + ";\n"), "pasted as it is: " + suggestion);
        }

        TestExecutionSummary summary = run(AssertsWhatWasSuggested.class, dir);

        assertEquals(1, summary.getTestsSucceededCount(), () -> summary.getFailures().toString());
        String text = Files.readString(evidence(dir, "AssertsWhatWasSuggested").resolve("user-steps.txt"));
        assertTrue(text.lines().noneMatch(l -> l.contains("No assertion") || l.contains("suggest: ")),
                "every View Change is asserted: " + text);
    }
}
