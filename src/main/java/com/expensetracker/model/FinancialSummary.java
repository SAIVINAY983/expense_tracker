package com.expensetracker.model;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;

/**
 * Aggregated financial summary for the logged-in user's dashboard.
 */
public class FinancialSummary {

    private BigDecimal totalIncome = BigDecimal.ZERO;
    private BigDecimal totalExpenses = BigDecimal.ZERO;
    private BigDecimal availableBalance = BigDecimal.ZERO;
    private BigDecimal currentMonthExpenses = BigDecimal.ZERO;

    private List<MonthlyPoint> monthlySeries = Collections.emptyList();
    private List<CategoryAmount> expenseByCategory = Collections.emptyList();
    private List<Transaction> recentTransactions = Collections.emptyList();

    public BigDecimal getTotalIncome() {
        return totalIncome;
    }

    public void setTotalIncome(BigDecimal totalIncome) {
        this.totalIncome = totalIncome != null ? totalIncome : BigDecimal.ZERO;
    }

    public BigDecimal getTotalExpenses() {
        return totalExpenses;
    }

    public void setTotalExpenses(BigDecimal totalExpenses) {
        this.totalExpenses = totalExpenses != null ? totalExpenses : BigDecimal.ZERO;
    }

    public BigDecimal getAvailableBalance() {
        return availableBalance;
    }

    public void setAvailableBalance(BigDecimal availableBalance) {
        this.availableBalance = availableBalance != null ? availableBalance : BigDecimal.ZERO;
    }

    public BigDecimal getCurrentMonthExpenses() {
        return currentMonthExpenses;
    }

    public void setCurrentMonthExpenses(BigDecimal currentMonthExpenses) {
        this.currentMonthExpenses = currentMonthExpenses != null ? currentMonthExpenses : BigDecimal.ZERO;
    }

    public List<MonthlyPoint> getMonthlySeries() {
        return monthlySeries;
    }

    public void setMonthlySeries(List<MonthlyPoint> monthlySeries) {
        this.monthlySeries = monthlySeries != null ? monthlySeries : Collections.emptyList();
    }

    public List<CategoryAmount> getExpenseByCategory() {
        return expenseByCategory;
    }

    public void setExpenseByCategory(List<CategoryAmount> expenseByCategory) {
        this.expenseByCategory = expenseByCategory != null ? expenseByCategory : Collections.emptyList();
    }

    public List<Transaction> getRecentTransactions() {
        return recentTransactions;
    }

    public void setRecentTransactions(List<Transaction> recentTransactions) {
        this.recentTransactions = recentTransactions != null ? recentTransactions : Collections.emptyList();
    }

    public boolean isHasTransactions() {
        return !recentTransactions.isEmpty()
            || totalIncome.compareTo(BigDecimal.ZERO) > 0
            || totalExpenses.compareTo(BigDecimal.ZERO) > 0;
    }

    /**
     * Monthly income and expense totals for Chart.js bar/trend charts.
     */
    public static class MonthlyPoint {
        private final String monthKey;   // e.g. "2026-12"
        private final String monthLabel; // e.g. "Dec 2026"
        private final BigDecimal income;
        private final BigDecimal expense;

        public MonthlyPoint(String monthKey, String monthLabel, BigDecimal income, BigDecimal expense) {
            this.monthKey = monthKey;
            this.monthLabel = monthLabel;
            this.income = income != null ? income : BigDecimal.ZERO;
            this.expense = expense != null ? expense : BigDecimal.ZERO;
        }

        public String getMonthKey() {
            return monthKey;
        }

        public String getMonthLabel() {
            return monthLabel;
        }

        public BigDecimal getIncome() {
            return income;
        }

        public BigDecimal getExpense() {
            return expense;
        }
    }

    /**
     * Category-wise expense total for Chart.js doughnut chart.
     */
    public static class CategoryAmount {
        private final String categoryName;
        private final BigDecimal amount;

        public CategoryAmount(String categoryName, BigDecimal amount) {
            this.categoryName = categoryName;
            this.amount = amount != null ? amount : BigDecimal.ZERO;
        }

        public String getCategoryName() {
            return categoryName;
        }

        public BigDecimal getAmount() {
            return amount;
        }
    }
}
