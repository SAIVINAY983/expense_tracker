package com.expensetracker.controller;

import com.expensetracker.model.FinancialSummary;
import com.expensetracker.service.DashboardService;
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
 * Loads the authenticated user's real financial summary and charts from MySQL
 * and forwards to dashboard.jsp.
 */
@WebServlet("/dashboard")
public class DashboardServlet extends HttpServlet {

    private final DashboardService dashboardService = new DashboardService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        // Always obtain userId from server-side session, never from request parameters
        int userId = (Integer) session.getAttribute("userId");
        CsrfUtil.getOrCreateToken(req);

        Object flashSuccess = session.getAttribute("flashSuccess");
        if (flashSuccess != null) {
            req.setAttribute("flashSuccess", flashSuccess.toString());
            session.removeAttribute("flashSuccess");
        }

        try {
            FinancialSummary summary = dashboardService.getFinancialSummary(userId);
            req.setAttribute("summary", summary);
            req.setAttribute("monthLabelsJson",
                dashboardService.toJsonStringArray(dashboardService.extractMonthLabels(summary.getMonthlySeries())));
            req.setAttribute("monthlyIncomeJson",
                dashboardService.toJsonNumberArray(dashboardService.extractMonthlyIncome(summary.getMonthlySeries())));
            req.setAttribute("monthlyExpenseJson",
                dashboardService.toJsonNumberArray(dashboardService.extractMonthlyExpense(summary.getMonthlySeries())));
            req.setAttribute("categoryLabelsJson",
                dashboardService.toJsonStringArray(dashboardService.extractCategoryLabels(summary.getExpenseByCategory())));
            req.setAttribute("categoryAmountsJson",
                dashboardService.toJsonNumberArray(dashboardService.extractCategoryAmounts(summary.getExpenseByCategory())));
        } catch (SQLException e) {
            System.err.println("Error loading dashboard for userId=" + userId + ": " + e.getMessage());
            req.setAttribute("summary", new FinancialSummary());
            req.setAttribute("monthLabelsJson", "[]");
            req.setAttribute("monthlyIncomeJson", "[]");
            req.setAttribute("monthlyExpenseJson", "[]");
            req.setAttribute("categoryLabelsJson", "[]");
            req.setAttribute("categoryAmountsJson", "[]");
            req.setAttribute("dashboardError", "Unable to load financial summary right now. Please try again.");
        }

        req.setAttribute("activePage", "dashboard");
        req.getRequestDispatcher("/WEB-INF/views/dashboard.jsp").forward(req, resp);
    }
}
