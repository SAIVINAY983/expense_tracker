<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Personal Expense Tracker - Setup Verification</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body class="bg-light d-flex align-items-center justify-content-center min-vh-100">
    <div class="card shadow-sm border-0 rounded-4 p-4" style="max-width: 540px; width: 100%;">
        <div class="card-body">
            <span class="badge bg-primary-subtle text-primary mb-2">Phase 1 &bull; Project Initialized</span>
            <h1 class="h4 fw-bold text-dark mb-2">Personal Expense Tracker</h1>
            <p class="text-muted mb-4">
                The Maven web application, Java 17 configuration, and Apache Tomcat 10.1 servlet container are running.
            </p>
            <ul class="list-group list-group-flush mb-4 small">
                <li class="list-group-item d-flex justify-content-between px-0">
                    <span class="text-muted">Java Version</span>
                    <span class="fw-semibold"><%= System.getProperty("java.version") %></span>
                </li>
                <li class="list-group-item d-flex justify-content-between px-0">
                    <span class="text-muted">Server Info</span>
                    <span class="fw-semibold"><%= application.getServerInfo() %></span>
                </li>
                <li class="list-group-item d-flex justify-content-between px-0">
                    <span class="text-muted">Context Path</span>
                    <span class="fw-semibold"><%= request.getContextPath().isEmpty() ? "/" : request.getContextPath() %></span>
                </li>
            </ul>
            <a href="<%= request.getContextPath() %>/health" class="btn btn-primary w-100">
                Check /health Servlet Endpoint
            </a>
        </div>
    </div>
</body>
</html>
