package org.vaadin.addons.unified.rewrite;

import static org.assertj.core.api.Assertions.assertThat;
import static org.openrewrite.java.Assertions.java;
import static org.openrewrite.test.SourceSpecs.text;

import org.junit.jupiter.api.Test;
import org.openrewrite.test.RecipeSpec;
import org.openrewrite.test.RewriteTest;

/**
 * {@link AddTestDiagnosisSkill}: writes the diagnose-unified-ui-tests skill where the writing skill goes (issue #1048),
 * and every Migration Recipe runs it.
 */
class AddTestDiagnosisSkillTest implements RewriteTest {

    private static final String SKILL = AddTestDiagnosisSkill.skill();
    private static final String SKILL_PATH = ".claude/skills/diagnose-unified-ui-tests/SKILL.md";

    @Override
    public void defaults(RecipeSpec spec) {
        spec.recipe(new AddTestDiagnosisSkill());
    }

    @Test
    void theSkillNamesItselfAndTheRequestItAnswers() {
        assertThat(SKILL).startsWith("---\nname: diagnose-unified-ui-tests\ndescription: Answer a Test Diagnosis request");
        assertThat(SKILL).contains("target/unified-review/requests/<n>.md", "target/unified-review/diagnoses/<scenario>.json",
                "\"schemaVersion\": 1", "\"filesRead\"", "\"options\"", "\"otherDecisions\"", "Change no file");
        assertThat(SKILL).doesNotContain("disable-model-invocation");
    }

    @Test
    void aBuildAtTheRootGetsTheSkillAtTheRoot() {
        rewriteRun(
                text("<project/>", source -> source.path("pom.xml")),
                java("class ViewTest {}"),
                text(null, SKILL, source -> source.path(SKILL_PATH)));
    }

    @Test
    void aBuildInASubdirectoryGetsTheSkillThere() {
        rewriteRun(
                text("<project/>", source -> source.path("app/pom.xml")),
                text("<project/>", source -> source.path("app/it/pom.xml")),
                java("class ViewTest {}", source -> source.path("app/it/src/test/java/ViewTest.java")),
                text(null, SKILL, source -> source.path("app/" + SKILL_PATH)));
    }

    @Test
    void withNoBuildFileNothingIsWritten() {
        rewriteRun(java("class ViewTest {}"));
    }

    @Test
    void keepsACopyThatIsThere() {
        rewriteRun(
                text("<project/>", source -> source.path("app/pom.xml")),
                java("class ViewTest {}", source -> source.path("app/src/test/java/ViewTest.java")),
                text("our own steps", source -> source.path("app/" + SKILL_PATH)));
    }
}
