<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Create Account | Personal Expense Tracker</title>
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
            <h1 class="h4 fw-bold mb-1">Create your account</h1>
            <p class="text-muted small mb-0">Start tracking your income and expenses securely</p>
        </div>

        <c:if test="${not empty error}">
            <div class="alert alert-danger d-flex align-items-center py-2 px-3 small" role="alert">
                <i class="bi bi-exclamation-circle-fill me-2"></i>
                <div><c:out value="${error}"/></div>
            </div>
        </c:if>

        <form method="post" action="${pageContext.request.contextPath}/register" data-auth-form novalidate>
            <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>">

            <div class="mb-3">
                <label for="fullName" class="form-label">Full name</label>
                <input type="text"
                       class="form-control"
                       id="fullName"
                       name="fullName"
                       value="<c:out value='${fullName}'/>"
                       placeholder="e.g. Aarav Sharma"
                       minlength="2"
                       maxlength="100"
                       required
                       autocomplete="name">
            </div>

            <div class="mb-3">
                <label for="email" class="form-label">Email address</label>
                <input type="email"
                       class="form-control"
                       id="email"
                       name="email"
                       value="<c:out value='${email}'/>"
                       placeholder="you@example.com"
                       maxlength="150"
                       required
                       autocomplete="email">
            </div>

            <div class="mb-3">
                <label for="password" class="form-label">Password</label>
                <div class="input-group">
                    <input type="password"
                           class="form-control"
                           id="password"
                           name="password"
                           placeholder="Create a strong password"
                           minlength="8"
                           required
                           autocomplete="new-password">
                    <button class="btn password-toggle-btn" type="button" data-toggle-password="password" aria-label="Show password">
                        <i class="bi bi-eye"></i>
                    </button>
                </div>
                <div class="strength-bar mt-2">
                    <div id="passwordStrengthFill" class="strength-bar-fill"></div>
                </div>
                <div id="passwordStrengthText" class="form-text text-muted">
                    Min 8 chars with uppercase, lowercase, number, and symbol.
                </div>
            </div>

            <div class="mb-4">
                <label for="confirmPassword" class="form-label">Confirm password</label>
                <div class="input-group">
                    <input type="password"
                           class="form-control"
                           id="confirmPassword"
                           name="confirmPassword"
                           placeholder="Re-enter your password"
                           minlength="8"
                           required
                           autocomplete="new-password">
                    <button class="btn password-toggle-btn" type="button" data-toggle-password="confirmPassword" aria-label="Show password">
                        <i class="bi bi-eye"></i>
                    </button>
                </div>
            </div>

            <button type="submit" class="btn btn-primary w-100" data-loading-text="Creating account...">
                Create Account
            </button>
        </form>

        <p class="text-center text-muted small mt-4 mb-0">
            Already have an account?
            <a href="${pageContext.request.contextPath}/login" class="fw-semibold text-decoration-none">Sign in</a>
        </p>
    </div>
</div>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
<script src="${pageContext.request.contextPath}/assets/js/auth.js"></script>
</body>
</html>
