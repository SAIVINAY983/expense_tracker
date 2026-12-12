package com.expensetracker.service;

import com.expensetracker.dao.DashboardDAO;
import com.expensetracker.model.FinancialSummary;
import com.expensetracker.model.FinancialSummary.CategoryAmount;
import com.expensetracker.model.FinancialSummary.MonthlyPoint;
import com.expensetracker.model.Transaction;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.sql.Date;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for Phase 4 DashboardService: empty state, balance calculations,
 * monthly & category chart series, and user data isolation.
 */
class DashboardServiceTest {

    private StubDashboardDAO stubDAO;
    private DashboardService dashboardService;

    @BeforeEach
    void setUp() {
        stubDAO = new StubDashboardDAO();
        dashboardService = new DashboardService(stubDAO);
    }

    @Test
    void getFinancialSummary_newUser_returnsZeroBalancesAndEmptyState() throws SQLException {
        FinancialSummary summary = dashboardService.getFinancialSummary(99);

        assertEquals(0, summary.getTotalIncome().compareTo(BigDecimal.ZERO));
        assertEquals(0, summary.getTotalExpenses().compareTo(BigDecimal.ZERO));
        assertEquals(0, summary.getAvailableBalance().compareTo(BigDecimal.ZERO));
        assertEquals(0, summary.getCurrentMonthExpenses().compareTo(BigDecimal.ZERO));
        assertTrue(summary.getMonthlySeries().isEmpty());
        assertTrue(summary.getExpenseByCategory().isEmpty());
        assertTrue(summary.getRecentTransactions().isEmpty());
        assertFalse(summary.isHasTransactions());
    }

    @Test
    void getFinancialSummary_withIncomeAndExpenses_calculatesBalanceAndCharts() throws SQLException {
        stubDAO.seedUser1Data();

        FinancialSummary summary = dashboardService.getFinancialSummary(1);

        assertTrue(summary.isHasTransactions());
        assertEquals(new BigDecimal("50000.00"), summary.getTotalIncome());
        assertEquals(new BigDecimal("18500.50"), summary.getTotalExpenses());
        assertEquals(new BigDecimal("31499.50"), summary.getAvailableBalance());
        assertEquals(new BigDecimal("8500.50"), summary.getCurrentMonthExpenses());

        assertEquals(2, summary.getMonthlySeries().size());
        assertEquals(2, summary.getExpenseByCategory().size());
        assertEquals(2, summary.getRecentTransactions().size());

        String monthLabelsJson = dashboardService.toJsonStringArray(
            dashboardService.extractMonthLabels(summary.getMonthlySeries())
        );
        String monthlyIncomeJson = dashboardService.toJsonNumberArray(
            dashboardService.extractMonthlyIncome(summary.getMonthlySeries())
        );
        String categoryLabelsJson = dashboardService.toJsonStringArray(
            dashboardService.extractCategoryLabels(summary.getExpenseByCategory())
        );

        assertEquals("[\"Nov 2026\",\"Dec 2026\"]", monthLabelsJson);
        assertEquals("[20000.00,30000.00]", monthlyIncomeJson);
        assertEquals("[\"Rent\",\"Food\"]", categoryLabelsJson);
    }

    @Test
    void getFinancialSummary_isolatesUsers() throws SQLException {
        stubDAO.seedUser1Data();

        FinancialSummary user1 = dashboardService.getFinancialSummary(1);
        FinancialSummary user2 = dashboardService.getFinancialSummary(2);

        assertEquals(new BigDecimal("31499.50"), user1.getAvailableBalance());
        assertEquals(0, user2.getAvailableBalance().compareTo(BigDecimal.ZERO));
        assertFalse(user2.isHasTransactions());
    }

    private static class StubDashboardDAO extends DashboardDAO {
        private final Map<Integer, FinancialSummary> totalsByUser = new HashMap<>();
        private final Map<Integer, List<MonthlyPoint>> monthlyByUser = new HashMap<>();
        private final Map<Integer, List<CategoryAmount>> categoriesByUser = new HashMap<>();
        private final Map<Integer, List<Transaction>> recentByUser = new HashMap<>();

        void seedUser1Data() {
            FinancialSummary s = new FinancialSummary();
            s.setTotalIncome(new BigDecimal("50000.00"));
            s.setTotalExpenses(new BigDecimal("18500.50"));
            s.setCurrentMonthExpenses(new BigDecimal("8500.50"));
            totalsByUser.put(1, s);

            monthlyByUser.put(1, List.of(
                new MonthlyPoint("2026-11", "Nov 2026", new BigDecimal("20000.00"), new BigDecimal("10000.00")),
                new MonthlyPoint("2026-12", "Dec 2026", new BigDecimal("30000.00"), new BigDecimal("8500.50"))
            ));

            categoriesByUser.put(1, List.of(
                new CategoryAmount("Rent", new BigDecimal("12000.00")),
                new CategoryAmount("Food", new BigDecimal("6500.50"))
            ));

            Transaction t1 = new Transaction();
            t1.setId(1);
            t1.setUserId(1);
            t1.setTransactionType("INCOME");
            t1.setCategoryName("Salary");
            t1.setAmount(new BigDecimal("30000.00"));
            t1.setTransactionDate(Date.valueOf(LocalDate.now()));
            t1.setDescription("December Salary");

            Transaction t2 = new Transaction();
            t2.setId(2);
            t2.setUserId(1);
            t2.setTransactionType("EXPENSE");
            t2.setCategoryName("Food");
            t2.setAmount(new BigDecimal("8500.50"));
            t2.setTransactionDate(Date.valueOf(LocalDate.now()));
            t2.setDescription("Groceries");

            recentByUser.put(1, List.of(t1, t2));
        }

        @Override
        public FinancialSummary loadSummaryTotals(int userId) {
            return totalsByUser.getOrDefault(userId, new FinancialSummary());
        }

        @Override
        public List<MonthlyPoint> findMonthlySeries(int userId) {
            return monthlyByUser.getOrDefault(userId, List.of());
        }

        @Override
        public List<CategoryAmount> findExpenseByCategory(int userId) {
            return categoriesByUser.getOrDefault(userId, List.of());
        }

        @Override
        public List<Transaction> findRecentTransactions(int userId) {
            return recentByUser.getOrDefault(userId, List.of());
        }
    }
}
