package com.expensetracker.dao;

import com.expensetracker.model.FinancialSummary;
import com.expensetracker.model.FinancialSummary.CategoryAmount;
import com.expensetracker.model.FinancialSummary.MonthlyPoint;
import com.expensetracker.model.Transaction;
import com.expensetracker.util.DBConnection;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for dashboard financial aggregations, chart datasets,
 * and recent transactions. Every query is strictly scoped to the authenticated user_id.
 */
public class DashboardDAO {

    private static final String SUMMARY_TOTALS_SQL =
        "SELECT "
        + "  COALESCE(SUM(CASE WHEN transaction_type = 'INCOME' THEN amount ELSE 0 END), 0) AS total_income, "
        + "  COALESCE(SUM(CASE WHEN transaction_type = 'EXPENSE' THEN amount ELSE 0 END), 0) AS total_expenses, "
        + "  COALESCE(SUM(CASE "
        + "    WHEN transaction_type = 'EXPENSE' "
        + "     AND YEAR(transaction_date) = YEAR(CURDATE()) "
        + "     AND MONTH(transaction_date) = MONTH(CURDATE()) "
        + "    THEN amount ELSE 0 END), 0) AS current_month_expenses "
        + "FROM transactions "
        + "WHERE user_id = ?";

    private static final String MONTHLY_SERIES_SQL =
        "SELECT "
        + "  DATE_FORMAT(transaction_date, '%Y-%m') AS month_key, "
        + "  DATE_FORMAT(transaction_date, '%b %Y') AS month_label, "
        + "  COALESCE(SUM(CASE WHEN transaction_type = 'INCOME' THEN amount ELSE 0 END), 0) AS monthly_income, "
        + "  COALESCE(SUM(CASE WHEN transaction_type = 'EXPENSE' THEN amount ELSE 0 END), 0) AS monthly_expense "
        + "FROM transactions "
        + "WHERE user_id = ? "
        + "  AND transaction_date >= DATE_SUB(DATE_FORMAT(CURDATE(), '%Y-%m-01'), INTERVAL 5 MONTH) "
        + "GROUP BY month_key, month_label "
        + "ORDER BY month_key ASC";

    private static final String EXPENSE_BY_CATEGORY_SQL =
        "SELECT c.category_name, COALESCE(SUM(t.amount), 0) AS total_amount "
        + "FROM transactions t "
        + "INNER JOIN categories c ON t.category_id = c.id "
        + "WHERE t.user_id = ? AND t.transaction_type = 'EXPENSE' "
        + "GROUP BY c.id, c.category_name "
        + "ORDER BY total_amount DESC";

    private static final String RECENT_TRANSACTIONS_SQL =
        "SELECT t.id, t.user_id, t.category_id, c.category_name, t.transaction_type, "
        + "       t.amount, t.transaction_date, t.description, t.created_at "
        + "FROM transactions t "
        + "INNER JOIN categories c ON t.category_id = c.id "
        + "WHERE t.user_id = ? "
        + "ORDER BY t.transaction_date DESC, t.id DESC "
        + "LIMIT 5";

    public FinancialSummary loadSummaryTotals(int userId) throws SQLException {
        FinancialSummary summary = new FinancialSummary();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SUMMARY_TOTALS_SQL)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    summary.setTotalIncome(rs.getBigDecimal("total_income"));
                    summary.setTotalExpenses(rs.getBigDecimal("total_expenses"));
                    summary.setCurrentMonthExpenses(rs.getBigDecimal("current_month_expenses"));
                }
            }
        }
        return summary;
    }

    public List<MonthlyPoint> findMonthlySeries(int userId) throws SQLException {
        List<MonthlyPoint> points = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(MONTHLY_SERIES_SQL)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    points.add(new MonthlyPoint(
                        rs.getString("month_key"),
                        rs.getString("month_label"),
                        rs.getBigDecimal("monthly_income"),
                        rs.getBigDecimal("monthly_expense")
                    ));
                }
            }
        }
        return points;
    }

    public List<CategoryAmount> findExpenseByCategory(int userId) throws SQLException {
        List<CategoryAmount> categories = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(EXPENSE_BY_CATEGORY_SQL)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    BigDecimal amount = rs.getBigDecimal("total_amount");
                    if (amount != null && amount.compareTo(BigDecimal.ZERO) > 0) {
                        categories.add(new CategoryAmount(
                            rs.getString("category_name"),
                            amount
                        ));
                    }
                }
            }
        }
        return categories;
    }

    public List<Transaction> findRecentTransactions(int userId) throws SQLException {
        List<Transaction> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(RECENT_TRANSACTIONS_SQL)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Transaction tx = new Transaction();
                    tx.setId(rs.getInt("id"));
                    tx.setUserId(rs.getInt("user_id"));
                    tx.setCategoryId(rs.getInt("category_id"));
                    tx.setCategoryName(rs.getString("category_name"));
                    tx.setTransactionType(rs.getString("transaction_type"));
                    tx.setAmount(rs.getBigDecimal("amount"));
                    tx.setTransactionDate(rs.getDate("transaction_date"));
                    tx.setDescription(rs.getString("description"));
                    tx.setCreatedAt(rs.getTimestamp("created_at"));
                    list.add(tx);
                }
            }
        }
        return list;
    }
}
