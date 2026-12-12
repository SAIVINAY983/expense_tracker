package com.expensetracker.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for RFC-4180 CSV escaping and spreadsheet formula-injection protection.
 */
class CsvUtilTest {

    @Test
    void escapeCell_handlesNullEmptyAndPlainText() {
        assertEquals("", CsvUtil.escapeCell(null));
        assertEquals("", CsvUtil.escapeCell(""));
        assertEquals("Groceries", CsvUtil.escapeCell("Groceries"));
    }

    @Test
    void escapeCell_quotesCommasQuotesAndNewlines() {
        assertEquals("\"Food, Drinks\"", CsvUtil.escapeCell("Food, Drinks"));
        assertEquals("\"Say \"\"Hi\"\"\"", CsvUtil.escapeCell("Say \"Hi\""));
        assertEquals("\"Line1\nLine2\"", CsvUtil.escapeCell("Line1\nLine2"));
    }

    @Test
    void escapeCell_neutralizesFormulaInjection() {
        assertEquals("\"'=CMD('calc')\"", CsvUtil.escapeCell("=CMD('calc')"));
        assertEquals("\"'+1+1\"", CsvUtil.escapeCell("+1+1"));
        assertEquals("\"'-1+1\"", CsvUtil.escapeCell("-1+1"));
        assertEquals("\"'@SUM(A1:A2)\"", CsvUtil.escapeCell("@SUM(A1:A2)"));
        assertEquals("\"'\tcalc\"", CsvUtil.escapeCell("\tcalc"));
    }
}
