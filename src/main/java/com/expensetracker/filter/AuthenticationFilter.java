package com.expensetracker.filter;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.Set;

/**
 * Enforces session-based authentication on all protected routes.
 * Unauthenticated requests are redirected to /login.
 */
@WebFilter("/*")
public class AuthenticationFilter implements Filter {

    private static final Set<String> PUBLIC_PATHS = Set.of(
        "/login",
        "/register",
        "/health"
    );

    @Override
    public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) servletRequest;
        HttpServletResponse resp = (HttpServletResponse) servletResponse;

        String contextPath = req.getContextPath();
        String path = req.getRequestURI().substring(contextPath.length());

        HttpSession session = req.getSession(false);
        boolean isAuthenticated = session != null && session.getAttribute("userId") != null;

        // Root path redirects based on authentication state
        if ("/".equals(path) || path.isEmpty() || "/index.jsp".equals(path)) {
            resp.sendRedirect(contextPath + (isAuthenticated ? "/dashboard" : "/login"));
            return;
        }

        // Allow public endpoints and static assets
        if (PUBLIC_PATHS.contains(path) || path.startsWith("/assets/")) {
            chain.doFilter(req, resp);
            return;
        }

        // Prevent browser caching of protected pages (important after logout)
        resp.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        resp.setHeader("Pragma", "no-cache");
        resp.setDateHeader("Expires", 0);

        if (!isAuthenticated) {
            resp.sendRedirect(contextPath + "/login");
            return;
        }

        chain.doFilter(req, resp);
    }
}
