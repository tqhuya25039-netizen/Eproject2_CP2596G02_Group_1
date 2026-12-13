-- Schema CSDL quan ly cua hang: nhan su, san pham, kho va ban hang.
-- Yeu cau: MySQL 8.0.16+ (de ap dung day du cac CHECK constraint).
-- Import file 02_seed_nkp_db.sql sau khi tao schema de nap du lieu mau.

CREATE DATABASE IF NOT EXISTS nkp_db
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE nkp_db;
SET NAMES utf8mb4;

CREATE TABLE roles (
    role_id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    role_code VARCHAR(30) NOT NULL,
    role_name VARCHAR(80) NOT NULL,
    description VARCHAR(255) NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (role_id),
    UNIQUE KEY uq_roles_role_code (role_code)
) ENGINE=InnoDB;

CREATE TABLE employees (
    employee_id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    employee_code VARCHAR(20) NULL,
    full_name VARCHAR(120) NULL,
    phone VARCHAR(20) NULL,
    email VARCHAR(120) NULL,
    hire_date DATE NULL,
    employment_status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    role_id BIGINT UNSIGNED NULL,
    username VARCHAR(50) NULL,
    password_hash VARCHAR(255) NULL,
    is_active TINYINT(1) NOT NULL DEFAULT 0,
    account_created_at TIMESTAMP NULL DEFAULT NULL,
    PRIMARY KEY (employee_id),
    UNIQUE KEY uq_employees_employee_code (employee_code),
    UNIQUE KEY uq_employees_email (email),
    UNIQUE KEY uq_employees_username (username),
    CONSTRAINT fk_employees_role
        FOREIGN KEY (role_id) REFERENCES roles (role_id),
    CONSTRAINT chk_employees_status
        CHECK (employment_status IN ('ACTIVE', 'ON_LEAVE', 'INACTIVE')),
    CONSTRAINT chk_employees_account_active CHECK (is_active IN (0, 1)),
    CONSTRAINT chk_employees_account CHECK (
        (username IS NULL AND role_id IS NULL AND password_hash IS NULL AND is_active = 0)
        OR (username IS NOT NULL AND role_id IS NOT NULL AND password_hash IS NOT NULL)),
    CONSTRAINT chk_employees_profile CHECK (
        (employee_code IS NOT NULL AND full_name IS NOT NULL AND hire_date IS NOT NULL)
        OR (employee_code IS NULL AND full_name IS NULL AND hire_date IS NULL AND username IS NOT NULL))
) ENGINE=InnoDB;

CREATE TABLE shifts (
    shift_id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    shift_name VARCHAR(80) NOT NULL,
    start_time TIME NOT NULL,
    end_time TIME NOT NULL,
    break_minutes SMALLINT UNSIGNED NOT NULL DEFAULT 0,
    is_active TINYINT(1) NOT NULL DEFAULT 1,
    PRIMARY KEY (shift_id),
    UNIQUE KEY uq_shifts_name_start (shift_name, start_time),
    CONSTRAINT chk_shifts_time CHECK (start_time < end_time),
    CONSTRAINT chk_shifts_is_active CHECK (is_active IN (0, 1))
) ENGINE=InnoDB;

CREATE TABLE employee_availabilities (
    availability_id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    employee_id BIGINT UNSIGNED NOT NULL,
    available_date DATE NOT NULL,
    start_time TIME NOT NULL,
    end_time TIME NOT NULL,
    note VARCHAR(255) NULL,
    PRIMARY KEY (availability_id),
    KEY ix_availability_employee_date (employee_id, available_date),
    CONSTRAINT fk_availability_employee
        FOREIGN KEY (employee_id) REFERENCES employees (employee_id),
    CONSTRAINT chk_availability_time CHECK (start_time < end_time)
) ENGINE=InnoDB;

CREATE TABLE work_schedules (
    schedule_id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    week_start_date DATE NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'DRAFT',
    created_by BIGINT UNSIGNED NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (schedule_id),
    UNIQUE KEY uq_work_schedules_week (week_start_date),
    CONSTRAINT fk_work_schedules_creator
        FOREIGN KEY (created_by) REFERENCES employees (employee_id),
    CONSTRAINT chk_work_schedules_status
        CHECK (status IN ('DRAFT', 'PUBLISHED', 'CANCELLED'))
) ENGINE=InnoDB;

CREATE TABLE schedule_assignments (
    assignment_id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    schedule_id BIGINT UNSIGNED NOT NULL,
    employee_id BIGINT UNSIGNED NOT NULL,
    shift_id BIGINT UNSIGNED NOT NULL,
    work_date DATE NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'PLANNED',
    note VARCHAR(255) NULL,
    has_attendance BOOLEAN NOT NULL DEFAULT FALSE,
    check_in_at DATETIME NULL,
    check_out_at DATETIME NULL,
    attendance_note VARCHAR(255) NULL,
    PRIMARY KEY (assignment_id),
    UNIQUE KEY uq_assignment_slot (schedule_id, employee_id, work_date, shift_id),
    KEY ix_assignment_employee_date (employee_id, work_date),
    CONSTRAINT fk_assignments_schedule
        FOREIGN KEY (schedule_id) REFERENCES work_schedules (schedule_id),
    CONSTRAINT fk_assignments_employee
        FOREIGN KEY (employee_id) REFERENCES employees (employee_id),
    CONSTRAINT fk_assignments_shift
        FOREIGN KEY (shift_id) REFERENCES shifts (shift_id),
    CONSTRAINT chk_assignments_status
        CHECK (status IN ('PLANNED', 'CANCELLED', 'COMPLETED')),
    CONSTRAINT chk_assignments_attendance CHECK (
        has_attendance = TRUE OR (has_attendance = FALSE AND check_in_at IS NULL
            AND check_out_at IS NULL AND attendance_note IS NULL)),
    CONSTRAINT chk_attendance_time
        CHECK (check_out_at IS NULL OR check_in_at IS NOT NULL AND check_out_at >= check_in_at)
) ENGINE=InnoDB;

CREATE TABLE product_categories (
    category_id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    category_name VARCHAR(100) NOT NULL,
    description VARCHAR(255) NULL,
    is_active TINYINT(1) NOT NULL DEFAULT 1,
    PRIMARY KEY (category_id),
    UNIQUE KEY uq_categories_name (category_name),
    CONSTRAINT chk_categories_name CHECK (CHAR_LENGTH(TRIM(category_name)) > 0),
    CONSTRAINT chk_categories_is_active CHECK (is_active IN (0, 1))
) ENGINE=InnoDB;

CREATE TABLE suppliers (
    supplier_id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    supplier_code VARCHAR(20) NOT NULL,
    supplier_name VARCHAR(150) NOT NULL,
    phone VARCHAR(20) NULL,
    email VARCHAR(120) NULL,
    address VARCHAR(255) NULL,
    is_active TINYINT(1) NOT NULL DEFAULT 1,
    PRIMARY KEY (supplier_id),
    UNIQUE KEY uq_suppliers_code (supplier_code),
    CONSTRAINT chk_suppliers_required_fields CHECK (
        CHAR_LENGTH(TRIM(supplier_code)) > 0 AND CHAR_LENGTH(TRIM(supplier_name)) > 0
    ),
    CONSTRAINT chk_suppliers_is_active CHECK (is_active IN (0, 1))
) ENGINE=InnoDB;

CREATE TABLE products (
    product_id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    category_id BIGINT UNSIGNED NOT NULL,
    product_code VARCHAR(30) NOT NULL,
    product_name VARCHAR(180) NOT NULL,
    dosage_form VARCHAR(80) NULL,
    unit_price DECIMAL(12, 2) NOT NULL DEFAULT 0.00,
    unit_name VARCHAR(30) NOT NULL,
    requires_prescription TINYINT(1) NOT NULL DEFAULT 0,
    minimum_age_years TINYINT UNSIGNED NOT NULL DEFAULT 0,
    selling_price DECIMAL(12, 2) NULL,
    is_active TINYINT(1) NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (product_id),
    UNIQUE KEY uq_products_code (product_code),
    KEY ix_products_category (category_id),
    CONSTRAINT fk_products_category
        FOREIGN KEY (category_id) REFERENCES product_categories (category_id),
    CONSTRAINT chk_products_prescription CHECK (requires_prescription IN (0, 1)),
    CONSTRAINT chk_products_minimum_age CHECK (minimum_age_years <= 120),
    CONSTRAINT chk_products_required_fields CHECK (
        CHAR_LENGTH(TRIM(product_code)) > 0
        AND CHAR_LENGTH(TRIM(product_name)) > 0
        AND CHAR_LENGTH(TRIM(unit_name)) > 0
    ),
    CONSTRAINT chk_products_unit_price CHECK (unit_price >= 0),
    CONSTRAINT chk_products_selling_price CHECK (selling_price IS NULL OR selling_price >= 0),
    CONSTRAINT chk_products_is_active CHECK (is_active IN (0, 1))
) ENGINE=InnoDB;

CREATE TABLE product_ingredients (
    product_id BIGINT UNSIGNED NOT NULL,
    ingredient_name VARCHAR(120) NOT NULL,
    PRIMARY KEY (product_id, ingredient_name),
    CONSTRAINT fk_product_ingredients_product
        FOREIGN KEY (product_id) REFERENCES products (product_id) ON DELETE CASCADE,
    CONSTRAINT chk_product_ingredients_name CHECK (CHAR_LENGTH(TRIM(ingredient_name)) > 0)
) ENGINE=InnoDB;

CREATE TABLE supplier_products (
    supplier_id BIGINT UNSIGNED NOT NULL,
    product_id BIGINT UNSIGNED NOT NULL,
    supplier_sku VARCHAR(50) NULL,
    purchase_price DECIMAL(12, 2) NOT NULL,
    lead_time_days SMALLINT UNSIGNED NOT NULL DEFAULT 0,
    PRIMARY KEY (supplier_id, product_id),
    KEY ix_supplier_products_product (product_id),
    CONSTRAINT fk_supplier_products_supplier
        FOREIGN KEY (supplier_id) REFERENCES suppliers (supplier_id),
    CONSTRAINT fk_supplier_products_product
        FOREIGN KEY (product_id) REFERENCES products (product_id),
    CONSTRAINT chk_supplier_products_price CHECK (purchase_price >= 0)
) ENGINE=InnoDB;

CREATE TABLE warehouse_locations (
    location_id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    location_code VARCHAR(30) NOT NULL,
    location_name VARCHAR(100) NOT NULL,
    description VARCHAR(255) NULL,
    is_active TINYINT(1) NOT NULL DEFAULT 1,
    PRIMARY KEY (location_id),
    UNIQUE KEY uq_locations_code (location_code),
    CONSTRAINT chk_locations_is_active CHECK (is_active IN (0, 1))
) ENGINE=InnoDB;

CREATE TABLE inventory_batches (
    batch_id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    product_id BIGINT UNSIGNED NOT NULL,
    location_id BIGINT UNSIGNED NOT NULL,
    batch_code VARCHAR(50) NOT NULL,
    expiry_date DATE NULL,
    quantity_on_hand DECIMAL(12, 3) NOT NULL DEFAULT 0,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (batch_id),
    UNIQUE KEY uq_inventory_batch (product_id, location_id, batch_code),
    CONSTRAINT fk_batches_product
        FOREIGN KEY (product_id) REFERENCES products (product_id),
    CONSTRAINT fk_batches_location
        FOREIGN KEY (location_id) REFERENCES warehouse_locations (location_id),
    CONSTRAINT chk_batches_quantity CHECK (quantity_on_hand >= 0)
) ENGINE=InnoDB;

CREATE TABLE goods_receipts (
    receipt_id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    receipt_code VARCHAR(30) NOT NULL,
    supplier_id BIGINT UNSIGNED NOT NULL,
    received_by BIGINT UNSIGNED NOT NULL,
    received_at DATETIME NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'RECEIVED',
    is_confirmed TINYINT(1) NOT NULL DEFAULT 1,
    note VARCHAR(255) NULL,
    PRIMARY KEY (receipt_id),
    UNIQUE KEY uq_receipts_code (receipt_code),
    CONSTRAINT fk_receipts_supplier
        FOREIGN KEY (supplier_id) REFERENCES suppliers (supplier_id),
    CONSTRAINT fk_receipts_user
        FOREIGN KEY (received_by) REFERENCES employees (employee_id),
    CONSTRAINT chk_receipts_status CHECK (status IN ('RECEIVED', 'CANCELLED'))
) ENGINE=InnoDB;

CREATE TABLE goods_receipt_draft_items (
    draft_item_id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    receipt_id BIGINT UNSIGNED NOT NULL,
    product_id BIGINT UNSIGNED NOT NULL,
    location_id BIGINT UNSIGNED NOT NULL,
    batch_code VARCHAR(50) NOT NULL,
    expiry_date DATE NULL,
    quantity DECIMAL(12, 3) NOT NULL,
    unit_cost DECIMAL(12, 2) NOT NULL,
    PRIMARY KEY (draft_item_id),
    UNIQUE KEY uq_receipt_draft_batch (receipt_id, product_id, location_id, batch_code),
    CONSTRAINT fk_receipt_draft_receipt
        FOREIGN KEY (receipt_id) REFERENCES goods_receipts (receipt_id) ON DELETE CASCADE,
    CONSTRAINT fk_receipt_draft_product
        FOREIGN KEY (product_id) REFERENCES products (product_id),
    CONSTRAINT fk_receipt_draft_location
        FOREIGN KEY (location_id) REFERENCES warehouse_locations (location_id),
    CONSTRAINT chk_receipt_draft_quantity CHECK (quantity > 0),
    CONSTRAINT chk_receipt_draft_cost CHECK (unit_cost >= 0)
) ENGINE=InnoDB;

CREATE TABLE goods_receipt_items (
    receipt_item_id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    receipt_id BIGINT UNSIGNED NOT NULL,
    batch_id BIGINT UNSIGNED NOT NULL,
    quantity DECIMAL(12, 3) NOT NULL,
    unit_cost DECIMAL(12, 2) NOT NULL,
    PRIMARY KEY (receipt_item_id),
    UNIQUE KEY uq_receipt_batch (receipt_id, batch_id),
    CONSTRAINT fk_receipt_items_receipt
        FOREIGN KEY (receipt_id) REFERENCES goods_receipts (receipt_id),
    CONSTRAINT fk_receipt_items_batch
        FOREIGN KEY (batch_id) REFERENCES inventory_batches (batch_id),
    CONSTRAINT chk_receipt_items_quantity CHECK (quantity > 0),
    CONSTRAINT chk_receipt_items_cost CHECK (unit_cost >= 0)
) ENGINE=InnoDB;

CREATE TABLE stocktakes (
    stocktake_id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    location_id BIGINT UNSIGNED NOT NULL,
    stocktake_date DATE NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'DRAFT',
    created_by BIGINT UNSIGNED NOT NULL,
    note VARCHAR(255) NULL,
    PRIMARY KEY (stocktake_id),
    CONSTRAINT fk_stocktakes_location
        FOREIGN KEY (location_id) REFERENCES warehouse_locations (location_id),
    CONSTRAINT fk_stocktakes_user
        FOREIGN KEY (created_by) REFERENCES employees (employee_id),
    CONSTRAINT chk_stocktakes_status
        CHECK (status IN ('DRAFT', 'COMPLETED', 'CANCELLED'))
) ENGINE=InnoDB;

CREATE TABLE stocktake_items (
    stocktake_item_id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    stocktake_id BIGINT UNSIGNED NOT NULL,
    batch_id BIGINT UNSIGNED NOT NULL,
    expected_quantity DECIMAL(12, 3) NOT NULL,
    counted_quantity DECIMAL(12, 3) NOT NULL,
    difference_quantity DECIMAL(12, 3) NOT NULL,
    PRIMARY KEY (stocktake_item_id),
    UNIQUE KEY uq_stocktake_batch (stocktake_id, batch_id),
    CONSTRAINT fk_stocktake_items_stocktake
        FOREIGN KEY (stocktake_id) REFERENCES stocktakes (stocktake_id),
    CONSTRAINT fk_stocktake_items_batch
        FOREIGN KEY (batch_id) REFERENCES inventory_batches (batch_id),
    CONSTRAINT chk_stocktake_quantities
        CHECK (expected_quantity >= 0 AND counted_quantity >= 0),
    CONSTRAINT chk_stocktake_difference
        CHECK (difference_quantity = counted_quantity - expected_quantity)
) ENGINE=InnoDB;

CREATE TABLE customers (
    customer_id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    customer_code VARCHAR(20) NOT NULL,
    full_name VARCHAR(120) NOT NULL,
    phone VARCHAR(20) NULL,
    email VARCHAR(120) NULL,
    date_of_birth DATE NULL,
    date_of_birth_year SMALLINT UNSIGNED NULL,
    date_of_birth_month TINYINT UNSIGNED NULL,
    loyalty_points INT UNSIGNED NOT NULL DEFAULT 0,
    is_active TINYINT(1) NOT NULL DEFAULT 1,
    is_blocked TINYINT(1) NOT NULL DEFAULT 0,
    block_reason VARCHAR(255) NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (customer_id),
    UNIQUE KEY uq_customers_code (customer_code),
    UNIQUE KEY uq_customers_phone (phone),
    CONSTRAINT chk_customers_is_active CHECK (is_active IN (0, 1)),
    CONSTRAINT chk_customers_is_blocked CHECK (is_blocked IN (0, 1)),
    CONSTRAINT chk_customers_birth_date_precision CHECK (
        (date_of_birth_year IS NULL AND date_of_birth_month IS NULL)
        OR (date_of_birth IS NULL AND date_of_birth_year IS NOT NULL
            AND date_of_birth_year BETWEEN 1000 AND 9999
            AND (date_of_birth_month IS NULL OR date_of_birth_month BETWEEN 1 AND 12))
    ),
    CONSTRAINT chk_customers_block_reason CHECK (
        (is_blocked = 0) OR (block_reason IS NOT NULL AND CHAR_LENGTH(TRIM(block_reason)) > 0)
    )
) ENGINE=InnoDB;

CREATE TABLE customer_allergies (
    customer_allergy_id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    customer_id BIGINT UNSIGNED NOT NULL,
    allergen_name VARCHAR(120) NOT NULL,
    note VARCHAR(255) NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (customer_allergy_id),
    UNIQUE KEY uq_customer_allergen (customer_id, allergen_name),
    CONSTRAINT fk_allergies_customer
        FOREIGN KEY (customer_id) REFERENCES customers (customer_id)
) ENGINE=InnoDB;

CREATE TABLE loyalty_programs (
    loyalty_program_id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    program_name VARCHAR(100) NOT NULL,
    points_per_1000_currency DECIMAL(10, 4) NOT NULL,
    currency_per_point DECIMAL(12, 2) NOT NULL,
    is_active TINYINT(1) NOT NULL DEFAULT 1,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (loyalty_program_id),
    CONSTRAINT chk_loyalty_rates
        CHECK (points_per_1000_currency >= 0 AND currency_per_point >= 0),
    CONSTRAINT chk_loyalty_is_active CHECK (is_active IN (0, 1))
) ENGINE=InnoDB;

CREATE TABLE promotions (
    promotion_id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    promotion_code VARCHAR(30) NOT NULL,
    promotion_name VARCHAR(120) NOT NULL,
    discount_percent DECIMAL(5, 2) NOT NULL DEFAULT 0,
    points_multiplier DECIMAL(8, 2) NOT NULL DEFAULT 1,
    starts_at DATETIME NOT NULL,
    points_redemption_starts_at DATETIME NOT NULL,
    points_earning_ends_at DATETIME NOT NULL,
    ends_at DATETIME NOT NULL,
    redemption_vnd_per_point DECIMAL(20, 8) NOT NULL,
    is_active TINYINT(1) NOT NULL DEFAULT 1,
    PRIMARY KEY (promotion_id),
    UNIQUE KEY uq_promotions_code (promotion_code),
    CONSTRAINT chk_promotions_discount CHECK (discount_percent BETWEEN 0 AND 100),
    CONSTRAINT chk_promotions_multiplier CHECK (points_multiplier >= 0),
    CONSTRAINT chk_promotions_point_dates CHECK (
        starts_at <= points_redemption_starts_at
        AND points_redemption_starts_at <= points_earning_ends_at
        AND points_earning_ends_at <= ends_at
    ),
    CONSTRAINT chk_promotions_redemption_rate CHECK (redemption_vnd_per_point > 0),
    CONSTRAINT chk_promotions_is_active CHECK (is_active IN (0, 1))
) ENGINE=InnoDB;

CREATE TABLE promotion_point_tiers (
    promotion_point_tier_id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    promotion_id BIGINT UNSIGNED NOT NULL,
    minimum_invoice_total_vnd DECIMAL(20, 2) NOT NULL,
    points_rate_percent DECIMAL(20, 8) NOT NULL,
    PRIMARY KEY (promotion_point_tier_id),
    UNIQUE KEY uq_promotion_point_tier_threshold (promotion_id, minimum_invoice_total_vnd),
    CONSTRAINT chk_promotion_point_tier_threshold CHECK (minimum_invoice_total_vnd >= 0),
    CONSTRAINT chk_promotion_point_tier_rate CHECK (points_rate_percent > 0),
    CONSTRAINT fk_promotion_point_tiers_promotion
        FOREIGN KEY (promotion_id) REFERENCES promotions (promotion_id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE sales (
    sale_id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    sale_code VARCHAR(30) NOT NULL,
    customer_id BIGINT UNSIGNED NULL,
    employee_id BIGINT UNSIGNED NOT NULL,
    promotion_id BIGINT UNSIGNED NULL,
    sold_at DATETIME NOT NULL,
    subtotal DECIMAL(12, 2) NOT NULL,
    promotion_discount_amount DECIMAL(12, 2) NOT NULL DEFAULT 0,
    points_discount_amount DECIMAL(12, 2) NOT NULL DEFAULT 0,
    discount_amount DECIMAL(12, 2) NOT NULL DEFAULT 0,
    total_amount DECIMAL(12, 2) NOT NULL,
    points_earned INT UNSIGNED NOT NULL DEFAULT 0,
    points_redeemed INT UNSIGNED NOT NULL DEFAULT 0,
    status VARCHAR(20) NOT NULL DEFAULT 'COMPLETED',
    redeem_points BOOLEAN NOT NULL DEFAULT FALSE,
    requested_points INT UNSIGNED NULL,
    revision BIGINT UNSIGNED NOT NULL DEFAULT 0,
    prescription_code VARCHAR(80) NULL,
    prescription_date DATE NULL,
    prescribing_doctor VARCHAR(120) NULL,
    clinic VARCHAR(180) NULL,
    diagnosis VARCHAR(255) NULL,
    note VARCHAR(500) NULL,
    PRIMARY KEY (sale_id),
    UNIQUE KEY uq_sales_code (sale_code),
    KEY ix_sales_sold_at (sold_at),
    CONSTRAINT fk_sales_customer
        FOREIGN KEY (customer_id) REFERENCES customers (customer_id),
    CONSTRAINT fk_sales_employee
        FOREIGN KEY (employee_id) REFERENCES employees (employee_id),
    CONSTRAINT fk_sales_promotion
        FOREIGN KEY (promotion_id) REFERENCES promotions (promotion_id),
    CONSTRAINT chk_sales_amounts
        CHECK (subtotal >= 0 AND discount_amount >= 0 AND total_amount >= 0),
    CONSTRAINT chk_sales_total CHECK (total_amount = subtotal - discount_amount),
    CONSTRAINT chk_sales_status CHECK (status IN ('PENDING', 'COMPLETED', 'VOIDED')),
    CONSTRAINT chk_sales_redeem_points CHECK (redeem_points IN (0, 1)),
    CONSTRAINT chk_sales_requested_points CHECK (
        requested_points IS NULL OR requested_points <= 4294967295
    )
) ENGINE=InnoDB;

CREATE TABLE sale_items (
    sale_item_id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    sale_id BIGINT UNSIGNED NOT NULL,
    product_id BIGINT UNSIGNED NOT NULL,
    quantity DECIMAL(12, 3) NOT NULL,
    unit_price DECIMAL(12, 2) NOT NULL,
    line_discount DECIMAL(12, 2) NOT NULL DEFAULT 0,
    line_total DECIMAL(12, 2) NOT NULL,
    dosage_instructions VARCHAR(255) NULL,
    treatment_days SMALLINT UNSIGNED NOT NULL DEFAULT 1,
    line_kind ENUM('PRESCRIBED', 'ADD_ON') NULL,
    dose_amount DECIMAL(9, 3) NULL,
    dose_unit ENUM('TABLET', 'CAPSULE', 'PACKET', 'ML', 'DROP', 'DOSE') NULL,
    dose_timing ENUM('BEFORE_MEAL', 'WITH_MEAL', 'AFTER_MEAL', 'BEFORE_BED') NULL,
    dose_sessions TINYINT UNSIGNED NOT NULL DEFAULT 0,
    PRIMARY KEY (sale_item_id),
    KEY ix_sale_items_sale (sale_id),
    KEY ix_sale_items_product (product_id),
    CONSTRAINT fk_sale_items_sale
        FOREIGN KEY (sale_id) REFERENCES sales (sale_id),
    CONSTRAINT fk_sale_items_product
        FOREIGN KEY (product_id) REFERENCES products (product_id),
    CONSTRAINT chk_sale_items_values
        CHECK (quantity > 0 AND unit_price >= 0 AND line_discount >= 0 AND line_total >= 0),
    CONSTRAINT chk_sale_items_total
        CHECK (line_total = ROUND(quantity * unit_price - line_discount, 2)),
    CONSTRAINT chk_sale_items_treatment_days CHECK (treatment_days BETWEEN 1 AND 3650),
    CONSTRAINT chk_sale_items_dose_amount CHECK (
        (dose_amount IS NULL AND dose_unit IS NULL)
        OR (dose_amount IS NOT NULL AND dose_amount > 0 AND dose_unit IS NOT NULL)),
    CONSTRAINT chk_sale_items_dose_sessions CHECK (dose_sessions BETWEEN 0 AND 15)
) ENGINE=InnoDB;

CREATE TABLE inventory_movements (
    movement_id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    batch_id BIGINT UNSIGNED NOT NULL,
    movement_type VARCHAR(20) NOT NULL,
    quantity_delta DECIMAL(12, 3) NOT NULL,
    source_type VARCHAR(20) NULL,
    source_id BIGINT UNSIGNED NULL,
    moved_at DATETIME NOT NULL,
    created_by BIGINT UNSIGNED NOT NULL,
    note VARCHAR(255) NULL,
    PRIMARY KEY (movement_id),
    KEY ix_movements_batch_date (batch_id, moved_at),
    KEY ix_movements_source (source_type, source_id),
    CONSTRAINT fk_movements_batch
        FOREIGN KEY (batch_id) REFERENCES inventory_batches (batch_id),
    CONSTRAINT fk_movements_user
        FOREIGN KEY (created_by) REFERENCES employees (employee_id),
    CONSTRAINT chk_movements_type
        CHECK (movement_type IN ('RECEIPT', 'SALE', 'ADJUSTMENT', 'DAMAGED', 'EXPIRED')),
    CONSTRAINT chk_movements_quantity CHECK (quantity_delta <> 0),
    CONSTRAINT chk_movements_direction CHECK (
        (movement_type = 'RECEIPT' AND quantity_delta > 0)
        OR (movement_type IN ('SALE', 'DAMAGED', 'EXPIRED') AND quantity_delta < 0)
        OR movement_type = 'ADJUSTMENT'
    )
) ENGINE=InnoDB;
