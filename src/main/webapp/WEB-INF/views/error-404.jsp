<%@ page contentType="text/html;charset=UTF-8" language="java" isErrorPage="true" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Page Not Found | Personal Expense Tracker</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css" rel="stylesheet">
    <link href="${pageContext.request.contextPath}/assets/css/app.css" rel="stylesheet">
</head>
<body>
<div class="auth-wrapper">
    <div class="auth-card text-center">
        <div class="brand-badge mb-3"><i class="bi bi-compass"></i></div>
        <h1 class="h3 fw-bold mb-2">404 &mdash; Page Not Found</h1>
        <p class="text-muted small mb-4">
            The page you are looking for does not exist or may have been moved.
        </p>
        <a href="${pageContext.request.contextPath}/dashboard" class="btn btn-primary w-100">
            <i class="bi bi-house-door me-1"></i>Return to Dashboard
        </a>
    </div>
</div>
</body>
</html>
