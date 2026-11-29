-- Run this once against the existing database selected by PHARMACY_DB_NAME.
-- Back up the database before applying schema changes.
ALTER TABLE schedule_assignments
    ADD COLUMN has_attendance BOOLEAN NOT NULL DEFAULT FALSE AFTER note,
    ADD COLUMN check_in_at DATETIME NULL AFTER has_attendance,
    ADD COLUMN check_out_at DATETIME NULL AFTER check_in_at,
    ADD COLUMN attendance_note VARCHAR(255) NULL AFTER check_out_at,
    DROP CHECK chk_assignments_status,
    ADD CONSTRAINT chk_assignments_status
        CHECK (status IN ('PLANNED', 'CONFIRMED', 'CANCELLED', 'COMPLETED')),
    ADD CONSTRAINT chk_assignments_attendance CHECK (
        has_attendance = TRUE OR (has_attendance = FALSE AND check_in_at IS NULL
            AND check_out_at IS NULL AND attendance_note IS NULL)),
    ADD CONSTRAINT chk_attendance_time
        CHECK (check_out_at IS NULL OR check_in_at IS NOT NULL AND check_out_at >= check_in_at);
