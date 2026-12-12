package com.expensetracker.util;

/**
 * Utility for generating RFC-4180 compliant CSV cells with protection
 * against spreadsheet formula injection (CSV injection).
 */
public final class CsvUtil {

    private CsvUtil() {
        // Utility class
    }

    /**
     * Neutralizes formula injection triggers (=, +, -, @, tab, CR) and
     * applies RFC-4180 quoting/escaping.
     */
    public static String escapeCell(String value) {
        if (value == null || value.isEmpty()) {
            return "";
        }

        String sanitized = value;
        char first = sanitized.charAt(0);
        if (first == '=' || first == '+' || first == '-' || first == '@' || first == '\t' || first == '\r') {
            sanitized = "'" + sanitized;
        }

        boolean needsQuotes = sanitized.indexOf(',') >= 0
            || sanitized.indexOf('"') >= 0
            || sanitized.indexOf('\n') >= 0
            || sanitized.indexOf('\r') >= 0
            || sanitized.startsWith("'");

        if (!needsQuotes) {
            return sanitized;
        }

        return "\"" + sanitized.replace("\"", "\"\"") + "\"";
    }
}
