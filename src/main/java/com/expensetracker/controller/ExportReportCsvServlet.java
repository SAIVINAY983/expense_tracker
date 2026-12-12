package com.expensetracker.controller;

import com.expensetracker.dao.ReportDAO;
import com.expensetracker.model.FinancialReport;
import com.expensetracker.model.Transaction;
import com.expensetracker.service.ReportService;
import com.expensetracker.service.ReportService.DateRange;
import com.expensetracker.util.CsvUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Date;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

/**
 * Exports the authenticated user's date-filtered financial report and transactions to CSV
 * with RFC-4180 escaping and formula-injection protection.
 */
@WebServlet("/reports/export")
public class ExportReportCsvServlet extends HttpServlet {

    private final ReportService reportService = new ReportService();
    private final ReportDAO reportDAO = new ReportDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        int userId = (Integer) session.getAttribute("userId");
        String period = req.getParameter("period");
        String fromDate = req.getParameter("fromDate");
        String toDate = req.getParameter("toDate");

        LocalDate today = LocalDate.now();
        DateRange range = reportService.resolveDateRange(period, fromDate, toDate, today);
        if (range.errorMessage != null) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, range.errorMessage);
            return;
        }

        FinancialReport report = reportService.generateReport(userId, period, fromDate, toDate, today);
        if (report.getErrorMessage() != null) {
            resp.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Unable to export report.");
            return;
        }

        List<Transaction> transactions;
        try {
            transactions = reportDAO.findAllTransactionsInRange(
                userId, Date.valueOf(range.fromDate), Date.valueOf(range.toDate)
            );
        } catch (SQLException e) {
            System.err.println("Error exporting CSV for userId=" + userId + ": " + e.getMessage());
            resp.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Unable to export report.");
            return;
        }

        resp.setContentType("text/csv; charset=UTF-8");
        resp.setCharacterEncoding("UTF-8");
        resp.setHeader("Content-Disposition",
            "attachment; filename=\"expense-report-" + range.periodKey + ".csv\"");

        try (PrintWriter out = resp.getWriter()) {
            out.println("Personal Expense Tracker - Financial Report");
            out.println("Period," + CsvUtil.escapeCell(range.label));
            out.println("Total Income," + report.getTotalIncome().toPlainString());
            out.println("Total Expenses," + report.getTotalExpenses().toPlainString());
            out.println("Net Savings," + report.getNetSavings().toPlainString());
            out.println("Savings Rate (%)," + report.getSavingsRate().toPlainString());
            out.println();
            out.println("Transaction ID,Date,Type,Category,Amount,Description");
            for (Transaction tx : transactions) {
                out.printf("%d,%s,%s,%s,%s,%s%n",
                    tx.getId(),
                    CsvUtil.escapeCell(tx.getTransactionDate().toString()),
                    CsvUtil.escapeCell(tx.getTransactionType()),
                    CsvUtil.escapeCell(tx.getCategoryName()),
                    tx.getAmount().toPlainString(),
                    CsvUtil.escapeCell(tx.getDescription() != null ? tx.getDescription() : "")
                );
            }
        }
    }
}
