package vn.ninhkieupharma.pharmacy;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.image.Image;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;
import vn.ninhkieupharma.pharmacy.config.DatabaseConnection;
import vn.ninhkieupharma.pharmacy.config.DatabaseSettings;
import vn.ninhkieupharma.pharmacy.config.DatabaseSetup;
import vn.ninhkieupharma.pharmacy.config.WindowsDatabaseConfig;
import vn.ninhkieupharma.pharmacy.common.auth.UserDAOImpl;
import vn.ninhkieupharma.pharmacy.common.auth.AuthenticationService;
import vn.ninhkieupharma.pharmacy.common.dao.DataAccessException;
import vn.ninhkieupharma.pharmacy.common.service.ExchangeRateService;
import vn.ninhkieupharma.pharmacy.ui.DatabaseSetupDialog;
import vn.ninhkieupharma.pharmacy.ui.LoginController;
import vn.ninhkieupharma.pharmacy.common.service.Localization;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Objects;

public class NinhKieuPharmaApp extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        boolean desktop = getParameters().getRaw().contains("--desktop");
        if (desktop) {
            Platform.setImplicitExit(false);
            if (!configureDesktopDatabase()) {
                Platform.exit();
                return;
            }
        }
        AuthenticationService authenticationService;
        ExchangeRateService exchangeRateService;
        try {
            UserDAOImpl users = new UserDAOImpl();
            if (!desktop) {
                DatabaseConnection.verifySchema();
                users.prepareDevelopmentSampleAccount();
            }
            authenticationService = new AuthenticationService(users);
            exchangeRateService = new ExchangeRateService();
        } catch (DataAccessException exception) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("MySQL connection error");
            alert.setHeaderText("Could not initialize the MySQL database");
            alert.setContentText(exception.getMessage() + "\nDetails: " + rootCauseMessage(exception));
            alert.showAndWait();
            Platform.exit();
            return;
        } catch (DatabaseConnection.MissingSchemaException exception) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Database schema incomplete");
            alert.setHeaderText("The database is missing required tables or columns");
            alert.setContentText(exception.getMessage());
            alert.showAndWait();
            Platform.exit();
            return;
        } catch (SQLException | IllegalArgumentException | IllegalStateException exception) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("MySQL connection error");
            alert.setHeaderText("Could not connect to MySQL");
            alert.setContentText(exception.getMessage()
                    + "\nDetails: " + rootCauseMessage(exception)
                    + "\nMake sure MySQL is running and the database has been initialized.");
            alert.showAndWait();
            Platform.exit();
            return;
        }

        FXMLLoader loader = new FXMLLoader(NinhKieuPharmaApp.class.getResource(
                "/vn/ninhkieupharma/pharmacy/view/login.fxml"));
        Scene scene = new Scene(loader.load(), 1280, 800);
        scene.getStylesheets().add(Objects.requireNonNull(
                NinhKieuPharmaApp.class.getResource("/vn/ninhkieupharma/pharmacy/styles/app.css"))
                .toExternalForm());

        loader.<LoginController>getController().setServices(
                authenticationService, exchangeRateService);
        stage.setTitle("Ninh Kieu Pharma | "
                + Localization.text("Quản lý vận hành nhà thuốc"));
        stage.getIcons().add(new Image(Objects.requireNonNull(
                NinhKieuPharmaApp.class.getResourceAsStream(
                        "/vn/ninhkieupharma/pharmacy/images/ninh-kieu-pharma-icon-capsule.png"))));
        stage.setMinWidth(1080);
        stage.setMinHeight(700);
        stage.setScene(scene);
        stage.show();
        Platform.setImplicitExit(true);
    }

    private boolean configureDesktopDatabase() {
        DatabaseSettings saved = null;
        try {
            saved = WindowsDatabaseConfig.load().orElse(null);
            if (saved != null && !getParameters().getRaw().contains("--setup")) {
                DatabaseSetup.connectExisting(saved);
                DatabaseConnection.useSettings(saved);
                return true;
            }
        } catch (IOException | SQLException exception) {
            showSetupNotice("Set up the database connection again", rootCauseMessage(exception));
        }
        var selected = DatabaseSetupDialog.show(null, saved);
        if (selected.isEmpty()) {
            return false;
        }
        DatabaseSettings settings = selected.get();
        DatabaseConnection.useSettings(settings);
        try {
            WindowsDatabaseConfig.save(settings);
        } catch (IOException exception) {
            showSetupNotice("Could not save the database connection",
                    "You can sign in now. You may need to select the database again the next time you open the app.");
        }
        return true;
    }

    private static void showSetupNotice(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Ninh Kieu Pharma");
        alert.setHeaderText(title);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private static String rootCauseMessage(Throwable exception) {
        Throwable cause = exception;
        while (cause.getCause() != null && cause.getCause() != cause) {
            cause = cause.getCause();
        }
        return cause.getMessage() == null ? cause.getClass().getSimpleName() : cause.getMessage();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
