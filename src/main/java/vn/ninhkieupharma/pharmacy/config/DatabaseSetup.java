package vn.ninhkieupharma.pharmacy.config;

import vn.ninhkieupharma.pharmacy.common.auth.PasswordHasher;
import vn.ninhkieupharma.pharmacy.domain.hr.StoreShift;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Time;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

public final class DatabaseSetup {
    private static final String DATABASE_RESOURCE = "/database/01_nkp_db.sql";
    private static final Pattern LOGIN_HASH = Pattern.compile("\\$2a?\\$(?:0[4-9]|[12][0-9]|30)\\$[./A-Za-z0-9]{53}");
    private static final Pattern SCHEMA_COMMAND = Pattern.compile("(?is)CREATE TABLE [a-z_0-9]+\\s*\\(.*");
    private static final Pattern SAMPLE_COMMAND = Pattern.compile("(?is)(?:INSERT INTO|UPDATE) [a-z_0-9]+\\s+.*");

    private DatabaseSetup() {
    }

    public static List<String> availableDatabases(DatabaseSettings settings) throws SQLException {
        try (Connection connection = DatabaseConnection.open(settings, false);
             Statement statement = connection.createStatement();
             var rows = statement.executeQuery("""
                     SELECT SCHEMA_NAME FROM information_schema.SCHEMATA
                     WHERE SCHEMA_NAME NOT IN ('information_schema', 'mysql', 'performance_schema', 'sys')
                     ORDER BY SCHEMA_NAME
                     """)) {
            List<String> schemas = new ArrayList<>();
            while (rows.next()) {
                schemas.add(rows.getString(1));
            }
            return List.copyOf(schemas);
        }
    }

    public static void connectExisting(DatabaseSettings settings) throws SQLException {
        DatabaseConnection.verifySchema(settings);
        try (Connection connection = DatabaseConnection.open(settings, true)) {
            connection.setReadOnly(true);
            try (Statement statement = connection.createStatement();
                 var rows = statement.executeQuery("""
                         SELECT e.password_hash FROM employees e
                         JOIN roles r ON r.role_id = e.role_id
                         WHERE e.is_active = 1 AND e.username IS NOT NULL AND e.username <> ''
                           AND e.password_hash IS NOT NULL AND r.role_code IN ('ADMIN', 'STAFF')
                         """)) {
                while (rows.next()) {
                    if (LOGIN_HASH.matcher(rows.getString(1)).matches()) {
                        return;
                    }
                }
            }
        }
        throw new SetupException("This database has no active application account that can sign in.");
    }

    public static void initializeNew(DatabaseSettings settings, boolean loadSampleData,
                                     String adminUsername, String adminPassword) throws SQLException {
        String username = adminUsername == null ? "" : adminUsername.strip();
        if (username.isBlank() || username.codePointCount(0, username.length()) > 50) {
            throw new IllegalArgumentException("The administrator username must be 1–50 characters long.");
        }
        String hash = PasswordHasher.hash(adminPassword);
        List<String> schema = readScript(DATABASE_RESOURCE, "SCHEMA", SCHEMA_COMMAND);
        List<String> sample = loadSampleData
                ? readScript(DATABASE_RESOURCE, "SAMPLE_DATA", SAMPLE_COMMAND) : List.of();
        String database = "`" + settings.database().replace("`", "``") + "`";

        try (Connection server = DatabaseConnection.open(settings, false);
             Statement databaseCommand = server.createStatement()) {
            // A successful CREATE gives this call ownership of an empty database for cleanup on failure.
            databaseCommand.executeUpdate("CREATE DATABASE " + database
                    + " CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci");
            try {
                try (Connection connection = DatabaseConnection.open(settings, true)) {
                    executeScript(connection, schema);
                    initializeRows(connection, loadSampleData, sample, username, hash);
                }
                DatabaseConnection.verifySchema(settings);
            } catch (SQLException | RuntimeException exception) {
                try {
                    databaseCommand.executeUpdate("DROP DATABASE " + database);
                } catch (SQLException cleanupFailure) {
                    SetupException incomplete = new SetupException("Database setup failed, and the new database could not be removed. "
                            + "Check MySQL permissions or try again with a different database name.", exception);
                    incomplete.addSuppressed(cleanupFailure);
                    throw incomplete;
                }
                throw exception;
            }
        }
    }

    private static void initializeRows(Connection connection, boolean loadSampleData, List<String> sample,
                                       String username, String hash) throws SQLException {
        connection.setAutoCommit(false);
        try {
            if (loadSampleData) {
                executeScript(connection, sample);
                setSampleAdministrator(connection, username, hash);
            } else {
                createBaseRows(connection, username, hash);
            }
            connection.commit();
        } catch (SQLException | RuntimeException exception) {
            try {
                connection.rollback();
            } catch (SQLException rollbackFailure) {
                exception.addSuppressed(rollbackFailure);
            }
            throw exception;
        }
    }

    private static void setSampleAdministrator(Connection connection, String username, String hash) throws SQLException {
        try (var statement = connection.prepareStatement("""
                UPDATE employees e JOIN roles r ON e.role_id = r.role_id
                SET e.username = ?, e.password_hash = ?
                WHERE e.username = 'admin_demo' AND r.role_code = 'ADMIN'
                """)) {
            statement.setString(1, username);
            statement.setString(2, hash);
            if (statement.executeUpdate() != 1) {
                throw new SetupException("The sample data is missing the administrator account required for setup.");
            }
        } catch (SQLException exception) {
            if (exception.getErrorCode() == 1062) {
                throw new SetupException("That administrator username is already used by a sample account. Choose another username.", exception);
            }
            throw exception;
        }
    }

    private static void createBaseRows(Connection connection, String username, String hash) throws SQLException {
        try (Statement statement = connection.createStatement()) {
            statement.executeUpdate("""
                    INSERT INTO roles (role_code, role_name) VALUES ('ADMIN', 'Quản trị viên'), ('STAFF', 'Nhân viên')
                    """);
        }
        try (var statement = connection.prepareStatement("""
                INSERT INTO employees (role_id, username, password_hash, is_active, account_created_at)
                SELECT role_id, ?, ?, 1, CURRENT_TIMESTAMP FROM roles WHERE role_code = 'ADMIN'
                """)) {
            statement.setString(1, username);
            statement.setString(2, hash);
            statement.executeUpdate();
        }
        try (var statement = connection.prepareStatement("""
                INSERT INTO shifts (shift_name, start_time, end_time, break_minutes) VALUES (?, ?, ?, ?)
                """)) {
            for (StoreShift shift : StoreShift.standardShifts()) {
                statement.setString(1, shift.label());
                statement.setTime(2, Time.valueOf(shift.startTime()));
                statement.setTime(3, Time.valueOf(shift.endTime()));
                statement.setInt(4, shift == StoreShift.EVENING ? 15 : 0);
                statement.addBatch();
            }
            statement.executeBatch();
        }
    }

    private static List<String> readScript(
            String resource, String sectionName, Pattern allowedCommand) throws SQLException {
        try (var input = DatabaseSetup.class.getResourceAsStream(resource)) {
            if (input == null) {
                throw new SetupException("The installation is missing a required SQL file.");
            }
            String source = new String(input.readAllBytes(), StandardCharsets.UTF_8);
            List<String> commands = new ArrayList<>();
            for (String command : splitStatements(extractSection(source, sectionName))) {
                if (command.matches("(?is)SET NAMES utf8mb4|START TRANSACTION|COMMIT|USE nkp_db"
                        + "|CREATE DATABASE IF NOT EXISTS nkp_db\\s+CHARACTER SET utf8mb4\\s+COLLATE utf8mb4_unicode_ci")) {
                    continue;
                }
                if (!allowedCommand.matcher(command).matches()) {
                    throw new SetupException("A bundled SQL file contains a statement that cannot be used during setup.");
                }
                commands.add(command);
            }
            return commands;
        } catch (IOException exception) {
            throw new SetupException("Could not read a bundled SQL file.", exception);
        }
    }

    static String extractSection(String source, String sectionName) throws SetupException {
        String beginMarker = "-- BEGIN SECTION: " + sectionName;
        String endMarker = "-- END SECTION: " + sectionName;
        int begin = source.indexOf(beginMarker);
        int end = source.indexOf(endMarker);
        if (begin < 0 || end < 0 || end <= begin
                || source.indexOf(beginMarker, begin + beginMarker.length()) >= 0
                || source.indexOf(endMarker, end + endMarker.length()) >= 0) {
            throw new SetupException("A bundled SQL file has a missing or duplicated section.");
        }
        int contentStart = source.indexOf('\n', begin + beginMarker.length());
        if (contentStart < 0 || contentStart >= end) {
            throw new SetupException("A bundled SQL file has an invalid section.");
        }
        return source.substring(contentStart + 1, end);
    }

    static List<String> splitStatements(String source) throws SetupException {
        List<String> statements = new ArrayList<>();
        StringBuilder command = new StringBuilder();
        char quote = 0;
        for (int index = 0; index < source.length(); index++) {
            char current = source.charAt(index);
            char next = index + 1 < source.length() ? source.charAt(index + 1) : 0;
            if (quote != 0) {
                command.append(current);
                if ((current == '\\' && quote != '`' && next != 0) || (current == quote && next == quote)) {
                    command.append(next);
                    index++;
                } else if (current == quote) {
                    quote = 0;
                }
            } else if (current == '\'' || current == '"' || current == '`') {
                quote = current;
                command.append(current);
            } else if (current == '#' || (current == '-' && next == '-'
                    && (index + 2 == source.length() || Character.isWhitespace(source.charAt(index + 2))))) {
                while (index + 1 < source.length() && source.charAt(index + 1) != '\n') {
                    index++;
                }
            } else if (current == '/' && next == '*') {
                int end = source.indexOf("*/", index + 2);
                if (end < 0) {
                    throw new SetupException("A bundled SQL file has an unclosed comment.");
                }
                index = end + 1;
                command.append(' ');
            } else if (current == ';') {
                if (!command.isEmpty() && !command.toString().isBlank()) {
                    statements.add(command.toString().strip());
                }
                command.setLength(0);
            } else {
                command.append(current);
            }
        }
        if (quote != 0 || !command.toString().isBlank()) {
            throw new SetupException("A bundled SQL file has an incomplete statement.");
        }
        return statements;
    }

    private static void executeScript(Connection connection, List<String> commands) throws SQLException {
        try (Statement statement = connection.createStatement()) {
            for (String command : commands) {
                statement.executeUpdate(command);
            }
        }
    }

    public static final class SetupException extends SQLException {
        private SetupException(String message) {
            super(message);
        }

        private SetupException(String message, Throwable cause) {
            super(message, cause);
        }
    }
}
