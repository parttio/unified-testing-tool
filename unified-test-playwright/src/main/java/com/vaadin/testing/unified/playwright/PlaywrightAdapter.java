package com.vaadin.testing.unified.playwright;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.vaadin.testing.unified.TestingTool;
import com.vaadin.testing.unified.spi.AdapterContext;
import com.vaadin.testing.unified.spi.AdapterSession;
import com.vaadin.testing.unified.spi.TestingToolAdapter;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Playwright adapter on Dramafinder 2.0. One browser per test run (JVM), one fresh browser context and page
 * per test. Tests running at the same time on different threads (JUnit's parallel execution) each get a browser of
 * their own, with its own {@code Playwright}: Playwright for Java must not be used by two threads at once.
 * <p>
 * Settings (from the Test Runner's configuration; on JUnit, configuration parameters or system properties):
 * <ul>
 * <li>{@code vaadin.testing.base-url}: app URL when the test class has no {@code @BaseUrl} and its Spring context
 * no web server port; default {@code http://localhost:8080} ({@code AdapterContext.baseUrl()}, ADR 0021)</li>
 * <li>{@code vaadin.testing.playwright.browser}: {@code chromium} (default), {@code firefox}, {@code webkit}:
 * the one browser Playwright downloads, when it isn't installed yet</li>
 * <li>{@code vaadin.testing.playwright.headless}: {@code true} (default)</li>
 * <li>{@code vaadin.testing.playwright.executable}: path to a browser executable, instead of Playwright's
 * Playwright's own browser</li>
 * <li>{@code vaadin.testing.playwright.trace}: {@code off} (default), {@code on} or {@code on-failure}: record
 * Playwright's trace, grouped by User Step, and keep it as {@code trace.zip} in the test's evidence directory
 * (always, or when the test failed)</li>
 * </ul>
 * The scenario a Replay replays ({@code AdapterContext.replay()}) keeps its trace whatever the setting, its network
 * requests as {@code network.txt} ({@link NetworkLog}), and every console message.
 */
public final class PlaywrightAdapter implements TestingToolAdapter {

    static final String BROWSER = "vaadin.testing.playwright.browser";
    static final String HEADLESS = "vaadin.testing.playwright.headless";
    static final String EXECUTABLE = "vaadin.testing.playwright.executable";
    static final String TRACE = "vaadin.testing.playwright.trace";

    @Override
    public TestingTool tool() {
        return TestingTool.PLAYWRIGHT;
    }

    @Override
    public AdapterSession open(AdapterContext context) {
        SharedBrowsers browsers = context.runScoped(SharedBrowsers.class, SharedBrowsers::new);
        SharedBrowser shared = browsers.acquire(context);
        try {
            return open(context, shared.browser(), () -> browsers.release(shared));
        } catch (RuntimeException | Error e) {
            browsers.release(shared);
            throw e;
        }
    }

    private static AdapterSession open(AdapterContext context, Browser browser, Runnable release) {
        String baseUrl = context.baseUrl();
        // a Video Walkthrough (ADR 0036): every page of the context is recorded at the Viewport, its first kept
        java.util.Optional<com.vaadin.testing.unified.ViewportSize> video = context.video();
        java.nio.file.Path videoDirectory = video.isPresent() ? temporaryVideoDirectory() : null;
        BrowserContext browserContext = videoDirectory == null ? browser.newContext()
                : browser.newContext(new com.microsoft.playwright.Browser.NewContextOptions()
                        .setViewportSize(video.get().width(), video.get().height())
                        .setRecordVideoDir(videoDirectory)
                        .setRecordVideoSize(video.get().width(), video.get().height()));
        browserContext.setDefaultTimeout(context.timeout().toMillis()); // also for windows opened later
        // the scenario a Replay replays keeps its trace whatever the setting (ADR 0026)
        PlaywrightSession.TraceMode trace = context.replay() ? PlaywrightSession.TraceMode.ON
                : PlaywrightSession.TraceMode.parse(context.configuration(TRACE).orElse("off"));
        if (trace != PlaywrightSession.TraceMode.OFF) {
            // screenshots and DOM snapshots per action, and the test's sources aren't needed: the steps say where
            browserContext.tracing().start(new com.microsoft.playwright.Tracing.StartOptions().setScreenshots(true)
                    .setSnapshots(true));
        }
        Page page = browserContext.newPage();
        PlaywrightSession session = new PlaywrightSession(browserContext, page, baseUrl, context.timeout().toMillis(),
                trace, release);
        if (context.replay()) {
            session.recordNetwork();
        }
        if (videoDirectory != null) {
            session.recordsVideo(videoDirectory);
        }
        // @WithMockUser / @WithUserDetails: log the browser in before the test body
        if (LoginSupport.isAvailable()) {
            LoginSupport.testUserUrl(baseUrl).ifPresent(session::logIn);
        }
        return session;
    }

    private static java.nio.file.Path temporaryVideoDirectory() {
        try {
            return java.nio.file.Files.createTempDirectory("unified-video");
        } catch (java.io.IOException e) {
            throw new java.io.UncheckedIOException("No directory for the Video Walkthrough", e);
        }
    }

    /**
     * The run's browsers, closed when the run ends. A test takes one that no other test is using, and gives it back
     * when it ends, so a sequential run launches one browser and tests running in parallel one each.
     */
    static final class SharedBrowsers implements AutoCloseable {
        private final java.util.Deque<SharedBrowser> idle = new java.util.ArrayDeque<>();
        private final java.util.List<SharedBrowser> all = new java.util.ArrayList<>();
        private boolean closed;

        SharedBrowser acquire(AdapterContext context) {
            synchronized (this) {
                if (closed) {
                    throw new IllegalStateException("The run has ended");
                }
                SharedBrowser free = idle.pollFirst();
                if (free != null) {
                    return free;
                }
            }
            SharedBrowser launched = SharedBrowser.launch(context); // outside the lock: tests launch in parallel
            synchronized (this) {
                if (!closed) {
                    all.add(launched);
                    return launched;
                }
            }
            launched.close();
            throw new IllegalStateException("The run has ended");
        }

        synchronized void release(SharedBrowser browser) {
            if (!closed && browser.browser().isConnected()) {
                idle.addFirst(browser);
            }
        }

        @Override
        public void close() {
            java.util.List<SharedBrowser> browsers;
            synchronized (this) {
                closed = true;
                browsers = java.util.List.copyOf(all);
                all.clear();
                idle.clear();
            }
            RuntimeException failure = null;
            for (SharedBrowser browser : browsers) {
                try {
                    browser.close();
                } catch (RuntimeException e) {
                    if (failure == null) {
                        failure = e;
                    } else {
                        failure.addSuppressed(e);
                    }
                }
            }
            if (failure != null) {
                throw failure;
            }
        }
    }

    /** Playwright and its browser, used by one test at a time and closed when the run ends. */
    record SharedBrowser(Playwright playwright, Browser browser) implements AutoCloseable {

        static SharedBrowser launch(AdapterContext context) {
            Optional<String> executable = context.configuration(EXECUTABLE);
            BrowserInstall browser = BrowserInstall.of(context.configuration(BROWSER).orElse("chromium"));
            boolean headless = !"false".equalsIgnoreCase(context.configuration(HEADLESS).orElse("true"));
            // not every browser Playwright supports: the one the run launches, if not an executable
            Playwright playwright = Playwright.create(new Playwright.CreateOptions()
                    .setEnv(Map.of(BrowserInstall.SKIP_DOWNLOAD, "1")));
            try {
                if (executable.isEmpty()) {
                    browser.install(headless);
                }
                BrowserType.LaunchOptions options = new BrowserType.LaunchOptions().setHeadless(headless);
                executable.ifPresent(path -> options.setExecutablePath(Path.of(path))
                        .setArgs(List.of("--no-sandbox")));
                return new SharedBrowser(playwright, browser.type(playwright).launch(options));
            } catch (RuntimeException e) {
                playwright.close();
                throw e;
            }
        }

        @Override
        public void close() {
            try {
                browser.close();
            } finally {
                playwright.close();
            }
        }
    }
}
