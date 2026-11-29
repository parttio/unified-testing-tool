package com.vaadin.testing.unified.spring;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.page.WindowSize;
import com.vaadin.flow.server.VaadinSession;
import com.vaadin.testing.unified.internal.HeardViewport;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.Collections;
import org.springframework.core.Ordered;

/**
 * Test-only endpoint {@value #PATH}{@code ?ui=<id>}: the window size the server last heard for the caller's UI,
 * {@code 768x1024}, from Flow's {@code Page.windowSizeSignal()}. Every UI keeps it from its start and updates it
 * with each window resize Flow sends. {@code UnifiedPage.setViewport} waits until it is the new size (#760). It
 * answers only about the caller's own Vaadin session, and 404 when it doesn't know.
 */
final class WindowSizeFilter implements Filter, Ordered {

    static final String PATH = HeardViewport.PATH;

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest http = (HttpServletRequest) request;
        String path = http.getRequestURI().substring(http.getContextPath().length());
        if (!PATH.equals(path)) {
            chain.doFilter(request, response);
            return;
        }
        HttpServletResponse out = (HttpServletResponse) response;
        int uiId;
        try {
            uiId = Integer.parseInt(http.getParameter("ui"));
        } catch (NumberFormatException e) {
            out.sendError(HttpServletResponse.SC_BAD_REQUEST, "ui=<UI id> expected");
            return;
        }
        WindowSize size = heard(http.getSession(false), uiId);
        if (size == null || size.width() < 1 || size.height() < 1) {
            out.sendError(HttpServletResponse.SC_NOT_FOUND, "No window size heard for UI " + uiId);
            return;
        }
        out.setContentType("text/plain");
        out.getWriter().write(HeardViewport.answer(size.width(), size.height()));
    }

    private static WindowSize heard(HttpSession httpSession, int uiId) {
        if (httpSession == null) {
            return null;
        }
        for (String attribute : Collections.list(httpSession.getAttributeNames())) {
            if (!(httpSession.getAttribute(attribute) instanceof VaadinSession session)) {
                continue;
            }
            session.lock();
            try {
                UI ui = session.getUIById(uiId);
                if (ui != null) {
                    return ui.getPage().windowSizeSignal().peek();
                }
            } finally {
                session.unlock();
            }
        }
        return null;
    }

    @Override
    public int getOrder() {
        return Ordered.HIGHEST_PRECEDENCE;
    }
}
