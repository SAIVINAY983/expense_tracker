<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Reports &amp; Analytics | Personal Expense Tracker</title>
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
                    <h1 class="h5 fw-bold mb-0">Reports &amp; Analytics</h1>
                    <div class="text-muted small d-none d-sm-block">
                        Period: <strong><c:out value="${report.periodLabel}"/></strong>
                    </div>
                </div>
            </div>

            <div class="d-flex gap-2">
                <c:url var="exportCsvUrl" value="/reports/export">
                    <c:param name="period" value="${selectedPeriod}"/>
                    <c:param name="fromDate" value="${fromDate}"/>
                    <c:param name="toDate" value="${toDate}"/>
                </c:url>
                <a href="${exportCsvUrl}" class="btn btn-outline-success btn-sm">
                    <i class="bi bi-download me-1"></i>Export CSV
                </a>
                <a href="${pageContext.request.contextPath}/transactions" class="btn btn-outline-primary btn-sm">
                    <i class="bi bi-list-ul me-1"></i>View All Transactions
                </a>
            </div>
        </header>

        <main class="p-3 p-md-4">
            <!-- Filter Bar -->
            <div class="chart-card mb-4">
                <form method="get" action="${pageContext.request.contextPath}/reports" id="reportFilterForm" class="row g-3 align-items-end">
                    <div class="col-12 col-sm-6 col-md-4 col-lg-3">
                        <label for="period" class="form-label small mb-1">Reporting Period</label>
                        <select class="form-select form-select-sm" id="period" name="period">
                            <option value="current_month" ${selectedPeriod == 'current_month' ? 'selected' : ''}>Current Month</option>
                            <option value="prev_month" ${selectedPeriod == 'prev_month' ? 'selected' : ''}>Previous Month</option>
                            <option value="3m" ${selectedPeriod == '3m' ? 'selected' : ''}>Last 3 Months</option>
                            <option value="6m" ${selectedPeriod == '6m' ? 'selected' : ''}>Last 6 Months</option>
                            <option value="12m" ${selectedPeriod == '12m' ? 'selected' : ''}>Last 12 Months</option>
                            <option value="custom" ${selectedPeriod == 'custom' ? 'selected' : ''}>Custom Date Range</option>
                        </select>
                    </div>

                    <div class="col-6 col-sm-3 col-md-3 col-lg-2 custom-date-field">
                        <label for="fromDate" class="form-label small mb-1">From Date</label>
                        <input type="date" class="form-control form-control-sm" id="fromDate" name="fromDate" value="<c:out value='${fromDate}'/>">
                    </div>

                    <div class="col-6 col-sm-3 col-md-3 col-lg-2 custom-date-field">
                        <label for="toDate" class="form-label small mb-1">To Date</label>
                        <input type="date" class="form-control form-control-sm" id="toDate" name="toDate" value="<c:out value='${toDate}'/>">
                    </div>

                    <div class="col-12 col-lg-5 d-flex gap-2 justify-content-lg-end">
                        <a href="${pageContext.request.contextPath}/reports" class="btn btn-light border btn-sm px-3">
                            Reset
                        </a>
                        <button type="submit" class="btn btn-primary btn-sm px-3">
                            <i class="bi bi-funnel me-1"></i>Apply Report Filter
                        </button>
                    </div>
                </form>
            </div>

            <c:if test="${not empty report.errorMessage}">
                <div class="alert alert-warning d-flex align-items-center small mb-4" role="alert">
                    <i class="bi bi-exclamation-triangle-fill me-2"></i>
                    <div><c:out value="${report.errorMessage}"/></div>
                </div>
            </c:if>

            <!-- A. Financial Summary Cards -->
            <div class="row g-3 mb-4">
                <div class="col-12 col-sm-6 col-xl-3">
                    <div class="summary-card d-flex align-items-center justify-content-between">
                        <div>
                            <div class="text-muted small fw-medium mb-1">Total Income</div>
                            <div class="h4 fw-bold text-income mb-0">
                                &#8377;<fmt:formatNumber value="${report.totalIncome}" type="number" minFractionDigits="2" maxFractionDigits="2"/>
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
                                &#8377;<fmt:formatNumber value="${report.totalExpenses}" type="number" minFractionDigits="2" maxFractionDigits="2"/>
                            </div>
                        </div>
                        <span class="summary-icon expense"><i class="bi bi-arrow-up-right-circle"></i></span>
                    </div>
                </div>

                <div class="col-12 col-sm-6 col-xl-3">
                    <div class="summary-card d-flex align-items-center justify-content-between">
                        <div>
                            <div class="text-muted small fw-medium mb-1">Net Savings</div>
                            <div class="h4 fw-bold mb-0 ${report.netSavings.signum() < 0 ? 'text-expense' : 'text-income'}">
                                &#8377;<fmt:formatNumber value="${report.netSavings}" type="number" minFractionDigits="2" maxFractionDigits="2"/>
                            </div>
                        </div>
                        <span class="summary-icon balance"><i class="bi bi-piggy-bank"></i></span>
                    </div>
                </div>

                <div class="col-12 col-sm-6 col-xl-3">
                    <div class="summary-card d-flex align-items-center justify-content-between">
                        <div>
                            <div class="text-muted small fw-medium mb-1">Savings Rate</div>
                            <div class="h4 fw-bold mb-0 ${report.savingsRate.signum() < 0 ? 'text-expense' : 'text-dark'}">
                                <fmt:formatNumber value="${report.savingsRate}" type="number" minFractionDigits="1" maxFractionDigits="1"/>%
                            </div>
                        </div>
                        <span class="summary-icon month"><i class="bi bi-percent"></i></span>
                    </div>
                </div>
            </div>

            <!-- B & C: Monthly Income vs Expense + Category-wise Doughnut -->
            <div class="row g-3 mb-4">
                <div class="col-12 col-lg-8">
                    <div class="chart-card">
                        <div class="d-flex justify-content-between align-items-center mb-3">
                            <h2 class="h6 fw-bold mb-0">Monthly Income vs Expense</h2>
                            <span class="badge bg-light text-muted border"><c:out value="${report.periodLabel}"/></span>
                        </div>
                        <c:choose>
                            <c:when test="${not empty report.monthlySeries}">
                                <div class="chart-container">
                                    <canvas id="reportsBarChart"></canvas>
                                </div>
                            </c:when>
                            <c:otherwise>
                                <div class="chart-container d-flex align-items-center justify-content-center text-muted small">
                                    No monthly transactions found in the selected period.
                                </div>
                            </c:otherwise>
                        </c:choose>
                    </div>
                </div>

                <div class="col-12 col-lg-4">
                    <div class="chart-card">
                        <div class="d-flex justify-content-between align-items-center mb-3">
                            <h2 class="h6 fw-bold mb-0">Category-wise Expenses</h2>
                            <span class="badge bg-light text-muted border">Expenses Only</span>
                        </div>
                        <c:choose>
                            <c:when test="${not empty report.expenseByCategory}">
                                <div class="chart-container">
                                    <canvas id="reportsCategoryChart"></canvas>
                                </div>
                            </c:when>
                            <c:otherwise>
                                <div class="chart-container d-flex align-items-center justify-content-center text-muted small text-center px-3">
                                    No expense records found for this date range.
                                </div>
                            </c:otherwise>
                        </c:choose>
                    </div>
                </div>
            </div>

            <!-- D & E: Income vs Expense Trend + Top 5 Expense Categories -->
            <div class="row g-3 mb-4">
                <div class="col-12 col-lg-7">
                    <div class="chart-card">
                        <div class="d-flex justify-content-between align-items-center mb-3">
                            <h2 class="h6 fw-bold mb-0">Income, Expense &amp; Net Savings Trend</h2>
                            <span class="badge bg-light text-muted border">Chronological</span>
                        </div>
                        <c:choose>
                            <c:when test="${not empty report.monthlySeries}">
                                <div class="chart-container">
                                    <canvas id="reportsTrendChart"></canvas>
                                </div>
                            </c:when>
                            <c:otherwise>
                                <div class="chart-container d-flex align-items-center justify-content-center text-muted small">
                                    No trend data available for the selected period.
                                </div>
                            </c:otherwise>
                        </c:choose>
                    </div>
                </div>

                <div class="col-12 col-lg-5">
                    <div class="chart-card">
                        <div class="d-flex justify-content-between align-items-center mb-3">
                            <h2 class="h6 fw-bold mb-0">Top 5 Expense Categories</h2>
                            <span class="badge bg-light text-muted border">Share of Spending</span>
                        </div>

                        <c:choose>
                            <c:when test="${not empty report.topExpenseCategories}">
                                <div class="d-flex flex-column gap-3">
                                    <c:forEach var="cat" items="${report.topExpenseCategories}">
                                        <div>
                                            <div class="d-flex justify-content-between small mb-1">
                                                <span class="fw-medium"><c:out value="${cat.categoryName}"/></span>
                                                <span class="text-muted">
                                                    <strong class="text-dark">&#8377;<fmt:formatNumber value="${cat.amount}" type="number" minFractionDigits="2" maxFractionDigits="2"/></strong>
                                                    (<fmt:formatNumber value="${cat.percentage}" type="number" minFractionDigits="1" maxFractionDigits="1"/>%)
                                                </span>
                                            </div>
                                            <div class="progress" style="height: 8px;">
                                                <div class="progress-bar bg-primary" role="progressbar"
                                                     style="width: ${cat.percentage}%;"
                                                     aria-valuenow="${cat.percentage}" aria-valuemin="0" aria-valuemax="100"></div>
                                            </div>
                                        </div>
                                    </c:forEach>
                                </div>
                            </c:when>
                            <c:otherwise>
                                <div class="text-center text-muted small py-5">
                                    No expense categories to rank in this period.
                                </div>
                            </c:otherwise>
                        </c:choose>
                    </div>
                </div>
            </div>

            <!-- F. Recent Financial Activity -->
            <div class="chart-card">
                <div class="d-flex justify-content-between align-items-center mb-3">
                    <h2 class="h6 fw-bold mb-0">Recent Financial Activity</h2>
                    <a href="${pageContext.request.contextPath}/transactions" class="small text-decoration-none fw-medium">
                        View All Transactions <i class="bi bi-arrow-right"></i>
                    </a>
                </div>

                <c:choose>
                    <c:when test="${not empty report.recentTransactions}">
                        <div class="table-responsive">
                            <table class="table table-hover align-middle small mb-0">
                                <thead class="table-light">
                                    <tr>
                                        <th>Date</th>
                                        <th>Description</th>
                                        <th>Category</th>
                                        <th>Type</th>
                                        <th class="text-end">Amount</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    <c:forEach var="tx" items="${report.recentTransactions}">
                                        <tr>
                                            <td class="text-nowrap"><fmt:formatDate value="${tx.transactionDate}" pattern="dd MMM yyyy"/></td>
                                            <td class="text-truncate" style="max-width: 240px;">
                                                <c:out value="${empty tx.description ? '—' : tx.description}"/>
                                            </td>
                                            <td class="fw-medium"><c:out value="${tx.categoryName}"/></td>
                                            <td>
                                                <span class="badge ${tx.transactionType == 'INCOME' ? 'badge-income' : 'badge-expense'}">
                                                    <c:out value="${tx.transactionType}"/>
                                                </span>
                                            </td>
                                            <td class="text-end fw-semibold text-nowrap ${tx.transactionType == 'INCOME' ? 'text-income' : 'text-expense'}">
                                                ${tx.transactionType == 'INCOME' ? '+' : '-'}&#8377;<fmt:formatNumber value="${tx.amount}" type="number" minFractionDigits="2" maxFractionDigits="2"/>
                                            </td>
                                        </tr>
                                    </c:forEach>
                                </tbody>
                            </table>
                        </div>
                    </c:when>
                    <c:otherwise>
                        <div class="text-center text-muted small py-4">
                            No transactions recorded in the selected period.
                        </div>
                    </c:otherwise>
                </c:choose>
            </div>
        </main>
    </div>
</div>

<script>
    window.REPORTS_DATA = {
        monthLabels: ${monthLabelsJson},
        monthlyIncome: ${monthlyIncomeJson},
        monthlyExpense: ${monthlyExpenseJson},
        monthlySavings: ${monthlySavingsJson},
        categoryLabels: ${categoryLabelsJson},
        categoryAmounts: ${categoryAmountsJson}
    };
</script>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
<script src="https://cdn.jsdelivr.net/npm/chart.js@4.4.4/dist/chart.umd.min.js"></script>
<script src="${pageContext.request.contextPath}/assets/js/reports.js"></script>
</body>
</html>
