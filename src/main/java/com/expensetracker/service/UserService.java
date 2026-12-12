package com.expensetracker.service;

import com.expensetracker.dao.UserDAO;
import com.expensetracker.model.User;
import com.expensetracker.util.PasswordUtil;
import com.expensetracker.util.ValidationUtil;

import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.Optional;

/**
 * Business logic for viewing/updating the authenticated user's profile
 * and securely changing their password.
 */
public class UserService {

    private static final String PASSWORD_POLICY_MSG =
        "New password must be at least 8 characters and include an uppercase letter, a lowercase letter, a number, and a special character.";

    private final UserDAO userDAO;

    public UserService() {
        this(new UserDAO());
    }

    public UserService(UserDAO userDAO) {
        this.userDAO = userDAO;
    }

    public Optional<User> getProfile(int userId) throws SQLException {
        if (userId <= 0) {
            return Optional.empty();
        }
        return userDAO.findById(userId);
    }

    public ProfileResult updateProfile(int userId, String fullName, String email) {
        if (userId <= 0) {
            return ProfileResult.failure("Unauthorized profile update.");
        }
        if (!ValidationUtil.isValidFullName(fullName)) {
            return ProfileResult.failure("Full name must be between 2 and 100 characters.");
        }
        if (!ValidationUtil.isValidEmail(email)) {
            return ProfileResult.failure("Please enter a valid email address.");
        }

        String trimmedName = fullName.trim();
        String normalizedEmail = ValidationUtil.normalizeEmail(email);

        try {
            Optional<User> existingOpt = userDAO.findById(userId);
            if (existingOpt.isEmpty()) {
                return ProfileResult.failure("User account not found.");
            }

            if (userDAO.existsByEmailForOtherUser(normalizedEmail, userId)) {
                return ProfileResult.failure("This email address is already in use by another account.");
            }

            boolean updated = userDAO.updateProfile(userId, trimmedName, normalizedEmail);
            if (!updated) {
                return ProfileResult.failure("Unable to update profile.");
            }

            User user = existingOpt.get();
            user.setFullName(trimmedName);
            user.setEmail(normalizedEmail);
            return ProfileResult.success(user);
        } catch (SQLIntegrityConstraintViolationException e) {
            return ProfileResult.failure("This email address is already in use by another account.");
        } catch (SQLException e) {
            System.err.println("Database error updating profile for userId=" + userId + ": " + e.getMessage());
            return ProfileResult.failure("Unable to update profile right now. Please try again.");
        }
    }

    public ProfileResult changePassword(
            int userId,
            String currentPassword,
            String newPassword,
            String confirmNewPassword) {

        if (userId <= 0) {
            return ProfileResult.failure("Unauthorized password update.");
        }
        if (ValidationUtil.isBlank(currentPassword)) {
            return ProfileResult.failure("Current password is required.");
        }
        if (!ValidationUtil.isStrongPassword(newPassword)) {
            return ProfileResult.failure(PASSWORD_POLICY_MSG);
        }
        if (newPassword.equals(currentPassword)) {
            return ProfileResult.failure("New password must be different from your current password.");
        }
        if (!newPassword.equals(confirmNewPassword)) {
            return ProfileResult.failure("New passwords do not match.");
        }

        try {
            Optional<User> userOpt = userDAO.findById(userId);
            if (userOpt.isEmpty()) {
                return ProfileResult.failure("User account not found.");
            }

            User user = userOpt.get();
            if (!PasswordUtil.verifyPassword(currentPassword, user.getPasswordHash())) {
                return ProfileResult.failure("Current password is incorrect.");
            }

            String newHash = PasswordUtil.hashPassword(newPassword);
            boolean updated = userDAO.updatePasswordHash(userId, newHash);
            if (!updated) {
                return ProfileResult.failure("Unable to update password.");
            }

            user.setPasswordHash(newHash);
            return ProfileResult.success(user);
        } catch (SQLException e) {
            System.err.println("Database error changing password for userId=" + userId + ": " + e.getMessage());
            return ProfileResult.failure("Unable to change password right now. Please try again.");
        }
    }

    public static final class ProfileResult {
        private final boolean success;
        private final User user;
        private final String errorMessage;

        private ProfileResult(boolean success, User user, String errorMessage) {
            this.success = success;
            this.user = user;
            this.errorMessage = errorMessage;
        }

        public static ProfileResult success(User user) {
            return new ProfileResult(true, user, null);
        }

        public static ProfileResult failure(String errorMessage) {
            return new ProfileResult(false, null, errorMessage);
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
