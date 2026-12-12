package com.expensetracker.dao;

import com.expensetracker.model.Transaction;
import com.expensetracker.util.DBConnection;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * Data Access Object for persisting, querying, updating, and deleting user transactions.
 * All queries use PreparedStatement and enforce user_id ownership.
 */
public class TransactionDAO {

    private static final String INSERT_TRANSACTION_SQL =
        "INSERT INTO transactions (user_id, category_id, transaction_type, amount, transaction_date, description) "
        + "VALUES (?, ?, ?, ?, ?, ?)";

    private static final String FIND_BY_ID_AND_USER_SQL =
        "SELECT t.id, t.user_id, t.category_id, c.category_name, t.transaction_type, "
        + "       t.amount, t.transaction_date, t.description, t.created_at, t.updated_at "
        + "FROM transactions t "
        + "INNER JOIN categories c ON t.category_id = c.id "
        + "WHERE t.id = ? AND t.user_id = ?";

    private static final String UPDATE_TRANSACTION_SQL =
        "UPDATE transactions "
        + "SET category_id = ?, amount = ?, transaction_date = ?, description = ? "
        + "WHERE id = ? AND user_id = ?";

    private static final String DELETE_TRANSACTION_SQL =
        "DELETE FROM transactions WHERE id = ? AND user_id = ?";

    public Transaction createTransaction(Transaction tx) throws SQLException {
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement(INSERT_TRANSACTION_SQL, Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, tx.getUserId());
                ps.setInt(2, tx.getCategoryId());
                ps.setString(3, tx.getTransactionType());
                ps.setBigDecimal(4, tx.getAmount());
                ps.setDate(5, tx.getTransactionDate());
                setNullableDescription(ps, 6, tx.getDescription());

                int affectedRows = ps.executeUpdate();
                if (affectedRows != 1) {
                    throw new SQLException("Creating transaction failed, no rows affected.");
                }

                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        tx.setId(keys.getInt(1));
                    } else {
                        throw new SQLException("Creating transaction failed, no ID obtained.");
                    }
                }

                conn.commit();
                return tx;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public Optional<Transaction> findByIdAndUserId(int transactionId, int userId) throws SQLException {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(FIND_BY_ID_AND_USER_SQL)) {
            ps.setInt(1, transactionId);
            ps.setInt(2, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
                return Optional.empty();
            }
        }
    }

    public int countTransactions(
            int userId,
            String search,
            String type,
            Integer categoryId,
            Date fromDate,
            Date toDate) throws SQLException {

        StringBuilder sql = new StringBuilder(
            "SELECT COUNT(*) FROM transactions t WHERE t.user_id = ?"
        );
        List<Object> params = new ArrayList<>();
        params.add(userId);
        appendFilterClauses(sql, params, search, type, categoryId, fromDate, toDate);

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            bindParameters(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    public List<Transaction> findTransactions(
            int userId,
            String search,
            String type,
            Integer categoryId,
            Date fromDate,
            Date toDate,
            boolean sortOldestFirst,
            int limit,
            int offset) throws SQLException {

        StringBuilder sql = new StringBuilder(
            "SELECT t.id, t.user_id, t.category_id, c.category_name, t.transaction_type, "
            + "       t.amount, t.transaction_date, t.description, t.created_at, t.updated_at "
            + "FROM transactions t "
            + "INNER JOIN categories c ON t.category_id = c.id "
            + "WHERE t.user_id = ?"
        );
        List<Object> params = new ArrayList<>();
        params.add(userId);
        appendFilterClauses(sql, params, search, type, categoryId, fromDate, toDate);

        if (sortOldestFirst) {
            sql.append(" ORDER BY t.transaction_date ASC, t.id ASC");
        } else {
            sql.append(" ORDER BY t.transaction_date DESC, t.id DESC");
        }
        sql.append(" LIMIT ? OFFSET ?");
        params.add(limit);
        params.add(offset);

        List<Transaction> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            bindParameters(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public boolean updateTransaction(Transaction tx) throws SQLException {
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement(UPDATE_TRANSACTION_SQL)) {
                ps.setInt(1, tx.getCategoryId());
                ps.setBigDecimal(2, tx.getAmount());
                ps.setDate(3, tx.getTransactionDate());
                setNullableDescription(ps, 4, tx.getDescription());
                ps.setInt(5, tx.getId());
                ps.setInt(6, tx.getUserId());

                int updated = ps.executeUpdate();
                conn.commit();
                return updated == 1;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public boolean deleteTransaction(int transactionId, int userId) throws SQLException {
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement(DELETE_TRANSACTION_SQL)) {
                ps.setInt(1, transactionId);
                ps.setInt(2, userId);

                int deleted = ps.executeUpdate();
                conn.commit();
                return deleted == 1;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    private void appendFilterClauses(
            StringBuilder sql,
            List<Object> params,
            String search,
            String type,
            Integer categoryId,
            Date fromDate,
            Date toDate) {

        if (search != null && !search.isBlank()) {
            sql.append(" AND LOWER(COALESCE(t.description, '')) LIKE ?");
            params.add("%" + search.trim().toLowerCase(Locale.ROOT) + "%");
        }
        if (type != null && ("INCOME".equals(type) || "EXPENSE".equals(type))) {
            sql.append(" AND t.transaction_type = ?");
            params.add(type);
        }
        if (categoryId != null) {
            sql.append(" AND t.category_id = ?");
            params.add(categoryId);
        }
        if (fromDate != null) {
            sql.append(" AND t.transaction_date >= ?");
            params.add(fromDate);
        }
        if (toDate != null) {
            sql.append(" AND t.transaction_date <= ?");
            params.add(toDate);
        }
    }

    private void bindParameters(PreparedStatement ps, List<Object> params) throws SQLException {
        for (int i = 0; i < params.size(); i++) {
            Object val = params.get(i);
            int idx = i + 1;
            if (val instanceof Integer) {
                ps.setInt(idx, (Integer) val);
            } else if (val instanceof Date) {
                ps.setDate(idx, (Date) val);
            } else {
                ps.setString(idx, String.valueOf(val));
            }
        }
    }

    private void setNullableDescription(PreparedStatement ps, int index, String description) throws SQLException {
        if (description == null || description.isEmpty()) {
            ps.setNull(index, java.sql.Types.VARCHAR);
        } else {
            ps.setString(index, description);
        }
    }

    private Transaction mapRow(ResultSet rs) throws SQLException {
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
        tx.setUpdatedAt(rs.getTimestamp("updated_at"));
        return tx;
    }
}
