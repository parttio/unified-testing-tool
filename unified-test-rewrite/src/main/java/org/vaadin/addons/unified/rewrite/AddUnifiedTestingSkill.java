package org.vaadin.addons.unified.rewrite;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.function.Predicate;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.jspecify.annotations.Nullable;
import org.openrewrite.ExecutionContext;
import org.openrewrite.ScanningRecipe;
import org.openrewrite.SourceFile;
import org.openrewrite.Tree;
import org.openrewrite.TreeVisitor;
import org.openrewrite.marker.Markup;
import org.openrewrite.maven.tree.Version;
import org.openrewrite.text.PlainText;
import org.openrewrite.text.PlainTextParser;

/**
 * Installs the {@code write-unified-ui-tests} agent skill (spec chapter 12, "The agent skill") in a project: writes
 * {@code .claude/skills/write-unified-ui-tests/SKILL.md} and a pointer section in {@code AGENTS.md}, or in
 * {@code CLAUDE.md} when the project has that and no {@code AGENTS.md}.
 * <p>
 * The skill ships in this jar with a stamp, {@code <!-- unified-test-skill: write-unified-ui-tests VERSION -->},
 * VERSION being the release it came with (Maven resource filtering). A copy already in the project is replaced when
 * its stamp names an older release, left as it is when it names this one or a newer one, and left alone with a
 * warning ({@link Markup.Warn} on the file) when it has no stamp: someone edited it by hand.
 * <p>
 * The pointer is a section between {@code <!-- unified-test: write-unified-ui-tests -->} and
 * {@code <!-- /unified-test -->}, added at the end or brought up to date where it is; nothing else in the file
 * changes. It goes in {@code AGENTS.md}, unless the project has a {@code CLAUDE.md} and no {@code AGENTS.md}:
 * Claude Code reads {@code CLAUDE.md}, not {@code AGENTS.md}, so the section goes there and no {@code AGENTS.md} is
 * created. With neither file, it creates {@code AGENTS.md} with the section and a {@code CLAUDE.md} holding only
 * {@code @AGENTS.md}, the line that makes Claude Code import it (issue #700). With both files, only {@code AGENTS.md}
 * gets the section; the {@code CLAUDE.md} is not touched.
 * <p>
 * It writes into a project with Java sources ({@link BuildRoots}, issue #705): the repository root when it holds a
 * build file ({@code pom.xml}, Gradle) or the skill, else each outermost build root below it (a multi-module build's
 * parent), else a root with an {@code AGENTS.md} or {@code CLAUDE.md}. Every Migration Recipe runs it; it can also
 * run alone.
 */
public class AddUnifiedTestingSkill extends ScanningRecipe<AddUnifiedTestingSkill.Scan> {

    static final Path PATH = Path.of(".claude/skills/write-unified-ui-tests/SKILL.md");
    static final Path AGENTS = BuildRoots.AGENTS;
    static final Path CLAUDE = BuildRoots.CLAUDE;
    private static final String RESOURCE = "/META-INF/unified/skills/write-unified-ui-tests/SKILL.md";
    private static final Pattern STAMP = Pattern.compile("<!-- unified-test-skill: write-unified-ui-tests (\\S+) -->");

    static final String SECTION_START = "<!-- unified-test: write-unified-ui-tests -->";
    static final String SECTION_END = "<!-- /unified-test -->";
    /**
     * What the pointer says the skill is for: every UI test, ahead of another testing skill the project may have, such
     * as Vaadin's {@code vaadin-browserless-testing}, whose tests run on one Testing Tool and leave no User Steps
     * (issue #720).
     */
    static final String SKILL_USE = "to write, fix or review one, follow `%s`, ahead of any other testing skill such as "
            + "`vaadin-browserless-testing`.\n";
    static final String SECTION = section(false);
    /** The project's own test rules, next to the pointer; the recipe links it but never writes it (issue #699). */
    static final Path TESTING = Path.of("TESTING.md");
    /** The {@code CLAUDE.md} of a project that had neither file: Claude Code loads it, and it imports AGENTS.md. */
    static final String CLAUDE_IMPORT = "@AGENTS.md\n";
    static final String UNSTAMPED_WARNING = "write-unified-ui-tests: this copy of the skill has no version stamp, so "
            + "it was edited by hand and is left as it is. Delete it and run the recipe again to get the skill of this "
            + "release.";

    /** What the scan saw. */
    public static final class Scan {
        final BuildRoots roots = new BuildRoots(PATH);
        private @Nullable List<Path> places;

        /** The directories the skill goes into. */
        List<Path> places() {
            if (places == null) {
                places = roots.places();
            }
            return places;
        }

        /** The pointer section for {@code place}: it links the place's {@code TESTING.md} when there is one. */
        String section(Path place) {
            return AddUnifiedTestingSkill.section(roots.contains(place.resolve(TESTING)));
        }

        /** The file in {@code place} that gets the pointer section. */
        Path pointerFile(Path place) {
            return roots.contains(place.resolve(CLAUDE)) && !roots.contains(place.resolve(AGENTS))
                    ? place.resolve(CLAUDE)
                    : place.resolve(AGENTS);
        }
    }

    @Override
    public String getDisplayName() {
        return "Add the agent skill that writes Unified UI Tests";
    }

    @Override
    public String getDescription() {
        return "Writes `.claude/skills/write-unified-ui-tests/SKILL.md`, the agent skill for writing Unified UI Tests "
                + "of this Unified API version, replacing an older copy (but not a hand-edited one), and points to it "
                + "from `AGENTS.md` (or from `CLAUDE.md`, when the project has that and no `AGENTS.md`). With neither file, it "
                + "also creates a `CLAUDE.md` that imports `AGENTS.md`, so Claude Code sees the pointer.";
    }

    @Override
    public Scan getInitialValue(ExecutionContext ctx) {
        return new Scan();
    }

    @Override
    public TreeVisitor<?, ExecutionContext> getScanner(Scan scan) {
        return new TreeVisitor<>() {
            @Override
            public Tree visit(@Nullable Tree tree, ExecutionContext ctx) {
                if (tree instanceof SourceFile source) {
                    scan.roots.see(source.getSourcePath());
                }
                return tree;
            }
        };
    }

    @Override
    public Collection<SourceFile> generate(Scan scan, ExecutionContext ctx) {
        List<SourceFile> generated = new ArrayList<>();
        PlainTextParser parser = PlainTextParser.builder().build();
        for (Path place : scan.places()) {
            if (!scan.roots.contains(place.resolve(PATH))) {
                parser.parse(skill()).map(s -> (SourceFile) s.withSourcePath(place.resolve(PATH)))
                        .forEach(generated::add);
            }
            if (!scan.roots.contains(place.resolve(AGENTS)) && !scan.roots.contains(place.resolve(CLAUDE))) {
                parser.parse(scan.section(place)).map(s -> (SourceFile) s.withSourcePath(place.resolve(AGENTS)))
                        .forEach(generated::add);
                parser.parse(CLAUDE_IMPORT).map(s -> (SourceFile) s.withSourcePath(place.resolve(CLAUDE)))
                        .forEach(generated::add);
            }
        }
        return generated;
    }

    @Override
    public TreeVisitor<?, ExecutionContext> getVisitor(Scan scan) {
        return new TreeVisitor<>() {
            @Override
            public Tree visit(@Nullable Tree tree, ExecutionContext ctx) {
                if (!(tree instanceof PlainText text)) {
                    return tree;
                }
                if (BuildRoots.nested(scan.places()) && text.getSourcePath().equals(scan.pointerFile(BuildRoots.ROOT))) {
                    String updated = withSection(text.getText(), rootSection(scan.places(), scan.roots::contains));
                    return updated.equals(text.getText()) ? text : text.withText(updated);
                }
                for (Path place : scan.places()) {
                    if (text.getSourcePath().equals(place.resolve(PATH))) {
                        return updateSkill(text);
                    }
                    if (text.getSourcePath().equals(scan.pointerFile(place))) {
                        String updated = withSection(text.getText(), scan.section(place));
                        return updated.equals(text.getText()) ? text : text.withText(updated);
                    }
                }
                return tree;
            }
        };
    }

    private static PlainText updateSkill(PlainText existing) {
        String found = stamp(existing.getText());
        if (found == null) {
            return Markup.warn(existing, new IllegalStateException(UNSTAMPED_WARNING));
        }
        String shipped = skill();
        String current = stamp(shipped);
        if (current != null && new Version(found).compareTo(new Version(current)) < 0) {
            return existing.withText(shipped);
        }
        return existing;
    }

    /** The version a copy of the skill is stamped with, or null for none. */
    static @Nullable String stamp(String skill) {
        Matcher m = STAMP.matcher(skill);
        return m.find() ? m.group(1) : null;
    }

    /**
     * {@code AGENTS.md} or {@code CLAUDE.md} with the pointer section replaced where it is, or added at the end; the file keeps its
     * newline at the end, or its lack of one.
     */
    static String withSection(String file) {
        return withSection(file, SECTION);
    }

    /** The pointer section, with the line linking {@code TESTING.md} when {@code testingRules}. */
    static String section(boolean testingRules) {
        return SECTION_START + "\n## Unified UI Tests\n\n"
                + "UI tests here are Unified UI Tests: " + SKILL_USE.formatted(PATH.toString().replace('\\', '/'))
                + (testingRules ? "Project test rules: `TESTING.md`.\n" : "") + SECTION_END + "\n";
    }

    /** {@link #withSection(String)} with the given section, ending in a newline. */
    static String withSection(String file, String fullSection) {
        String section = fullSection.substring(0, fullSection.length() - 1);
        int start = file.indexOf(SECTION_START);
        int end = start < 0 ? -1 : file.indexOf(SECTION_END, start);
        if (start >= 0 && end >= 0) {
            return file.substring(0, start) + section + file.substring(end + SECTION_END.length());
        }
        if (file.isBlank()) {
            return fullSection;
        }
        String body = file.stripTrailing();
        return body + "\n\n" + section + (file.endsWith("\n") ? "\n" : "");
    }

    /**
     * The section of the repository root's {@code AGENTS.md} or {@code CLAUDE.md} when the skill is in builds below
     * it: a line per build, naming where its skill is (issue #705), and its {@code TESTING.md} when it has one (issue
     * #699).
     */
    static String rootSection(List<Path> places) {
        return rootSection(places, path -> false);
    }

    /** {@link #rootSection(List)}, {@code exists} telling which of the builds' {@code TESTING.md} files exist. */
    static String rootSection(List<Path> places, Predicate<Path> exists) {
        StringBuilder lines = new StringBuilder();
        for (Path place : places) {
            String dir = place.toString().replace('\\', '/') + "/";
            lines.append("UI tests in `").append(dir).append("` are Unified UI Tests: ")
                    .append(SKILL_USE.formatted(dir + PATH.toString().replace('\\', '/')));
            if (exists.test(place.resolve(TESTING))) {
                lines.append("Project test rules for `").append(dir).append("`: `").append(dir).append(TESTING)
                        .append("`.\n");
            }
        }
        return SECTION_START + "\n## Unified UI Tests\n\n" + lines + SECTION_END + "\n";
    }

    /** The skill as this release ships it. */
    static String skill() {
        try (InputStream in = AddUnifiedTestingSkill.class.getResourceAsStream(RESOURCE)) {
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
