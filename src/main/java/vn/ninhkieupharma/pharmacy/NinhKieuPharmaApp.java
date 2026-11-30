package vn.ninhkieupharma.pharmacy;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.image.Image;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;
import vn.ninhkieupharma.pharmacy.config.DatabaseConnection;
import vn.ninhkieupharma.pharmacy.common.auth.UserDAOImpl;
import vn.ninhkieupharma.pharmacy.common.auth.AuthenticationService;
import vn.ninhkieupharma.pharmacy.common.dao.DataAccessException;
import vn.ninhkieupharma.pharmacy.common.service.ExchangeRateService;
import vn.ninhkieupharma.pharmacy.ui.LoginController;
import vn.ninhkieupharma.pharmacy.common.service.Localization;

import java.io.IOException;
import java.util.Objects;

public class NinhKieuPharmaApp extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        AuthenticationService authenticationService;
        ExchangeRateService exchangeRateService;
        try {
            DatabaseConnection.verifySchema();
            authenticationService = new AuthenticationService(new UserDAOImpl());
            exchangeRateService = new ExchangeRateService();
        } catch (DataAccessException exception) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("MySQL connection error");
            alert.setHeaderText("Không thể khởi tạo database MySQL");
            alert.setContentText(exception.getMessage() + "\nChi tiết: " + rootCauseMessage(exception));
            alert.showAndWait();
            Platform.exit();
            return;
        } catch (DatabaseConnection.MissingSchemaException exception) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Database schema incomplete");
            alert.setHeaderText("Cơ sở dữ liệu thiếu bảng hoặc cột cần thiết");
            javafx.scene.control.TextArea details = new javafx.scene.control.TextArea(exception.getMessage());
            details.setEditable(false);
            details.setWrapText(true);
            details.setPrefRowCount(9);
            details.setPrefColumnCount(62);
            alert.getDialogPane().setContent(details);
            alert.getDialogPane().setMinWidth(560);
            alert.showAndWait();
            Platform.exit();
            return;
        } catch (java.sql.SQLException | IllegalStateException exception) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("MySQL connection error");
            alert.setHeaderText("Không thể kết nối database MySQL");
            alert.setContentText(exception.getMessage()
                    + "\nChi tiết: " + rootCauseMessage(exception)
                    + "\nKiểm tra XAMPP MySQL đã chạy và database/schema đã được tạo.");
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
