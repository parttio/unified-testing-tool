package org.vaadin.addons.unified.rewrite;

import static org.assertj.core.api.Assertions.assertThat;
import static org.openrewrite.java.Assertions.java;

import org.junit.jupiter.api.Test;
import org.openrewrite.config.Environment;
import org.openrewrite.java.JavaParser;
import org.openrewrite.test.RecipeSpec;
import org.openrewrite.test.RewriteTest;

/** The dry run that lists every test class a migration would convert or skip, and why (issue #352). */
class FindTestClassesToMigrateTest implements RewriteTest {

    private static final String VIEW = """
            package com.example;

            import com.vaadin.flow.component.Component;
            import com.vaadin.flow.router.Route;

            @Route("people")
            public class PeopleView extends Component {}
            """;

    @Override
    public void defaults(RecipeSpec spec) {
        // found by name on the classpath, as the rewrite Maven and Gradle plugins find it
        spec.recipe(Environment.builder().scanRuntimeClasspath("org.vaadin.addons.unified.rewrite").build()
                        .activateRecipes("org.vaadin.addons.unified.rewrite.FindTestClassesToMigrate"))
                .parser(JavaParser.fromJavaVersion().classpath(JavaParser.runtimeClasspath()));
    }

    @Test
    void aDramafinderClassTheMigrationConvertsIsListedAsMigrating() {
        rewriteRun(spec -> spec.dataTable(FindTestClassesToMigrate.TestClasses.Row.class, rows -> assertThat(rows)
                        .containsExactly(new FindTestClassesToMigrate.TestClasses.Row("com/example/PeopleTest.java",
                                "com.example.PeopleTest", "Dramafinder", "migrates", ""))),
                java(VIEW), java(
                """
                package com.example;

                import org.junit.jupiter.api.Test;
                import org.vaadin.addons.dramafinder.spring.SpringPlaywrightIT;

                class PeopleTest extends SpringPlaywrightIT {
                    @Test
                    void opens() {
                        navigate(PeopleView.class);
                    }
                }
                """,
                """
                package com.example;

                import org.junit.jupiter.api.Test;
                import org.vaadin.addons.dramafinder.spring.SpringPlaywrightIT;

                /*~~(migrates)~~>*/class PeopleTest extends SpringPlaywrightIT {
                    @Test
                    void opens() {
                        navigate(PeopleView.class);
                    }
                }
                """));
    }

    @Test
    void aDramafinderClassTheMigrationSkipsIsListedWithTheMembersThatKeepItFromMigrating() {
        rewriteRun(spec -> spec.dataTable(FindTestClassesToMigrate.TestClasses.Row.class, rows -> assertThat(rows)
                        .containsExactly(new FindTestClassesToMigrate.TestClasses.Row("com/example/PeopleTest.java",
                                "com.example.PeopleTest", "Dramafinder", "skipped",
                                "overrides setupTest() of AbstractBasePlaywrightIT, calls getUrl() of SpringPlaywrightIT"))),
                java(VIEW), java(
                """
                package com.example;

                import org.junit.jupiter.api.Test;
                import org.vaadin.addons.dramafinder.spring.SpringPlaywrightIT;

                class PeopleTest extends SpringPlaywrightIT {
                    @Override
                    public void setupTest() throws Exception {
                        super.setupTest();
                        navigate(PeopleView.class);
                    }

                    @Test
                    void opens() {
                        String base = getUrl();          // not a navigation: still left for a person
                    }
                }
                """,
                """
                package com.example;

                import org.junit.jupiter.api.Test;
                import org.vaadin.addons.dramafinder.spring.SpringPlaywrightIT;

                /*~~(skipped: overrides setupTest() of AbstractBasePlaywrightIT, calls getUrl() of SpringPlaywrightIT)~~>*/class PeopleTest extends SpringPlaywrightIT {
                    @Override
                    public void setupTest() throws Exception {
                        super.setupTest();
                        navigate(PeopleView.class);
                    }

                    @Test
                    void opens() {
                        String base = getUrl();          // not a navigation: still left for a person
                    }
                }
                """));
    }

    @Test
    void aScreenshotExtensionOfACopiedBaseIsListedWithAdviceToRemoveIt() {
        rewriteRun(spec -> spec.dataTable(FindTestClassesToMigrate.TestClasses.Row.class, rows -> assertThat(rows)
                        .containsExactly(new FindTestClassesToMigrate.TestClasses.Row("com/example/PeopleTest.java",
                                "com.example.PeopleTest", "Dramafinder", "skipped",
                                "uses screenshots of SpringPlaywrightIT, which uses the test base; the Unified API writes failure evidence itself: remove it"))),
                java(VIEW), java(
                """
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
                        }
                    };
                }
                """), java(
                """
                package com.example;

                import org.junit.jupiter.api.Test;

                class PeopleTest extends SpringPlaywrightIT {
                    @Test
                    void opens() {
                        navigate(PeopleView.class);
                    }
                }
                """,
                """
                package com.example;

                import org.junit.jupiter.api.Test;

                /*~~(skipped: uses screenshots of SpringPlaywrightIT, which uses the test base; the Unified API writes failure evidence itself: remove it)~~>*/class PeopleTest extends SpringPlaywrightIT {
                    @Test
                    void opens() {
                        navigate(PeopleView.class);
                    }
                }
                """));
    }

    @Test
    void aProjectBaseClassAndItsTestsAreListedAsSkipped() {
        // issue #1005: neither was listed, so the dry run looked complete
        rewriteRun(
                spec -> spec.dataTable(FindTestClassesToMigrate.TestClasses.Row.class, rows -> assertThat(rows)
                        .containsExactlyInAnyOrder(
                        new FindTestClassesToMigrate.TestClasses.Row("com/example/AbstractIT.java",
                                "com.example.AbstractIT", "Dramafinder", "skipped",
                                "a project base class the recipe doesn't migrate"),
                        new FindTestClassesToMigrate.TestClasses.Row("com/example/OrdersIT.java",
                                "com.example.OrdersIT", "Dramafinder", "skipped",
                                "extends AbstractIT, a project base class the recipe doesn't migrate"))),
                java(VIEW),
                java(
                """
                package com.example;

                import org.junit.jupiter.api.BeforeEach;
                import org.vaadin.addons.dramafinder.spring.SpringPlaywrightIT;

                public abstract class AbstractIT extends SpringPlaywrightIT {
                    @BeforeEach
                    void onAPhone() {
                        page.setViewportSize(375, 667);
                    }
                }
                """,
                """
                package com.example;

                import org.junit.jupiter.api.BeforeEach;
                import org.vaadin.addons.dramafinder.spring.SpringPlaywrightIT;

                /*~~(skipped: a project base class the recipe doesn't migrate)~~>*/public abstract class AbstractIT extends SpringPlaywrightIT {
                    @BeforeEach
                    void onAPhone() {
                        page.setViewportSize(375, 667);
                    }
                }
                """),
                java(
                """
                package com.example;

                import org.junit.jupiter.api.Test;

                class OrdersIT extends AbstractIT {
                    @Test
                    void opens() {
                        navigate(PeopleView.class);
                    }
                }
                """,
                """
                package com.example;

                import org.junit.jupiter.api.Test;

                /*~~(skipped: extends AbstractIT, a project base class the recipe doesn't migrate)~~>*/class OrdersIT extends AbstractIT {
                    @Test
                    void opens() {
                        navigate(PeopleView.class);
                    }
                }
                """));
    }

    @Test
    void aTestExtendingAnotherTestIsListedAsSkipped() {
        // issue #1005: only the class extending Dramafinder's base class directly migrates
        rewriteRun(
                spec -> spec.dataTable(FindTestClassesToMigrate.TestClasses.Row.class, rows -> assertThat(rows)
                        .containsExactlyInAnyOrder(
                        new FindTestClassesToMigrate.TestClasses.Row("com/example/PeopleIT.java",
                                "com.example.PeopleIT", "Dramafinder", "migrates",
                                ""),
                        new FindTestClassesToMigrate.TestClasses.Row("com/example/MorePeopleIT.java",
                                "com.example.MorePeopleIT", "Dramafinder", "skipped",
                                "extends PeopleIT, a project test class; the recipe only migrates tests that extend Dramafinder's base class directly"))),
                java(VIEW),
                java(
                """
                package com.example;

                import org.junit.jupiter.api.Test;
                import org.vaadin.addons.dramafinder.spring.SpringPlaywrightIT;

                class PeopleIT extends SpringPlaywrightIT {
                    @Test
                    void opens() {
                        navigate(PeopleView.class);
                    }
                }
                """,
                """
                package com.example;

                import org.junit.jupiter.api.Test;
                import org.vaadin.addons.dramafinder.spring.SpringPlaywrightIT;

                /*~~(migrates)~~>*/class PeopleIT extends SpringPlaywrightIT {
                    @Test
                    void opens() {
                        navigate(PeopleView.class);
                    }
                }
                """),
                java(
                """
                package com.example;

                class MorePeopleIT extends PeopleIT {
                }
                """,
                """
                package com.example;

                /*~~(skipped: extends PeopleIT, a project test class; the recipe only migrates tests that extend Dramafinder's base class directly)~~>*/class MorePeopleIT extends PeopleIT {
                }
                """));
    }

    @Test
    void projectBaseClassesOverACopiedBaseAreListedAsSkippedAndTheCopyIsNot() {
        // issue #1005: a copied SpringPlaywrightIT is a template the recipe handles
        rewriteRun(
                spec -> spec.dataTable(FindTestClassesToMigrate.TestClasses.Row.class, rows -> assertThat(rows)
                        .containsExactlyInAnyOrder(
                        new FindTestClassesToMigrate.TestClasses.Row("com/example/AbstractIT.java",
                                "com.example.AbstractIT", "Dramafinder", "skipped",
                                "a project base class the recipe doesn't migrate"),
                        new FindTestClassesToMigrate.TestClasses.Row("com/example/AbstractPhoneIT.java",
                                "com.example.AbstractPhoneIT", "Dramafinder", "skipped",
                                "extends AbstractIT, a project base class the recipe doesn't migrate"),
                        new FindTestClassesToMigrate.TestClasses.Row("com/example/OrdersIT.java",
                                "com.example.OrdersIT", "Dramafinder", "skipped",
                                "extends AbstractPhoneIT, a project base class the recipe doesn't migrate"))),
                java(VIEW),
                java(
                """
                package com.example;

                import org.springframework.boot.test.context.SpringBootTest;
                import org.vaadin.addons.dramafinder.AbstractBasePlaywrightIT;

                @SpringBootTest
                public abstract class SpringPlaywrightIT extends AbstractBasePlaywrightIT {
                }
                """),
                java(
                """
                package com.example;

                abstract class AbstractIT extends SpringPlaywrightIT {
                }
                """,
                """
                package com.example;

                /*~~(skipped: a project base class the recipe doesn't migrate)~~>*/abstract class AbstractIT extends SpringPlaywrightIT {
                }
                """),
                java(
                """
                package com.example;

                abstract class AbstractPhoneIT extends AbstractIT {
                }
                """,
                """
                package com.example;

                /*~~(skipped: extends AbstractIT, a project base class the recipe doesn't migrate)~~>*/abstract class AbstractPhoneIT extends AbstractIT {
                }
                """),
                java(
                """
                package com.example;

                import org.junit.jupiter.api.Test;

                class OrdersIT extends AbstractPhoneIT {
                    @Test
                    void opens() {
                        navigate(PeopleView.class);
                    }
                }
                """,
                """
                package com.example;

                import org.junit.jupiter.api.Test;

                /*~~(skipped: extends AbstractPhoneIT, a project base class the recipe doesn't migrate)~~>*/class OrdersIT extends AbstractPhoneIT {
                    @Test
                    void opens() {
                        navigate(PeopleView.class);
                    }
                }
                """));
    }

    @Test
    void aBrowserlessClassPassingItselfToAPageObjectIsListedAsSkipped() {
        rewriteRun(spec -> spec.dataTable(FindTestClassesToMigrate.TestClasses.Row.class, rows -> assertThat(rows)
                        .containsExactly(new FindTestClassesToMigrate.TestClasses.Row("LoginTest.java", "LoginTest",
                                "Browserless", "skipped", FindTestClassesToMigrate.PASSES_ITSELF))),
                java(
                        """
                        import com.vaadin.browserless.BrowserlessTest;

                        class LoginPage {
                            LoginPage(BrowserlessTest test) {
                            }
                        }
                        """),
                java(
                        """
                        import com.vaadin.browserless.BrowserlessTest;
                        import org.junit.jupiter.api.Test;

                        class LoginTest extends BrowserlessTest {
                            @Test
                            void logsIn() {
                                new LoginPage(this);
                            }
                        }
                        """,
                        """
                        import com.vaadin.browserless.BrowserlessTest;
                        import org.junit.jupiter.api.Test;

                        /*~~(skipped: passes itself (this) to a page object or helper; run with includePageObjects, or make it take a UnifiedPage)~~>*/class LoginTest extends BrowserlessTest {
                            @Test
                            void logsIn() {
                                new LoginPage(this);
                            }
                        }
                        """));
    }

    @Test
    void aTestBenchClassIsListedAsMigratingAndOtherClassesAreNotListed() {
        rewriteRun(spec -> spec.dataTable(FindTestClassesToMigrate.TestClasses.Row.class, rows -> assertThat(rows)
                        .containsExactly(new FindTestClassesToMigrate.TestClasses.Row("ProfileTest.java", "ProfileTest",
                                "TestBench", "migrates", ""))),
                java(
                        """
                        class Helper {
                        }
                        """),
                java(
                        """
                        import com.vaadin.testbench.BrowserTestBase;

                        class ProfileTest extends BrowserTestBase {
                        }
                        """,
                        """
                        import com.vaadin.testbench.BrowserTestBase;

                        /*~~(migrates)~~>*/class ProfileTest extends BrowserTestBase {
                        }
                        """));
    }

    @Test
    void aTestBenchClassUsingAPageObjectThatStaysTestBenchMigratesPartlyAndListsIt() {
        rewriteRun(spec -> spec.dataTable(FindTestClassesToMigrate.TestClasses.Row.class, rows -> assertThat(rows)
                        .containsExactly(new FindTestClassesToMigrate.TestClasses.Row("LoginIT.java", "LoginIT",
                                "TestBench", "migrates partly", "",
                                "LoginViewElement: stays TestBench (Escape Hatch), a custom element extending "
                                        + "LoginOverlayElement: write a Wrapper (ADR 0003); ProfilePage: converts with "
                                        + "includePageObjects; SettingsPage: stays TestBench (Escape Hatch), uses the "
                                        + "TestBench test for more than lookups a Wrapper expresses"))),
                java(
                        """
                        import com.vaadin.flow.component.login.testbench.LoginOverlayElement;
                        import com.vaadin.testbench.elementsbase.Element;

                        @Element("login-view")
                        public class LoginViewElement extends LoginOverlayElement {
                            public void login(String user, String password) {
                            }
                        }
                        """),
                java(
                        """
                        import com.vaadin.flow.component.button.testbench.ButtonElement;
                        import com.vaadin.testbench.HasElementQuery;

                        class ProfilePage {
                            private final HasElementQuery test;

                            ProfilePage(HasElementQuery test) {
                                this.test = test;
                            }

                            void save() {
                                test.$(ButtonElement.class).withText("Save").single().click();
                            }
                        }
                        """),
                java(
                        """
                        import com.vaadin.testbench.BrowserTestBase;

                        class SettingsPage {
                            private final BrowserTestBase test;

                            SettingsPage(BrowserTestBase test) {
                                this.test = test;
                            }

                            void reload() {
                                test.getDriver().navigate().refresh();
                            }
                        }
                        """),
                java(
                        """
                        import com.vaadin.testbench.BrowserTest;
                        import com.vaadin.testbench.BrowserTestBase;

                        class LoginIT extends BrowserTestBase {
                            @BrowserTest
                            void logsIn() {
                                new SettingsPage(this).reload();
                                new ProfilePage(this).save();
                                $(LoginViewElement.class).single().login("barista", "barista");
                            }
                        }
                        """,
                        """
                        import com.vaadin.testbench.BrowserTest;
                        import com.vaadin.testbench.BrowserTestBase;

                        /*~~(migrates partly: LoginViewElement: stays TestBench (Escape Hatch), a custom element extending LoginOverlayElement: write a Wrapper (ADR 0003); ProfilePage: converts with includePageObjects; SettingsPage: stays TestBench (Escape Hatch), uses the TestBench test for more than lookups a Wrapper expresses)~~>*/class LoginIT extends BrowserTestBase {
                            @BrowserTest
                            void logsIn() {
                                new SettingsPage(this).reload();
                                new ProfilePage(this).save();
                                $(LoginViewElement.class).single().login("barista", "barista");
                            }
                        }
                        """));
    }

    /** Issue #606: Bakery's page objects are in {@code com.vaadin.starter.bakery}, not a package TestBench ships. */
    @Test
    void customElementsInAnApplicationPackageUnderComVaadinAreListed() {
        String loginView = "LoginViewElement: stays TestBench (Escape Hatch), a custom element extending "
                + "LoginOverlayElement: write a Wrapper (ADR 0003)";
        rewriteRun(spec -> spec.dataTable(FindTestClassesToMigrate.TestClasses.Row.class, rows -> assertThat(rows)
                        .containsExactlyInAnyOrder(
                                new FindTestClassesToMigrate.TestClasses.Row("com/vaadin/starter/bakery/testbench/AbstractIT.java",
                                        "com.vaadin.starter.bakery.testbench.AbstractIT", "TestBench", "migrates partly", "",
                                        loginView),
                                new FindTestClassesToMigrate.TestClasses.Row("com/vaadin/starter/bakery/testbench/LoginIT.java",
                                        "com.vaadin.starter.bakery.testbench.LoginIT", "TestBench", "migrates partly", "",
                                        loginView),
                                new FindTestClassesToMigrate.TestClasses.Row("com/vaadin/starter/bakery/testbench/StorefrontIT.java",
                                        "com.vaadin.starter.bakery.testbench.StorefrontIT", "TestBench", "migrates partly", "",
                                        "OrderCardElement: stays TestBench (Escape Hatch), a custom element extending "
                                                + "DivElement: write a Wrapper (ADR 0003); StorefrontViewElement: stays "
                                                + "TestBench (Escape Hatch), a custom element extending TestBenchElement: "
                                                + "write a Wrapper (ADR 0003)"))),
                java("""
                        package com.vaadin.starter.bakery.testbench;

                        import com.vaadin.flow.component.login.testbench.LoginOverlayElement;
                        import com.vaadin.testbench.elementsbase.Element;

                        @Element("login-view")
                        public class LoginViewElement extends LoginOverlayElement {
                            public void login(String user, String password) {
                            }
                        }
                        """),
                java("""
                        package com.vaadin.starter.bakery.testbench;

                        import com.vaadin.flow.component.html.testbench.DivElement;
                        import com.vaadin.testbench.elementsbase.Element;

                        @Element("order-card")
                        public class OrderCardElement extends DivElement {
                        }
                        """),
                java("""
                        package com.vaadin.starter.bakery.testbench;

                        import com.vaadin.testbench.TestBenchElement;
                        import com.vaadin.testbench.elementsbase.Element;

                        @Element("storefront-view")
                        public class StorefrontViewElement extends TestBenchElement {
                            public OrderCardElement getOrderCard(int index) {
                                return $(OrderCardElement.class).get(index);
                            }
                        }
                        """),
                java("""
                        package com.vaadin.starter.bakery.testbench;

                        import com.vaadin.testbench.BrowserTestBase;

                        public abstract class AbstractIT extends BrowserTestBase {

                            protected LoginViewElement openLoginView() {
                                return $(LoginViewElement.class).waitForFirst();
                            }
                        }
                        """, spec -> spec.after(after -> after)),
                java("""
                        package com.vaadin.starter.bakery.testbench;

                        import com.vaadin.testbench.BrowserTest;

                        public class LoginIT extends AbstractIT {

                            @BrowserTest
                            void logsIn() {
                                openLoginView().login("barista", "barista");
                            }
                        }
                        """, spec -> spec.after(after -> after)),
                java("""
                        package com.vaadin.starter.bakery.testbench;

                        import com.vaadin.testbench.BrowserTest;

                        public class StorefrontIT extends AbstractIT {

                            @BrowserTest
                            void opensAnOrder() {
                                StorefrontViewElement storefront = $(StorefrontViewElement.class).first();
                                storefront.getOrderCard(0).click();
                            }
                        }
                        """, spec -> spec.after(after -> after)));
    }

    @Test
    void aTestBenchClassUsingOnlyPageObjectsThatConvertMigrates() {
        rewriteRun(spec -> spec.dataTable(FindTestClassesToMigrate.TestClasses.Row.class, rows -> assertThat(rows)
                        .containsExactly(new FindTestClassesToMigrate.TestClasses.Row("ProfileIT.java", "ProfileIT",
                                "TestBench", "migrates", "", "ProfilePage: converts with includePageObjects"))),
                java(
                        """
                        import com.vaadin.flow.component.button.testbench.ButtonElement;
                        import com.vaadin.testbench.HasElementQuery;

                        class ProfilePage {
                            private final HasElementQuery test;

                            ProfilePage(HasElementQuery test) {
                                this.test = test;
                            }

                            void save() {
                                test.$(ButtonElement.class).withText("Save").single().click();
                            }
                        }
                        """),
                java(
                        """
                        import com.vaadin.testbench.BrowserTest;
                        import com.vaadin.testbench.BrowserTestBase;

                        class ProfileIT extends BrowserTestBase {
                            @BrowserTest
                            void saves() {
                                new ProfilePage(this).save();
                            }
                        }
                        """,
                        """
                        import com.vaadin.testbench.BrowserTest;
                        import com.vaadin.testbench.BrowserTestBase;

                        /*~~(migrates: ProfilePage: converts with includePageObjects)~~>*/class ProfileIT extends BrowserTestBase {
                            @BrowserTest
                            void saves() {
                                new ProfilePage(this).save();
                            }
                        }
                        """));
    }

    @Test
    void aSpringBootAppsTestBenchClassWithoutSpringBootTestNamesTheAnnotationItGetsAndTheOption() {
        rewriteRun(spec -> spec.dataTable(FindTestClassesToMigrate.TestClasses.Row.class, rows -> assertThat(rows)
                        .containsExactlyInAnyOrder(
                                new FindTestClassesToMigrate.TestClasses.Row("com/example/AbstractIT.java",
                                        "com.example.AbstractIT", "TestBench", "migrates", "", "",
                                        FindTestClassesToMigrate.SPRING_BOOT_TEST),
                                new FindTestClassesToMigrate.TestClasses.Row("com/example/UsersIT.java",
                                        "com.example.UsersIT", "TestBench", "migrates", ""))),
                java("""
                        package org.springframework.boot.autoconfigure;

                        public @interface SpringBootApplication {}
                        """),
                java("""
                        package com.example;

                        import org.springframework.boot.autoconfigure.SpringBootApplication;

                        @SpringBootApplication
                        public class Application {}
                        """),
                java("""
                        package com.example;

                        import com.vaadin.testbench.BrowserTestBase;

                        public abstract class AbstractIT extends BrowserTestBase {
                        }
                        """,
                        """
                        package com.example;

                        import com.vaadin.testbench.BrowserTestBase;

                        /*~~(migrates: %s)~~>*/public abstract class AbstractIT extends BrowserTestBase {
                        }
                        """.formatted(FindTestClassesToMigrate.SPRING_BOOT_TEST)),
                java("""
                        package com.example;

                        import com.vaadin.testbench.BrowserTest;

                        class UsersIT extends AbstractIT {
                            @BrowserTest
                            void opensUsers() {
                            }
                        }
                        """,
                        """
                        package com.example;

                        import com.vaadin.testbench.BrowserTest;

                        /*~~(migrates)~~>*/class UsersIT extends AbstractIT {
                            @BrowserTest
                            void opensUsers() {
                            }
                        }
                        """));
    }
}
