<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Change Password | Personal Expense Tracker</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css" rel="stylesheet">
    <link href="${pageContext.request.contextPath}/assets/css/app.css" rel="stylesheet">
</head>
<body>
<div class="app-shell">
    <%@ include file="partials/sidebar.jspf" %>

    <div class="app-main">
        <header class="app-topbar d-flex align-items-center justify-content-between">
            <div class="d-flex align-items-center gap-2">
                <button class="btn btn-outline-secondary btn-sm d-lg-none" type="button"
                        data-bs-toggle="offcanvas" data-bs-target="#mobileNavDrawer" aria-label="Open navigation">
                    <i class="bi bi-list fs-5"></i>
                </button>
                <div>
                    <h1 class="h5 fw-bold mb-0">Change Password</h1>
                    <div class="text-muted small d-none d-sm-block">Update your account password securely</div>
                </div>
            </div>
            <a href="${pageContext.request.contextPath}/profile" class="btn btn-light border btn-sm">
                <i class="bi bi-arrow-left me-1"></i>Back to Profile
            </a>
        </header>

        <main class="p-3 p-md-4">
            <div class="card border-0 shadow-sm rounded-4 p-3 p-md-4 mx-auto" style="max-width: 560px;">
                <div class="card-body">
                    <h2 class="h5 fw-bold mb-1">Update Password</h2>
                    <p class="text-muted small mb-4">
                        After changing your password, your current session will be invalidated and you will need to sign in again.
                    </p>

                    <c:if test="${not empty error}">
                        <div class="alert alert-danger d-flex align-items-center py-2 px-3 small mb-4" role="alert">
                            <i class="bi bi-exclamation-circle-fill me-2"></i>
                            <div><c:out value="${error}"/></div>
                        </div>
                    </c:if>

                    <form method="post" action="${pageContext.request.contextPath}/profile/password" data-auth-form novalidate>
                        <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>">

                        <div class="mb-3">
                            <label for="currentPassword" class="form-label">Current password</label>
                            <div class="input-group">
                                <input type="password"
                                       class="form-control"
                                       id="currentPassword"
                                       name="currentPassword"
                                       required
                                       autocomplete="current-password">
                                <button class="btn password-toggle-btn" type="button" data-toggle-password="currentPassword" aria-label="Show password">
                                    <i class="bi bi-eye"></i>
                                </button>
                            </div>
                        </div>

                        <div class="mb-3">
                            <label for="password" class="form-label">New password</label>
                            <div class="input-group">
                                <input type="password"
                                       class="form-control"
                                       id="password"
                                       name="newPassword"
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
                            <label for="confirmNewPassword" class="form-label">Confirm new password</label>
                            <div class="input-group">
                                <input type="password"
                                       class="form-control"
                                       id="confirmNewPassword"
                                       name="confirmNewPassword"
                                       minlength="8"
                                       required
                                       autocomplete="new-password">
                                <button class="btn password-toggle-btn" type="button" data-toggle-password="confirmNewPassword" aria-label="Show password">
                                    <i class="bi bi-eye"></i>
                                </button>
                            </div>
                        </div>

                        <div class="d-flex gap-2 justify-content-end">
                            <a href="${pageContext.request.contextPath}/profile" class="btn btn-light border px-4">
                                Cancel
                            </a>
                            <button type="submit" class="btn btn-primary px-4" data-loading-text="Updating...">
                                <i class="bi bi-shield-check me-1"></i>Update Password
                            </button>
                        </div>
                    </form>
                </div>
            </div>
        </main>
    </div>
</div>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
<script src="${pageContext.request.contextPath}/assets/js/auth.js"></script>
</body>
</html>
