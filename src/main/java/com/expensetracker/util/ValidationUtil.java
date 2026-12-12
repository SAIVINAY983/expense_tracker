package com.expensetracker.util;

import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Server-side input validation helpers for user registration and authentication.
 */
public final class ValidationUtil {

    private static final Pattern EMAIL_PATTERN = Pattern.compile(
        "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"
    );

    private static final Pattern PASSWORD_UPPER = Pattern.compile(".*[A-Z].*");
    private static final Pattern PASSWORD_LOWER = Pattern.compile(".*[a-z].*");
    private static final Pattern PASSWORD_DIGIT = Pattern.compile(".*\\d.*");
    private static final Pattern PASSWORD_SPECIAL = Pattern.compile(".*[^A-Za-z0-9].*");

    private ValidationUtil() {
        // Utility class
    }

    public static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    public static String normalizeEmail(String email) {
        return email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
    }

    public static boolean isValidFullName(String fullName) {
        if (isBlank(fullName)) {
            return false;
        }
        String trimmed = fullName.trim();
        return trimmed.length() >= 2 && trimmed.length() <= 100;
    }

    public static boolean isValidEmail(String email) {
        if (isBlank(email)) {
            return false;
        }
        String trimmed = email.trim();
        return trimmed.length() <= 150 && EMAIL_PATTERN.matcher(trimmed).matches();
    }

    /**
     * Validates password strength:
     * minimum 8 characters, with at least 1 uppercase letter,
     * 1 lowercase letter, 1 digit, and 1 special character.
     */
    public static boolean isStrongPassword(String password) {
        if (password == null || password.length() < 8 || password.length() > 128) {
            return false;
        }
        return PASSWORD_UPPER.matcher(password).matches()
            && PASSWORD_LOWER.matcher(password).matches()
            && PASSWORD_DIGIT.matcher(password).matches()
            && PASSWORD_SPECIAL.matcher(password).matches();
    }
}
