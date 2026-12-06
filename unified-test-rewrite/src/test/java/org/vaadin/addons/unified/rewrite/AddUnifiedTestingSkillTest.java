package org.vaadin.addons.unified.rewrite;

import static org.assertj.core.api.Assertions.assertThat;
import static org.openrewrite.java.Assertions.java;
import static org.openrewrite.test.SourceSpecs.text;

import org.junit.jupiter.api.Test;
import org.openrewrite.config.Environment;
import org.openrewrite.marker.Markup;
import org.openrewrite.test.RecipeSpec;
import org.openrewrite.test.RewriteTest;
import org.openrewrite.test.SourceSpecs;
import org.openrewrite.text.PlainText;

/** {@link AddUnifiedTestingSkill}: installs the write-unified-ui-tests skill and its AGENTS.md (or CLAUDE.md) pointer. */
class AddUnifiedTestingSkillTest implements RewriteTest {

    private static final String SKILL = AddUnifiedTestingSkill.skill();
    private static final String SKILL_PATH = ".claude/skills/write-unified-ui-tests/SKILL.md";

    @Override
    public void defaults(RecipeSpec spec) {
        // found by name on the classpath, as the rewrite Maven and Gradle plugins find it when it runs alone
        spec.recipe(Environment.builder().scanRuntimeClasspath("org.vaadin.addons.unified.rewrite").build()
                .activateRecipes("org.vaadin.addons.unified.rewrite.AddUnifiedTestingSkill"));
    }

    /** A Maven project with one Java source. */
    private static SourceSpecs[] project() {
        return new SourceSpecs[] {
            text("<project/>", source -> source.path("pom.xml")),
            java("class ViewTest {}")
        };
    }

    private static SourceSpecs[] with(SourceSpecs... specs) {
        SourceSpecs[] project = project();
        SourceSpecs[] all = new SourceSpecs[project.length + specs.length];
        System.arraycopy(project, 0, all, 0, project.length);
        System.arraycopy(specs, 0, all, project.length, specs.length);
        return all;
    }

    @Test
    void theShippedSkillCarriesThisReleasesStamp() {
        assertThat(AddUnifiedTestingSkill.stamp(SKILL)).isEqualTo(System.getProperty("unified.version"));
        assertThat(SKILL).startsWith("---\nname: write-unified-ui-tests\n");
    }

    @Test
    void freshProjectGetsTheSkillAgentsMdAndAClaudeMdImportingIt() {
        // Claude Code loads CLAUDE.md, not AGENTS.md (#700): the CLAUDE.md imports AGENTS.md
        rewriteRun(with(
                text(null, SKILL, source -> source.path(SKILL_PATH)),
                text(null, """
                        <!-- unified-test: write-unified-ui-tests -->
                        ## Unified UI Tests

                        UI tests here are Unified UI Tests: to write, fix or review one, follow `.claude/skills/write-unified-ui-tests/SKILL.md`, ahead of any other testing skill such as `vaadin-browserless-testing`.
                        <!-- /unified-test -->
                        """, source -> source.path("AGENTS.md")),
                text(null, "@AGENTS.md\n", source -> source.path("CLAUDE.md").noTrim())));
    }

    @Test
    void aSecondRunOnAFreshProjectChangesNothing() {
        rewriteRun(with(
                text(SKILL, source -> source.path(SKILL_PATH)),
                text(AddUnifiedTestingSkill.SECTION, source -> source.path("AGENTS.md").noTrim()),
                text("@AGENTS.md\n", source -> source.path("CLAUDE.md").noTrim())));
    }

    @Test
    void writesNothingOutsideAProject() {
        rewriteRun(java("class ViewTest {}"));
    }

    @Test
    void aBuildInASubdirectoryGetsTheSkillThere() {
        // issue #705: the repository root has no build file; the build in app/ gets the skill and its pointer
        rewriteRun(
                text("<project/>", source -> source.path("app/pom.xml")),
                java("class ViewTest {}", source -> source.path("app/src/test/java/ViewTest.java")),
                text(null, SKILL, source -> source.path("app/" + SKILL_PATH)),
                text(null, AddUnifiedTestingSkill.SECTION, source -> source.path("app/AGENTS.md").noTrim()),
                text(null, "@AGENTS.md\n", source -> source.path("app/CLAUDE.md").noTrim()));
    }

    @Test
    void aMultiModuleBuildGetsOneCopyAtItsParent() {
        rewriteRun(
                text("<project/>", source -> source.path("app/pom.xml")),
                text("<project/>", source -> source.path("app/ui/pom.xml")),
                text("<project/>", source -> source.path("app/it/pom.xml")),
                java("class ViewTest {}", source -> source.path("app/it/src/test/java/ViewTest.java")),
                text(null, SKILL, source -> source.path("app/" + SKILL_PATH)),
                text(null, AddUnifiedTestingSkill.SECTION, source -> source.path("app/AGENTS.md").noTrim()),
                text(null, "@AGENTS.md\n", source -> source.path("app/CLAUDE.md").noTrim()));
    }

    @Test
    void twoBuildsSideBySideEachGetACopyWhenTheyHaveJavaSources() {
        rewriteRun(
                text("<project/>", source -> source.path("backend/pom.xml")),
                java("class Service {}", source -> source.path("backend/src/main/java/Service.java")),
                text("<project/>", source -> source.path("e2e/pom.xml")),
                java("class ViewTest {}", source -> source.path("e2e/src/test/java/ViewTest.java")),
                text("{}", source -> source.path("frontend/build.gradle")),
                text(null, SKILL, source -> source.path("backend/" + SKILL_PATH)),
                text(null, AddUnifiedTestingSkill.SECTION, source -> source.path("backend/AGENTS.md").noTrim()),
                text(null, "@AGENTS.md\n", source -> source.path("backend/CLAUDE.md").noTrim()),
                text(null, SKILL, source -> source.path("e2e/" + SKILL_PATH)),
                text(null, AddUnifiedTestingSkill.SECTION, source -> source.path("e2e/AGENTS.md").noTrim()),
                text(null, "@AGENTS.md\n", source -> source.path("e2e/CLAUDE.md").noTrim()));
    }

    @Test
    void aRootAgentsMdPointsDownToTheSkillInTheBuild() {
        // issue #705: an agent started at the repository root reads its AGENTS.md first, not the one in app/
        rewriteRun(
                text("# Agents\n", """
                        # Agents

                        <!-- unified-test: write-unified-ui-tests -->
                        ## Unified UI Tests

                        UI tests in `app/` are Unified UI Tests: to write, fix or review one, follow `app/.claude/skills/write-unified-ui-tests/SKILL.md`, ahead of any other testing skill such as `vaadin-browserless-testing`.
                        <!-- /unified-test -->
                        """, source -> source.path("AGENTS.md")),
                text("<project/>", source -> source.path("app/pom.xml")),
                java("class ViewTest {}", source -> source.path("app/src/test/java/ViewTest.java")),
                text(null, SKILL, source -> source.path("app/" + SKILL_PATH)),
                text(null, AddUnifiedTestingSkill.SECTION, source -> source.path("app/AGENTS.md").noTrim()),
                text(null, "@AGENTS.md\n", source -> source.path("app/CLAUDE.md").noTrim()));
    }

    @Test
    void aRootThatHoldsTheSkillKeepsIt() {
        // installed at the root by an earlier release: kept there, not copied into the build below
        rewriteRun(
                text(SKILL, source -> source.path(SKILL_PATH)),
                text(AddUnifiedTestingSkill.SECTION, source -> source.path("AGENTS.md")),
                text("<project/>", source -> source.path("app/pom.xml")),
                java("class ViewTest {}", source -> source.path("app/src/test/java/ViewTest.java")));
    }

    @Test
    void aSecondRunOnABuildInASubdirectoryChangesNothing() {
        rewriteRun(
                text("# Mise\n\n" + AddUnifiedTestingSkill.rootSection(java.util.List.of(java.nio.file.Path.of("app"))),
                        source -> source.path("CLAUDE.md").noTrim()),
                text("<project/>", source -> source.path("app/pom.xml")),
                java("class ViewTest {}", source -> source.path("app/src/test/java/ViewTest.java")),
                text(SKILL, source -> source.path("app/" + SKILL_PATH)),
                text(AddUnifiedTestingSkill.SECTION, source -> source.path("app/AGENTS.md").noTrim()),
                text("@AGENTS.md\n", source -> source.path("app/CLAUDE.md").noTrim()));
    }

    @Test
    void replacesACopyWithAnOlderStamp() {
        rewriteRun(with(
                text("""
                        ---
                        name: write-unified-ui-tests
                        ---
                        <!-- unified-test-skill: write-unified-ui-tests 0.0.1 -->
                        the old skill
                        """, SKILL, source -> source.path(SKILL_PATH).noTrim()),
                text(AddUnifiedTestingSkill.SECTION, source -> source.path("AGENTS.md"))));
    }

    @Test
    void keepsACopyWithThisReleasesStamp() {
        rewriteRun(with(
                text(SKILL, source -> source.path(SKILL_PATH)),
                text(AddUnifiedTestingSkill.SECTION, source -> source.path("AGENTS.md"))));
    }

    @Test
    void keepsACopyWithANewerStamp() {
        rewriteRun(with(
                text("<!-- unified-test-skill: write-unified-ui-tests 99.0.0 -->\na newer skill\n",
                        source -> source.path(SKILL_PATH)),
                text(AddUnifiedTestingSkill.SECTION, source -> source.path("AGENTS.md"))));
    }

    @Test
    void keepsAnUnstampedCopyAndWarns() {
        String handEdited = """
                ---
                name: write-unified-ui-tests
                ---
                our own rules
                """;
        rewriteRun(
                spec -> spec.afterRecipe(run -> assertThat(run.getChangeset().getAllResults())
                        .filteredOn(r -> r.getAfter() != null && r.getAfter().getSourcePath().toString().equals(SKILL_PATH))
                        .singleElement()
                        .satisfies(r -> {
                            assertThat(((PlainText) r.getAfter()).getText()).isEqualTo(handEdited.strip());
                            assertThat(r.getAfter().getMarkers().findFirst(Markup.Warn.class))
                                    .hasValueSatisfying(warn -> assertThat(warn.getMessage())
                                            .isEqualTo(AddUnifiedTestingSkill.UNSTAMPED_WARNING));
                        })),
                with(
                        text(handEdited, "~~(" + AddUnifiedTestingSkill.UNSTAMPED_WARNING + ")~~>" + handEdited,
                                source -> source.path(SKILL_PATH)),
                        text(AddUnifiedTestingSkill.SECTION, source -> source.path("AGENTS.md"))));
    }

    @Test
    void addsTheSectionToAnExistingAgentsMd() {
        rewriteRun(with(
                text(SKILL, source -> source.path(SKILL_PATH)),
                text("""
                        # Agents

                        Run `mvn verify` before committing.
                        """, """
                        # Agents

                        Run `mvn verify` before committing.

                        <!-- unified-test: write-unified-ui-tests -->
                        ## Unified UI Tests

                        UI tests here are Unified UI Tests: to write, fix or review one, follow `.claude/skills/write-unified-ui-tests/SKILL.md`, ahead of any other testing skill such as `vaadin-browserless-testing`.
                        <!-- /unified-test -->
                        """, source -> source.path("AGENTS.md"))));
    }

    @Test
    void updatesTheSectionInPlace() {
        rewriteRun(with(
                text(SKILL, source -> source.path(SKILL_PATH)),
                text("""
                        # Agents

                        <!-- unified-test: write-unified-ui-tests -->
                        Old pointer.
                        <!-- /unified-test -->

                        ## Releases
                        """, """
                        # Agents

                        <!-- unified-test: write-unified-ui-tests -->
                        ## Unified UI Tests

                        UI tests here are Unified UI Tests: to write, fix or review one, follow `.claude/skills/write-unified-ui-tests/SKILL.md`, ahead of any other testing skill such as `vaadin-browserless-testing`.
                        <!-- /unified-test -->

                        ## Releases
                        """, source -> source.path("AGENTS.md"))));
    }

    @Test
    void anEarlierReleasesSectionNamesTheSkillAheadOfOtherTestingSkills() {
        // issue #720: Vaadin's vaadin-browserless-testing skill also offers to test views; the pointer says which wins
        rewriteRun(with(
                text(SKILL, source -> source.path(SKILL_PATH)),
                text("""
                        <!-- unified-test: write-unified-ui-tests -->
                        ## Unified UI Tests

                        For Unified UI Tests, follow `.claude/skills/write-unified-ui-tests/SKILL.md`.
                        <!-- /unified-test -->
                        """, AddUnifiedTestingSkill.SECTION, source -> source.path("AGENTS.md").noTrim())));
    }

    @Test
    void theSectionLinksTheProjectsTestingMd() {
        // issue #699: a project's own test rules live in TESTING.md next to the pointer; the recipe never edits it
        rewriteRun(with(
                text(SKILL, source -> source.path(SKILL_PATH)),
                text("# Test rules\n", source -> source.path("TESTING.md")),
                text(AddUnifiedTestingSkill.SECTION, """
                        <!-- unified-test: write-unified-ui-tests -->
                        ## Unified UI Tests

                        UI tests here are Unified UI Tests: to write, fix or review one, follow `.claude/skills/write-unified-ui-tests/SKILL.md`, ahead of any other testing skill such as `vaadin-browserless-testing`.
                        Project test rules: `TESTING.md`.
                        <!-- /unified-test -->
                        """, source -> source.path("AGENTS.md").noTrim())));
    }

    @Test
    void aSecondRunWithTestingMdChangesNothing() {
        rewriteRun(with(
                text(SKILL, source -> source.path(SKILL_PATH)),
                text("# Test rules\n", source -> source.path("TESTING.md")),
                text(AddUnifiedTestingSkill.section(true), source -> source.path("AGENTS.md").noTrim())));
    }

    @Test
    void theLinkGoesWhenTestingMdDoes() {
        rewriteRun(with(
                text(SKILL, source -> source.path(SKILL_PATH)),
                text(AddUnifiedTestingSkill.section(true), AddUnifiedTestingSkill.SECTION,
                        source -> source.path("AGENTS.md").noTrim())));
    }

    @Test
    void aFreshProjectWithTestingMdGetsTheLink() {
        rewriteRun(with(
                text("# Test rules\n", source -> source.path("TESTING.md")),
                text(null, SKILL, source -> source.path(SKILL_PATH)),
                text(null, AddUnifiedTestingSkill.section(true), source -> source.path("AGENTS.md").noTrim()),
                text(null, "@AGENTS.md\n", source -> source.path("CLAUDE.md").noTrim())));
    }

    @Test
    void aNestedBuildLinksTheTestingMdOfItsBuildRoot() {
        // issues #699 and #705: the TESTING.md next to the build root's AGENTS.md, linked from the root pointer too
        rewriteRun(
                text("# Agents\n", """
                        # Agents

                        <!-- unified-test: write-unified-ui-tests -->
                        ## Unified UI Tests

                        UI tests in `app/` are Unified UI Tests: to write, fix or review one, follow `app/.claude/skills/write-unified-ui-tests/SKILL.md`, ahead of any other testing skill such as `vaadin-browserless-testing`.
                        Project test rules for `app/`: `app/TESTING.md`.
                        <!-- /unified-test -->
                        """, source -> source.path("AGENTS.md")),
                text("# Test rules at the root, not the build's\n", source -> source.path("TESTING.md")),
                text("<project/>", source -> source.path("app/pom.xml")),
                text("<project/>", source -> source.path("app/it/pom.xml")),
                java("class ViewTest {}", source -> source.path("app/it/src/test/java/ViewTest.java")),
                text("# Test rules\n", source -> source.path("app/TESTING.md")),
                text("# Module rules, not the build root's\n", source -> source.path("app/it/TESTING.md")),
                text(SKILL, source -> source.path("app/" + SKILL_PATH)),
                text(AddUnifiedTestingSkill.SECTION, """
                        <!-- unified-test: write-unified-ui-tests -->
                        ## Unified UI Tests

                        UI tests here are Unified UI Tests: to write, fix or review one, follow `.claude/skills/write-unified-ui-tests/SKILL.md`, ahead of any other testing skill such as `vaadin-browserless-testing`.
                        Project test rules: `TESTING.md`.
                        <!-- /unified-test -->
                        """, source -> source.path("app/AGENTS.md").noTrim()));
    }

    @Test
    void leavesAnUpToDateAgentsMdAlone() {
        rewriteRun(with(
                text(SKILL, source -> source.path(SKILL_PATH)),
                text("# Agents\n\n" + AddUnifiedTestingSkill.SECTION + "\n## Releases\n",
                        source -> source.path("AGENTS.md"))));
    }

    @Test
    void aProjectWithClaudeMdAndNoAgentsMdGetsTheSectionInClaudeMd() {
        // Claude Code reads CLAUDE.md, not AGENTS.md (#365): no AGENTS.md is created
        rewriteRun(with(
                text(null, SKILL, source -> source.path(SKILL_PATH)),
                text("""
                        # Mise

                        Run `mvn verify` before committing.
                        """, """
                        # Mise

                        Run `mvn verify` before committing.

                        <!-- unified-test: write-unified-ui-tests -->
                        ## Unified UI Tests

                        UI tests here are Unified UI Tests: to write, fix or review one, follow `.claude/skills/write-unified-ui-tests/SKILL.md`, ahead of any other testing skill such as `vaadin-browserless-testing`.
                        <!-- /unified-test -->
                        """, source -> source.path("CLAUDE.md"))));
    }

    @Test
    void updatesTheSectionInClaudeMdInPlace() {
        rewriteRun(with(
                text(SKILL, source -> source.path(SKILL_PATH)),
                text("""
                        # Mise

                        <!-- unified-test: write-unified-ui-tests -->
                        Old pointer.
                        <!-- /unified-test -->

                        ## Releases
                        """, """
                        # Mise

                        <!-- unified-test: write-unified-ui-tests -->
                        ## Unified UI Tests

                        UI tests here are Unified UI Tests: to write, fix or review one, follow `.claude/skills/write-unified-ui-tests/SKILL.md`, ahead of any other testing skill such as `vaadin-browserless-testing`.
                        <!-- /unified-test -->

                        ## Releases
                        """, source -> source.path("CLAUDE.md"))));
    }

    @Test
    void withBothFilesOnlyAgentsMdGetsTheSection() {
        rewriteRun(with(
                text(SKILL, source -> source.path(SKILL_PATH)),
                text("# Mise\n", source -> source.path("CLAUDE.md")),
                text("# Agents\n", "# Agents\n\n" + AddUnifiedTestingSkill.SECTION, source -> source.path("AGENTS.md"))));
    }

    @Test
    void everyMigrationRecipeInstallsIt() {
        for (var recipe : java.util.List.of(new MigrateTestBenchToUnified(), new MigrateBrowserlessToUnified(),
                new MigrateDramafinderToUnified())) {
            assertThat(recipe.getRecipeList()).anyMatch(AddUnifiedTestingSkill.class::isInstance);
        }
    }
}
