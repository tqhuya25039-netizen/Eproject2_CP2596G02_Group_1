package vn.ninhkieupharma.pharmacy.ui;

import javafx.beans.binding.Bindings;
import javafx.concurrent.Task;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.control.RadioButton;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.image.Image;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.stage.Window;
import vn.ninhkieupharma.pharmacy.config.DatabaseConnection;
import vn.ninhkieupharma.pharmacy.config.DatabaseSettings;
import vn.ninhkieupharma.pharmacy.config.DatabaseSetup;

import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.Optional;
import java.util.concurrent.Callable;
import java.util.function.Consumer;

public final class DatabaseSetupDialog {
    private static final String RESOURCE_ROOT = "/vn/ninhkieupharma/pharmacy/";

    private final Stage stage = new Stage();
    private final TextField host = new TextField();
    private final TextField port = new TextField();
    private final TextField mysqlUser = new TextField();
    private final PasswordField mysqlPassword = new PasswordField();
    private final RadioButton existingMode = new RadioButton("Use an existing database");
    private final RadioButton createMode = new RadioButton("Create a new database");
    private final ComboBox<String> existingDatabase = new ComboBox<>();
    private final TextField newDatabase = new TextField();
    private final CheckBox sampleData = new CheckBox("Load sample data");
    private final TextField adminUsername = new TextField("admin");
    private final PasswordField adminPassword = new PasswordField();
    private final PasswordField adminPasswordAgain = new PasswordField();
    private final Button findDatabases = button("Test Connection", "button-secondary");
    private final Button cancel = button("Cancel", "button-secondary");
    private final Button apply = button("Connect", "button-primary");
    private final Label status = new Label();
    private final ProgressIndicator progress = new ProgressIndicator();
    private final VBox form;
    private DatabaseSettings result;

    private DatabaseSetupDialog(Window owner, DatabaseSettings initial) {
        if (owner != null && owner.isShowing()) {
            stage.initOwner(owner);
            stage.initModality(Modality.WINDOW_MODAL);
        } else {
            stage.initModality(Modality.APPLICATION_MODAL);
        }
        stage.setTitle("Database Setup | Ninh Kieu Pharma");
        stage.getIcons().add(new Image(resource("images/ninh-kieu-pharma-icon-capsule.png")));
        stage.setMinWidth(580);
        stage.setMinHeight(450);

        host.setText(initial == null ? "127.0.0.1" : initial.host());
        port.setText(Integer.toString(initial == null ? 3306 : initial.port()));
        mysqlUser.setText(initial == null ? "root" : initial.username());
        mysqlPassword.setText(initial == null ? "" : initial.password());
        existingDatabase.setEditable(true);
        existingDatabase.setMaxWidth(Double.MAX_VALUE);
        existingDatabase.setValue(initial == null ? "nkp_db" : initial.database());
        newDatabase.setPromptText("For example, nkp_db_new");

        ToggleGroup databaseMode = new ToggleGroup();
        existingMode.setToggleGroup(databaseMode);
        createMode.setToggleGroup(databaseMode);
        existingMode.setSelected(true);
        newDatabase.visibleProperty().bind(createMode.selectedProperty());
        newDatabase.managedProperty().bind(newDatabase.visibleProperty());
        existingDatabase.visibleProperty().bind(existingMode.selectedProperty());
        existingDatabase.managedProperty().bind(existingDatabase.visibleProperty());

        Label existingHint = note("Sign in with an existing application account from this database.");
        existingHint.visibleProperty().bind(existingMode.selectedProperty());
        existingHint.managedProperty().bind(existingHint.visibleProperty());
        Label sampleHint = note("Add sample products, inventory, customers, and invoices for testing.");
        VBox initialize = new VBox(8, sampleData, sampleHint, heading("First Administrator Account"),
                field("Administrator username", adminUsername),
                fieldRow(field("Administrator password", adminPassword), field("Confirm password", adminPasswordAgain)));
        initialize.getStyleClass().add("setup-initialize");
        initialize.visibleProperty().bind(createMode.selectedProperty());
        initialize.managedProperty().bind(initialize.visibleProperty());

        VBox serverAddress = field("Host", host);
        VBox serverPort = field("Port", port);
        serverPort.setPrefWidth(140);
        HBox.setHgrow(serverAddress, Priority.ALWAYS);
        VBox connection = section(heading("MySQL Server"), new HBox(12, serverAddress, serverPort),
                fieldRow(field("MySQL username", mysqlUser), field("MySQL password", mysqlPassword)),
                findDatabases);
        HBox modeRow = new HBox(20, existingMode, createMode);
        modeRow.getStyleClass().add("setup-mode");
        StackPane databaseName = new StackPane(existingDatabase, newDatabase);
        Label databaseLabel = new Label("Database name");
        databaseLabel.getStyleClass().add("field-label");
        databaseLabel.labelForProperty().bind(Bindings.when(createMode.selectedProperty())
                .then((Node) newDatabase).otherwise(existingDatabase));
        VBox database = section(heading("Database"), modeRow,
                new VBox(5, databaseLabel, databaseName), existingHint, initialize);
        form = new VBox(14, connection, database);
        form.getStyleClass().add("setup-form");

        ScrollPane scroll = new ScrollPane(form);
        scroll.getStyleClass().add("setup-scroll");
        scroll.setFitToWidth(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);

        Label title = new Label("Database Setup");
        title.getStyleClass().add("setup-title");
        VBox header = new VBox(title);
        header.getStyleClass().add("setup-header");

        status.getStyleClass().add("setup-status");
        status.setWrapText(true);
        status.setMaxWidth(Double.MAX_VALUE);
        status.visibleProperty().bind(status.textProperty().isNotEmpty());
        status.managedProperty().bind(status.visibleProperty());
        progress.setMaxSize(19, 19);
        progress.setVisible(false);
        progress.managedProperty().bind(progress.visibleProperty());
        HBox statusRow = new HBox(10, progress, status);
        statusRow.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(status, Priority.ALWAYS);
        statusRow.managedProperty().bind(status.visibleProperty());
        HBox actions = new HBox(10, cancel, apply);
        actions.setAlignment(Pos.CENTER_RIGHT);
        VBox footer = new VBox(10, statusRow, actions);
        footer.getStyleClass().add("setup-footer");

        BorderPane layout = new BorderPane(scroll, header, null, footer, null);
        layout.getStyleClass().add("setup-root");
        double screenHeight = Screen.getPrimary().getVisualBounds().getHeight();
        Scene scene = new Scene(layout, 665, Math.min(718, screenHeight - 48));
        scene.getStylesheets().addAll(resource("styles/app.css"), resource("styles/database-setup.css"));
        stage.setScene(scene);

        createMode.selectedProperty().addListener((observable, oldValue, creating) -> {
            apply.setText(creating ? "Create and Connect" : "Connect");
            showStatus("", false);
        });
        findDatabases.setOnAction(event -> checkServer());
        apply.setDefaultButton(true);
        apply.setOnAction(event -> applySettings());
        cancel.setCancelButton(true);
        cancel.setOnAction(event -> stage.close());
        stage.setOnCloseRequest(event -> {
            if (progress.isVisible()) {
                event.consume();
            }
        });
    }

    public static Optional<DatabaseSettings> show(Window owner, DatabaseSettings initial) {
        DatabaseSetupDialog dialog = new DatabaseSetupDialog(owner, initial);
        dialog.stage.showAndWait();
        return Optional.ofNullable(dialog.result);
    }

    private void checkServer() {
        try {
            DatabaseSettings settings = readSettings("nkp_db");
            runTask("Checking the MySQL server…", () -> DatabaseSetup.availableDatabases(settings), names -> {
                if (createMode.isSelected()) {
                    showStatus("Connected to the MySQL server.", false);
                    return;
                }
                String typedDatabase = existingDatabase.getEditor().getText();
                existingDatabase.getItems().setAll(names);
                existingDatabase.setValue(typedDatabase);
                showStatus(names.isEmpty() ? "Connected. No databases are visible to this account."
                        : "Connected. Choose a database from the list.", false);
                if (!names.isEmpty()) {
                    existingDatabase.show();
                }
            });
        } catch (IllegalArgumentException exception) {
            showStatus(exception.getMessage(), true);
        }
    }

    private void applySettings() {
        try {
            if (createMode.isSelected()) {
                DatabaseSettings settings = readSettings(newDatabase.getText());
                String admin = adminUsername.getText().strip();
                String password = adminPassword.getText();
                if (admin.isBlank() || admin.codePointCount(0, admin.length()) > 50) {
                    throw new IllegalArgumentException("The administrator username must be 1–50 characters long.");
                }
                if (password.isBlank() || password.getBytes(StandardCharsets.UTF_8).length > 72) {
                    throw new IllegalArgumentException("Enter an administrator password of up to 72 UTF-8 bytes.");
                }
                if (!password.equals(adminPasswordAgain.getText())) {
                    throw new IllegalArgumentException("The administrator passwords must match.");
                }
                boolean loadSampleData = sampleData.isSelected();
                runTask("Creating the database…", () -> {
                    DatabaseSetup.initializeNew(settings, loadSampleData, admin, password);
                    return settings;
                }, this::finish);
            } else {
                DatabaseSettings settings = readSettings(existingDatabase.getEditor().getText());
                runTask("Checking the database…", () -> {
                    DatabaseSetup.connectExisting(settings);
                    return settings;
                }, this::finish);
            }
        } catch (IllegalArgumentException exception) {
            showStatus(exception.getMessage(), true);
        }
    }

    private DatabaseSettings readSettings(String database) {
        int portNumber;
        try {
            portNumber = Integer.parseInt(port.getText().strip());
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("Enter a MySQL port number from 1 to 65535.");
        }
        return new DatabaseSettings(host.getText(), portNumber, database, mysqlUser.getText(), mysqlPassword.getText());
    }

    private <T> void runTask(String pendingMessage, Callable<T> operation, Consumer<T> onSuccess) {
        setBusy(true);
        showStatus(pendingMessage, false);
        Task<T> task = new Task<>() {
            @Override
            protected T call() throws Exception {
                return operation.call();
            }
        };
        task.setOnSucceeded(event -> {
            setBusy(false);
            onSuccess.accept(task.getValue());
        });
        task.setOnFailed(event -> {
            setBusy(false);
            showStatus(connectionError(task.getException()), true);
        });
        Thread thread = new Thread(task, "mysql-setup");
        thread.setDaemon(true);
        thread.start();
    }

    private void showStatus(String message, boolean error) {
        status.setText(message);
        status.getStyleClass().remove("form-error");
        if (error) {
            status.getStyleClass().add("form-error");
        }
    }

    private void setBusy(boolean busy) {
        form.setDisable(busy);
        cancel.setDisable(busy);
        apply.setDisable(busy);
        progress.setVisible(busy);
    }

    private void finish(DatabaseSettings settings) {
        result = settings;
        mysqlPassword.clear();
        adminPassword.clear();
        adminPasswordAgain.clear();
        stage.close();
    }

    static String connectionError(Throwable exception) {
        if (exception instanceof DatabaseConnection.MissingSchemaException) {
            return "This database is missing required tables or columns. Choose a compatible database or create a new one.";
        }
        if (exception instanceof DatabaseSetup.SetupException || exception instanceof IllegalArgumentException) {
            return exception.getMessage();
        }
        if (exception instanceof SQLException sqlException) {
            int code = sqlException.getErrorCode();
            String state = sqlException.getSQLState();
            if (state != null && state.startsWith("08")) {
                return "Could not reach MySQL. Check the host, port, and server status.";
            }
            return switch (code) {
                case 1007 -> "This database already exists. Connect to it or choose a different name.";
                case 1044, 1142, 1227 -> "The MySQL account lacks permission for this operation.";
                case 1045 -> "MySQL denied access. Check the MySQL username and password.";
                case 1049 -> "Database not found. Check its name or create a new one.";
                default -> "Could not complete database setup" + (code == 0 ? "." : " (MySQL error " + code + ")")
                        + (sqlException.getMessage() == null ? "." : ": " + sqlException.getMessage());
            };
        }
        return "Could not complete database setup.";
    }

    private static String resource(String name) {
        return DatabaseSetupDialog.class.getResource(RESOURCE_ROOT + name).toExternalForm();
    }

    private static VBox section(Node... content) {
        VBox box = new VBox(10, content);
        box.getStyleClass().add("setup-section");
        return box;
    }

    private static HBox fieldRow(VBox left, VBox right) {
        HBox row = new HBox(12, left, right);
        HBox.setHgrow(left, Priority.ALWAYS);
        HBox.setHgrow(right, Priority.ALWAYS);
        left.setPrefWidth(0);
        right.setPrefWidth(0);
        return row;
    }

    private static VBox field(String labelText, TextField input) {
        Label label = new Label(labelText);
        label.getStyleClass().add("field-label");
        label.setLabelFor(input);
        input.getStyleClass().add("text-input");
        return new VBox(5, label, input);
    }

    private static Label note(String text) {
        Label label = new Label(text);
        label.getStyleClass().add("muted-text");
        label.setWrapText(true);
        return label;
    }

    private static Label heading(String text) {
        Label label = new Label(text);
        label.getStyleClass().add("setup-heading");
        return label;
    }

    private static Button button(String text, String styleClass) {
        Button button = new Button(text);
        button.getStyleClass().add(styleClass);
        return button;
    }
}
