<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Transaction History | Personal Expense Tracker</title>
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
                    <h1 class="h5 fw-bold mb-0">Transaction History</h1>
                    <div class="text-muted small d-none d-sm-block">Search, filter, edit, and manage your records</div>
                </div>
            </div>

            <div class="d-flex align-items-center gap-2">
                <a href="${pageContext.request.contextPath}/add-transaction" class="btn btn-primary btn-sm">
                    <i class="bi bi-plus-lg me-1"></i>Add Transaction
                </a>
            </div>
        </header>

        <main class="p-3 p-md-4">
            <c:if test="${not empty flashSuccess}">
                <div class="alert alert-success alert-dismissible fade show d-flex align-items-center small mb-3" role="alert">
                    <i class="bi bi-check-circle-fill me-2"></i>
                    <div><c:out value="${flashSuccess}"/></div>
                    <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close"></button>
                </div>
            </c:if>

            <c:if test="${not empty flashError}">
                <div class="alert alert-danger alert-dismissible fade show d-flex align-items-center small mb-3" role="alert">
                    <i class="bi bi-exclamation-circle-fill me-2"></i>
                    <div><c:out value="${flashError}"/></div>
                    <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close"></button>
                </div>
            </c:if>

            <c:if test="${not empty filterError}">
                <div class="alert alert-warning d-flex align-items-center small mb-3" role="alert">
                    <i class="bi bi-exclamation-triangle-fill me-2"></i>
                    <div><c:out value="${filterError}"/></div>
                </div>
            </c:if>

            <!-- Search & Filters Card -->
            <div class="chart-card mb-4">
                <form method="get" action="${pageContext.request.contextPath}/transactions" class="row g-3 align-items-end">
                    <div class="col-12 col-md-4 col-lg-3">
                        <label for="search" class="form-label small mb-1">Search Description</label>
                        <div class="input-group input-group-sm">
                            <span class="input-group-text bg-light"><i class="bi bi-search"></i></span>
                            <input type="text"
                                   class="form-control"
                                   id="search"
                                   name="search"
                                   value="<c:out value='${search}'/>"
                                   placeholder="e.g. Groceries, Salary...">
                        </div>
                    </div>

                    <div class="col-6 col-md-4 col-lg-2">
                        <label for="type" class="form-label small mb-1">Type</label>
                        <select class="form-select form-select-sm" id="type" name="type">
                            <option value="">All Types</option>
                            <option value="INCOME" ${selectedType == 'INCOME' ? 'selected' : ''}>Income</option>
                            <option value="EXPENSE" ${selectedType == 'EXPENSE' ? 'selected' : ''}>Expense</option>
                        </select>
                    </div>

                    <div class="col-6 col-md-4 col-lg-2">
                        <label for="categoryId" class="form-label small mb-1">Category</label>
                        <select class="form-select form-select-sm" id="categoryId" name="categoryId">
                            <option value="">All Categories</option>
                            <c:forEach var="cat" items="${categories}">
                                <option value="${cat.id}" ${selectedCategoryId == cat.id.toString() ? 'selected' : ''}>
                                    <c:out value="${cat.categoryName}"/> (<c:out value="${cat.transactionType}"/>)
                                </option>
                            </c:forEach>
                        </select>
                    </div>

                    <div class="col-6 col-md-3 col-lg-2">
                        <label for="fromDate" class="form-label small mb-1">From Date</label>
                        <input type="date" class="form-control form-control-sm" id="fromDate" name="fromDate" value="<c:out value='${fromDate}'/>">
                    </div>

                    <div class="col-6 col-md-3 col-lg-2">
                        <label for="toDate" class="form-label small mb-1">To Date</label>
                        <input type="date" class="form-control form-control-sm" id="toDate" name="toDate" value="<c:out value='${toDate}'/>">
                    </div>

                    <div class="col-6 col-md-3 col-lg-1">
                        <label for="sort" class="form-label small mb-1">Sort</label>
                        <select class="form-select form-select-sm" id="sort" name="sort">
                            <option value="newest" ${sort == 'newest' ? 'selected' : ''}>Newest</option>
                            <option value="oldest" ${sort == 'oldest' ? 'selected' : ''}>Oldest</option>
                        </select>
                    </div>

                    <div class="col-12 d-flex gap-2 justify-content-end pt-1">
                        <a href="${pageContext.request.contextPath}/transactions" class="btn btn-light border btn-sm px-3">
                            <i class="bi bi-arrow-counterclockwise me-1"></i>Clear Filters
                        </a>
                        <button type="submit" class="btn btn-primary btn-sm px-3">
                            <i class="bi bi-funnel me-1"></i>Apply Filters
                        </button>
                    </div>
                </form>
            </div>

            <!-- Transactions Table Card -->
            <div class="chart-card">
                <div class="d-flex justify-content-between align-items-center mb-3">
                    <h2 class="h6 fw-bold mb-0">
                        Records
                        <span class="badge bg-light text-muted border ms-1">${txPage.totalRecords}</span>
                    </h2>
                    <c:if test="${txPage.totalRecords > 0}">
                        <span class="small text-muted">
                            Page ${txPage.currentPage} of ${txPage.totalPages}
                        </span>
                    </c:if>
                </div>

                <c:choose>
                    <c:when test="${not empty txPage.transactions}">
                        <div class="table-responsive">
                            <table class="table table-hover align-middle small mb-0">
                                <thead class="table-light">
                                    <tr>
                                        <th>ID</th>
                                        <th>Date</th>
                                        <th>Description</th>
                                        <th>Category</th>
                                        <th>Type</th>
                                        <th class="text-end">Amount</th>
                                        <th class="text-end">Actions</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    <c:forEach var="tx" items="${txPage.transactions}">
                                        <tr>
                                            <td class="text-muted fw-medium">#<c:out value="${tx.id}"/></td>
                                            <td class="text-nowrap">
                                                <fmt:formatDate value="${tx.transactionDate}" pattern="dd MMM yyyy"/>
                                            </td>
                                            <td class="text-truncate" style="max-width: 220px;">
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
                                            <td class="text-end text-nowrap">
                                                <a href="${pageContext.request.contextPath}/transactions/edit?id=${tx.id}"
                                                   class="btn btn-outline-primary btn-sm py-1 px-2 me-1"
                                                   title="Edit transaction">
                                                    <i class="bi bi-pencil-square"></i> Edit
                                                </a>
                                                <button type="button"
                                                        class="btn btn-outline-danger btn-sm py-1 px-2"
                                                        data-bs-toggle="modal"
                                                        data-bs-target="#deleteTransactionModal"
                                                        data-tx-id="${tx.id}"
                                                        data-tx-summary="#${tx.id} - ${tx.categoryName} (₹${tx.amount})">
                                                    <i class="bi bi-trash"></i> Delete
                                                </button>
                                            </td>
                                        </tr>
                                    </c:forEach>
                                </tbody>
                            </table>
                        </div>

                        <!-- Pagination -->
                        <c:if test="${txPage.totalPages > 1}">
                            <nav class="mt-4" aria-label="Transaction pagination">
                                <ul class="pagination pagination-sm justify-content-center mb-0">
                                    <c:url var="prevUrl" value="/transactions">
                                        <c:param name="search" value="${search}"/>
                                        <c:param name="type" value="${selectedType}"/>
                                        <c:param name="categoryId" value="${selectedCategoryId}"/>
                                        <c:param name="fromDate" value="${fromDate}"/>
                                        <c:param name="toDate" value="${toDate}"/>
                                        <c:param name="sort" value="${sort}"/>
                                        <c:param name="page" value="${txPage.currentPage - 1}"/>
                                    </c:url>
                                    <li class="page-item ${txPage.currentPage <= 1 ? 'disabled' : ''}">
                                        <a class="page-link" href="${prevUrl}">Previous</a>
                                    </li>

                                    <c:forEach begin="1" end="${txPage.totalPages}" var="p">
                                        <c:url var="pageUrl" value="/transactions">
                                            <c:param name="search" value="${search}"/>
                                            <c:param name="type" value="${selectedType}"/>
                                            <c:param name="categoryId" value="${selectedCategoryId}"/>
                                            <c:param name="fromDate" value="${fromDate}"/>
                                            <c:param name="toDate" value="${toDate}"/>
                                            <c:param name="sort" value="${sort}"/>
                                            <c:param name="page" value="${p}"/>
                                        </c:url>
                                        <li class="page-item ${p == txPage.currentPage ? 'active' : ''}">
                                            <a class="page-link" href="${pageUrl}">${p}</a>
                                        </li>
                                    </c:forEach>

                                    <c:url var="nextUrl" value="/transactions">
                                        <c:param name="search" value="${search}"/>
                                        <c:param name="type" value="${selectedType}"/>
                                        <c:param name="categoryId" value="${selectedCategoryId}"/>
                                        <c:param name="fromDate" value="${fromDate}"/>
                                        <c:param name="toDate" value="${toDate}"/>
                                        <c:param name="sort" value="${sort}"/>
                                        <c:param name="page" value="${txPage.currentPage + 1}"/>
                                    </c:url>
                                    <li class="page-item ${txPage.currentPage >= txPage.totalPages ? 'disabled' : ''}">
                                        <a class="page-link" href="${nextUrl}">Next</a>
                                    </li>
                                </ul>
                            </nav>
                        </c:if>
                    </c:when>
                    <c:otherwise>
                        <div class="text-center py-5">
                            <div class="brand-badge mb-3"><i class="bi bi-inbox"></i></div>
                            <h3 class="h6 fw-bold mb-1">No transactions found</h3>
                            <p class="text-muted small mb-3">
                                Try adjusting your search or filter criteria, or add a new transaction.
                            </p>
                            <a href="${pageContext.request.contextPath}/add-transaction" class="btn btn-primary btn-sm">
                                <i class="bi bi-plus-lg me-1"></i>Add Transaction
                            </a>
                        </div>
                    </c:otherwise>
                </c:choose>
            </div>
        </main>
    </div>
</div>

<!-- Delete Confirmation Modal -->
<div class="modal fade" id="deleteTransactionModal" tabindex="-1" aria-labelledby="deleteModalLabel" aria-hidden="true">
    <div class="modal-dialog modal-dialog-centered">
        <div class="modal-content border-0 shadow">
            <div class="modal-header border-bottom-0">
                <h5 class="modal-title fw-bold text-danger" id="deleteModalLabel">
                    <i class="bi bi-exclamation-triangle-fill me-2"></i>Confirm Deletion
                </h5>
                <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Close"></button>
            </div>
            <div class="modal-body small text-muted pt-0">
                Are you sure you want to permanently delete <strong id="deleteTransactionSummary" class="text-dark"></strong>?
                This action cannot be undone.
            </div>
            <div class="modal-footer border-top-0">
                <button type="button" class="btn btn-light border btn-sm" data-bs-dismiss="modal">Cancel</button>
                <form method="post" action="${pageContext.request.contextPath}/transactions/delete" class="m-0" data-prevent-double-submit>
                    <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>">
                    <input type="hidden" name="id" id="deleteTransactionId" value="">
                    <button type="submit" class="btn btn-danger btn-sm" data-loading-text="Deleting...">
                        Delete Transaction
                    </button>
                </form>
            </div>
        </div>
    </div>
</div>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
<script src="${pageContext.request.contextPath}/assets/js/transactions.js"></script>
</body>
</html>
