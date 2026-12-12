package com.expensetracker.util;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for CSRF token generation and validation.
 */
class CsrfUtilTest {

    @Test
    void isValid_rejectsMissingOrMismatchedTokens_andAcceptsMatchingToken() {
        Map<String, Object> sessionAttrs = new HashMap<>();
        HttpSession session = (HttpSession) Proxy.newProxyInstance(
            HttpSession.class.getClassLoader(),
            new Class[]{HttpSession.class},
            (proxy, method, args) -> switch (method.getName()) {
                case "getAttribute" -> sessionAttrs.get(args[0]);
                case "setAttribute" -> {
                    sessionAttrs.put((String) args[0], args[1]);
                    yield null;
                }
                default -> null;
            }
        );

        HttpServletRequest missingTokenReq = mockRequest(session, null);
        String token = CsrfUtil.getOrCreateToken(missingTokenReq);
        assertNotNull(token);
        assertFalse(CsrfUtil.isValid(missingTokenReq), "Missing CSRF parameter must be rejected");

        HttpServletRequest wrongTokenReq = mockRequest(session, "tampered-token");
        assertFalse(CsrfUtil.isValid(wrongTokenReq), "Mismatched CSRF parameter must be rejected");

        HttpServletRequest validReq = mockRequest(session, token);
        assertTrue(CsrfUtil.isValid(validReq), "Matching CSRF token must succeed");
    }

    private HttpServletRequest mockRequest(HttpSession session, String csrfParam) {
        return (HttpServletRequest) Proxy.newProxyInstance(
            HttpServletRequest.class.getClassLoader(),
            new Class[]{HttpServletRequest.class},
            (proxy, method, args) -> switch (method.getName()) {
                case "getSession" -> session;
                case "getParameter" -> CsrfUtil.FORM_PARAM_NAME.equals(args[0]) ? csrfParam : null;
                default -> null;
            }
        );
    }
}
