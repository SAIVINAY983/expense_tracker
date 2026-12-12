<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Add Transaction | Personal Expense Tracker</title>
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
                    <h1 class="h5 fw-bold mb-0">Add Transaction</h1>
                    <div class="text-muted small d-none d-sm-block">Record a new income or expense entry</div>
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
            <div class="card border-0 shadow-sm rounded-4 p-3 p-md-4 mx-auto" style="max-width: 620px;">
                <div class="card-body">
                    <h2 class="h5 fw-bold mb-1">Transaction Details</h2>
                    <p class="text-muted small mb-4">All amounts are saved securely to your personal ledger.</p>

                    <c:if test="${not empty error}">
                        <div class="alert alert-danger d-flex align-items-center py-2 px-3 small mb-4" role="alert">
                            <i class="bi bi-exclamation-circle-fill me-2"></i>
                            <div><c:out value="${error}"/></div>
                        </div>
                    </c:if>

                    <form method="post" action="${pageContext.request.contextPath}/add-transaction" data-transaction-form>
                        <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>">

                        <!-- Transaction Type -->
                        <div class="mb-4">
                            <label class="form-label d-block">Transaction Type</label>
                            <div class="btn-group w-100" role="group" aria-label="Transaction type">
                                <input type="radio" class="btn-check" name="transactionType" id="typeIncome"
                                       value="INCOME" ${transactionType == 'INCOME' ? 'checked' : ''}>
                                <label class="btn btn-outline-success" for="typeIncome">
                                    <i class="bi bi-arrow-down-left-circle me-1"></i>Income
                                </label>

                                <input type="radio" class="btn-check" name="transactionType" id="typeExpense"
                                       value="EXPENSE" ${transactionType != 'INCOME' ? 'checked' : ''}>
                                <label class="btn btn-outline-danger" for="typeExpense">
                                    <i class="bi bi-arrow-up-right-circle me-1"></i>Expense
                                </label>
                            </div>
                        </div>

                        <!-- Amount & Date -->
                        <div class="row g-3 mb-3">
                            <div class="col-12 col-sm-6">
                                <label for="amount" class="form-label">Amount</label>
                                <div class="input-group">
                                    <span class="input-group-text bg-light">&#8377;</span>
                                    <input type="number"
                                           class="form-control"
                                           id="amount"
                                           name="amount"
                                           value="<c:out value='${amount}'/>"
                                           step="0.01"
                                           min="0.01"
                                           placeholder="0.00"
                                           required>
                                </div>
                            </div>

                            <div class="col-12 col-sm-6">
                                <label for="transactionDate" class="form-label">Transaction Date</label>
                                <input type="date"
                                       class="form-control"
                                       id="transactionDate"
                                       name="transactionDate"
                                       value="<c:out value='${transactionDate}'/>"
                                       required>
                            </div>
                        </div>

                        <!-- Category -->
                        <div class="mb-3">
                            <label for="categoryId" class="form-label">Category</label>
                            <select class="form-select" id="categoryId" name="categoryId" required>
                                <option value="">Select a category...</option>
                                <c:forEach var="cat" items="${categories}">
                                    <option value="${cat.id}"
                                            data-type="${cat.transactionType}"
                                            ${selectedCategoryId == cat.id.toString() ? 'selected' : ''}>
                                        <c:out value="${cat.categoryName}"/>
                                    </option>
                                </c:forEach>
                            </select>
                        </div>

                        <!-- Description -->
                        <div class="mb-4">
                            <label for="description" class="form-label">Description <span class="text-muted fw-normal">(Optional)</span></label>
                            <textarea class="form-control"
                                      id="description"
                                      name="description"
                                      rows="3"
                                      maxlength="255"
                                      placeholder="e.g. Monthly groceries, Freelance milestone..."><c:out value="${description}"/></textarea>
                            <div class="form-text">Maximum 255 characters.</div>
                        </div>

                        <!-- Actions -->
                        <div class="d-flex gap-2 justify-content-end">
                            <a href="${pageContext.request.contextPath}/dashboard" class="btn btn-light border px-4">
                                Cancel
                            </a>
                            <button type="submit" class="btn btn-primary px-4">
                                <i class="bi bi-check2-circle me-1"></i>Save Transaction
                            </button>
                        </div>
                    </form>
                </div>
            </div>
        </main>
    </div>
</div>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
<script src="${pageContext.request.contextPath}/assets/js/add-transaction.js"></script>
</body>
</html>
