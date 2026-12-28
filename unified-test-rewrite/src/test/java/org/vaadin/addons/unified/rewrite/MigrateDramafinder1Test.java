package org.vaadin.addons.unified.rewrite;

import static org.openrewrite.java.Assertions.java;
import static org.openrewrite.maven.Assertions.pomXml;

import org.junit.jupiter.api.Test;
import org.openrewrite.java.JavaParser;
import org.openrewrite.test.RecipeSpec;
import org.openrewrite.test.RewriteTest;

/**
 * Dramafinder 1.x sources (ADR 0006): the version comes from the build, 1.x lookups keep matching a substring, and
 * a project's copy of {@code SpringPlaywrightIT} goes once nothing extends it. The sources are attributed against
 * Dramafinder 2.x, which has the same names.
 */
class MigrateDramafinder1Test implements RewriteTest {

    private static final String UNIFIED_VERSION = System.getProperty("unified.version");

    private static final String COPIED_BASE = """
            package com.example;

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

                protected void loginAsAdmin() {
                }
            }
            """;

    private static final String TEST = """
            package com.example;

            import org.junit.jupiter.api.Test;
            import org.vaadin.addons.dramafinder.element.ButtonElement;

            class PeopleTest extends SpringPlaywrightIT {
                @Test
                void saves() {
                    ButtonElement.getByText(page, "Save").click();
                }
            }
            """;

    @Override
    public void defaults(RecipeSpec spec) {
        spec.recipe(new MigrateDramafinderToUnified())
                .parser(JavaParser.fromJavaVersion().classpath(JavaParser.runtimeClasspath()));
    }

    private static String pom(String dramafinderVersion) {
        String dependency = dramafinderVersion == null ? """
                        <dependency>
                            <groupId>org.vaadin.addons</groupId>
                            <artifactId>unified-test-playwright</artifactId>
                            <scope>test</scope>
                        </dependency>
                """ : """
                        <dependency>
                            <groupId>org.vaadin.addons</groupId>
                            <artifactId>dramafinder</artifactId>
                            <version>%s</version>
                            <scope>test</scope>
                        </dependency>
                """.formatted(dramafinderVersion);
        String bom = dramafinderVersion != null ? "" : "\n" + String.join("\n",
                "            <dependency>",
                "                <groupId>org.vaadin.addons</groupId>",
                "                <artifactId>unified-test-bom</artifactId>",
                "                <version>" + UNIFIED_VERSION + "</version>",
                "                <type>pom</type>",
                "                <scope>import</scope>",
                "            </dependency>");
        return """
                <project>
                    <modelVersion>4.0.0</modelVersion>
                    <groupId>com.example</groupId>
                    <artifactId>app</artifactId>
                    <version>1.0</version>
                    <dependencyManagement>
                        <dependencies>
                            <dependency>
                                <groupId>com.vaadin</groupId>
                                <artifactId>vaadin-bom</artifactId>
                                <version>25.3.5</version>
                                <type>pom</type>
                                <scope>import</scope>
                            </dependency>%s
                        </dependencies>
                    </dependencyManagement>
                    <dependencies>
                %s    </dependencies>
                </project>
                """.formatted(bom, dependency);
    }

    @Test
    void a1xBuildKeepsSubstringLookupsAndTheUnusedCopiedBaseGoes() {
        rewriteRun(
                pomXml(pom("1.2.4"), pom(null)),
                java(COPIED_BASE, (String) null),
                java(TEST, """
                        package com.example;

                        import com.vaadin.testing.unified.UnifiedPage;
                        import com.vaadin.testing.unified.component.UnifiedButton;
                        import com.vaadin.testing.unified.spring.UnifiedSpringBootTest;
                        import org.junit.jupiter.api.Test;

                        @UnifiedSpringBootTest
                        class PeopleTest {
                            @Test
                            void saves(UnifiedPage page) {
                                page.navigate("");
                                // TODO unified: was 1.x getByText(..), a case-insensitive substring and first match; tighten it to withText(..) once the test passes
                                page.find(UnifiedButton.class).withTextContaining("Save").click();
                            }
                        }
                        """),
                InstalledSkill.files());
    }

    @Test
    void a2xBuildConvertsLookupsExactly() {
        rewriteRun(
                pomXml(pom("2.0.2"), pom(null)),
                java(COPIED_BASE, (String) null),
                java(TEST, """
                        package com.example;

                        import com.vaadin.testing.unified.UnifiedPage;
                        import com.vaadin.testing.unified.component.UnifiedButton;
                        import com.vaadin.testing.unified.spring.UnifiedSpringBootTest;
                        import org.junit.jupiter.api.Test;

                        @UnifiedSpringBootTest
                        class PeopleTest {
                            @Test
                            void saves(UnifiedPage page) {
                                page.navigate("");
                                page.find(UnifiedButton.class).withText("Save").click();
                            }
                        }
                        """),
                InstalledSkill.files());
    }

    @Test
    void theCopiedBasesClassAnnotationsMoveToEachTest() {
        rewriteRun(
                pomXml(pom("2.0.2"), pom(null)),
                java("""
                        package com.example.config;

                        public class TestAiConfig {
                        }
                        """),
                java("""
                        package com.example;

                        import com.example.config.TestAiConfig;
                        import org.springframework.boot.test.context.SpringBootTest;
                        import org.springframework.context.annotation.Import;
                        import org.springframework.test.context.ActiveProfiles;
                        import org.vaadin.addons.dramafinder.AbstractBasePlaywrightIT;

                        @SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = "a=b")
                        @ActiveProfiles("it")
                        @Import(TestAiConfig.class)
                        public abstract class SpringPlaywrightIT extends AbstractBasePlaywrightIT {
                        }
                        """, (String) null),
                java(TEST, """
                        package com.example;

                        import com.example.config.TestAiConfig;
                        import com.vaadin.testing.unified.UnifiedPage;
                        import com.vaadin.testing.unified.component.UnifiedButton;
                        import com.vaadin.testing.unified.spring.UnifiedSpringBootTest;
                        import org.junit.jupiter.api.Test;
                        import org.springframework.context.annotation.Import;
                        import org.springframework.test.context.ActiveProfiles;

                        @UnifiedSpringBootTest(properties = "a=b")
                        @ActiveProfiles("it")
                        @Import(TestAiConfig.class)
                        class PeopleTest {
                            @Test
                            void saves(UnifiedPage page) {
                                page.navigate("");
                                page.find(UnifiedButton.class).withText("Save").click();
                            }
                        }
                        """),
                InstalledSkill.files());
    }

    @Test
    void aCopiedBaseOutsideTheSourcesLeavesAMarker() {
        rewriteRun(
                // the copy is on the classpath only; the whole test classpath and a source stub together break javac
                spec -> spec.parser(JavaParser.fromJavaVersion().classpath("dramafinder", "playwright",
                        "junit-jupiter-api", "spring-boot-test", "spring-test", "spring-context").dependsOn("""
                        package com.example;

                        import org.springframework.boot.test.context.SpringBootTest;
                        import org.springframework.test.context.ActiveProfiles;
                        import org.vaadin.addons.dramafinder.AbstractBasePlaywrightIT;

                        @SpringBootTest
                        @ActiveProfiles("it")
                        public abstract class SpringPlaywrightIT extends AbstractBasePlaywrightIT {
                        }
                        """)),
                pomXml(pom("2.0.2"), pom(null)),
                java(TEST, """
                        package com.example;

                        import com.vaadin.testing.unified.UnifiedPage;
                        import com.vaadin.testing.unified.component.UnifiedButton;
                        import com.vaadin.testing.unified.spring.UnifiedSpringBootTest;
                        import org.junit.jupiter.api.Test;

                        // TODO unified: extended com.example.SpringPlaywrightIT, whose source the recipe didn't see: copy its class annotations here (@SpringBootTest attributes, @ActiveProfiles), with their arguments
                        @UnifiedSpringBootTest
                        class PeopleTest {
                            @Test
                            void saves(UnifiedPage page) {
                                page.navigate("");
                                page.find(UnifiedButton.class).withText("Save").click();
                            }
                        }
                        """),
                InstalledSkill.files());
    }

    @Test
    void theCopiedBasesFieldsLifecycleAndHelpersMoveIntoEachTestAndTheCopyGoes() {
        rewriteRun(
                pomXml(pom("2.0.2"), pom(null)),
                java("""
                        package com.example.ai;

                        public class TestChatModel {
                            public void reset() {
                            }

                            public void reply(String text) {
                            }
                        }
                        """),
                java("""
                        package com.example;

                        import com.example.ai.TestChatModel;
                        import org.junit.jupiter.api.BeforeEach;
                        import org.springframework.beans.factory.annotation.Autowired;
                        import org.springframework.boot.test.context.SpringBootTest;
                        import org.springframework.boot.test.web.server.LocalServerPort;
                        import org.vaadin.addons.dramafinder.AbstractBasePlaywrightIT;
                        import org.vaadin.addons.dramafinder.element.ButtonElement;

                        @SpringBootTest
                        public abstract class SpringPlaywrightIT extends AbstractBasePlaywrightIT {
                            @LocalServerPort
                            private int port;

                            @Autowired
                            protected TestChatModel chatModel;

                            @Override
                            public String getUrl() {
                                return "http://localhost:" + port + "/";
                            }

                            @BeforeEach
                            void resetChatModel() {
                                chatModel.reset();
                            }

                            protected void clickSave() {
                                ButtonElement.getByText(page, "Save").click();
                            }

                            protected void unused() {
                            }
                        }
                        """, (String) null),
                java("""
                        package com.example;

                        import org.junit.jupiter.api.Test;

                        class ChatTest extends SpringPlaywrightIT {
                            @Test
                            void answers() {
                                chatModel.reply("Pancakes");
                                clickSave();
                            }
                        }
                        """, """
                        package com.example;

                        import com.example.ai.TestChatModel;
                        import com.vaadin.testing.unified.UnifiedPage;
                        import com.vaadin.testing.unified.component.UnifiedButton;
                        import com.vaadin.testing.unified.spring.UnifiedSpringBootTest;
                        import org.junit.jupiter.api.BeforeEach;
                        import org.junit.jupiter.api.Test;
                        import org.springframework.beans.factory.annotation.Autowired;

                        @UnifiedSpringBootTest
                        class ChatTest {

                            @Autowired
                            protected TestChatModel chatModel;

                            @BeforeEach
                            void resetChatModel() {
                                chatModel.reset();
                            }

                            protected void clickSave(UnifiedPage page) {
                                page.find(UnifiedButton.class).withText("Save").click();
                            }

                            @Test
                            void answers(UnifiedPage page) {
                                page.navigate("");
                                chatModel.reply("Pancakes");
                                clickSave(page);
                            }
                        }
                        """),
                InstalledSkill.files());
    }

    @Test
    void aCopiedBasesHelperPassedAsAMethodReferenceMovesIntoTheTest() {
        rewriteRun(
                pomXml(pom("2.0.2"), pom(null)),
                java("""
                        package com.example;

                        import org.springframework.boot.test.context.SpringBootTest;
                        import org.vaadin.addons.dramafinder.AbstractBasePlaywrightIT;
                        import org.vaadin.addons.dramafinder.element.ButtonElement;

                        @SpringBootTest
                        public abstract class SpringPlaywrightIT extends AbstractBasePlaywrightIT {
                            @Override
                            public String getUrl() {
                                return "http://localhost:8080/";
                            }

                            protected void clickSave() {
                                ButtonElement.getByText(page, "Save").click();
                            }

                            protected void clickButton(String text) {
                                ButtonElement.getByText(page, text).click();
                            }
                        }
                        """, (String) null),
                java("""
                        package com.example;

                        import org.junit.jupiter.api.Test;

                        class SaveTest extends SpringPlaywrightIT {
                            @Test
                            void saves() {
                                Runnable save = this::clickSave;
                                save.run();
                                SaveTest.this.clickButton("Close");
                            }

                            @Test
                            void savesThroughAHelper() {
                                save();
                            }

                            private void save() {
                                Runnable save = this::clickSave;
                                save.run();
                            }
                        }
                        """, """
                        package com.example;

                        import com.vaadin.testing.unified.UnifiedPage;
                        import com.vaadin.testing.unified.component.UnifiedButton;
                        import com.vaadin.testing.unified.spring.UnifiedSpringBootTest;
                        import org.junit.jupiter.api.Test;

                        @UnifiedSpringBootTest
                        class SaveTest {

                            protected void clickSave(UnifiedPage page) {
                                page.find(UnifiedButton.class).withText("Save").click();
                            }

                            protected void clickButton(UnifiedPage page, String text) {
                                page.find(UnifiedButton.class).withText(text).click();
                            }

                            @Test
                            void saves(UnifiedPage page) {
                                page.navigate("");
                                Runnable save = () -> this.clickSave(page);
                                save.run();
                                SaveTest.this.clickButton(page, "Close");
                            }

                            @Test
                            void savesThroughAHelper(UnifiedPage page) {
                                page.navigate("");
                                save(page);
                            }

                            private void save(UnifiedPage page) {
                                Runnable save = () -> this.clickSave(page);
                                save.run();
                            }
                        }
                        """),
                InstalledSkill.files());
    }

    @Test
    void aCopiedBaseATestStillExtendsStays() {
        rewriteRun(
                pomXml(pom("1.2.4"), pom(null)),
                java("""
                        package com.example;

                        import org.springframework.boot.test.context.SpringBootTest;
                        import org.vaadin.addons.dramafinder.AbstractBasePlaywrightIT;

                        @SpringBootTest
                        public abstract class SpringPlaywrightIT extends AbstractBasePlaywrightIT {
                            protected void loginAsAdmin() {
                                getBrowser();
                            }
                        }
                        """),
                java("""
                        package com.example;

                        import org.junit.jupiter.api.Test;

                        class AdminTest extends SpringPlaywrightIT {
                            @Test
                            void opensAsAdmin() {
                                loginAsAdmin();
                            }
                        }
                        """, """
                        package com.example;

                        import org.junit.jupiter.api.Test;

                        // TODO unified: not migrated: calls getBrowser() of AbstractBasePlaywrightIT in loginAsAdmin() of SpringPlaywrightIT; convert them by hand, then run the migration again
                        class AdminTest extends SpringPlaywrightIT {
                            @Test
                            void opensAsAdmin() {
                                loginAsAdmin();
                            }
                        }
                        """),
                InstalledSkill.files());
    }

    @Test
    void aScreenshotExtensionOfTheCopyKeepsItsTestsAndSaysToRemoveIt() {
        rewriteRun(
                pomXml(pom("2.0.2"), pom(null)),
                java("""
                        package com.example;

                        import org.junit.jupiter.api.extension.ExtensionContext;
                        import org.junit.jupiter.api.extension.RegisterExtension;
                        import org.junit.jupiter.api.extension.TestWatcher;
                        import org.springframework.boot.test.context.SpringBootTest;
                        import org.vaadin.addons.dramafinder.AbstractBasePlaywrightIT;

                        @SpringBootTest
                        public abstract class SpringPlaywrightIT extends AbstractBasePlaywrightIT {
                            @RegisterExtension
                            TestWatcher screenshots = new TestWatcher() {
                                @Override
                                public void testFailed(ExtensionContext context, Throwable cause) {
                                    page.screenshot();
                                    page.context().tracing().stop();
                                }
                            };
                        }
                        """),
                java(TEST, """
                        package com.example;

                        import org.junit.jupiter.api.Test;
                        import org.vaadin.addons.dramafinder.element.ButtonElement;

                        // TODO unified: not migrated: uses screenshots of SpringPlaywrightIT, which uses the test base; the Unified API writes failure evidence itself: remove it; convert them by hand, then run the migration again
                        class PeopleTest extends SpringPlaywrightIT {
                            @Test
                            void saves() {
                                ButtonElement.getByText(page, "Save").click();
                            }
                        }
                        """),
                InstalledSkill.files());
    }

    @Test
    void anExtensionOfTheCopyUsingThePageForMoreThanEvidenceKeepsItsTestsAndSaysWhy() {
        rewriteRun(
                pomXml(pom("2.0.2"), pom(null)),
                java("""
                        package com.example;

                        import org.junit.jupiter.api.extension.ExtensionContext;
                        import org.junit.jupiter.api.extension.RegisterExtension;
                        import org.junit.jupiter.api.extension.TestWatcher;
                        import org.springframework.boot.test.context.SpringBootTest;
                        import org.vaadin.addons.dramafinder.AbstractBasePlaywrightIT;

                        @SpringBootTest
                        public abstract class SpringPlaywrightIT extends AbstractBasePlaywrightIT {
                            @RegisterExtension
                            TestWatcher screenshots = new TestWatcher() {
                                @Override
                                public void testFailed(ExtensionContext context, Throwable cause) {
                                    page.screenshot();
                                    System.out.println(page.content());
                                }
                            };
                        }
                        """),
                java(TEST, """
                        package com.example;

                        import org.junit.jupiter.api.Test;
                        import org.vaadin.addons.dramafinder.element.ButtonElement;

                        // TODO unified: not migrated: uses screenshots of SpringPlaywrightIT, which uses the test base; convert them by hand, then run the migration again
                        class PeopleTest extends SpringPlaywrightIT {
                            @Test
                            void saves() {
                                ButtonElement.getByText(page, "Save").click();
                            }
                        }
                        """),
                InstalledSkill.files());
    }
}
