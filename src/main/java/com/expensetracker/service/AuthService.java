package com.expensetracker.service;

import com.expensetracker.dao.UserDAO;
import com.expensetracker.model.User;
import com.expensetracker.util.PasswordUtil;
import com.expensetracker.util.ValidationUtil;

import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.Optional;

/**
 * Business logic for user registration and authentication.
 */
public class AuthService {

    private static final String GENERIC_LOGIN_ERROR = "Invalid email or password.";
    private static final String PASSWORD_POLICY_MSG =
        "Password must be at least 8 characters and include an uppercase letter, a lowercase letter, a number, and a special character.";

    private final UserDAO userDAO;

    public AuthService() {
        this(new UserDAO());
    }

    public AuthService(UserDAO userDAO) {
        this.userDAO = userDAO;
    }

    /**
     * Registers a new user after validating inputs, checking duplicate email,
     * and hashing the password with BCrypt.
     */
    public AuthResult register(String fullName, String email, String password, String confirmPassword) {
        if (!ValidationUtil.isValidFullName(fullName)) {
            return AuthResult.failure("Full name must be between 2 and 100 characters.");
        }
        if (!ValidationUtil.isValidEmail(email)) {
            return AuthResult.failure("Please enter a valid email address.");
        }
        if (!ValidationUtil.isStrongPassword(password)) {
            return AuthResult.failure(PASSWORD_POLICY_MSG);
        }
        if (!password.equals(confirmPassword)) {
            return AuthResult.failure("Passwords do not match.");
        }

        String normalizedEmail = ValidationUtil.normalizeEmail(email);
        String trimmedName = fullName.trim();

        try {
            if (userDAO.existsByEmail(normalizedEmail)) {
                return AuthResult.failure("An account with this email already exists.");
            }

            User newUser = new User();
            newUser.setFullName(trimmedName);
            newUser.setEmail(normalizedEmail);
            newUser.setPasswordHash(PasswordUtil.hashPassword(password));

            User savedUser = userDAO.createUser(newUser);
            return AuthResult.success(savedUser);
        } catch (SQLIntegrityConstraintViolationException e) {
            return AuthResult.failure("An account with this email already exists.");
        } catch (SQLException e) {
            System.err.println("Database error during registration: " + e.getMessage());
            return AuthResult.failure("Unable to complete registration right now. Please try again.");
        }
    }

    /**
     * Authenticates a user by email and plain-text password.
     * Always returns the same generic error message for unknown email or wrong password
     * so registered emails cannot be enumerated.
     */
    public AuthResult login(String email, String password) {
        if (ValidationUtil.isBlank(email) || ValidationUtil.isBlank(password)) {
            return AuthResult.failure("Email and password are required.");
        }
        if (!ValidationUtil.isValidEmail(email)) {
            return AuthResult.failure(GENERIC_LOGIN_ERROR);
        }

        String normalizedEmail = ValidationUtil.normalizeEmail(email);

        try {
            Optional<User> userOpt = userDAO.findByEmail(normalizedEmail);
            if (userOpt.isEmpty()) {
                return AuthResult.failure(GENERIC_LOGIN_ERROR);
            }

            User user = userOpt.get();
            if (!PasswordUtil.verifyPassword(password, user.getPasswordHash())) {
                return AuthResult.failure(GENERIC_LOGIN_ERROR);
            }

            return AuthResult.success(user);
        } catch (SQLException e) {
            System.err.println("Database error during login: " + e.getMessage());
            return AuthResult.failure("Unable to sign in right now. Please try again.");
        }
    }

    /**
     * Result wrapper for authentication operations.
     */
    public static final class AuthResult {
        private final boolean success;
        private final User user;
        private final String errorMessage;

        private AuthResult(boolean success, User user, String errorMessage) {
            this.success = success;
            this.user = user;
            this.errorMessage = errorMessage;
        }

        public static AuthResult success(User user) {
            return new AuthResult(true, user, null);
        }

        public static AuthResult failure(String errorMessage) {
            return new AuthResult(false, null, errorMessage);
        }

        public boolean isSuccess() {
            return success;
        }

        public User getUser() {
            return user;
        }

        public String getErrorMessage() {
            return errorMessage;
        }
    }
}
