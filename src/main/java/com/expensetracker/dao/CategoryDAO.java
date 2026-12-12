package com.expensetracker.dao;

import com.expensetracker.model.Category;
import com.expensetracker.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Data Access Object for loading predefined and user-owned categories.
 * Uses PreparedStatement exclusively.
 */
public class CategoryDAO {

    private static final String FIND_ACCESSIBLE_BY_USER_SQL =
        "SELECT id, user_id, category_name, transaction_type, created_at "
        + "FROM categories "
        + "WHERE user_id IS NULL OR user_id = ? "
        + "ORDER BY transaction_type ASC, id ASC";

    private static final String FIND_ACCESSIBLE_BY_ID_SQL =
        "SELECT id, user_id, category_name, transaction_type, created_at "
        + "FROM categories "
        + "WHERE id = ? AND (user_id IS NULL OR user_id = ?)";

    public List<Category> findAllAccessibleByUser(int userId) throws SQLException {
        List<Category> categories = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(FIND_ACCESSIBLE_BY_USER_SQL)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    categories.add(mapRow(rs));
                }
            }
        }
        return categories;
    }

    public Optional<Category> findAccessibleById(int categoryId, int userId) throws SQLException {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(FIND_ACCESSIBLE_BY_ID_SQL)) {
            ps.setInt(1, categoryId);
            ps.setInt(2, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
                return Optional.empty();
            }
        }
    }

    private Category mapRow(ResultSet rs) throws SQLException {
        Category c = new Category();
        c.setId(rs.getInt("id"));
        int uid = rs.getInt("user_id");
        c.setUserId(rs.wasNull() ? null : uid);
        c.setCategoryName(rs.getString("category_name"));
        c.setTransactionType(rs.getString("transaction_type"));
        c.setCreatedAt(rs.getTimestamp("created_at"));
        return c;
    }
}
