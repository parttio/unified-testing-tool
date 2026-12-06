package org.vaadin.addons.unified.rewrite;

import static org.openrewrite.java.Assertions.java;

import org.junit.jupiter.api.Test;
import org.openrewrite.config.Environment;
import org.openrewrite.java.JavaParser;
import org.openrewrite.test.RecipeSpec;
import org.openrewrite.test.RewriteTest;

/**
 * Viewport and window resizes in TestBench and Dramafinder tests (ADR 0011, #496): the size a test starts at becomes
 * {@code @Viewport}, a later resize {@code page.setViewport(..)}. One case per row of the mapping appendix.
 */
class ViewportRecipesTest implements RewriteTest {

    private static void testBench(RecipeSpec spec) {
        spec.recipe(Environment.builder().scanRuntimeClasspath("org.vaadin.addons.unified.rewrite").build()
                        .activateRecipes("org.vaadin.addons.unified.rewrite.MigrateTestBenchToUnified"))
                .parser(JavaParser.fromJavaVersion().classpath(JavaParser.runtimeClasspath()));
    }

    private static void dramafinder(RecipeSpec spec) {
        spec.recipe(Environment.builder().scanRuntimeClasspath("org.vaadin.addons.unified.rewrite").build()
                        .activateRecipes("org.vaadin.addons.unified.rewrite.MigrateDramafinderToUnified"))
                .parser(JavaParser.fromJavaVersion().classpath(JavaParser.runtimeClasspath()));
    }

    private static final String VIEW = """
            package com.example;

            import com.vaadin.flow.component.Component;
            import com.vaadin.flow.router.Route;

            @Route("people")
            public class PeopleView extends Component {}
            """;

    @Test
    void aResizeBeforeTheFirstNavigationOfABeforeEachBecomesTheClassViewportThatSkipsItsTestsOnBrowserless() {
        rewriteRun(ViewportRecipesTest::testBench, java(
                """
                import com.vaadin.flow.component.button.testbench.ButtonElement;
                import com.vaadin.testbench.BrowserTest;
                import com.vaadin.testbench.BrowserTestBase;
                import org.junit.jupiter.api.BeforeEach;

                class ProfileTest extends BrowserTestBase {

                    @BeforeEach
                    void open() {
                        testBench().resizeViewPortTo(375, 667);
                        getDriver().get("http://localhost:8080/profile");
                    }

                    @BrowserTest
                    void editsTheProfile() {
                        $(ButtonElement.class).withText("Edit").single().click();
                    }
                }
                """,
                """
                import com.vaadin.testing.unified.UnifiedPage;
                import com.vaadin.testing.unified.UnifiedUITest;
                import com.vaadin.testing.unified.Viewport;
                import com.vaadin.testing.unified.component.UnifiedButton;
                import org.junit.jupiter.api.Test;

                // TODO unified: @Viewport needs a real browser, so every test of this class is skipped on Browserless: to keep them running there, move @Viewport to the tests whose layout depends on the size, or drop it
                @UnifiedUITest
                @Viewport(width = 375, height = 667)
                class ProfileTest {

                    void open(UnifiedPage page) {
                        page.navigate("profile");
                    }

                    @Test
                    void editsTheProfile(UnifiedPage page) {
                        open(page);
                        page.find(UnifiedButton.class).withText("Edit").click();
                    }
                }
                """));
    }

    @Test
    void aResizeAsATestsFirstStatementBecomesTheTestsViewport() {
        rewriteRun(ViewportRecipesTest::testBench, java(
                """
                import com.vaadin.flow.component.button.testbench.ButtonElement;
                import com.vaadin.testbench.BrowserTest;
                import com.vaadin.testbench.BrowserTestBase;

                class ProfileTest extends BrowserTestBase {

                    @BrowserTest
                    void editsTheProfileOnAPhone() {
                        testBench().resizeViewPortTo(375, 667);
                        getDriver().get("http://localhost:8080/profile");
                        $(ButtonElement.class).withText("Edit").single().click();
                    }
                }
                """,
                """
                import com.vaadin.testing.unified.UnifiedPage;
                import com.vaadin.testing.unified.UnifiedUITest;
                import com.vaadin.testing.unified.Viewport;
                import com.vaadin.testing.unified.component.UnifiedButton;
                import org.junit.jupiter.api.Test;

                @UnifiedUITest
                class ProfileTest {

                    @Test
                    @Viewport(width = 375, height = 667)
                    void editsTheProfileOnAPhone(UnifiedPage page) {
                        page.navigate("profile");
                        page.find(UnifiedButton.class).withText("Edit").click();
                    }
                }
                """));
    }

    @Test
    void aLaterResizeBecomesSetViewportAndTheTestRequiresABrowser() {
        rewriteRun(ViewportRecipesTest::testBench, java(
                """
                import com.vaadin.flow.component.button.testbench.ButtonElement;
                import com.vaadin.testbench.BrowserTest;
                import com.vaadin.testbench.BrowserTestBase;

                class ProfileTest extends BrowserTestBase {

                    @BrowserTest
                    void theMenuFoldsOnAPhone() {
                        testBench().resizeViewPortTo(1920, 1080);
                        getDriver().get("http://localhost:8080/profile");
                        testBench().resizeViewPortTo(375, 667);
                        $(ButtonElement.class).withText("Menu").single().click();
                    }
                }
                """,
                """
                import com.vaadin.testing.unified.RequiresBrowser;
                import com.vaadin.testing.unified.UnifiedPage;
                import com.vaadin.testing.unified.UnifiedUITest;
                import com.vaadin.testing.unified.Viewport;
                import com.vaadin.testing.unified.component.UnifiedButton;
                import org.junit.jupiter.api.Test;

                @UnifiedUITest
                class ProfileTest {

                    @Test
                    @Viewport(width = 1920, height = 1080)
                    @RequiresBrowser
                    void theMenuFoldsOnAPhone(UnifiedPage page) {
                        page.navigate("profile");
                        page.setViewport(375, 667);
                        page.find(UnifiedButton.class).withText("Menu").click();
                    }
                }
                """));
    }

    @Test
    void aWindowSizeBecomesTheSameViewportWithAMarkerSinceThePageIsTallerNow() {
        rewriteRun(ViewportRecipesTest::testBench, java(
                """
                import com.vaadin.flow.component.button.testbench.ButtonElement;
                import com.vaadin.testbench.BrowserTest;
                import com.vaadin.testbench.BrowserTestBase;
                import org.junit.jupiter.api.BeforeEach;
                import org.openqa.selenium.Dimension;

                class ProfileTest extends BrowserTestBase {

                    @BeforeEach
                    void open() {
                        getDriver().manage().window().setSize(new Dimension(1024, 800));
                        getDriver().get("http://localhost:8080/profile");
                    }

                    @BrowserTest
                    void theMenuFoldsOnAPhone() {
                        getDriver().manage().window().setSize(new Dimension(375, 667));
                        $(ButtonElement.class).withText("Menu").single().click();
                    }
                }
                """,
                """
                import com.vaadin.testing.unified.RequiresBrowser;
                import com.vaadin.testing.unified.UnifiedPage;
                import com.vaadin.testing.unified.UnifiedUITest;
                import com.vaadin.testing.unified.Viewport;
                import com.vaadin.testing.unified.component.UnifiedButton;
                import org.junit.jupiter.api.Test;

                // TODO unified: was a window size: the viewport is now exactly 1024 × 800, about 143 px taller than before on Chrome; @Viewport needs a real browser, so every test of this class is skipped on Browserless: to keep them running there, move @Viewport to the tests whose layout depends on the size, or drop it
                @UnifiedUITest
                @Viewport(width = 1024, height = 800)
                class ProfileTest {

                    void open(UnifiedPage page) {
                        page.navigate("profile");
                    }

                    @Test
                    @RequiresBrowser
                    void theMenuFoldsOnAPhone(UnifiedPage page) {
                        open(page);
                        // TODO unified: was a window size: the viewport is now exactly 375 × 667, about 143 px taller than before on Chrome
                        page.setViewport(375, 667);
                        page.find(UnifiedButton.class).withText("Menu").click();
                    }
                }
                """));
    }

    @Test
    void maximizingTheWindowIsRemovedWithAMarkerAskingForAnExactSize() {
        rewriteRun(ViewportRecipesTest::testBench, java(
                """
                import com.vaadin.flow.component.button.testbench.ButtonElement;
                import com.vaadin.testbench.BrowserTest;
                import com.vaadin.testbench.BrowserTestBase;

                class ProfileTest extends BrowserTestBase {

                    @BrowserTest
                    void editsTheProfileOnABigScreen() {
                        getDriver().manage().window().maximize();
                        getDriver().get("http://localhost:8080/profile");
                        getDriver().manage().window().fullscreen();
                        $(ButtonElement.class).withText("Edit").single().click();
                    }
                }
                """,
                """
                import com.vaadin.testing.unified.UnifiedPage;
                import com.vaadin.testing.unified.UnifiedUITest;
                import com.vaadin.testing.unified.component.UnifiedButton;
                import org.junit.jupiter.api.Test;

                @UnifiedUITest
                class ProfileTest {

                    @Test
                    void editsTheProfileOnABigScreen(UnifiedPage page) {
                        // TODO unified: was window().maximize(): a test's browser has no screen to fill; give the test an exact size with @Viewport(width = .., height = ..), or page.setViewport(..) during it
                        page.navigate("profile");
                        // TODO unified: was window().fullscreen(): a test's browser has no screen to fill; give the test an exact size with @Viewport(width = .., height = ..), or page.setViewport(..) during it
                        page.find(UnifiedButton.class).withText("Edit").click();
                    }
                }
                """));
    }

    @Test
    void aWindowSizeInABaseClassSaysEveryTestOfEverySubclassNowSkipsOnBrowserless() {
        rewriteRun(ViewportRecipesTest::testBench, java(
                """
                import com.vaadin.testbench.BrowserTestBase;
                import org.junit.jupiter.api.BeforeEach;
                import org.openqa.selenium.Dimension;

                public abstract class AbstractIT extends BrowserTestBase {

                    @BeforeEach
                    void setup() {
                        getDriver().manage().window().setSize(new Dimension(1024, 800));
                    }
                }
                """,
                """
                import com.vaadin.testing.unified.UnifiedPage;
                import com.vaadin.testing.unified.UnifiedUITest;
                import com.vaadin.testing.unified.Viewport;

                // TODO unified: was a window size: the viewport is now exactly 1024 × 800, about 143 px taller than before on Chrome; @Viewport needs a real browser, so every test of every class that extends this one is skipped on Browserless: to keep them running there, move @Viewport to the tests whose layout depends on the size, or drop it
                @UnifiedUITest
                @Viewport(width = 1024, height = 800)
                public abstract class AbstractIT {

                    void setup(UnifiedPage page) {
                    }
                }
                """));
    }

    @Test
    void aViewportResizeInABaseClassSaysEveryTestOfEverySubclassNowSkipsOnBrowserless() {
        rewriteRun(ViewportRecipesTest::testBench, java(
                """
                import com.vaadin.testbench.BrowserTestBase;
                import org.junit.jupiter.api.BeforeEach;

                public abstract class AbstractIT extends BrowserTestBase {

                    @BeforeEach
                    void setup() {
                        testBench().resizeViewPortTo(1024, 800);
                    }
                }
                """,
                """
                import com.vaadin.testing.unified.UnifiedPage;
                import com.vaadin.testing.unified.UnifiedUITest;
                import com.vaadin.testing.unified.Viewport;

                // TODO unified: @Viewport needs a real browser, so every test of every class that extends this one is skipped on Browserless: to keep them running there, move @Viewport to the tests whose layout depends on the size, or drop it
                @UnifiedUITest
                @Viewport(width = 1024, height = 800)
                public abstract class AbstractIT {

                    void setup(UnifiedPage page) {
                    }
                }
                """));
    }

    @Test
    void theWindowsWidthAndHeightAreReadAsTheViewports() {
        rewriteRun(ViewportRecipesTest::testBench, java(
                """
                import com.vaadin.flow.component.button.testbench.ButtonElement;
                import com.vaadin.testbench.BrowserTest;
                import com.vaadin.testbench.BrowserTestBase;

                class ProfileTest extends BrowserTestBase {

                    @BrowserTest
                    void editsTheProfile() {
                        getDriver().get("http://localhost:8080/profile");
                        if (getDriver().manage().window().getSize().getWidth() < 600
                                || getDriver().manage().window().getSize().getHeight() < 600) {
                            $(ButtonElement.class).withText("Menu").single().click();
                        }
                    }
                }
                """,
                """
                import com.vaadin.testing.unified.RequiresBrowser;
                import com.vaadin.testing.unified.UnifiedPage;
                import com.vaadin.testing.unified.UnifiedUITest;
                import com.vaadin.testing.unified.component.UnifiedButton;
                import org.junit.jupiter.api.Test;

                @UnifiedUITest
                class ProfileTest {

                    @Test
                    @RequiresBrowser
                    void editsTheProfile(UnifiedPage page) {
                        page.navigate("profile");
                        if (page.viewport().width() < 600
                                || page.viewport().height() < 600) {
                            page.find(UnifiedButton.class).withText("Menu").click();
                        }
                    }
                }
                """));
    }

    @Test
    void aDriverStartedWithAWindowSizeGetsAMarkerPointingAtTheRunsViewport() {
        rewriteRun(ViewportRecipesTest::testBench, java(
                """
                import com.vaadin.flow.component.button.testbench.ButtonElement;
                import com.vaadin.testbench.BrowserTest;
                import com.vaadin.testbench.BrowserTestBase;
                import org.junit.jupiter.api.BeforeEach;
                import org.openqa.selenium.chrome.ChromeDriver;
                import org.openqa.selenium.chrome.ChromeOptions;

                class ProfileTest extends BrowserTestBase {

                    @BeforeEach
                    void startTheBrowser() {
                        ChromeOptions options = new ChromeOptions();
                        options.addArguments("--headless=new", "--window-size=1024,768");
                        setDriver(new ChromeDriver(options));
                    }

                    @BrowserTest
                    void editsTheProfile() {
                        getDriver().get("http://localhost:8080/profile");
                        $(ButtonElement.class).withText("Edit").single().click();
                    }
                }
                """,
                """
                import com.vaadin.testing.unified.UnifiedPage;
                import com.vaadin.testing.unified.UnifiedUITest;
                import com.vaadin.testing.unified.component.UnifiedButton;
                import org.junit.jupiter.api.Test;
                import org.openqa.selenium.chrome.ChromeOptions;

                // TODO unified: the browser was started with --window-size=1024,768: tests now run at an exact Viewport, 1280 × 720 unless they have @Viewport; for this size, set vaadin.testing.viewport=1024x768 for the run, or add @Viewport(width = 1024, height = 768)
                @UnifiedUITest
                class ProfileTest {

                    void startTheBrowser(UnifiedPage page) {
                        ChromeOptions options = new ChromeOptions();
                        options.addArguments("--headless=new", "--window-size=1024,768");
                    }

                    @Test
                    void editsTheProfile(UnifiedPage page) {
                        startTheBrowser(page);
                        page.navigate("profile");
                        page.find(UnifiedButton.class).withText("Edit").click();
                    }
                }
                """));
    }

    @Test
    void aPlaywrightViewportSizeBecomesTheClassOrTestViewportOrSetViewportAndTheClassOneSkipsItsTestsOnBrowserless() {
        rewriteRun(ViewportRecipesTest::dramafinder, java(VIEW), java(
                """
                package com.example;

                import org.junit.jupiter.api.BeforeEach;
                import org.junit.jupiter.api.Test;
                import org.vaadin.addons.dramafinder.spring.SpringPlaywrightIT;

                class PeopleOnAPhoneTest extends SpringPlaywrightIT {
                    @BeforeEach
                    void onAPhone() {
                        page.setViewportSize(375, 667);
                    }

                    @Test
                    void opensPeople() {
                        navigate(PeopleView.class);
                        assertAt(PeopleView.class);
                    }
                }
                """,
                """
                package com.example;

                import com.vaadin.testing.unified.UnifiedPage;
                import com.vaadin.testing.unified.Viewport;
                import com.vaadin.testing.unified.spring.UnifiedSpringBootTest;
                import org.junit.jupiter.api.Test;

                import static com.vaadin.testing.unified.assertion.UnifiedAssertions.assertThat;

                // TODO unified: @Viewport needs a real browser, so every test of this class is skipped on Browserless: to keep them running there, move @Viewport to the tests whose layout depends on the size, or drop it
                @UnifiedSpringBootTest
                @Viewport(width = 375, height = 667)
                class PeopleOnAPhoneTest {

                    @Test
                    void opensPeople(UnifiedPage page) {
                        page.navigate(PeopleView.class);
                        assertThat(page).isAt(PeopleView.class);
                    }
                }
                """), java(
                """
                package com.example;

                import org.junit.jupiter.api.Test;
                import org.vaadin.addons.dramafinder.spring.SpringPlaywrightIT;

                class PeopleTest extends SpringPlaywrightIT {
                    @Test
                    void foldsOnAPhone() {
                        page.setViewportSize(1920, 1080);
                        navigate(PeopleView.class);
                        page.setViewportSize(375, 667);
                        assertAt(PeopleView.class);
                    }
                }
                """,
                """
                package com.example;

                import com.vaadin.testing.unified.RequiresBrowser;
                import com.vaadin.testing.unified.UnifiedPage;
                import com.vaadin.testing.unified.Viewport;
                import com.vaadin.testing.unified.spring.UnifiedSpringBootTest;
                import org.junit.jupiter.api.Test;

                import static com.vaadin.testing.unified.assertion.UnifiedAssertions.assertThat;

                @UnifiedSpringBootTest
                class PeopleTest {
                    @Test
                    @Viewport(width = 1920, height = 1080)
                    @RequiresBrowser
                    void foldsOnAPhone(UnifiedPage page) {
                        page.navigate(PeopleView.class);
                        page.setViewport(375, 667);
                        assertThat(page).isAt(PeopleView.class);
                    }
                }
                """));
    }

    @Test
    void aPlaywrightViewportSizeIsReadAsTheViewport() {
        rewriteRun(ViewportRecipesTest::dramafinder, java(VIEW), java(
                """
                package com.example;

                import org.junit.jupiter.api.Test;
                import org.vaadin.addons.dramafinder.spring.SpringPlaywrightIT;

                class PeopleTest extends SpringPlaywrightIT {
                    @Test
                    void opensPeople() {
                        navigate(PeopleView.class);
                        if (page.viewportSize().width < 600 || page.viewportSize().height < 600) {
                            assertAt(PeopleView.class);
                        }
                    }
                }
                """,
                """
                package com.example;

                import com.vaadin.testing.unified.RequiresBrowser;
                import com.vaadin.testing.unified.UnifiedPage;
                import com.vaadin.testing.unified.spring.UnifiedSpringBootTest;
                import org.junit.jupiter.api.Test;

                import static com.vaadin.testing.unified.assertion.UnifiedAssertions.assertThat;

                @UnifiedSpringBootTest
                class PeopleTest {
                    @Test
                    @RequiresBrowser
                    void opensPeople(UnifiedPage page) {
                        page.navigate(PeopleView.class);
                        if (page.viewport().width() < 600 || page.viewport().height() < 600) {
                            assertThat(page).isAt(PeopleView.class);
                        }
                    }
                }
                """));
    }
    @Test
    void aCopiedBaseClassThatOpensItsPagesAtASizeNamesItInTheMarkerOfTheTestsItKeepsFromMigrating() {
        rewriteRun(ViewportRecipesTest::dramafinder, java(VIEW), java(
                """
                package com.example;

                import com.microsoft.playwright.Browser;
                import org.junit.jupiter.api.BeforeEach;
                import org.springframework.boot.test.context.SpringBootTest;
                import org.springframework.boot.test.web.server.LocalServerPort;
                import org.vaadin.addons.dramafinder.AbstractBasePlaywrightIT;

                @SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
                public abstract class SpringPlaywrightIT extends AbstractBasePlaywrightIT {

                    @LocalServerPort
                    private int port;

                    @Override
                    public String getUrl() {
                        return "http://localhost:" + port + "/";
                    }

                    @BeforeEach
                    @Override
                    public void setupTest() throws Exception {
                        page = getBrowser().newContext(new Browser.NewContextOptions().setViewportSize(1920, 1080)).newPage();
                        page.navigate(getUrl() + getView());
                    }
                }
                """), java(
                """
                package com.example;

                import org.junit.jupiter.api.Test;

                class PeopleTest extends SpringPlaywrightIT {
                    @Test
                    void opensPeople() {
                        navigate(PeopleView.class);
                        assertAt(PeopleView.class);
                    }
                }
                """,
                """
                package com.example;

                import org.junit.jupiter.api.Test;

                // TODO unified: not migrated: overrides setupTest() of AbstractBasePlaywrightIT in SpringPlaywrightIT, whose pages open at 1920 × 1080: keep that with @Viewport(width = 1920, height = 1080) on the converted test; convert them by hand, then run the migration again
                class PeopleTest extends SpringPlaywrightIT {
                    @Test
                    void opensPeople() {
                        navigate(PeopleView.class);
                        assertAt(PeopleView.class);
                    }
                }
                """));
    }
}
