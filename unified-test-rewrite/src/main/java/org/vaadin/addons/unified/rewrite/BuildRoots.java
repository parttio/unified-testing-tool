package org.vaadin.addons.unified.rewrite;

import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Where an agent skill goes (issue #705): the directories a recipe writes it into, found from the source paths a
 * scan saw.
 * <p>
 * The repository root is the place when it holds a build file ({@code pom.xml}, Gradle) or the skill already. Else
 * each outermost build root is: a directory below with a build file and no build file in a directory above it, so a
 * multi-module build gets one copy, at its parent, and two builds side by side get one each. With no build file
 * anywhere, a root {@code AGENTS.md} or {@code CLAUDE.md} makes the root the place. A place needs Java sources in
 * it.
 */
final class BuildRoots {

    static final Path ROOT = Path.of("");
    static final Path AGENTS = Path.of("AGENTS.md");
    static final Path CLAUDE = Path.of("CLAUDE.md");
    private static final Set<Path> BUILD_FILES = Set.of(Path.of("pom.xml"), Path.of("build.gradle"),
            Path.of("build.gradle.kts"), Path.of("settings.gradle"), Path.of("settings.gradle.kts"));

    private final Path skill;
    private final Set<Path> paths = new HashSet<>();
    private final Set<Path> buildDirs = new HashSet<>();
    private final Set<Path> javaSources = new HashSet<>();

    /** @param skill the skill's path relative to a project's root */
    BuildRoots(Path skill) {
        this.skill = skill;
    }

    /** Takes a source path the scan saw. */
    void see(Path path) {
        paths.add(path);
        if (BUILD_FILES.contains(path.getFileName())) {
            buildDirs.add(directory(path));
        } else if (path.toString().endsWith(".java")) {
            javaSources.add(path);
        }
    }

    boolean contains(Path path) {
        return paths.contains(path);
    }

    /** The directories the skill goes into, the repository root being {@link #ROOT}; empty for none. */
    List<Path> places() {
        if (buildDirs.contains(ROOT) || paths.contains(skill)) {
            return withJava(List.of(ROOT));
        }
        List<Path> outermost = buildDirs.stream()
                .filter(dir -> buildDirs.stream().noneMatch(other -> !other.equals(dir) && dir.startsWith(other)))
                .sorted()
                .toList();
        if (!outermost.isEmpty()) {
            return withJava(outermost);
        }
        return paths.contains(AGENTS) || paths.contains(CLAUDE) ? withJava(List.of(ROOT)) : List.of();
    }

    /** Whether the skill goes below the repository root, not at it. */
    static boolean nested(List<Path> places) {
        return !places.isEmpty() && !places.contains(ROOT);
    }

    private List<Path> withJava(List<Path> dirs) {
        return dirs.stream()
                .filter(dir -> javaSources.stream().anyMatch(java -> dir.equals(ROOT) || java.startsWith(dir)))
                .toList();
    }

    static Path directory(Path path) {
        Path parent = path.getParent();
        return parent == null ? ROOT : parent;
    }
}
