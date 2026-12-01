package vn.ninhkieupharma.pharmacy.ui;

import org.junit.jupiter.api.Test;

import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.assertTrue;

class DatabaseSetupDialogTest {
    @Test
    void showsTheMySqlCauseForUnmappedSetupErrors() {
        SQLException exception = new SQLException("Incorrect string value for column role_name", "HY000", 1366);

        String message = DatabaseSetupDialog.connectionError(exception);

        assertTrue(message.contains("MySQL error 1366"));
        assertTrue(message.contains("Incorrect string value for column role_name"));
    }
}
