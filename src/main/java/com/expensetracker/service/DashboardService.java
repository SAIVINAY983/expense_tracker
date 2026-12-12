package com.expensetracker.service;

import com.expensetracker.dao.DashboardDAO;
import com.expensetracker.model.FinancialSummary;
import com.expensetracker.model.FinancialSummary.CategoryAmount;
import com.expensetracker.model.FinancialSummary.MonthlyPoint;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Business logic for computing the authenticated user's dashboard financial summary
 * and preparing chart datasets.
 */
public class DashboardService {

    private final DashboardDAO dashboardDAO;

    public DashboardService() {
        this(new DashboardDAO());
    }

    public DashboardService(DashboardDAO dashboardDAO) {
        this.dashboardDAO = dashboardDAO;
    }

    /**
     * Loads and computes the complete financial summary for the given user ID.
     */
    public FinancialSummary getFinancialSummary(int userId) throws SQLException {
        FinancialSummary summary = dashboardDAO.loadSummaryTotals(userId);
        BigDecimal availableBalance = summary.getTotalIncome().subtract(summary.getTotalExpenses());
        summary.setAvailableBalance(availableBalance);

        summary.setMonthlySeries(dashboardDAO.findMonthlySeries(userId));
        summary.setExpenseByCategory(dashboardDAO.findExpenseByCategory(userId));
        summary.setRecentTransactions(dashboardDAO.findRecentTransactions(userId));
        return summary;
    }

    public String toJsonStringArray(List<String> values) {
        return "[" + values.stream()
            .map(v -> "\"" + escapeJson(v) + "\"")
            .collect(Collectors.joining(",")) + "]";
    }

    public String toJsonNumberArray(List<BigDecimal> values) {
        return "[" + values.stream()
            .map(v -> v != null ? v.toPlainString() : "0")
            .collect(Collectors.joining(",")) + "]";
    }

    public List<String> extractMonthLabels(List<MonthlyPoint> points) {
        return points.stream().map(MonthlyPoint::getMonthLabel).collect(Collectors.toList());
    }

    public List<BigDecimal> extractMonthlyIncome(List<MonthlyPoint> points) {
        return points.stream().map(MonthlyPoint::getIncome).collect(Collectors.toList());
    }

    public List<BigDecimal> extractMonthlyExpense(List<MonthlyPoint> points) {
        return points.stream().map(MonthlyPoint::getExpense).collect(Collectors.toList());
    }

    public List<String> extractCategoryLabels(List<CategoryAmount> categories) {
        return categories.stream().map(CategoryAmount::getCategoryName).collect(Collectors.toList());
    }

    public List<BigDecimal> extractCategoryAmounts(List<CategoryAmount> categories) {
        return categories.stream().map(CategoryAmount::getAmount).collect(Collectors.toList());
    }

    private String escapeJson(String value) {
        if (value == null) {
            return "";
        }
        return value.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
