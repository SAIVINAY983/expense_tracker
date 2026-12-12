package com.expensetracker.service;

import com.expensetracker.dao.CategoryDAO;
import com.expensetracker.dao.TransactionDAO;
import com.expensetracker.model.Category;
import com.expensetracker.model.Transaction;
import com.expensetracker.util.ValidationUtil;

import java.math.BigDecimal;
import java.sql.Date;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * Business logic and server-side validation for creating, querying,
 * editing, and deleting user transactions.
 */
public class TransactionService {

    public static final int PAGE_SIZE = 10;
    private static final BigDecimal MAX_AMOUNT = new BigDecimal("9999999999.99");
    private static final int MAX_DESCRIPTION_LENGTH = 255;

    private final TransactionDAO transactionDAO;
    private final CategoryDAO categoryDAO;

    public TransactionService() {
        this(new TransactionDAO(), new CategoryDAO());
    }

    public TransactionService(TransactionDAO transactionDAO, CategoryDAO categoryDAO) {
        this.transactionDAO = transactionDAO;
        this.categoryDAO = categoryDAO;
    }

    public List<Category> getCategoriesForUser(int userId) throws SQLException {
        return categoryDAO.findAllAccessibleByUser(userId);
    }

    public Optional<Transaction> getTransactionForUser(int transactionId, int userId) throws SQLException {
        if (transactionId <= 0) {
            return Optional.empty();
        }
        return transactionDAO.findByIdAndUserId(transactionId, userId);
    }

    /**
     * Validates all inputs, verifies category ownership & type match, and persists a new transaction.
     */
    public TransactionResult addTransaction(
            int userId,
            String transactionType,
            String amountStr,
            String categoryIdStr,
            String dateStr,
            String description) {

        if (ValidationUtil.isBlank(transactionType)) {
            return TransactionResult.failure("Please select a transaction type.");
        }
        String normalizedType = transactionType.trim().toUpperCase(Locale.ROOT);
        if (!"INCOME".equals(normalizedType) && !"EXPENSE".equals(normalizedType)) {
            return TransactionResult.failure("Invalid transaction type.");
        }

        ValidationResult<ValidatedFields> validated = validateCommonFields(
            amountStr, categoryIdStr, dateStr, description
        );
        if (!validated.isValid()) {
            return TransactionResult.failure(validated.errorMessage);
        }
        ValidatedFields fields = validated.value;

        try {
            Optional<Category> categoryOpt = categoryDAO.findAccessibleById(fields.categoryId, userId);
            if (categoryOpt.isEmpty()) {
                return TransactionResult.failure("Selected category does not exist or is not accessible.");
            }
            Category category = categoryOpt.get();
            if (!normalizedType.equals(category.getTransactionType())) {
                return TransactionResult.failure("Selected category does not match the transaction type.");
            }

            Transaction tx = new Transaction();
            tx.setUserId(userId);
            tx.setCategoryId(fields.categoryId);
            tx.setCategoryName(category.getCategoryName());
            tx.setTransactionType(normalizedType);
            tx.setAmount(fields.amount);
            tx.setTransactionDate(Date.valueOf(fields.date));
            tx.setDescription(fields.description);

            Transaction saved = transactionDAO.createTransaction(tx);
            return TransactionResult.success(saved);
        } catch (SQLException e) {
            System.err.println("Database error while saving transaction for userId=" + userId + ": " + e.getMessage());
            return TransactionResult.failure("Unable to save transaction right now. Please try again.");
        }
    }

    /**
     * Fetches paginated, filtered, and sorted transaction history for the authenticated user.
     */
    public TransactionPage getTransactionHistory(
            int userId,
            String search,
            String type,
            String categoryIdStr,
            String fromDateStr,
            String toDateStr,
            String sort,
            String pageStr) {

        String normalizedType = null;
        if (!ValidationUtil.isBlank(type)) {
            String upper = type.trim().toUpperCase(Locale.ROOT);
            if ("INCOME".equals(upper) || "EXPENSE".equals(upper)) {
                normalizedType = upper;
            }
        }

        Integer categoryId = null;
        if (!ValidationUtil.isBlank(categoryIdStr)) {
            try {
                int parsedCat = Integer.parseInt(categoryIdStr.trim());
                if (parsedCat > 0) {
                    categoryId = parsedCat;
                }
            } catch (NumberFormatException ignored) {
                return TransactionPage.error("Invalid category filter.");
            }
        }

        Date fromDate = null;
        Date toDate = null;
        try {
            if (!ValidationUtil.isBlank(fromDateStr)) {
                fromDate = Date.valueOf(LocalDate.parse(fromDateStr.trim()));
            }
            if (!ValidationUtil.isBlank(toDateStr)) {
                toDate = Date.valueOf(LocalDate.parse(toDateStr.trim()));
            }
        } catch (DateTimeParseException e) {
            return TransactionPage.error("Invalid date range filter format.");
        }

        if (fromDate != null && toDate != null && fromDate.after(toDate)) {
            return TransactionPage.error("'From Date' cannot be after 'To Date'.");
        }

        boolean sortOldestFirst = "oldest".equalsIgnoreCase(sort != null ? sort.trim() : "");
        int requestedPage = 1;
        if (!ValidationUtil.isBlank(pageStr)) {
            try {
                requestedPage = Math.max(1, Integer.parseInt(pageStr.trim()));
            } catch (NumberFormatException ignored) {
                requestedPage = 1;
            }
        }

        String cleanSearch = search != null ? search.trim() : "";

        try {
            int totalRecords = transactionDAO.countTransactions(
                userId, cleanSearch, normalizedType, categoryId, fromDate, toDate
            );
            int totalPages = Math.max(1, (int) Math.ceil((double) totalRecords / PAGE_SIZE));
            int currentPage = Math.min(requestedPage, totalPages);
            int offset = (currentPage - 1) * PAGE_SIZE;

            List<Transaction> rows = totalRecords == 0
                ? Collections.emptyList()
                : transactionDAO.findTransactions(
                    userId, cleanSearch, normalizedType, categoryId, fromDate, toDate,
                    sortOldestFirst, PAGE_SIZE, offset
                );

            return new TransactionPage(rows, currentPage, totalPages, totalRecords, null);
        } catch (SQLException e) {
            System.err.println("Database error loading transaction history for userId=" + userId + ": " + e.getMessage());
            return TransactionPage.error("Unable to load transactions right now. Please try again.");
        }
    }

    /**
     * Updates an existing transaction owned by the authenticated user while preserving its original type.
     */
    public TransactionResult updateTransaction(
            int userId,
            int transactionId,
            String amountStr,
            String categoryIdStr,
            String dateStr,
            String description) {

        if (transactionId <= 0) {
            return TransactionResult.failure("Invalid transaction ID.");
        }

        ValidationResult<ValidatedFields> validated = validateCommonFields(
            amountStr, categoryIdStr, dateStr, description
        );
        if (!validated.isValid()) {
            return TransactionResult.failure(validated.errorMessage);
        }
        ValidatedFields fields = validated.value;

        try {
            Optional<Transaction> existingOpt = transactionDAO.findByIdAndUserId(transactionId, userId);
            if (existingOpt.isEmpty()) {
                return TransactionResult.failure("Transaction not found or access denied.");
            }
            Transaction existing = existingOpt.get();

            Optional<Category> categoryOpt = categoryDAO.findAccessibleById(fields.categoryId, userId);
            if (categoryOpt.isEmpty()) {
                return TransactionResult.failure("Selected category does not exist or is not accessible.");
            }
            Category category = categoryOpt.get();
            if (!existing.getTransactionType().equals(category.getTransactionType())) {
                return TransactionResult.failure("Selected category does not match the transaction type.");
            }

            existing.setCategoryId(fields.categoryId);
            existing.setCategoryName(category.getCategoryName());
            existing.setAmount(fields.amount);
            existing.setTransactionDate(Date.valueOf(fields.date));
            existing.setDescription(fields.description);

            boolean updated = transactionDAO.updateTransaction(existing);
            if (!updated) {
                return TransactionResult.failure("Transaction not found or access denied.");
            }
            return TransactionResult.success(existing);
        } catch (SQLException e) {
            System.err.println("Database error updating transaction id=" + transactionId + ": " + e.getMessage());
            return TransactionResult.failure("Unable to update transaction right now. Please try again.");
        }
    }

    /**
     * Deletes a transaction only if it belongs to the authenticated user.
     */
    public TransactionResult deleteTransaction(int userId, int transactionId) {
        if (transactionId <= 0) {
            return TransactionResult.failure("Invalid transaction ID.");
        }
        try {
            boolean deleted = transactionDAO.deleteTransaction(transactionId, userId);
            if (!deleted) {
                return TransactionResult.failure("Transaction not found or access denied.");
            }
            return TransactionResult.success(null);
        } catch (SQLException e) {
            System.err.println("Database error deleting transaction id=" + transactionId + ": " + e.getMessage());
            return TransactionResult.failure("Unable to delete transaction right now. Please try again.");
        }
    }

    private ValidationResult<ValidatedFields> validateCommonFields(
            String amountStr,
            String categoryIdStr,
            String dateStr,
            String description) {

        if (ValidationUtil.isBlank(amountStr)) {
            return ValidationResult.fail("Amount is required.");
        }
        BigDecimal amount;
        try {
            amount = new BigDecimal(amountStr.trim());
        } catch (NumberFormatException e) {
            return ValidationResult.fail("Please enter a valid numeric amount.");
        }
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            return ValidationResult.fail("Amount must be greater than zero.");
        }
        if (amount.compareTo(MAX_AMOUNT) > 0) {
            return ValidationResult.fail("Amount exceeds the maximum allowed limit.");
        }
        if (amount.scale() > 2) {
            return ValidationResult.fail("Amount can have at most 2 decimal places.");
        }

        if (ValidationUtil.isBlank(categoryIdStr)) {
            return ValidationResult.fail("Please select a category.");
        }
        int categoryId;
        try {
            categoryId = Integer.parseInt(categoryIdStr.trim());
            if (categoryId <= 0) {
                return ValidationResult.fail("Invalid category selected.");
            }
        } catch (NumberFormatException e) {
            return ValidationResult.fail("Invalid category selected.");
        }

        if (ValidationUtil.isBlank(dateStr)) {
            return ValidationResult.fail("Transaction date is required.");
        }
        LocalDate parsedDate;
        try {
            parsedDate = LocalDate.parse(dateStr.trim());
        } catch (DateTimeParseException e) {
            return ValidationResult.fail("Please enter a valid transaction date.");
        }

        String cleanDescription = description == null ? "" : description.trim();
        if (cleanDescription.length() > MAX_DESCRIPTION_LENGTH) {
            return ValidationResult.fail("Description must be 255 characters or fewer.");
        }

        return ValidationResult.ok(new ValidatedFields(
            amount, categoryId, parsedDate, cleanDescription.isEmpty() ? null : cleanDescription
        ));
    }

    private static final class ValidatedFields {
        final BigDecimal amount;
        final int categoryId;
        final LocalDate date;
        final String description;

        ValidatedFields(BigDecimal amount, int categoryId, LocalDate date, String description) {
            this.amount = amount;
            this.categoryId = categoryId;
            this.date = date;
            this.description = description;
        }
    }

    private static final class ValidationResult<T> {
        final T value;
        final String errorMessage;

        private ValidationResult(T value, String errorMessage) {
            this.value = value;
            this.errorMessage = errorMessage;
        }

        static <T> ValidationResult<T> ok(T value) {
            return new ValidationResult<>(value, null);
        }

        static <T> ValidationResult<T> fail(String errorMessage) {
            return new ValidationResult<>(null, errorMessage);
        }

        boolean isValid() {
            return errorMessage == null;
        }
    }

    public static final class TransactionResult {
        private final boolean success;
        private final Transaction transaction;
        private final String errorMessage;

        private TransactionResult(boolean success, Transaction transaction, String errorMessage) {
            this.success = success;
            this.transaction = transaction;
            this.errorMessage = errorMessage;
        }

        public static TransactionResult success(Transaction transaction) {
            return new TransactionResult(true, transaction, null);
        }

        public static TransactionResult failure(String errorMessage) {
            return new TransactionResult(false, null, errorMessage);
        }

        public boolean isSuccess() {
            return success;
        }

        public Transaction getTransaction() {
            return transaction;
        }

        public String getErrorMessage() {
            return errorMessage;
        }
    }

    public static final class TransactionPage {
        private final List<Transaction> transactions;
        private final int currentPage;
        private final int totalPages;
        private final int totalRecords;
        private final String errorMessage;

        public TransactionPage(
                List<Transaction> transactions,
                int currentPage,
                int totalPages,
                int totalRecords,
                String errorMessage) {
            this.transactions = transactions;
            this.currentPage = currentPage;
            this.totalPages = totalPages;
            this.totalRecords = totalRecords;
            this.errorMessage = errorMessage;
        }

        public static TransactionPage error(String errorMessage) {
            return new TransactionPage(Collections.emptyList(), 1, 1, 0, errorMessage);
        }

        public List<Transaction> getTransactions() {
            return transactions;
        }

        public int getCurrentPage() {
            return currentPage;
        }

        public int getTotalPages() {
            return totalPages;
        }

        public int getTotalRecords() {
            return totalRecords;
        }

        public String getErrorMessage() {
            return errorMessage;
        }
    }
}
