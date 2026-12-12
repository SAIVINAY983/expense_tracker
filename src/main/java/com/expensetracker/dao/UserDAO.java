package com.expensetracker.dao;

import com.expensetracker.model.User;
import com.expensetracker.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Optional;

/**
 * Data Access Object for user persistence operations.
 * Uses PreparedStatement exclusively to prevent SQL injection.
 */
public class UserDAO {

    private static final String SELECT_BY_EMAIL_SQL =
        "SELECT id, full_name, email, password_hash, created_at FROM users WHERE email = ?";

    private static final String SELECT_BY_ID_SQL =
        "SELECT id, full_name, email, password_hash, created_at FROM users WHERE id = ?";

    private static final String EXISTS_BY_EMAIL_SQL =
        "SELECT 1 FROM users WHERE email = ? LIMIT 1";

    private static final String EXISTS_BY_EMAIL_OTHER_USER_SQL =
        "SELECT 1 FROM users WHERE email = ? AND id <> ? LIMIT 1";

    private static final String INSERT_USER_SQL =
        "INSERT INTO users (full_name, email, password_hash) VALUES (?, ?, ?)";

    private static final String UPDATE_PROFILE_SQL =
        "UPDATE users SET full_name = ?, email = ? WHERE id = ?";

    private static final String UPDATE_PASSWORD_SQL =
        "UPDATE users SET password_hash = ? WHERE id = ?";

    public Optional<User> findByEmail(String email) throws SQLException {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_BY_EMAIL_SQL)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
                return Optional.empty();
            }
        }
    }

    public Optional<User> findById(int userId) throws SQLException {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_BY_ID_SQL)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
                return Optional.empty();
            }
        }
    }

    public boolean existsByEmail(String email) throws SQLException {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(EXISTS_BY_EMAIL_SQL)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public User createUser(User user) throws SQLException {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(INSERT_USER_SQL, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, user.getFullName());
            ps.setString(2, user.getEmail());
            ps.setString(3, user.getPasswordHash());
            int affectedRows = ps.executeUpdate();
            if (affectedRows != 1) {
                throw new SQLException("Creating user failed, no rows affected.");
            }
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    user.setId(keys.getInt(1));
                } else {
                    throw new SQLException("Creating user failed, no ID obtained.");
                }
            }
            return user;
        }
    }

    public boolean existsByEmailForOtherUser(String email, int excludeUserId) throws SQLException {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(EXISTS_BY_EMAIL_OTHER_USER_SQL)) {
            ps.setString(1, email);
            ps.setInt(2, excludeUserId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public boolean updateProfile(int userId, String fullName, String email) throws SQLException {
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement(UPDATE_PROFILE_SQL)) {
                ps.setString(1, fullName);
                ps.setString(2, email);
                ps.setInt(3, userId);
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

    public boolean updatePasswordHash(int userId, String newPasswordHash) throws SQLException {
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement(UPDATE_PASSWORD_SQL)) {
                ps.setString(1, newPasswordHash);
                ps.setInt(2, userId);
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

    private User mapRow(ResultSet rs) throws SQLException {
        User user = new User();
        user.setId(rs.getInt("id"));
        user.setFullName(rs.getString("full_name"));
        user.setEmail(rs.getString("email"));
        user.setPasswordHash(rs.getString("password_hash"));
        user.setCreatedAt(rs.getTimestamp("created_at"));
        return user;
    }
}
