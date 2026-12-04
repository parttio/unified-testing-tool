package com.vaadin.testing.unified.vaadin8;

import com.vaadin.testbench.TestBench;
import java.time.Duration;
import java.util.Map;
import java.util.Set;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WindowType;
import org.openqa.selenium.WrapsDriver;
import org.openqa.selenium.chromium.HasCdp;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

/**
 * The run's Chrome, through TestBench 5.4's driver proxy, closed when the run ends. Each test gives it back with one
 * blank tab and no cookies, so that the next test starts in a new Vaadin session.
 */
final class Vaadin8Browser implements AutoCloseable {

    private final boolean headless;
    private final String executable;
    private final Duration timeout;
    private WebDriver driver;

    Vaadin8Browser(boolean headless, String executable, Duration timeout) {
        this.headless = headless;
        this.executable = executable;
        this.timeout = timeout;
    }

    synchronized WebDriver driver() {
        if (driver == null) {
            ChromeOptions options = new ChromeOptions();
            if (headless) {
                options.addArguments("--headless=new");
            }
            options.addArguments("--no-sandbox", "--disable-dev-shm-usage", "--window-size=1280,1024");
            if (executable != null && !executable.isBlank()) {
                options.setBinary(executable);
            }
            driver = TestBench.createDriver(new ChromeDriver(options));
            driver.manage().timeouts().scriptTimeout(timeout);
        }
        return driver;
    }

    /** After a test: one blank tab, no cookies. A browser that can't be cleaned is closed: the next test starts one. */
    synchronized void clean() {
        if (driver == null) {
            return;
        }
        try {
            // the cookies of every site, so the Vaadin 8 session too
            WebDriver raw = driver instanceof WrapsDriver wraps ? wraps.getWrappedDriver() : driver;
            if (raw instanceof HasCdp cdp) {
                cdp.executeCdpCommand("Network.clearBrowserCookies", Map.of());
            } else {
                driver.manage().deleteAllCookies();
            }
            Set<String> old = driver.getWindowHandles();
            String fresh = driver.switchTo().newWindow(WindowType.TAB).getWindowHandle();
            for (String handle : old) {
                driver.switchTo().window(handle);
                driver.close();
            }
            driver.switchTo().window(fresh);
        } catch (RuntimeException e) {
            quit();
        }
    }

    private void quit() {
        if (driver != null) {
            try {
                driver.quit();
            } catch (RuntimeException ignored) {
                // already gone
            }
            driver = null;
        }
    }

    @Override
    public synchronized void close() {
        quit();
    }
}
