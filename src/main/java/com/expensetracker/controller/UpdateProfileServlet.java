package com.expensetracker.controller;

import com.expensetracker.model.User;
import com.expensetracker.service.UserService;
import com.expensetracker.service.UserService.ProfileResult;
import com.expensetracker.util.CsrfUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;

/**
 * Handles updating the authenticated user's full name and email address.
 */
@WebServlet("/profile/update")
public class UpdateProfileServlet extends HttpServlet {

    private final UserService userService = new UserService();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        req.setCharacterEncoding("UTF-8");

        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        int userId = (Integer) session.getAttribute("userId");

        if (!CsrfUtil.isValid(req)) {
            session.setAttribute("flashError", "Invalid or expired form submission. Please try again.");
            resp.sendRedirect(req.getContextPath() + "/profile");
            return;
        }

        String fullName = req.getParameter("fullName");
        String email = req.getParameter("email");

        ProfileResult result = userService.updateProfile(userId, fullName, email);
        if (result.isSuccess()) {
            User updated = result.getUser();
            session.setAttribute("userFullName", updated.getFullName());
            session.setAttribute("userEmail", updated.getEmail());
            session.setAttribute("flashSuccess", "Profile updated successfully.");
            resp.sendRedirect(req.getContextPath() + "/profile");
            return;
        }

        req.setAttribute("error", result.getErrorMessage());
        req.setAttribute("fullName", fullName != null ? fullName.trim() : "");
        req.setAttribute("email", email != null ? email.trim() : "");
        try {
            userService.getProfile(userId).ifPresent(u -> req.setAttribute("profileUser", u));
        } catch (SQLException ignored) {
            // Non-fatal on redisplay
        }
        CsrfUtil.getOrCreateToken(req);
        req.setAttribute("activePage", "profile");
        req.getRequestDispatcher("/WEB-INF/views/profile.jsp").forward(req, resp);
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        resp.sendRedirect(req.getContextPath() + "/profile");
    }
}
