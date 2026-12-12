package com.expensetracker.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Central JDBC connection utility for Personal Expense Tracker.
 * Reads all database credentials from environment variables so no
 * secrets are hardcoded or committed to source control.
 *
 * Supported environment variables:
 * - DB_URL      (optional; overrides host/port/name/ssl if provided)
 * - DB_HOST     (optional; defaults to localhost)
 * - DB_PORT     (optional; defaults to 3306; TiDB Cloud uses 4000)
 * - DB_NAME     (optional; defaults to expense_tracker_db)
 * - DB_USER     (required)
 * - DB_PASSWORD (required)
 * - DB_SSL      (optional; set to "true" for TLS connections to TiDB Cloud / hosted MySQL)
 */
public final class DBConnection {

    private static final String DEFAULT_HOST = "localhost";
    private static final String DEFAULT_PORT = "3306";
    private static final String DEFAULT_DB_NAME = "expense_tracker_db";

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new ExceptionInInitializerError("MySQL JDBC Driver not found: " + e.getMessage());
        }
    }

    private DBConnection() {
        // Utility class
    }

    /**
     * Opens and returns a new JDBC Connection to MySQL / TiDB using environment variables.
     *
     * @return active {@link Connection}
     * @throws SQLException if connection fails
     */
    public static Connection getConnection() throws SQLException {
        String url = resolveJdbcUrl();
        String user = requireEnv("DB_USER");
        String password = requireEnv("DB_PASSWORD");
        try {
            return DriverManager.getConnection(url, user, password);
        } catch (SQLException e) {
            System.err.println("Database connection failed [host="
                + getEnvOrDefault("DB_HOST", DEFAULT_HOST)
                + ", port=" + getEnvOrDefault("DB_PORT", DEFAULT_PORT)
                + ", db=" + getEnvOrDefault("DB_NAME", DEFAULT_DB_NAME)
                + ", ssl=" + isSslEnabled() + "]: " + e.getMessage());
            throw e;
        }
    }

    /**
     * Tests whether a valid database connection can be established.
     *
     * @return true if the connection is valid within 5 seconds
     */
    public static boolean testConnection() {
        try (Connection conn = getConnection()) {
            return conn != null && conn.isValid(5);
        } catch (SQLException | IllegalStateException e) {
            System.err.println("Database connectivity check failed: " + e.getMessage());
            return false;
        }
    }

    private static String resolveJdbcUrl() {
        String explicitUrl = System.getenv("DB_URL");
        if (explicitUrl != null && !explicitUrl.isBlank()) {
            return explicitUrl.trim();
        }
        String host = getEnvOrDefault("DB_HOST", DEFAULT_HOST);
        String port = getEnvOrDefault("DB_PORT", DEFAULT_PORT);
        String dbName = getEnvOrDefault("DB_NAME", DEFAULT_DB_NAME);

        if (isSslEnabled()) {
            return String.format(
                "jdbc:mysql://%s:%s/%s?sslMode=REQUIRED&serverTimezone=UTC",
                host, port, dbName
            );
        }

        return String.format(
            "jdbc:mysql://%s:%s/%s?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC",
            host, port, dbName
        );
    }

    private static boolean isSslEnabled() {
        String ssl = System.getenv("DB_SSL");
        return ssl != null && ("true".equalsIgnoreCase(ssl.trim()) || "required".equalsIgnoreCase(ssl.trim()));
    }

    private static String getEnvOrDefault(String key, String defaultValue) {
        String value = System.getenv(key);
        return (value != null && !value.isBlank()) ? value.trim() : defaultValue;
    }

    private static String requireEnv(String key) {
        String value = System.getenv(key);
        if (value == null) {
            throw new IllegalStateException(
                "Missing required environment variable: " + key
                    + ". Please set DB_USER and DB_PASSWORD before running the application."
            );
        }
        return value;
    }
}
