package org.vaadin.addons.unified.rewrite;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.Collection;
import java.util.List;
import org.openrewrite.ExecutionContext;
import org.openrewrite.ScanningRecipe;
import org.openrewrite.SourceFile;
import org.openrewrite.Tree;
import org.openrewrite.TreeVisitor;
import org.openrewrite.text.PlainTextParser;

/**
 * Writes the {@code diagnose-unified-ui-tests} agent skill into the project, at
 * {@code .claude/skills/diagnose-unified-ui-tests/SKILL.md}, unless that file is already there: how an AI Agent answers
 * a Test Diagnosis request of the Review Server (ADR 0040, issue #1048). Every Migration Recipe runs it; it can also
 * run alone. The request itself is enough without it, so any AI Agent that reads files can answer one.
 * <p>
 * It goes where {@link AddUnifiedTestingSkill} puts its skill ({@link BuildRoots}, issue #705): the repository root
 * when it holds a build file, else each outermost build root below it; nowhere in a project with neither.
 */
public class AddTestDiagnosisSkill extends ScanningRecipe<BuildRoots> {

    static final Path PATH = Path.of(".claude/skills/diagnose-unified-ui-tests/SKILL.md");
    private static final String RESOURCE = "/META-INF/unified/skills/diagnose-unified-ui-tests/SKILL.md";

    @Override
    public String getDisplayName() {
        return "Add the agent skill that answers a Test Diagnosis request";
    }

    @Override
    public String getDescription() {
        return "Writes `.claude/skills/diagnose-unified-ui-tests/SKILL.md`, the agent skill that answers a Test Diagnosis "
                + "request of the Review Server (`mvn unified:review`), at the build root (in a subdirectory when the "
                + "repository root has no build file), unless it is there already.";
    }

    @Override
    public BuildRoots getInitialValue(ExecutionContext ctx) {
        return new BuildRoots(AddUnifiedTestingSkill.PATH); // where the writing skill goes
    }

    @Override
    public TreeVisitor<?, ExecutionContext> getScanner(BuildRoots roots) {
        return new TreeVisitor<>() {
            @Override
            public Tree visit(Tree tree, ExecutionContext ctx) {
                if (tree instanceof SourceFile source) {
                    roots.see(source.getSourcePath());
                }
                return tree;
            }
        };
    }

    @Override
    public Collection<SourceFile> generate(BuildRoots roots, ExecutionContext ctx) {
        List<Path> places = roots.places();
        PlainTextParser parser = PlainTextParser.builder().build();
        return places.stream()
                .map(place -> place.resolve(PATH))
                .filter(path -> !roots.contains(path))
                .flatMap(path -> parser.parse(skill()).map(source -> (SourceFile) source.withSourcePath(path)))
                .toList();
    }

    static String skill() {
        try (InputStream in = AddTestDiagnosisSkill.class.getResourceAsStream(RESOURCE)) {
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
