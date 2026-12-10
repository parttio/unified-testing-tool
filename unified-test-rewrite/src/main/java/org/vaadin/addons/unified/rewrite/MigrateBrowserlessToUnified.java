package org.vaadin.addons.unified.rewrite;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import org.jspecify.annotations.Nullable;
import org.openrewrite.Option;
import org.openrewrite.Recipe;
import org.openrewrite.config.Environment;

/**
 * The composite Browserless Migration Recipe: rewrites Browserless tests in place into Unified UI Tests and swaps
 * Browserless Test for the Unified API in the build (ADR 0005).
 * Its parts, declared in {@code META-INF/rewrite/browserless.yml}, can also run on their own. Without a browser
 * adapter option the migrated suite keeps running on Browserless only, as before.
 */
public class MigrateBrowserlessToUnified extends Recipe {

    @Option(displayName = "Add Playwright",
            description = "Also add the Playwright adapter (`unified-test-playwright`) as a test dependency.",
            required = false)
    private final @Nullable Boolean addPlaywright;

    @Option(displayName = "Add Selenium",
            description = "Also add the Selenium adapter (`unified-test-selenium`) as a test dependency.",
            required = false)
    private final @Nullable Boolean addSelenium;

    @Option(displayName = "Include page objects",
            description = "Also migrate page objects: classes that look components up through the Browserless test.",
            required = false)
    private final @Nullable Boolean includePageObjects;

    @Option(displayName = "Add the agent skill",
            description = "Also write `.claude/skills/resolve-migration-markers/SKILL.md`, a Claude Code skill that works "
                    + "through the Migration Markers the migration leaves.",
            required = false)
    private final @Nullable Boolean addAgentSkill;

    public MigrateBrowserlessToUnified() {
        this(null, null, null, null);
    }

    public MigrateBrowserlessToUnified(@Nullable Boolean addPlaywright, @Nullable Boolean addSelenium) {
        this(addPlaywright, addSelenium, null, null);
    }

    public MigrateBrowserlessToUnified(@Nullable Boolean addPlaywright, @Nullable Boolean addSelenium,
            @Nullable Boolean addAgentSkill) {
        this(addPlaywright, addSelenium, null, addAgentSkill);
    }

    @JsonCreator
    public MigrateBrowserlessToUnified(@JsonProperty("addPlaywright") @Nullable Boolean addPlaywright,
            @JsonProperty("addSelenium") @Nullable Boolean addSelenium,
            @JsonProperty("includePageObjects") @Nullable Boolean includePageObjects,
            @JsonProperty("addAgentSkill") @Nullable Boolean addAgentSkill) {
        this.addPlaywright = addPlaywright;
        this.addSelenium = addSelenium;
        this.includePageObjects = includePageObjects;
        this.addAgentSkill = addAgentSkill;
    }

    public @Nullable Boolean getIncludePageObjects() {
        return includePageObjects;
    }

    public @Nullable Boolean getAddAgentSkill() {
        return addAgentSkill;
    }

    public @Nullable Boolean getAddPlaywright() {
        return addPlaywright;
    }

    public @Nullable Boolean getAddSelenium() {
        return addSelenium;
    }

    @Override
    public String getDisplayName() {
        return "Migrate Browserless tests to Unified UI Tests";
    }

    @Override
    public String getDescription() {
        return "Rewrites Browserless tests in place into Unified UI Tests and swaps Browserless Test (and TestBench "
                + "UI Unit) for the Unified API in the build.";
    }

    @Override
    public List<Recipe> getRecipeList() {
        List<String> names = new ArrayList<>(List.of("org.vaadin.addons.unified.rewrite.MigrateBrowserlessBuild"));
        if (Boolean.TRUE.equals(addPlaywright)) {
            names.add("org.vaadin.addons.unified.rewrite.AddPlaywrightAdapter");
        }
        if (Boolean.TRUE.equals(addSelenium)) {
            names.add("org.vaadin.addons.unified.rewrite.AddSeleniumAdapter");
        }
        names.add("org.vaadin.addons.unified.rewrite.MigrateUIUnitToBrowserless"); // UI Unit 9.x: first to Browserless
        names.add("org.vaadin.addons.unified.rewrite.MigrateBrowserlessTestCode");
        Environment recipes = Environment.builder()
                .load(DeclaredRecipes.load("/META-INF/rewrite/browserless.yml"))
                .load(DeclaredRecipes.load("/META-INF/rewrite/testbench.yml"))
                .build();
        List<Recipe> list = new ArrayList<>(names.stream().map(recipes::activateRecipes).map(Recipe.class::cast).toList());
        if (Boolean.TRUE.equals(includePageObjects)) {
            // after the UI Unit rename, before the test code: its tests then pass page, not this
            list.add(list.size() - 1, new BrowserlessPageObjectsToUnified());
        }
        list.add(new BrowserlessPageObjectsMarked()); // the classes the test code recipes skip
        list.add(new ServiceConnectionsPerClassMarked()); // one Spring context per class: scans every source
        list.add(new RemoveJUnit4WhenUnused()); // UI Unit's JUnit 4 tests: scans every source
        if (Boolean.TRUE.equals(addAgentSkill)) {
            list.add(new AddMigrationMarkersSkill());
        }
        list.add(new AddUnifiedTestingSkill()); // the skill for writing Unified UI Tests, on every migration
        list.add(new AddTestDiagnosisSkill()); // and for answering a Test Diagnosis request, beside it
        return list;
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof MigrateBrowserlessToUnified other && Objects.equals(addPlaywright, other.addPlaywright)
                && Objects.equals(addSelenium, other.addSelenium) && Objects.equals(includePageObjects, other.includePageObjects)
                && Objects.equals(addAgentSkill, other.addAgentSkill);
    }

    @Override
    public int hashCode() {
        return Objects.hash(addPlaywright, addSelenium, includePageObjects, addAgentSkill);
    }
}
