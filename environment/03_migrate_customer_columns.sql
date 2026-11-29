-- Run against the existing database selected by PHARMACY_DB_NAME.
-- Each column is added only when it is missing, so this migration is safe to rerun.

SET @has_customer_dob = (
    SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'customers' AND COLUMN_NAME = 'date_of_birth'
);
SET @migration_sql = IF(@has_customer_dob = 0,
    'ALTER TABLE customers ADD COLUMN date_of_birth DATE NULL AFTER email', 'SELECT 1');
PREPARE customer_migration FROM @migration_sql;
EXECUTE customer_migration;
DEALLOCATE PREPARE customer_migration;

SET @has_customer_dob_year = (
    SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'customers' AND COLUMN_NAME = 'date_of_birth_year'
);
SET @migration_sql = IF(@has_customer_dob_year = 0,
    'ALTER TABLE customers ADD COLUMN date_of_birth_year SMALLINT UNSIGNED NULL AFTER date_of_birth',
    'SELECT 1');
PREPARE customer_migration FROM @migration_sql;
EXECUTE customer_migration;
DEALLOCATE PREPARE customer_migration;

SET @has_customer_dob_month = (
    SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'customers' AND COLUMN_NAME = 'date_of_birth_month'
);
SET @migration_sql = IF(@has_customer_dob_month = 0,
    'ALTER TABLE customers ADD COLUMN date_of_birth_month TINYINT UNSIGNED NULL AFTER date_of_birth_year',
    'SELECT 1');
PREPARE customer_migration FROM @migration_sql;
EXECUTE customer_migration;
DEALLOCATE PREPARE customer_migration;

SET @has_customer_blocked = (
    SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'customers' AND COLUMN_NAME = 'is_blocked'
);
SET @migration_sql = IF(@has_customer_blocked = 0,
    'ALTER TABLE customers ADD COLUMN is_blocked TINYINT(1) NOT NULL DEFAULT 0 AFTER is_active',
    'SELECT 1');
PREPARE customer_migration FROM @migration_sql;
EXECUTE customer_migration;
DEALLOCATE PREPARE customer_migration;

SET @has_customer_block_reason = (
    SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'customers' AND COLUMN_NAME = 'block_reason'
);
SET @migration_sql = IF(@has_customer_block_reason = 0,
    'ALTER TABLE customers ADD COLUMN block_reason VARCHAR(255) NULL AFTER is_blocked',
    'SELECT 1');
PREPARE customer_migration FROM @migration_sql;
EXECUTE customer_migration;
DEALLOCATE PREPARE customer_migration;
