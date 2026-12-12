package com.expensetracker.service;

import com.expensetracker.dao.ReportDAO;
import com.expensetracker.model.FinancialReport;
import com.expensetracker.model.FinancialReport.CategoryBreakdown;
import com.expensetracker.model.FinancialReport.MonthlyReportPoint;
import com.expensetracker.model.Transaction;
import com.expensetracker.service.ReportService.DateRange;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.sql.Date;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for Phase 7 ReportService: savings rate (including zero-income safety),
 * date range presets, custom range validation, top 5 expense categories, and user isolation.
 */
class ReportServiceTest {

    private StubReportDAO stubDAO;
    private ReportService reportService;

    @BeforeEach
    void setUp() {
        stubDAO = new StubReportDAO();
        reportService = new ReportService(stubDAO);
    }

    @Test
    void generateReport_zeroIncome_handlesDivisionSafely() {
        FinancialReport report = reportService.generateReport(99, "6m", null, null, LocalDate.of(2026, 12, 12));

        assertNull(report.getErrorMessage());
        assertEquals(0, report.getTotalIncome().compareTo(BigDecimal.ZERO));
        assertEquals(0, report.getTotalExpenses().compareTo(BigDecimal.ZERO));
        assertEquals(0, report.getNetSavings().compareTo(BigDecimal.ZERO));
        assertEquals(new BigDecimal("0.0"), report.getSavingsRate());
    }

    @Test
    void generateReport_calculatesNetSavingsSavingsRateAndTop5Categories() {
        stubDAO.seedUser1();

        FinancialReport report = reportService.generateReport(1, "6m", null, null, LocalDate.of(2026, 12, 12));

        assertNull(report.getErrorMessage());
        assertEquals(new BigDecimal("100000.00"), report.getTotalIncome());
        assertEquals(new BigDecimal("40000.00"), report.getTotalExpenses());
        assertEquals(new BigDecimal("60000.00"), report.getNetSavings());
        assertEquals(new BigDecimal("60.0"), report.getSavingsRate());

        // 6 categories seeded -> topExpenseCategories capped at 5
        assertEquals(6, report.getExpenseByCategory().size());
        assertEquals(5, report.getTopExpenseCategories().size());
        assertEquals("Rent", report.getTopExpenseCategories().get(0).getCategoryName());
        assertEquals(new BigDecimal("50.0"), report.getTopExpenseCategories().get(0).getPercentage());

        // Monthly savings JSON
        String savingsJson = reportService.toJsonNumberArray(
            reportService.extractMonthlySavings(report.getMonthlySeries())
        );
        assertEquals("[30000.00,30000.00]", savingsJson);
    }

    @Test
    void resolveDateRange_presetsAndCustomValidation() {
        LocalDate today = LocalDate.of(2026, 12, 12);

        DateRange currentMonth = reportService.resolveDateRange("current_month", null, null, today);
        assertEquals(LocalDate.of(2026, 12, 1), currentMonth.fromDate);
        assertEquals(today, currentMonth.toDate);

        DateRange prevMonth = reportService.resolveDateRange("prev_month", null, null, today);
        assertEquals(LocalDate.of(2026, 11, 1), prevMonth.fromDate);
        assertEquals(LocalDate.of(2026, 11, 30), prevMonth.toDate);

        DateRange twelveMonths = reportService.resolveDateRange("12m", null, null, today);
        assertEquals(LocalDate.of(2026, 1, 1), twelveMonths.fromDate);

        FinancialReport invertedCustom = reportService.generateReport(1, "custom", "2026-12-12", "2026-12-01", today);
        assertNotNull(invertedCustom.getErrorMessage());
        assertEquals("'From Date' cannot be after 'To Date'.", invertedCustom.getErrorMessage());
    }

    @Test
    void generateReport_isolatesUsers() {
        stubDAO.seedUser1();

        FinancialReport user2 = reportService.generateReport(2, "6m", null, null, LocalDate.of(2026, 12, 12));
        assertEquals(0, user2.getTotalIncome().compareTo(BigDecimal.ZERO));
        assertTrue(user2.getTopExpenseCategories().isEmpty());
    }

    private static class StubReportDAO extends ReportDAO {
        private final Map<Integer, FinancialReport> totals = new HashMap<>();
        private final Map<Integer, List<MonthlyReportPoint>> monthly = new HashMap<>();
        private final Map<Integer, List<CategoryBreakdown>> categories = new HashMap<>();

        void seedUser1() {
            FinancialReport r = new FinancialReport();
            r.setTotalIncome(new BigDecimal("100000.00"));
            r.setTotalExpenses(new BigDecimal("40000.00"));
            totals.put(1, r);

            monthly.put(1, List.of(
                new MonthlyReportPoint("2026-11", "Nov 2026", new BigDecimal("50000.00"), new BigDecimal("20000.00")),
                new MonthlyReportPoint("2026-12", "Dec 2026", new BigDecimal("50000.00"), new BigDecimal("20000.00"))
            ));

            categories.put(1, List.of(
                new CategoryBreakdown("Rent", new BigDecimal("20000.00"), BigDecimal.ZERO),
                new CategoryBreakdown("Food", new BigDecimal("8000.00"), BigDecimal.ZERO),
                new CategoryBreakdown("Shopping", new BigDecimal("5000.00"), BigDecimal.ZERO),
                new CategoryBreakdown("Bills", new BigDecimal("3000.00"), BigDecimal.ZERO),
                new CategoryBreakdown("Transportation", new BigDecimal("2500.00"), BigDecimal.ZERO),
                new CategoryBreakdown("Entertainment", new BigDecimal("1500.00"), BigDecimal.ZERO)
            ));
        }

        @Override
        public FinancialReport loadTotals(int userId, Date fromDate, Date toDate) {
            return totals.getOrDefault(userId, new FinancialReport());
        }

        @Override
        public List<MonthlyReportPoint> findMonthlySeries(int userId, Date fromDate, Date toDate) {
            return monthly.getOrDefault(userId, List.of());
        }

        @Override
        public List<CategoryBreakdown> findExpenseByCategory(int userId, Date fromDate, Date toDate) {
            return categories.getOrDefault(userId, List.of());
        }

        @Override
        public List<Transaction> findRecentTransactions(int userId, Date fromDate, Date toDate) {
            return List.of();
        }
    }
}
