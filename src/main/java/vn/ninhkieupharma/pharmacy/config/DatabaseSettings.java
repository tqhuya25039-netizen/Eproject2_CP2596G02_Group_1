package vn.ninhkieupharma.pharmacy.config;

import java.util.Objects;

public record DatabaseSettings(String host, int port, String database, String username, String password) {
    public DatabaseSettings {
        host = Objects.requireNonNull(host).strip();
        database = Objects.requireNonNull(database).strip();
        username = Objects.requireNonNull(username).strip();
        Objects.requireNonNull(password);
        if (!host.matches("[A-Za-z0-9.-]+") || port < 1 || port > 65535) {
            throw new IllegalArgumentException("Enter a valid MySQL host and port (1–65535).");
        }
        if (!database.matches("[A-Za-z0-9_]{1,64}")) {
            throw new IllegalArgumentException("The database name must be 1–64 characters and use only letters, digits, or underscores.");
        }
        if (username.isBlank()) {
            throw new IllegalArgumentException("Enter the MySQL username.");
        }
    }

    static DatabaseSettings fromEnvironment() {
        String port = environment("PHARMACY_DB_PORT", "3306");
        int portNumber;
        try {
            portNumber = Integer.parseInt(port);
        } catch (NumberFormatException exception) {
            throw new IllegalStateException("PHARMACY_DB_PORT must be a valid TCP port.", exception);
        }
        return new DatabaseSettings(environment("PHARMACY_DB_HOST", "127.0.0.1"), portNumber,
                environment("PHARMACY_DB_NAME", "nkp_db"), environment("PHARMACY_DB_USER", "root"),
                Objects.requireNonNullElse(System.getenv("PHARMACY_DB_PASSWORD"), ""));
    }

    private static String environment(String name, String defaultValue) {
        String value = System.getenv(name);
        return value == null || value.isBlank() ? defaultValue : value.strip();
    }

    @Override
    public String toString() {
        return "DatabaseSettings[host=" + host + ", port=" + port + ", database=" + database
                + ", username=" + username + "]";
    }
}
