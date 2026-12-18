-- Unified database setup, sample data, and legacy migration for Ninh Kieu Pharma.
-- Import the whole file into a fresh MySQL database to create the schema and sample data.
-- The application reads SCHEMA and SAMPLE_DATA separately; the legacy migration is never run by setup.

-- BEGIN SECTION: SCHEMA
-- Schema CSDL quan ly cua hang: nhan su, san pham, kho va ban hang.
-- Yeu cau: MySQL 8.0.16+ (de ap dung day du cac CHECK constraint).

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
-- END SECTION: SCHEMA

-- BEGIN SECTION: SAMPLE_DATA
-- Dữ liệu mẫu cho Ninh Kiều Pharma, dùng để kiểm thử bốn nhóm chức năng.
-- Phần này được nạp riêng khi chọn tùy chọn dữ liệu mẫu trong ứng dụng.
-- Các tên, thông tin liên hệ, mã hàng và giao dịch trong file đều là dữ liệu giả lập.

SET NAMES utf8mb4;
START TRANSACTION;

-- Nhan su, lich lam va danh muc san pham.
-- Ung dung chi ho tro hai vai tro ADMIN va STAFF.
INSERT INTO roles (role_id, role_code, role_name, description) VALUES
    (1, 'ADMIN', 'Quan tri vien', 'Quan ly tai khoan va toan bo nghiep vu'),
    (2, 'STAFF', 'Nhan vien', 'Thuc hien nghiep vu duoc phan cong');

-- password_hash la gia tri mau, khong phai hash dang nhap hop le.
-- Hay thay bang bcrypt/Argon2 hash duoc tao boi ung dung truoc khi su dung that.
INSERT INTO employees (employee_id, role_id, username, password_hash, is_active, account_created_at) VALUES
    (2, 1, 'admin_demo', 'REPLACE_WITH_REAL_PASSWORD_HASH', 1, CURRENT_TIMESTAMP);

INSERT INTO employees
    (employee_id, employee_code, full_name, phone, email, hire_date, employment_status,
     role_id, username, password_hash, is_active, account_created_at)
VALUES
    (1, 'NV0001', 'Nguyen Thi An', '0900000001', 'an.demo@example.com', '2025-01-15', 'ACTIVE',
     2, 'staff_demo', 'REPLACE_WITH_REAL_PASSWORD_HASH', 1, CURRENT_TIMESTAMP),
    (1001, 'NV1001', 'Trần Minh Khang', '0900000101', 'khang.demo@example.com', '2024-08-05', 'ACTIVE',
     2, 'staff_khang_demo', 'REPLACE_WITH_REAL_PASSWORD_HASH', 1, CURRENT_TIMESTAMP),
    (1002, 'NV1002', 'Lê Thảo Vy', '0900000102', 'vy.demo@example.com', '2025-02-10', 'ACTIVE',
     2, 'staff_vy_demo', 'REPLACE_WITH_REAL_PASSWORD_HASH', 1, CURRENT_TIMESTAMP),
    (1003, 'NV1003', 'Phạm Hoài Nam', '0900000103', 'nam.demo@example.com', '2025-05-12', 'ACTIVE',
     2, 'staff_nam_demo', 'REPLACE_WITH_REAL_PASSWORD_HASH', 1, CURRENT_TIMESTAMP),
    (1004, 'NV1004', 'Võ Ngọc Hạnh', '0900000104', 'hanh.demo@example.com', '2025-08-18', 'ON_LEAVE',
     2, 'staff_hanh_demo', 'REPLACE_WITH_REAL_PASSWORD_HASH', 0, CURRENT_TIMESTAMP);

INSERT INTO employees
    (employee_id, employee_code, full_name, phone, email, hire_date, employment_status,
     role_id, username, password_hash, is_active, account_created_at)
VALUES
    (1101, 'NV1101', 'Đặng Hải Yến', '0900001101', 'haiyen.sample@example.com', '2025-03-03', 'ACTIVE',
     2, 'staff_yen_demo', 'REPLACE_WITH_REAL_PASSWORD_HASH', 1, CURRENT_TIMESTAMP),
    (1102, 'NV1102', 'Phạm Quốc Dũng', '0900001102', 'quocdung.sample@example.com', '2026-11-23', 'ACTIVE',
     NULL, NULL, NULL, 0, NULL),
    (1103, 'NV1103', 'Bùi Thanh Sơn', '0900001103', 'thanhson.sample@example.com', '2024-06-10', 'INACTIVE',
     2, 'staff_son_demo', 'REPLACE_WITH_REAL_PASSWORD_HASH', 0, CURRENT_TIMESTAMP),
    (1104, 'NV1104', 'Ngô Thuỳ Linh', NULL, NULL, '2025-12-08', 'ON_LEAVE',
     NULL, NULL, NULL, 0, NULL);

INSERT INTO shifts (shift_id, shift_name, start_time, end_time, break_minutes, is_active) VALUES
    (1, 'Ca sang', '08:00:00', '12:00:00', 0, 1),
    (2, 'Ca chieu', '13:00:00', '17:00:00', 0, 1),
    (1001, 'Ca tối', '17:00:00', '21:00:00', 15, 1);

-- Ca cũ dùng để kiểm tra báo cáo lịch sử. Ba khung giờ đang hoạt động giữ nguyên.
INSERT INTO shifts (shift_id, shift_name, start_time, end_time, break_minutes, is_active) VALUES
    (1101, 'Ca sáng trước điều chỉnh', '07:00:00', '11:30:00', 15, 0),
    (1102, 'Ca phụ buổi chiều cũ', '15:30:00', '19:00:00', 0, 0);

INSERT INTO employee_availabilities
    (availability_id, employee_id, available_date, start_time, end_time, note)
VALUES
    (1, 1, '2026-11-02', '08:00:00', '16:00:00', 'Dang ky ca cho tuan tiep theo');

INSERT INTO work_schedules (schedule_id, week_start_date, status, created_by) VALUES
    (1, '2026-11-02', 'PUBLISHED', 2),
    (1001, '2026-11-09', 'PUBLISHED', 2),
    (1002, '2026-11-16', 'PUBLISHED', 2),
    (1003, '2026-11-23', 'PUBLISHED', 2),
    (1004, '2026-11-30', 'DRAFT', 2);

INSERT INTO work_schedules (schedule_id, week_start_date, status, created_by) VALUES
    (1101, '2026-09-28', 'PUBLISHED', 2),
    (1102, '2026-10-12', 'CANCELLED', 2),
    (1103, '2026-10-26', 'PUBLISHED', 2);

INSERT INTO schedule_assignments
    (assignment_id, schedule_id, employee_id, shift_id, work_date, status, note,
     has_attendance, check_in_at, check_out_at, attendance_note)
VALUES
    (1, 1, 1, 1, '2026-11-02', 'COMPLETED', NULL, TRUE, '2026-11-02 08:02:00', '2026-11-02 12:05:00', 'Nhan vien den muon 2 phut'),
    (1001, 1001, 1,    1,    '2026-11-09', 'COMPLETED', NULL, TRUE, '2026-11-09 07:57:00', '2026-11-09 12:02:00', NULL),
    (1002, 1001, 1001, 2,    '2026-11-09', 'COMPLETED', NULL, TRUE, '2026-11-09 12:59:00', '2026-11-09 17:04:00', NULL),
    (1003, 1001, 1003, 1001, '2026-11-10', 'COMPLETED', 'Bàn giao quầy cuối ngày', TRUE, '2026-11-10 17:06:00', '2026-11-10 21:04:00', 'Đến muộn 6 phút'),
    (1004, 1001, 1002, 1,    '2026-11-12', 'COMPLETED', NULL, TRUE, '2026-11-12 07:59:00', '2026-11-12 12:01:00', NULL),
    (1005, 1001, 1001, 2,    '2026-11-14', 'COMPLETED', 'Tăng cường cuối tuần', TRUE, '2026-11-14 12:55:00', '2026-11-14 17:06:00', NULL),
    (1006, 1001, 1003, 1001, '2026-11-14', 'COMPLETED', NULL, TRUE, '2026-11-14 16:59:00', '2026-11-14 21:03:00', NULL),
    (1007, 1002, 1002, 1,    '2026-11-16', 'COMPLETED', NULL, TRUE, '2026-11-16 07:54:00', '2026-11-16 12:04:00', NULL),
    (1008, 1002, 1,    2,    '2026-11-16', 'COMPLETED', NULL, TRUE, '2026-11-16 13:09:00', '2026-11-16 17:09:00', 'Đến muộn 9 phút'),
    (1009, 1002, 1004, 1001, '2026-11-17', 'COMPLETED', NULL, TRUE, '2026-11-17 16:55:00', '2026-11-17 21:00:00', NULL),
    (1010, 1002, 1003, 1,    '2026-11-18', 'COMPLETED', NULL, TRUE, '2026-11-18 07:58:00', '2026-11-18 11:46:00', 'Về sớm đã xin phép'),
    (1011, 1002, 1004, 2,    '2026-11-19', 'CANCELLED', 'Đổi ca trước ngày nghỉ phép', FALSE, NULL, NULL, NULL),
    (1012, 1002, 1001, 2,    '2026-11-19', 'COMPLETED', 'Nhận ca thay', TRUE, '2026-11-19 12:57:00', '2026-11-19 17:08:00', 'Bàn giao sau ca'),
    (1013, 1002, 1002, 1,    '2026-11-21', 'PLANNED',   'Vắng mặt có báo trước', TRUE, NULL, NULL, 'Có báo nghỉ do việc gia đình'),
    (1014, 1002, 1,    1,    '2026-11-21', 'COMPLETED', 'Bổ sung nhân sự ca sáng', TRUE, '2026-11-21 07:55:00', '2026-11-21 12:05:00', NULL),
    (1015, 1002, 1003, 1001, '2026-11-21', 'COMPLETED', NULL, TRUE, '2026-11-21 16:57:00', '2026-11-21 21:06:00', NULL),
    (1016, 1003, 1001, 1,    '2026-11-23', 'COMPLETED', NULL, TRUE, '2026-11-23 07:59:00', '2026-11-23 12:03:00', NULL),
    (1017, 1003, 1002, 2,    '2026-11-23', 'COMPLETED', NULL, TRUE, '2026-11-23 13:03:00', '2026-11-23 17:05:00', 'Đến muộn 3 phút'),
    (1018, 1003, 1003, 1001, '2026-11-23', 'COMPLETED', NULL, TRUE, '2026-11-23 16:57:00', '2026-11-23 21:03:00', NULL),
    (1019, 1003, 1,    1,    '2026-11-24', 'COMPLETED', NULL, TRUE, '2026-11-24 07:58:00', '2026-11-24 12:00:00', NULL),
    (1020, 1003, 1001, 1001, '2026-11-24', 'PLANNED',   NULL, FALSE, NULL, NULL, NULL),
    (1021, 1003, 1002, 1,    '2026-11-25', 'PLANNED',   NULL, FALSE, NULL, NULL, NULL),
    (1022, 1003, 1003, 2,    '2026-11-26', 'PLANNED',   NULL, FALSE, NULL, NULL, NULL),
    (1023, 1003, 1,    1,    '2026-11-28', 'PLANNED',   'Ca cuối tuần', FALSE, NULL, NULL, NULL);

INSERT INTO employee_availabilities
    (availability_id, employee_id, available_date, start_time, end_time, note)
SELECT a.assignment_id, a.employee_id, a.work_date, s.start_time, s.end_time, 'Đăng ký tại đầu tuần'
FROM schedule_assignments a
JOIN shifts s ON s.shift_id = a.shift_id
WHERE a.assignment_id BETWEEN 1001 AND 1023 AND a.status <> 'CANCELLED';

INSERT INTO employee_availabilities
    (availability_id, employee_id, available_date, start_time, end_time, note)
VALUES
    (1024, 1001, '2026-11-30', '08:00:00', '12:00:00', 'Chờ xếp tuần mới'),
    (1025, 1002, '2026-11-30', '13:00:00', '17:00:00', 'Chờ xếp tuần mới'),
    (1026, 1003, '2026-12-01', '17:00:00', '21:00:00', 'Chờ xếp tuần mới');

INSERT INTO schedule_assignments
    (assignment_id, schedule_id, employee_id, shift_id, work_date, status, note,
     has_attendance, check_in_at, check_out_at, attendance_note)
VALUES
    (1101, 1101, 1101, 1101, '2026-09-28', 'COMPLETED', 'Hỗ trợ quầy sáng',
     TRUE, '2026-09-28 06:58:00', '2026-09-28 11:32:00', NULL),
    (1102, 1101, 1103, 1102, '2026-09-29', 'COMPLETED', NULL,
     TRUE, '2026-09-29 15:39:00', '2026-09-29 19:00:00', 'Đến muộn 9 phút'),
    (1103, 1102, 1101, 1, '2026-10-12', 'CANCELLED', 'Cửa hàng tạm đóng',
     FALSE, NULL, NULL, NULL),
    (1104, 1102, 1001, 1001, '2026-10-13', 'CANCELLED', 'Hủy tuần do kiểm kê',
     FALSE, NULL, NULL, NULL),
    (1105, 1103, 1101, 2, '2026-10-26', 'COMPLETED', NULL,
     TRUE, '2026-10-26 12:57:00', '2026-10-26 16:45:00', 'Về sớm đã xin phép'),
    (1106, 1103, 1001, 1001, '2026-10-28', 'PLANNED', 'Chưa có giờ ra',
     TRUE, '2026-10-28 17:00:00', NULL, NULL),
    (1107, 1103, 1002, 1, '2026-10-30', 'PLANNED', 'Có báo vắng',
     TRUE, NULL, NULL, 'Nghỉ theo lịch đã đăng ký'),
    (1108, 1103, 1003, 1001, '2026-11-01', 'COMPLETED', NULL,
     TRUE, '2026-11-01 16:59:00', '2026-11-01 21:04:00', NULL);

INSERT INTO employee_availabilities
    (availability_id, employee_id, available_date, start_time, end_time, note)
VALUES
    (1101, 1101, '2026-11-30', '07:30:00', '12:30:00', 'Có thể làm trọn ca sáng'),
    (1102, 1101, '2026-12-02', '13:00:00', '17:00:00', NULL),
    (1103, 1101, '2026-12-02', '17:00:00', '21:00:00', 'Có thể làm thêm ca tối'),
    (1104, 1001, '2026-12-03', '09:00:00', '11:00:00', 'Chỉ hỗ trợ một phần ca'),
    (1105, 1002, '2026-12-04', '13:00:00', '17:00:00', NULL),
    (1106, 1003, '2026-12-05', '17:00:00', '21:30:00', 'Ưu tiên cuối tuần'),
    (1107, 1101, '2026-12-06', '08:00:00', '12:00:00', NULL);

INSERT INTO product_categories (category_id, category_name, description, is_active) VALUES
    (1, 'Thuoc khong ke don', 'Nhom san pham khong yeu cau don thuoc', 1),
    (2, 'Thuc pham bao ve suc khoe', 'Vitamin va san pham bo sung', 1),
    (1001, 'Thuoc ke don', 'Khong ban neu khong co toa duoc chu y', 1),
    (1002, 'Thuoc ho tro dieu tri', 'Thuoc bo sung hoac ho tro dieu tri', 1),
    (1003, 'Duong da va cham soc ca nhan', 'Kem, nuoc rua va dich cham soc', 1),
    (1004, 'Dung cu y te', 'Thiet bi do va cham soc tai nha', 1),
    (1005, 'San pham me va be', 'San pham cham soc suc khoe cho me va be', 1);

INSERT INTO product_categories (category_id, category_name, description, is_active) VALUES
    (1101, 'Chăm sóc tại nhà', 'Sản phẩm theo dõi và chăm sóc cá nhân tại nhà', 1),
    (1102, 'Sản phẩm theo mùa', NULL, 0);

INSERT INTO suppliers (supplier_id, supplier_code, supplier_name, phone, email, address, is_active) VALUES
    (1, 'NCC001', 'Cong ty Duoc Minh Tam', '02830000001', 'sales@minhtam.example', 'TP Ho Chi Minh', 1),
    (2, 'NCC002', 'Nha phan phoi An Khang', '02830000002', 'contact@ankhang.example', 'TP Ho Chi Minh', 1),
    (1001, 'NCC1001', 'Cong ty CP Duoc An Phat', '02873110001', 'sales@anphat.example', 'Binh Duong', 1),
    (1002, 'NCC1002', 'Cong ty TNHH Y te Phuong Dong', '02923881100', 'order@phuongdong.example', 'Can Tho', 1),
    (1003, 'NCC1003', 'Nha phan phoi Suc Khoe Viet', '02439771122', 'info@suckhoeviet.example', 'Ha Noi', 1),
    (1004, 'NCC1004', 'Cong ty Duoc Hai Au', '02871002233', 'haiau.sales@example.com', 'Dong Nai', 1),
    (1005, 'NCC1005', 'Tong kho Duoc Kieu Ninh', '02923884444', 'kieuninh@example.com', 'Can Tho', 1);

INSERT INTO suppliers (supplier_id, supplier_code, supplier_name, phone, email, address, is_active) VALUES
    (1101, 'NCC1101', 'Nhà phân phối Gia An', '02923881101', 'lienhe@giaan.example', 'Cần Thơ', 1),
    (1102, 'NCC1102', 'Thiết bị An Nhiên', NULL, NULL, 'An Giang', 1),
    (1103, 'NCC1103', 'Kho phân phối Hòa Bình', '02923881103', NULL, NULL, 0);

INSERT INTO products
    (product_id, category_id, product_code, product_name, dosage_form, unit_name,
     requires_prescription, is_active)
VALUES
    (1, 1, 'SP0001', 'Paracetamol 500 mg', 'Vien nen', 'vi', 0, 1),
    (2, 2, 'SP0002', 'Vitamin C 500 mg', 'Vien nen', 'hop', 0, 1),
    (1001, 1001, 'SP1001', 'Amoxicillin 500 mg', 'Vien nang', 'hop', 1, 1),
    (1002, 1001, 'SP1002', 'Cetirizine 10 mg', 'Vien nen', 'hop', 0, 1),
    (1003, 2, 'SP1003', 'Omega-3 Fish Oil', 'Vien nang mem', 'hop', 0, 1),
    (1004, 1002, 'SP1004', 'Siro ho Prospan', 'Dung dich', 'chai', 0, 1),
    (1005, 1003, 'SP1005', 'Gel rua tay kho', 'Gel', 'chai', 0, 1),
    (1006, 1004, 'SP1006', 'May do huyet ap bap tay', 'Thiet bi y te', 'bo', 0, 1),
    (1007, 1005, 'SP1007', 'Khau trang tre em', 'Van may', 'hop', 0, 1),
    (1008, 1002, 'SP1008', 'Dung dich suc mieng Chlorhexidine', 'Dung dich', 'chai', 0, 1);

UPDATE products
SET unit_price = CASE product_id
        WHEN 1 THEN 1200.00
        WHEN 2 THEN 38000.00
        ELSE unit_price
    END,
    selling_price = CASE product_id
        WHEN 1 THEN 2500.00
        WHEN 2 THEN 55000.00
        WHEN 1001 THEN 85000.00
        WHEN 1002 THEN 32000.00
        WHEN 1003 THEN 145000.00
        WHEN 1004 THEN 78000.00
        WHEN 1005 THEN 45000.00
        WHEN 1006 THEN 520000.00
        WHEN 1007 THEN 68000.00
        WHEN 1008 THEN 42000.00
        ELSE 10000.00
    END
WHERE product_id BETWEEN 1 AND 1008;

INSERT INTO products
    (product_id, category_id, product_code, product_name, dosage_form, unit_price,
     unit_name, requires_prescription, minimum_age_years, selling_price, is_active, created_at)
VALUES
    (1101, 1, 'SP1101', 'Nước muối sinh lý mẫu', 'Dung dịch', 19000.00, 'chai', 0, 0, 28000.00, 1, '2026-08-10 09:00:00'),
    (1102, 1001, 'SP1102', 'Thuốc kê đơn mẫu A', 'Viên nén', 56000.00, 'hộp', 1, 18, 82000.00, 1, '2026-09-05 09:00:00'),
    (1103, 1101, 'SP1103', 'Gạc vô trùng mẫu', NULL, 7000.00, 'gói', 0, 0, 12000.00, 1, '2026-09-29 09:00:00'),
    (1104, 2, 'SP1104', 'Kẹo dẻo vitamin mẫu', 'Kẹo dẻo', 64000.00, 'hộp', 0, 6, 95000.00, 1, '2026-10-02 09:00:00'),
    (1105, 1003, 'SP1105', 'Kem dưỡng không mùi mẫu', 'Kem', 49000.00, 'tuýp', 0, 0, NULL, 1, '2026-10-14 09:00:00'),
    (1106, 1102, 'SP1106', 'Bộ sơ cứu mùa du lịch', NULL, 85000.00, 'bộ', 0, 0, 129000.00, 0, '2026-08-21 09:00:00');

INSERT INTO supplier_products (supplier_id, product_id, supplier_sku, purchase_price, lead_time_days) VALUES
    (1, 1, 'MT-PARA-500', 1000.00, 2),
    (2, 2, 'AK-VITC-500', 35000.00, 3),
    (1001, 1001, 'AP-AMOX-500', 62000.00, 4),
    (1001, 1002, 'AP-CETI-10', 24000.00, 3),
    (1002, 1003, 'PD-OMEGA-3', 98000.00, 5),
    (1003, 1004, 'SKV-PROSPAN', 57000.00, 4),
    (1003, 1005, 'SKV-GEL-01', 28000.00, 2),
    (1004, 1006, 'HA-BPM-01', 410000.00, 7),
    (1005, 1007, 'KN-MASK-KID', 39000.00, 2),
    (1005, 1008, 'KN-CHX-01', 30000.00, 3);

INSERT INTO supplier_products (supplier_id, product_id, supplier_sku, purchase_price, lead_time_days) VALUES
    (1, 1101, 'MT-SALINE', 17500.00, 2),
    (1101, 1, 'GA-PARA-500', 1060.00, 1),
    (1101, 1101, 'GA-SALINE', 18500.00, 0),
    (1101, 1102, 'GA-RX-A', 53000.00, 5),
    (1102, 1103, 'AN-GAC-55', 6500.00, 8),
    (1102, 1006, 'AN-BPM', 408000.00, 4),
    (2, 1104, 'AK-VITA-JELLY', 59000.00, 3),
    (1003, 1105, NULL, 46000.00, 6),
    (1103, 1106, 'HB-FIRST-AID', 82000.00, 14);

INSERT INTO product_ingredients (product_id, ingredient_name) VALUES
    (1, 'Paracetamol'),
    (2, 'Vitamin C'),
    (1001, 'Amoxicillin'),
    (1002, 'Cetirizine'),
    (1003, 'Omega-3'),
    (1003, 'EPA'),
    (1003, 'DHA'),
    (1004, 'Extractum Thymi'),
    (1004, 'Hedera Helix'),
    (1005, 'Ethanol'),
    (1008, 'Chlorhexidine');

INSERT INTO product_ingredients (product_id, ingredient_name) VALUES
    (1101, 'Natri chloride'),
    (1104, 'Vitamin D'),
    (1104, 'Pectin'),
    (1105, 'Glycerin');

-- Kho hàng: vị trí, lô hàng, phiếu nhập và phiên kiểm kê.
INSERT INTO warehouse_locations (location_id, location_code, location_name, description, is_active) VALUES
    (1, 'KE-A1', 'Ke A tang 1', 'Khu trung bay thuoc khong ke don', 1),
    (2, 'KE-B1', 'Ke B tang 1', 'Khu trung bay thuc pham bao ve suc khoe', 1),
    (1001, 'KE-C1', 'Ke thuoc ke don', 'Ke luu thuoc can toa bac si', 1),
    (1002, 'TU-LANH-01', 'Tu lanh sinh ly', 'Bao quan san pham can dieu kien lanh', 1),
    (1003, 'KE-D1', 'Ke dung cu y te', 'May do va dung cu cham soc tai nha', 1),
    (1004, 'KE-E1', 'Ke me va be', 'San pham cham soc cho tre em', 1),
    (6001, 'KE-NHAP-CHO', 'Kệ hàng mới chờ xếp', 'Vị trí trống để thử nhập và xóa vị trí kho', 1),
    (6002, 'KE-TAM-NGUNG', 'Kệ tạm ngưng', 'Mẫu vị trí bị vô hiệu hóa', 0);

INSERT INTO inventory_batches
    (batch_id, product_id, location_id, batch_code, expiry_date, quantity_on_hand)
VALUES
    (1, 1, 1, 'LOT-PARA-001', '2027-12-31', 97.000),
    (2, 2, 2, 'LOT-VITC-001', '2028-01-31', 50.000),
    (1001, 1001, 1001, 'LOT-AMOX-2601', '2027-06-30', 65.000),
    (1002, 1002, 1, 'LOT-CETI-2602', '2027-09-30', 80.000),
    (1003, 1003, 2, 'LOT-OMEGA-2603', '2027-11-30', 45.000),
    (1004, 1004, 2, 'LOT-PROSPAN-2604', '2027-04-30', 35.000),
    (1005, 1005, 1, 'LOT-GEL-2605', '2028-02-29', 120.000),
    (1006, 1006, 1003, 'LOT-BPM-2606', '2029-01-31', 18.000),
    (1007, 1007, 1004, 'LOT-MASK-KID-2607', '2028-06-30', 75.000),
    (1008, 1008, 1, 'LOT-CHX-2608', '2027-08-31', 40.000);

INSERT INTO goods_receipts
    (receipt_id, receipt_code, supplier_id, received_by, received_at, status, note)
VALUES
    (1, 'PN0001', 1, 1, '2026-10-27 09:00:00', 'RECEIVED', 'Phieu nhap mau');

INSERT INTO goods_receipt_items (receipt_item_id, receipt_id, batch_id, quantity, unit_cost) VALUES
    (1, 1, 1, 100.000, 1000.00);

INSERT INTO stocktakes (stocktake_id, location_id, stocktake_date, status, created_by, note) VALUES
    (1, 1, '2026-10-27', 'COMPLETED', 2, 'Kiem ke mau cuoi ngay');

INSERT INTO stocktake_items
    (stocktake_item_id, stocktake_id, batch_id, expected_quantity, counted_quantity, difference_quantity)
VALUES
    (1, 1, 1, 98.000, 97.000, -1.000);

-- Lô gần hạn, lô còn hạn dài và lô hết hạn đã xử lý.
INSERT INTO inventory_batches (batch_id, product_id, location_id, batch_code, expiry_date, quantity_on_hand)
VALUES
    (1009, 1002, 1, 'LOT-CETI-DEMO-GAN', DATE_ADD(CURRENT_DATE(), INTERVAL 7 DAY), 0),
    (1010, 1002, 1, 'LOT-CETI-DEMO-XA', DATE_ADD(CURRENT_DATE(), INTERVAL 300 DAY), 0),
    (1011, 1004, 2, 'LOT-HO-DEMO-HET', DATE_SUB(CURRENT_DATE(), INTERVAL 3 DAY), 0);

INSERT INTO goods_receipts (receipt_id, receipt_code, supplier_id, received_by, received_at, status, note)
VALUES
    (1001, 'PN1001', 2, 1001, '2025-12-01 08:20:00', 'RECEIVED', 'Nhập lô vitamin'),
    (1002, 'PN1002', 1001, 1002, '2025-12-01 09:10:00', 'RECEIVED', 'Nhập lô thuốc và hàng bán quầy'),
    (1003, 'PN1003', 1002, 1001, '2025-12-02 10:05:00', 'RECEIVED', 'Nhập lô thực phẩm bổ sung'),
    (1004, 'PN1004', 1003, 1003, '2025-12-03 14:15:00', 'RECEIVED', 'Nhập lô chăm sóc cá nhân'),
    (1005, 'PN1005', 1004, 1002, '2025-12-04 15:03:00', 'RECEIVED', 'Nhập hàng thiết bị y tế'),
    (1006, 'PN1006', 1005, 1001, '2025-12-05 09:35:00', 'RECEIVED', 'Nhập khẩu trang và dung dịch'),
    (1007, 'PN1007', 1001, 1003, DATE_SUB(NOW(), INTERVAL 6 DAY), 'RECEIVED', 'Hai lô cùng mặt hàng để thử FEFO'),
    (1008, 'PN1008', 1003, 1003, DATE_SUB(NOW(), INTERVAL 40 DAY), 'RECEIVED', 'Lô mẫu phục vụ báo cáo hết hạn');

INSERT INTO goods_receipt_items (receipt_id, batch_id, quantity, unit_cost)
VALUES
    (1001, 2, 50, 35000.00),
    (1002, 1001, 80, 62000.00), (1002, 1002, 100, 24000.00),
    (1003, 1003, 65, 98000.00),
    (1004, 1004, 55, 57000.00), (1004, 1005, 155, 28000.00),
    (1005, 1006, 24, 410000.00),
    (1006, 1007, 90, 39000.00), (1006, 1008, 55, 30000.00),
    (1007, 1009, 8, 23000.00), (1007, 1010, 40, 24000.00),
    (1008, 1011, 6, 56000.00);

-- Hai lô lịch sử có ngày nhập trước giao dịch bán, tách biệt các lô bán hiện tại.
INSERT INTO inventory_batches (batch_id, product_id, location_id, batch_code, expiry_date, quantity_on_hand)
VALUES
    (6001, 1002, 1, 'LOT-CETI-LICHSU', '2026-08-31', 0),
    (6002, 1005, 1, 'LOT-GEL-LICHSU', '2026-08-31', 0);

INSERT INTO goods_receipts
    (receipt_id, receipt_code, supplier_id, received_by, received_at, status, is_confirmed, note)
VALUES
    (6001, 'PN-MAU-LICHSU-01', 1001, 1001, '2024-08-06 08:00:00', 'RECEIVED', 1, 'Lô Cetirizine cho báo cáo lịch sử'),
    (6002, 'PN-MAU-LICHSU-02', 1003, 1001, '2024-08-06 08:30:00', 'RECEIVED', 1, 'Lô gel cho báo cáo lịch sử'),
    (6003, 'PN-MAU-NHAP-CHO-01', 1001, 1002, DATE_SUB(NOW(), INTERVAL 2 DAY), 'RECEIVED', 0, 'Nhập thêm lô có sẵn và một lô mới'),
    (6004, 'PN-MAU-NHAP-CHO-02', 1004, 1003, DATE_SUB(NOW(), INTERVAL 1 DAY), 'RECEIVED', 0, 'Thiết bị không theo dõi hạn dùng'),
    (6005, 'PN-MAU-NHAP-CHO-03', 1003, 1, NOW(), 'RECEIVED', 0, 'Phiếu nháp để thử sửa và hủy'),
    (6006, 'PN-MAU-DA-HUY', 1004, 1, DATE_SUB(NOW(), INTERVAL 3 DAY), 'CANCELLED', 0, 'Hủy vì nhà cung cấp đổi lịch giao');

INSERT INTO goods_receipt_items (receipt_id, batch_id, quantity, unit_cost)
VALUES (6001, 6001, 20.000, 23000.00), (6002, 6002, 20.000, 26000.00);

INSERT INTO goods_receipt_draft_items (receipt_id, product_id, location_id, batch_code, expiry_date, quantity, unit_cost)
VALUES
    (6003, 1002, 1, 'LOT-CETI-2602', '2027-09-30', 15.000, 23500.00),
    (6003, 1001, 1001, 'LOT-MAU-AMOX-CHO', DATE_ADD(CURRENT_DATE(), INTERVAL 180 DAY), 8.000, 62000.00),
    (6004, 1006, 1003, 'LOT-MAU-MAY-DO-CHO', NULL, 3.000, 405000.00),
    (6005, 1004, 2, 'LOT-MAU-SIRO-CHO', DATE_ADD(CURRENT_DATE(), INTERVAL 60 DAY), 5.000, 56500.00),
    (6005, 1005, 6001, 'LOT-MAU-GEL-CHO', DATE_ADD(CURRENT_DATE(), INTERVAL 180 DAY), 12.500, 27500.00);

-- Có phiên đã chốt, đang chờ đếm, điều chỉnh tăng/giảm và phiên đã hủy.
INSERT INTO stocktakes (stocktake_id, location_id, stocktake_date, status, created_by, note)
VALUES
    (1001, 1, '2026-11-24', 'COMPLETED', 2, 'Kiểm kê cuối ngày ở quầy A'),
    (1002, 2, CURRENT_DATE(), 'DRAFT', 1003, 'Chờ đối chiếu số đếm tại kệ B'),
    (6001, 1, CURRENT_DATE(), 'DRAFT', 1001, 'Tăng một hộp Cetirizine và giảm nửa chai gel'),
    (6002, 1003, DATE_SUB(CURRENT_DATE(), INTERVAL 1 DAY), 'CANCELLED', 2, 'Hủy khi đã có phiên kiểm kê khác');

INSERT INTO stocktake_items (stocktake_id, batch_id, expected_quantity, counted_quantity, difference_quantity)
VALUES
    (1001, 1002, 99.000, 101.000, 2.000),
    (1001, 1005, 150.000, 150.000, 0.000),
    (1002, 1003, 62.000, 62.000, 0.000),
    (6001, 1002, 101.000, 102.000, 1.000),
    (6001, 1005, 150.000, 149.500, -0.500),
    (6002, 1006, 22.000, 22.000, 0.000);

-- Khách hàng, tích điểm, khuyến mãi và hóa đơn.

INSERT INTO customers
    (customer_id, customer_code, full_name, phone, email, date_of_birth,
     loyalty_points, is_active, is_blocked, block_reason)
VALUES
    (1, 'KH0001', 'Tran Minh Binh', '0910000001', 'binh.demo@example.com', '1996-03-18', 4, 1, 0, NULL),
    (1001, 'KH1001', 'Nguyen Hoang Lan', '0912345001', 'lan.nguyen@example.com', '1990-07-22', 1250, 1, 0, NULL),
    (1002, 'KH1002', 'Le Thi Mai', '0912345002', 'mai.le@example.com', '1988-11-05', 680, 1, 0, NULL),
    (1003, 'KH1003', 'Pham Duc Long', '0912345003', 'long.pham@example.com', '1975-02-14', 220, 1, 0, NULL),
    (1004, 'KH1004', 'Vo Minh Chau', '0912345004', 'chau.vo@example.com', '2001-09-30', 90, 1, 0, NULL),
    (1005, 'KH1005', 'Dang Quoc Bao', '0912345005', 'bao.dang@example.com', '1982-04-12', 40, 1, 1, 'Yeu cau xac minh truoc moi lan mua thuoc ke don'),
    (1006, 'KH1006', 'Huynh Anh Thu', '0912345006', 'thu.huynh@example.com', '1998-12-25', 175, 1, 0, NULL),
    (1007, 'KH1007', 'Bui Gia Huy', '0912345007', 'huy.bui@example.com', '1965-06-08', 520, 1, 0, NULL),
    (1008, 'KH1008', 'Nguyen Kim Oanh', '0912345008', 'oanh.nguyen@example.com', '1993-01-19', 35, 0, 0, NULL),
    (1009, 'KH1009', 'Tran Van Khoi', '0912345009', 'khoi.tran@example.com', '1980-10-03', 310, 1, 0, NULL);

INSERT INTO customer_allergies (customer_allergy_id, customer_id, allergen_name, note) VALUES
    (1, 1, 'Penicillin', 'Khach hang khai bao di ung'),
    (1001, 1001, 'Paracetamol', 'Da tung co phan ung khi dung lieu cao'),
    (1002, 1002, 'Iodine', 'Di ung phan ung qua da'),
    (1003, 1003, 'Aspirin', 'Can tranh cac san pham co Aspirin'),
    (1004, 1006, 'Chlorhexidine', 'Phat ban nhe sau khi dung dich suc mieng'),
    (1005, 1007, 'Penicillin', 'Dien tich man di trong ho so');

INSERT INTO loyalty_programs
    (loyalty_program_id, program_name, points_per_1000_currency, currency_per_point, is_active)
VALUES
    (1, 'Tich diem co ban', 1.0000, 1000.00, 1),
    (1001, 'Tich diem thanh vien than thiet', 2.0000, 800.00, 0);

-- VIP20 la chuong trinh dang bat. Giu cac ma da tat de tham chieu hoa don mau.
INSERT INTO promotions
    (promotion_id, promotion_code, promotion_name, discount_percent, points_multiplier,
     starts_at, points_redemption_starts_at, points_earning_ends_at, ends_at,
     redemption_vnd_per_point, is_active)
VALUES
    (1, 'WELCOME10', 'Uu dai khach hang moi', 10.00, 1.50,
     '2026-10-01 00:00:00', '2026-10-01 00:00:00',
     '2026-12-31 23:59:59', '2026-12-31 23:59:59', 1000.00, 0),
    (1001, 'FAMILY15', 'Chuong trinh gia dinh', 15.00, 1.80,
     '2026-11-01 00:00:00', '2026-11-01 00:00:00',
     '2026-12-31 23:59:59', '2026-12-31 23:59:59', 900.00, 0),
    (1002, 'VIP20', 'Uu dai khach hang than thiet', 20.00, 2.00,
     '2026-09-15 00:00:00', '2026-09-20 00:00:00',
     '2026-12-15 23:59:59', '2026-12-31 23:59:59', 800.00, 1),
    (1003, 'HEALTH5', 'Chuong trinh thang suc khoe', 5.00, 1.20,
     '2026-11-01 00:00:00', '2026-11-01 00:00:00',
     '2026-11-30 23:59:59', '2026-11-30 23:59:59', 1000.00, 0),
    (1004, 'KIDS12', 'Uu dai san pham me va be', 12.00, 1.50,
     '2026-11-05 00:00:00', '2026-11-05 00:00:00',
     '2027-01-15 23:59:59', '2027-01-31 23:59:59', 950.00, 0),
    (1005, 'BLACKFRIDAY', 'Khuyen mai cuoi nam', 18.00, 2.20,
     '2026-11-20 00:00:00', '2026-11-21 00:00:00',
     '2026-11-30 23:59:59', '2026-12-03 23:59:59', 850.00, 0),
    (1006, 'POINTONLY', 'Chuong trinh dung diem', 0.00, 1.00,
     '2026-01-01 00:00:00', '2026-01-01 00:00:00',
     '2027-12-31 23:59:59', '2027-12-31 23:59:59', 1000.00, 0);

INSERT INTO promotion_point_tiers
    (promotion_id, minimum_invoice_total_vnd, points_rate_percent)
VALUES
    (1, 0, 0.15),
    (1, 500000, 0.25),
    (1001, 0, 0.18),
    (1001, 300000, 0.30),
    (1002, 0, 0.20),
    (1002, 1000000, 0.40),
    (1003, 0, 0.12),
    (1004, 0, 0.15),
    (1005, 0, 0.22),
    (1006, 0, 0.10);

INSERT INTO sales
    (sale_id, sale_code, customer_id, employee_id, promotion_id, sold_at, subtotal,
     discount_amount, total_amount, points_earned, points_redeemed, status)
VALUES
    (1, 'HD0001', 1, 1, 1, '2026-10-27 10:00:00', 5000.00, 500.00, 4500.00, 4, 0, 'COMPLETED'),
    (1001, 'HD1001', 1001, 1, 1001, '2026-11-02 09:15:00', 145000.00, 21750.00, 123250.00, 120, 0, 'COMPLETED'),
    (1002, 'HD1002', 1002, 1001, 1003, '2026-11-03 10:40:00', 32000.00, 1600.00, 30400.00, 36, 0, 'COMPLETED'),
    (1003, 'HD1003', 1003, 1002, 1, '2026-11-05 14:20:00', 170000.00, 17000.00, 153000.00, 153, 0, 'COMPLETED'),
    (1004, 'HD1004', 1004, 1003, 1004, '2026-11-08 16:35:00', 68000.00, 8160.00, 59840.00, 89, 0, 'COMPLETED'),
    (1005, 'HD1005', 1006, 1, 1006, '2026-11-10 08:50:00', 42000.00, 0.00, 42000.00, 42, 0, 'COMPLETED'),
    (1006, 'HD1006', 1007, 1001, 1002, '2026-11-12 11:05:00', 520000.00, 104000.00, 416000.00, 832, 0, 'COMPLETED'),
    (1007, 'HD1007', 1009, 1002, 1, '2026-11-15 15:30:00', 85500.00, 8550.00, 76950.00, 76, 0, 'COMPLETED'),
    (1008, 'HD1008', 1001, 1003, 1005, '2026-11-20 09:45:00', 225000.00, 40500.00, 184500.00, 369, 0, 'COMPLETED'),
    (1009, 'HD1009', 1002, 1, 1003, '2026-11-21 13:25:00', 78000.00, 3900.00, 74100.00, 74, 0, 'COMPLETED'),
    (1010, 'HD1010', 1006, 1001, 1004, '2026-11-23 17:10:00', 136000.00, 16320.00, 119680.00, 119, 0, 'COMPLETED'),
    (1011, 'HD1011', 1003, 1002, NULL, '2026-11-24 10:15:00', 85000.00, 0.00, 85000.00, 0, 0, 'PENDING'),
    (1012, 'HD1012', 1004, 1003, NULL, '2026-11-24 11:20:00', 55000.00, 0.00, 55000.00, 0, 0, 'VOIDED'),
    (1013, 'HD1013', 1001, 1, 1001, '2026-11-24 14:20:00', 260000.00, 39000.00, 221000.00, 442, 0, 'COMPLETED'),
    (1014, 'HD1014', 1002, 1001, 1002, '2026-11-24 18:25:00', 410000.00, 82000.00, 328000.00, 656, 0, 'COMPLETED');

INSERT INTO sale_items
    (sale_item_id, sale_id, product_id, quantity, unit_price, line_discount, line_total)
VALUES
    (1, 1, 1, 2.000, 2500.00, 500.00, 4500.00),
    (1001, 1001, 1003, 1.000, 145000.00, 21750.00, 123250.00),
    (1002, 1002, 1002, 1.000, 32000.00, 1600.00, 30400.00),
    (1003, 1003, 1001, 2.000, 85000.00, 17000.00, 153000.00),
    (1004, 1004, 1007, 1.000, 68000.00, 8160.00, 59840.00),
    (1005, 1005, 1008, 1.000, 42000.00, 0.00, 42000.00),
    (1006, 1006, 1006, 1.000, 520000.00, 104000.00, 416000.00),
    (1007, 1007, 1001, 1.000, 85500.00, 8550.00, 76950.00),
    (1008, 1008, 1003, 1.000, 225000.00, 40500.00, 184500.00),
    (1009, 1009, 1004, 1.000, 78000.00, 3900.00, 74100.00),
    (1010, 1010, 1005, 2.000, 68000.00, 16320.00, 119680.00),
    (1011, 1011, 1001, 1.000, 85000.00, 0.00, 85000.00),
    (1012, 1012, 2, 1.000, 55000.00, 0.00, 55000.00),
    (1013, 1013, 1003, 1.000, 260000.00, 39000.00, 221000.00),
    (1014, 1014, 1006, 1.000, 410000.00, 82000.00, 328000.00);

-- Bo sung thong tin toa va tach giam gia chuong trinh cho giao dich mau.
UPDATE sales
SET promotion_discount_amount = discount_amount
WHERE promotion_id IS NOT NULL;

UPDATE sales sale
SET sale.points_earned = FLOOR(sale.total_amount * (
    SELECT tier.points_rate_percent
    FROM promotion_point_tiers tier
    WHERE tier.promotion_id = sale.promotion_id
      AND tier.minimum_invoice_total_vnd <= sale.total_amount
    ORDER BY tier.minimum_invoice_total_vnd DESC
    LIMIT 1
) / 100)
WHERE sale.sale_id BETWEEN 1001 AND 1014
  AND sale.status = 'COMPLETED';

UPDATE sales
SET prescription_code = CONCAT('TOA-MAU-', sale_id), prescription_date = DATE(sold_at),
    prescribing_doctor = 'Bác sĩ mẫu', clinic = 'Phòng khám giả lập'
WHERE sale_id IN (1003, 1007, 1011);

INSERT INTO customers (customer_id, customer_code, full_name, phone, email, date_of_birth)
VALUES (1010, 'KH1010', 'Phan Bảo Ngọc', '0912345010', 'ngoc.phan@example.com', '1999-05-22');

INSERT INTO customer_allergies (customer_id, allergen_name, note)
VALUES (1007, 'Amoxicillin', 'Thông tin giả lập để kiểm thử cảnh báo khi chọn sản phẩm SP1001');

INSERT INTO promotions
    (promotion_id, promotion_code, promotion_name, discount_percent, starts_at,
     points_redemption_starts_at, points_earning_ends_at, ends_at, redemption_vnd_per_point)
VALUES
    (3001, 'MAU-CUOINAM-2024', 'Tri ân cuối năm 2024', 7.00, '2024-11-01 00:00:00',
     '2024-11-01 00:00:00', '2024-12-31 23:59:59', '2024-12-31 23:59:59', 1000.00),
    (3002, 'MAU-TET-2025', 'Ưu đãi đầu năm 2025', 10.00, '2025-01-01 00:00:00',
     '2025-01-01 00:00:00', '2025-02-20 23:59:59', '2025-02-20 23:59:59', 1000.00),
    (3003, 'MAU-HE-2025', 'Chăm sóc mùa hè 2025', 8.00, '2025-06-01 00:00:00',
     '2025-06-01 00:00:00', '2025-08-31 23:59:59', '2025-08-31 23:59:59', 1000.00);

INSERT INTO promotion_point_tiers (promotion_id, minimum_invoice_total_vnd, points_rate_percent)
VALUES (3001, 0, 0.12), (3002, 0, 0.15), (3003, 0, 0.13);

-- Hóa đơn hoàn tất ở các quý và năm khác nhau để kiểm thử báo cáo.

INSERT INTO sales
    (sale_id, sale_code, customer_id, employee_id, promotion_id, sold_at, subtotal,
     promotion_discount_amount, points_discount_amount, discount_amount, total_amount,
     points_earned, points_redeemed, redeem_points, requested_points)
VALUES
    (3004, 'HD3004', 1004, 1001, NULL, '2024-08-25 17:46:00', 164000, 0, 0, 0, 164000, 164, 0, FALSE, 0),
    (3016, 'HD3016', 1002, 1001, 3001, '2024-11-25 17:22:00', 87000, 6090, 0, 6090, 80910, 97, 0, FALSE, 0),
    (3026, 'HD3026', 1006, 1001, 3002, '2025-02-14 15:32:00', 210000, 21000, 15000, 36000, 174000, 261, 15, TRUE, 15),
    (3040, 'HD3040', 1006, 1001, NULL, '2025-05-25 17:34:00', 43000, 0, 0, 0, 43000, 43, 0, FALSE, 0),
    (3052, 'HD3052', 1003, 1003, 3003, '2025-08-25 17:10:00', 124000, 9920, 0, 9920, 114080, 148, 0, FALSE, 0),
    (3067, 'HD3067', 1004, 1002, NULL, '2025-12-18 14:25:00', 93000, 0, 0, 0, 93000, 93, 0, FALSE, 0),
    (3079, 'HD3079', 1002, 1002, 1006, '2026-04-16 14:01:00', 96000, 0, 0, 0, 96000, 96, 0, FALSE, 0);

INSERT INTO sale_items (sale_id, product_id, quantity, unit_price, line_total)
VALUES
    (3004, 1005, 4, 41000, 164000),
    (3016, 1002, 3, 29000, 87000),
    (3026, 1002, 4, 31000, 124000),
    (3026, 1005, 2, 43000, 86000),
    (3040, 1005, 1, 43000, 43000),
    (3052, 1002, 4, 31000, 124000),
    (3067, 1002, 3, 31000, 93000),
    (3079, 1002, 3, 32000, 96000);

-- Ngày sinh đầy đủ, một phần hoặc chưa khai báo. Có hồ sơ chỉ dùng email và hồ sơ bị hạn chế.
INSERT INTO customers
    (customer_id, customer_code, full_name, phone, email, date_of_birth,
     date_of_birth_year, date_of_birth_month, is_active, is_blocked, block_reason)
VALUES
    (1011, 'KH1011', 'Đỗ Minh An', '0912345011', NULL, NULL, 1987, NULL, 1, 0, NULL),
    (1012, 'KH1012', 'Lương Khánh Linh', NULL, 'linh.demo@example.com', NULL, 1995, 4, 1, 0, NULL),
    (1013, 'KH1013', 'Trịnh Hoài Nam', '0912345013', 'nam.demo@example.com', NULL, NULL, NULL, 1, 0, NULL),
    (1014, 'KH1014', 'Ngô Hồng Vân', '0912345014', NULL, '1977-02-03', NULL, NULL, 0, 1,
     'Khách hàng đề nghị lưu hồ sơ và tạm ngừng giao dịch'),
    (1015, 'KH1015', 'Lê Minh Phúc', '0912345015', NULL, DATE_SUB(CURRENT_DATE(), INTERVAL 14 YEAR),
     NULL, NULL, 1, 0, NULL);

INSERT INTO customer_allergies (customer_id, allergen_name, note) VALUES
    (1011, 'Iodine', NULL),
    (1012, 'Aspirin', 'Dữ liệu mẫu để kiểm thử đối chiếu hoạt chất'),
    (1012, 'Chlorhexidine', 'Khách hàng mẫu có nhiều dị ứng'),
    (1015, 'Penicillin', 'Dữ liệu mẫu để kiểm thử cảnh báo');

-- Một cấu hình tích điểm hoạt động. Các mức khác dùng để đối chiếu trong danh sách.
INSERT INTO loyalty_programs
    (loyalty_program_id, program_name, points_per_1000_currency, currency_per_point, is_active)
VALUES
    (1010, 'Tích điểm ngày thường', 0.7500, 1000.00, 0),
    (1011, 'Tích điểm hội viên bạc', 1.5000, 900.00, 0),
    (1012, 'Tích điểm hội viên vàng', 2.5000, 1200.00, 0);

-- Một chương trình nháp và một chương trình đã xác nhận cho các khoảng thời gian khác nhau.
INSERT INTO promotions
    (promotion_id, promotion_code, promotion_name, discount_percent, points_multiplier,
     starts_at, points_redemption_starts_at, points_earning_ends_at, ends_at, redemption_vnd_per_point, is_active)
VALUES
    (3101, 'MAU-NHAP', 'Ưu đãi đang soạn', 6.00, 1.00,
     TIMESTAMP(DATE_ADD(CURRENT_DATE(), INTERVAL 45 DAY), '00:00:00'),
     TIMESTAMP(DATE_ADD(CURRENT_DATE(), INTERVAL 47 DAY), '00:00:00'),
     TIMESTAMP(DATE_ADD(CURRENT_DATE(), INTERVAL 55 DAY), '23:59:59'),
     TIMESTAMP(DATE_ADD(CURRENT_DATE(), INTERVAL 59 DAY), '23:59:58'), 750.00, 0),
    (3102, 'MAU-SAPTOI', 'Ưu đãi sắp diễn ra', 12.00, 1.00,
     TIMESTAMP(GREATEST(DATE_ADD(CURRENT_DATE(), INTERVAL 90 DAY), DATE('2027-01-02')), '00:00:00'),
     TIMESTAMP(GREATEST(DATE_ADD(CURRENT_DATE(), INTERVAL 90 DAY), DATE('2027-01-02')), '00:00:00'),
     TIMESTAMP(GREATEST(DATE_ADD(CURRENT_DATE(), INTERVAL 100 DAY), DATE('2027-01-12')), '23:59:59'),
     TIMESTAMP(GREATEST(DATE_ADD(CURRENT_DATE(), INTERVAL 104 DAY), DATE('2027-01-16')), '23:59:59'), 900.00, 1);

INSERT INTO promotion_point_tiers (promotion_id, minimum_invoice_total_vnd, points_rate_percent)
VALUES (3101, 0, 0.15), (3101, 300000, 0.30), (3102, 0, 0.18);

-- Đơn chờ và đơn đã hủy để kiểm tra luồng mở lại, lịch sử và báo cáo.
INSERT INTO sales
    (sale_id, sale_code, customer_id, employee_id, promotion_id, sold_at, subtotal,
     discount_amount, total_amount, status, note)
VALUES
    (3201, 'HD3201', 1012, 1003, NULL, TIMESTAMP(CURRENT_DATE(), '09:30:00'), 127000.00,
     0.00, 127000.00, 'PENDING', 'Đơn mẫu để thử mở lại trước khi thanh toán'),
    (3202, 'HD3202', NULL, 1003, NULL, TIMESTAMP(DATE_SUB(CURRENT_DATE(), INTERVAL 1 DAY), '15:15:00'), 45000.00,
     0.00, 45000.00, 'VOIDED', 'Khách lẻ đổi ý trước khi thanh toán');

INSERT INTO sale_items (sale_id, product_id, quantity, unit_price, line_total, line_kind, treatment_days)
VALUES
    (3201, 1008, 1.000, 42000.00, 42000.00, 'ADD_ON', 1),
    (3201, 1001, 1.000, 85000.00, 85000.00, 'PRESCRIBED', 5),
    (3202, 1005, 1.000, 45000.00, 45000.00, 'ADD_ON', 1);

-- Thông tin toa giả lập dùng để kiểm thử hiển thị đơn chờ.
UPDATE sales
SET prescription_code = 'TOA-MAU-3201', prescription_date = DATE(sold_at),
    prescribing_doctor = 'Bác sĩ mẫu', clinic = 'Phòng khám giả lập'
WHERE sale_id = 3201;

UPDATE sale_items
SET dose_amount = 1.000, dose_unit = 'CAPSULE',
    dose_timing = 'AFTER_MEAL', dose_sessions = 5, dosage_instructions = 'Thông tin trên toa mẫu'
WHERE sale_id = 3201 AND product_id = 1001;

-- Đối soát số dư điểm của khách hàng mẫu từ hóa đơn hoàn tất.

UPDATE customers customer
LEFT JOIN (
    SELECT customer_id, MIN(sold_at) AS first_sale,
           SUM(CAST(points_earned AS SIGNED) - CAST(points_redeemed AS SIGNED)) AS balance
    FROM sales
    WHERE status = 'COMPLETED'
    GROUP BY customer_id
) loyalty ON loyalty.customer_id = customer.customer_id
SET customer.loyalty_points = COALESCE(loyalty.balance, 0),
    customer.created_at = COALESCE(DATE_SUB(loyalty.first_sale, INTERVAL 2 DAY), customer.created_at)
WHERE customer.customer_id >= 1001;

-- Nhật ký kho cho phiếu nhập, hóa đơn, xử lý hư hỏng và điều chỉnh kiểm kê.
INSERT INTO inventory_movements
    (movement_id, batch_id, movement_type, quantity_delta, source_type, source_id, moved_at, created_by, note)
VALUES
    (1, 1, 'RECEIPT', 100.000, 'GOODS_RECEIPT', 1, '2026-10-27 09:00:00', 1, 'Nhap kho theo PN0001'),
    (2, 1, 'SALE', -2.000, 'SALE', 1, '2026-10-27 10:00:00', 1, 'Ban hang theo HD0001'),
    (3, 1, 'ADJUSTMENT', -1.000, 'STOCKTAKE', 1, '2026-10-27 17:00:00', 2, 'Dieu chinh sau kiem ke'),
    (1001, 1003, 'SALE', -1.000, 'SALE', 1001, '2026-11-02 09:15:00', 1, 'Ban Omega-3 theo HD1001'),
    (1002, 1002, 'SALE', -1.000, 'SALE', 1002, '2026-11-03 10:40:00', 1001, 'Ban Cetirizine theo HD1002'),
    (1003, 1001, 'SALE', -2.000, 'SALE', 1003, '2026-11-05 14:20:00', 1002, 'Ban Amoxicillin theo HD1003'),
    (1004, 1007, 'SALE', -1.000, 'SALE', 1004, '2026-11-08 16:35:00', 1003, 'Ban khau trang tre em theo HD1004'),
    (1005, 1008, 'SALE', -1.000, 'SALE', 1005, '2026-11-10 08:50:00', 1, 'Ban nuoc suc mieng theo HD1005'),
    (1006, 1006, 'SALE', -1.000, 'SALE', 1006, '2026-11-12 11:05:00', 1001, 'Ban may do huyet ap theo HD1006'),
    (1007, 1001, 'SALE', -1.000, 'SALE', 1007, '2026-11-15 15:30:00', 1002, 'Ban Amoxicillin theo HD1007'),
    (1008, 1003, 'SALE', -1.000, 'SALE', 1008, '2026-11-20 09:45:00', 1003, 'Ban Omega-3 theo HD1008'),
    (1009, 1004, 'SALE', -1.000, 'SALE', 1009, '2026-11-21 13:25:00', 1, 'Ban siro ho theo HD1009'),
    (1010, 1005, 'SALE', -2.000, 'SALE', 1010, '2026-11-23 17:10:00', 1001, 'Ban gel rua tay theo HD1010'),
    (1011, 1003, 'SALE', -1.000, 'SALE', 1013, '2026-11-24 14:20:00', 1, 'Ban Omega-3 theo HD1013'),
    (1012, 1006, 'SALE', -1.000, 'SALE', 1014, '2026-11-24 18:25:00', 1001, 'Ban may do huyet ap theo HD1014');

INSERT INTO inventory_movements
    (batch_id, movement_type, quantity_delta, source_type, source_id, moved_at, created_by, note)
SELECT item.batch_id, 'RECEIPT', item.quantity, 'GOODS_RECEIPT', receipt.receipt_id,
       receipt.received_at, receipt.received_by, CONCAT('Nhập lô theo ', receipt.receipt_code)
FROM goods_receipt_items item
JOIN goods_receipts receipt ON receipt.receipt_id = item.receipt_id
WHERE receipt.receipt_id BETWEEN 1001 AND 1008 OR receipt.receipt_id IN (6001, 6002);

INSERT INTO inventory_movements
    (batch_id, movement_type, quantity_delta, source_type, moved_at, created_by, note)
VALUES
    (1005, 'DAMAGED', -3, 'INVENTORY_LOSS', '2026-11-22 13:45:00', 1001, 'Ba chai bị nứt bao bì'),
    (1011, 'EXPIRED', -6, 'INVENTORY_LOSS', DATE_SUB(NOW(), INTERVAL 2 DAY), 1002, 'Đã loại sáu chai hết hạn');

INSERT INTO inventory_movements
    (batch_id, movement_type, quantity_delta, source_type, source_id, moved_at, created_by, note)
SELECT batch.batch_id, 'SALE', -item.quantity, 'SALE', sale.sale_id,
       sale.sold_at, sale.employee_id, CONCAT('Xuất lô lịch sử theo ', sale.sale_code)
FROM sales sale
JOIN sale_items item ON item.sale_id = sale.sale_id
JOIN inventory_batches batch
  ON batch.product_id = item.product_id AND batch.batch_id IN (6001, 6002)
WHERE sale.sale_id IN (3004, 3016, 3026, 3040, 3052, 3067, 3079)
  AND sale.status = 'COMPLETED';

INSERT INTO inventory_movements
    (batch_id, movement_type, quantity_delta, source_type, source_id, moved_at, created_by, note)
SELECT batch_id, 'ADJUSTMENT', difference_quantity, 'STOCKTAKE', stocktake_id,
       '2026-11-24 21:10:00', 2, 'Điều chỉnh theo phiếu kiểm kê KK1001'
FROM stocktake_items
WHERE stocktake_id = 1001 AND difference_quantity <> 0;

UPDATE inventory_batches batch
JOIN (
    SELECT batch_id, SUM(quantity_delta) AS quantity
    FROM inventory_movements
    GROUP BY batch_id
) movement ON movement.batch_id = batch.batch_id
SET batch.quantity_on_hand = movement.quantity;

-- Them du lieu cho ca lam, phieu nhap dang cho va cac dot kiem ke.
INSERT INTO shifts (shift_id, shift_name, start_time, end_time, break_minutes, is_active)
VALUES
    (1002, 'Ca toi muon', '21:00:00', '23:00:00', 0, 1),
    (1003, 'Ca sang som', '06:00:00', '08:00:00', 0, 1);

INSERT INTO schedule_assignments
    (assignment_id, schedule_id, employee_id, shift_id, work_date, status, note)
VALUES
    (1024, 1004, 1,    1003, '2026-11-30', 'PLANNED', 'Ca mo cua som'),
    (1025, 1004, 1001, 1001, '2026-12-01', 'PLANNED', 'Ho tro dong cua'),
    (1026, 1004, 1002, 1002, '2026-12-01', 'PLANNED', 'Ca tang cuong buoi toi'),
    (1027, 1004, 1003, 1,    '2026-12-02', 'PLANNED', NULL);

INSERT INTO goods_receipts
    (receipt_id, receipt_code, supplier_id, received_by, received_at, status, is_confirmed, note)
VALUES
    (1009, 'PN1009', 1002, 1003, DATE_SUB(NOW(), INTERVAL 1 DAY),
     'RECEIVED', 0, 'Phieu nhap nhap hang dang cho doi chieu');

INSERT INTO goods_receipt_draft_items
    (receipt_id, product_id, location_id, batch_code, expiry_date, quantity, unit_cost)
VALUES
    (1009, 1001, 1001, 'LOT-AMOX-DRAFT-01', '2027-12-31', 48.000, 62000.00),
    (1009, 1002, 1,    'LOT-CETI-DRAFT-01', '2028-03-31', 72.000, 24000.00),
    (1009, 1003, 2,    'LOT-OMEGA-DRAFT-01', '2028-06-30', 30.000, 98000.00),
    (1009, 1004, 2,    'LOT-PROSPAN-DRAFT-01', '2027-11-30', 24.000, 57000.00),
    (1009, 1005, 1,    'LOT-GEL-DRAFT-01', NULL, 60.000, 28000.00);

INSERT INTO stocktakes (stocktake_id, location_id, stocktake_date, status, created_by, note)
VALUES
    (1003, 1001, '2026-11-25', 'COMPLETED', 1003, 'Kiem ke ke thuoc ke don'),
    (1004, 1004, '2026-11-30', 'DRAFT', 1001, 'Dang kiem dem khu me va be'),
    (1005, 2, '2026-11-25', 'COMPLETED', 1003, 'Kiểm kê lô Omega-3 ở kệ B');

INSERT INTO stocktake_items
    (stocktake_id, batch_id, expected_quantity, counted_quantity, difference_quantity)
VALUES
    (1003, 1001, 77.000, 77.000, 0.000),
    (1005, 1003, 62.000, 62.000, 0.000),
    (1004, 1007, 75.000, 74.000, -1.000);

COMMIT;
-- END SECTION: SAMPLE_DATA

-- BEGIN SECTION: LEGACY_BARCODE_MIGRATION
-- Run only against an existing database created before barcode was removed.
-- This safely does nothing on a current schema. When present, old barcode values are deleted.
SET @nkp_legacy_barcode_column = (
    SELECT COUNT(*)
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'products'
      AND COLUMN_NAME = 'barcode'
);
SET @nkp_legacy_barcode_index = (
    SELECT COUNT(*)
    FROM information_schema.STATISTICS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'products'
      AND INDEX_NAME = 'uq_products_barcode'
);
SET @nkp_barcode_migration = CASE
    WHEN @nkp_legacy_barcode_column > 0 AND @nkp_legacy_barcode_index > 0
        THEN 'ALTER TABLE products DROP INDEX uq_products_barcode, DROP COLUMN barcode'
    WHEN @nkp_legacy_barcode_column > 0
        THEN 'ALTER TABLE products DROP COLUMN barcode'
    WHEN @nkp_legacy_barcode_index > 0
        THEN 'ALTER TABLE products DROP INDEX uq_products_barcode'
    ELSE 'SELECT 1'
END;
PREPARE nkp_barcode_migration_stmt FROM @nkp_barcode_migration;
EXECUTE nkp_barcode_migration_stmt;
DEALLOCATE PREPARE nkp_barcode_migration_stmt;
-- END SECTION: LEGACY_BARCODE_MIGRATION
