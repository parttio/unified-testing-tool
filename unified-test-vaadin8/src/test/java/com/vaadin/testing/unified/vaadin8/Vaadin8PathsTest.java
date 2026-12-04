package com.vaadin.testing.unified.vaadin8;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

/** ADR 0032: the migrated application's paths, converted to the Vaadin 8 application's URLs and back. */
class Vaadin8PathsTest {

    @Test
    void pushStatePathsAreUnchanged() {
        Vaadin8Paths paths = new Vaadin8Paths("http://localhost:8088/", false);
        assertEquals("http://localhost:8088/profile", paths.url("profile"));
        assertEquals("http://localhost:8088/profile", paths.url("/profile"));
        assertEquals("http://localhost:8088/", paths.url(""));
        assertEquals("http://localhost:8088/products/42?tab=2", paths.url("products/42?tab=2"));

        assertEquals("profile", paths.path("http://localhost:8088/profile"));
        assertEquals("products/42", paths.path("http://localhost:8088/products/42/?tab=2"));
        assertEquals("", paths.path("http://localhost:8088/"));
        assertEquals("", paths.path("http://localhost:8088"));
    }

    @Test
    void pushStatePathsAreRelativeToTheBaseUrlsPath() {
        Vaadin8Paths paths = new Vaadin8Paths("http://localhost:8088/app", false);
        assertEquals("http://localhost:8088/app/users", paths.url("users"));
        assertEquals("users", paths.path("http://localhost:8088/app/users"));
        assertEquals("", paths.path("http://localhost:8088/app"));
        assertEquals("", paths.path("http://localhost:8088/app/"));
        // a path outside the application is the page's whole path
        assertEquals("elsewhere", paths.path("http://localhost:8088/elsewhere"));
    }

    @Test
    void fragmentPathsGoAfterTheHashbang() {
        Vaadin8Paths paths = new Vaadin8Paths("http://localhost:8088/fragment", true);
        assertEquals("http://localhost:8088/fragment/#!profile", paths.url("profile"));
        assertEquals("http://localhost:8088/fragment/#!profile", paths.url("/profile"));
        assertEquals("http://localhost:8088/fragment/#!products/42", paths.url("products/42"));
        assertEquals("http://localhost:8088/fragment/", paths.url(""));
        // the query string stays the page's
        assertEquals("http://localhost:8088/fragment/?tab=2#!products/42", paths.url("products/42?tab=2"));
    }

    @Test
    void fragmentPathsAreReadFromTheFragment() {
        Vaadin8Paths paths = new Vaadin8Paths("http://localhost:8088/fragment/", true);
        assertEquals("profile", paths.path("http://localhost:8088/fragment/#!profile"));
        assertEquals("products/42", paths.path("http://localhost:8088/fragment/?tab=2#!products/42/"));
        assertEquals("users", paths.path("http://localhost:8088/fragment/#!users?x=1"));
        assertEquals("café", paths.path("http://localhost:8088/fragment/#!caf%C3%A9"));
        // no view named in the fragment: the root
        assertEquals("", paths.path("http://localhost:8088/fragment/"));
        assertEquals("", paths.path("http://localhost:8088/fragment/#section"));
    }
}
