package com.expensetracker.service;

import com.expensetracker.dao.CategoryDAO;
import com.expensetracker.dao.TransactionDAO;
import com.expensetracker.model.Category;
import com.expensetracker.model.Transaction;
import com.expensetracker.service.TransactionService.TransactionPage;
import com.expensetracker.service.TransactionService.TransactionResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.sql.Date;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for Phase 5 & Phase 6 TransactionService:
 * creation, history, search, filters, pagination, sorting, edit, delete, and user isolation.
 */
class TransactionServiceTest {

    private InMemoryTransactionDAO txDAO;
    private StubCategoryDAO categoryDAO;
    private TransactionService service;

    @BeforeEach
    void setUp() {
        txDAO = new InMemoryTransactionDAO();
        categoryDAO = new StubCategoryDAO();
        service = new TransactionService(txDAO, categoryDAO);
    }

    @Test
    void addTransaction_validIncome_succeeds() {
        TransactionResult result = service.addTransaction(
            1, "INCOME", "50000.00", "1", "2026-12-12", "December Salary"
        );

        assertTrue(result.isSuccess());
        assertNotNull(result.getTransaction());
        assertEquals(1, result.getTransaction().getUserId());
        assertEquals("INCOME", result.getTransaction().getTransactionType());
        assertEquals(new BigDecimal("50000.00"), result.getTransaction().getAmount());
        assertEquals(1, txDAO.saved.size());
    }

    @Test
    void addTransaction_validExpense_succeeds() {
        TransactionResult result = service.addTransaction(
            1, "EXPENSE", "450.75", "6", "2026-12-12", "Lunch"
        );

        assertTrue(result.isSuccess());
        assertEquals("EXPENSE", result.getTransaction().getTransactionType());
        assertEquals("Food", result.getTransaction().getCategoryName());
    }

    @Test
    void addTransaction_invalidAmounts_rejected() {
        assertFalse(service.addTransaction(1, "EXPENSE", "0", "6", "2026-12-12", "").isSuccess());
        assertFalse(service.addTransaction(1, "EXPENSE", "-100", "6", "2026-12-12", "").isSuccess());
        assertFalse(service.addTransaction(1, "EXPENSE", "abc", "6", "2026-12-12", "").isSuccess());
        assertFalse(service.addTransaction(1, "EXPENSE", "10.123", "6", "2026-12-12", "").isSuccess());
        assertTrue(txDAO.saved.isEmpty());
    }

    @Test
    void addTransaction_mismatchedCategoryType_rejected() {
        TransactionResult result = service.addTransaction(
            1, "EXPENSE", "100.00", "1", "2026-12-12", "Tampered type"
        );

        assertFalse(result.isSuccess());
        assertEquals("Selected category does not match the transaction type.", result.getErrorMessage());
        assertTrue(txDAO.saved.isEmpty());
    }

    @Test
    void addTransaction_otherUsersPrivateCategory_rejected() {
        TransactionResult result = service.addTransaction(
            1, "EXPENSE", "100.00", "99", "2026-12-12", "Cross-user attempt"
        );

        assertFalse(result.isSuccess());
        assertEquals("Selected category does not exist or is not accessible.", result.getErrorMessage());
        assertTrue(txDAO.saved.isEmpty());
    }

    @Test
    void addTransaction_invalidDateAndLongDescription_rejected() {
        TransactionResult badDate = service.addTransaction(
            1, "EXPENSE", "100.00", "6", "12-12-2026", "Bad date"
        );
        assertFalse(badDate.isSuccess());

        String tooLong = "a".repeat(256);
        TransactionResult longDesc = service.addTransaction(
            1, "EXPENSE", "100.00", "6", "2026-12-12", tooLong
        );
        assertFalse(longDesc.isSuccess());
    }

    // ---------- Phase 6 Tests ----------

    @Test
    void history_searchTypeCategoryDateRangeAndCombinedFilters_workAccurately() {
        seedMultiUserTransactions();

        // 1. Fetch all for user 1 (user 2 has 1 record that must not appear)
        TransactionPage allUser1 = service.getTransactionHistory(1, "", "", "", "", "", "newest", "1");
        assertNull(allUser1.getErrorMessage());
        assertEquals(4, allUser1.getTotalRecords());

        // 2. Search by description
        TransactionPage searchPage = service.getTransactionHistory(1, "coffee", "", "", "", "", "newest", "1");
        assertEquals(1, searchPage.getTotalRecords());
        assertEquals("Morning coffee", searchPage.getTransactions().get(0).getDescription());

        // 3. Filter by INCOME / EXPENSE
        TransactionPage incomePage = service.getTransactionHistory(1, "", "INCOME", "", "", "", "newest", "1");
        assertEquals(1, incomePage.getTotalRecords());

        TransactionPage expensePage = service.getTransactionHistory(1, "", "EXPENSE", "", "", "", "newest", "1");
        assertEquals(3, expensePage.getTotalRecords());

        // 4. Filter by category (7 = Shopping)
        TransactionPage shoppingPage = service.getTransactionHistory(1, "", "", "7", "", "", "newest", "1");
        assertEquals(1, shoppingPage.getTotalRecords());
        assertEquals("Shoes", shoppingPage.getTransactions().get(0).getDescription());

        // 5. Filter by date range + invalid date range check
        TransactionPage rangePage = service.getTransactionHistory(1, "", "", "", "2026-12-05", "2026-12-10", "newest", "1");
        assertEquals(2, rangePage.getTotalRecords());

        TransactionPage badRange = service.getTransactionHistory(1, "", "", "", "2026-12-12", "2026-12-01", "newest", "1");
        assertNotNull(badRange.getErrorMessage());

        // 6. Combined filters
        TransactionPage combined = service.getTransactionHistory(1, "grocer", "EXPENSE", "6", "2026-12-01", "2026-12-12", "newest", "1");
        assertEquals(1, combined.getTotalRecords());
        assertEquals("Weekly groceries", combined.getTransactions().get(0).getDescription());
    }

    @Test
    void history_paginationAndSorting_workAccurately() {
        for (int i = 1; i <= 12; i++) {
            String day = String.format("%02d", i);
            service.addTransaction(1, "EXPENSE", String.valueOf(i * 10), "6", "2026-12-" + day, "Item " + i);
        }

        TransactionPage page1Newest = service.getTransactionHistory(1, "", "", "", "", "", "newest", "1");
        assertEquals(12, page1Newest.getTotalRecords());
        assertEquals(2, page1Newest.getTotalPages());
        assertEquals(10, page1Newest.getTransactions().size());
        assertEquals("Item 12", page1Newest.getTransactions().get(0).getDescription());

        TransactionPage page2Newest = service.getTransactionHistory(1, "", "", "", "", "", "newest", "2");
        assertEquals(2, page2Newest.getTransactions().size());
        assertEquals("Item 2", page2Newest.getTransactions().get(0).getDescription());

        TransactionPage page1Oldest = service.getTransactionHistory(1, "", "", "", "", "", "oldest", "1");
        assertEquals("Item 1", page1Oldest.getTransactions().get(0).getDescription());
    }

    @Test
    void editTransaction_validAndValidationAndOwnershipChecks() {
        Transaction created = service.addTransaction(1, "EXPENSE", "200.00", "6", "2026-12-10", "Original").getTransaction();
        Transaction otherUserTx = service.addTransaction(2, "EXPENSE", "999.00", "6", "2026-12-10", "Other user").getTransaction();

        // Valid edit
        TransactionResult updated = service.updateTransaction(1, created.getId(), "350.50", "7", "2026-12-11", "Updated shoes");
        assertTrue(updated.isSuccess());
        assertEquals(new BigDecimal("350.50"), updated.getTransaction().getAmount());
        assertEquals("Shopping", updated.getTransaction().getCategoryName());

        // Invalid amount & date
        assertFalse(service.updateTransaction(1, created.getId(), "-10", "7", "2026-12-11", "Bad").isSuccess());
        assertFalse(service.updateTransaction(1, created.getId(), "100", "7", "bad-date", "Bad").isSuccess());

        // Mismatched category type (1 is INCOME, tx is EXPENSE)
        TransactionResult mismatch = service.updateTransaction(1, created.getId(), "100", "1", "2026-12-11", "Mismatch");
        assertFalse(mismatch.isSuccess());
        assertEquals("Selected category does not match the transaction type.", mismatch.getErrorMessage());

        // Reject editing another user's transaction
        TransactionResult crossUser = service.updateTransaction(1, otherUserTx.getId(), "1.00", "6", "2026-12-11", "Hack");
        assertFalse(crossUser.isSuccess());
        assertEquals("Transaction not found or access denied.", crossUser.getErrorMessage());
    }

    @Test
    void deleteTransaction_enforcesOwnershipAndRemovesOnlyTarget() {
        Transaction user1Tx = service.addTransaction(1, "EXPENSE", "150.00", "6", "2026-12-10", "Mine").getTransaction();
        Transaction user2Tx = service.addTransaction(2, "EXPENSE", "300.00", "6", "2026-12-10", "Not mine").getTransaction();

        // Reject deleting another user's transaction
        TransactionResult crossDelete = service.deleteTransaction(1, user2Tx.getId());
        assertFalse(crossDelete.isSuccess());
        assertEquals("Transaction not found or access denied.", crossDelete.getErrorMessage());
        assertEquals(2, txDAO.saved.size());

        // Delete own transaction
        TransactionResult ownDelete = service.deleteTransaction(1, user1Tx.getId());
        assertTrue(ownDelete.isSuccess());
        assertEquals(1, txDAO.saved.size());
        assertEquals(user2Tx.getId(), txDAO.saved.get(0).getId());
    }

    private void seedMultiUserTransactions() {
        service.addTransaction(1, "INCOME", "50000.00", "1", "2026-12-01", "Salary");
        service.addTransaction(1, "EXPENSE", "120.00", "6", "2026-12-05", "Morning coffee");
        service.addTransaction(1, "EXPENSE", "1500.00", "6", "2026-12-08", "Weekly groceries");
        service.addTransaction(1, "EXPENSE", "2500.00", "7", "2026-12-12", "Shoes");
        service.addTransaction(2, "EXPENSE", "900.00", "6", "2026-12-12", "User 2 dinner");
    }

    private static class InMemoryTransactionDAO extends TransactionDAO {
        final List<Transaction> saved = new ArrayList<>();
        private int seq = 1;

        @Override
        public Transaction createTransaction(Transaction tx) {
            tx.setId(seq++);
            saved.add(tx);
            return tx;
        }

        @Override
        public Optional<Transaction> findByIdAndUserId(int transactionId, int userId) {
            return saved.stream()
                .filter(t -> t.getId() == transactionId && t.getUserId() == userId)
                .findFirst();
        }

        @Override
        public int countTransactions(int userId, String search, String type, Integer categoryId, Date fromDate, Date toDate) {
            return filter(userId, search, type, categoryId, fromDate, toDate).size();
        }

        @Override
        public List<Transaction> findTransactions(
                int userId, String search, String type, Integer categoryId,
                Date fromDate, Date toDate, boolean sortOldestFirst, int limit, int offset) {
            List<Transaction> filtered = new ArrayList<>(filter(userId, search, type, categoryId, fromDate, toDate));
            Comparator<Transaction> cmp = Comparator
                .comparing(Transaction::getTransactionDate)
                .thenComparingInt(Transaction::getId);
            if (!sortOldestFirst) {
                cmp = cmp.reversed();
            }
            filtered.sort(cmp);
            int from = Math.min(offset, filtered.size());
            int to = Math.min(from + limit, filtered.size());
            return filtered.subList(from, to);
        }

        @Override
        public boolean updateTransaction(Transaction tx) {
            return findByIdAndUserId(tx.getId(), tx.getUserId()).isPresent();
        }

        @Override
        public boolean deleteTransaction(int transactionId, int userId) {
            return saved.removeIf(t -> t.getId() == transactionId && t.getUserId() == userId);
        }

        private List<Transaction> filter(
                int userId, String search, String type, Integer categoryId, Date fromDate, Date toDate) {
            String q = search == null ? "" : search.toLowerCase(Locale.ROOT);
            return saved.stream()
                .filter(t -> t.getUserId() == userId)
                .filter(t -> q.isEmpty() || (t.getDescription() != null && t.getDescription().toLowerCase(Locale.ROOT).contains(q)))
                .filter(t -> type == null || type.equals(t.getTransactionType()))
                .filter(t -> categoryId == null || categoryId.equals(t.getCategoryId()))
                .filter(t -> fromDate == null || !t.getTransactionDate().before(fromDate))
                .filter(t -> toDate == null || !t.getTransactionDate().after(toDate))
                .toList();
        }
    }

    private static class StubCategoryDAO extends CategoryDAO {
        private final List<Category> categories = List.of(
            new Category(1, null, "Salary", "INCOME"),
            new Category(6, null, "Food", "EXPENSE"),
            new Category(7, null, "Shopping", "EXPENSE"),
            new Category(99, 2, "User2 Private", "EXPENSE")
        );

        @Override
        public List<Category> findAllAccessibleByUser(int userId) {
            return categories.stream()
                .filter(c -> c.getUserId() == null || c.getUserId() == userId)
                .toList();
        }

        @Override
        public Optional<Category> findAccessibleById(int categoryId, int userId) {
            return categories.stream()
                .filter(c -> c.getId() == categoryId && (c.getUserId() == null || c.getUserId() == userId))
                .findFirst();
        }
    }
}
