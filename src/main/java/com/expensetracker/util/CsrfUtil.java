package com.expensetracker.util;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * Generates and validates per-session CSRF tokens for state-changing POST requests.
 */
public final class CsrfUtil {

    public static final String SESSION_TOKEN_ATTR = "csrfToken";
    public static final String FORM_PARAM_NAME = "_csrf";

    private static final SecureRandom RANDOM = new SecureRandom();

    private CsrfUtil() {
        // Utility class
    }

    /**
     * Returns the current session's CSRF token, creating one if absent.
     */
    public static String getOrCreateToken(HttpServletRequest request) {
        HttpSession session = request.getSession(true);
        String token = (String) session.getAttribute(SESSION_TOKEN_ATTR);
        if (token == null || token.isEmpty()) {
            token = generateToken();
            session.setAttribute(SESSION_TOKEN_ATTR, token);
        }
        return token;
    }

    /**
     * Rotates the CSRF token on the current session (e.g., after login).
     */
    public static String rotateToken(HttpSession session) {
        String token = generateToken();
        session.setAttribute(SESSION_TOKEN_ATTR, token);
        return token;
    }

    /**
     * Constant-time comparison between session CSRF token and submitted form parameter.
     */
    public static boolean isValid(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return false;
        }
        String sessionToken = (String) session.getAttribute(SESSION_TOKEN_ATTR);
        String submittedToken = request.getParameter(FORM_PARAM_NAME);
        if (sessionToken == null || submittedToken == null) {
            return false;
        }
        return MessageDigest.isEqual(
            sessionToken.getBytes(java.nio.charset.StandardCharsets.UTF_8),
            submittedToken.getBytes(java.nio.charset.StandardCharsets.UTF_8)
        );
    }

    private static String generateToken() {
        byte[] bytes = new byte[32];
        RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }
}
