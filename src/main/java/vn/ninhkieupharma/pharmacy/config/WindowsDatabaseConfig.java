package vn.ninhkieupharma.pharmacy.config;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Base64;
import java.util.Optional;
import java.util.Properties;
import java.util.concurrent.TimeUnit;

public final class WindowsDatabaseConfig {
    private static final String WINDOWS_DATA_PROTECTION = """
            $ErrorActionPreference = 'Stop'
            Add-Type -AssemblyName System.Security
            $bytes = [Convert]::FromBase64String([Console]::In.ReadLine())
            $scope = [Security.Cryptography.DataProtectionScope]::CurrentUser
            $data = [Security.Cryptography.ProtectedData]::%s($bytes, $null, $scope)
            [Console]::WriteLine([Convert]::ToBase64String($data))
            """;

    private WindowsDatabaseConfig() {
    }

    public static Optional<DatabaseSettings> load() throws IOException {
        Path file = settingsFile();
        if (Files.notExists(file)) {
            return Optional.empty();
        }
        Properties properties = new Properties();
        try (var stream = Files.newInputStream(file)) {
            properties.load(stream);
        } catch (IllegalArgumentException exception) {
            throw new IOException("The database configuration file is invalid.", exception);
        }
        try {
            String encrypted = properties.getProperty("encryptedPassword");
            if (encrypted == null || encrypted.isBlank()) {
                throw new IOException("The database configuration file is missing its Windows-protected password.");
            }
            String password = new String(Base64.getDecoder().decode(protect("Unprotect", encrypted)),
                    StandardCharsets.UTF_8);
            return Optional.of(new DatabaseSettings(properties.getProperty("host", ""),
                    Integer.parseInt(properties.getProperty("port", "")), properties.getProperty("database", ""),
                    properties.getProperty("username", ""), password));
        } catch (IllegalArgumentException exception) {
            throw new IOException("The database configuration file is invalid.", exception);
        }
    }

    public static void save(DatabaseSettings settings) throws IOException {
        Path file = settingsFile();
        Properties properties = new Properties();
        properties.setProperty("host", settings.host());
        properties.setProperty("port", Integer.toString(settings.port()));
        properties.setProperty("database", settings.database());
        properties.setProperty("username", settings.username());
        properties.setProperty("encryptedPassword", protect("Protect", Base64.getEncoder()
                .encodeToString(settings.password().getBytes(StandardCharsets.UTF_8))));
        Files.createDirectories(file.getParent());
        Path temporary = Files.createTempFile(file.getParent(), "database-", ".tmp");
        try {
            try (var stream = Files.newOutputStream(temporary)) {
                properties.store(stream, "Ninh Kieu Pharma");
            }
            try {
                Files.move(temporary, file, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException exception) {
                Files.move(temporary, file, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(temporary);
        }
    }

    private static Path settingsFile() throws IOException {
        String localAppData = System.getenv("LOCALAPPDATA");
        if (localAppData == null || localAppData.isBlank()) {
            throw new IOException("The Windows LocalAppData folder is unavailable.");
        }
        return Path.of(localAppData, "Ninh Kieu Pharma", "database.properties");
    }

    private static String protect(String operation, String value) throws IOException {
        String windows = System.getenv("SystemRoot");
        if (windows == null || windows.isBlank()) {
            throw new IOException("The Windows system folder could not be found.");
        }
        Path powershell = Path.of(windows, "System32", "WindowsPowerShell", "v1.0", "powershell.exe");
        Process process = new ProcessBuilder(powershell.toString(), "-NoLogo", "-NoProfile",
                "-NonInteractive", "-WindowStyle", "Hidden", "-Command", WINDOWS_DATA_PROTECTION.formatted(operation))
                .redirectError(ProcessBuilder.Redirect.DISCARD).start();
        try {
            try (var stream = process.getOutputStream()) {
                stream.write((value + "\n").getBytes(StandardCharsets.US_ASCII));
            }
            if (!process.waitFor(10, TimeUnit.SECONDS) || process.exitValue() != 0) {
                throw new IOException("Could not use Windows password protection.");
            }
            try (var stream = process.getInputStream();
                 var reader = new java.io.BufferedReader(new java.io.InputStreamReader(stream, StandardCharsets.US_ASCII))) {
                String result = reader.readLine();
                if (result == null) {
                    throw new IOException("Windows did not return password data.");
                }
                return result;
            }
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new IOException("Processing the database credentials was interrupted.", exception);
        } finally {
            process.destroyForcibly();
        }
    }
}
