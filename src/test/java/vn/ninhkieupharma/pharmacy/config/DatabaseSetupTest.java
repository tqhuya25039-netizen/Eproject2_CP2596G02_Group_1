package vn.ninhkieupharma.pharmacy.config;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import vn.ninhkieupharma.pharmacy.common.auth.PasswordHasher;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DatabaseSetupTest {
    @Test
    void sqlStatementBoundariesRespectQuotesAndComments() throws Exception {
        assertEquals(List.of("INSERT INTO labels VALUES ('a;--b', 'it''s', 'c\\'d', \"#;\")",
                        "UPDATE labels SET `semi;``colon` = CONCAT( 'x;')"),
                DatabaseSetup.splitStatements("""
                        -- Header ;
                        INSERT INTO labels VALUES ('a;--b', 'it''s', 'c\\'d', "#;"); # Tail ;
                        UPDATE labels SET `semi;``colon` = CONCAT(/* ; */'x;');
                        """));
        assertThrows(DatabaseSetup.SetupException.class,
                () -> DatabaseSetup.splitStatements("INSERT INTO labels VALUES ('unfinished);"));
    }

    @Test
    @EnabledIfEnvironmentVariable(named = "PHARMACY_DB_WRITE_INTEGRATION_TEST", matches = "true")
    void blankDatabaseHasWorkingAdminAndSetupNeverOverwritesIt() throws Exception {
        DatabaseSettings settings = disposableDatabase();
        try {
            DatabaseSetup.initializeNew(settings, false, "new_manager", "initial-password");
            assertTrue(DatabaseSetup.availableDatabases(settings).contains(settings.database()));
            assertEquals("2", readValue(settings, "SELECT COUNT(*) FROM roles"));
            assertEquals("3", readValue(settings, "SELECT COUNT(*) FROM shifts WHERE is_active = 1"));
            assertEquals("0", readValue(settings, "SELECT COUNT(*) FROM products"));
            assertEquals("0", readValue(settings, "SELECT COUNT(*) FROM sales"));
            String hash = adminHash(settings, "new_manager");
            assertTrue(PasswordHasher.matches("initial-password", hash));

            DatabaseSetup.connectExisting(settings);
            SQLException duplicate = assertThrows(SQLException.class,
                    () -> DatabaseSetup.initializeNew(settings, true, "other_manager", "other-password"));
            assertEquals(1007, duplicate.getErrorCode());
            assertEquals(hash, adminHash(settings, "new_manager"));
            assertEquals("0", readValue(settings, "SELECT COUNT(*) FROM sales"));

            try (var connection = DatabaseConnection.open(settings, true);
                 var statement = connection.createStatement()) {
                statement.executeUpdate("UPDATE employees SET password_hash = 'REPLACE_WITH_REAL_PASSWORD_HASH'");
            }
            assertThrows(DatabaseSetup.SetupException.class, () -> DatabaseSetup.connectExisting(settings));
            assertEquals("REPLACE_WITH_REAL_PASSWORD_HASH", adminHash(settings, "new_manager"));
        } finally {
            drop(settings);
        }
    }

    @Test
    @EnabledIfEnvironmentVariable(named = "PHARMACY_DB_WRITE_INTEGRATION_TEST", matches = "true")
    void demoImportPreservesSeedRelationsAndFailedAttemptCanRetry() throws Exception {
        DatabaseSettings settings = disposableDatabase();
        try {
            assertThrows(DatabaseSetup.SetupException.class,
                    () -> DatabaseSetup.initializeNew(settings, true, "staff_demo", "initial-password"));
            assertFalse(DatabaseSetup.availableDatabases(settings).contains(settings.database()));

            DatabaseSetup.initializeNew(settings, true, "my_demo_admin", "initial-password");
            DatabaseSetup.connectExisting(settings);
            assertTrue(PasswordHasher.matches("initial-password", adminHash(settings, "my_demo_admin")));
            assertEquals("0", readValue(settings, "SELECT COUNT(*) FROM employees WHERE username = 'admin_demo'"));
            assertTrue(Integer.parseInt(readValue(settings, "SELECT COUNT(*) FROM sales")) > 1);
            assertTrue(Integer.parseInt(readValue(settings, """
                    SELECT COUNT(*) FROM work_schedules s JOIN employees e ON e.employee_id = s.created_by
                    WHERE e.username = 'my_demo_admin'
                    """)) > 0);
        } finally {
            drop(settings);
        }
    }

    private static DatabaseSettings disposableDatabase() {
        return new DatabaseSettings(env("PHARMACY_DB_HOST", "127.0.0.1"),
                Integer.parseInt(env("PHARMACY_DB_PORT", "3306")),
                "pharmacy_setup_test_" + UUID.randomUUID().toString().replace("-", ""),
                env("PHARMACY_DB_USER", "root"), env("PHARMACY_DB_PASSWORD", ""));
    }

    private static String env(String name, String fallback) {
        String value = System.getenv(name);
        return value == null ? fallback : value;
    }

    private static String adminHash(DatabaseSettings settings, String username) throws SQLException {
        try (Connection connection = DatabaseConnection.open(settings, true);
             var statement = connection.prepareStatement("""
                     SELECT e.password_hash FROM employees e JOIN roles r ON r.role_id = e.role_id
                     WHERE r.role_code = 'ADMIN' AND e.username = ? AND e.is_active = 1
                     """)) {
            statement.setString(1, username);
            try (var rows = statement.executeQuery()) {
                assertTrue(rows.next());
                return rows.getString(1);
            }
        }
    }

    private static String readValue(DatabaseSettings settings, String query) throws SQLException {
        try (Connection connection = DatabaseConnection.open(settings, true);
             var statement = connection.createStatement();
             var rows = statement.executeQuery(query)) {
            assertTrue(rows.next());
            return rows.getString(1);
        }
    }

    private static void drop(DatabaseSettings settings) throws SQLException {
        assertTrue(settings.database().matches("pharmacy_setup_test_[a-f0-9]{32}"));
        try (Connection connection = DatabaseConnection.open(settings, false);
             var statement = connection.createStatement()) {
            statement.executeUpdate("DROP DATABASE IF EXISTS `" + settings.database() + "`");
        }
    }
}
