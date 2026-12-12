package com.expensetracker.model;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;

/**
 * Aggregated analytics and reporting data for the selected date range.
 */
public class FinancialReport {

    private BigDecimal totalIncome = BigDecimal.ZERO;
    private BigDecimal totalExpenses = BigDecimal.ZERO;
    private BigDecimal netSavings = BigDecimal.ZERO;
    private BigDecimal savingsRate = BigDecimal.ZERO;

    private List<MonthlyReportPoint> monthlySeries = Collections.emptyList();
    private List<CategoryBreakdown> expenseByCategory = Collections.emptyList();
    private List<CategoryBreakdown> topExpenseCategories = Collections.emptyList();
    private List<Transaction> recentTransactions = Collections.emptyList();

    private String periodLabel;
    private String errorMessage;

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

    public BigDecimal getNetSavings() {
        return netSavings;
    }

    public void setNetSavings(BigDecimal netSavings) {
        this.netSavings = netSavings != null ? netSavings : BigDecimal.ZERO;
    }

    public BigDecimal getSavingsRate() {
        return savingsRate;
    }

    public void setSavingsRate(BigDecimal savingsRate) {
        this.savingsRate = savingsRate != null ? savingsRate : BigDecimal.ZERO;
    }

    public List<MonthlyReportPoint> getMonthlySeries() {
        return monthlySeries;
    }

    public void setMonthlySeries(List<MonthlyReportPoint> monthlySeries) {
        this.monthlySeries = monthlySeries != null ? monthlySeries : Collections.emptyList();
    }

    public List<CategoryBreakdown> getExpenseByCategory() {
        return expenseByCategory;
    }

    public void setExpenseByCategory(List<CategoryBreakdown> expenseByCategory) {
        this.expenseByCategory = expenseByCategory != null ? expenseByCategory : Collections.emptyList();
    }

    public List<CategoryBreakdown> getTopExpenseCategories() {
        return topExpenseCategories;
    }

    public void setTopExpenseCategories(List<CategoryBreakdown> topExpenseCategories) {
        this.topExpenseCategories = topExpenseCategories != null ? topExpenseCategories : Collections.emptyList();
    }

    public List<Transaction> getRecentTransactions() {
        return recentTransactions;
    }

    public void setRecentTransactions(List<Transaction> recentTransactions) {
        this.recentTransactions = recentTransactions != null ? recentTransactions : Collections.emptyList();
    }

    public String getPeriodLabel() {
        return periodLabel;
    }

    public void setPeriodLabel(String periodLabel) {
        this.periodLabel = periodLabel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    public static class MonthlyReportPoint {
        private final String monthKey;
        private final String monthLabel;
        private final BigDecimal income;
        private final BigDecimal expense;
        private final BigDecimal netSavings;

        public MonthlyReportPoint(String monthKey, String monthLabel, BigDecimal income, BigDecimal expense) {
            this.monthKey = monthKey;
            this.monthLabel = monthLabel;
            this.income = income != null ? income : BigDecimal.ZERO;
            this.expense = expense != null ? expense : BigDecimal.ZERO;
            this.netSavings = this.income.subtract(this.expense);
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

        public BigDecimal getNetSavings() {
            return netSavings;
        }
    }

    public static class CategoryBreakdown {
        private final String categoryName;
        private final BigDecimal amount;
        private final BigDecimal percentage;

        public CategoryBreakdown(String categoryName, BigDecimal amount, BigDecimal percentage) {
            this.categoryName = categoryName;
            this.amount = amount != null ? amount : BigDecimal.ZERO;
            this.percentage = percentage != null ? percentage : BigDecimal.ZERO;
        }

        public String getCategoryName() {
            return categoryName;
        }

        public BigDecimal getAmount() {
            return amount;
        }

        public BigDecimal getPercentage() {
            return percentage;
        }
    }
}
