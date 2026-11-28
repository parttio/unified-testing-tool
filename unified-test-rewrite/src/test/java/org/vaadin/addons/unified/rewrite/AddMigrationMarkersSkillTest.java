package org.vaadin.addons.unified.rewrite;

import static org.openrewrite.java.Assertions.java;
import static org.openrewrite.test.SourceSpecs.text;

import org.junit.jupiter.api.Test;
import org.openrewrite.test.RecipeSpec;
import org.openrewrite.test.RewriteTest;

/** {@link AddMigrationMarkersSkill}: writes the resolve-migration-markers skill where the build is (issue #705). */
class AddMigrationMarkersSkillTest implements RewriteTest {

    private static final String SKILL = AddMigrationMarkersSkill.skill();
    private static final String SKILL_PATH = ".claude/skills/resolve-migration-markers/SKILL.md";

    @Override
    public void defaults(RecipeSpec spec) {
        spec.recipe(new AddMigrationMarkersSkill());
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
    void withNoBuildFileItGoesAtTheRoot() {
        rewriteRun(
                java("class ViewTest {}"),
                text(null, SKILL, source -> source.path(SKILL_PATH)));
    }

    @Test
    void keepsACopyThatIsThere() {
        rewriteRun(
                text("<project/>", source -> source.path("app/pom.xml")),
                java("class ViewTest {}", source -> source.path("app/src/test/java/ViewTest.java")),
                text("our own steps", source -> source.path("app/" + SKILL_PATH)));
    }
}
