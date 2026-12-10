package com.vaadin.testing.unified.internal.steps;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

/**
 * The working tree when a Review Session's job started (ADR 0040): the commit, the fingerprint of its tracked
 * changes as {@link Revision} has it, and each file that differs from the commit, tracked or not, with a fingerprint
 * of its content. Two of them say which files changed between two jobs.
 *
 * @param commit {@code HEAD}
 * @param uncommitted {@link Revision#uncommitted()}: a fingerprint of {@code git diff HEAD}, or null
 * @param files each file that differs from the commit, by its path in the repository: the first 12 hex digits of its
 *        content's SHA-256, or {@code deleted}
 */
public record WorkingTree(String commit, String uncommitted, Map<String, String> files) {

    public static final String DELETED = "deleted";

    public WorkingTree {
        files = Map.copyOf(new TreeMap<>(files));
    }

    /** Asks git in {@code dir}; empty without git or a commit. */
    public static Optional<WorkingTree> of(Path dir) {
        Optional<Revision> revision = Revision.fromGit(dir);
        Optional<Path> top = ChangedFiles.git(dir, "rev-parse", "--show-toplevel").map(String::strip).map(Path::of);
        if (revision.isEmpty() || top.isEmpty()) {
            return Optional.empty();
        }
        Set<String> paths = new TreeSet<>();
        ChangedFiles.git(dir, "diff", "--name-only", "-z", "HEAD").ifPresent(out -> add(paths, out));
        // from the top: run in a module, ls-files lists only the module's untracked files
        ChangedFiles.git(top.get(), "ls-files", "--others", "--exclude-standard", "--full-name", "-z")
                .ifPresent(out -> add(paths, out));
        Map<String, String> files = new TreeMap<>();
        for (String path : paths) {
            Path file = top.get().resolve(path);
            try {
                files.put(path, Files.isRegularFile(file) ? fingerprint(Files.readAllBytes(file)) : DELETED);
            } catch (IOException e) {
                files.put(path, "unreadable");
            }
        }
        return Optional.of(new WorkingTree(revision.get().commit(), revision.get().uncommitted(), files));
    }

    private static void add(Set<String> paths, String nulSeparated) {
        for (String p : nulSeparated.split("\0")) {
            if (!p.isBlank()) {
                paths.add(p.strip());
            }
        }
    }

    /**
     * The files whose content differs between the two, on the same commit: each file's content is the commit's
     * where it isn't listed.
     */
    public Set<String> changedSince(WorkingTree earlier) {
        Set<String> changed = new TreeSet<>();
        Set<String> all = new TreeSet<>(files.keySet());
        all.addAll(earlier.files.keySet());
        for (String path : all) {
            if (!Objects.equals(files.get(path), earlier.files.get(path))) {
                changed.add(path);
            }
        }
        return changed;
    }

    /** Whether it is the code a run tested: the same commit, with the same tracked changes. */
    public boolean sameAs(Revision tested) {
        return commit.equals(tested.commit()) && Objects.equals(uncommitted, tested.uncommitted());
    }

    /** The first 12 hex digits of the bytes' SHA-256. */
    static String fingerprint(byte[] bytes) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes), 0, 6);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    /** The commit as people write it: its first seven digits. */
    public String shortCommit() {
        return commit.length() > 7 ? commit.substring(0, 7) : commit;
    }
}
