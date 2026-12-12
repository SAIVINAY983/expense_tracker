package com.expensetracker.controller;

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
 * Handles user registration (GET displays form, POST validates and creates account).
 */
@WebServlet("/register")
public class RegisterServlet extends HttpServlet {

    private final AuthService authService = new AuthService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        if (session != null && session.getAttribute("userId") != null) {
            resp.sendRedirect(req.getContextPath() + "/dashboard");
            return;
        }

        CsrfUtil.getOrCreateToken(req);
        req.getRequestDispatcher("/WEB-INF/views/register.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");

        if (!CsrfUtil.isValid(req)) {
            req.setAttribute("error", "Invalid or expired form submission. Please try again.");
            CsrfUtil.getOrCreateToken(req);
            req.getRequestDispatcher("/WEB-INF/views/register.jsp").forward(req, resp);
            return;
        }

        String fullName = req.getParameter("fullName");
        String email = req.getParameter("email");
        String password = req.getParameter("password");
        String confirmPassword = req.getParameter("confirmPassword");

        AuthResult result = authService.register(fullName, email, password, confirmPassword);
        if (result.isSuccess()) {
            HttpSession session = req.getSession(true);
            session.setAttribute("flashSuccess", "Account created successfully! Please sign in.");
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        // Preserve non-sensitive fields only
        req.setAttribute("error", result.getErrorMessage());
        req.setAttribute("fullName", fullName != null ? fullName.trim() : "");
        req.setAttribute("email", email != null ? email.trim() : "");
        CsrfUtil.getOrCreateToken(req);
        req.getRequestDispatcher("/WEB-INF/views/register.jsp").forward(req, resp);
    }
}
