package com.expensetracker.service;

import com.expensetracker.dao.UserDAO;
import com.expensetracker.model.User;
import com.expensetracker.service.AuthService.AuthResult;
import com.expensetracker.service.UserService.ProfileResult;
import com.expensetracker.util.PasswordUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for Phase 8 UserService: profile loading, profile updates,
 * duplicate email & validation checks, password change, BCrypt hashing,
 * and old-password invalidation.
 */
class UserServiceTest {

    private InMemoryUserDAO userDAO;
    private UserService userService;
    private AuthService authService;

    @BeforeEach
    void setUp() {
        userDAO = new InMemoryUserDAO();
        userService = new UserService(userDAO);
        authService = new AuthService(userDAO);

        authService.register("Aarav Sharma", "aarav@example.com", "OldPass@123", "OldPass@123");
        authService.register("Priya Patel", "priya@example.com", "Priya@123", "Priya@123");
    }

    @Test
    void getProfile_loadsAuthenticatedUser() throws SQLException {
        Optional<User> profile = userService.getProfile(1);
        assertTrue(profile.isPresent());
        assertEquals("Aarav Sharma", profile.get().getFullName());
        assertEquals("aarav@example.com", profile.get().getEmail());
        assertNotNull(profile.get().getCreatedAt());
    }

    @Test
    void updateProfile_validNameAndEmail_succeeds() {
        ProfileResult res = userService.updateProfile(1, "Aarav K. Sharma", "Aarav.New@Example.com");
        assertTrue(res.isSuccess());
        assertEquals("Aarav K. Sharma", res.getUser().getFullName());
        assertEquals("aarav.new@example.com", res.getUser().getEmail());
    }

    @Test
    void updateProfile_invalidInputsAndDuplicateAndUnauthorized_rejected() {
        // Invalid email
        ProfileResult badEmail = userService.updateProfile(1, "Aarav", "bad-email");
        assertFalse(badEmail.isSuccess());

        // Duplicate email belonging to user 2
        ProfileResult dupEmail = userService.updateProfile(1, "Aarav", "priya@example.com");
        assertFalse(dupEmail.isSuccess());
        assertEquals("This email address is already in use by another account.", dupEmail.getErrorMessage());

        // Blank full name
        ProfileResult blankName = userService.updateProfile(1, "   ", "aarav@example.com");
        assertFalse(blankName.isSuccess());

        // Non-existent / unauthorized userId
        ProfileResult unknownUser = userService.updateProfile(999, "Hacker", "hacker@example.com");
        assertFalse(unknownUser.isSuccess());
    }

    @Test
    void changePassword_validatesCurrentPassword_hashesNewPassword_andInvalidatesOldPassword() {
        // Wrong current password
        ProfileResult wrongCurrent = userService.changePassword(1, "Wrong@123", "NewPass@123", "NewPass@123");
        assertFalse(wrongCurrent.isSuccess());
        assertEquals("Current password is incorrect.", wrongCurrent.getErrorMessage());

        // Mismatched confirmation
        ProfileResult mismatch = userService.changePassword(1, "OldPass@123", "NewPass@123", "Other@123");
        assertFalse(mismatch.isSuccess());

        // Identical to current password
        ProfileResult samePass = userService.changePassword(1, "OldPass@123", "OldPass@123", "OldPass@123");
        assertFalse(samePass.isSuccess());
        assertEquals("New password must be different from your current password.", samePass.getErrorMessage());

        // Weak new password
        ProfileResult weakPass = userService.changePassword(1, "OldPass@123", "weak", "weak");
        assertFalse(weakPass.isSuccess());

        // Valid password change
        ProfileResult changed = userService.changePassword(1, "OldPass@123", "NewPass@456", "NewPass@456");
        assertTrue(changed.isSuccess());
        assertTrue(changed.getUser().getPasswordHash().startsWith("$2a$"));
        assertTrue(PasswordUtil.verifyPassword("NewPass@456", changed.getUser().getPasswordHash()));

        // Old password no longer authenticates
        AuthResult oldLogin = authService.login("aarav@example.com", "OldPass@123");
        assertFalse(oldLogin.isSuccess());

        // New password authenticates
        AuthResult newLogin = authService.login("aarav@example.com", "NewPass@456");
        assertTrue(newLogin.isSuccess());
    }

    private static class InMemoryUserDAO extends UserDAO {
        private final Map<Integer, User> byId = new HashMap<>();
        private int seq = 1;

        @Override
        public Optional<User> findByEmail(String email) {
            return byId.values().stream()
                .filter(u -> u.getEmail().equals(email))
                .findFirst();
        }

        @Override
        public Optional<User> findById(int userId) {
            return Optional.ofNullable(byId.get(userId));
        }

        @Override
        public boolean existsByEmail(String email) {
            return findByEmail(email).isPresent();
        }

        @Override
        public boolean existsByEmailForOtherUser(String email, int excludeUserId) {
            return byId.values().stream()
                .anyMatch(u -> u.getId() != excludeUserId && u.getEmail().equals(email));
        }

        @Override
        public User createUser(User user) {
            user.setId(seq++);
            user.setCreatedAt(Timestamp.from(Instant.now()));
            byId.put(user.getId(), user);
            return user;
        }

        @Override
        public boolean updateProfile(int userId, String fullName, String email) {
            User u = byId.get(userId);
            if (u == null) return false;
            u.setFullName(fullName);
            u.setEmail(email);
            return true;
        }

        @Override
        public boolean updatePasswordHash(int userId, String newPasswordHash) {
            User u = byId.get(userId);
            if (u == null) return false;
            u.setPasswordHash(newPasswordHash);
            return true;
        }
    }
}
