package com.expensetracker.controller;

import com.expensetracker.model.FinancialReport;
import com.expensetracker.service.ReportService;
import com.expensetracker.service.ReportService.DateRange;
import com.expensetracker.util.CsrfUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.time.LocalDate;

/**
 * Generates and displays the authenticated user's Reports & Analytics page.
 */
@WebServlet("/reports")
public class ReportsServlet extends HttpServlet {

    private final ReportService reportService = new ReportService();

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

        String period = req.getParameter("period");
        String fromDate = req.getParameter("fromDate");
        String toDate = req.getParameter("toDate");

        LocalDate today = LocalDate.now();
        DateRange resolved = reportService.resolveDateRange(period, fromDate, toDate, today);
        FinancialReport report = reportService.generateReport(userId, period, fromDate, toDate, today);

        req.setAttribute("report", report);
        req.setAttribute("selectedPeriod", resolved.periodKey);
        req.setAttribute("fromDate", "custom".equals(resolved.periodKey) && fromDate != null ? fromDate.trim() : resolved.fromDate.toString());
        req.setAttribute("toDate", "custom".equals(resolved.periodKey) && toDate != null ? toDate.trim() : resolved.toDate.toString());

        req.setAttribute("monthLabelsJson",
            reportService.toJsonStringArray(reportService.extractMonthLabels(report.getMonthlySeries())));
        req.setAttribute("monthlyIncomeJson",
            reportService.toJsonNumberArray(reportService.extractMonthlyIncome(report.getMonthlySeries())));
        req.setAttribute("monthlyExpenseJson",
            reportService.toJsonNumberArray(reportService.extractMonthlyExpense(report.getMonthlySeries())));
        req.setAttribute("monthlySavingsJson",
            reportService.toJsonNumberArray(reportService.extractMonthlySavings(report.getMonthlySeries())));
        req.setAttribute("categoryLabelsJson",
            reportService.toJsonStringArray(reportService.extractCategoryLabels(report.getExpenseByCategory())));
        req.setAttribute("categoryAmountsJson",
            reportService.toJsonNumberArray(reportService.extractCategoryAmounts(report.getExpenseByCategory())));

        req.setAttribute("activePage", "reports");
        req.getRequestDispatcher("/WEB-INF/views/reports.jsp").forward(req, resp);
    }
}
