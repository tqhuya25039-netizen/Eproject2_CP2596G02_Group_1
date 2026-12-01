package vn.ninhkieupharma.pharmacy.common.dao;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import vn.ninhkieupharma.pharmacy.common.auth.User;
import vn.ninhkieupharma.pharmacy.common.auth.UserRole;
import vn.ninhkieupharma.pharmacy.config.DatabaseConnection;
import vn.ninhkieupharma.pharmacy.common.model.ModuleRow;
import vn.ninhkieupharma.pharmacy.common.time.VietnamDate;

import java.sql.SQLException;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@EnabledIfEnvironmentVariable(named = MySqlTestSchema.ENABLED_ENV, matches = "true")
class StoreScheduleConfirmationMySqlIntegrationTest {
    private static final String ASSIGNMENT_NOTE = "Bring the store keys";
    private static final String FULL_NOTE = "x".repeat(255);

    @Test
    void createsThreeFixedEmployeeShiftsAcrossAllSevenDays() throws Exception {
        try (MySqlTestSchema schema = MySqlTestSchema.withCurrentSchema()) {
            LocalDate weekStart = VietnamDate.today().plusWeeks(2)
                    .with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
            schema.runInChild(WeeklyScheduleScenario.class, weekStart.toString());
        }
    }

    @Test
    void requiresAdminPublicationAndEveryAssignedEmployeeToConfirmBeforeLockingTheWeek() throws Exception {
        try (MySqlTestSchema schema = MySqlTestSchema.withCurrentSchema()) {
            LocalDate weekStart = VietnamDate.today().plusWeeks(1)
                    .with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
            schema.execute("""
                    INSERT INTO work_schedules (schedule_id, week_start_date, status, created_by)
                    VALUES (92001, '%s', 'DRAFT', 2)
                    """.formatted(weekStart));
            schema.execute("""
                    INSERT INTO schedule_assignments
                        (assignment_id, schedule_id, employee_id, shift_id, work_date, status, note)
                    VALUES
                        (92001, 92001, 1, 1, '%s', 'PLANNED', '%s'),
                        (92002, 92001, 1001, 2, '%s', 'PLANNED', NULL),
                        (92003, 92001, 1002, 1, '%s', 'PLANNED', NULL),
                        (92004, 92001, 1, 1, '%s', 'PLANNED', NULL)
                    """.formatted(weekStart, ASSIGNMENT_NOTE,
                            weekStart.plusDays(1), weekStart.plusDays(2), weekStart.plusDays(3)));
            schema.runInChild(StoreScheduleScenario.class);
            schema.runInChild(ReopenedStoreScheduleScenario.class);
        }
    }

    @Test
    void refusesToTruncateAnExistingFullNoteAndLeavesEveryShiftPending() throws Exception {
        try (MySqlTestSchema schema = MySqlTestSchema.withCurrentSchema()) {
            LocalDate weekStart = VietnamDate.today().plusWeeks(1)
                    .with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
            schema.executeScript("""
                    INSERT INTO work_schedules (schedule_id, week_start_date, status, created_by)
                    VALUES (92010, '%s', 'DRAFT', 2);
                    INSERT INTO schedule_assignments
                        (assignment_id, schedule_id, employee_id, shift_id, work_date, status, note)
                    VALUES
                        (92010, 92010, 1, 1, '%s', 'PLANNED', '%s'),
                        (92011, 92010, 1, 1, '%s', 'PLANNED', '%s');
                    """.formatted(weekStart, weekStart, ASSIGNMENT_NOTE, weekStart.plusDays(1), FULL_NOTE));
            schema.runInChild(FullNoteScenario.class);
        }
    }

    public static final class WeeklyScheduleScenario {
        public static void main(String[] args) {
            LocalDate weekStart = LocalDate.parse(args[0]);
            RelationalFeatureModuleDAO admin = new RelationalFeatureModuleDAO(
                    new User(2, "admin_demo", "", UserRole.ADMIN, true));
            List<String> employees = admin.findActiveStoreScheduleEmployeeNames().stream()
                    .limit(3)
                    .toList();
            assertEquals(3, employees.size());
            assertEquals(21, admin.createWeeklyStoreSchedule(weekStart, employees));

            List<ModuleRow> weekRows = admin.findAll("UC-03").stream()
                    .filter(row -> {
                        LocalDate workDate = LocalDate.parse(row.values().get(0));
                        return !workDate.isBefore(weekStart) && !workDate.isAfter(weekStart.plusDays(6));
                    })
                    .toList();
            assertEquals(21, weekRows.size());
            List<String> shiftNames = List.of("Ca sang", "Ca chieu", "Ca tối");
            for (int shift = 0; shift < shiftNames.size(); shift++) {
                String employeeName = employees.get(shift);
                String shiftName = shiftNames.get(shift);
                long assignedDays = weekRows.stream()
                        .filter(row -> row.values().get(1).equals(shiftName)
                                && row.values().get(2).equals(employeeName))
                        .count();
                assertEquals(7, assignedDays);
            }
        }
    }

    public static final class StoreScheduleScenario {
        public static void main(String[] args) throws SQLException {
            RelationalFeatureModuleDAO admin = new RelationalFeatureModuleDAO(
                    new User(2, "admin_demo", "", UserRole.ADMIN, true));
            ModuleRow staffOneShift = rowFor(admin, 92001);
            ModuleRow staffTwoShift = rowFor(admin, 92002);
            ModuleRow removableShift = rowFor(admin, 92003);
            ModuleRow staffOneOtherShift = rowFor(admin, 92004);
            assertEquals("Chờ", staffOneShift.values().get(3));
            admin.delete("UC-03", removableShift.id());
            assertTrue(admin.canAdminConfirmScheduleWeek(staffOneShift.id()));

            admin.confirmScheduleWeek(staffOneShift.id());
            assertFalse(admin.canAdminConfirmScheduleWeek(staffOneShift.id()));
            assertEquals("Chờ", rowFor(admin, 92001).values().get(3));

            RelationalFeatureModuleDAO staffOne = new RelationalFeatureModuleDAO(
                    new User(1, "staff_demo", "", UserRole.STAFF, true));
            List<ModuleRow> ownSchedule = staffOne.findAll("UC-03");
            assertTrue(ownSchedule.stream().anyMatch(row -> row.id().equals(staffOneShift.id())));
            assertTrue(ownSchedule.stream().allMatch(row ->
                    row.values().get(2).equals(staffOneShift.values().get(2))));
            assertTrue(staffOne.canConfirmEmployeeSchedule(staffOneShift.id()));
            assertThrows(IllegalArgumentException.class,
                    () -> staffOne.confirmEmployeeSchedule(staffTwoShift.id()));

            staffOne.confirmEmployeeSchedule(staffOneShift.id());
            assertFalse(staffOne.canConfirmEmployeeSchedule(staffOneShift.id()));
            assertFalse(staffOne.canConfirmEmployeeSchedule(staffOneOtherShift.id()));
            assertEquals("Chờ", rowFor(admin, 92001).values().get(3));
            assertEquals("Chờ", rowFor(admin, 92002).values().get(3));
            assertEquals(ASSIGNMENT_NOTE, rowFor(admin, 92001).values().get(4));
            assertEquals("", rowFor(admin, 92004).values().get(4));
            assertUnchangedAttendance(92001);
        }
    }

    public static final class ReopenedStoreScheduleScenario {
        public static void main(String[] args) throws SQLException {
            RelationalFeatureModuleDAO admin = new RelationalFeatureModuleDAO(
                    new User(2, "admin_demo", "", UserRole.ADMIN, true));
            RelationalFeatureModuleDAO staffOne = new RelationalFeatureModuleDAO(
                    new User(1, "staff_demo", "", UserRole.STAFF, true));
            RelationalFeatureModuleDAO staffTwo = new RelationalFeatureModuleDAO(
                    new User(1001, "staff_khang_demo", "", UserRole.STAFF, true));
            ModuleRow staffOneShift = rowFor(admin, 92001);
            ModuleRow staffTwoShift = rowFor(admin, 92002);
            assertFalse(staffOne.canConfirmEmployeeSchedule(staffOneShift.id()));
            assertThrows(IllegalArgumentException.class,
                    () -> staffOne.confirmEmployeeSchedule(staffOneShift.id()));
            assertTrue(staffTwo.canConfirmEmployeeSchedule(staffTwoShift.id()));

            admin.update("UC-03", staffTwoShift.id(), staffTwoShift.values());
            assertTrue(admin.canAdminConfirmScheduleWeek(staffOneShift.id()));
            assertEquals(ASSIGNMENT_NOTE, rowFor(admin, 92001).values().get(4));
            assertEquals("", rowFor(admin, 92004).values().get(4));
            assertFalse(staffTwo.canConfirmEmployeeSchedule(staffTwoShift.id()));
            admin.confirmScheduleWeek(staffOneShift.id());
            assertTrue(staffOne.canConfirmEmployeeSchedule(staffOneShift.id()));
            staffOne.confirmEmployeeSchedule(staffOneShift.id());
            assertEquals("Chờ", rowFor(admin, 92001).values().get(3));
            staffTwo.confirmEmployeeSchedule(staffTwoShift.id());
            assertEquals("Đã xác nhận", rowFor(admin, 92001).values().get(3));
            assertEquals("Đã xác nhận", rowFor(admin, 92002).values().get(3));
            assertEquals("Đã xác nhận", rowFor(admin, 92004).values().get(3));
            assertEquals(ASSIGNMENT_NOTE, rowFor(admin, 92001).values().get(4));
            assertEquals("", rowFor(admin, 92004).values().get(4));
            assertThrows(IllegalArgumentException.class,
                    () -> admin.delete("UC-03", staffOneShift.id()));
            assertThrows(IllegalArgumentException.class,
                    () -> admin.update("UC-03", staffOneShift.id(), staffOneShift.values()));
            assertUnchangedAttendance(92001);
            assertUnchangedAttendance(92002);
            assertUnchangedAttendance(92004);
        }
    }

    public static final class FullNoteScenario {
        public static void main(String[] args) {
            RelationalFeatureModuleDAO admin = new RelationalFeatureModuleDAO(
                    new User(2, "admin_demo", "", UserRole.ADMIN, true));
            RelationalFeatureModuleDAO staff = new RelationalFeatureModuleDAO(
                    new User(1, "staff_demo", "", UserRole.STAFF, true));
            ModuleRow firstShift = rowFor(admin, 92010);
            ModuleRow secondShift = rowFor(admin, 92011);
            admin.confirmScheduleWeek(firstShift.id());
            assertThrows(IllegalArgumentException.class, () -> staff.confirmEmployeeSchedule(firstShift.id()));
            assertTrue(staff.canConfirmEmployeeSchedule(firstShift.id()));
            assertTrue(staff.canConfirmEmployeeSchedule(secondShift.id()));
            assertEquals(ASSIGNMENT_NOTE, rowFor(admin, 92010).values().get(4));
            assertEquals(FULL_NOTE, rowFor(admin, 92011).values().get(4));

            List<String> changedValues = new ArrayList<>(secondShift.values());
            changedValues.set(4, "Shortened note");
            admin.update("UC-03", secondShift.id(), changedValues);
            String updatedNote = rowFor(admin, 92011).values().get(4);
            admin.confirmScheduleWeek(firstShift.id());
            staff.confirmEmployeeSchedule(firstShift.id());
            assertEquals("Đã xác nhận", rowFor(admin, 92010).values().get(3));
            assertEquals("Đã xác nhận", rowFor(admin, 92011).values().get(3));
            assertEquals(updatedNote, rowFor(admin, 92011).values().get(4));
        }
    }

    private static ModuleRow rowFor(RelationalFeatureModuleDAO dao, long assignmentId) {
        return dao.findAll("UC-03").stream()
                .filter(row -> row.id().getLeastSignificantBits() == assignmentId)
                .findFirst().orElseThrow();
    }

    private static void assertUnchangedAttendance(long assignmentId) throws SQLException {
        try (var connection = DatabaseConnection.getConnection();
             var statement = connection.prepareStatement("""
                     SELECT status, has_attendance, check_in_at, check_out_at
                     FROM schedule_assignments WHERE assignment_id = ?
                     """)) {
            statement.setLong(1, assignmentId);
            try (var row = statement.executeQuery()) {
                assertTrue(row.next());
                assertEquals("PLANNED", row.getString("status"));
                assertFalse(row.getBoolean("has_attendance"));
                assertNull(row.getTimestamp("check_in_at"));
                assertNull(row.getTimestamp("check_out_at"));
            }
        }
    }
}
