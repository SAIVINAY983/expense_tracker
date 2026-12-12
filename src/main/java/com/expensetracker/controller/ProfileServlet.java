package com.expensetracker.controller;

import com.expensetracker.model.User;
import com.expensetracker.service.UserService;
import com.expensetracker.util.CsrfUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Optional;

/**
 * Displays the authenticated user's profile information.
 */
@WebServlet("/profile")
public class ProfileServlet extends HttpServlet {

    private final UserService userService = new UserService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        int userId = (Integer) session.getAttribute("userId");
        CsrfUtil.getOrCreateToken(req);

        consumeFlash(session, req, "flashSuccess");
        consumeFlash(session, req, "flashError");

        try {
            Optional<User> userOpt = userService.getProfile(userId);
            if (userOpt.isEmpty()) {
                session.invalidate();
                resp.sendRedirect(req.getContextPath() + "/login");
                return;
            }
            User user = userOpt.get();
            req.setAttribute("profileUser", user);
            req.setAttribute("fullName", user.getFullName());
            req.setAttribute("email", user.getEmail());
        } catch (SQLException e) {
            System.err.println("Error loading profile for userId=" + userId + ": " + e.getMessage());
            req.setAttribute("error", "Unable to load profile details right now.");
        }

        req.setAttribute("activePage", "profile");
        req.getRequestDispatcher("/WEB-INF/views/profile.jsp").forward(req, resp);
    }

    private void consumeFlash(HttpSession session, HttpServletRequest req, String key) {
        Object val = session.getAttribute(key);
        if (val != null) {
            req.setAttribute(key, val.toString());
            session.removeAttribute(key);
        }
    }
}
