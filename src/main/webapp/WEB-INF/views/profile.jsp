<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Profile &amp; Settings | Personal Expense Tracker</title>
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
                    <h1 class="h5 fw-bold mb-0">Profile &amp; Account Settings</h1>
                    <div class="text-muted small d-none d-sm-block">Manage your personal details and account security</div>
                </div>
            </div>
            <div class="d-flex align-items-center gap-2">
                <span class="avatar-circle">
                    <c:out value="${sessionScope.userFullName.substring(0, 1).toUpperCase()}"/>
                </span>
                <span class="d-none d-sm-inline fw-semibold small"><c:out value="${sessionScope.userFullName}"/></span>
            </div>
        </header>

        <main class="p-3 p-md-4">
            <c:if test="${not empty flashSuccess}">
                <div class="alert alert-success alert-dismissible fade show d-flex align-items-center small mb-4" role="alert">
                    <i class="bi bi-check-circle-fill me-2"></i>
                    <div><c:out value="${flashSuccess}"/></div>
                    <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close"></button>
                </div>
            </c:if>

            <c:if test="${not empty flashError}">
                <div class="alert alert-danger alert-dismissible fade show d-flex align-items-center small mb-4" role="alert">
                    <i class="bi bi-exclamation-circle-fill me-2"></i>
                    <div><c:out value="${flashError}"/></div>
                    <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close"></button>
                </div>
            </c:if>

            <c:if test="${not empty error}">
                <div class="alert alert-danger d-flex align-items-center small mb-4" role="alert">
                    <i class="bi bi-exclamation-circle-fill me-2"></i>
                    <div><c:out value="${error}"/></div>
                </div>
            </c:if>

            <div class="row g-4">
                <!-- Personal Information Update Form -->
                <div class="col-12 col-lg-7">
                    <div class="chart-card">
                        <h2 class="h6 fw-bold mb-1">Personal Information</h2>
                        <p class="text-muted small mb-4">Update your display name or email address.</p>

                        <form method="post" action="${pageContext.request.contextPath}/profile/update" data-auth-form novalidate>
                            <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>">

                            <div class="mb-3">
                                <label for="fullName" class="form-label">Full name</label>
                                <input type="text"
                                       class="form-control"
                                       id="fullName"
                                       name="fullName"
                                       value="<c:out value='${fullName}'/>"
                                       minlength="2"
                                       maxlength="100"
                                       required>
                            </div>

                            <div class="mb-4">
                                <label for="email" class="form-label">Email address</label>
                                <input type="email"
                                       class="form-control"
                                       id="email"
                                       name="email"
                                       value="<c:out value='${email}'/>"
                                       maxlength="150"
                                       required>
                            </div>

                            <div class="d-flex justify-content-end">
                                <button type="submit" class="btn btn-primary px-4" data-loading-text="Saving...">
                                    <i class="bi bi-check2-circle me-1"></i>Save Changes
                                </button>
                            </div>
                        </form>
                    </div>
                </div>

                <!-- Account Overview & Security -->
                <div class="col-12 col-lg-5">
                    <div class="chart-card mb-4">
                        <h2 class="h6 fw-bold mb-3">Account Overview</h2>
                        <ul class="list-group list-group-flush small">
                            <li class="list-group-item d-flex justify-content-between px-0">
                                <span class="text-muted">Full Name</span>
                                <span class="fw-semibold"><c:out value="${profileUser.fullName}"/></span>
                            </li>
                            <li class="list-group-item d-flex justify-content-between px-0">
                                <span class="text-muted">Email</span>
                                <span class="fw-semibold"><c:out value="${profileUser.email}"/></span>
                            </li>
                            <li class="list-group-item d-flex justify-content-between px-0">
                                <span class="text-muted">Member Since</span>
                                <span class="fw-semibold">
                                    <c:choose>
                                        <c:when test="${not empty profileUser.createdAt}">
                                            <fmt:formatDate value="${profileUser.createdAt}" pattern="dd MMM yyyy"/>
                                        </c:when>
                                        <c:otherwise>—</c:otherwise>
                                    </c:choose>
                                </span>
                            </li>
                        </ul>
                    </div>

                    <div class="chart-card">
                        <h2 class="h6 fw-bold mb-1">Security &amp; Password</h2>
                        <p class="text-muted small mb-3">
                            Keep your account secure by using a strong password. Changing your password will sign you out of your current session.
                        </p>
                        <div class="d-flex flex-wrap gap-2">
                            <a href="${pageContext.request.contextPath}/profile/password" class="btn btn-outline-primary btn-sm">
                                <i class="bi bi-shield-lock me-1"></i>Change Password
                            </a>
                            <form method="post" action="${pageContext.request.contextPath}/logout" class="m-0">
                                <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>">
                                <button type="submit" class="btn btn-outline-danger btn-sm">
                                    <i class="bi bi-box-arrow-right me-1"></i>Logout
                                </button>
                            </form>
                        </div>
                    </div>
                </div>
            </div>
        </main>
    </div>
</div>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
<script src="${pageContext.request.contextPath}/assets/js/auth.js"></script>
</body>
</html>
