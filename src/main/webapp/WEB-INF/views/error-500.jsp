<%@ page contentType="text/html;charset=UTF-8" language="java" isErrorPage="true" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Server Error | Personal Expense Tracker</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css" rel="stylesheet">
    <link href="${pageContext.request.contextPath}/assets/css/app.css" rel="stylesheet">
</head>
<body>
<div class="auth-wrapper">
    <div class="auth-card text-center">
        <div class="brand-badge mb-3 text-danger" style="background: rgba(220,38,38,0.1);">
            <i class="bi bi-exclamation-octagon"></i>
        </div>
        <h1 class="h3 fw-bold mb-2">Something Went Wrong</h1>
        <p class="text-muted small mb-4">
            We encountered an unexpected error while processing your request. Please try again.
        </p>
        <a href="${pageContext.request.contextPath}/dashboard" class="btn btn-primary w-100">
            <i class="bi bi-arrow-left me-1"></i>Back to Dashboard
        </a>
    </div>
</div>
</body>
</html>
