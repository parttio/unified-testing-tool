package com.vaadin.testing.unified.internal.review;

import com.vaadin.testing.unified.internal.steps.JsonReader;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

/**
 * Where the run to review comes from (ADR 0040): {@code -Dunified.from} names a GitHub Actions run's URL, an
 * artifact's zip, or a directory. A run's URL is downloaded with {@code gh run download} when {@code gh} is installed,
 * else with the GitHub API and {@code GITHUB_TOKEN}; a zip is unpacked. Either goes into the review's directory,
 * {@code target/unified-review/<run>/}, which no job writes to.
 */
public final class RunSource {

    /** {@code https://github.com/<owner>/<repo>/actions/runs/<id>}, with anything after it. */
    static final Pattern RUN_URL = Pattern.compile("https://([^/]+)/([^/]+)/([^/]+)/actions/runs/([0-9]+)(?:[/?#].*)?");
    /** The evidence artifacts' names start so: {@code unified-evidence}, {@code unified-evidence-selenium}. */
    static final String ARTIFACT_PREFIX = "unified-evidence";

    /** Runs a program; in tests, a recorded answer. */
    public interface Programs {
        /** Runs it and returns its output; throws with the output when it ends with another exit code than 0. */
        String run(List<String> words, Path dir) throws IOException, InterruptedException;
    }

    /** One artifact of a run. */
    record Artifact(String name, String zipUrl) {
    }

    private final Optional<Path> gh;
    private final Programs programs;
    private final HttpClient http;
    private final Function<String, String> api;
    private final Map<String, String> env;
    private final PrintStream out;
    private final Function<List<String>, Optional<String>> ask;

    /**
     * @param gh the {@code gh} program, when it is installed
     * @param api the GitHub API's address for a host: {@code https://api.github.com} for {@code github.com}
     * @param ask picks one of several artifacts, by asking; empty when no one can be asked
     */
    RunSource(Optional<Path> gh, Programs programs, HttpClient http, Function<String, String> api,
            Map<String, String> env, PrintStream out, Function<List<String>, Optional<String>> ask) {
        this.gh = gh;
        this.programs = programs;
        this.http = http;
        this.api = api;
        this.env = env;
        this.out = out;
        this.ask = ask;
    }

    /** With this machine's {@code gh}, if any, and its terminal to ask on. */
    public static RunSource of(Map<String, String> env, PrintStream out) {
        return new RunSource(onPath(env, "gh"), RunSource::process, HttpClient.newBuilder()
                .followRedirects(HttpClient.Redirect.NEVER).build(), RunSource::apiOf, env, out, choices -> {
                    java.io.Console console = System.console();
                    if (console == null) {
                        return Optional.empty();
                    }
                    for (int i = 0; i < choices.size(); i++) {
                        out.println("  " + (i + 1) + ". " + choices.get(i));
                    }
                    String answer = console.readLine("Which run? [1-%d] ", choices.size());
                    try {
                        return Optional.of(choices.get(Integer.parseInt(answer.strip()) - 1));
                    } catch (RuntimeException e) {
                        return Optional.empty();
                    }
                });
    }

    static String apiOf(String host) {
        return host.equals("github.com") ? "https://api.github.com" : "https://" + host + "/api/v3";
    }

    /**
     * The evidence directory {@code from} names, downloaded or unpacked into {@code reviewDir} when it is a run's URL
     * or a zip.
     *
     * @param artifact which of a run's evidence artifacts, when it has several; null to ask
     * @throws IllegalArgumentException when it names no run, or several without saying which
     */
    public Path resolve(String from, String artifact, Path reviewDir) throws IOException, InterruptedException {
        Matcher url = RUN_URL.matcher(from.strip());
        if (url.matches()) {
            return evidenceIn(download(url.group(1), url.group(2), url.group(3), url.group(4), artifact, reviewDir));
        }
        Path path = Path.of(from).toAbsolutePath().normalize();
        if (Files.isDirectory(path)) {
            return evidenceIn(path);
        }
        if (Files.isRegularFile(path) && path.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".zip")) {
            String name = path.getFileName().toString();
            Path into = reviewDir.resolve(name.substring(0, name.length() - ".zip".length()));
            if (!Files.isRegularFile(into.resolve(".unpacked"))) {
                try (InputStream in = Files.newInputStream(path)) {
                    unzip(in, into);
                }
            }
            return evidenceIn(into);
        }
        throw new IllegalArgumentException("not a GitHub Actions run's URL, an artifact's zip or a directory: " + from);
    }

    /** The run in a directory: its {@code summary.json}, the one nearest the top. */
    static Path evidenceIn(Path dir) throws IOException {
        List<Path> summaries;
        try (Stream<Path> walk = Files.walk(dir, 8)) {
            summaries = walk.filter(p -> p.getFileName().toString().equals("summary.json"))
                    .filter(p -> !dir.relativize(p).toString().contains("unified-review")).sorted(Comparator
                            .comparingInt((Path p) -> p.getNameCount()).thenComparing(Comparator.naturalOrder()))
                    .toList();
        }
        if (summaries.isEmpty()) {
            throw new IllegalArgumentException("no run in " + dir + ": it has no summary.json");
        }
        int top = summaries.get(0).getNameCount();
        List<Path> runs = summaries.stream().filter(p -> p.getNameCount() == top).map(Path::getParent).toList();
        if (runs.size() > 1) {
            throw new IllegalArgumentException("several runs in " + dir + "; name one with -Dunified.from=<dir>: "
                    + runs.stream().map(Path::toString).toList());
        }
        return runs.get(0);
    }

    private Path download(String host, String owner, String repo, String run, String artifact, Path reviewDir)
            throws IOException, InterruptedException {
        if (artifact != null && !artifact.matches("[A-Za-z0-9._-]+")) {
            throw new IllegalArgumentException("not an artifact's name: " + artifact);
        }
        if (artifact != null && Files.isRegularFile(reviewDir.resolve("run-" + run).resolve(artifact).resolve(".unpacked"))) {
            // downloaded before: no need to be online
            out.println("Run " + run + "'s " + artifact + ", downloaded before: " + reviewDir.resolve("run-" + run).resolve(artifact));
            return reviewDir.resolve("run-" + run).resolve(artifact);
        }
        List<Artifact> evidence = artifacts(host, owner, repo, run).stream()
                .filter(a -> a.name().startsWith(ARTIFACT_PREFIX)).toList();
        if (evidence.isEmpty()) {
            throw new IllegalArgumentException("run " + run + " of " + owner + "/" + repo + " uploaded no "
                    + ARTIFACT_PREFIX + "* artifact (or it has expired): upload the evidence directory, as the CI guide says");
        }
        List<String> names = evidence.stream().map(Artifact::name).toList();
        String name = artifact != null ? artifact : names.size() == 1 ? names.get(0)
                : ask.apply(names).orElseThrow(() -> new IllegalArgumentException("run " + run
                        + " has one evidence artifact per Testing Tool; name one with -Dunified.artifact=<name>: " + names));
        Artifact chosen = evidence.stream().filter(a -> a.name().equals(name)).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("run " + run + " has no artifact " + name + ": " + names));
        Path into = reviewDir.resolve("run-" + run).resolve(chosen.name());
        if (Files.isRegularFile(into.resolve(".unpacked"))) {
            out.println("Run " + run + "'s " + chosen.name() + ", downloaded before: " + into);
            return into;
        }
        out.println("Downloading run " + run + "'s " + chosen.name() + " into " + into + " …");
        if (gh.isPresent()) {
            Files.createDirectories(into);
            programs.run(List.of(gh.get().toString(), "run", "download", run, "-R", host.equals("github.com")
                    ? owner + "/" + repo : host + "/" + owner + "/" + repo, "-n", chosen.name(), "-D", into.toString()),
                    into);
            Files.writeString(into.resolve(".unpacked"), run + "\n");
        } else {
            try (InputStream zip = get(chosen.zipUrl(), true)) {
                unzip(zip, into);
            }
        }
        return into;
    }

    @SuppressWarnings("unchecked")
    List<Artifact> artifacts(String host, String owner, String repo, String run) throws IOException, InterruptedException {
        String path = "repos/" + owner + "/" + repo + "/actions/runs/" + run + "/artifacts?per_page=100";
        String json;
        if (gh.isPresent()) {
            List<String> words = new ArrayList<>(List.of(gh.get().toString(), "api", path));
            if (!host.equals("github.com")) {
                words.addAll(List.of("--hostname", host));
            }
            json = programs.run(words, Path.of(".").toAbsolutePath());
        } else {
            try (InputStream in = get(api.apply(host) + "/" + path, false)) {
                json = new String(in.readAllBytes(), StandardCharsets.UTF_8);
            }
        }
        List<Artifact> out = new ArrayList<>();
        if (JsonReader.parse(json) instanceof Map<?, ?> m && m.get("artifacts") instanceof List<?> list) {
            for (Object o : list) {
                if (o instanceof Map<?, ?> a && a.get("name") instanceof String name && !Boolean.TRUE.equals(a.get("expired"))) {
                    out.add(new Artifact(name, String.valueOf(a.get("archive_download_url"))));
                }
            }
        }
        return out;
    }

    /**
     * A GET with the token. A download answers with a redirect to storage, which is followed without the token.
     *
     * @param download whether it needs a token: an artifact's zip does, even of a public repository
     */
    private InputStream get(String url, boolean download) throws IOException, InterruptedException {
        String token = Optional.ofNullable(env.get("GITHUB_TOKEN")).or(() -> Optional.ofNullable(env.get("GH_TOKEN")))
                .filter(t -> !t.isBlank()).orElse(null);
        if (token == null && download) {
            throw new IllegalArgumentException("downloading a run's artifact needs gh (https://cli.github.com) or a token"
                    + " in GITHUB_TOKEN; or download the artifact's zip and give it with -Dunified.from=<zip>");
        }
        HttpRequest.Builder request = HttpRequest.newBuilder(URI.create(url)).header("Accept", "application/vnd.github+json")
                .header("X-GitHub-Api-Version", "2022-11-28");
        if (token != null) {
            request.header("Authorization", "Bearer " + token);
        }
        HttpResponse<InputStream> response = http.send(request.build(), HttpResponse.BodyHandlers.ofInputStream());
        for (int hops = 0; response.statusCode() / 100 == 3 && hops < 5; hops++) {
            String location = response.headers().firstValue("Location").orElseThrow(() -> new IOException("a redirect without a Location: " + url));
            response.body().close();
            response = http.send(HttpRequest.newBuilder(URI.create(url).resolve(location)).build(),
                    HttpResponse.BodyHandlers.ofInputStream());
        }
        if (response.statusCode() != 200) {
            String body;
            try (InputStream in = response.body()) {
                body = new String(in.readNBytes(500), StandardCharsets.UTF_8);
            }
            throw new IOException("GitHub answered " + response.statusCode() + " for " + url + ": " + body);
        }
        return response.body();
    }

    /** Unpacks a zip into {@code into}; an entry that would land outside it is refused. */
    static void unzip(InputStream zip, Path into) throws IOException {
        Path root = into.toAbsolutePath().normalize();
        Files.createDirectories(root);
        try (ZipInputStream in = new ZipInputStream(zip)) {
            for (ZipEntry e; (e = in.getNextEntry()) != null;) {
                Path target = root.resolve(e.getName()).normalize();
                if (!target.startsWith(root) || target.equals(root)) {
                    throw new IOException("a zip entry outside the directory it unpacks into: " + e.getName());
                }
                if (e.isDirectory()) {
                    Files.createDirectories(target);
                } else {
                    Files.createDirectories(target.getParent());
                    Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);
                }
            }
        }
        Files.writeString(root.resolve(".unpacked"), "");
    }

    /** A program on {@code PATH}. */
    static Optional<Path> onPath(Map<String, String> env, String name) {
        String path = env.getOrDefault("PATH", env.getOrDefault("Path", ""));
        boolean windows = System.getProperty("os.name", "").toLowerCase(Locale.ROOT).startsWith("windows");
        for (String dir : path.split(java.io.File.pathSeparator)) {
            if (dir.isBlank()) {
                continue;
            }
            Path p = Path.of(dir).resolve(windows ? name + ".exe" : name);
            if (Files.isRegularFile(p) && Files.isExecutable(p)) {
                return Optional.of(p);
            }
        }
        return Optional.empty();
    }

    private static String process(List<String> words, Path dir) throws IOException, InterruptedException {
        Process p = new ProcessBuilder(words).directory(dir.toFile()).redirectErrorStream(true).start();
        p.getOutputStream().close();
        StringBuilder sb = new StringBuilder();
        try (BufferedReader in = new BufferedReader(new InputStreamReader(p.getInputStream(), StandardCharsets.UTF_8))) {
            for (String line; (line = in.readLine()) != null;) {
                sb.append(line).append('\n');
            }
        }
        int exit = p.waitFor();
        if (exit != 0) {
            throw new IOException(String.join(" ", words) + " ended with " + exit + ":\n" + sb);
        }
        return sb.toString();
    }
}
