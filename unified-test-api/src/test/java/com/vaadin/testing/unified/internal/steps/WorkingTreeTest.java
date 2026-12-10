package com.vaadin.testing.unified.internal.steps;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** The working tree a Review Session's job started on (ADR 0040), as git says. */
class WorkingTreeTest {

    @TempDir
    Path repo;

    private void git(String... args) throws Exception {
        String[] words = new String[args.length + 1];
        words[0] = "git";
        System.arraycopy(args, 0, words, 1, args.length);
        assertEquals(0, new ProcessBuilder(words).directory(repo.toFile()).inheritIO().start().waitFor());
    }

    @Test
    void itListsEachFileThatDiffersFromTheCommitTrackedOrNot() throws Exception {
        Files.createDirectories(repo.resolve("app/src"));
        Files.writeString(repo.resolve("app/src/Profile.java"), "class Profile {}");
        Files.writeString(repo.resolve("Old.java"), "class Old {}");
        git("init", "-q");
        git("add", ".");
        git("-c", "user.name=t", "-c", "user.email=t@example.com", "commit", "-q", "-m", "first");
        WorkingTree clean = WorkingTree.of(repo.resolve("app")).orElseThrow();
        assertEquals(java.util.Map.of(), clean.files());
        assertNull(clean.uncommitted());

        Files.writeString(repo.resolve("app/src/Profile.java"), "class Profile { int x; }");
        Files.writeString(repo.resolve("app/src/New.java"), "class New {}");
        // outside the module the review runs in
        Files.writeString(repo.resolve("Shared.java"), "class Shared {}");
        Files.delete(repo.resolve("Old.java"));
        WorkingTree changed = WorkingTree.of(repo.resolve("app")).orElseThrow();

        assertEquals(clean.commit(), changed.commit());
        assertEquals(Set.of("app/src/Profile.java", "app/src/New.java", "Old.java", "Shared.java"), changed.files().keySet());
        assertEquals(WorkingTree.DELETED, changed.files().get("Old.java"));
        assertTrue(changed.uncommitted() != null);
        assertEquals(Set.of("app/src/Profile.java", "app/src/New.java", "Old.java", "Shared.java"), changed.changedSince(clean));

        Files.writeString(repo.resolve("app/src/New.java"), "class New { }");
        assertEquals(Set.of("app/src/New.java"), WorkingTree.of(repo).orElseThrow().changedSince(changed));
    }

    @Test
    void withoutGitThereIsNone() {
        assertEquals(Optional.empty(), WorkingTree.of(repo));
    }
}
