-- Run against the existing database selected by PHARMACY_DB_NAME.
-- Adds prescription dosage fields without replacing existing sale items.

SET @has_line_kind = (
    SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'sale_items' AND COLUMN_NAME = 'line_kind'
);
SET @migration_sql = IF(@has_line_kind = 0,
    'ALTER TABLE sale_items ADD COLUMN line_kind ENUM(''PRESCRIBED'', ''ADD_ON'') NULL AFTER treatment_days',
    'SELECT 1');
PREPARE sale_item_migration FROM @migration_sql;
EXECUTE sale_item_migration;
DEALLOCATE PREPARE sale_item_migration;

SET @has_dose_amount = (
    SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'sale_items' AND COLUMN_NAME = 'dose_amount'
);
SET @migration_sql = IF(@has_dose_amount = 0,
    'ALTER TABLE sale_items ADD COLUMN dose_amount DECIMAL(9, 3) NULL AFTER line_kind',
    'SELECT 1');
PREPARE sale_item_migration FROM @migration_sql;
EXECUTE sale_item_migration;
DEALLOCATE PREPARE sale_item_migration;

SET @has_dose_unit = (
    SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'sale_items' AND COLUMN_NAME = 'dose_unit'
);
SET @migration_sql = IF(@has_dose_unit = 0,
    'ALTER TABLE sale_items ADD COLUMN dose_unit ENUM(''TABLET'', ''CAPSULE'', ''PACKET'', ''ML'', ''DROP'', ''DOSE'') NULL AFTER dose_amount',
    'SELECT 1');
PREPARE sale_item_migration FROM @migration_sql;
EXECUTE sale_item_migration;
DEALLOCATE PREPARE sale_item_migration;

SET @has_dose_timing = (
    SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'sale_items' AND COLUMN_NAME = 'dose_timing'
);
SET @migration_sql = IF(@has_dose_timing = 0,
    'ALTER TABLE sale_items ADD COLUMN dose_timing ENUM(''BEFORE_MEAL'', ''WITH_MEAL'', ''AFTER_MEAL'', ''BEFORE_BED'') NULL AFTER dose_unit',
    'SELECT 1');
PREPARE sale_item_migration FROM @migration_sql;
EXECUTE sale_item_migration;
DEALLOCATE PREPARE sale_item_migration;

SET @has_dose_sessions = (
    SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'sale_items' AND COLUMN_NAME = 'dose_sessions'
);
SET @migration_sql = IF(@has_dose_sessions = 0,
    'ALTER TABLE sale_items ADD COLUMN dose_sessions TINYINT UNSIGNED NOT NULL DEFAULT 0 AFTER dose_timing',
    'SELECT 1');
PREPARE sale_item_migration FROM @migration_sql;
EXECUTE sale_item_migration;
DEALLOCATE PREPARE sale_item_migration;

SET @has_dose_amount_check = (
    SELECT COUNT(*) FROM information_schema.TABLE_CONSTRAINTS
    WHERE CONSTRAINT_SCHEMA = DATABASE() AND TABLE_NAME = 'sale_items'
      AND CONSTRAINT_NAME = 'chk_sale_items_dose_amount'
);
SET @migration_sql = IF(@has_dose_amount_check = 0,
    'ALTER TABLE sale_items ADD CONSTRAINT chk_sale_items_dose_amount CHECK ((dose_amount IS NULL AND dose_unit IS NULL) OR (dose_amount IS NOT NULL AND dose_amount > 0 AND dose_unit IS NOT NULL))',
    'SELECT 1');
PREPARE sale_item_migration FROM @migration_sql;
EXECUTE sale_item_migration;
DEALLOCATE PREPARE sale_item_migration;

SET @has_dose_sessions_check = (
    SELECT COUNT(*) FROM information_schema.TABLE_CONSTRAINTS
    WHERE CONSTRAINT_SCHEMA = DATABASE() AND TABLE_NAME = 'sale_items'
      AND CONSTRAINT_NAME = 'chk_sale_items_dose_sessions'
);
SET @migration_sql = IF(@has_dose_sessions_check = 0,
    'ALTER TABLE sale_items ADD CONSTRAINT chk_sale_items_dose_sessions CHECK (dose_sessions BETWEEN 0 AND 15)',
    'SELECT 1');
PREPARE sale_item_migration FROM @migration_sql;
EXECUTE sale_item_migration;
DEALLOCATE PREPARE sale_item_migration;
