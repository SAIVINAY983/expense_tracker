package com.expensetracker.service;

import com.expensetracker.dao.UserDAO;
import com.expensetracker.model.User;
import com.expensetracker.service.AuthService.AuthResult;
import com.expensetracker.util.PasswordUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for Phase 3 authentication, validation, BCrypt hashing,
 * duplicate email prevention, and generic login error behavior.
 */
class AuthServiceTest {

    private InMemoryUserDAO userDAO;
    private AuthService authService;

    @BeforeEach
    void setUp() {
        userDAO = new InMemoryUserDAO();
        authService = new AuthService(userDAO);
    }

    @Test
    void register_validInput_hashesPasswordAndCreatesUser() {
        AuthResult result = authService.register(
            "Aarav Sharma",
            "Aarav@Example.com",
            "Strong@123",
            "Strong@123"
        );

        assertTrue(result.isSuccess());
        assertNotNull(result.getUser());
        assertEquals("aarav@example.com", result.getUser().getEmail());
        assertNotEquals("Strong@123", result.getUser().getPasswordHash());
        assertTrue(result.getUser().getPasswordHash().startsWith("$2a$"));
        assertTrue(PasswordUtil.verifyPassword("Strong@123", result.getUser().getPasswordHash()));
    }

    @Test
    void register_duplicateEmail_failsSafely() {
        authService.register("Aarav Sharma", "aarav@example.com", "Strong@123", "Strong@123");

        AuthResult duplicate = authService.register(
            "Another User",
            "AARAV@example.com",
            "Strong@123",
            "Strong@123"
        );

        assertFalse(duplicate.isSuccess());
        assertEquals("An account with this email already exists.", duplicate.getErrorMessage());
    }

    @Test
    void register_invalidEmail_fails() {
        AuthResult result = authService.register(
            "Aarav Sharma",
            "not-an-email",
            "Strong@123",
            "Strong@123"
        );

        assertFalse(result.isSuccess());
        assertEquals("Please enter a valid email address.", result.getErrorMessage());
    }

    @Test
    void register_weakPassword_fails() {
        AuthResult result = authService.register(
            "Aarav Sharma",
            "aarav@example.com",
            "weak123",
            "weak123"
        );

        assertFalse(result.isSuccess());
        assertTrue(result.getErrorMessage().contains("at least 8 characters"));
    }

    @Test
    void register_mismatchedPasswords_fails() {
        AuthResult result = authService.register(
            "Aarav Sharma",
            "aarav@example.com",
            "Strong@123",
            "Different@123"
        );

        assertFalse(result.isSuccess());
        assertEquals("Passwords do not match.", result.getErrorMessage());
    }

    @Test
    void login_validCredentials_succeeds() {
        authService.register("Aarav Sharma", "aarav@example.com", "Strong@123", "Strong@123");

        AuthResult loginResult = authService.login("aarav@example.com", "Strong@123");

        assertTrue(loginResult.isSuccess());
        assertNotNull(loginResult.getUser());
        assertEquals("Aarav Sharma", loginResult.getUser().getFullName());
    }

    @Test
    void login_incorrectPassword_returnsGenericError() {
        authService.register("Aarav Sharma", "aarav@example.com", "Strong@123", "Strong@123");

        AuthResult wrongPass = authService.login("aarav@example.com", "Wrong@123");
        AuthResult unknownEmail = authService.login("unknown@example.com", "Wrong@123");

        assertFalse(wrongPass.isSuccess());
        assertFalse(unknownEmail.isSuccess());
        assertEquals("Invalid email or password.", wrongPass.getErrorMessage());
        assertEquals(unknownEmail.getErrorMessage(), wrongPass.getErrorMessage());
    }

    @Test
    void login_sqlInjectionPayload_rejectedSafely() {
        authService.register("Aarav Sharma", "aarav@example.com", "Strong@123", "Strong@123");

        AuthResult sqli = authService.login("' OR '1'='1' --", "anything");

        assertFalse(sqli.isSuccess());
        assertEquals("Invalid email or password.", sqli.getErrorMessage());
    }

    @Test
    void users_isolatedAndSaltedIndependently() {
        AuthResult userA = authService.register("User A", "a@example.com", "Strong@123", "Strong@123");
        AuthResult userB = authService.register("User B", "b@example.com", "Strong@123", "Strong@123");

        assertTrue(userA.isSuccess());
        assertTrue(userB.isSuccess());
        assertNotEquals(userA.getUser().getId(), userB.getUser().getId());
        assertNotEquals(userA.getUser().getPasswordHash(), userB.getUser().getPasswordHash());

        AuthResult loginA = authService.login("a@example.com", "Strong@123");
        assertTrue(loginA.isSuccess());
        assertEquals(userA.getUser().getId(), loginA.getUser().getId());
        assertEquals("a@example.com", loginA.getUser().getEmail());
    }

    /**
     * Simple in-memory UserDAO stub for fast unit testing without requiring a live DB.
     */
    private static class InMemoryUserDAO extends UserDAO {
        private final Map<String, User> byEmail = new HashMap<>();
        private int seq = 1;

        @Override
        public Optional<User> findByEmail(String email) throws SQLException {
            return Optional.ofNullable(byEmail.get(email));
        }

        @Override
        public boolean existsByEmail(String email) throws SQLException {
            return byEmail.containsKey(email);
        }

        @Override
        public User createUser(User user) throws SQLException {
            user.setId(seq++);
            byEmail.put(user.getEmail(), user);
            return user;
        }
    }
}
