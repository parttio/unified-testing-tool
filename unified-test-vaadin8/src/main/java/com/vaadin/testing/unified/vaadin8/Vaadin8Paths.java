package com.vaadin.testing.unified.vaadin8;

import java.net.URI;

/**
 * The path conversion of ADR 0032: a Parity Check suite names the migrated application's paths, and the Vaadin 8
 * Testing Tool converts each to the old application's URL. With push-state navigation ({@code @PushStateNavigation})
 * a path is unchanged; with fragment navigation ({@code vaadin.testing.vaadin8.fragment-navigation=true}) it goes
 * after {@code #!}: {@code profile} opens {@code <base>/#!profile}, and the page's path is read from the fragment.
 *
 * @param baseUrl the old application's Base URL, without a trailing {@code /}
 * @param fragments whether the old application navigates with {@code #!} fragments
 */
record Vaadin8Paths(String baseUrl, boolean fragments) {

    /** The setting that turns fragment navigation on. */
    static final String FRAGMENT_NAVIGATION = "vaadin.testing.vaadin8.fragment-navigation";

    private static final String HASHBANG = "#!";

    Vaadin8Paths {
        while (baseUrl.endsWith("/")) {
            baseUrl = baseUrl.substring(0, baseUrl.length() - 1);
        }
    }

    /** The URL that opens {@code path}, a path of the migrated application, with or without a leading {@code /}. */
    String url(String path) {
        String p = path.replaceFirst("^/+", "");
        if (!fragments) {
            return baseUrl + "/" + p;
        }
        // a query string stays the page's: <base>/?q=1#!profile
        int query = p.indexOf('?');
        String route = query < 0 ? p : p.substring(0, query);
        String search = query < 0 ? "" : p.substring(query);
        return baseUrl + "/" + search + (route.isEmpty() ? "" : HASHBANG + route);
    }

    /**
     * The page's path as the migrated application would have it, from the browser's URL: without a leading or
     * trailing {@code /} and the query string, relative to the Base URL. With fragment navigation, the fragment
     * after {@code #!}, or {@code ""} without one.
     */
    String path(String currentUrl) {
        URI uri = URI.create(currentUrl);
        String path;
        if (fragments) {
            String fragment = uri.getRawFragment();
            path = fragment == null || !fragment.startsWith("!") ? "" : decode(fragment.substring(1));
            int query = path.indexOf('?');
            if (query >= 0) {
                path = path.substring(0, query);
            }
        } else {
            path = uri.getRawPath() == null ? "" : decode(uri.getRawPath());
            String basePath = URI.create(baseUrl).getRawPath();
            if (basePath != null && !basePath.isEmpty()) {
                String base = decode(basePath);
                if (path.equals(base)) {
                    path = "";
                } else if (path.startsWith(base + "/")) {
                    path = path.substring(base.length());
                }
            }
        }
        return path.replaceAll("^/+", "").replaceAll("/+$", "");
    }

    private static String decode(String raw) {
        return java.net.URLDecoder.decode(raw.replace("+", "%2B"), java.nio.charset.StandardCharsets.UTF_8);
    }
}
