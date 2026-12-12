package com.expensetracker.util;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;

/**
 * Phase 2 verification utility: tests MySQL connectivity, predefined categories,
 * and PreparedStatement CRUD operations against expense_tracker_db.
 */
public class DBConnectivityTest {

    public static void main(String[] args) {
        System.out.println("=== Phase 2: JDBC Connectivity & CRUD Test ===");

        try (Connection conn = DBConnection.getConnection()) {
            if (conn == null || !conn.isValid(5)) {
                throw new IllegalStateException("Connection is not valid.");
            }
            System.out.println("[PASS] Connected to MySQL: " + conn.getMetaData().getDatabaseProductName()
                    + " " + conn.getMetaData().getDatabaseProductVersion());

            int categoryId = verifyPredefinedCategories(conn);
            verifyCrudOperations(conn, categoryId);

            System.out.println("=== All Phase 2 JDBC checks PASSED ===");
        } catch (Exception e) {
            System.err.println("[FAIL] Phase 2 JDBC test failed: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }

    private static int verifyPredefinedCategories(Connection conn) throws SQLException {
        String sql = "SELECT id, category_name, transaction_type FROM categories WHERE user_id IS NULL ORDER BY id";
        int count = 0;
        int firstExpenseCategoryId = -1;

        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                count++;
                int id = rs.getInt("id");
                String type = rs.getString("transaction_type");
                if (firstExpenseCategoryId == -1 && "EXPENSE".equals(type)) {
                    firstExpenseCategoryId = id;
                }
            }
        }

        if (count < 14 || firstExpenseCategoryId == -1) {
            throw new IllegalStateException(
                "Expected at least 14 predefined categories, found " + count
                    + ". Ensure database/seed_categories.sql has been executed."
            );
        }
        System.out.println("[PASS] Verified " + count + " predefined categories in database.");
        return firstExpenseCategoryId;
    }

    private static void verifyCrudOperations(Connection conn, int categoryId) throws SQLException {
        conn.setAutoCommit(false);
        try {
            // 1. CREATE temporary test user
            int userId;
            String insertUserSql = "INSERT INTO users (full_name, email, password_hash) VALUES (?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(insertUserSql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, "JDBC Test User");
                ps.setString(2, "jdbc.test." + System.currentTimeMillis() + "@example.com");
                ps.setString(3, "$2a$10$placeholderHashForPhase2CrudTestOnly");
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (!keys.next()) {
                        throw new SQLException("Failed to retrieve generated user ID.");
                    }
                    userId = keys.getInt(1);
                }
            }

            // 2. CREATE transaction
            int txId;
            String insertTxSql = "INSERT INTO transactions (user_id, category_id, transaction_type, amount, transaction_date, description) "
                    + "VALUES (?, ?, ?, ?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(insertTxSql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, userId);
                ps.setInt(2, categoryId);
                ps.setString(3, "EXPENSE");
                ps.setBigDecimal(4, new BigDecimal("250.75"));
                ps.setDate(5, Date.valueOf(LocalDate.now()));
                ps.setString(6, "Phase 2 JDBC CRUD test");
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (!keys.next()) {
                        throw new SQLException("Failed to retrieve generated transaction ID.");
                    }
                    txId = keys.getInt(1);
                }
            }
            System.out.println("[PASS] INSERT transaction (id=" + txId + ")");

            // 3. READ transaction
            String selectTxSql = "SELECT amount, description FROM transactions WHERE id = ? AND user_id = ?";
            try (PreparedStatement ps = conn.prepareStatement(selectTxSql)) {
                ps.setInt(1, txId);
                ps.setInt(2, userId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next() || rs.getBigDecimal("amount").compareTo(new BigDecimal("250.75")) != 0) {
                        throw new IllegalStateException("SELECT verification failed for transaction id=" + txId);
                    }
                }
            }
            System.out.println("[PASS] SELECT transaction verified.");

            // 4. UPDATE transaction
            String updateTxSql = "UPDATE transactions SET amount = ?, description = ? WHERE id = ? AND user_id = ?";
            try (PreparedStatement ps = conn.prepareStatement(updateTxSql)) {
                ps.setBigDecimal(1, new BigDecimal("300.00"));
                ps.setString(2, "Phase 2 JDBC CRUD test (updated)");
                ps.setInt(3, txId);
                ps.setInt(4, userId);
                int updated = ps.executeUpdate();
                if (updated != 1) {
                    throw new IllegalStateException("UPDATE affected " + updated + " rows, expected 1.");
                }
            }
            System.out.println("[PASS] UPDATE transaction verified.");

            // 5. DELETE transaction
            String deleteTxSql = "DELETE FROM transactions WHERE id = ? AND user_id = ?";
            try (PreparedStatement ps = conn.prepareStatement(deleteTxSql)) {
                ps.setInt(1, txId);
                ps.setInt(2, userId);
                int deleted = ps.executeUpdate();
                if (deleted != 1) {
                    throw new IllegalStateException("DELETE affected " + deleted + " rows, expected 1.");
                }
            }
            System.out.println("[PASS] DELETE transaction verified.");

            // Rollback test data so no dummy user/transaction remains in the database
            conn.rollback();
            System.out.println("[PASS] Rolled back temporary test records cleanly.");
        } catch (Exception e) {
            conn.rollback();
            throw e;
        } finally {
            conn.setAutoCommit(true);
        }
    }
}
