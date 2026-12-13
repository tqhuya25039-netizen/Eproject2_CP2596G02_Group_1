package vn.ninhkieupharma.pharmacy.common.dao;

import vn.ninhkieupharma.pharmacy.config.DatabaseConnection;
import vn.ninhkieupharma.pharmacy.common.model.ModuleRow;
import vn.ninhkieupharma.pharmacy.common.auth.PasswordHasher;
import vn.ninhkieupharma.pharmacy.common.auth.User;
import vn.ninhkieupharma.pharmacy.common.auth.UserRole;
import vn.ninhkieupharma.pharmacy.common.dao.InventoryWorkflowDAO;
import vn.ninhkieupharma.pharmacy.common.dao.FeatureModuleDAO.SupplierCoveragePeriod;
import vn.ninhkieupharma.pharmacy.common.service.Localization;
import vn.ninhkieupharma.pharmacy.common.time.VietnamDate;
import vn.ninhkieupharma.pharmacy.domain.hr.AvailabilitySlot;
import vn.ninhkieupharma.pharmacy.domain.hr.StoreShift;
import vn.ninhkieupharma.pharmacy.domain.sales.CustomerBirthDate;
import vn.ninhkieupharma.pharmacy.domain.sales.PromotionStatus;
import vn.ninhkieupharma.pharmacy.domain.sales.SaleAllergyWarning;
import vn.ninhkieupharma.pharmacy.domain.sales.SaleLineRequest;
import vn.ninhkieupharma.pharmacy.domain.sales.SaleStockShortage;
import vn.ninhkieupharma.pharmacy.domain.sales.SaleStockPreview;
import vn.ninhkieupharma.pharmacy.domain.sales.SaleOrderRequest;
import vn.ninhkieupharma.pharmacy.domain.sales.SalePendingOrder;
import vn.ninhkieupharma.pharmacy.domain.sales.SaleQuote;
import vn.ninhkieupharma.pharmacy.domain.sales.SaleProduct;
import vn.ninhkieupharma.pharmacy.domain.sales.SaleReceipt;
import vn.ninhkieupharma.pharmacy.domain.sales.SalesReport;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.DayOfWeek;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Maps the feature screens to the normalized tables in 01_schema_nkp_db.sql.
 * The application deliberately does not own schema creation or demo business data.
 */
public final class RelationalFeatureModuleDAO implements FeatureModuleDAO, InventoryWorkflowDAO {
    private static final long ROW_ID_PREFIX = 0x4e4b504841524d41L;
    private static final int MYSQL_ROW_IS_REFERENCED = 1451;
    // The legacy schema has no acknowledgement status. These reserved prefixes keep
    // the original note and distinguish a NULL note from a non-NULL note.
    private static final int SCHEDULE_ACK_WITH_NOTE = 30;
    private static final int SCHEDULE_ACK_WITHOUT_NOTE = 31;
    private static final int SCHEDULE_NOTE_MAX_LENGTH = 255;
    private static final LocalTime PROMOTION_DAY_END = LocalTime.of(23, 59, 59);
    // Inactive promotions ending at this time are drafts. The date is unchanged.
    private static final LocalTime PROMOTION_DRAFT_END = LocalTime.of(23, 59, 58);
    private record StocktakeEntry(long batchId, BigDecimal expected, BigDecimal counted, BigDecimal difference) {
    }
    private record SupplierReference(long id, String code) {
    }
    private record WeeklyStoreAssignment(
            long employeeId, String employeeName, long shiftId, String shiftName,
            LocalDate workDate, String note) {
    }
    private static final String CUSTOMER_BIRTH_DATE_SQL = """
            COALESCE(DATE_FORMAT(c.date_of_birth, '%Y-%m-%d'),
                CASE WHEN c.date_of_birth_month IS NULL THEN CAST(c.date_of_birth_year AS CHAR)
                     ELSE CONCAT(c.date_of_birth_year, '-', LPAD(c.date_of_birth_month, 2, '0')) END, '')""";
    private final SalesCheckoutDAO salesCheckoutDAO = new SalesCheckoutDAO();
    private final UserRole actorRole;
    private final long actorUserId;

    /** Creates a repository without access to administrative sales operations. */
    public RelationalFeatureModuleDAO() {
        actorRole = null;
        actorUserId = -1;
    }

    public RelationalFeatureModuleDAO(User authenticatedUser) {
        Objects.requireNonNull(authenticatedUser);
        if (!authenticatedUser.active() || authenticatedUser.id() < 1) {
            throw new IllegalArgumentException("An active user is required.");
        }
        actorRole = Objects.requireNonNull(authenticatedUser.role());
        actorUserId = authenticatedUser.id();
    }

    private void requireSalesAdministrationAccess(String moduleId) {
        if ("UC-03".equals(moduleId)
                || "UC-10".equals(moduleId)
                || "UC-11".equals(moduleId)
                || "UC-15".equals(moduleId)
                || "UC-18".equals(moduleId)
                || "UC-19".equals(moduleId)) {
            requireAdministrator();
        } else if (List.of("UC-12", "UC-13", "UC-14").contains(moduleId)) {
            requireInventoryActor();
        }
    }

    private void requireAdministrator() {
        if (actorRole != UserRole.ADMIN) {
            throw new SecurityException(Localization.text("Chức năng này chỉ dành cho quản trị viên."));
        }
    }

    private void requireInventoryActor() {
        if (actorRole != UserRole.ADMIN && actorRole != UserRole.STAFF) {
            throw new SecurityException(Localization.text("Cần đăng nhập để sử dụng chức năng kho hàng."));
        }
    }

    private void requireInventoryActor(long authenticatedUserId) {
        requireInventoryActor();
        if (authenticatedUserId != actorUserId) {
            throw new SecurityException(Localization.text("Tài khoản hiện tại không được thực hiện thao tác này."));
        }
    }

    private void requireInventoryAdministrator(long authenticatedUserId) {
        requireInventoryActor(authenticatedUserId);
        if (actorRole != UserRole.ADMIN) {
            throw new SecurityException(Localization.text("Chỉ quản trị viên được xác nhận nghiệp vụ kho hàng."));
        }
    }

    private void requireAttendanceActor() {
        if (actorUserId < 1 || (actorRole != UserRole.ADMIN && actorRole != UserRole.STAFF)) {
            throw new SecurityException(Localization.text(
                    "Cần đăng nhập để sử dụng chức năng chấm công."));
        }
    }

    private void requireStaffAvailabilityActor() {
        if (actorUserId < 1 || actorRole != UserRole.STAFF) {
            throw new SecurityException(Localization.text(
                    "Chỉ nhân viên mới được đăng ký lịch khả dụng của chính mình."));
        }
    }

    @Override
    public boolean supportsNativeReports() {
        return true;
    }

    @Override
    public List<ModuleRow> findSupplierCoverageReport(
            LocalDate fromInclusive, LocalDate toExclusive, SupplierCoveragePeriod period) {
        requireSalesAdministrationAccess("UC-11");
        if (fromInclusive == null || toExclusive == null || period == null
                || !fromInclusive.isBefore(toExclusive)) {
            throw new IllegalArgumentException("The supplier coverage date range is invalid.");
        }
        String periodExpression = switch (period) {
            case MONTH -> "DATE_FORMAT(gr.received_at, '%Y-%m')";
            case QUARTER -> "CONCAT(YEAR(gr.received_at), '-Q', QUARTER(gr.received_at))";
            case YEAR -> "CAST(YEAR(gr.received_at) AS CHAR)";
        };
        String sql = """
                WITH supplier_period_products AS (
                    SELECT __PERIOD_EXPRESSION__ AS period_label,
                           gr.supplier_id,
                           ib.product_id
                    FROM goods_receipts gr
                    JOIN goods_receipt_items gri ON gri.receipt_id = gr.receipt_id
                    JOIN inventory_batches ib ON ib.batch_id = gri.batch_id
                    WHERE gr.status = 'RECEIVED'
                      AND gr.is_confirmed = 1
                      AND gr.received_at >= ?
                      AND gr.received_at < ?
                    GROUP BY period_label, gr.supplier_id, ib.product_id
                ),
                period_totals AS (
                    SELECT period_label, COUNT(DISTINCT product_id) AS total_product_count
                    FROM supplier_period_products
                    GROUP BY period_label
                ),
                supplier_period_totals AS (
                    SELECT period_label, supplier_id, COUNT(*) AS product_count
                    FROM supplier_period_products
                    GROUP BY period_label, supplier_id
                )
                SELECT ROW_NUMBER() OVER (
                           ORDER BY spt.period_label DESC, spt.product_count DESC, spt.supplier_id
                       ) AS row_key,
                       spt.period_label,
                       s.supplier_name,
                       spt.product_count,
                       CONCAT(ROUND(100.0 * spt.product_count /
                           NULLIF(pt.total_product_count, 0), 1), '%'),
                       CASE
                           WHEN 1.0 * spt.product_count /
                               NULLIF(pt.total_product_count, 0) >= 0.50 THEN 'Cao'
                           WHEN 1.0 * spt.product_count /
                               NULLIF(pt.total_product_count, 0) >= 0.25 THEN 'Trung bình'
                           ELSE 'Thấp'
                       END
                FROM supplier_period_totals spt
                JOIN period_totals pt ON pt.period_label = spt.period_label
                JOIN suppliers s ON s.supplier_id = spt.supplier_id
                ORDER BY spt.period_label DESC, spt.product_count DESC, spt.supplier_id
                """.replace("__PERIOD_EXPRESSION__", periodExpression);
        return query("UC-11", sql, statement -> {
            statement.setDate(1, java.sql.Date.valueOf(fromInclusive));
            statement.setDate(2, java.sql.Date.valueOf(toExclusive));
        });
    }

    @Override
    public List<ModuleRow> findCategoryTrendReport(
            LocalDate fromInclusive, LocalDate toExclusive, SupplierCoveragePeriod period) {
        requireSalesAdministrationAccess("UC-10");
        if (fromInclusive == null || toExclusive == null || period == null
                || !fromInclusive.isBefore(toExclusive)) {
            throw new IllegalArgumentException("The category trend date range is invalid.");
        }
        LocalDate firstPeriod = switch (period) {
            case MONTH -> fromInclusive.withDayOfMonth(1);
            case QUARTER -> fromInclusive.withMonth(((fromInclusive.getMonthValue() - 1) / 3) * 3 + 1)
                    .withDayOfMonth(1);
            case YEAR -> fromInclusive.withDayOfYear(1);
        };
        String nextPeriodExpression = switch (period) {
            case MONTH -> "DATE_ADD(period_start, INTERVAL 1 MONTH)";
            case QUARTER -> "DATE_ADD(period_start, INTERVAL 1 QUARTER)";
            case YEAR -> "DATE_ADD(period_start, INTERVAL 1 YEAR)";
        };
        String periodLabelExpression = switch (period) {
            case MONTH -> "DATE_FORMAT(cp.period_start, '%Y-%m')";
            case QUARTER -> "CONCAT(YEAR(cp.period_start), '-Q', QUARTER(cp.period_start))";
            case YEAR -> "CAST(YEAR(cp.period_start) AS CHAR)";
        };
        String sql = """
                WITH RECURSIVE periods AS (
                    SELECT CAST(? AS DATE) AS period_start
                    UNION ALL
                    SELECT __NEXT_PERIOD__
                    FROM periods
                    WHERE __NEXT_PERIOD__ < ?
                ),
                category_period AS (
                    SELECT ps.period_start, c.category_id, c.category_name,
                           COUNT(DISTINCT p.product_id) AS product_count,
                           COUNT(DISTINCT COALESCE(NULLIF(p.dosage_form, ''), 'Mặc định')) AS dosage_count,
                           COUNT(DISTINCT sp.supplier_id) AS supplier_count
                    FROM periods ps
                    JOIN products p
                      ON p.created_at < LEAST(__NEXT_PERIOD_FOR_PRODUCTS__, ?) AND p.is_active = 1
                    JOIN product_categories c ON c.category_id = p.category_id
                    LEFT JOIN supplier_products sp ON sp.product_id = p.product_id
                    GROUP BY ps.period_start, c.category_id, c.category_name
                ),
                period_totals AS (
                    SELECT period_start, SUM(product_count) AS total_product_count
                    FROM category_period
                    GROUP BY period_start
                )
                SELECT ROW_NUMBER() OVER (
                           ORDER BY cp.period_start DESC, cp.product_count DESC, cp.category_id
                       ) AS row_key,
                       __PERIOD_LABEL__ AS period_label,
                       cp.category_name,
                       CONCAT(cp.product_count, ' SP (', cp.dosage_count, ' dạng / ',
                              cp.supplier_count, ' NCC)'),
                       CONCAT(ROUND(100.0 * cp.product_count /
                           NULLIF(pt.total_product_count, 0), 1), '%'),
                       CASE
                           WHEN cp.product_count >= 5 AND cp.supplier_count >= 2
                               THEN 'Nhiều lựa chọn thay thế'
                           WHEN cp.product_count >= 2
                               THEN 'Có thể thay thế cơ bản'
                           ELSE 'Ít mặt hàng - Cần mở rộng'
                       END
                FROM category_period cp
                JOIN period_totals pt ON pt.period_start = cp.period_start
                ORDER BY cp.period_start DESC, cp.product_count DESC, cp.category_id
                """.replace("__NEXT_PERIOD__", nextPeriodExpression)
                .replace("__NEXT_PERIOD_FOR_PRODUCTS__",
                        nextPeriodExpression.replace("period_start", "ps.period_start"))
                .replace("__PERIOD_LABEL__", periodLabelExpression);
        return query("UC-10", sql, statement -> {
            statement.setDate(1, java.sql.Date.valueOf(firstPeriod));
            statement.setDate(2, java.sql.Date.valueOf(toExclusive));
            statement.setDate(3, java.sql.Date.valueOf(toExclusive));
        });
    }

    @Override
    public ModuleRow clockIn() {
        requireAttendanceActor();
        return transaction(connection -> {
            LocalDateTime now = LocalDateTime.now(java.time.ZoneId.of("Asia/Ho_Chi_Minh"));
            try (PreparedStatement statement = connection.prepareStatement("""
                    SELECT sa.assignment_id, e.full_name, s.shift_name
                    FROM schedule_assignments sa
                    JOIN employees e ON e.employee_id = sa.employee_id
                    JOIN shifts s ON s.shift_id = sa.shift_id
                    WHERE sa.employee_id = ? AND sa.work_date = ? AND sa.status <> 'CANCELLED'
                      AND sa.status <> 'COMPLETED' AND sa.has_attendance = FALSE
                      AND s.start_time <= ? AND s.end_time >= ?
                    ORDER BY s.start_time LIMIT 1
                    """)) {
                statement.setLong(1, actorUserId);
                statement.setObject(2, now.toLocalDate());
                statement.setObject(3, now.toLocalTime());
                statement.setObject(4, now.toLocalTime());
                try (ResultSet resultSet = statement.executeQuery()) {
                    if (!resultSet.next()) {
                        throw new IllegalArgumentException("Không tìm thấy ca làm của bạn trong thời gian hiện tại.");
                    }
                    long assignmentId = resultSet.getLong("assignment_id");
                    String employeeName = resultSet.getString("full_name");
                    String shiftName = resultSet.getString("shift_name");
                    LocalDateTime clockTime = now.withSecond(0).withNano(0);
                    int affected = execute(connection, """
                            UPDATE schedule_assignments
                            SET has_attendance = TRUE, check_in_at = ?, attendance_note = 'Đã chấm công'
                            WHERE assignment_id = ? AND employee_id = ? AND has_attendance = FALSE
                              AND status NOT IN ('CANCELLED', 'COMPLETED')
                            """, update -> {
                        update.setObject(1, clockTime);
                        update.setLong(2, assignmentId);
                        update.setLong(3, actorUserId);
                    });
                    if (affected == 0) {
                        throw new IllegalArgumentException("Không tìm thấy ca làm của bạn trong thời gian hiện tại.");
                    }
                    String formatted = clockTime.format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
                    return row(assignmentId, List.of(employeeName, shiftName, formatted, "", "Đã chấm công"));
                }
            }
        });
    }

    @Override
    public String findCurrentEmployeeName() {
        requireAttendanceActor();
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement("""
                     SELECT full_name
                     FROM employees
                     WHERE employee_id = ? AND employee_code IS NOT NULL
                           AND username IS NOT NULL AND is_active = 1
                     """)) {
            statement.setLong(1, actorUserId);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    throw new IllegalStateException(
                            Localization.text(
                                    "Tài khoản hiện tại chưa được liên kết với nhân viên đang hoạt động."));
                }
                return resultSet.getString("full_name");
            }
        } catch (SQLException exception) {
            throw friendly(exception, "Không thể xác định nhân viên hiện tại.");
        }
    }

    @Override
    public ModuleRow clockOut() {
        requireAttendanceActor();
        return transaction(connection -> {
            LocalDateTime clockTime = LocalDateTime.now(java.time.ZoneId.of("Asia/Ho_Chi_Minh"))
                    .withSecond(0).withNano(0);
            try (PreparedStatement statement = connection.prepareStatement("""
                    SELECT sa.assignment_id, e.full_name, s.shift_name,
                           COALESCE(DATE_FORMAT(sa.check_in_at, '%Y-%m-%d %H:%i'), '')
                    FROM schedule_assignments sa
                    JOIN employees e ON e.employee_id = sa.employee_id
                    JOIN shifts s ON s.shift_id = sa.shift_id
                    WHERE sa.employee_id = ? AND sa.work_date = ?
                      AND sa.status <> 'CANCELLED' AND sa.has_attendance = TRUE
                      AND sa.check_in_at IS NOT NULL AND sa.check_out_at IS NULL
                    ORDER BY s.start_time LIMIT 1
                    """)) {
                statement.setLong(1, actorUserId);
                statement.setObject(2, clockTime.toLocalDate());
                try (ResultSet resultSet = statement.executeQuery()) {
                    if (!resultSet.next()) {
                        throw new IllegalArgumentException("Không tìm thấy ca đã chấm công vào để chấm công ra.");
                    }
                    long assignmentId = resultSet.getLong("assignment_id");
                    String employeeName = resultSet.getString("full_name");
                    String shiftName = resultSet.getString("shift_name");
                    String checkIn = resultSet.getString(4);
                    int affected = execute(connection, """
                            UPDATE schedule_assignments
                            SET check_out_at = ?, status = 'COMPLETED', attendance_note = 'Đã hoàn thành'
                            WHERE assignment_id = ? AND employee_id = ? AND has_attendance = TRUE
                              AND check_out_at IS NULL AND status <> 'CANCELLED'
                            """, update -> {
                        update.setObject(1, clockTime);
                        update.setLong(2, assignmentId);
                        update.setLong(3, actorUserId);
                    });
                    if (affected == 0) {
                        throw new IllegalArgumentException("Không tìm thấy ca đã chấm công vào để chấm công ra.");
                    }
                    String formatted = clockTime.format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
                    return row(assignmentId, List.of(employeeName, shiftName, checkIn, formatted, "Đã hoàn thành"));
                }
            }
        });
    }

    @Override
    public List<ModuleRow> findAll(String moduleId) {
        if (!"UC-03".equals(moduleId) || actorRole != UserRole.STAFF) {
            requireSalesAdministrationAccess(moduleId);
        }
        if ("UC-04".equals(moduleId)) {
            requireAttendanceActor();
        }
        return switch (moduleId) {
            case "UC-01" -> query(moduleId, """
                    SELECT e.employee_id, e.employee_code, e.full_name, COALESCE(e.phone, ''),
                           COALESCE(e.email, ''), COALESCE(e.username, 'Chưa có tài khoản'),
                           CASE r.role_code WHEN 'ADMIN' THEN 'Quản trị viên'
                                WHEN 'STAFF' THEN 'Nhân viên' ELSE 'Chưa có tài khoản' END,
                           CASE WHEN e.username IS NULL THEN 'Chưa có tài khoản'
                                WHEN e.is_active THEN 'Đang hoạt động' ELSE 'Ngừng hoạt động' END
                    FROM employees e
                    LEFT JOIN roles r ON r.role_id = e.role_id
                    WHERE e.employee_code IS NOT NULL
                    ORDER BY e.employee_id
                    """);
            case "UC-02" -> query(moduleId, """
                    SELECT a.availability_id, e.full_name, a.available_date, a.start_time, a.end_time,
                           COALESCE(a.note, '')
                    FROM employee_availabilities a
                    JOIN employees e ON e.employee_id = a.employee_id
                    """ + (actorRole == UserRole.STAFF
                            ? " WHERE e.employee_id = " + actorUserId + "\n"
                            : "") + """
                    ORDER BY a.available_date, a.start_time
                    """);
            case "UC-03" -> query(moduleId, """
                    SELECT a.assignment_id, a.work_date, s.shift_name, e.full_name,
                           CASE
                               WHEN a.status IN ('COMPLETED', 'CANCELLED')
                                    OR a.has_attendance = TRUE OR a.work_date < ?
                                   THEN 'Đã qua'
                               WHEN (a.status = 'CONFIRMED' OR (a.status = 'PLANNED' AND %s))
                                    AND ws.status = 'PUBLISHED'
                                    AND NOT EXISTS (
                                        SELECT 1
                                        FROM schedule_assignments pending
                                        WHERE pending.schedule_id = a.schedule_id
                                          AND pending.status = 'PLANNED'
                                          AND NOT (%s)
                                          AND pending.has_attendance = FALSE
                                          AND pending.work_date >= ?
                                    )
                                   THEN 'Đã xác nhận'
                               ELSE 'Chờ'
                           END,
                           COALESCE(%s, '')
                    FROM schedule_assignments a
                    JOIN employees e ON e.employee_id = a.employee_id
                    JOIN shifts s ON s.shift_id = a.shift_id
                    JOIN work_schedules ws ON ws.schedule_id = a.schedule_id
                    """.formatted(scheduleAcknowledged("a.note"),
                            scheduleAcknowledged("pending.note"), plainScheduleNote("a.note"))
                    + (actorRole == UserRole.STAFF
                            ? " WHERE e.employee_id = " + actorUserId + "\n"
                            : "") + """
                    ORDER BY a.work_date, s.start_time, e.full_name
                    """, statement -> {
                statement.setObject(1, VietnamDate.today());
                statement.setObject(2, VietnamDate.today());
            });
            case "UC-04" -> query(moduleId, """
                    SELECT a.assignment_id, e.full_name, s.shift_name,
                           COALESCE(DATE_FORMAT(a.check_in_at, '%Y-%m-%d %H:%i'), ''),
                           COALESCE(DATE_FORMAT(a.check_out_at, '%Y-%m-%d %H:%i'), ''),
                           COALESCE(a.attendance_note, '')
                    FROM schedule_assignments a
                    JOIN employees e ON e.employee_id = a.employee_id
                    JOIN shifts s ON s.shift_id = a.shift_id
                    WHERE a.has_attendance = TRUE
                    """ + (actorRole == UserRole.STAFF
                            ? " AND e.employee_id = " + actorUserId + "\n"
                            : "") + """
                    ORDER BY a.check_in_at DESC, a.assignment_id DESC
                    """);
            case "UC-05" -> query(moduleId, """
                    SELECT e.employee_id,
                           e.full_name,
                           'All time',
                           CONCAT(
                               SUM(CASE WHEN a.status = 'COMPLETED' THEN 1 ELSE 0 END),
                               '/',
                               COUNT(DISTINCT a.assignment_id),
                               ' ca (Phủ ',
                               COALESCE(ROUND(
                                   SUM(CASE WHEN a.status = 'COMPLETED' THEN 1 ELSE 0 END) * 100.0
                                   / NULLIF(COUNT(DISTINCT a.assignment_id), 0), 1
                               ), 0),
                               '%)'
                           ),
                           COALESCE(ROUND(SUM(
                               CASE WHEN a.check_in_at IS NOT NULL AND a.check_out_at IS NOT NULL
                                    THEN GREATEST(0, TIMESTAMPDIFF(MINUTE, a.check_in_at, a.check_out_at) - s.break_minutes) / 60.0
                                    ELSE 0 END), 2), 0),
                           CASE WHEN COUNT(DISTINCT a.assignment_id) = 0 THEN 'Chưa phân ca'
                                ELSE 'Đã tổng hợp từ chấm công' END
                    FROM employees e
                    LEFT JOIN schedule_assignments a ON a.employee_id = e.employee_id AND a.status <> 'CANCELLED'
                    LEFT JOIN shifts s ON s.shift_id = a.shift_id
                    WHERE e.employee_code IS NOT NULL
                    GROUP BY e.employee_id, e.full_name
                    ORDER BY e.full_name
                    """);
            case "UC-06" -> query(moduleId, """
                    SELECT a.assignment_id,
                           e.full_name,
                           CONCAT(s.shift_name, ' (', a.work_date, ')'),
                           CONCAT(TIME_FORMAT(s.start_time, '%H:%i'), ' - ', TIME_FORMAT(s.end_time, '%H:%i')),
                           CONCAT(
                               COALESCE(DATE_FORMAT(a.check_in_at, '%H:%i'), 'Chưa vào'),
                               ' - ',
                               COALESCE(DATE_FORMAT(a.check_out_at, '%H:%i'), 'Chưa ra')
                           ),
                           CASE
                               WHEN a.check_in_at IS NULL THEN 'Vắng mặt / Chưa chấm công'
                               WHEN TIME(a.check_in_at) > s.start_time
                                    THEN CONCAT('Đi muộn ', TIMESTAMPDIFF(MINUTE, s.start_time, TIME(a.check_in_at)), ' phút')
                               WHEN a.check_out_at IS NOT NULL AND TIME(a.check_out_at) < s.end_time
                                    THEN CONCAT('Về sớm ', TIMESTAMPDIFF(MINUTE, TIME(a.check_out_at), s.end_time), ' phút')
                               ELSE 'Đúng giờ'
                           END
                    FROM schedule_assignments a
                    JOIN employees e ON e.employee_id = a.employee_id
                    JOIN shifts s ON s.shift_id = a.shift_id
                    WHERE a.status <> 'CANCELLED'
                    ORDER BY a.work_date DESC, s.start_time ASC, e.full_name ASC
                    """);
           case "UC-07" -> query(moduleId, """
                    SELECT category_id, category_name, COALESCE(description, ''),
                           IF(is_active, 'ACTIVE', 'INACTIVE')
                    FROM product_categories ORDER BY category_id
                    """);
           case "UC-08" -> query(moduleId, """
                    SELECT p.product_id AS row_key,
                           p.product_code,
                           p.product_name,
                           c.category_name,
                           COALESCE(p.dosage_form, ''),
                           p.unit_name,
                           CAST(COALESCE(p.selling_price, 0) AS CHAR),
                           CASE WHEN p.requires_prescription = 1 THEN 'Yes' ELSE 'No' END,
                           CASE WHEN p.is_active = 1 THEN 'ACTIVE' ELSE 'INACTIVE' END,
                           COALESCE(GROUP_CONCAT(DISTINCT s.supplier_name ORDER BY s.supplier_name SEPARATOR ' | '), ''),
                           p.minimum_age_years,
                           COALESCE(GROUP_CONCAT(DISTINCT pi.ingredient_name
                               ORDER BY pi.ingredient_name SEPARATOR '; '), ''),
                           COALESCE(GROUP_CONCAT(DISTINCT CONCAT(s.supplier_code, '=', sp.purchase_price)
                               ORDER BY s.supplier_code SEPARATOR ';'), '')
                    FROM products p
                    JOIN product_categories c ON c.category_id = p.category_id
                    LEFT JOIN supplier_products sp ON sp.product_id = p.product_id
                    LEFT JOIN suppliers s ON s.supplier_id = sp.supplier_id
                    LEFT JOIN product_ingredients pi ON pi.product_id = p.product_id
                    GROUP BY p.product_id, p.product_code, p.product_name, c.category_name,
                             p.dosage_form, p.unit_name, p.selling_price, p.requires_prescription,
                             p.is_active, p.minimum_age_years
                    ORDER BY p.product_code
                    """);
            case "UC-09" -> query(moduleId, """
                    SELECT s.supplier_id, s.supplier_code, s.supplier_name, COALESCE(s.phone, ''),
                           COALESCE(s.email, ''), COALESCE(s.address, ''), IF(s.is_active, 'ACTIVE', 'INACTIVE'),
                           (SELECT COUNT(*) FROM supplier_products sp WHERE sp.supplier_id = s.supplier_id)
                    FROM suppliers s ORDER BY s.supplier_id
                    """);
            case "UC-10" -> findCategoryTrendReport(
                    LocalDate.now().withDayOfYear(1), LocalDate.now().plusDays(1),
                    SupplierCoveragePeriod.QUARTER);
            case "UC-11" -> findSupplierCoverageReport(
                    LocalDate.now().withDayOfYear(1), LocalDate.now().plusDays(1), SupplierCoveragePeriod.MONTH);
            case "UC-12" -> query(moduleId, """
                    SELECT gr.receipt_id, gr.receipt_code, s.supplier_name,
                           DATE_FORMAT(gr.received_at, '%Y-%m-%d'),
                           COUNT(DISTINCT gri.receipt_item_id) + COUNT(DISTINCT dri.draft_item_id),
                           CASE
                               WHEN gr.is_confirmed = 0 THEN 'Chưa xác nhận'
                               ELSE 'Đã xác nhận'
                           END
                    FROM goods_receipts gr
                    JOIN suppliers s ON s.supplier_id = gr.supplier_id
                    LEFT JOIN goods_receipt_items gri ON gri.receipt_id = gr.receipt_id
                    LEFT JOIN goods_receipt_draft_items dri ON dri.receipt_id = gr.receipt_id
                    WHERE gr.status = 'RECEIVED'
                    GROUP BY gr.receipt_id, gr.receipt_code, s.supplier_name, gr.received_at,
                             gr.status, gr.is_confirmed
                    ORDER BY gr.received_at DESC
                    """);
            case "UC-13" -> query(moduleId, """
                    SELECT location_id, location_code, location_name, COALESCE(description, ''),
                           IF(is_active, 'ACTIVE', 'INACTIVE')
                    FROM warehouse_locations ORDER BY location_code
                    """);
            case "UC-14" -> query(moduleId, """
                    SELECT st.stocktake_id, CONCAT('ST-', st.stocktake_id), wl.location_name,
                           st.stocktake_date, COALESCE(SUM(si.difference_quantity), 0),
                           CASE st.status
                               WHEN 'DRAFT' THEN 'Chưa xác nhận'
                               ELSE 'Đã xác nhận'
                           END
                    FROM stocktakes st
                    JOIN warehouse_locations wl ON wl.location_id = st.location_id
                    LEFT JOIN stocktake_items si ON si.stocktake_id = st.stocktake_id
                    WHERE st.status <> 'CANCELLED'
                    GROUP BY st.stocktake_id, wl.location_name, st.stocktake_date, st.status
                    ORDER BY st.stocktake_date DESC
                    """);
            case "UC-15" -> query(moduleId, """
                    SELECT im.movement_id, DATE_FORMAT(im.moved_at, '%Y-%m-%d %H:%i'),
                           CONCAT(p.product_name, ' / ', b.batch_code),
                           im.movement_type, CAST(im.quantity_delta AS CHAR),
                           COALESCE(im.note, ''),
                           COALESCE(DATE_FORMAT(b.expiry_date, '%Y-%m-%d'), '—'),
                           CONCAT(wl.location_code, ' · ', wl.location_name)
                    FROM inventory_movements im
                    JOIN inventory_batches b ON b.batch_id = im.batch_id
                    JOIN products p ON p.product_id = b.product_id
                    JOIN warehouse_locations wl ON wl.location_id = b.location_id
                    ORDER BY 2 DESC, 1
                    """);
            case "UC-16" -> query(moduleId, """
                    SELECT c.customer_id, c.customer_code, c.full_name, COALESCE(c.phone, ''),
                           COALESCE(c.email, ''),
                           COALESCE((SELECT GROUP_CONCAT(ca.allergen_name
                               ORDER BY ca.allergen_name SEPARATOR '\\n')
                               FROM customer_allergies ca WHERE ca.customer_id = c.customer_id), ''),
                           c.loyalty_points,
                           CASE
                               WHEN c.is_active = 0 AND c.is_blocked = 1 THEN 'ARCHIVED_BLOCKED'
                               WHEN c.is_active = 0 THEN 'ARCHIVED'
                               WHEN c.is_blocked = 1 THEN 'BLOCKED'
                               ELSE 'ACTIVE'
                           END,
                           COALESCE(c.block_reason, ''),
                           %s
                    FROM customers c ORDER BY c.customer_id
                    """.formatted(CUSTOMER_BIRTH_DATE_SQL));
            case "UC-17" -> query(moduleId, """
                    SELECT s.sale_id, s.sale_code, DATE_FORMAT(s.sold_at, '%Y-%m-%d %H:%i'),
                           COALESCE(c.full_name, 'Walk-in'), e.full_name,
                           s.total_amount, s.status
                    FROM sales s
                    LEFT JOIN customers c ON c.customer_id = s.customer_id
                    JOIN employees e ON e.employee_id = s.employee_id
                    ORDER BY s.sold_at DESC
                    """);
            case "UC-18" -> findPromotions();
            case "UC-19" -> findCompletedSalesByDay(null, null).stream()
                    .map(day -> row(day.start().toEpochDay(), List.of(
                            day.start().toString(),
                            Long.toString(day.totals().orderCount()),
                            day.totals().revenue().toPlainString(),
                            day.totals().discount().toPlainString(),
                            day.totals().averageOrderValue().toPlainString())))
                    .toList();
            default -> throw new IllegalArgumentException("Unknown feature module: " + moduleId);
        };
    }

    @Override
    public List<SalesReport.Row> findCompletedSalesByDay(
            LocalDate fromInclusive, LocalDate toExclusive) {
        requireAdministrator();
        boolean limited = fromInclusive != null && toExclusive != null;
        if (!limited && (fromInclusive != null || toExclusive != null)) {
            throw new IllegalArgumentException("Both report date boundaries are required.");
        }
        String sql = """
                SELECT DATE(sold_at), COUNT(*), SUM(total_amount), SUM(discount_amount)
                FROM sales
                WHERE status = 'COMPLETED'
                """ + (limited ? " AND sold_at >= ? AND sold_at < ? " : "") + """
                GROUP BY DATE(sold_at)
                ORDER BY DATE(sold_at)
                """;
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            if (limited) {
                statement.setObject(1, fromInclusive.atStartOfDay());
                statement.setObject(2, toExclusive.atStartOfDay());
            }
            try (ResultSet resultSet = statement.executeQuery()) {
                List<SalesReport.Row> rows = new ArrayList<>();
                while (resultSet.next()) {
                    LocalDate day = resultSet.getObject(1, LocalDate.class);
                    SalesReport.Totals totals = new SalesReport.Totals(resultSet.getLong(2),
                            resultSet.getBigDecimal(3), resultSet.getBigDecimal(4));
                    rows.add(new SalesReport.Row(day, totals));
                }
                return List.copyOf(rows);
            }
        } catch (SQLException exception) {
            throw new DataAccessException("Không thể tải báo cáo doanh thu.", exception);
        }
    }

    @Override
    public SalesReport.FilterOptions findSalesReportOptions() {
        requireAdministrator();
        try (Connection connection = DatabaseConnection.getConnection()) {
            return SalesReportDAO.findOptions(connection);
        } catch (SQLException exception) {
            throw new DataAccessException("Không thể tải bộ lọc báo cáo doanh thu.", exception);
        }
    }

    @Override
    public SalesReport.Rows findSalesReportRows(SalesReport.Filter filter) {
        requireAdministrator();
        try (Connection connection = DatabaseConnection.getConnection()) {
            return SalesReportDAO.findRows(connection, filter);
        } catch (SQLException exception) {
            throw new DataAccessException("Không thể tải báo cáo doanh thu.", exception);
        }
    }

    @Override
    public List<ModuleRow> findCustomerPurchaseHistory(UUID customerId) {
        long id = numericId(customerId);
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement("""
                     SELECT sale_id, sale_code, DATE_FORMAT(sold_at, '%d/%m/%Y %H:%i'),
                            CAST(total_amount AS CHAR), status
                     FROM sales
                     WHERE customer_id = ?
                     ORDER BY sold_at DESC, sale_id DESC
                     """)) {
            statement.setLong(1, id);
            try (ResultSet resultSet = statement.executeQuery()) {
                List<ModuleRow> history = new ArrayList<>();
                while (resultSet.next()) {
                    history.add(row(resultSet.getLong("sale_id"), List.of(
                            resultSet.getString("sale_code"),
                            resultSet.getString(3),
                            resultSet.getString(4),
                            resultSet.getString("status"))));
                }
                return List.copyOf(history);
            }
        } catch (SQLException exception) {
            throw new DataAccessException("Could not load customer purchase history.", exception);
        }
    }

    @Override
    public List<ModuleRow> findCustomerLoyaltyHistory(UUID customerId) {
        long id = numericId(customerId);
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement("""
                    SELECT sale_id, sale_code, DATE_FORMAT(sold_at, '%d/%m/%Y %H:%i'),
                           points_earned, points_redeemed
                    FROM sales
                    WHERE customer_id = ? AND status = 'COMPLETED'
                      AND (points_earned > 0 OR points_redeemed > 0)
                    ORDER BY sold_at DESC, sale_id DESC
                    """)) {
            statement.setLong(1, id);
            try (ResultSet resultSet = statement.executeQuery()) {
                List<ModuleRow> history = new ArrayList<>();
                while (resultSet.next()) {
                    long saleId = resultSet.getLong("sale_id");
                    String saleCode = resultSet.getString("sale_code");
                    String date = resultSet.getString(3);
                    long earned = resultSet.getLong("points_earned");
                    long redeemed = resultSet.getLong("points_redeemed");
                    if (earned > 0) {
                        history.add(new ModuleRow(loyaltyEventRowId(saleId, false),
                                List.of(saleCode, date, "Tích điểm", Long.toString(earned))));
                    }
                    if (redeemed > 0) {
                        history.add(new ModuleRow(loyaltyEventRowId(saleId, true),
                                List.of(saleCode, date, "Đổi điểm", Long.toString(-redeemed))));
                    }
                }
                return List.copyOf(history);
            }
        } catch (SQLException exception) {
            throw new DataAccessException("Không thể tải lịch sử điểm của khách hàng.", exception);
        }
    }

    @Override
    public List<ModuleRow> findCustomersAvailableForSale() {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement("""
                     SELECT c.customer_id, c.full_name, COALESCE(c.phone, '') AS phone,
                            COALESCE(c.email, '') AS email,
                            COALESCE((SELECT GROUP_CONCAT(ca.allergen_name
                                ORDER BY ca.allergen_name SEPARATOR '\\n')
                                FROM customer_allergies ca WHERE ca.customer_id = c.customer_id), '') AS allergies,
                            c.loyalty_points,
                            %s AS date_of_birth
                     FROM customers c
                     WHERE c.is_active = 1 AND c.is_blocked = 0
                     ORDER BY c.full_name, c.customer_id
                     """.formatted(CUSTOMER_BIRTH_DATE_SQL));
             ResultSet resultSet = statement.executeQuery()) {
            List<ModuleRow> customers = new ArrayList<>();
            while (resultSet.next()) {
                customers.add(row(resultSet.getLong("customer_id"), List.of(
                        resultSet.getString("full_name"),
                        resultSet.getString("phone"),
                        resultSet.getString("email"),
                        resultSet.getString("allergies"),
                        Long.toString(resultSet.getLong("loyalty_points")),
                        resultSet.getString("date_of_birth"))));
            }
            return List.copyOf(customers);
        } catch (SQLException exception) {
            throw new DataAccessException("Could not load customers available for sale.", exception);
        }
    }

    @Override
    public ModuleRow createCustomerFromSale(List<String> values) {
        requireSize("Sales customer", values, 5);
        List<String> customerValues = List.of(
                "", values.get(0), values.get(1), values.get(2), values.get(3),
                "0", "ACTIVE", "", values.get(4));
        ModuleRow customer = createCustomer(customerValues);
        return row(customer.id().getLeastSignificantBits(), List.of(
                values.get(0), values.get(1), values.get(2), values.get(3), "0", customer.values().get(8)));
    }

    @Override
    public ModuleRow updateCustomerFromSale(UUID customerId, List<String> values) {
        requireSize("Sales customer", values, 5);
        long id = numericId(customerId);
        CustomerBirthDate birthDate = validateCustomerDetails(List.of(
                "", values.get(0), values.get(1), values.get(2), values.get(3),
                "0", "ACTIVE", "", values.get(4)));
        List<CustomerAllergy> allergies = parseCustomerAllergies(values.get(3));
        return transaction(connection -> {
            try (PreparedStatement statement = connection.prepareStatement("""
                    UPDATE customers
                    SET full_name = ?, phone = ?, email = ?, date_of_birth = ?,
                        date_of_birth_year = ?, date_of_birth_month = ?
                    WHERE customer_id = ? AND is_active = 1 AND is_blocked = 0
                    """)) {
                statement.setString(1, values.get(0).trim());
                statement.setString(2, blankToNull(values.get(1)));
                statement.setString(3, blankToNull(values.get(2)));
                bindCustomerBirthDate(statement, 4, birthDate);
                statement.setLong(7, id);
                if (statement.executeUpdate() != 1) {
                    throw new IllegalStateException("Khách hàng không còn đủ điều kiện cập nhật tại quầy.");
                }
            }
            replaceAllergies(connection, id, allergies);
            long points;
            try (PreparedStatement statement = connection.prepareStatement(
                    "SELECT loyalty_points FROM customers WHERE customer_id = ?")) {
                statement.setLong(1, id);
                try (ResultSet resultSet = statement.executeQuery()) {
                    if (!resultSet.next()) {
                        throw new IllegalStateException("Không tìm thấy hồ sơ khách hàng.");
                    }
                    points = resultSet.getLong(1);
                }
            }
            return row(id, List.of(
                    values.get(0), values.get(1), values.get(2), values.get(3),
                    Long.toString(points), birthDate.format()));
        });
    }

    @Override
    public List<SaleProduct> findSaleProducts() {
        return salesCheckoutDAO.findSaleProducts();
    }

    @Override
    public List<SaleStockShortage> previewSaleStock(List<SaleLineRequest> lines) {
        return salesCheckoutDAO.previewSaleStock(lines);
    }

    @Override
    public SaleStockPreview previewSalePicking(List<SaleLineRequest> lines) {
        return salesCheckoutDAO.previewSalePicking(lines);
    }

    @Override
    public List<SaleAllergyWarning> findSaleAllergyWarnings(
            Optional<UUID> customerId, List<UUID> productIds) {
        return salesCheckoutDAO.findAllergyWarnings(customerId, productIds);
    }

    @Override
    public SaleReceipt completeSale(long authenticatedUserId, SaleOrderRequest request) {
        return salesCheckoutDAO.completeSale(authenticatedUserId, request);
    }

    @Override
    public SalePendingOrder createPendingSale(long authenticatedUserId, SaleOrderRequest request) {
        return salesCheckoutDAO.createPendingSale(authenticatedUserId, request);
    }

    @Override
    public SalePendingOrder updatePendingSale(
            long authenticatedUserId, UUID saleId, long revision, SaleOrderRequest request) {
        return salesCheckoutDAO.updatePendingSale(authenticatedUserId, saleId, revision, request);
    }

    @Override
    public SalePendingOrder findPendingSale(UUID saleId) {
        return salesCheckoutDAO.findPendingSale(saleId);
    }

    @Override
    public SaleQuote quotePendingSale(
            long authenticatedUserId, UUID saleId, long revision, SaleOrderRequest request) {
        return salesCheckoutDAO.quotePendingSale(authenticatedUserId, saleId, revision, request);
    }

    @Override
    public SaleReceipt completePendingSale(
            long authenticatedUserId, UUID saleId, long revision, SaleOrderRequest request, SaleQuote acceptedQuote) {
        return salesCheckoutDAO.completePendingSale(authenticatedUserId, saleId, revision, request, acceptedQuote);
    }

    @Override
    public void cancelPendingSale(long authenticatedUserId, UUID saleId, long revision) {
        salesCheckoutDAO.cancelPendingSale(authenticatedUserId, saleId, revision);
    }

    @Override
    public List<ModuleRow> findSaleDetails(UUID saleId) {
        return salesCheckoutDAO.findSaleDetails(saleId);
    }

    @Override
    public List<SupplierOption> findInventorySuppliers() {
        requireInventoryActor();
        return queryOptions(
                "SELECT supplier_id, supplier_code, supplier_name FROM suppliers "
                        + "WHERE is_active = 1 ORDER BY supplier_name",
                resultSet -> new SupplierOption(
                        resultSet.getLong("supplier_id"),
                        resultSet.getString("supplier_code"),
                        resultSet.getString("supplier_name")));
    }

    @Override
    public List<ProductOption> findInventoryProducts() {
        requireInventoryActor();
        return queryOptions(
                "SELECT product_id, product_code, product_name, unit_name FROM products "
                        + "WHERE is_active = 1 ORDER BY product_name, product_code",
                resultSet -> new ProductOption(
                        resultSet.getLong("product_id"),
                        resultSet.getString("product_code"),
                        resultSet.getString("product_name"),
                        resultSet.getString("unit_name")));
    }

    @Override
    public List<LocationOption> findInventoryLocations() {
        requireInventoryActor();
        return queryOptions(
                "SELECT location_id, location_code, location_name FROM warehouse_locations "
                        + "WHERE is_active = 1 ORDER BY location_code",
                resultSet -> new LocationOption(
                        resultSet.getLong("location_id"),
                        resultSet.getString("location_code"),
                        resultSet.getString("location_name")));
    }

    @Override
    public List<BatchOption> findInventoryBatches(Long locationId) {
        requireInventoryActor();
        String sql = """
                SELECT b.batch_id, p.product_id, b.location_id, p.product_code, p.product_name,
                       b.batch_code, b.expiry_date, b.quantity_on_hand,
                       wl.location_code, wl.location_name
                FROM inventory_batches b
                JOIN products p ON p.product_id = b.product_id
                JOIN warehouse_locations wl ON wl.location_id = b.location_id
                """ + (locationId == null ? "" : "WHERE b.location_id = ? ")
                + "ORDER BY p.product_code, b.expiry_date, b.batch_code";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            if (locationId != null) {
                statement.setLong(1, locationId);
            }
            try (ResultSet resultSet = statement.executeQuery()) {
                List<BatchOption> batches = new ArrayList<>();
                while (resultSet.next()) {
                    java.sql.Date expiry = resultSet.getDate("expiry_date");
                    batches.add(new BatchOption(
                            resultSet.getLong("batch_id"),
                            resultSet.getLong("product_id"),
                            resultSet.getLong("location_id"),
                            resultSet.getString("product_code"),
                            resultSet.getString("product_name"),
                            resultSet.getString("batch_code"),
                            expiry == null ? null : expiry.toLocalDate(),
                            resultSet.getBigDecimal("quantity_on_hand"),
                            resultSet.getString("location_code"),
                            resultSet.getString("location_name")));
                }
                return List.copyOf(batches);
            }
        } catch (SQLException exception) {
            throw new DataAccessException("Could not load inventory batches.", exception);
        }
    }

    @Override
    public List<ReceiptDetail> findGoodsReceiptDetails(UUID receiptId) {
        requireInventoryActor();
        long id = numericId(receiptId);
        try (Connection connection = DatabaseConnection.getConnection()) {
            boolean confirmed;
            try (PreparedStatement statement = connection.prepareStatement(
                    "SELECT is_confirmed FROM goods_receipts WHERE receipt_id = ?")) {
                statement.setLong(1, id);
                try (ResultSet resultSet = statement.executeQuery()) {
                    if (!resultSet.next()) {
                        throw new IllegalArgumentException("Không tìm thấy phiếu nhập đã chọn.");
                    }
                    confirmed = resultSet.getBoolean("is_confirmed");
                }
            }
            String sql = confirmed ? """
                    SELECT p.product_code, p.product_name, p.unit_name,
                           b.batch_code, b.expiry_date, gri.quantity, gri.unit_cost,
                           wl.location_code, wl.location_name
                    FROM goods_receipt_items gri
                    JOIN inventory_batches b ON b.batch_id = gri.batch_id
                    JOIN products p ON p.product_id = b.product_id
                    JOIN warehouse_locations wl ON wl.location_id = b.location_id
                    WHERE gri.receipt_id = ?
                    ORDER BY p.product_code, b.expiry_date, b.batch_code
                    """ : """
                    SELECT p.product_code, p.product_name, p.unit_name,
                           dri.batch_code, dri.expiry_date, dri.quantity, dri.unit_cost,
                           wl.location_code, wl.location_name
                    FROM goods_receipt_draft_items dri
                    JOIN products p ON p.product_id = dri.product_id
                    JOIN warehouse_locations wl ON wl.location_id = dri.location_id
                    WHERE dri.receipt_id = ?
                    ORDER BY p.product_code, dri.expiry_date, dri.batch_code
                    """;
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setLong(1, id);
                try (ResultSet resultSet = statement.executeQuery()) {
                    List<ReceiptDetail> details = new ArrayList<>();
                    while (resultSet.next()) {
                        java.sql.Date expiry = resultSet.getDate("expiry_date");
                        details.add(new ReceiptDetail(
                                resultSet.getString("product_code"),
                                resultSet.getString("product_name"),
                                resultSet.getString("unit_name"),
                                resultSet.getString("batch_code"),
                                expiry == null ? null : expiry.toLocalDate(),
                                resultSet.getBigDecimal("quantity"),
                                resultSet.getBigDecimal("unit_cost"),
                                resultSet.getString("location_code"),
                                resultSet.getString("location_name")));
                    }
                    return List.copyOf(details);
                }
            }
        } catch (SQLException exception) {
            throw new DataAccessException("Could not load goods receipt details.", exception);
        }
    }

    @Override
    public ReceiptDraft findGoodsReceiptDraft(UUID receiptId) {
        requireInventoryActor();
        long id = numericId(receiptId);
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement("""
                     SELECT supplier_id, received_at, note, is_confirmed, status
                     FROM goods_receipts
                     WHERE receipt_id = ?
                     """)) {
            statement.setLong(1, id);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    throw new IllegalArgumentException("Không tìm thấy phiếu nhập đã chọn.");
                }
                if (resultSet.getBoolean("is_confirmed")
                        || !"RECEIVED".equals(resultSet.getString("status"))) {
                    throw new IllegalArgumentException("Phiếu đã xác nhận hoặc đã hủy.");
                }
                java.sql.Timestamp receivedAt = resultSet.getTimestamp("received_at");
                long supplierId = resultSet.getLong("supplier_id");
                String note = resultSet.getString("note");
                List<ReceiptLine> lines = new ArrayList<>();
                try (PreparedStatement lineStatement = connection.prepareStatement("""
                        SELECT product_id, location_id, batch_code, expiry_date, quantity, unit_cost
                        FROM goods_receipt_draft_items
                        WHERE receipt_id = ?
                        ORDER BY draft_item_id
                        """)) {
                    lineStatement.setLong(1, id);
                    try (ResultSet lineResult = lineStatement.executeQuery()) {
                        while (lineResult.next()) {
                            java.sql.Date expiry = lineResult.getDate("expiry_date");
                            lines.add(new ReceiptLine(
                                    lineResult.getLong("product_id"),
                                    lineResult.getLong("location_id"),
                                    lineResult.getString("batch_code"),
                                    expiry == null ? null : expiry.toLocalDate(),
                                    lineResult.getBigDecimal("quantity"),
                                    lineResult.getBigDecimal("unit_cost")));
                        }
                    }
                }
                return new ReceiptDraft(
                        supplierId, receivedAt.toLocalDateTime().toLocalDate(), note, lines);
            }
        } catch (SQLException exception) {
            throw new DataAccessException("Could not load the goods receipt draft.", exception);
        }
    }

    @Override
    public StocktakeDetails findStocktakeDetails(UUID stocktakeId) {
        requireInventoryActor();
        long id = numericId(stocktakeId);
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement("""
                     SELECT st.note, sti.stocktake_item_id, p.product_code, p.product_name, p.unit_name,
                            b.batch_code, b.expiry_date,
                            sti.expected_quantity, sti.counted_quantity, sti.difference_quantity,
                            wl.location_code, wl.location_name
                     FROM stocktakes st
                     LEFT JOIN stocktake_items sti ON sti.stocktake_id = st.stocktake_id
                     LEFT JOIN inventory_batches b ON b.batch_id = sti.batch_id
                     LEFT JOIN products p ON p.product_id = b.product_id
                     LEFT JOIN warehouse_locations wl ON wl.location_id = b.location_id
                     WHERE st.stocktake_id = ?
                     ORDER BY p.product_code, b.expiry_date, b.batch_code
                     """)) {
            statement.setLong(1, id);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    throw new IllegalArgumentException("Không tìm thấy phiên kiểm kê đã chọn.");
                }
                String note = resultSet.getString("note");
                if (resultSet.getObject("stocktake_item_id") == null) {
                    return new StocktakeDetails(note, List.of());
                }
                List<StocktakeDetail> items = new ArrayList<>();
                do {
                    java.sql.Date expiry = resultSet.getDate("expiry_date");
                    items.add(new StocktakeDetail(
                            resultSet.getString("product_code"),
                            resultSet.getString("product_name"),
                            resultSet.getString("unit_name"),
                            resultSet.getString("batch_code"),
                            expiry == null ? null : expiry.toLocalDate(),
                            resultSet.getBigDecimal("expected_quantity"),
                            resultSet.getBigDecimal("counted_quantity"),
                            resultSet.getBigDecimal("difference_quantity"),
                            resultSet.getString("location_code"),
                            resultSet.getString("location_name")));
                } while (resultSet.next());
                return new StocktakeDetails(note, items);
            }
        } catch (SQLException exception) {
            throw new DataAccessException("Could not load stocktake details.", exception);
        }
    }

    @Override
    public StocktakeDraft findStocktakeDraft(UUID stocktakeId) {
        requireInventoryActor();
        long id = numericId(stocktakeId);
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement("""
                     SELECT location_id, stocktake_date, note, status
                     FROM stocktakes
                     WHERE stocktake_id = ?
                     """)) {
            statement.setLong(1, id);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    throw new IllegalArgumentException("Không tìm thấy phiên kiểm kê đã chọn.");
                }
                if (!"DRAFT".equals(resultSet.getString("status"))) {
                    throw new IllegalArgumentException("Phiên kiểm kê đã xác nhận nên không thể chỉnh sửa.");
                }
                long locationId = resultSet.getLong("location_id");
                LocalDate stocktakeDate = resultSet.getDate("stocktake_date").toLocalDate();
                String note = resultSet.getString("note");
                List<StocktakeCount> counts = new ArrayList<>();
                try (PreparedStatement countStatement = connection.prepareStatement("""
                        SELECT batch_id, counted_quantity
                        FROM stocktake_items
                        WHERE stocktake_id = ?
                        ORDER BY batch_id
                        """)) {
                    countStatement.setLong(1, id);
                    try (ResultSet countResult = countStatement.executeQuery()) {
                        while (countResult.next()) {
                            counts.add(new StocktakeCount(
                                    countResult.getLong("batch_id"),
                                    countResult.getBigDecimal("counted_quantity")));
                        }
                    }
                }
                return new StocktakeDraft(locationId, stocktakeDate, note, counts);
            }
        } catch (SQLException exception) {
            throw new DataAccessException("Could not load the stocktake draft.", exception);
        }
    }

    @Override
    public ModuleRow createGoodsReceiptDraft(long authenticatedUserId, ReceiptRequest request) {
        requireInventoryActor(authenticatedUserId);
        validateReceiptRequest(authenticatedUserId, request);
        return transaction(connection -> {
            requireActiveRecord(connection,
                    "SELECT is_active FROM suppliers WHERE supplier_id = ?", request.supplierId(),
                    "Nhà cung cấp đã chọn không còn hoạt động.");
            for (ReceiptLine line : request.lines()) {
                requireActiveRecord(connection,
                        "SELECT is_active FROM products WHERE product_id = ?", line.productId(),
                        "Sản phẩm đã chọn không còn hoạt động.");
                requireActiveRecord(connection,
                        "SELECT is_active FROM warehouse_locations WHERE location_id = ?", line.locationId(),
                        "Vị trí kho đã chọn không còn hoạt động.");
            }
            String receiptCode = "PN-" + LocalDate.now().toString().replace("-", "")
                    + "-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase(Locale.ROOT);
            long receiptId = insert(connection, """
                    INSERT INTO goods_receipts
                        (receipt_code, supplier_id, received_by, received_at, status, note, is_confirmed)
                    VALUES (?, ?, ?, ?, 'RECEIVED', ?, 0)
                    """, statement -> {
                statement.setString(1, receiptCode);
                statement.setLong(2, request.supplierId());
                statement.setLong(3, authenticatedUserId);
                statement.setTimestamp(4, Timestamp.valueOf(request.receivedDate().atStartOfDay()));
                setNullableString(statement, 5, request.note());
            });
            replaceReceiptDraftLines(connection, receiptId, request.lines());
            String supplierName = resolveName(connection,
                    "SELECT supplier_name FROM suppliers WHERE supplier_id = ?", request.supplierId());
            return row(receiptId, List.of(receiptCode, supplierName,
                    request.receivedDate().toString(), request.lines().size() + " mặt hàng", "Chưa xác nhận"));
        });
    }

    @Override
    public ModuleRow updateGoodsReceiptDraft(
            long authenticatedUserId, UUID receiptId, ReceiptRequest request) {
        requireInventoryActor(authenticatedUserId);
        validateReceiptRequest(authenticatedUserId, request);
        long id = numericId(receiptId);
        return transaction(connection -> {
            requireEditableReceiptDraft(connection, id);
            requireActiveRecord(connection,
                    "SELECT is_active FROM suppliers WHERE supplier_id = ?", request.supplierId(),
                    "Nhà cung cấp đã chọn không còn hoạt động.");
            for (ReceiptLine line : request.lines()) {
                requireActiveRecord(connection,
                        "SELECT is_active FROM products WHERE product_id = ?", line.productId(),
                        "Sản phẩm đã chọn không còn hoạt động.");
                requireActiveRecord(connection,
                        "SELECT is_active FROM warehouse_locations WHERE location_id = ?", line.locationId(),
                        "Vị trí kho đã chọn không còn hoạt động.");
            }
            execute(connection, """
                    UPDATE goods_receipts
                    SET supplier_id = ?, received_at = ?, note = ?
                    WHERE receipt_id = ? AND is_confirmed = 0 AND status = 'RECEIVED'
                    """, statement -> {
                statement.setLong(1, request.supplierId());
                statement.setTimestamp(2, Timestamp.valueOf(request.receivedDate().atStartOfDay()));
                setNullableString(statement, 3, request.note());
                statement.setLong(4, id);
            });
            execute(connection, "DELETE FROM goods_receipt_draft_items WHERE receipt_id = ?",
                    statement -> statement.setLong(1, id));
            replaceReceiptDraftLines(connection, id, request.lines());
            String receiptCode = resolveName(connection,
                    "SELECT receipt_code FROM goods_receipts WHERE receipt_id = ?", id);
            String supplierName = resolveName(connection,
                    "SELECT supplier_name FROM suppliers WHERE supplier_id = ?", request.supplierId());
            return row(id, List.of(receiptCode, supplierName, request.receivedDate().toString(),
                    request.lines().size() + " mặt hàng", "Chưa xác nhận"));
        });
    }

    @Override
    public void cancelGoodsReceiptDraft(long authenticatedUserId, UUID receiptId) {
        if (authenticatedUserId < 1) {
            throw new IllegalArgumentException("A valid authenticated user is required.");
        }
        requireInventoryActor(authenticatedUserId);
        long id = numericId(receiptId);
        transaction(connection -> {
            requireEditableReceiptDraft(connection, id);
            execute(connection, "DELETE FROM goods_receipt_draft_items WHERE receipt_id = ?",
                    statement -> statement.setLong(1, id));
            execute(connection, """
                    DELETE FROM goods_receipts
                    WHERE receipt_id = ? AND is_confirmed = 0 AND status = 'RECEIVED'
                    """, statement -> statement.setLong(1, id));
            return null;
        });
    }

    @Override
    public ModuleRow confirmGoodsReceipt(long authenticatedUserId, UUID receiptId) {
        if (authenticatedUserId < 1) {
            throw new IllegalArgumentException("A valid authenticated user is required.");
        }
        requireInventoryAdministrator(authenticatedUserId);
        long id = numericId(receiptId);
        return transaction(connection -> {
            String receiptCode;
            long supplierId;
            LocalDate receivedDate;
            try (PreparedStatement statement = connection.prepareStatement("""
                    SELECT receipt_code, supplier_id, received_at, status, is_confirmed
                    FROM goods_receipts
                    WHERE receipt_id = ?
                    FOR UPDATE
                    """)) {
                statement.setLong(1, id);
                try (ResultSet resultSet = statement.executeQuery()) {
                    if (!resultSet.next()) {
                        throw new IllegalArgumentException("Không tìm thấy phiếu nhập đã chọn.");
                    }
                    if (resultSet.getBoolean("is_confirmed")
                            || !"RECEIVED".equals(resultSet.getString("status"))) {
                        throw new IllegalArgumentException("Phiếu đã xác nhận hoặc đã hủy.");
                    }
                    receiptCode = resultSet.getString("receipt_code");
                    supplierId = resultSet.getLong("supplier_id");
                    receivedDate = resultSet.getTimestamp("received_at").toLocalDateTime().toLocalDate();
                }
            }
            requireActiveRecord(connection,
                    "SELECT is_active FROM suppliers WHERE supplier_id = ?", supplierId,
                    "Nhà cung cấp của phiếu không còn hoạt động.");
            List<ReceiptLine> lines = new ArrayList<>();
            try (PreparedStatement statement = connection.prepareStatement("""
                    SELECT product_id, location_id, batch_code, expiry_date, quantity, unit_cost
                    FROM goods_receipt_draft_items
                    WHERE receipt_id = ?
                    ORDER BY draft_item_id
                    FOR UPDATE
                    """)) {
                statement.setLong(1, id);
                try (ResultSet resultSet = statement.executeQuery()) {
                    while (resultSet.next()) {
                        java.sql.Date expiry = resultSet.getDate("expiry_date");
                        lines.add(new ReceiptLine(
                                resultSet.getLong("product_id"),
                                resultSet.getLong("location_id"),
                                resultSet.getString("batch_code"),
                                expiry == null ? null : expiry.toLocalDate(),
                                resultSet.getBigDecimal("quantity"),
                                resultSet.getBigDecimal("unit_cost")));
                    }
                }
            }
            if (lines.isEmpty()) {
                throw new IllegalArgumentException("Phiếu nhập không có mặt hàng để xác nhận.");
            }
            for (ReceiptLine line : lines) {
                requireActiveRecord(connection,
                        "SELECT is_active FROM products WHERE product_id = ?", line.productId(),
                        "Sản phẩm trong phiếu không còn hoạt động.");
                requireActiveRecord(connection,
                        "SELECT is_active FROM warehouse_locations WHERE location_id = ?", line.locationId(),
                        "Vị trí kho trong phiếu không còn hoạt động.");
                long batchId = addReceivedQuantity(connection, line);
                insert(connection, """
                        INSERT INTO goods_receipt_items (receipt_id, batch_id, quantity, unit_cost)
                        VALUES (?, ?, ?, ?)
                        """, statement -> {
                    statement.setLong(1, id);
                    statement.setLong(2, batchId);
                    statement.setBigDecimal(3, line.quantity());
                    statement.setBigDecimal(4, line.unitCost());
                });
                insertInventoryMovement(connection, batchId, "RECEIPT", line.quantity(),
                        "GOODS_RECEIPT", id, receivedDate, authenticatedUserId,
                        "Nhập hàng " + receiptCode);
            }
            execute(connection, "DELETE FROM goods_receipt_draft_items WHERE receipt_id = ?",
                    statement -> statement.setLong(1, id));
            execute(connection, """
                    UPDATE goods_receipts SET is_confirmed = 1
                    WHERE receipt_id = ? AND is_confirmed = 0 AND status = 'RECEIVED'
                    """, statement -> statement.setLong(1, id));
            String supplierName = resolveName(connection,
                    "SELECT supplier_name FROM suppliers WHERE supplier_id = ?", supplierId);
            return row(id, List.of(receiptCode, supplierName, receivedDate.toString(),
                    lines.size() + " mặt hàng", "Đã xác nhận"));
        });
    }

    @Override
    public ModuleRow createStocktakeDraft(long authenticatedUserId, StocktakeRequest request) {
        requireInventoryActor(authenticatedUserId);
        validateStocktakeRequest(authenticatedUserId, request);
        return transaction(connection -> {
            requireActiveRecord(connection,
                    "SELECT is_active FROM warehouse_locations WHERE location_id = ?", request.locationId(),
                    "Vị trí kho đã chọn không còn hoạt động.");
            String locationName = resolveName(connection,
                    "SELECT location_name FROM warehouse_locations WHERE location_id = ?", request.locationId());
            Map<Long, BigDecimal> currentQuantities = lockLocationQuantities(connection, request.locationId());
            validateStocktakeBatches(currentQuantities, request.counts());
            long stocktakeId = insert(connection, """
                    INSERT INTO stocktakes (location_id, stocktake_date, status, created_by, note)
                    VALUES (?, ?, 'DRAFT', ?, ?)
                    """, statement -> {
                statement.setLong(1, request.locationId());
                statement.setDate(2, java.sql.Date.valueOf(request.stocktakeDate()));
                statement.setLong(3, authenticatedUserId);
                setNullableString(statement, 4, request.note());
            });
            BigDecimal totalVariance = insertStocktakeItems(
                    connection, stocktakeId, request.counts(), currentQuantities);
            return row(stocktakeId, List.of("KK-" + stocktakeId, locationName,
                    request.stocktakeDate().toString(), formatVariance(totalVariance), "Chưa xác nhận"));
        });
    }

    @Override
    public ModuleRow updateStocktakeDraft(
            long authenticatedUserId, UUID stocktakeId, StocktakeRequest request) {
        requireInventoryActor(authenticatedUserId);
        validateStocktakeRequest(authenticatedUserId, request);
        long id = numericId(stocktakeId);
        return transaction(connection -> {
            requireEditableStocktake(connection, id);
            requireActiveRecord(connection,
                    "SELECT is_active FROM warehouse_locations WHERE location_id = ?", request.locationId(),
                    "Vị trí kho đã chọn không còn hoạt động.");
            Map<Long, BigDecimal> currentQuantities = lockLocationQuantities(connection, request.locationId());
            validateStocktakeBatches(currentQuantities, request.counts());
            execute(connection, """
                    UPDATE stocktakes
                    SET location_id = ?, stocktake_date = ?, note = ?
                    WHERE stocktake_id = ? AND status = 'DRAFT'
                    """, statement -> {
                statement.setLong(1, request.locationId());
                statement.setDate(2, java.sql.Date.valueOf(request.stocktakeDate()));
                setNullableString(statement, 3, request.note());
                statement.setLong(4, id);
            });
            execute(connection, "DELETE FROM stocktake_items WHERE stocktake_id = ?",
                    statement -> statement.setLong(1, id));
            BigDecimal totalVariance = insertStocktakeItems(connection, id, request.counts(), currentQuantities);
            String locationName = resolveName(connection,
                    "SELECT location_name FROM warehouse_locations WHERE location_id = ?", request.locationId());
            return row(id, List.of("KK-" + id, locationName,
                    request.stocktakeDate().toString(), formatVariance(totalVariance), "Chưa xác nhận"));
        });
    }

    @Override
    public void cancelStocktakeDraft(long authenticatedUserId, UUID stocktakeId) {
        if (authenticatedUserId < 1) {
            throw new IllegalArgumentException("A valid authenticated user is required.");
        }
        requireInventoryActor(authenticatedUserId);
        long id = numericId(stocktakeId);
        transaction(connection -> {
            requireEditableStocktake(connection, id);
            execute(connection, "DELETE FROM stocktake_items WHERE stocktake_id = ?",
                    statement -> statement.setLong(1, id));
            execute(connection,
                    "DELETE FROM stocktakes WHERE stocktake_id = ? AND status = 'DRAFT'",
                    statement -> statement.setLong(1, id));
            return null;
        });
    }

    @Override
    public ModuleRow confirmStocktake(long authenticatedUserId, UUID stocktakeId) {
        if (authenticatedUserId < 1) {
            throw new IllegalArgumentException("A valid authenticated user is required.");
        }
        requireInventoryAdministrator(authenticatedUserId);
        long id = numericId(stocktakeId);
        return transaction(connection -> {
            long locationId;
            LocalDate stocktakeDate;
            try (PreparedStatement statement = connection.prepareStatement("""
                SELECT location_id, stocktake_date, status
                FROM stocktakes
                WHERE stocktake_id = ?
                FOR UPDATE
                """)) {
            statement.setLong(1, id);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    throw new IllegalArgumentException("Không tìm thấy phiên kiểm kê đã chọn.");
                }
                if (!"DRAFT".equals(resultSet.getString("status"))) {
                    throw new IllegalArgumentException("Phiên kiểm kê đã xác nhận hoặc đã hủy.");
                }
                locationId = resultSet.getLong("location_id");
                stocktakeDate = resultSet.getDate("stocktake_date").toLocalDate();
            }
            }
            requireActiveRecord(connection,
                "SELECT is_active FROM warehouse_locations WHERE location_id = ?", locationId,
                "Vị trí kho của phiên kiểm kê không còn hoạt động.");
            Map<Long, BigDecimal> currentQuantities = lockLocationQuantities(connection, locationId);
            List<StocktakeEntry> entries = findStocktakeEntries(connection, id);
            if (entries.isEmpty()) {
            throw new IllegalArgumentException("Phiên kiểm kê chưa có số liệu để xác nhận.");
            }
            Set<Long> storedBatchIds = entries.stream()
                .map(StocktakeEntry::batchId)
                .collect(Collectors.toSet());
            if (!storedBatchIds.equals(currentQuantities.keySet())
                || entries.stream().anyMatch(entry -> entry.expected().compareTo(
                        currentQuantities.get(entry.batchId())) != 0)) {
            throw new IllegalArgumentException(
                    "Tồn kho đã thay đổi sau khi lập phiên. Hãy sửa lại phiên rồi xác nhận lại.");
            }
            BigDecimal totalVariance = BigDecimal.ZERO;
            for (StocktakeEntry entry : entries) {
            totalVariance = totalVariance.add(entry.difference());
            if (entry.difference().signum() != 0) {
                execute(connection, """
                        UPDATE inventory_batches SET quantity_on_hand = ?
                        WHERE batch_id = ? AND location_id = ?
                        """, statement -> {
                    statement.setBigDecimal(1, entry.counted());
                    statement.setLong(2, entry.batchId());
                    statement.setLong(3, locationId);
                });
                insertInventoryMovement(connection, entry.batchId(), "ADJUSTMENT", entry.difference(),
                        "STOCKTAKE", id, stocktakeDate, authenticatedUserId,
                        "Điều chỉnh từ phiên KK-" + id);
            }
            }
            execute(connection, "UPDATE stocktakes SET status = 'COMPLETED' WHERE stocktake_id = ?",
                statement -> statement.setLong(1, id));
            String locationName = resolveName(connection,
                "SELECT location_name FROM warehouse_locations WHERE location_id = ?", locationId);
            return row(id, List.of("KK-" + id, locationName, stocktakeDate.toString(),
                formatVariance(totalVariance), "Đã xác nhận"));
        });
    }

    @Override
    public void recordInventoryLoss(
            long authenticatedUserId, long batchId, LossType lossType, BigDecimal quantity, String note) {
        requireInventoryActor(authenticatedUserId);
        if (note != null && note.length() > 255) {
            throw new IllegalArgumentException("Ghi chú điều chỉnh không được vượt quá 255 ký tự.");
        }
        if (authenticatedUserId < 1 || batchId < 1 || lossType == null
                || !isValidQuantity(quantity) || quantity.signum() <= 0) {
            throw new IllegalArgumentException("Chọn lô hợp lệ và nhập số lượng hủy lớn hơn 0.");
        }
        requireInventoryAdministrator(authenticatedUserId);
        transaction(connection -> {
            BigDecimal available;
            LocalDate expiryDate;
            try (PreparedStatement statement = connection.prepareStatement("""
                    SELECT quantity_on_hand, expiry_date
                    FROM inventory_batches
                    WHERE batch_id = ?
                    FOR UPDATE
                    """)) {
                statement.setLong(1, batchId);
                try (ResultSet resultSet = statement.executeQuery()) {
                    if (!resultSet.next()) {
                        throw new IllegalArgumentException("Không tìm thấy lô hàng đã chọn.");
                    }
                    available = resultSet.getBigDecimal("quantity_on_hand");
                    java.sql.Date expiry = resultSet.getDate("expiry_date");
                    expiryDate = expiry == null ? null : expiry.toLocalDate();
                }
            }
            if (quantity.compareTo(available) > 0) {
                throw new IllegalArgumentException("Số lượng hủy vượt quá tồn kho hiện tại.");
            }
            if (lossType == LossType.EXPIRED
                    && (expiryDate == null || expiryDate.isAfter(LocalDate.now()))) {
                throw new IllegalArgumentException("Chỉ ghi nhận hết hạn cho lô đã đến hạn sử dụng.");
            }
            execute(connection,
                    "UPDATE inventory_batches SET quantity_on_hand = quantity_on_hand - ? WHERE batch_id = ?",
                    statement -> {
                        statement.setBigDecimal(1, quantity);
                        statement.setLong(2, batchId);
                    });
            String movementNote = note == null || note.isBlank()
                    ? (lossType == LossType.DAMAGED ? "Ghi nhận hư hỏng" : "Ghi nhận hết hạn")
                    : note.trim();
            insertInventoryMovement(connection, batchId, lossType.name(), quantity.negate(),
                    "MANUAL", null, LocalDate.now(), authenticatedUserId, movementNote);
            return null;
        });
    }

    @Override
    public void replaceAll(String moduleId, List<List<String>> values) {
        requireSalesAdministrationAccess(moduleId);
        if ("UC-03".equals(moduleId) && actorUserId > 0) {
            requireAdministrator();
        }
        throw new UnsupportedOperationException("Bulk replacement is disabled to protect existing business data.");
    }

    @Override
    public ModuleRow create(String moduleId, List<String> values) {
        if ("UC-03".equals(moduleId) && actorRole == null) {
            requireSize(moduleId, values, 5);
        }
        requireSalesAdministrationAccess(moduleId);
        if ("UC-02".equals(moduleId)) {
            requireStaffAvailabilityActor();
            throw new UnsupportedOperationException(
                    "Availability must be registered with the weekly availability form.");
        }
        return switch (moduleId) {
            case "UC-01" -> createEmployeeAccount(values);
            case "UC-03" -> createStoreSchedule(values);
            case "UC-04" -> createAttendance(values);
            case "UC-07" -> createCategory(values);
            case "UC-08" -> createProduct(values);
            case "UC-09" -> createSupplier(values);
            case "UC-13" -> {
                requireAdministrator();
                yield createLocation(values);
            }
            case "UC-16" -> createCustomer(values);
            case "UC-18" -> createPromotion(values);
            default -> throw readOnly(moduleId);
        };
    }

    private ModuleRow createEmployeeAccount(List<String> values) {
        requireSize("UC-01", values, 6);
        List<String> accountValues = List.of(
                values.get(0), values.get(1), values.get(2), values.get(3), values.get(4),
                "STAFF", values.get(5));
        validateEmployeeAccountFields(accountValues);
        if (accountValues.get(6).isBlank()) {
            throw new IllegalArgumentException("Mật khẩu không được để trống.");
        }
        if (accountValues.get(6).getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new IllegalArgumentException("Mật khẩu không được dài quá 72 byte UTF-8.");
        }
        String passwordHash = PasswordHasher.hash(accountValues.get(6));
        long employeeId = transaction(connection -> {
            long roleId = resolveId(connection, "SELECT role_id FROM roles WHERE role_code = ?", "STAFF");
            return insert(connection, """
                    INSERT INTO employees (role_id, username, password_hash, is_active, account_created_at,
                        employee_code, full_name, phone, email, hire_date, employment_status)
                    VALUES (?, ?, ?, 1, CURRENT_TIMESTAMP, ?, ?, ?, ?, CURRENT_DATE, 'ACTIVE')
                    """, statement -> {
                statement.setLong(1, roleId);
                statement.setString(2, accountValues.get(4).trim());
                statement.setString(3, passwordHash);
                statement.setString(4, values.get(0).trim());
                statement.setString(5, values.get(1).trim());
                setNullableString(statement, 6, values.get(2));
                setNullableString(statement, 7, values.get(3));
            });
        });
        return row(employeeId, List.of(
                values.get(0).trim(), values.get(1).trim(), values.get(2).trim(), values.get(3).trim(),
                values.get(4).trim(), "Nhân viên", "Đang hoạt động"));
    }

    private ModuleRow updateEmployeeAccount(long employeeId, List<String> values) {
        requireSize("UC-01", values, 7);
        validateEmployeeAccountFields(values);
        if (values.get(0).isBlank() || values.get(1).isBlank() || values.get(4).isBlank()) {
            throw new IllegalArgumentException("Mã nhân viên, họ tên và tên đăng nhập là bắt buộc.");
        }
        String roleCode = normalizeRoleCode(values.get(5));
        final String username = values.get(4).trim();
        final String employeeCode = values.get(0).trim();
        final String fullName = values.get(1).trim();
        final String phone = values.get(2);
        final String email = values.get(3);
        if (!values.get(6).isBlank()
                && values.get(6).getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new IllegalArgumentException("Mật khẩu không được dài quá 72 byte UTF-8.");
        }
        String passwordHash = values.get(6).isBlank() ? null : PasswordHasher.hash(values.get(6));
        transaction(connection -> {
            long roleId = resolveId(connection, "SELECT role_id FROM roles WHERE role_code = ?", roleCode);
            execute(connection, """
                    UPDATE employees
                    SET employee_code = ?, full_name = ?, phone = ?, email = ?,
                        role_id = CASE WHEN username IS NOT NULL THEN ? ELSE role_id END,
                        password_hash = CASE WHEN username IS NOT NULL THEN COALESCE(?, password_hash)
                                             ELSE password_hash END,
                        username = CASE WHEN username IS NOT NULL THEN ? ELSE username END
                    WHERE employee_id = ? AND employee_code IS NOT NULL
                    """, st -> {
                st.setString(1, employeeCode);
                st.setString(2, fullName);
                setNullableString(st, 3, phone);
                setNullableString(st, 4, email);
                st.setLong(5, roleId);
                st.setString(6, passwordHash);
                st.setString(7, username);
                st.setLong(8, employeeId);
            });
            return null;
        });
        return row(employeeId, List.of(
                values.get(0).trim(), values.get(1).trim(), values.get(2).trim(), values.get(3).trim(),
                values.get(4).trim(), "ADMIN".equals(roleCode) ? "Quản trị viên" : "Nhân viên", "Đang hoạt động"));
    }

    public static void validateEmployeeAccountFields(List<String> values) {
        requireSize("UC-01", values, 7);
        String employeeCode = values.get(0).trim();
        String fullName = values.get(1).trim();
        String phone = values.get(2).trim();
        String email = values.get(3).trim();
        String username = values.get(4).trim();

        if (employeeCode.isEmpty() || fullName.isEmpty() || username.isEmpty()) {
            throw new IllegalArgumentException("Mã nhân viên, họ tên và tên đăng nhập là bắt buộc.");
        }
        if (containsWhitespace(employeeCode)) {
            throw new IllegalArgumentException("Mã nhân viên không được chứa khoảng trắng.");
        }
        if (containsDigit(fullName)) {
            throw new IllegalArgumentException("Họ và tên không được chứa chữ số.");
        }
        if (!fullName.matches("[\\p{L}\\p{M}]+(?: [\\p{L}\\p{M}]+)*")) {
            throw new IllegalArgumentException("Họ và tên chỉ được chứa chữ cái và khoảng trắng.");
        }
        if (!phone.matches("\\d{10}")) {
            throw new IllegalArgumentException("Số điện thoại phải gồm đúng 10 chữ số.");
        }
        if (email.isEmpty()) {
            throw new IllegalArgumentException("Email không được để trống.");
        }
        if (containsWhitespace(email) || !email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            throw new IllegalArgumentException("Email không hợp lệ.");
        }
        if (containsWhitespace(username)) {
            throw new IllegalArgumentException("Tên đăng nhập không được chứa khoảng trắng.");
        }
        if (containsDigit(username)) {
            throw new IllegalArgumentException("Tên đăng nhập không được chứa chữ số.");
        }
    }

    private static boolean containsDigit(String value) {
        return value.codePoints().anyMatch(Character::isDigit);
    }

    private static boolean containsWhitespace(String value) {
        return value.codePoints().anyMatch(
                codePoint -> Character.isWhitespace(codePoint) || Character.isSpaceChar(codePoint));
    }

    private static String normalizeRoleCode(String rawRole) {
        if (rawRole == null || rawRole.isBlank()) return "STAFF";
        String upper = rawRole.trim().toUpperCase(Locale.ROOT);
        if ("ADMIN".equals(upper) || "QUẢN TRỊ VIÊN".equals(upper)) return "ADMIN";
        if ("STAFF".equals(upper) || "NHÂN VIÊN".equals(upper)) return "STAFF";
        throw new IllegalArgumentException("Vai trò chỉ được chọn Quản trị viên (ADMIN) hoặc Nhân viên (STAFF).");
    }

    @Override
    public ModuleRow update(String moduleId, UUID rowId, List<String> values) {
        requireSalesAdministrationAccess(moduleId);
        if ("UC-02".equals(moduleId)) {
            requireStaffAvailabilityActor();
            throw new UnsupportedOperationException(
                    "Availability must be edited with the weekly availability form.");
        }
        if ("UC-03".equals(moduleId) && actorUserId > 0) {
            requireAdministrator();
        }
        long id = numericId(rowId);
        if ("UC-03".equals(moduleId)) {
            requireAdministrator();
        }
        return switch (moduleId) {
            case "UC-01" -> {
                requireAdministrator();
                yield updateEmployeeAccount(id, values);
            }
            case "UC-03" -> updateStoreSchedule(id, values);
            case "UC-04" -> updateAttendance(id, values);
            case "UC-07" -> updateCategory(id, values);
            case "UC-08" -> updateProduct(id, values);
            case "UC-09" -> updateSupplier(id, values);
            case "UC-13" -> {
                requireAdministrator();
                yield updateLocation(id, values);
            }
            case "UC-16" -> updateCustomer(id, values);
            case "UC-18" -> updatePromotion(id, values);
            default -> throw readOnly(moduleId);
        };
    }

    @Override
    public void delete(String moduleId, UUID rowId) {
        requireSalesAdministrationAccess(moduleId);
        if ("UC-02".equals(moduleId)) {
            requireStaffAvailabilityActor();
            throw new UnsupportedOperationException(
                    "Availability must be deleted with the weekly availability form.");
        }
        if ("UC-03".equals(moduleId) && actorUserId > 0) {
            requireAdministrator();
        }
        long id = numericId(rowId);
        if ("UC-03".equals(moduleId)) {
            deleteStoreSchedule(id);
            return;
        }
        if ("UC-01".equals(moduleId)) {
            requireAdministrator();
            transaction(connection -> {
                execute(connection, """
                        UPDATE employees
                        SET is_active = 0, employment_status = 'INACTIVE'
                        WHERE employee_id = ? AND employee_code IS NOT NULL
                        """, statement -> statement.setLong(1, id));
                return null;
            });
            return;
        }
        if ("UC-07".equals(moduleId)) {
            deleteCategory(id);
            return;
        }
        if ("UC-08".equals(moduleId)) {
            transaction(connection -> {
                try (PreparedStatement product = connection.prepareStatement(
                        "SELECT product_id FROM products WHERE product_id = ? FOR UPDATE")) {
                    product.setLong(1, id);
                    try (ResultSet resultSet = product.executeQuery()) {
                        if (!resultSet.next()) {
                            throw new IllegalArgumentException(Localization.text("Không tìm thấy sản phẩm."));
                        }
                    }
                }
                try (PreparedStatement history = connection.prepareStatement("""
                        SELECT EXISTS (SELECT 1 FROM sale_items WHERE product_id = ?),
                               EXISTS (SELECT 1 FROM goods_receipt_draft_items WHERE product_id = ?),
                               EXISTS (SELECT 1 FROM inventory_batches WHERE product_id = ?)
                        """)) {
                    history.setLong(1, id);
                    history.setLong(2, id);
                    history.setLong(3, id);
                    try (ResultSet resultSet = history.executeQuery()) {
                        if (resultSet.next()) {
                            requireProductHasNoOperationalHistory(
                                    resultSet.getBoolean(1), resultSet.getBoolean(2), resultSet.getBoolean(3));
                        }
                    }
                }
                execute(connection, "DELETE FROM supplier_products WHERE product_id = ?",
                        statement -> statement.setLong(1, id));
                execute(connection, "DELETE FROM products WHERE product_id = ?",
                        statement -> statement.setLong(1, id));
                return null;
            });
            return;
        }
        if ("UC-09".equals(moduleId)) {
            transaction(connection -> {
                try (PreparedStatement statement = connection.prepareStatement(
                        "SELECT EXISTS (SELECT 1 FROM supplier_products WHERE supplier_id = ?)")) {
                    statement.setLong(1, id);
                    try (ResultSet resultSet = statement.executeQuery()) {
                        if (resultSet.next() && resultSet.getBoolean(1)) {
                            throw new IllegalArgumentException(
                                    "Không thể xóa nhà cung cấp vì nhà cung cấp này đang cung cấp sản phẩm.");
                        }
                    }
                }
                execute(connection, "DELETE FROM suppliers WHERE supplier_id = ?",
                        statement -> statement.setLong(1, id));
                return null;
            });
            return;
        }
        if ("UC-13".equals(moduleId)) {
            requireAdministrator();
            transaction(connection -> {
                try (PreparedStatement statement = connection.prepareStatement("""
                        SELECT location_id FROM warehouse_locations
                        WHERE location_id = ?
                        FOR UPDATE
                        """)) {
                    statement.setLong(1, id);
                    try (ResultSet resultSet = statement.executeQuery()) {
                        if (!resultSet.next()) {
                            throw new IllegalArgumentException("Không tìm thấy vị trí kho đã chọn.");
                        }
                    }
                }

                try (PreparedStatement statement = connection.prepareStatement("""
                        SELECT batch_id FROM inventory_batches
                        WHERE location_id = ? AND quantity_on_hand > 0
                        LIMIT 1
                        FOR UPDATE
                        """)) {
                    statement.setLong(1, id);
                    try (ResultSet resultSet = statement.executeQuery()) {
                        if (resultSet.next()) {
                            throw new IllegalStateException(
                                    "Không thể xóa vị trí vì vẫn còn hàng tồn kho.");
                        }
                    }
                }

                try (PreparedStatement statement = connection.prepareStatement("""
                        SELECT 1 FROM inventory_batches WHERE location_id = ?
                        UNION ALL
                        SELECT 1 FROM goods_receipt_draft_items WHERE location_id = ?
                        UNION ALL
                        SELECT 1 FROM stocktakes WHERE location_id = ?
                        LIMIT 1
                        """)) {
                    statement.setLong(1, id);
                    statement.setLong(2, id);
                    statement.setLong(3, id);
                    try (ResultSet resultSet = statement.executeQuery()) {
                        if (resultSet.next()) {
                            throw new IllegalStateException(
                                    "Không thể xóa vị trí vì có dữ liệu lô hàng hoặc lịch sử nhập kho, kiểm kê đang tham chiếu. Hãy ngừng sử dụng vị trí để giữ lịch sử.");
                        }
                    }
                }

                execute(connection, "DELETE FROM warehouse_locations WHERE location_id = ?",
                        statement -> statement.setLong(1, id));
                return null;
            });
            return;
        }
        if ("UC-16".equals(moduleId)) {
            execute("UPDATE customers SET is_active = 0 WHERE customer_id = ?",
                    statement -> statement.setLong(1, id));
            return;
        }
        if ("UC-18".equals(moduleId)) {
            int affected = execute("""
                    DELETE FROM promotions
                    WHERE promotion_id = ? AND is_active = 0 AND TIME(ends_at) = ?
                    """, statement -> {
                statement.setLong(1, id);
                statement.setObject(2, PROMOTION_DRAFT_END);
            });
            if (affected != 1) {
                throw new IllegalArgumentException("Chỉ chương trình chờ xác nhận mới có thể xóa.");
            }
            return;
        }
        String sql = switch (moduleId) {
            case "UC-04" -> """
                    UPDATE schedule_assignments
                    SET has_attendance = FALSE, check_in_at = NULL, check_out_at = NULL, attendance_note = NULL
                    WHERE assignment_id = ? AND has_attendance = TRUE
                    """;
            default -> throw readOnly(moduleId);
        };
        executeOne(sql, id);
    }

    private <T> List<T> queryOptions(String sql, RowMapper<T> mapper) {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            List<T> options = new ArrayList<>();
            while (resultSet.next()) {
                options.add(mapper.read(resultSet));
            }
            return List.copyOf(options);
        } catch (SQLException exception) {
            throw new DataAccessException("Could not load inventory workflow options.", exception);
        }
    }

    private void validateReceiptRequest(long authenticatedUserId, ReceiptRequest request) {
        if (authenticatedUserId < 1 || request == null || request.supplierId() < 1
                || request.receivedDate() == null || request.lines() == null || request.lines().isEmpty()) {
            throw new IllegalArgumentException("Nhà cung cấp, ngày nhập và ít nhất một dòng hàng là bắt buộc.");
        }
        if (request.receivedDate().isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Ngày nhập không được nằm trong tương lai.");
        }
        if (request.note() != null && request.note().length() > 255) {
            throw new IllegalArgumentException("Ghi chú phiếu nhập không được vượt quá 255 ký tự.");
        }
        Set<String> batchKeys = new HashSet<>();
        for (ReceiptLine line : request.lines()) {
            if (line == null || line.productId() < 1 || line.locationId() < 1
                    || line.batchCode() == null || line.batchCode().isBlank()
                    || line.batchCode().trim().length() > 50
                    || !isValidQuantity(line.quantity()) || line.quantity().signum() <= 0
                    || !isValidMoney(line.unitCost()) || line.unitCost().signum() < 0
                    || (line.expiryDate() != null && line.expiryDate().isBefore(request.receivedDate()))) {
                throw new IllegalArgumentException(
                        "Mỗi dòng nhập cần sản phẩm, vị trí, mã lô, số lượng hợp lệ và hạn dùng không trước ngày nhập.");
            }
            String key = line.productId() + ":" + line.locationId() + ":"
                    + line.batchCode().trim().toLowerCase(Locale.ROOT);
            if (!batchKeys.add(key)) {
                throw new IllegalArgumentException("Không được nhập trùng sản phẩm, vị trí và mã lô.");
            }
        }
    }

    private void replaceReceiptDraftLines(Connection connection, long receiptId, List<ReceiptLine> lines)
            throws SQLException {
        for (ReceiptLine line : lines) {
            insert(connection, """
                    INSERT INTO goods_receipt_draft_items
                        (receipt_id, product_id, location_id, batch_code, expiry_date, quantity, unit_cost)
                    VALUES (?, ?, ?, ?, ?, ?, ?)
                    """, statement -> {
                statement.setLong(1, receiptId);
                statement.setLong(2, line.productId());
                statement.setLong(3, line.locationId());
                statement.setString(4, line.batchCode().trim());
                if (line.expiryDate() == null) {
                    statement.setNull(5, java.sql.Types.DATE);
                } else {
                    statement.setDate(5, java.sql.Date.valueOf(line.expiryDate()));
                }
                statement.setBigDecimal(6, line.quantity());
                statement.setBigDecimal(7, line.unitCost());
            });
        }
    }

    private void requireEditableReceiptDraft(Connection connection, long receiptId) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement("""
                SELECT status, is_confirmed
                FROM goods_receipts
                WHERE receipt_id = ?
                FOR UPDATE
                """)) {
            statement.setLong(1, receiptId);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    throw new IllegalArgumentException("Không tìm thấy phiếu nhập đã chọn.");
                }
                if (resultSet.getBoolean("is_confirmed")
                        || !"RECEIVED".equals(resultSet.getString("status"))) {
                    throw new IllegalArgumentException("Phiếu đã xác nhận hoặc đã hủy.");
                }
            }
        }
    }

    private void validateStocktakeRequest(long authenticatedUserId, StocktakeRequest request) {
        if (authenticatedUserId < 1 || request == null || request.locationId() < 1
                || request.stocktakeDate() == null || request.counts() == null || request.counts().isEmpty()) {
            throw new IllegalArgumentException("Vị trí, ngày kiểm kê và danh sách lô là bắt buộc.");
        }
        if (request.stocktakeDate().isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Ngày kiểm kê không được nằm trong tương lai.");
        }
        if (request.note() != null && request.note().length() > 255) {
            throw new IllegalArgumentException("Ghi chú kiểm kê không được vượt quá 255 ký tự.");
        }
        for (StocktakeCount count : request.counts()) {
            if (count == null || count.batchId() < 1
                    || !isValidQuantity(count.countedQuantity())
                    || count.countedQuantity().signum() < 0) {
                throw new IllegalArgumentException("Số lượng kiểm kê phải là số không âm, tối đa 3 chữ số thập phân.");
            }
        }
    }

    private Map<Long, BigDecimal> lockLocationQuantities(Connection connection, long locationId)
            throws SQLException {
        Map<Long, BigDecimal> quantities = new LinkedHashMap<>();
        try (PreparedStatement statement = connection.prepareStatement("""
                SELECT batch_id, quantity_on_hand
                FROM inventory_batches
                WHERE location_id = ?
                ORDER BY batch_id
                FOR UPDATE
                """)) {
            statement.setLong(1, locationId);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    quantities.put(resultSet.getLong("batch_id"), resultSet.getBigDecimal("quantity_on_hand"));
                }
            }
        }
        return quantities;
    }

    private void validateStocktakeBatches(
            Map<Long, BigDecimal> currentQuantities, List<StocktakeCount> counts) {
        Set<Long> submittedBatchIds = new HashSet<>();
        for (StocktakeCount count : counts) {
            if (!submittedBatchIds.add(count.batchId())) {
                throw new IllegalArgumentException("Không được kiểm kê trùng một lô hàng.");
            }
        }
        if (currentQuantities.isEmpty() || !submittedBatchIds.equals(currentQuantities.keySet())) {
            throw new IllegalArgumentException(
                    "Danh sách lô tại vị trí đã thay đổi hoặc đang trống. Tải lại danh sách trước khi kiểm kê.");
        }
    }

    private BigDecimal insertStocktakeItems(
            Connection connection,
            long stocktakeId,
            List<StocktakeCount> counts,
            Map<Long, BigDecimal> currentQuantities) throws SQLException {
        BigDecimal totalVariance = BigDecimal.ZERO;
        for (StocktakeCount count : counts) {
            BigDecimal expected = currentQuantities.get(count.batchId());
            BigDecimal difference = count.countedQuantity().subtract(expected);
            if (!isValidQuantity(difference)) {
                throw new IllegalArgumentException(
                        "Chênh lệch vượt quá giới hạn lưu trữ; vui lòng kiểm kê lô này riêng.");
            }
            totalVariance = totalVariance.add(difference);
            insert(connection, """
                    INSERT INTO stocktake_items
                        (stocktake_id, batch_id, expected_quantity, counted_quantity, difference_quantity)
                    VALUES (?, ?, ?, ?, ?)
                    """, statement -> {
                statement.setLong(1, stocktakeId);
                statement.setLong(2, count.batchId());
                statement.setBigDecimal(3, expected);
                statement.setBigDecimal(4, count.countedQuantity());
                statement.setBigDecimal(5, difference);
            });
        }
        return totalVariance;
    }

    private List<StocktakeEntry> findStocktakeEntries(Connection connection, long stocktakeId)
            throws SQLException {
        List<StocktakeEntry> entries = new ArrayList<>();
        try (PreparedStatement statement = connection.prepareStatement("""
                SELECT batch_id, expected_quantity, counted_quantity, difference_quantity
                FROM stocktake_items
                WHERE stocktake_id = ?
                ORDER BY batch_id
                FOR UPDATE
                """)) {
            statement.setLong(1, stocktakeId);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    entries.add(new StocktakeEntry(
                            resultSet.getLong("batch_id"),
                            resultSet.getBigDecimal("expected_quantity"),
                            resultSet.getBigDecimal("counted_quantity"),
                            resultSet.getBigDecimal("difference_quantity")));
                }
            }
        }
        return entries;
    }

    private String formatVariance(BigDecimal totalVariance) {
        return totalVariance.signum() > 0 ? "+" + formatQuantity(totalVariance) : formatQuantity(totalVariance);
    }

    private void requireEditableStocktake(Connection connection, long stocktakeId) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement("""
                SELECT status
                FROM stocktakes
                WHERE stocktake_id = ?
                FOR UPDATE
                """)) {
            statement.setLong(1, stocktakeId);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    throw new IllegalArgumentException("Không tìm thấy phiên kiểm kê đã chọn.");
                }
                if (!"DRAFT".equals(resultSet.getString("status"))) {
                    throw new IllegalArgumentException(
                            "Phiên kiểm kê đã xác nhận nên không thể sửa hoặc xóa.");
                }
            }
        }
    }

    private long addReceivedQuantity(Connection connection, ReceiptLine line) throws SQLException {
        long existingBatchId = 0;
        BigDecimal existingQuantity = null;
        LocalDate storedExpiry = null;
        try (PreparedStatement statement = connection.prepareStatement("""
                SELECT batch_id, expiry_date, quantity_on_hand
                FROM inventory_batches
                WHERE product_id = ? AND location_id = ? AND batch_code = ?
                FOR UPDATE
                """)) {
            statement.setLong(1, line.productId());
            statement.setLong(2, line.locationId());
            statement.setString(3, line.batchCode().trim());
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    java.sql.Date existingExpiry = resultSet.getDate("expiry_date");
                    storedExpiry = existingExpiry == null ? null : existingExpiry.toLocalDate();
                    existingBatchId = resultSet.getLong("batch_id");
                    existingQuantity = resultSet.getBigDecimal("quantity_on_hand");
                }
            }
        }
        if (existingBatchId > 0) {
            long batchId = existingBatchId;
            if (!java.util.Objects.equals(storedExpiry, line.expiryDate())) {
                throw new IllegalArgumentException(
                        "Mã lô đã tồn tại tại vị trí này nhưng có hạn sử dụng khác.");
            }
            if (!isValidQuantity(existingQuantity.add(line.quantity()))) {
                throw new IllegalArgumentException("Tổng tồn lô vượt quá giới hạn lưu trữ.");
            }
            execute(connection, """
                    UPDATE inventory_batches
                    SET quantity_on_hand = quantity_on_hand + ?
                    WHERE batch_id = ?
                    """, update -> {
                update.setBigDecimal(1, line.quantity());
                update.setLong(2, batchId);
            });
            return batchId;
        }
        return insert(connection, """
                INSERT INTO inventory_batches
                    (product_id, location_id, batch_code, expiry_date, quantity_on_hand)
                VALUES (?, ?, ?, ?, ?)
                """, statement -> {
            statement.setLong(1, line.productId());
            statement.setLong(2, line.locationId());
            statement.setString(3, line.batchCode().trim());
            if (line.expiryDate() == null) {
                statement.setNull(4, java.sql.Types.DATE);
            } else {
                statement.setDate(4, java.sql.Date.valueOf(line.expiryDate()));
            }
            statement.setBigDecimal(5, line.quantity());
        });
    }

    private void insertInventoryMovement(
            Connection connection, long batchId, String movementType, BigDecimal quantity,
            String sourceType, Long sourceId, LocalDate movedOn, long userId, String note) throws SQLException {
        insert(connection, """
                INSERT INTO inventory_movements
                    (batch_id, movement_type, quantity_delta, source_type, source_id,
                     moved_at, created_by, note)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                """, statement -> {
            statement.setLong(1, batchId);
            statement.setString(2, movementType);
            statement.setBigDecimal(3, quantity);
            statement.setString(4, sourceType);
            if (sourceId == null) {
                statement.setNull(5, java.sql.Types.BIGINT);
            } else {
                statement.setLong(5, sourceId);
            }
            statement.setTimestamp(6, Timestamp.valueOf(movedOn.atStartOfDay()));
            statement.setLong(7, userId);
            setNullableString(statement, 8, note);
        });
    }

    private String resolveName(Connection connection, String sql, long id) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    throw new IllegalArgumentException("Không tìm thấy dữ liệu liên quan đã chọn.");
                }
                return resultSet.getString(1);
            }
        }
    }

    private void requireActiveRecord(Connection connection, String sql, long id, String message)
            throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next() || !resultSet.getBoolean(1)) {
                    throw new IllegalArgumentException(message);
                }
            }
        }
    }

    private static boolean isValidQuantity(BigDecimal quantity) {
        if (quantity == null) {
            return false;
        }
        BigDecimal normalized = quantity.stripTrailingZeros();
        return normalized.scale() <= 3 && normalized.precision() - normalized.scale() <= 9;
    }

    private static boolean isValidMoney(BigDecimal amount) {
        if (amount == null) {
            return false;
        }
        BigDecimal normalized = amount.stripTrailingZeros();
        return normalized.scale() <= 2 && normalized.precision() - normalized.scale() <= 10;
    }

    private static String formatQuantity(BigDecimal quantity) {
        return quantity.setScale(3, java.math.RoundingMode.UNNECESSARY)
                .stripTrailingZeros().toPlainString();
    }

    @Override
    public List<String> findActiveEmployeeNames() {
        requireStaffAvailabilityActor();
        return List.of(findCurrentEmployeeName());
    }

    @Override
    public List<String> findActiveStoreScheduleEmployeeNames() {
        requireAdministrator();
        return queryOptions("""
                SELECT e.full_name
                FROM employees e
                JOIN roles r ON r.role_id = e.role_id
                WHERE e.is_active = 1 AND e.employee_code IS NOT NULL
                  AND e.username IS NOT NULL AND r.role_code = 'STAFF'
                ORDER BY e.full_name, e.employee_id
                """, resultSet -> resultSet.getString("full_name"));
    }

    @Override
    public int createWeeklyAvailability(LocalDate weekStart, List<AvailabilitySlot> slots) {
        requireStaffAvailabilityActor();
        validateAvailabilityWeekStart(weekStart);
        validateAvailabilitySlots(weekStart, slots);
        findCurrentEmployeeName();
        return transaction(connection -> {
            try (PreparedStatement statement = connection.prepareStatement("""
                    SELECT availability_id FROM employee_availabilities
                    WHERE employee_id = ? AND available_date BETWEEN ? AND ?
                    FOR UPDATE
                    """)) {
                bindAvailabilityWeek(statement, weekStart);
                try (ResultSet rows = statement.executeQuery()) {
                    if (rows.next()) {
                        throw new IllegalArgumentException(
                                "Tuần này đã có lịch khả dụng. Hãy chọn Chỉnh sửa tuần.");
                    }
                }
            }
            insertAvailabilitySlots(connection, slots);
            return slots.size();
        });
    }

    @Override
    public int updateWeeklyAvailability(LocalDate weekStart, List<AvailabilitySlot> slots) {
        requireStaffAvailabilityActor();
        validateAvailabilityWeekStart(weekStart);
        validateAvailabilitySlots(weekStart, slots);
        findCurrentEmployeeName();
        return transaction(connection -> {
            lockAvailabilityWeek(connection, weekStart);
            LocalDate today = VietnamDate.today();
            execute(connection, """
                    DELETE FROM employee_availabilities
                    WHERE employee_id = ? AND available_date BETWEEN ? AND ?
                      AND available_date >= ?
                    """, statement -> {
                bindAvailabilityWeek(statement, weekStart);
                statement.setObject(4, today);
            });
            insertAvailabilitySlots(connection, slots);
            return slots.size();
        });
    }

    @Override
    public void deleteWeeklyAvailability(LocalDate weekStart) {
        requireStaffAvailabilityActor();
        validateAvailabilityWeekStart(weekStart);
        findCurrentEmployeeName();
        transaction(connection -> {
            lockAvailabilityWeek(connection, weekStart);
            execute(connection, """
                    DELETE FROM employee_availabilities
                    WHERE employee_id = ? AND available_date BETWEEN ? AND ?
                    """, statement -> bindAvailabilityWeek(statement, weekStart));
            return null;
        });
    }

    private void validateAvailabilityWeekStart(LocalDate weekStart) {
        if (weekStart == null || weekStart.getDayOfWeek() != DayOfWeek.MONDAY) {
            throw new IllegalArgumentException("Tuần khả dụng phải bắt đầu từ Thứ Hai.");
        }
    }

    private void validateAvailabilitySlots(LocalDate weekStart, List<AvailabilitySlot> slots) {
        if (slots == null || slots.isEmpty()) {
            throw new IllegalArgumentException("Vui lòng chọn ít nhất một ca khả dụng.");
        }
        if (slots.stream().anyMatch(Objects::isNull)) {
            throw new IllegalArgumentException("Ca khả dụng không hợp lệ.");
        }
        for (AvailabilitySlot slot : slots) {
            VietnamDate.requireSchedulingDate(slot.date(), "Ngày khả dụng");
            if (slot.date().isBefore(weekStart) || slot.date().isAfter(weekStart.plusDays(6))) {
                throw new IllegalArgumentException("Các ca phải nằm trong tuần đã chọn.");
            }
        }
    }

    private void insertAvailabilitySlots(
            Connection connection, List<AvailabilitySlot> slots) throws SQLException {
        for (AvailabilitySlot slot : slots) {
            checkAvailabilityOverlap(
                    connection, actorUserId, slot.date(), slot.startTime(), slot.endTime(), -1L);
            insert(connection, """
                    INSERT INTO employee_availabilities
                        (employee_id, available_date, start_time, end_time, note)
                    VALUES (?, ?, ?, ?, ?)
                    """, statement -> {
                statement.setLong(1, actorUserId);
                statement.setObject(2, slot.date());
                statement.setObject(3, slot.startTime());
                statement.setObject(4, slot.endTime());
                setNullableString(statement, 5, slot.note());
            });
        }
    }

    private void lockAvailabilityWeek(Connection connection, LocalDate weekStart)
            throws SQLException {
        boolean found = false;
        try (PreparedStatement statement = connection.prepareStatement("""
                SELECT availability_id FROM employee_availabilities
                WHERE employee_id = ? AND available_date BETWEEN ? AND ?
                FOR UPDATE
                """)) {
            bindAvailabilityWeek(statement, weekStart);
            try (ResultSet rows = statement.executeQuery()) {
                while (rows.next()) {
                    found = true;
                }
            }
        }
        if (!found) {
            throw new IllegalArgumentException("Không tìm thấy lịch khả dụng trong tuần đã chọn.");
        }
    }

    private void bindAvailabilityWeek(PreparedStatement statement, LocalDate weekStart) throws SQLException {
        statement.setLong(1, actorUserId);
        statement.setObject(2, weekStart);
        statement.setObject(3, weekStart.plusDays(6));
    }

    private void checkAvailabilityOverlap(long employeeId, LocalDate date,
                                          java.time.LocalTime start, java.time.LocalTime end, long excludeId) {
        try (Connection connection = DatabaseConnection.getConnection()) {
            checkAvailabilityOverlap(connection, employeeId, date, start, end, excludeId);
        } catch (SQLException e) {
            throw new DataAccessException("Không thể kiểm tra trùng lịch khả dụng.", e);
        }
    }

    private void checkAvailabilityOverlap(
            Connection connection,
            long employeeId,
            LocalDate date,
            java.time.LocalTime start,
            java.time.LocalTime end,
            long excludeId) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement("""
                SELECT COUNT(*) FROM employee_availabilities
                WHERE employee_id = ? AND available_date = ?
                  AND availability_id <> ?
                  AND start_time < ? AND end_time > ?
                """)) {
            statement.setLong(1, employeeId);
            statement.setString(2, date.toString());
            statement.setLong(3, excludeId);
            statement.setString(4, end.toString());
            statement.setString(5, start.toString());
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next() && resultSet.getInt(1) > 0) {
                    throw new IllegalArgumentException(
                            Localization.text("Nhân viên đã đăng ký khung giờ rảnh bị trùng vào ngày ") + date + ".");
                }
            }
        }
    }

    // --- UC-03: Quản lý lịch làm cửa hàng (Xếp lịch khả dụng + Xử lý trùng lịch & thiếu ca) ---
    @Override
    public int createWeeklyStoreSchedule(LocalDate weekStart, List<String> employeeNames) {
        requireAdministrator();
        if (weekStart == null || weekStart.getDayOfWeek() != DayOfWeek.MONDAY) {
            throw new IllegalArgumentException("Tuần làm việc phải bắt đầu từ thứ Hai.");
        }
        List<StoreShift> shifts = StoreShift.standardShifts();
        if (employeeNames == null || employeeNames.size() != shifts.size()
                || employeeNames.stream().anyMatch(name -> name == null || name.isBlank())) {
            throw new IllegalArgumentException("Hãy chọn một nhân viên cho từng ca trong tuần.");
        }
        for (int day = 0; day < 7; day++) {
            VietnamDate.requireSchedulingDate(weekStart.plusDays(day), "Ngày làm");
        }

        List<WeeklyStoreAssignment> assignments = new ArrayList<>(21);
        try (Connection connection = DatabaseConnection.getConnection()) {
            int existingAssignments = queryInt(connection, """
                    SELECT COUNT(*)
                    FROM schedule_assignments a
                    JOIN work_schedules ws ON ws.schedule_id = a.schedule_id
                    WHERE ws.week_start_date = ?
                    """, statement -> statement.setString(1, weekStart.toString()));
            if (existingAssignments > 0) {
                throw new IllegalArgumentException("Tuần này đã có ca được phân công.");
            }

            for (int shiftIndex = 0; shiftIndex < shifts.size(); shiftIndex++) {
                StoreShift shift = shifts.get(shiftIndex);
                String employeeName = employeeNames.get(shiftIndex).trim();
                long employeeId = resolveActiveScheduleEmployeeId(connection, employeeName);
                ResolvedStoreShift resolvedShift = resolveStoreShift(connection, shift);
                for (int day = 0; day < 7; day++) {
                    LocalDate workDate = weekStart.plusDays(day);
                    String note = validateScheduleAndAvailability(
                            connection, employeeId, employeeName, resolvedShift.id(),
                            workDate, "", -1L);
                    assignments.add(new WeeklyStoreAssignment(
                            employeeId, employeeName, resolvedShift.id(), resolvedShift.name(),
                            workDate, note));
                }
            }
        } catch (SQLException exception) {
            throw new DataAccessException("Không thể kiểm tra dữ liệu để tạo lịch tuần.", exception);
        }

        return transaction(connection -> {
            long scheduleId = ensureWorkSchedule(connection, weekStart);
            requireOpenStoreSchedule(connection, scheduleId);
            int existingAssignments = queryInt(connection,
                    "SELECT COUNT(*) FROM schedule_assignments WHERE schedule_id = ?",
                    statement -> statement.setLong(1, scheduleId));
            if (existingAssignments > 0) {
                throw new IllegalArgumentException("Tuần này đã có ca được phân công.");
            }
            reopenStoreSchedule(connection, scheduleId);
            try (PreparedStatement statement = connection.prepareStatement("""
                    INSERT INTO schedule_assignments
                        (schedule_id, employee_id, shift_id, work_date, status, note)
                    VALUES (?, ?, ?, ?, 'PLANNED', ?)
                    """)) {
                for (WeeklyStoreAssignment assignment : assignments) {
                    statement.setLong(1, scheduleId);
                    statement.setLong(2, assignment.employeeId());
                    statement.setLong(3, assignment.shiftId());
                    statement.setString(4, assignment.workDate().toString());
                    setNullableString(statement, 5, assignment.note());
                    statement.addBatch();
                }
                statement.executeBatch();
            }
            return assignments.size();
        });
    }

    private ModuleRow createStoreSchedule(List<String> values) {
        if (actorUserId > 0) {
            requireAdministrator();
        }
        requireSize("UC-03", values, 5);
        if (!"PLANNED".equals(values.get(3))) {
            throw new IllegalArgumentException(Localization.text(
                    "Lịch phân công mới chỉ được tạo với trạng thái PLANNED."));
        }
        LocalDate workDate = parseIsoDate(values.get(0), "Ngày làm");
        VietnamDate.requireSchedulingDate(workDate, "Ngày làm");
        LocalDate weekStart = workDate.minusDays(workDate.getDayOfWeek().getValue() - 1L);
        String shiftName = values.get(1).trim();
        String employeeName = values.get(2).trim();
        String note = values.get(4).trim();

        long employeeId = resolveId("SELECT employee_id FROM employees WHERE full_name = ? ORDER BY employee_id", employeeName);
        long shiftId = resolveId("SELECT shift_id FROM shifts WHERE shift_name = ? ORDER BY shift_id", shiftName);

        String finalNote = validateScheduleAndAvailability(employeeId, employeeName, shiftId, workDate, note, -1L);
        long assignmentId = transaction(connection -> {
            long scheduleId = ensureWorkSchedule(connection, weekStart);
            requireOpenStoreSchedule(connection, scheduleId);
            reopenStoreSchedule(connection, scheduleId);
            return insert(connection, """
                    INSERT INTO schedule_assignments
                        (schedule_id, employee_id, shift_id, work_date, status, note)
                    VALUES (?, ?, ?, ?, 'PLANNED', ?)
                    """, st -> {
                st.setLong(1, scheduleId);
                st.setLong(2, employeeId);
                st.setLong(3, shiftId);
                st.setString(4, workDate.toString());
                setNullableString(st, 5, finalNote);
            });
        });
        return row(assignmentId, List.of(workDate.toString(), shiftName, employeeName, "Chờ", finalNote));
    }

    private ModuleRow updateStoreSchedule(long assignmentId, List<String> values) {
        if (actorUserId > 0) {
            requireAdministrator();
        }
        requireSize("UC-03", values, 5);
        LocalDate workDate = parseIsoDate(values.get(0), "Ngày làm");
        VietnamDate.requireSchedulingDate(workDate, "Ngày làm");
        LocalDate weekStart = workDate.minusDays(workDate.getDayOfWeek().getValue() - 1L);
        String shiftName = values.get(1).trim();
        String employeeName = values.get(2).trim();
        String note = values.get(4).trim();

        long employeeId = resolveId("SELECT employee_id FROM employees WHERE full_name = ? ORDER BY employee_id", employeeName);
        long shiftId = resolveId("SELECT shift_id FROM shifts WHERE shift_name = ? ORDER BY shift_id", shiftName);

        String finalNote = validateScheduleAndAvailability(employeeId, employeeName, shiftId, workDate, note, assignmentId);
        transaction(connection -> {
            long sourceScheduleId = findStoreScheduleId(connection, assignmentId);
            lockStoreSchedule(connection, sourceScheduleId);
            try (PreparedStatement statement = connection.prepareStatement("""
                    SELECT schedule_id, work_date, status, has_attendance
                    FROM schedule_assignments
                    WHERE assignment_id = ?
                    FOR UPDATE
                    """)) {
                statement.setLong(1, assignmentId);
                try (ResultSet resultSet = statement.executeQuery()) {
                    if (!resultSet.next()) {
                        throw new IllegalArgumentException("Không tìm thấy ca làm cần chỉnh sửa.");
                    }
                    if (resultSet.getLong("schedule_id") != sourceScheduleId
                            || !List.of("PLANNED", "CONFIRMED").contains(resultSet.getString("status"))
                            || resultSet.getBoolean("has_attendance")
                            || resultSet.getDate("work_date").toLocalDate().isBefore(VietnamDate.today())) {
                        throw new IllegalArgumentException("Chỉ được chỉnh sửa ca ở trạng thái chờ.");
                    }
                }
            }
            requireOpenStoreSchedule(connection, sourceScheduleId);
            long scheduleId = ensureWorkSchedule(connection, weekStart);
            if (scheduleId != sourceScheduleId) {
                requireOpenStoreSchedule(connection, scheduleId);
            }
            reopenStoreSchedule(connection, sourceScheduleId);
            if (scheduleId != sourceScheduleId) {
                reopenStoreSchedule(connection, scheduleId);
            }
            execute(connection, """
                    UPDATE schedule_assignments
                    SET schedule_id = ?, employee_id = ?, shift_id = ?, work_date = ?,
                        status = 'PLANNED', note = ?
                    WHERE assignment_id = ?
                    """, st -> {
                st.setLong(1, scheduleId);
                st.setLong(2, employeeId);
                st.setLong(3, shiftId);
                st.setString(4, workDate.toString());
                setNullableString(st, 5, finalNote);
                st.setLong(6, assignmentId);
            });
            return null;
        });
        return row(assignmentId, List.of(workDate.toString(), shiftName, employeeName, "Chờ", finalNote));
    }

    private String validateScheduleAndAvailability(long employeeId, String employeeName,
                                                   long shiftId, LocalDate workDate, String note, long excludeAssignmentId) {
        try (Connection connection = DatabaseConnection.getConnection()) {
            return validateScheduleAndAvailability(
                    connection, employeeId, employeeName, shiftId, workDate, note, excludeAssignmentId);
        } catch (SQLException e) {
            throw new DataAccessException("Không thể kiểm tra ràng buộc lịch làm.", e);
        }
    }

    private String validateScheduleAndAvailability(
            Connection connection, long employeeId, String employeeName,
            long shiftId, LocalDate workDate, String note, long excludeAssignmentId) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement("""
                SELECT s2.shift_name
                FROM schedule_assignments sa
                JOIN shifts s1 ON s1.shift_id = ?
                JOIN shifts s2 ON sa.shift_id = s2.shift_id
                WHERE sa.employee_id = ? AND sa.work_date = ?
                  AND sa.assignment_id <> ?
                  AND sa.status <> 'CANCELLED'
                  AND s1.start_time < s2.end_time AND s1.end_time > s2.start_time
                """)) {
            statement.setLong(1, shiftId);
            statement.setLong(2, employeeId);
            statement.setString(3, workDate.toString());
            statement.setLong(4, excludeAssignmentId);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    throw new IllegalArgumentException(
                            Localization.text("Trùng lịch: Nhân viên ") + employeeName
                                    + Localization.text(" đã được xếp '") + resultSet.getString(1)
                                    + Localization.text("' trùng giờ vào ngày ") + workDate + ".");
                }
            }
        }

        try (PreparedStatement statement = connection.prepareStatement("""
                SELECT COUNT(*) FROM employee_availabilities ea
                JOIN shifts s ON s.shift_id = ?
                WHERE ea.employee_id = ? AND ea.available_date = ?
                  AND ea.start_time <= s.start_time AND ea.end_time >= s.end_time
                """)) {
            statement.setLong(1, shiftId);
            statement.setLong(2, employeeId);
            statement.setString(3, workDate.toString());
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next() && resultSet.getInt(1) == 0
                        && !note.contains("[Ngoài giờ đăng ký rảnh]")) {
                    return note.isEmpty()
                            ? "[Ngoài giờ đăng ký rảnh]"
                            : note + " [Ngoài giờ đăng ký rảnh]";
                }
            }
        }
        return note;
    }

    private long resolveActiveScheduleEmployeeId(Connection connection, String employeeName)
            throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement("""
                SELECT e.employee_id
                FROM employees e
                JOIN roles r ON r.role_id = e.role_id
                WHERE e.full_name = ? AND e.is_active = 1
                  AND e.employee_code IS NOT NULL AND e.username IS NOT NULL
                  AND r.role_code = 'STAFF'
                ORDER BY e.employee_id
                """)) {
            statement.setString(1, employeeName);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    throw new IllegalArgumentException(
                            Localization.text("Không tìm thấy nhân viên đang hoạt động: ") + employeeName);
                }
                long employeeId = resultSet.getLong("employee_id");
                if (resultSet.next()) {
                    throw new IllegalArgumentException(
                            Localization.text("Tên nhân viên bị trùng, không thể phân công: ") + employeeName);
                }
                return employeeId;
            }
        }
    }

    private ResolvedStoreShift resolveStoreShift(Connection connection, StoreShift shift) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement("""
                SELECT shift_id, shift_name
                FROM shifts
                WHERE is_active = 1 AND start_time = ? AND end_time = ?
                ORDER BY shift_id
                """)) {
            statement.setTime(1, java.sql.Time.valueOf(shift.startTime()));
            statement.setTime(2, java.sql.Time.valueOf(shift.endTime()));
            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    throw new IllegalArgumentException(Localization.text(
                            "Không tìm thấy ca đang hoạt động khớp với khung giờ đã cấu hình.")
                            + " " + shift.startTime() + "–" + shift.endTime());
                }
                ResolvedStoreShift resolved = new ResolvedStoreShift(
                        resultSet.getLong("shift_id"), resultSet.getString("shift_name"));
                if (resultSet.next()) {
                    throw new IllegalArgumentException(Localization.text(
                            "Bảng shifts có nhiều ca trùng khung giờ đã cấu hình."));
                }
                return resolved;
            }
        }
    }

    @Override
    public void confirmScheduleWeek(UUID assignmentId) {
        requireAdministrator();
        long numericAssignmentId = numericId(assignmentId);
        transaction(connection -> {
            long scheduleId = findStoreScheduleId(connection, numericAssignmentId);
            String scheduleStatus = lockStoreSchedule(connection, scheduleId);
            if (!"DRAFT".equals(scheduleStatus)) {
                throw new IllegalArgumentException("Lịch này đã được admin xác nhận.");
            }
            try (PreparedStatement statement = connection.prepareStatement("""
                    SELECT schedule_id, status, work_date, has_attendance
                    FROM schedule_assignments
                    WHERE assignment_id = ?
                    FOR UPDATE
                    """)) {
                statement.setLong(1, numericAssignmentId);
                try (ResultSet resultSet = statement.executeQuery()) {
                    if (!resultSet.next()) {
                        throw new IllegalArgumentException("Không tìm thấy lịch làm đã chọn.");
                    }
                    if (!"PLANNED".equals(resultSet.getString("status"))
                            || resultSet.getBoolean("has_attendance")
                            || resultSet.getDate("work_date").toLocalDate()
                                    .isBefore(VietnamDate.today())) {
                        throw new IllegalArgumentException(
                                "Chỉ lịch ở trạng thái chờ mới được admin xác nhận.");
                    }
                    if (resultSet.getLong("schedule_id") != scheduleId) {
                        throw new IllegalArgumentException("Lịch làm đã thay đổi. Hãy tải lại trang.");
                    }
                }
            }
            int scheduledAssignments = queryInt(connection, """
                    SELECT COUNT(*) FROM schedule_assignments
                    WHERE schedule_id = ? AND status = 'PLANNED'
                      AND has_attendance = FALSE AND work_date >= ?
                    """, statement -> {
                statement.setLong(1, scheduleId);
                statement.setObject(2, VietnamDate.today());
            });
            if (scheduledAssignments == 0) {
                throw new IllegalArgumentException("Tuần này không còn ca chờ để xác nhận.");
            }
            execute(connection, """
                    UPDATE work_schedules SET status = 'PUBLISHED' WHERE schedule_id = ?
                    """, statement -> statement.setLong(1, scheduleId));
            return null;
        });
    }

    @Override
    public boolean canAdminConfirmScheduleWeek(UUID assignmentId) {
        if (actorUserId > 0) {
            requireAdministrator();
        }
        long numericAssignmentId = numericId(assignmentId);
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement("""
                     SELECT EXISTS (
                         SELECT 1
                         FROM schedule_assignments a
                         JOIN work_schedules ws ON ws.schedule_id = a.schedule_id
                         WHERE a.assignment_id = ? AND a.status = 'PLANNED'
                           AND a.has_attendance = FALSE AND a.work_date >= ?
                           AND ws.status = 'DRAFT'
                           AND EXISTS (
                               SELECT 1 FROM schedule_assignments candidate
                               WHERE candidate.schedule_id = ws.schedule_id
                                 AND candidate.status = 'PLANNED'
                                 AND candidate.has_attendance = FALSE
                                 AND candidate.work_date >= ?
                           )
                     )
                     """)) {
            statement.setLong(1, numericAssignmentId);
            statement.setObject(2, VietnamDate.today());
            statement.setObject(3, VietnamDate.today());
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() && resultSet.getBoolean(1);
            }
        } catch (SQLException exception) {
            throw friendly(exception, "Không thể kiểm tra quyền xác nhận lịch cửa hàng.");
        }
    }

    @Override
    public boolean canConfirmEmployeeSchedule(UUID assignmentId) {
        requireStaffScheduleActor();
        long numericAssignmentId = numericId(assignmentId);
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement("""
                     SELECT EXISTS (
                         SELECT 1
                         FROM schedule_assignments a
                         JOIN work_schedules ws ON ws.schedule_id = a.schedule_id
                         WHERE a.assignment_id = ? AND a.employee_id = ?
                           AND a.status = 'PLANNED' AND a.has_attendance = FALSE
                           AND NOT (%s)
                           AND a.work_date >= ?
                           AND ws.status = 'PUBLISHED'
                     )
                     """.formatted(scheduleAcknowledged("a.note")))) {
            statement.setLong(1, numericAssignmentId);
            statement.setLong(2, actorUserId);
            statement.setObject(3, VietnamDate.today());
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() && resultSet.getBoolean(1);
            }
        } catch (SQLException exception) {
            throw friendly(exception, "Không thể kiểm tra trạng thái xác nhận lịch.");
        }
    }

    @Override
    public void confirmEmployeeSchedule(UUID assignmentId) {
        requireStaffScheduleActor();
        long numericAssignmentId = numericId(assignmentId);
        LocalDate today = VietnamDate.today();
        transaction(connection -> {
            long scheduleId = findStoreScheduleId(connection, numericAssignmentId);
            if (!"PUBLISHED".equals(lockStoreSchedule(connection, scheduleId))) {
                throw new IllegalArgumentException(
                        "Chỉ xác nhận được sau khi admin xác nhận lịch cửa hàng.");
            }
            try (PreparedStatement statement = connection.prepareStatement("""
                    SELECT schedule_id, status, work_date, has_attendance, %s AS acknowledged
                    FROM schedule_assignments
                    WHERE assignment_id = ? AND employee_id = ?
                    FOR UPDATE
                    """.formatted(scheduleAcknowledged("note")))) {
                statement.setLong(1, numericAssignmentId);
                statement.setLong(2, actorUserId);
                try (ResultSet resultSet = statement.executeQuery()) {
                    if (!resultSet.next()) {
                        throw new IllegalArgumentException("Không tìm thấy ca làm của nhân viên hiện tại.");
                    }
                    if (resultSet.getLong("schedule_id") != scheduleId
                            || !"PLANNED".equals(resultSet.getString("status"))
                            || resultSet.getBoolean("acknowledged")
                            || resultSet.getBoolean("has_attendance")
                            || resultSet.getDate("work_date").toLocalDate().isBefore(today)) {
                        throw new IllegalArgumentException("Ca làm này không còn ở trạng thái chờ xác nhận.");
                    }
                }
            }
            String pendingAssignments = """
                    WHERE schedule_id = ? AND employee_id = ? AND status = 'PLANNED'
                      AND has_attendance = FALSE AND work_date >= ?
                      AND NOT (%s)
                    """.formatted(scheduleAcknowledged("note"));
            Binder pendingEmployee = statement -> {
                statement.setLong(1, scheduleId);
                statement.setLong(2, actorUserId);
                statement.setObject(3, today);
            };
            int fullNotes = queryInt(connection, "SELECT COUNT(*) FROM schedule_assignments "
                    + pendingAssignments + "AND CHAR_LENGTH(note) >= ?", statement -> {
                pendingEmployee.bind(statement);
                statement.setInt(4, SCHEDULE_NOTE_MAX_LENGTH);
            });
            if (fullNotes > 0) {
                throw new IllegalArgumentException(Localization.text(
                        "Hãy nhờ quản trị viên rút gọn ghi chú ca làm còn tối đa 254 ký tự rồi xác nhận lại."));
            }
            execute(connection, """
                    UPDATE schedule_assignments
                    SET note = CASE WHEN note IS NULL THEN CHAR(%d USING utf8mb4)
                                    ELSE CONCAT(CHAR(%d USING utf8mb4), note) END
                    """.formatted(SCHEDULE_ACK_WITHOUT_NOTE, SCHEDULE_ACK_WITH_NOTE)
                    + pendingAssignments, pendingEmployee);
            return null;
        });
    }

    private long ensureWorkSchedule(Connection connection, LocalDate weekStart) throws SQLException {
        try (PreparedStatement ps = connection.prepareStatement(
                "SELECT schedule_id FROM work_schedules WHERE week_start_date = ? FOR UPDATE")) {
            ps.setString(1, weekStart.toString());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getLong(1);
            }
        }
        long creatorId;
        try (PreparedStatement ps = connection.prepareStatement("""
                SELECT e.employee_id FROM employees e JOIN roles r ON r.role_id = e.role_id
                WHERE r.role_code = 'ADMIN' AND e.is_active = 1
                ORDER BY e.employee_id LIMIT 1
                """);
             ResultSet rs = ps.executeQuery()) {
            if (!rs.next()) throw new SQLException("Chưa có tài khoản quản trị đang hoạt động.");
            creatorId = rs.getLong(1);
        }
        return insert(connection,
                "INSERT INTO work_schedules (week_start_date, status, created_by) VALUES (?, 'DRAFT', ?)",
                st -> {
                    st.setString(1, weekStart.toString());
                    st.setLong(2, creatorId);
                });
    }

    private void requireStaffScheduleActor() {
        if (actorUserId < 1 || actorRole != UserRole.STAFF) {
            throw new SecurityException(Localization.text(
                    "Chỉ nhân viên được xác nhận lịch làm của chính mình."));
        }
    }

    private static String scheduleAcknowledged(String noteColumn) {
        return "COALESCE(ASCII(%s), 0) IN (%d, %d)".formatted(
                noteColumn, SCHEDULE_ACK_WITH_NOTE, SCHEDULE_ACK_WITHOUT_NOTE);
    }

    private static String plainScheduleNote(String noteColumn) {
        return "CASE ASCII(%s) WHEN %d THEN SUBSTRING(%s, 2) WHEN %d THEN NULL ELSE %s END".formatted(
                noteColumn, SCHEDULE_ACK_WITH_NOTE, noteColumn, SCHEDULE_ACK_WITHOUT_NOTE, noteColumn);
    }

    private int queryInt(Connection connection, String sql, Binder binder) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            binder.bind(statement);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    throw new SQLException("Count query returned no result.");
                }
                return resultSet.getInt(1);
            }
        }
    }

    private long findStoreScheduleId(Connection connection, long assignmentId) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT schedule_id FROM schedule_assignments WHERE assignment_id = ?")) {
            statement.setLong(1, assignmentId);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    throw new IllegalArgumentException("Không tìm thấy ca làm đã chọn.");
                }
                return resultSet.getLong("schedule_id");
            }
        }
    }

    private String lockStoreSchedule(Connection connection, long scheduleId) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT status FROM work_schedules WHERE schedule_id = ? FOR UPDATE")) {
            statement.setLong(1, scheduleId);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    throw new IllegalArgumentException("Không tìm thấy lịch cửa hàng.");
                }
                return resultSet.getString("status");
            }
        }
    }

    private void requireOpenStoreSchedule(Connection connection, long scheduleId) throws SQLException {
        String scheduleStatus = lockStoreSchedule(connection, scheduleId);
        if ("CANCELLED".equals(scheduleStatus)) {
            throw new IllegalArgumentException("Lịch tuần đã bị hủy.");
        }
        if ("PUBLISHED".equals(scheduleStatus)) {
            int pendingAssignments = queryInt(connection, """
                    SELECT COUNT(*) FROM schedule_assignments
                    WHERE schedule_id = ? AND status = 'PLANNED'
                      AND has_attendance = FALSE AND work_date >= ?
                      AND NOT (%s)
                    """.formatted(scheduleAcknowledged("note")), statement -> {
                statement.setLong(1, scheduleId);
                statement.setObject(2, VietnamDate.today());
            });
            if (pendingAssignments == 0) {
                throw new IllegalArgumentException(
                        "Lịch tuần đã được admin và toàn bộ nhân viên xác nhận nên không thể sửa.");
            }
        }
    }

    private void reopenStoreSchedule(Connection connection, long scheduleId) throws SQLException {
        execute(connection, "UPDATE work_schedules SET status = 'DRAFT' WHERE schedule_id = ?",
                statement -> statement.setLong(1, scheduleId));
        execute(connection, """
                UPDATE schedule_assignments
                SET status = 'PLANNED', note = %s
                WHERE schedule_id = ? AND (status = 'CONFIRMED' OR (status = 'PLANNED' AND %s))
                  AND has_attendance = FALSE AND work_date >= ?
                """.formatted(plainScheduleNote("note"), scheduleAcknowledged("note")), statement -> {
            statement.setLong(1, scheduleId);
            statement.setObject(2, VietnamDate.today());
        });
    }

    private void deleteStoreSchedule(long assignmentId) {
        transaction(connection -> {
            long scheduleId = findStoreScheduleId(connection, assignmentId);
            lockStoreSchedule(connection, scheduleId);
            try (PreparedStatement statement = connection.prepareStatement("""
                    SELECT schedule_id, work_date, status, has_attendance
                    FROM schedule_assignments
                    WHERE assignment_id = ?
                    FOR UPDATE
                    """)) {
                statement.setLong(1, assignmentId);
                try (ResultSet resultSet = statement.executeQuery()) {
                    if (!resultSet.next()) {
                        throw new IllegalArgumentException("Không tìm thấy ca làm cần xóa.");
                    }
                    if (resultSet.getLong("schedule_id") != scheduleId
                            || !List.of("PLANNED", "CONFIRMED").contains(resultSet.getString("status"))
                            || resultSet.getBoolean("has_attendance")
                            || resultSet.getDate("work_date").toLocalDate()
                                    .isBefore(VietnamDate.today())) {
                        throw new IllegalArgumentException("Chỉ được xóa ca ở trạng thái chờ.");
                    }
                }
            }
            requireOpenStoreSchedule(connection, scheduleId);
            reopenStoreSchedule(connection, scheduleId);
            execute(connection, "DELETE FROM schedule_assignments WHERE assignment_id = ?",
                    statement -> statement.setLong(1, assignmentId));
            return null;
        });
    }

    // --- UC-04: Quản lý bảng chấm công ---
    private ModuleRow createAttendance(List<String> values) {
        requireSize("UC-04", values, 5);
        requireAttendanceActor();
        String employeeName = values.get(0).trim();
        String shiftName = values.get(1).trim();
        String checkIn = values.get(2).trim();
        String checkOut = values.get(3).trim();
        String note = values.get(4).trim();

        if (checkIn.isEmpty()) {
            throw new IllegalArgumentException("Giờ vào (YYYY-MM-DD HH:mm) là bắt buộc.");
        }
        LocalDate workDate;
        try {
            workDate = LocalDateTime.parse(checkIn.replace(' ', 'T')).toLocalDate();
        } catch (DateTimeParseException exception) {
            throw new IllegalArgumentException("Giờ vào phải đúng định dạng YYYY-MM-DD HH:mm.", exception);
        }
        long assignmentId = transaction(connection -> {
            long id = resolveAttendanceAssignmentId(connection, employeeName, shiftName, workDate);
            saveAttendance(connection, id, false, checkIn, checkOut, note);
            return id;
        });
        return row(assignmentId, List.of(employeeName, shiftName, checkIn, checkOut, note));
    }

    private ModuleRow updateAttendance(long assignmentId, List<String> values) {
        requireSize("UC-04", values, 5);
        requireAttendanceActor();
        String employeeName = values.get(0).trim();
        String shiftName = values.get(1).trim();
        String checkIn = values.get(2).trim();
        String checkOut = values.get(3).trim();
        String note = values.get(4).trim();

        transaction(connection -> {
            saveAttendance(connection, assignmentId, true, checkIn, checkOut, note);
            return null;
        });
        return row(assignmentId, List.of(employeeName, shiftName, checkIn, checkOut, note));
    }

    private void saveAttendance(Connection connection, long assignmentId, boolean existing,
            String checkIn, String checkOut, String note) throws SQLException {
        int affected = execute(connection, """
                UPDATE schedule_assignments
                SET has_attendance = TRUE, check_in_at = ?, check_out_at = ?, attendance_note = ?,
                    status = CASE WHEN ? THEN 'COMPLETED' ELSE status END
                WHERE assignment_id = ? AND has_attendance = ?
                """, statement -> {
            statement.setString(1, checkIn);
            setNullableString(statement, 2, checkOut);
            setNullableString(statement, 3, note);
            statement.setBoolean(4, !checkOut.isEmpty());
            statement.setLong(5, assignmentId);
            statement.setBoolean(6, existing);
        });
        if (affected == 0) {
            throw new IllegalArgumentException(existing ? "Bản chấm công không tồn tại."
                    : "Ca làm đã có dữ liệu chấm công.");
        }
    }

    private long resolveAttendanceAssignmentId(Connection connection, String employeeName, String shiftName,
            LocalDate workDate) throws SQLException {
        try (PreparedStatement ps = connection.prepareStatement("""
                     SELECT sa.assignment_id
                     FROM schedule_assignments sa
                     JOIN employees e ON e.employee_id = sa.employee_id
                     JOIN shifts s ON s.shift_id = sa.shift_id
                     WHERE e.full_name = ? AND s.shift_name = ? AND sa.work_date = ? AND sa.status <> 'CANCELLED'
                     LIMIT 2 FOR UPDATE
                     """)) {
            ps.setString(1, employeeName);
            ps.setString(2, shiftName);
            ps.setObject(3, workDate);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new IllegalArgumentException(Localization.text(
                            "Không tìm thấy ca được phân phù hợp cho nhân viên %s vào ngày %s.")
                            .formatted(employeeName, workDate));
                }
                long assignmentId = rs.getLong(1);
                if (rs.next()) {
                    throw new IllegalArgumentException("Có nhiều ca được phân trùng nhân viên, tên ca và ngày làm.");
                }
                return assignmentId;
            }
        }
    }

    private static LocalDate parseIsoDate(String raw, String label) {
        try {
            return LocalDate.parse(raw.trim());
        } catch (java.time.format.DateTimeParseException e) {
            throw new IllegalArgumentException(Localization.text(
                    "%s phải đúng định dạng YYYY-MM-DD (ví dụ: 2026-11-20).").formatted(Localization.text(label)));
        }
    }

    private static java.time.LocalTime parseIsoTime(String raw, String label) {
        try {
            String trimmed = raw.trim();
            if (trimmed.length() == 5) trimmed += ":00";
            return java.time.LocalTime.parse(trimmed);
        } catch (java.time.format.DateTimeParseException e) {
            throw new IllegalArgumentException(Localization.text(
                    "%s phải đúng định dạng HH:mm (ví dụ: 08:00).").formatted(Localization.text(label)));
        }
    }

    private void deleteCategory(long categoryId) {
        try (Connection connection = DatabaseConnection.getConnection()) {
            execute(connection, "DELETE FROM product_categories WHERE category_id = ?",
                    statement -> statement.setLong(1, categoryId));
        } catch (SQLException exception) {
            if (exception.getErrorCode() == MYSQL_ROW_IS_REFERENCED) {
                throw new IllegalArgumentException(Localization.text(
                        "Không thể xóa danh mục vì còn sản phẩm hoặc dữ liệu khác đang tham chiếu."), exception);
            }
            throw friendly(exception, "Không thể xóa danh mục.");
        }
    }

    static void requireProductHasNoOperationalHistory(
            boolean hasSales, boolean hasReceiptDrafts, boolean hasInventoryBatches) {
        if (hasSales || hasReceiptDrafts || hasInventoryBatches) {
            throw new IllegalArgumentException(Localization.text(
                    "Không thể xóa sản phẩm vì đã có đơn hàng hoặc lịch sử nhập kho, điều chỉnh hay kiểm kê."));
        }
    }

    private ModuleRow createCategory(List<String> values) {
        validateCategoryFields(values);
        boolean active = parseStatus(values.get(2));
        long id = insert("""
                INSERT INTO product_categories (category_name, description, is_active)
                VALUES (?, ?, ?)
                """, statement -> {
            statement.setString(1, values.get(0).trim());
            setNullableString(statement, 2, values.get(1));
            statement.setBoolean(3, active);
        });
        return row(id, List.of(values.get(0).trim(), values.get(1).trim(),
                active ? "ACTIVE" : "INACTIVE"));
    }

    private ModuleRow updateCategory(long id, List<String> values) {
        validateCategoryFields(values);
        boolean active = parseStatus(values.get(2));
        execute("""
                UPDATE product_categories SET category_name = ?, description = ?, is_active = ?
                WHERE category_id = ?
                """, statement -> {
            statement.setString(1, values.get(0).trim());
            setNullableString(statement, 2, values.get(1));
            statement.setBoolean(3, active);
            statement.setLong(4, id);
        });
        return row(id, List.of(values.get(0).trim(), values.get(1).trim(),
                active ? "ACTIVE" : "INACTIVE"));
    }

    private void validateCategoryFields(List<String> values) {
        requireSize("UC-07", values, 3);
        if (values.get(0).isBlank()) {
            throw new IllegalArgumentException("Tên danh mục không được để trống.");
        }
        if (values.get(0).trim().length() > 100 || values.get(1).length() > 255) {
            throw new IllegalArgumentException("Tên danh mục hoặc mô tả vượt quá độ dài cho phép.");
        }
        parseStatus(values.get(2));
    }

    private ModuleRow createProduct(List<String> values) {
        validateProductFields(values);
        java.math.BigDecimal unitPrice = parseUnitPrice(values.get(5));
        long productId = transaction(connection -> {
            long categoryId = resolveProductCategoryId(connection, values.get(2).trim(), null);
            long id = insert(connection, """
                    INSERT INTO products
                        (category_id, product_code, product_name, dosage_form, unit_name,
                         selling_price, requires_prescription, is_active, minimum_age_years)
                    VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                    """, statement -> {
                statement.setLong(1, categoryId);
                statement.setString(2, values.get(0).trim());
                statement.setString(3, values.get(1).trim());
                setNullableString(statement, 4, values.get(3));
                statement.setString(5, values.get(4).trim());
                statement.setBigDecimal(6, unitPrice);
                statement.setBoolean(7, parsePrescription(values.get(6)));
                statement.setBoolean(8, parseStatus(values.get(7)));
                statement.setInt(9, parseMinimumAge(values.get(9)));
            });
            synchronizeProductSuppliers(connection, id, values.get(8));
            validateUniqueProductNamePerSupplier(connection, id);
            replaceProductIngredients(connection, id, values.get(10));
            return id;
        });
        return row(productId, productRowValues(values));
    }

    private ModuleRow updateProduct(long id, List<String> values) {
        validateProductFields(values);
        java.math.BigDecimal unitPrice = parseUnitPrice(values.get(5));
        transaction(connection -> {
            long categoryId = resolveProductCategoryId(connection, values.get(2).trim(), id);
            execute(connection, """
                    UPDATE products SET category_id = ?, product_code = ?, product_name = ?,
                           dosage_form = ?, unit_name = ?, selling_price = ?, requires_prescription = ?,
                           is_active = ?, minimum_age_years = ?
                    WHERE product_id = ?
                    """, statement -> {
                statement.setLong(1, categoryId);
                statement.setString(2, values.get(0).trim());
                statement.setString(3, values.get(1).trim());
                setNullableString(statement, 4, values.get(3));
                statement.setString(5, values.get(4).trim());
                statement.setBigDecimal(6, unitPrice);
                statement.setBoolean(7, parsePrescription(values.get(6)));
                statement.setBoolean(8, parseStatus(values.get(7)));
                statement.setInt(9, parseMinimumAge(values.get(9)));
                statement.setLong(10, id);
            });
            synchronizeProductSuppliers(connection, id, values.get(8));
            validateUniqueProductNamePerSupplier(connection, id);
            replaceProductIngredients(connection, id, values.get(10));
            return null;
        });
        return row(id, productRowValues(values));
    }

    private void validateProductFields(List<String> values) {
        requireSize("UC-08", values, 12);
        if (values.get(0).isBlank() || values.get(1).isBlank() || values.get(2).isBlank() || values.get(4).isBlank()) {
            throw new IllegalArgumentException("Tên sản phẩm, danh mục và đơn vị tính là bắt buộc.");
        }
        if (!values.get(0).trim().matches("SP\\d{4}")) {
            throw new IllegalArgumentException(Localization.text(
                    "Mã sản phẩm phải có định dạng SP + 4 chữ số (ví dụ SP0001)."));
        }
        requireFieldLength(values.get(0).trim(), 30, "Mã sản phẩm");
        requireFieldLength(values.get(1).trim(), 180, "Tên sản phẩm");
        requireFieldLength(values.get(3), 80, "Dạng bào chế");
        requireFieldLength(values.get(4).trim(), 30, "Đơn vị tính");
        if (parseUnitPrice(values.get(5)).signum() <= 0) {
            throw new IllegalArgumentException(Localization.text("Giá bán là bắt buộc và phải lớn hơn 0."));
        }
        parsePrescription(values.get(6));
        parseStatus(values.get(7));
        parseMinimumAge(values.get(9));
        parseProductIngredients(values.get(10));
    }

    private List<String> productRowValues(List<String> values) {
        List<String> rowValues = new ArrayList<>(values.subList(0, 10));
        rowValues.add(String.join("; ", parseProductIngredients(values.get(10))));
        rowValues.add(serializeSupplierPurchasePrices(values.get(11)));
        return List.copyOf(rowValues);
    }

    private long resolveProductCategoryId(Connection connection, String categoryName, Long productId)
            throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement("""
                SELECT category_id, is_active FROM product_categories
                WHERE category_name = ?
                FOR UPDATE
                """)) {
            statement.setString(1, categoryName);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    throw new IllegalArgumentException("Related record not found: " + categoryName);
                }
                long categoryId = resultSet.getLong(1);
                boolean active = resultSet.getBoolean(2);
                if (resultSet.next()) {
                    throw new IllegalArgumentException("Related record name is ambiguous: " + categoryName);
                }
                if (!active) {
                    if (productId == null) {
                        throw new IllegalArgumentException(Localization.text(
                                "Không thể gán danh mục đã ngừng hoạt động cho sản phẩm."));
                    }
                    try (PreparedStatement product = connection.prepareStatement(
                            "SELECT category_id FROM products WHERE product_id = ? FOR UPDATE")) {
                        product.setLong(1, productId);
                        try (ResultSet currentProduct = product.executeQuery()) {
                            if (!currentProduct.next() || currentProduct.getLong(1) != categoryId) {
                                throw new IllegalArgumentException(Localization.text(
                                        "Không thể gán danh mục đã ngừng hoạt động cho sản phẩm."));
                            }
                        }
                    }
                }
                return categoryId;
            }
        }
    }

    public static Map<String, BigDecimal> parseSupplierPurchasePrices(String raw) {
        if (raw == null || raw.isBlank()) {
            return Map.of();
        }
        Map<String, BigDecimal> prices = new LinkedHashMap<>();
        Set<String> normalizedCodes = new LinkedHashSet<>();
        for (String part : raw.split(";", -1)) {
            String entry = part.trim();
            int separator = entry.indexOf('=');
            if (separator <= 0 || separator != entry.lastIndexOf('=')
                    || separator == entry.length() - 1) {
                throw new IllegalArgumentException("Giá nhập phải có định dạng mã NCC = giá USD.");
            }
            String code = entry.substring(0, separator).trim();
            String priceText = entry.substring(separator + 1).trim();
            if (code.isEmpty() || code.length() > 20 || code.chars().anyMatch(Character::isWhitespace)) {
                throw new IllegalArgumentException("Mã nhà cung cấp trong giá nhập không hợp lệ.");
            }
            if (!normalizedCodes.add(code.toLowerCase(Locale.ROOT))) {
                throw new IllegalArgumentException("Giá nhập nhà cung cấp bị trùng.");
            }
            try {
                prices.put(code, parseUnitPrice(priceText));
            } catch (IllegalArgumentException exception) {
                throw new IllegalArgumentException(Localization.text(
                        "Giá nhập phải là số hợp lệ (ví dụ: 1.25 USD)."), exception);
            }
        }
        return Map.copyOf(prices);
    }

    private String serializeSupplierPurchasePrices(String raw) {
        return parseSupplierPurchasePrices(raw).entrySet().stream()
                .map(entry -> entry.getKey() + "=" + entry.getValue().toPlainString())
                .collect(Collectors.joining(";"));
    }

    public static List<String> parseProductIngredients(String raw) {
        if (raw == null || raw.isBlank()) {
            return List.of();
        }
        List<String> ingredients = new ArrayList<>();
        Set<String> normalizedIngredients = new LinkedHashSet<>();
        for (String part : raw.split(";", -1)) {
            String ingredient = part.trim();
            if (ingredient.isEmpty()) {
                throw new IllegalArgumentException("Hoạt chất không được để trống giữa các dấu chấm phẩy.");
            }
            requireFieldLength(ingredient, 120, "Hoạt chất");
            if (!normalizedIngredients.add(ingredient.toLowerCase(Locale.ROOT))) {
                throw new IllegalArgumentException("Hoạt chất bị trùng.");
            }
            ingredients.add(ingredient);
        }
        return List.copyOf(ingredients);
    }

    static int parseMinimumAge(String raw) {
        if (raw == null || raw.isBlank()) {
            return 0;
        }
        try {
            int age = Integer.parseInt(raw.trim());
            if (age < 0 || age > 120) {
                throw new IllegalArgumentException("Tuổi tối thiểu phải là số nguyên từ 0 đến 120.");
            }
            return age;
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("Tuổi tối thiểu phải là số nguyên từ 0 đến 120.", exception);
        }
    }

    public static java.math.BigDecimal parseUnitPrice(String raw) {
        if (raw == null || raw.isBlank()) {
            return java.math.BigDecimal.ZERO;
        }
        try {
            String cleaned = raw.replace("VNĐ", "").replace("VND", "").replace("USD", "")
                    .replace("đ", "").replace("₫", "")
                    .replaceAll("\\s+", "");
            if (cleaned.startsWith("-")) {
                throw new IllegalArgumentException("Giá bán không được âm.");
            }
            if (cleaned.matches("\\d+(?:[.,]\\d{1,2})?")) {
                cleaned = cleaned.replace(',', '.');
            } else if (cleaned.matches("\\d{1,3}(?:\\.\\d{3})+(?:,\\d{1,2})?")) {
                cleaned = cleaned.replace(".", "").replace(',', '.');
            } else if (cleaned.matches("\\d{1,3}(?:,\\d{3})+(?:\\.\\d{1,2})?")) {
                cleaned = cleaned.replace(",", "");
            } else {
                throw new NumberFormatException();
            }
            java.math.BigDecimal price = new java.math.BigDecimal(cleaned)
                    .setScale(2);
            if (price.compareTo(new java.math.BigDecimal("9999999999.99")) > 0) {
                throw new IllegalArgumentException("Giá bán vượt quá giới hạn cho phép.");
            }
            return price;
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Giá bán phải là số hợp lệ (ví dụ: 25.00 USD).");
        }
    }
    private void synchronizeProductSuppliers(Connection connection, long productId, String supplierNames)
            throws SQLException {
        Set<Long> desiredSupplierIds = new LinkedHashSet<>();
        Set<String> normalizedNames = new LinkedHashSet<>();
        Set<Long> existingSupplierIds = new LinkedHashSet<>();
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT supplier_id FROM supplier_products WHERE product_id = ?")) {
            statement.setLong(1, productId);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    existingSupplierIds.add(resultSet.getLong(1));
                }
            }
        }
        if (supplierNames == null || supplierNames.isBlank()) {
            throw new IllegalArgumentException(Localization.text(
                    "Mỗi sản phẩm phải có ít nhất một nhà cung cấp."));
        }
        for (String part : supplierNames.split("\\s*\\|\\s*", -1)) {
            String name = part.trim();
            if (name.isEmpty()) {
                throw new IllegalArgumentException(Localization.text(
                        "Tên nhà cung cấp không được để trống giữa các dấu |."));
            }
            if (!normalizedNames.add(name.toLowerCase(Locale.ROOT))) {
                throw new IllegalArgumentException("Tên nhà cung cấp bị trùng.");
            }
            try (PreparedStatement statement = connection.prepareStatement(
                    "SELECT supplier_id, is_active FROM suppliers WHERE supplier_name = ?")) {
                statement.setString(1, name);
                try (ResultSet resultSet = statement.executeQuery()) {
                    if (!resultSet.next()) {
                        throw new IllegalArgumentException("Related record not found: " + name);
                    }
                    long supplierId = resultSet.getLong(1);
                    boolean active = resultSet.getBoolean(2);
                    if (resultSet.next()) {
                        throw new IllegalArgumentException("Related record name is ambiguous: " + name);
                    }
                    if (!active && !existingSupplierIds.contains(supplierId)) {
                        throw new IllegalArgumentException(Localization.text(
                                "Không thể liên kết nhà cung cấp đã ngừng hợp tác với sản phẩm."));
                    }
                    desiredSupplierIds.add(supplierId);
                }
            }
        }
        if (desiredSupplierIds.isEmpty()) {
            throw new IllegalArgumentException(Localization.text(
                    "Mỗi sản phẩm phải có ít nhất một nhà cung cấp."));
        }

        for (long existingSupplierId : existingSupplierIds) {
            if (!desiredSupplierIds.contains(existingSupplierId)) {
                execute(connection,
                        "DELETE FROM supplier_products WHERE supplier_id = ? AND product_id = ?",
                        statement -> {
                            statement.setLong(1, existingSupplierId);
                            statement.setLong(2, productId);
                        });
            }
        }
        for (long desiredSupplierId : desiredSupplierIds) {
            if (existingSupplierIds.contains(desiredSupplierId)) {
                continue;
            }
            execute(connection, """
                    INSERT INTO supplier_products (supplier_id, product_id, purchase_price)
                    VALUES (?, ?, 0)
                    """, statement -> {
                statement.setLong(1, desiredSupplierId);
                statement.setLong(2, productId);
            });
        }
    }

    private void validateUniqueProductNamePerSupplier(Connection connection, long productId)
            throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement("""
                SELECT 1
                FROM products candidate
                JOIN supplier_products candidate_supplier
                    ON candidate_supplier.product_id = candidate.product_id
                JOIN supplier_products existing_supplier
                    ON existing_supplier.supplier_id = candidate_supplier.supplier_id
                JOIN products existing_product
                    ON existing_product.product_id = existing_supplier.product_id
                WHERE candidate.product_id = ?
                  AND existing_product.product_id <> candidate.product_id
                  AND REPLACE(LOWER(existing_product.product_name), 'đ', 'd')
                      = REPLACE(LOWER(candidate.product_name), 'đ', 'd')
                LIMIT 1
                """)) {
            statement.setLong(1, productId);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    throw new IllegalArgumentException(Localization.text(
                            "Nhà cung cấp này đã có sản phẩm cùng tên."));
                }
            }
        }
    }

    private void replaceProductIngredients(Connection connection, long productId, String rawIngredients)
            throws SQLException {
        execute(connection, "DELETE FROM product_ingredients WHERE product_id = ?",
                statement -> statement.setLong(1, productId));
        for (String ingredient : parseProductIngredients(rawIngredients)) {
            execute(connection, """
                    INSERT INTO product_ingredients (product_id, ingredient_name)
                    VALUES (?, ?)
                    """, statement -> {
                statement.setLong(1, productId);
                statement.setString(2, ingredient);
            });
        }
    }

    private ModuleRow createSupplier(List<String> values) {
        validateSupplierFields(values);
        long id = insert("""
                INSERT INTO suppliers (supplier_code, supplier_name, phone, email, address, is_active)
                VALUES (?, ?, ?, ?, ?, ?)
                """, statement -> {
            statement.setString(1, values.get(0).trim());
            statement.setString(2, values.get(1).trim());
            setNullableString(statement, 3, values.get(2));
            setNullableString(statement, 4, values.get(3));
            setNullableString(statement, 5, values.get(4));
            statement.setBoolean(6, isActive(values.get(5)));
        });
        return row(id, values);
    }

    private ModuleRow updateSupplier(long id, List<String> values) {
        validateSupplierFields(values);
        execute("""
                UPDATE suppliers SET supplier_code = ?, supplier_name = ?, phone = ?, email = ?, address = ?, is_active = ?
                WHERE supplier_id = ?
                """, statement -> {
            statement.setString(1, values.get(0).trim());
            statement.setString(2, values.get(1).trim());
            setNullableString(statement, 3, values.get(2));
            setNullableString(statement, 4, values.get(3));
            setNullableString(statement, 5, values.get(4));
            statement.setBoolean(6, isActive(values.get(5)));
            statement.setLong(7, id);
        });
        return row(id, values);
    }

    public static void validateSupplierFields(List<String> values) {
        requireSize("UC-09", values, 6);
        String code = values.get(0).trim();
        String name = values.get(1).trim();
        String phone = values.get(2).trim();
        String email = values.get(3).trim();
        if (code.isEmpty() || name.isEmpty()) {
            throw new IllegalArgumentException("Mã nhà cung cấp và tên nhà cung cấp là bắt buộc.");
        }
        if (!code.matches("NCC\\d{3,4}")) {
            throw new IllegalArgumentException(Localization.text(
                    "Mã NCC phải có định dạng NCC + 4 chữ số (ví dụ NCC0001)."));
        }
        if (phone.isEmpty() && email.isEmpty()) {
            throw new IllegalArgumentException(Localization.text(
                    "Nhà cung cấp cần có ít nhất số điện thoại hoặc email."));
        }
        if (code.length() > 20 || name.length() > 150 || phone.length() > 20
                || email.length() > 120 || values.get(4).length() > 255) {
            throw new IllegalArgumentException("Thông tin nhà cung cấp vượt quá độ dài cho phép.");
        }
        if (code.chars().anyMatch(Character::isWhitespace)) {
            throw new IllegalArgumentException("Mã nhà cung cấp không được chứa khoảng trắng.");
        }
        if (code.indexOf(';') >= 0 || code.indexOf('=') >= 0) {
            throw new IllegalArgumentException(Localization.text(
                    "Mã nhà cung cấp không được chứa dấu ; hoặc =."));
        }
        if (name.indexOf('|') >= 0) {
            throw new IllegalArgumentException(Localization.text(
                    "Tên nhà cung cấp không được chứa dấu |."));
        }
        if (!phone.isEmpty()) {
            String digits = phone.replaceAll("\\D", "");
            if (!phone.matches("\\+?[0-9][0-9 ()-]*") || digits.length() < 7 || digits.length() > 15) {
                throw new IllegalArgumentException("Số điện thoại nhà cung cấp không hợp lệ.");
            }
        }
        if (!email.isEmpty()
                && (containsWhitespace(email) || !email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$"))) {
            throw new IllegalArgumentException("Email nhà cung cấp không hợp lệ.");
        }
        parseStatus(values.get(5));
    }

    private ModuleRow createLocation(List<String> values) {
        requireSize("UC-13", values, 4);
        validateLocation(values);
        long id = insert("""
                INSERT INTO warehouse_locations (location_code, location_name, description, is_active)
                VALUES (?, ?, ?, ?)
                """, statement -> {
            statement.setString(1, values.get(0).trim());
            statement.setString(2, values.get(1).trim());
            setNullableString(statement, 3, values.get(2));
            statement.setBoolean(4, isActive(values.get(3)));
        });
        return row(id, List.of(values.get(0).trim(), values.get(1).trim(), values.get(2).trim(),
                isActive(values.get(3)) ? "ACTIVE" : "INACTIVE"));
    }

    private ModuleRow updateLocation(long id, List<String> values) {
        requireSize("UC-13", values, 4);
        validateLocation(values);
        execute("""
                UPDATE warehouse_locations SET location_code = ?, location_name = ?,
                    description = ?, is_active = ? WHERE location_id = ?
                """, statement -> {
            statement.setString(1, values.get(0).trim());
            statement.setString(2, values.get(1).trim());
            setNullableString(statement, 3, values.get(2));
            statement.setBoolean(4, isActive(values.get(3)));
            statement.setLong(5, id);
        });
        return row(id, List.of(values.get(0).trim(), values.get(1).trim(), values.get(2).trim(),
                isActive(values.get(3)) ? "ACTIVE" : "INACTIVE"));
    }

    private void validateLocation(List<String> values) {
        if (values.get(0).isBlank() || values.get(1).isBlank()) {
            throw new IllegalArgumentException("Mã vị trí và tên vị trí kho không được để trống.");
        }
        if (values.get(0).trim().length() > 30 || values.get(1).trim().length() > 100
                || values.get(2).length() > 255) {
            throw new IllegalArgumentException("Mã, tên hoặc mô tả vị trí vượt quá độ dài cho phép.");
        }
        if (!"ACTIVE".equalsIgnoreCase(values.get(3))
                && !"INACTIVE".equalsIgnoreCase(values.get(3))) {
            throw new IllegalArgumentException("Trạng thái vị trí chỉ được là Đang sử dụng hoặc Ngừng sử dụng.");
        }
    }

    private ModuleRow createCustomer(List<String> values) {
        requireSize("UC-16", values, 9);
        CustomerBirthDate birthDate = validateCustomer(values);
        long initialPoints = parseInitialPoints(values.get(5));
        List<CustomerAllergy> allergies = parseCustomerAllergies(values.get(4));
        String status = normalizeCustomerStatus(values.get(6));
        return transaction(connection -> {
            String code = values.get(0).isBlank()
                    ? "KH" + Long.toUnsignedString(System.nanoTime(), 36).toUpperCase(Locale.ROOT)
                    : values.get(0).trim();
            long customerId = insert(connection, """
                    INSERT INTO customers
                        (customer_code, full_name, phone, email, date_of_birth,
                         date_of_birth_year, date_of_birth_month, loyalty_points,
                         is_active, is_blocked, block_reason)
                    VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                    """, statement -> {
                statement.setString(1, code);
                statement.setString(2, values.get(1));
                statement.setString(3, blankToNull(values.get(2)));
                statement.setString(4, blankToNull(values.get(3)));
                bindCustomerBirthDate(statement, 5, birthDate);
                statement.setLong(8, initialPoints);
                statement.setBoolean(9, customerIsActive(status));
                statement.setBoolean(10, customerIsBlocked(status));
                statement.setString(11, customerIsBlocked(status) ? blankToNull(values.get(7)) : null);
            });
            replaceAllergies(connection, customerId, allergies);
            return readUpdatedCustomer(connection, customerId, values, birthDate);
        });
    }

    private ModuleRow updateCustomer(long id, List<String> values) {
        return updateCustomer(id, values, true);
    }

    @Override
    public ModuleRow updateCustomerProfile(UUID customerId, List<String> values) {
        return updateCustomer(numericId(customerId), values, false);
    }

    @Override
    public void deleteCustomerWithoutSales(UUID customerId) {
        requireAdministrator();
        long id = numericId(customerId);
        transaction(connection -> {
            try (PreparedStatement customer = connection.prepareStatement(
                    "SELECT customer_id FROM customers WHERE customer_id = ? FOR UPDATE")) {
                customer.setLong(1, id);
                try (ResultSet row = customer.executeQuery()) {
                    if (!row.next()) {
                        throw new IllegalStateException(Localization.text("Không tìm thấy hồ sơ khách hàng."));
                    }
                }
            }
            // Checkout also locks the customer row before creating or changing an order for this customer.
            try (PreparedStatement sales = connection.prepareStatement(
                    "SELECT 1 FROM sales WHERE customer_id = ? LIMIT 1")) {
                sales.setLong(1, id);
                try (ResultSet rows = sales.executeQuery()) {
                    if (rows.next()) {
                        throw new IllegalStateException(Localization.text(
                                "Khách hàng đã có đơn hàng. Hãy lưu trữ hồ sơ."));
                    }
                }
            }
            replaceAllergies(connection, id, List.of());
            try (PreparedStatement delete = connection.prepareStatement(
                    "DELETE FROM customers WHERE customer_id = ?")) {
                delete.setLong(1, id);
                if (delete.executeUpdate() != 1) {
                    throw new SQLException("Could not delete the locked customer.");
                }
            }
            return null;
        });
    }

    private ModuleRow updateCustomer(long id, List<String> values, boolean updateStatus) {
        requireSize("UC-16", values, 9);
        CustomerBirthDate birthDate = updateStatus ? validateCustomer(values) : validateCustomerDetails(values);
        List<CustomerAllergy> allergies = parseCustomerAllergies(values.get(4));
        String sql = "UPDATE customers SET full_name = ?, phone = ?, email = ?, date_of_birth = ?,"
                + " date_of_birth_year = ?, date_of_birth_month = ?"
                + (updateStatus ? ", customer_code = ?, is_active = ?, is_blocked = ?, block_reason = ?" : "")
                + " WHERE customer_id = ?";
        return transaction(connection -> {
            execute(connection, sql, statement -> {
                statement.setString(1, values.get(1));
                statement.setString(2, blankToNull(values.get(2)));
                statement.setString(3, blankToNull(values.get(3)));
                bindCustomerBirthDate(statement, 4, birthDate);
                if (updateStatus) {
                    String status = normalizeCustomerStatus(values.get(6));
                    statement.setString(7, values.get(0).trim());
                    statement.setBoolean(8, customerIsActive(status));
                    statement.setBoolean(9, customerIsBlocked(status));
                    statement.setString(10, customerIsBlocked(status) ? blankToNull(values.get(7)) : null);
                }
                statement.setLong(updateStatus ? 11 : 7, id);
            });
            ModuleRow updated = readUpdatedCustomer(connection, id, values, birthDate);
            replaceAllergies(connection, id, allergies);
            return updated;
        });
    }

    private ModuleRow readUpdatedCustomer(Connection connection, long id, List<String> values,
                                          CustomerBirthDate birthDate)
            throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement("""
                SELECT customer_code, loyalty_points, is_active, is_blocked, COALESCE(block_reason, '') AS block_reason
                FROM customers WHERE customer_id = ?
                """)) {
            statement.setLong(1, id);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    throw new IllegalStateException("Không tìm thấy hồ sơ khách hàng.");
                }
                boolean active = resultSet.getBoolean("is_active");
                boolean blocked = resultSet.getBoolean("is_blocked");
                String status = active ? (blocked ? "BLOCKED" : "ACTIVE")
                        : (blocked ? "ARCHIVED_BLOCKED" : "ARCHIVED");
                return row(id, List.of(
                        resultSet.getString("customer_code"), values.get(1), values.get(2),
                        values.get(3), values.get(4), resultSet.getString("loyalty_points"),
                        status, resultSet.getString("block_reason"), birthDate.format()));
            }
        }
    }

    private CustomerBirthDate validateCustomer(List<String> values) {
        CustomerBirthDate birthDate = validateCustomerDetails(values);
        requireFieldLength(values.get(0).trim(), 20, "Mã khách hàng");
        requireFieldLength(values.get(7), 255, "Lý do hạn chế bán");
        String status = normalizeCustomerStatus(values.get(6));
        if (customerIsBlocked(status) && values.get(7).isBlank()) {
            throw new IllegalArgumentException("Cần nhập lý do khi hạn chế bán.");
        }
        return birthDate;
    }

    private CustomerBirthDate validateCustomerDetails(List<String> values) {
        if (values.get(1).isBlank()) {
            throw new IllegalArgumentException("Tên khách hàng là bắt buộc.");
        }
        requireFieldLength(values.get(1), 120, "Tên khách hàng");
        requireFieldLength(values.get(2), 20, "Số điện thoại");
        requireFieldLength(values.get(3), 120, "Email");
        String phone = values.get(2).replaceAll("[\\s().-]", "");
        String email = values.get(3).trim();
        if (!phone.isEmpty() && !phone.matches("\\+?[0-9]{7,15}")) {
            throw new IllegalArgumentException("Số điện thoại cần có từ 7 đến 15 chữ số.");
        }
        if (!email.isEmpty() && !email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            throw new IllegalArgumentException("Email không hợp lệ.");
        }
        if (phone.isEmpty() && email.isEmpty()) {
            throw new IllegalArgumentException("Cần nhập số điện thoại hoặc email của khách hàng.");
        }
        parseCustomerAllergies(values.get(4));
        return CustomerBirthDate.parse(values.get(8));
    }

    private static void requireFieldLength(String value, int maximum, String label) {
        if (value.codePointCount(0, value.length()) > maximum) {
            throw new IllegalArgumentException(Localization.text(label) + " "
                    + Localization.text("vượt quá ") + maximum + Localization.text(" ký tự."));
        }
    }

    private static long parseInitialPoints(String value) {
        try {
            long points = Long.parseLong(value.trim());
            if (points >= 0 && points <= SaleOrderRequest.MAX_POINT_BALANCE) {
                return points;
            }
        } catch (NumberFormatException exception) {
            // Report the permitted range below.
        }
        throw new IllegalArgumentException(Localization.text("Số điểm phải là số nguyên từ 0 đến 4294967295."));
    }

    private String normalizeCustomerStatus(String status) {
        return switch (status.trim().toUpperCase(Locale.ROOT)) {
            case "ACTIVE", "BLOCKED", "ARCHIVED", "ARCHIVED_BLOCKED" -> status.trim().toUpperCase(Locale.ROOT);
            default -> throw new IllegalArgumentException("Trạng thái khách hàng không hợp lệ.");
        };
    }

    private boolean customerIsActive(String status) {
        return "ACTIVE".equals(status) || "BLOCKED".equals(status);
    }

    private boolean customerIsBlocked(String status) {
        return "BLOCKED".equals(status) || "ARCHIVED_BLOCKED".equals(status);
    }

    private void bindCustomerBirthDate(PreparedStatement statement, int index, CustomerBirthDate birthDate)
            throws SQLException {
        statement.setObject(index, birthDate.fullDate(), java.sql.Types.DATE);
        statement.setObject(index + 1, birthDate.partialYear(), java.sql.Types.SMALLINT);
        statement.setObject(index + 2, birthDate.partialMonth(), java.sql.Types.TINYINT);
    }

    private List<CustomerAllergy> parseCustomerAllergies(String allergyValues) {
        List<CustomerAllergy> allergies = new ArrayList<>();
        Set<String> normalizedNames = new LinkedHashSet<>();
        if (allergyValues == null || allergyValues.isBlank()) {
            return allergies;
        }
        for (String line : allergyValues.split("\\R")) {
            String name = line.trim();
            if (name.isEmpty()) {
                continue;
            }
            if (!normalizedNames.add(name.toLowerCase(Locale.ROOT))) {
                throw new IllegalArgumentException("Tên dị ứng bị trùng.");
            }
            allergies.add(new CustomerAllergy(name));
        }
        return List.copyOf(allergies);
    }

    private void replaceAllergies(
            Connection connection, long customerId, List<CustomerAllergy> allergies) throws SQLException {
        execute(connection, "DELETE FROM customer_allergies WHERE customer_id = ?",
                statement -> statement.setLong(1, customerId));
        if (allergies.isEmpty()) {
            return;
        }
        try (PreparedStatement statement = connection.prepareStatement(
                "INSERT INTO customer_allergies (customer_id, allergen_name) VALUES (?, ?)")) {
            for (CustomerAllergy allergy : allergies) {
                statement.setLong(1, customerId);
                statement.setString(2, allergy.name());
                statement.addBatch();
            }
            statement.executeBatch();
        }
    }

    private List<ModuleRow> findPromotions() {
        List<ModuleRow> joinedRows = query("UC-18", """
                SELECT p.promotion_id, p.promotion_code, p.promotion_name, p.discount_percent,
                       DATE_FORMAT(p.starts_at, '%Y-%m-%d'),
                       DATE_FORMAT(p.points_redemption_starts_at, '%Y-%m-%d'),
                       DATE_FORMAT(p.points_earning_ends_at, '%Y-%m-%d'),
                       DATE_FORMAT(p.ends_at, '%Y-%m-%d'), p.redemption_vnd_per_point,
                       CASE WHEN p.is_active = 1 THEN 'CONFIRMED'
                            WHEN TIME(p.ends_at) = ? THEN 'PENDING'
                            ELSE 'DISABLED' END,
                       CONCAT(t.minimum_invoice_total_vnd, ':', t.points_rate_percent)
                FROM promotions p
                LEFT JOIN promotion_point_tiers t ON t.promotion_id = p.promotion_id
                ORDER BY p.promotion_id, t.minimum_invoice_total_vnd
                """, statement -> statement.setObject(1, PROMOTION_DRAFT_END));
        Map<UUID, List<ModuleRow>> rowsByPromotion = new LinkedHashMap<>();
        for (ModuleRow joinedRow : joinedRows) {
            rowsByPromotion.computeIfAbsent(joinedRow.id(), ignored -> new ArrayList<>()).add(joinedRow);
        }
        return rowsByPromotion.values().stream().map(promotionRows -> {
            ModuleRow firstRow = promotionRows.getFirst();
            List<String> values = new ArrayList<>(firstRow.values().subList(0, 9));
            String tiers = promotionRows.stream()
                    .map(joinedRow -> joinedRow.values().get(9))
                    .filter(tier -> !tier.isBlank())
                    .collect(Collectors.joining(";"));
            values.add(8, tiers);
            return new ModuleRow(firstRow.id(), values);
        }).toList();
    }

    private ModuleRow createPromotion(List<String> values) {
        requireSize("UC-18", values, 10);
        PromotionStatus status = PromotionStatus.stored(values.get(9));
        long id = transaction(connection -> {
            lockPromotionScheduling(connection);
            long promotionId = insert(connection, """
                    INSERT INTO promotions
                        (promotion_code, promotion_name, discount_percent, starts_at,
                         points_redemption_starts_at, points_earning_ends_at, ends_at,
                         redemption_vnd_per_point, is_active)
                    VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                    """, statement -> {
                bindPromotion(statement, values, status == PromotionStatus.PENDING);
                statement.setBoolean(9, status == PromotionStatus.CONFIRMED);
            });
            requireNoPromotionOverlap(connection, promotionId, VietnamDate.today());
            insertPromotionTiers(connection, promotionId, values.get(8));
            return promotionId;
        });
        List<String> storedValues = new ArrayList<>(values);
        storedValues.set(9, status.name());
        return row(id, storedValues);
    }

    private ModuleRow updatePromotion(long id, List<String> values) {
        requireSize("UC-18", values, 10);
        if (PromotionStatus.stored(values.get(9)) != PromotionStatus.PENDING) {
            throw new IllegalArgumentException("Chỉ chương trình chờ xác nhận mới có thể chỉnh sửa.");
        }
        transaction(connection -> {
            lockPromotionScheduling(connection);
            try (PreparedStatement statement = connection.prepareStatement("""
                    UPDATE promotions SET promotion_code = ?, promotion_name = ?, discount_percent = ?,
                        starts_at = ?, points_redemption_starts_at = ?, points_earning_ends_at = ?,
                        ends_at = ?, redemption_vnd_per_point = ?
                    WHERE promotion_id = ? AND is_active = 0 AND TIME(ends_at) = ?
                    """)) {
                bindPromotion(statement, values, true);
                statement.setLong(9, id);
                statement.setObject(10, PROMOTION_DRAFT_END);
                if (statement.executeUpdate() != 1) {
                    throw new IllegalArgumentException("Chỉ chương trình chờ xác nhận mới có thể chỉnh sửa.");
                }
            }
            requireNoPromotionOverlap(connection, id, VietnamDate.today());
            execute(connection, "DELETE FROM promotion_point_tiers WHERE promotion_id = ?",
                    statement -> statement.setLong(1, id));
            insertPromotionTiers(connection, id, values.get(8));
            return null;
        });
        return row(id, values);
    }

    @Override
    public void confirmPromotion(UUID promotionId) {
        requireAdministrator();
        long id = numericId(promotionId);
        transaction(connection -> {
            lockPromotionScheduling(connection);
            LocalDate today = VietnamDate.today();
            // Extend a matching earning deadline while ends_at still holds the draft time.
            int affected = execute(connection, """
                    UPDATE promotions SET
                        points_earning_ends_at = CASE WHEN points_earning_ends_at = ends_at
                            THEN DATE_ADD(points_earning_ends_at, INTERVAL 1 SECOND) ELSE points_earning_ends_at END,
                        ends_at = DATE_ADD(ends_at, INTERVAL 1 SECOND), is_active = 1
                    WHERE promotion_id = ? AND is_active = 0 AND TIME(ends_at) = ? AND ends_at >= ?
                    """, statement -> {
                statement.setLong(1, id);
                statement.setObject(2, PROMOTION_DRAFT_END);
                statement.setObject(3, today.atStartOfDay());
            });
            if (affected != 1) {
                throw new IllegalArgumentException(
                        "Chương trình không còn ở trạng thái chờ xác nhận hoặc đã quá ngày kết thúc.");
            }
            requireNoPromotionOverlap(connection, id, today);
            return null;
        });
    }

    private static void lockPromotionScheduling(Connection connection) throws SQLException {
        // The transaction owns this connection through commit. Closing it releases the MySQL lock.
        try (PreparedStatement statement = connection.prepareStatement("""
                SELECT GET_LOCK(CONCAT('nk-pharmacy-promotions:', LEFT(SHA2(DATABASE(), 256), 40)), 5)
                """);
             ResultSet result = statement.executeQuery()) {
            if (!result.next() || result.getInt(1) != 1) {
                throw new IllegalStateException("Chương trình đang được cập nhật. Vui lòng thử lại.");
            }
        }
    }

    private static void requireNoPromotionOverlap(Connection connection, long promotionId, LocalDate today)
            throws SQLException {
        // Use a current read of both inclusive calendar-day windows before committing the change.
        try (PreparedStatement statement = connection.prepareStatement("""
                SELECT scheduled.promotion_code, DATE(scheduled.starts_at), DATE(scheduled.ends_at)
                FROM promotions candidate
                JOIN promotions scheduled ON scheduled.promotion_id <> candidate.promotion_id
                    AND DATE(scheduled.starts_at) <= DATE(candidate.ends_at)
                    AND DATE(scheduled.ends_at) >= DATE(candidate.starts_at)
                WHERE candidate.promotion_id = ?
                  AND ((candidate.is_active = 1 AND candidate.ends_at >= ?)
                      OR (candidate.is_active = 0 AND TIME(candidate.ends_at) = ?))
                  AND ((scheduled.is_active = 1 AND scheduled.ends_at >= ?)
                      OR (scheduled.is_active = 0 AND TIME(scheduled.ends_at) = ?))
                ORDER BY scheduled.starts_at, scheduled.promotion_id
                LIMIT 1 FOR UPDATE
                """)) {
            statement.setLong(1, promotionId);
            statement.setObject(2, today.atStartOfDay());
            statement.setObject(3, PROMOTION_DRAFT_END);
            statement.setObject(4, today.atStartOfDay());
            statement.setObject(5, PROMOTION_DRAFT_END);
            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    throw new IllegalArgumentException(Localization.text("Khoảng ngày trùng với chương trình")
                            + " " + result.getString(1) + " (" + result.getObject(2, LocalDate.class)
                            + " – " + result.getObject(3, LocalDate.class) + ").");
                }
            }
        }
    }

    @Override
    public void disablePromotion(UUID promotionId) {
        requireAdministrator();
        long id = numericId(promotionId);
        int affected = execute("""
                UPDATE promotions SET is_active = 0,
                    ends_at = CASE WHEN TIME(ends_at) = ? THEN DATE_ADD(ends_at, INTERVAL 1 SECOND)
                                  ELSE ends_at END
                WHERE promotion_id = ? AND is_active = 1 AND ends_at >= ?
                """, statement -> {
            statement.setObject(1, PROMOTION_DRAFT_END);
            statement.setLong(2, id);
            statement.setObject(3, VietnamDate.today().atStartOfDay());
        });
        if (affected != 1) {
            throw new IllegalArgumentException(
                    "Chỉ chương trình đã xác nhận hoặc đang hoạt động mới có thể vô hiệu hóa.");
        }
    }

    private static void bindPromotion(PreparedStatement statement, List<String> values, boolean draft)
            throws SQLException {
        LocalDate earningEnd = LocalDate.parse(values.get(5));
        LocalDate programEnd = LocalDate.parse(values.get(6));
        LocalTime programEndTime = draft ? PROMOTION_DRAFT_END : PROMOTION_DAY_END;
        statement.setString(1, values.get(0));
        statement.setString(2, values.get(1));
        statement.setBigDecimal(3, promotionDecimal(values.get(2)));
        statement.setObject(4, LocalDate.parse(values.get(3)).atStartOfDay());
        statement.setObject(5, LocalDate.parse(values.get(4)).atStartOfDay());
        statement.setObject(6, earningEnd.atTime(earningEnd.equals(programEnd) ? programEndTime : PROMOTION_DAY_END));
        statement.setObject(7, programEnd.atTime(programEndTime));
        statement.setBigDecimal(8, promotionDecimal(values.get(7)));
    }

    private static void insertPromotionTiers(Connection connection, long promotionId, String encodedTiers)
            throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement("""
                INSERT INTO promotion_point_tiers (promotion_id, minimum_invoice_total_vnd, points_rate_percent)
                VALUES (?, ?, ?)
                """)) {
            for (String tier : encodedTiers.split(";", -1)) {
                String[] parts = tier.split(":", -1);
                if (parts.length != 2) {
                    throw new IllegalArgumentException("Each points tier must contain threshold:rate.");
                }
                statement.setLong(1, promotionId);
                statement.setBigDecimal(2, promotionDecimal(parts[0]));
                statement.setBigDecimal(3, promotionDecimal(parts[1]));
                statement.addBatch();
            }
            statement.executeBatch();
        }
    }

    private static BigDecimal promotionDecimal(String value) {
        return new BigDecimal(value.trim().replace(',', '.'));
    }

    private List<ModuleRow> query(String moduleId, String sql) {
        return query(moduleId, sql, statement -> { });
    }

    private List<ModuleRow> query(String moduleId, String sql, Binder binder) {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            binder.bind(statement);
            try (ResultSet resultSet = statement.executeQuery()) {
                List<ModuleRow> rows = new ArrayList<>();
                int columns = resultSet.getMetaData().getColumnCount();
                while (resultSet.next()) {
                    long id = resultSet.getLong(1);
                    List<String> values = new ArrayList<>(columns - 1);
                    for (int index = 2; index <= columns; index++) {
                        String value = resultSet.getString(index);
                        values.add(value == null ? "" : value);
                    }
                    rows.add(row(id, values));
                }
                return List.copyOf(rows);
            }
        } catch (SQLException exception) {
            throw new DataAccessException("Could not read " + moduleId + " from the provided MySQL schema.",
                    exception);
        }
    }

    private long resolveId(String sql, String name) {
        try (Connection connection = DatabaseConnection.getConnection()) {
            return resolveId(connection, sql, name);
        } catch (SQLException exception) {
            throw new DataAccessException("Could not resolve the related record.", exception);
        }
    }

    private long resolveId(Connection connection, String sql, String name) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, name);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    throw new IllegalArgumentException("Related record not found: " + name);
                }
                long id = resultSet.getLong(1);
                if (resultSet.next()) {
                    throw new IllegalArgumentException("Related record name is ambiguous: " + name);
                }
                return id;
            }
        }
    }

    private long insert(String sql, Binder binder) {
        try (Connection connection = DatabaseConnection.getConnection()) {
            return insert(connection, sql, binder);
        } catch (SQLException exception) {
            throw friendly(exception, "Could not create the business record.");
        }
    }

    private long insert(Connection connection, String sql, Binder binder) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            binder.bind(statement);
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (!keys.next()) {
                    throw new SQLException("MySQL did not return a generated key.");
                }
                return keys.getLong(1);
            }
        }
    }

    private int executeOne(String sql, long id) {
        return execute(sql, statement -> statement.setLong(1, id));
    }

    private int execute(String sql, Binder binder) {
        try (Connection connection = DatabaseConnection.getConnection()) {
            return execute(connection, sql, binder);
        } catch (SQLException exception) {
            throw friendly(exception, "Could not update the business record.");
        }
    }

    private int execute(Connection connection, String sql, Binder binder) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            binder.bind(statement);
            return statement.executeUpdate();
        }
    }

    private static void setNullableString(PreparedStatement statement, int index, String value)
            throws SQLException {
        if (value == null || value.isBlank()) {
            statement.setNull(index, java.sql.Types.VARCHAR);
        } else {
            statement.setString(index, value.trim());
        }
    }

    private <T> T transaction(TransactionWork<T> work) {
        try (Connection connection = DatabaseConnection.getConnection()) {
            connection.setAutoCommit(false);
            try {
                T result = work.run(connection);
                connection.commit();
                return result;
            } catch (SQLException | RuntimeException exception) {
                try {
                    connection.rollback();
                } catch (SQLException rollbackException) {
                    exception.addSuppressed(rollbackException);
                }
                throw exception;
            }
        } catch (SQLException exception) {
            throw friendly(exception, "Không thể lưu thay đổi vào cơ sở dữ liệu.");
        }
    }

    private static ModuleRow row(long id, List<String> values) {
        return new ModuleRow(new UUID(ROW_ID_PREFIX, id), values);
    }

    private static long numericId(UUID id) {
        if (id == null || id.getMostSignificantBits() != ROW_ID_PREFIX || id.getLeastSignificantBits() < 1) {
            throw new IllegalArgumentException("The selected record does not have a valid database identifier.");
        }
        return id.getLeastSignificantBits();
    }

    private static void requireSize(String moduleId, List<String> values, int expected) {
        if (values == null || values.size() != expected || values.stream().anyMatch(value -> value == null)) {
            throw new IllegalArgumentException(moduleId + " requires " + expected + " non-null field values.");
        }
    }

    private static boolean isActive(String value) {
        return value != null && (value.equalsIgnoreCase("ACTIVE")
                || value.equalsIgnoreCase("Active") || value.equalsIgnoreCase("true")
                || value.equalsIgnoreCase("Yes") || value.equalsIgnoreCase("Đang hoạt động"));
    }

    static boolean parseStatus(String value) {
        String normalized = value == null ? "" : value.trim().toLowerCase(Locale.ROOT);
        return switch (normalized) {
            case "active", "true", "yes", "có", "đang hoạt động", "đang bán", "đang hợp tác" -> true;
            case "inactive", "false", "no", "không", "ngừng hoạt động", "ngừng bán", "tạm ngưng",
                    "ngừng hợp tác" -> false;
            default -> throw new IllegalArgumentException(Localization.text(
                    "Trạng thái không hợp lệ: \"%s\". Nhập ACTIVE hoặc INACTIVE.").formatted(value));
        };
    }

    static boolean parsePrescription(String value) {
        String normalized = value == null ? "" : value.trim().toLowerCase(Locale.ROOT);
        return switch (normalized) {
            case "yes", "true", "required", "có", "kê đơn" -> true;
            case "no", "false", "không", "không kê đơn" -> false;
            default -> throw new IllegalArgumentException(Localization.text(
                    "Giá trị \"Kê đơn\" không hợp lệ: \"%s\". Nhập Có hoặc Không.").formatted(value));
        };
    }

    private static RuntimeException friendly(SQLException exception, String fallback) {
        return switch (exception.getErrorCode()) {
            case 1062 -> new IllegalArgumentException(Localization.text(
                    exception.getMessage() != null && exception.getMessage().contains("uq_customers_phone")
                            ? "Số điện thoại này đã được dùng cho một khách hàng."
                            : "Dữ liệu bị trùng: mã hoặc tên này đã tồn tại."), exception);
            case MYSQL_ROW_IS_REFERENCED -> new IllegalArgumentException(
                    Localization.text("Không thể xóa vì bản ghi đang được sử dụng (sản phẩm, phiếu nhập, hóa đơn...). ")
                            + Localization.text("Hãy chuyển trạng thái sang INACTIVE thay vì xóa."), exception);
            case 1452 -> new IllegalArgumentException(
                    Localization.text("Dữ liệu liên quan không tồn tại hoặc đã bị xóa."), exception);
            default -> DataAccessException.fromSql(exception, fallback);
        };
    }

    private static boolean affirmative(String value) {
        return value != null && (value.equalsIgnoreCase("YES") || value.equalsIgnoreCase("TRUE")
                || value.equalsIgnoreCase("REQUIRED") || value.equalsIgnoreCase("Có"));
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value;
    }

    private static int parseNonNegativeInt(String value, String label) {
        try {
            int parsed = Integer.parseInt(value.replace(",", "").replace(".", "").trim());
            if (parsed < 0) {
                throw new NumberFormatException();
            }
            return parsed;
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException(label + " must be a non-negative integer.", exception);
        }
    }

    private static UnsupportedOperationException readOnly(String moduleId) {
        return new UnsupportedOperationException(moduleId + " is read-only in this UI because its operation "
                + "requires related records/transactions that this form does not collect.");
    }

    private static UUID loyaltyEventRowId(long saleId, boolean redeemed) {
        return new UUID(saleId, redeemed ? 0x52454445454dL : 0x4541524e4544L);
    }

    private record CustomerAllergy(String name) {
    }

    private record ResolvedStoreShift(long id, String name) {
    }

    @FunctionalInterface
    private interface Binder {
        void bind(PreparedStatement statement) throws SQLException;
    }

    @FunctionalInterface
    private interface RowMapper<T> {
        T read(ResultSet resultSet) throws SQLException;
    }

    @FunctionalInterface
    private interface TransactionWork<T> {
        T run(Connection connection) throws SQLException;
    }
}
