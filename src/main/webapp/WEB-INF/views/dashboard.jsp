<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Dashboard | Personal Expense Tracker</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css" rel="stylesheet">
    <link href="${pageContext.request.contextPath}/assets/css/app.css" rel="stylesheet">
</head>
<body>
<div class="app-shell">
    <%@ include file="partials/sidebar.jspf" %>

    <div class="app-main">
        <!-- Top Navigation -->
        <header class="app-topbar d-flex align-items-center justify-content-between">
            <div class="d-flex align-items-center gap-2">
                <button class="btn btn-outline-secondary btn-sm d-lg-none" type="button"
                        data-bs-toggle="offcanvas" data-bs-target="#mobileNavDrawer" aria-label="Open navigation">
                    <i class="bi bi-list fs-5"></i>
                </button>
                <div>
                    <h1 class="h5 fw-bold mb-0">Financial Dashboard</h1>
                    <div class="text-muted small d-none d-sm-block">Overview of your income, expenses, and balance</div>
                </div>
            </div>

            <div class="d-flex align-items-center gap-3">
                <div class="d-none d-md-flex gap-2">
                    <a href="${pageContext.request.contextPath}/add-transaction?type=INCOME" class="btn btn-success btn-sm">
                        <i class="bi bi-plus-lg me-1"></i>Add Income
                    </a>
                    <a href="${pageContext.request.contextPath}/add-transaction?type=EXPENSE" class="btn btn-danger btn-sm">
                        <i class="bi bi-dash-lg me-1"></i>Add Expense
                    </a>
                </div>
                <div class="d-flex align-items-center gap-2">
                    <span class="avatar-circle">
                        <c:out value="${sessionScope.userFullName.substring(0, 1).toUpperCase()}"/>
                    </span>
                    <div class="d-none d-sm-block lh-sm">
                        <div class="fw-semibold small"><c:out value="${sessionScope.userFullName}"/></div>
                        <div class="text-muted" style="font-size: 0.72rem;"><c:out value="${sessionScope.userEmail}"/></div>
                    </div>
                </div>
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

            <c:if test="${not empty dashboardError}">
                <div class="alert alert-danger d-flex align-items-center small mb-4" role="alert">
                    <i class="bi bi-exclamation-circle-fill me-2"></i>
                    <div><c:out value="${dashboardError}"/></div>
                </div>
            </c:if>

            <!-- Mobile Quick Action Buttons -->
            <div class="d-flex d-md-none gap-2 mb-3">
                <a href="${pageContext.request.contextPath}/add-transaction?type=INCOME" class="btn btn-success btn-sm flex-fill">
                    <i class="bi bi-plus-lg me-1"></i>Add Income
                </a>
                <a href="${pageContext.request.contextPath}/add-transaction?type=EXPENSE" class="btn btn-danger btn-sm flex-fill">
                    <i class="bi bi-dash-lg me-1"></i>Add Expense
                </a>
            </div>

            <!-- 4 Summary Cards -->
            <div class="row g-3 mb-4">
                <div class="col-12 col-sm-6 col-xl-3">
                    <div class="summary-card d-flex align-items-center justify-content-between">
                        <div>
                            <div class="text-muted small fw-medium mb-1">Total Income</div>
                            <div class="h4 fw-bold text-income mb-0">
                                &#8377;<fmt:formatNumber value="${summary.totalIncome}" type="number" minFractionDigits="2" maxFractionDigits="2"/>
                            </div>
                        </div>
                        <span class="summary-icon income"><i class="bi bi-arrow-down-left-circle"></i></span>
                    </div>
                </div>

                <div class="col-12 col-sm-6 col-xl-3">
                    <div class="summary-card d-flex align-items-center justify-content-between">
                        <div>
                            <div class="text-muted small fw-medium mb-1">Total Expenses</div>
                            <div class="h4 fw-bold text-expense mb-0">
                                &#8377;<fmt:formatNumber value="${summary.totalExpenses}" type="number" minFractionDigits="2" maxFractionDigits="2"/>
                            </div>
                        </div>
                        <span class="summary-icon expense"><i class="bi bi-arrow-up-right-circle"></i></span>
                    </div>
                </div>

                <div class="col-12 col-sm-6 col-xl-3">
                    <div class="summary-card d-flex align-items-center justify-content-between">
                        <div>
                            <div class="text-muted small fw-medium mb-1">Available Balance</div>
                            <div class="h4 fw-bold mb-0 ${summary.availableBalance.signum() < 0 ? 'text-expense' : 'text-dark'}">
                                &#8377;<fmt:formatNumber value="${summary.availableBalance}" type="number" minFractionDigits="2" maxFractionDigits="2"/>
                            </div>
                        </div>
                        <span class="summary-icon balance"><i class="bi bi-wallet2"></i></span>
                    </div>
                </div>

                <div class="col-12 col-sm-6 col-xl-3">
                    <div class="summary-card d-flex align-items-center justify-content-between">
                        <div>
                            <div class="text-muted small fw-medium mb-1">Current Month Expenses</div>
                            <div class="h4 fw-bold text-dark mb-0">
                                &#8377;<fmt:formatNumber value="${summary.currentMonthExpenses}" type="number" minFractionDigits="2" maxFractionDigits="2"/>
                            </div>
                        </div>
                        <span class="summary-icon month"><i class="bi bi-calendar-event"></i></span>
                    </div>
                </div>
            </div>

            <!-- Empty State Banner for New Users -->
            <c:if test="${not summary.hasTransactions}">
                <div class="card border-0 shadow-sm rounded-4 p-4 mb-4 text-center">
                    <div class="card-body py-3">
                        <div class="brand-badge mb-3"><i class="bi bi-journal-plus"></i></div>
                        <h2 class="h5 fw-bold mb-2">No transactions recorded yet</h2>
                        <p class="text-muted small mx-auto mb-3" style="max-width: 520px;">
                            Your balances are currently &#8377;0.00. Once you add your first income or expense in Phase 5,
                            your financial summary, charts, and recent activity will appear here automatically.
                        </p>
                        <div class="d-flex justify-content-center gap-2 flex-wrap">
                            <a href="${pageContext.request.contextPath}/add-transaction?type=INCOME" class="btn btn-success btn-sm">
                                <i class="bi bi-plus-lg me-1"></i>Add First Income
                            </a>
                            <a href="${pageContext.request.contextPath}/add-transaction?type=EXPENSE" class="btn btn-outline-danger btn-sm">
                                <i class="bi bi-dash-lg me-1"></i>Add First Expense
                            </a>
                        </div>
                    </div>
                </div>
            </c:if>

            <!-- Charts Row -->
            <div class="row g-3 mb-4">
                <div class="col-12 col-lg-8">
                    <div class="chart-card">
                        <div class="d-flex justify-content-between align-items-center mb-3">
                            <h2 class="h6 fw-bold mb-0">Monthly Income vs Expense</h2>
                            <span class="badge bg-light text-muted border">Last 6 Months</span>
                        </div>
                        <c:choose>
                            <c:when test="${not empty summary.monthlySeries}">
                                <div class="chart-container">
                                    <canvas id="incomeExpenseChart"></canvas>
                                </div>
                            </c:when>
                            <c:otherwise>
                                <div class="chart-container d-flex align-items-center justify-content-center text-muted small">
                                    No monthly income or expense data to display yet.
                                </div>
                            </c:otherwise>
                        </c:choose>
                    </div>
                </div>

                <div class="col-12 col-lg-4">
                    <div class="chart-card">
                        <div class="d-flex justify-content-between align-items-center mb-3">
                            <h2 class="h6 fw-bold mb-0">Expenses by Category</h2>
                            <span class="badge bg-light text-muted border">All Time</span>
                        </div>
                        <c:choose>
                            <c:when test="${not empty summary.expenseByCategory}">
                                <div class="chart-container">
                                    <canvas id="categoryDoughnutChart"></canvas>
                                </div>
                            </c:when>
                            <c:otherwise>
                                <div class="chart-container d-flex align-items-center justify-content-center text-muted small">
                                    No expense categories recorded yet.
                                </div>
                            </c:otherwise>
                        </c:choose>
                    </div>
                </div>
            </div>

            <!-- Spending Trend + Recent Transactions -->
            <div class="row g-3">
                <div class="col-12 col-lg-5">
                    <div class="chart-card">
                        <div class="d-flex justify-content-between align-items-center mb-3">
                            <h2 class="h6 fw-bold mb-0">Monthly Spending Trend</h2>
                            <span class="badge bg-light text-muted border">Expenses</span>
                        </div>
                        <c:choose>
                            <c:when test="${not empty summary.monthlySeries}">
                                <div class="chart-container">
                                    <canvas id="spendingTrendChart"></canvas>
                                </div>
                            </c:when>
                            <c:otherwise>
                                <div class="chart-container d-flex align-items-center justify-content-center text-muted small">
                                    Spending trend will appear after your first expense.
                                </div>
                            </c:otherwise>
                        </c:choose>
                    </div>
                </div>

                <div class="col-12 col-lg-7">
                    <div class="chart-card">
                        <div class="d-flex justify-content-between align-items-center mb-3">
                            <h2 class="h6 fw-bold mb-0">Recent Transactions</h2>
                            <a href="${pageContext.request.contextPath}/transactions" class="small text-decoration-none fw-medium">
                                View all <i class="bi bi-arrow-right"></i>
                            </a>
                        </div>

                        <c:choose>
                            <c:when test="${not empty summary.recentTransactions}">
                                <div class="table-responsive">
                                    <table class="table table-hover align-middle small mb-0">
                                        <thead class="table-light">
                                            <tr>
                                                <th>Type</th>
                                                <th>Category</th>
                                                <th>Date</th>
                                                <th>Description</th>
                                                <th class="text-end">Amount</th>
                                            </tr>
                                        </thead>
                                        <tbody>
                                            <c:forEach var="tx" items="${summary.recentTransactions}">
                                                <tr>
                                                    <td>
                                                        <span class="badge ${tx.transactionType == 'INCOME' ? 'badge-income' : 'badge-expense'}">
                                                            <c:out value="${tx.transactionType}"/>
                                                        </span>
                                                    </td>
                                                    <td class="fw-medium"><c:out value="${tx.categoryName}"/></td>
                                                    <td class="text-muted"><fmt:formatDate value="${tx.transactionDate}" pattern="dd MMM yyyy"/></td>
                                                    <td class="text-muted text-truncate" style="max-width: 180px;">
                                                        <c:out value="${empty tx.description ? '—' : tx.description}"/>
                                                    </td>
                                                    <td class="text-end fw-semibold ${tx.transactionType == 'INCOME' ? 'text-income' : 'text-expense'}">
                                                        ${tx.transactionType == 'INCOME' ? '+' : '-'}&#8377;<fmt:formatNumber value="${tx.amount}" type="number" minFractionDigits="2" maxFractionDigits="2"/>
                                                    </td>
                                                </tr>
                                            </c:forEach>
                                        </tbody>
                                    </table>
                                </div>
                            </c:when>
                            <c:otherwise>
                                <div class="text-center text-muted small py-5">
                                    No recent transactions to display.
                                </div>
                            </c:otherwise>
                        </c:choose>
                    </div>
                </div>
            </div>
        </main>
    </div>
</div>

<script>
    window.DASHBOARD_DATA = {
        monthLabels: ${monthLabelsJson},
        monthlyIncome: ${monthlyIncomeJson},
        monthlyExpense: ${monthlyExpenseJson},
        categoryLabels: ${categoryLabelsJson},
        categoryAmounts: ${categoryAmountsJson}
    };
</script>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
<script src="https://cdn.jsdelivr.net/npm/chart.js@4.4.4/dist/chart.umd.min.js"></script>
<script src="${pageContext.request.contextPath}/assets/js/dashboard.js"></script>
</body>
</html>
