package com.expensetracker.service;

import com.expensetracker.dao.ReportDAO;
import com.expensetracker.model.FinancialReport;
import com.expensetracker.model.FinancialReport.CategoryBreakdown;
import com.expensetracker.model.FinancialReport.MonthlyReportPoint;
import com.expensetracker.util.ValidationUtil;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Date;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Business logic for generating financial analytics, savings rate,
 * category percentages, and date-range reports.
 */
public class ReportService {

    private static final BigDecimal HUNDRED = new BigDecimal("100");

    private final ReportDAO reportDAO;

    public ReportService() {
        this(new ReportDAO());
    }

    public ReportService(ReportDAO reportDAO) {
        this.reportDAO = reportDAO;
    }

    public DateRange resolveDateRange(String period, String fromDateStr, String toDateStr, LocalDate today) {
        String p = ValidationUtil.isBlank(period) ? "6m" : period.trim().toLowerCase();

        switch (p) {
            case "current_month":
                return new DateRange("current_month", "Current Month",
                    today.withDayOfMonth(1), today, null);
            case "prev_month":
                YearMonth prev = YearMonth.from(today).minusMonths(1);
                return new DateRange("prev_month", "Previous Month",
                    prev.atDay(1), prev.atEndOfMonth(), null);
            case "3m":
                return new DateRange("3m", "Last 3 Months",
                    today.minusMonths(2).withDayOfMonth(1), today, null);
            case "12m":
                return new DateRange("12m", "Last 12 Months",
                    today.minusMonths(11).withDayOfMonth(1), today, null);
            case "custom":
                if (ValidationUtil.isBlank(fromDateStr) || ValidationUtil.isBlank(toDateStr)) {
                    return new DateRange("custom", "Custom Range",
                        today.minusMonths(5).withDayOfMonth(1), today,
                        "Please select both From Date and To Date for a custom range.");
                }
                try {
                    LocalDate from = LocalDate.parse(fromDateStr.trim());
                    LocalDate to = LocalDate.parse(toDateStr.trim());
                    if (from.isAfter(to)) {
                        return new DateRange("custom", "Custom Range",
                            today.minusMonths(5).withDayOfMonth(1), today,
                            "'From Date' cannot be after 'To Date'.");
                    }
                    return new DateRange("custom", from + " to " + to, from, to, null);
                } catch (DateTimeParseException e) {
                    return new DateRange("custom", "Custom Range",
                        today.minusMonths(5).withDayOfMonth(1), today,
                        "Invalid custom date format.");
                }
            default:
                return new DateRange("6m", "Last 6 Months",
                    today.minusMonths(5).withDayOfMonth(1), today, null);
        }
    }

    public FinancialReport generateReport(int userId, String period, String fromDateStr, String toDateStr) {
        return generateReport(userId, period, fromDateStr, toDateStr, LocalDate.now());
    }

    public FinancialReport generateReport(
            int userId, String period, String fromDateStr, String toDateStr, LocalDate today) {

        DateRange range = resolveDateRange(period, fromDateStr, toDateStr, today);
        if (range.errorMessage != null) {
            FinancialReport invalid = new FinancialReport();
            invalid.setPeriodLabel(range.label);
            invalid.setErrorMessage(range.errorMessage);
            return invalid;
        }

        Date sqlFrom = Date.valueOf(range.fromDate);
        Date sqlTo = Date.valueOf(range.toDate);

        try {
            FinancialReport report = reportDAO.loadTotals(userId, sqlFrom, sqlTo);
            report.setPeriodLabel(range.label);

            BigDecimal income = report.getTotalIncome();
            BigDecimal expenses = report.getTotalExpenses();
            BigDecimal netSavings = income.subtract(expenses);
            report.setNetSavings(netSavings);

            if (income.compareTo(BigDecimal.ZERO) > 0) {
                BigDecimal rate = netSavings
                    .multiply(HUNDRED)
                    .divide(income, 1, RoundingMode.HALF_UP);
                report.setSavingsRate(rate);
            } else {
                report.setSavingsRate(BigDecimal.ZERO.setScale(1, RoundingMode.HALF_UP));
            }

            report.setMonthlySeries(reportDAO.findMonthlySeries(userId, sqlFrom, sqlTo));

            List<CategoryBreakdown> rawCategories = reportDAO.findExpenseByCategory(userId, sqlFrom, sqlTo);
            List<CategoryBreakdown> withPercentages = rawCategories.stream()
                .map(c -> {
                    BigDecimal pct = expenses.compareTo(BigDecimal.ZERO) > 0
                        ? c.getAmount().multiply(HUNDRED).divide(expenses, 1, RoundingMode.HALF_UP)
                        : BigDecimal.ZERO.setScale(1, RoundingMode.HALF_UP);
                    return new CategoryBreakdown(c.getCategoryName(), c.getAmount(), pct);
                })
                .collect(Collectors.toList());

            report.setExpenseByCategory(withPercentages);
            report.setTopExpenseCategories(withPercentages.stream().limit(5).collect(Collectors.toList()));
            report.setRecentTransactions(reportDAO.findRecentTransactions(userId, sqlFrom, sqlTo));
            return report;
        } catch (SQLException e) {
            System.err.println("Database error generating report for userId=" + userId + ": " + e.getMessage());
            FinancialReport errorReport = new FinancialReport();
            errorReport.setPeriodLabel(range.label);
            errorReport.setErrorMessage("Unable to generate financial report right now. Please try again.");
            return errorReport;
        }
    }

    public String toJsonStringArray(List<String> values) {
        return "[" + values.stream()
            .map(v -> "\"" + escapeJson(v) + "\"")
            .collect(Collectors.joining(",")) + "]";
    }

    public String toJsonNumberArray(List<BigDecimal> values) {
        return "[" + values.stream()
            .map(v -> v != null ? v.toPlainString() : "0")
            .collect(Collectors.joining(",")) + "]";
    }

    public List<String> extractMonthLabels(List<MonthlyReportPoint> points) {
        return points.stream().map(MonthlyReportPoint::getMonthLabel).collect(Collectors.toList());
    }

    public List<BigDecimal> extractMonthlyIncome(List<MonthlyReportPoint> points) {
        return points.stream().map(MonthlyReportPoint::getIncome).collect(Collectors.toList());
    }

    public List<BigDecimal> extractMonthlyExpense(List<MonthlyReportPoint> points) {
        return points.stream().map(MonthlyReportPoint::getExpense).collect(Collectors.toList());
    }

    public List<BigDecimal> extractMonthlySavings(List<MonthlyReportPoint> points) {
        return points.stream().map(MonthlyReportPoint::getNetSavings).collect(Collectors.toList());
    }

    public List<String> extractCategoryLabels(List<CategoryBreakdown> categories) {
        return categories.stream().map(CategoryBreakdown::getCategoryName).collect(Collectors.toList());
    }

    public List<BigDecimal> extractCategoryAmounts(List<CategoryBreakdown> categories) {
        return categories.stream().map(CategoryBreakdown::getAmount).collect(Collectors.toList());
    }

    private String escapeJson(String value) {
        if (value == null) {
            return "";
        }
        return value.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    public static final class DateRange {
        public final String periodKey;
        public final String label;
        public final LocalDate fromDate;
        public final LocalDate toDate;
        public final String errorMessage;

        public DateRange(String periodKey, String label, LocalDate fromDate, LocalDate toDate, String errorMessage) {
            this.periodKey = periodKey;
            this.label = label;
            this.fromDate = fromDate;
            this.toDate = toDate;
            this.errorMessage = errorMessage;
        }
    }
}
