-- ============================================================
-- Personal Expense Tracker - Predefined Categories Seed Script
-- Safe to re-run (idempotent).
-- ============================================================

USE expense_tracker_db;

-- Predefined INCOME categories
INSERT INTO categories (user_id, category_name, transaction_type)
SELECT NULL, v.category_name, 'INCOME'
FROM (
    SELECT 'Salary' AS category_name
    UNION ALL SELECT 'Freelancing'
    UNION ALL SELECT 'Business'
    UNION ALL SELECT 'Investments'
    UNION ALL SELECT 'Other Income'
) AS v
WHERE NOT EXISTS (
    SELECT 1 FROM categories c
    WHERE c.user_id IS NULL
      AND c.category_name = v.category_name
      AND c.transaction_type = 'INCOME'
);

-- Predefined EXPENSE categories
INSERT INTO categories (user_id, category_name, transaction_type)
SELECT NULL, v.category_name, 'EXPENSE'
FROM (
    SELECT 'Food' AS category_name
    UNION ALL SELECT 'Shopping'
    UNION ALL SELECT 'Transportation'
    UNION ALL SELECT 'Education'
    UNION ALL SELECT 'Healthcare'
    UNION ALL SELECT 'Entertainment'
    UNION ALL SELECT 'Rent'
    UNION ALL SELECT 'Bills'
    UNION ALL SELECT 'Other Expenses'
) AS v
WHERE NOT EXISTS (
    SELECT 1 FROM categories c
    WHERE c.user_id IS NULL
      AND c.category_name = v.category_name
      AND c.transaction_type = 'EXPENSE'
);
