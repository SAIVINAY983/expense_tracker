<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Sign In | Personal Expense Tracker</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css" rel="stylesheet">
    <link href="${pageContext.request.contextPath}/assets/css/app.css" rel="stylesheet">
</head>
<body>
<div class="auth-wrapper">
    <div class="auth-card">
        <div class="text-center mb-4">
            <div class="brand-badge mb-3">
                <i class="bi bi-wallet2"></i>
            </div>
            <h1 class="h4 fw-bold mb-1">Welcome back</h1>
            <p class="text-muted small mb-0">Sign in to your Personal Expense Tracker</p>
        </div>

        <c:if test="${not empty error}">
            <div class="alert alert-danger d-flex align-items-center py-2 px-3 small" role="alert">
                <i class="bi bi-exclamation-circle-fill me-2"></i>
                <div><c:out value="${error}"/></div>
            </div>
        </c:if>

        <c:if test="${not empty success}">
            <div class="alert alert-success d-flex align-items-center py-2 px-3 small" role="alert">
                <i class="bi bi-check-circle-fill me-2"></i>
                <div><c:out value="${success}"/></div>
            </div>
        </c:if>

        <form method="post" action="${pageContext.request.contextPath}/login" data-auth-form novalidate>
            <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>">

            <div class="mb-3">
                <label for="email" class="form-label">Email address</label>
                <input type="email"
                       class="form-control"
                       id="email"
                       name="email"
                       value="<c:out value='${email}'/>"
                       placeholder="you@example.com"
                       required
                       autocomplete="email">
            </div>

            <div class="mb-3">
                <div class="d-flex justify-content-between align-items-center">
                    <label for="password" class="form-label mb-1">Password</label>
                    <a href="#" class="small text-decoration-none" data-bs-toggle="modal" data-bs-target="#forgotPasswordModal">
                        Forgot password?
                    </a>
                </div>
                <div class="input-group">
                    <input type="password"
                           class="form-control"
                           id="password"
                           name="password"
                           placeholder="Enter your password"
                           required
                           autocomplete="current-password">
                    <button class="btn password-toggle-btn" type="button" data-toggle-password="password" aria-label="Show password">
                        <i class="bi bi-eye"></i>
                    </button>
                </div>
            </div>

            <div class="mb-4 form-check">
                <input type="checkbox" class="form-check-input" id="rememberMe" name="rememberMe">
                <label class="form-check-label small text-muted" for="rememberMe">Keep me signed in for 7 days</label>
            </div>

            <button type="submit" class="btn btn-primary w-100" data-loading-text="Signing in...">
                Sign In
            </button>
        </form>

        <p class="text-center text-muted small mt-4 mb-0">
            Don't have an account?
            <a href="${pageContext.request.contextPath}/register" class="fw-semibold text-decoration-none">Create account</a>
        </p>
    </div>
</div>

<!-- Forgot Password Modal -->
<div class="modal fade" id="forgotPasswordModal" tabindex="-1" aria-labelledby="forgotPasswordLabel" aria-hidden="true">
    <div class="modal-dialog modal-dialog-centered">
        <div class="modal-content border-0 shadow">
            <div class="modal-header border-bottom-0">
                <h5 class="modal-title fw-bold" id="forgotPasswordLabel">Password Reset</h5>
                <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Close"></button>
            </div>
            <div class="modal-body text-muted small pt-0">
                Password recovery via email is not enabled in this local Core Java deployment.
                If you are signed in, you can update your password from the Profile page, or contact your system administrator.
            </div>
            <div class="modal-footer border-top-0">
                <button type="button" class="btn btn-secondary btn-sm" data-bs-dismiss="modal">Close</button>
            </div>
        </div>
    </div>
</div>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
<script src="${pageContext.request.contextPath}/assets/js/auth.js"></script>
</body>
</html>
