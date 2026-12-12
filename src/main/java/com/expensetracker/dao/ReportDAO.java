package com.expensetracker.dao;

import com.expensetracker.model.FinancialReport;
import com.expensetracker.model.FinancialReport.CategoryBreakdown;
import com.expensetracker.model.FinancialReport.MonthlyReportPoint;
import com.expensetracker.model.Transaction;
import com.expensetracker.util.DBConnection;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for date-filtered financial reports and analytics.
 * All queries use PreparedStatement and enforce user_id ownership.
 */
public class ReportDAO {

    private static final String SUMMARY_BY_RANGE_SQL =
        "SELECT "
        + "  COALESCE(SUM(CASE WHEN transaction_type = 'INCOME' THEN amount ELSE 0 END), 0) AS total_income, "
        + "  COALESCE(SUM(CASE WHEN transaction_type = 'EXPENSE' THEN amount ELSE 0 END), 0) AS total_expenses "
        + "FROM transactions "
        + "WHERE user_id = ? AND transaction_date BETWEEN ? AND ?";

    private static final String MONTHLY_SERIES_BY_RANGE_SQL =
        "SELECT "
        + "  DATE_FORMAT(transaction_date, '%Y-%m') AS month_key, "
        + "  DATE_FORMAT(transaction_date, '%b %Y') AS month_label, "
        + "  COALESCE(SUM(CASE WHEN transaction_type = 'INCOME' THEN amount ELSE 0 END), 0) AS monthly_income, "
        + "  COALESCE(SUM(CASE WHEN transaction_type = 'EXPENSE' THEN amount ELSE 0 END), 0) AS monthly_expense "
        + "FROM transactions "
        + "WHERE user_id = ? AND transaction_date BETWEEN ? AND ? "
        + "GROUP BY month_key, month_label "
        + "ORDER BY month_key ASC";

    private static final String EXPENSE_BY_CATEGORY_RANGE_SQL =
        "SELECT c.category_name, COALESCE(SUM(t.amount), 0) AS total_amount "
        + "FROM transactions t "
        + "INNER JOIN categories c ON t.category_id = c.id "
        + "WHERE t.user_id = ? AND t.transaction_type = 'EXPENSE' "
        + "  AND t.transaction_date BETWEEN ? AND ? "
        + "GROUP BY c.id, c.category_name "
        + "ORDER BY total_amount DESC";

    private static final String RECENT_BY_RANGE_SQL =
        "SELECT t.id, t.user_id, t.category_id, c.category_name, t.transaction_type, "
        + "       t.amount, t.transaction_date, t.description, t.created_at "
        + "FROM transactions t "
        + "INNER JOIN categories c ON t.category_id = c.id "
        + "WHERE t.user_id = ? AND t.transaction_date BETWEEN ? AND ? "
        + "ORDER BY t.transaction_date DESC, t.id DESC "
        + "LIMIT 5";

    private static final String ALL_BY_RANGE_SQL =
        "SELECT t.id, t.user_id, t.category_id, c.category_name, t.transaction_type, "
        + "       t.amount, t.transaction_date, t.description, t.created_at "
        + "FROM transactions t "
        + "INNER JOIN categories c ON t.category_id = c.id "
        + "WHERE t.user_id = ? AND t.transaction_date BETWEEN ? AND ? "
        + "ORDER BY t.transaction_date DESC, t.id DESC";

    public FinancialReport loadTotals(int userId, Date fromDate, Date toDate) throws SQLException {
        FinancialReport report = new FinancialReport();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SUMMARY_BY_RANGE_SQL)) {
            ps.setInt(1, userId);
            ps.setDate(2, fromDate);
            ps.setDate(3, toDate);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    report.setTotalIncome(rs.getBigDecimal("total_income"));
                    report.setTotalExpenses(rs.getBigDecimal("total_expenses"));
                }
            }
        }
        return report;
    }

    public List<MonthlyReportPoint> findMonthlySeries(int userId, Date fromDate, Date toDate) throws SQLException {
        List<MonthlyReportPoint> points = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(MONTHLY_SERIES_BY_RANGE_SQL)) {
            ps.setInt(1, userId);
            ps.setDate(2, fromDate);
            ps.setDate(3, toDate);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    points.add(new MonthlyReportPoint(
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

    public List<CategoryBreakdown> findExpenseByCategory(int userId, Date fromDate, Date toDate) throws SQLException {
        List<CategoryBreakdown> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(EXPENSE_BY_CATEGORY_RANGE_SQL)) {
            ps.setInt(1, userId);
            ps.setDate(2, fromDate);
            ps.setDate(3, toDate);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    BigDecimal amount = rs.getBigDecimal("total_amount");
                    if (amount != null && amount.compareTo(BigDecimal.ZERO) > 0) {
                        list.add(new CategoryBreakdown(rs.getString("category_name"), amount, BigDecimal.ZERO));
                    }
                }
            }
        }
        return list;
    }

    public List<Transaction> findRecentTransactions(int userId, Date fromDate, Date toDate) throws SQLException {
        return queryTransactionsInRange(RECENT_BY_RANGE_SQL, userId, fromDate, toDate);
    }

    public List<Transaction> findAllTransactionsInRange(int userId, Date fromDate, Date toDate) throws SQLException {
        return queryTransactionsInRange(ALL_BY_RANGE_SQL, userId, fromDate, toDate);
    }

    private List<Transaction> queryTransactionsInRange(String sql, int userId, Date fromDate, Date toDate) throws SQLException {
        List<Transaction> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setDate(2, fromDate);
            ps.setDate(3, toDate);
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
