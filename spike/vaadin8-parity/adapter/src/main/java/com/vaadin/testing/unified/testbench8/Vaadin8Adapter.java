package com.vaadin.testing.unified.testbench8;

import com.vaadin.testbench.TestBench;
import com.vaadin.testing.unified.TestingTool;
import com.vaadin.testing.unified.spi.AdapterContext;
import com.vaadin.testing.unified.spi.AdapterSession;
import com.vaadin.testing.unified.spi.TestingToolAdapter;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

/**
 * Throwaway (spike #927): Unified UI Tests on a Vaadin 8 application, through TestBench 5.4.
 *
 * <p>Spike finding: {@link TestingTool} is a closed enum, so this adapter has to claim
 * {@link TestingTool#SELENIUM}; only one of the two is ever on a run's classpath, because TestBench 5.4 and
 * TestBench 25 can't share one (#925).
 */
public final class Vaadin8Adapter implements TestingToolAdapter {

    @Override
    public TestingTool tool() {
        return TestingTool.SELENIUM;
    }

    @Override
    public AdapterSession open(AdapterContext context) {
        SharedBrowser shared = context.runScoped(SharedBrowser.class, SharedBrowser::new);
        return new Vaadin8Session(shared.driver(), context.baseUrl(), context.timeout());
    }

    /** One browser for the run, as the Selenium adapter does; each test starts from a blank page with no cookies. */
    static final class SharedBrowser implements AutoCloseable {
        private WebDriver driver;

        synchronized WebDriver driver() {
            if (driver == null) {
                ChromeOptions options = new ChromeOptions();
                if (!"false".equalsIgnoreCase(System.getProperty("vaadin.testing.selenium.headless", "true"))) {
                    options.addArguments("--headless=new");
                }
                options.addArguments("--no-sandbox", "--disable-dev-shm-usage", "--window-size=1280,1024");
                driver = TestBench.createDriver(new ChromeDriver(options));
            }
            return driver;
        }

        @Override
        public synchronized void close() {
            if (driver != null) {
                driver.quit();
                driver = null;
            }
        }
    }
}
