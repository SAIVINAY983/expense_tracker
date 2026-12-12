package com.expensetracker.controller;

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

/**
 * Handles displaying and processing the Change Password workflow.
 * Invalidates the active session upon successful password change.
 */
@WebServlet("/profile/password")
public class ChangePasswordServlet extends HttpServlet {

    private final UserService userService = new UserService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        CsrfUtil.getOrCreateToken(req);
        req.setAttribute("activePage", "profile");
        req.getRequestDispatcher("/WEB-INF/views/change-password.jsp").forward(req, resp);
    }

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
            req.setAttribute("error", "Invalid or expired form submission. Please try again.");
            CsrfUtil.getOrCreateToken(req);
            req.setAttribute("activePage", "profile");
            req.getRequestDispatcher("/WEB-INF/views/change-password.jsp").forward(req, resp);
            return;
        }

        String currentPassword = req.getParameter("currentPassword");
        String newPassword = req.getParameter("newPassword");
        String confirmNewPassword = req.getParameter("confirmNewPassword");

        ProfileResult result = userService.changePassword(userId, currentPassword, newPassword, confirmNewPassword);
        if (result.isSuccess()) {
            // Invalidate authenticated session and require re-login
            session.invalidate();
            HttpSession flashSession = req.getSession(true);
            flashSession.setAttribute("flashSuccess", "Password updated successfully. Please sign in with your new password.");
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        req.setAttribute("error", result.getErrorMessage());
        CsrfUtil.getOrCreateToken(req);
        req.setAttribute("activePage", "profile");
        req.getRequestDispatcher("/WEB-INF/views/change-password.jsp").forward(req, resp);
    }
}
