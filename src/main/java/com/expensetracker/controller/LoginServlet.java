package com.expensetracker.controller;

import com.expensetracker.model.User;
import com.expensetracker.service.AuthService;
import com.expensetracker.service.AuthService.AuthResult;
import com.expensetracker.util.CsrfUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

/**
 * Handles user login (GET displays form, POST authenticates and establishes session).
 */
@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    private static final int DEFAULT_SESSION_TIMEOUT_SECONDS = 30 * 60;       // 30 minutes
    private static final int REMEMBER_ME_TIMEOUT_SECONDS = 7 * 24 * 60 * 60;  // 7 days

    private final AuthService authService = new AuthService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        HttpSession existingSession = req.getSession(false);
        if (existingSession != null && existingSession.getAttribute("userId") != null) {
            resp.sendRedirect(req.getContextPath() + "/dashboard");
            return;
        }

        if (existingSession != null) {
            Object flashSuccess = existingSession.getAttribute("flashSuccess");
            if (flashSuccess != null) {
                req.setAttribute("success", flashSuccess.toString());
                existingSession.removeAttribute("flashSuccess");
            }
        }

        if ("true".equals(req.getParameter("loggedOut"))) {
            req.setAttribute("success", "You have been signed out safely.");
        }

        CsrfUtil.getOrCreateToken(req);
        req.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");

        if (!CsrfUtil.isValid(req)) {
            req.setAttribute("error", "Invalid or expired form submission. Please try again.");
            CsrfUtil.getOrCreateToken(req);
            req.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(req, resp);
            return;
        }

        String email = req.getParameter("email");
        String password = req.getParameter("password");
        boolean rememberMe = "on".equals(req.getParameter("rememberMe"));

        AuthResult result = authService.login(email, password);
        if (result.isSuccess()) {
            // Invalidate any pre-login session to prevent session fixation
            HttpSession oldSession = req.getSession(false);
            if (oldSession != null) {
                oldSession.invalidate();
            }

            HttpSession newSession = req.getSession(true);
            User user = result.getUser();
            newSession.setAttribute("userId", user.getId());
            newSession.setAttribute("userFullName", user.getFullName());
            newSession.setAttribute("userEmail", user.getEmail());
            newSession.setMaxInactiveInterval(
                rememberMe ? REMEMBER_ME_TIMEOUT_SECONDS : DEFAULT_SESSION_TIMEOUT_SECONDS
            );
            CsrfUtil.rotateToken(newSession);

            resp.sendRedirect(req.getContextPath() + "/dashboard");
            return;
        }

        req.setAttribute("error", result.getErrorMessage());
        req.setAttribute("email", email != null ? email.trim() : "");
        CsrfUtil.getOrCreateToken(req);
        req.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(req, resp);
    }
}
