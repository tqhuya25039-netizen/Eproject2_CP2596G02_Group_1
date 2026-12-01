package vn.ninhkieupharma.pharmacy.ui;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.collections.FXCollections;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import vn.ninhkieupharma.pharmacy.NinhKieuPharmaApp;
import vn.ninhkieupharma.pharmacy.ui.LoginController;
import vn.ninhkieupharma.pharmacy.common.auth.AuthenticationService;
import vn.ninhkieupharma.pharmacy.common.dao.DataAccessException;
import vn.ninhkieupharma.pharmacy.common.model.ModuleRow;
import vn.ninhkieupharma.pharmacy.common.service.FeatureServices;
import vn.ninhkieupharma.pharmacy.common.service.ExchangeRateService;
import vn.ninhkieupharma.pharmacy.common.model.ModuleDefinition;
import vn.ninhkieupharma.pharmacy.common.auth.UserRole;
import vn.ninhkieupharma.pharmacy.common.service.ModuleCatalog;
import vn.ninhkieupharma.pharmacy.common.service.Localization;
import vn.ninhkieupharma.pharmacy.domain.sales.SalesReport;
import vn.ninhkieupharma.pharmacy.ui.PageRenderer;

import java.io.IOException;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;

public class MainController {
    @FXML
    private BorderPane root;
    @FXML
    private VBox navigation;
    @FXML
    private StackPane contentHost;
    @FXML
    private Label breadcrumbLabel;
    @FXML
    private Label userNameLabel;
    @FXML
    private Label roleLabel;
    @FXML
    private Label brandCaptionLabel;
    @FXML
    private Label demoBadgeLabel;
    @FXML
    private Button logoutButton;
    @FXML
    private Button languageButton;
    @FXML
    private Label exchangeRateStatusLabel;
    @FXML
    private FlowPane topActions;

    private UserRole role;
    private String username;
    private long authenticatedUserId;
    private Button selectedButton;
    private String selectedModuleId;
    private FeatureServices featureServices;
    private AuthenticationService authenticationService;
    private ExchangeRateService exchangeRateService;
    private PageRenderer activePageRenderer;

    public void setSession(
            String username, UserRole role, FeatureServices featureServices,
            AuthenticationService authenticationService,
            ExchangeRateService exchangeRateService) {
        setSession(-1, username, role, featureServices, authenticationService, exchangeRateService);
    }

    public void setSession(
            long authenticatedUserId, String username, UserRole role, FeatureServices featureServices,
            AuthenticationService authenticationService,
            ExchangeRateService exchangeRateService) {
        this.authenticatedUserId = authenticatedUserId;
        this.username = username;
        this.role = role;
        this.featureServices = Objects.requireNonNull(featureServices);
        this.authenticationService = Objects.requireNonNull(authenticationService);
        this.exchangeRateService = Objects.requireNonNull(exchangeRateService);
        userNameLabel.setText(username);
        roleLabel.setText(role.displayName());
        applyLanguage();
        buildNavigation();
        showDashboard();
        ExchangeRateService.Snapshot initialRate = exchangeRateService.snapshot();
        updateExchangeRateStatus(initialRate);
        CompletableFuture.supplyAsync(exchangeRateService::refreshOncePerDay)
                .whenComplete((snapshot, failure) -> Platform.runLater(() -> {
                    if (failure != null) {
                        exchangeRateStatusLabel.setText(Localization.text("Tỷ giá chưa sẵn sàng"));
                        exchangeRateStatusLabel.setTooltip(
                                new javafx.scene.control.Tooltip(failure.getMessage()));
                    } else {
                        updateExchangeRateStatus(snapshot);
                        if (Localization.isEnglish() && root.getScene() != null
                                && !Objects.equals(initialRate.usdToVnd(), snapshot.usdToVnd())) {
                            if (activePageRenderer == null) {
                                showDashboard();
                            } else {
                                activePageRenderer.refreshCurrency();
                            }
                        }
                    }
                }));
    }

    @FXML
    private void handleToggleLanguage() {
        Localization.toggleLanguage();
        applyLanguage();
        buildNavigation();
        if (selectedModuleId == null) {
            showDashboard();
        } else {
            ModuleCatalog.MODULES.stream()
                    .filter(module -> module.id().equals(selectedModuleId))
                    .findFirst()
                    .ifPresent(module -> showModule(module, findNavigationButton(module.id())));
        }
    }

    @FXML
    private void handleLogout() {
        try {
            FXMLLoader loader = new FXMLLoader(Objects.requireNonNull(
                    NinhKieuPharmaApp.class.getResource(
                            "/vn/ninhkieupharma/pharmacy/view/login.fxml")));
            Parent login = loader.load();
            loader.<LoginController>getController().setServices(
                    authenticationService, exchangeRateService);
            Stage stage = (Stage) root.getScene().getWindow();
            SceneFactory.setLoginScene(stage, login);
        } catch (IOException exception) {
            throw new IllegalStateException(
                    Localization.text("Không thể mở màn hình đăng nhập."), exception);
        }
    }

    private void buildNavigation() {
        navigation.getChildren().clear();
        Button dashboardButton = navigationButton(Localization.text("Tổng quan"));
        dashboardButton.setOnAction(event -> showDashboard());
        navigation.getChildren().add(dashboardButton);

        for (String group : ModuleCatalog.GROUPS) {
            List<ModuleDefinition> groupModules = ModuleCatalog.MODULES.stream()
                    .filter(module -> module.group().equals(group))
                    .filter(module -> !"UC-11".equals(module.id()))
                    .filter(module -> role == UserRole.ADMIN || module.staffAccessible())
                    .toList();
            if (groupModules.isEmpty()) {
                continue;
            }
            Label groupLabel = new Label(Localization.text(group).toUpperCase(
                    Localization.isEnglish() ? java.util.Locale.ENGLISH : java.util.Locale.forLanguageTag("vi-VN")));
            groupLabel.getStyleClass().add("nav-group-label");
            navigation.getChildren().add(groupLabel);
            for (ModuleDefinition module : groupModules) {
                Button button = navigationButton(Localization.text(module.title()));
                button.setOnAction(event -> showModule(module, button));
                navigation.getChildren().add(button);
            }
        }
    }

    private Button navigationButton(String text) {
        Button button = new Button(text);
        button.setMaxWidth(Double.MAX_VALUE);
        button.setAlignment(Pos.CENTER_LEFT);
        button.getStyleClass().add("nav-button");
        return button;
    }

    private void showModule(ModuleDefinition module, Button button) {
        if (role == UserRole.STAFF && !module.staffAccessible()) {
            showAccessDenied();
            return;
        }
        ModuleDefinition localizedModule = Localization.localize(module);
        PageRenderer renderer = new PageRenderer(
                featureServices, exchangeRateService, authenticatedUserId, role);
        Node page;
        try {
            page = renderer.render(localizedModule);
        } catch (DataAccessException exception) {
            if (!ModuleCatalog.GROUPS.getFirst().equals(module.group())) {
                throw exception;
            }
            showPageLoadError(exception);
            return;
        }
        selectedModuleId = module.id();
        setSelected(button);
        breadcrumbLabel.setText(localizedModule.title());
        activePageRenderer = renderer;
        contentHost.getChildren().setAll(scrollable(page));
    }

    private void showDashboard() {
        selectedModuleId = null;
        activePageRenderer = null;
        setSelected(null);
        breadcrumbLabel.setText(Localization.text("Tổng quan"));
        contentHost.getChildren().setAll(scrollable(createDashboard()));
    }

    private ScrollPane scrollable(Node content) {
        ScrollPane scrollPane = new ScrollPane(content);
        scrollPane.setFitToWidth(true);
        scrollPane.setFitToHeight(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.getStyleClass().add("page-scroll");
        return scrollPane;
    }

    private void setSelected(Button button) {
        if (selectedButton != null) {
            selectedButton.getStyleClass().remove("nav-button-selected");
        }
        selectedButton = button;
        if (button != null && !button.getStyleClass().contains("nav-button-selected")) {
            button.getStyleClass().add("nav-button-selected");
        }
    }

    private Node createDashboard() {
        if (role == UserRole.STAFF) {
            return createStaffDashboard();
        }
        VBox page = new VBox(24);
        page.getStyleClass().add("page");
        page.setPadding(new Insets(30, 36, 36, 36));

        VBox heading = new VBox(8);
        Label title = new Label(Localization.text("Xin chào, ") + username);
        title.getStyleClass().add("page-title");
        Label subtitle = new Label(Localization.text("Tổng quan hoạt động nhà thuốc Ninh Kiều"));
        subtitle.getStyleClass().add("page-description");
        heading.getChildren().addAll(title, subtitle);

        SalesReport.Totals completedSales = featureServices.salesService().completedSalesTotals();
        ModuleDefinition products = moduleById("UC-08");
        HBox cards = new HBox(16);
        cards.getChildren().addAll(
                overviewCard(Localization.text("NHÂN SỰ HOẠT ĐỘNG"),
                        activeEmployeeCount() + Localization.text(" nhân viên"),
                        Localization.text("Hồ sơ đang hoạt động")),
                overviewCard(Localization.text("SẢN PHẨM"),
                        featureServices.forModule(products).findAll(products).size()
                                + Localization.text(" mặt hàng"),
                        Localization.text("Danh mục đang lưu trong MySQL")),
                overviewCard(Localization.text("BIẾN ĐỘNG KHO"),
                        inventoryMovementQuantity() + Localization.text(" đơn vị"),
                        Localization.text("Tổng biến động đọc từ MySQL")),
                overviewCard(Localization.text("DOANH THU GHI NHẬN"),
                        SalesMoney.capture(exchangeRateService).format(completedSales.revenue(), 2),
                        completedSales.orderCount() + Localization.text(" hóa đơn đã ghi nhận")));

        VBox workspace = new VBox(14);
        workspace.getStyleClass().add("dashboard-panel");
        Label sectionTitle = new Label(Localization.text("Truy cập nhanh"));
        sectionTitle.getStyleClass().add("section-title");
        Label sectionDescription = new Label(
                Localization.text("Chọn nhóm nghiệp vụ để xem và cập nhật dữ liệu đang lưu trong MySQL."));
        sectionDescription.getStyleClass().add("page-description");
        HBox quickLinks = new HBox(12);
        for (String group : ModuleCatalog.GROUPS) {
            ModuleCatalog.MODULES.stream()
                    .filter(module -> module.group().equals(group))
                    .filter(module -> role == UserRole.ADMIN || module.staffAccessible())
                    .findFirst()
                    .ifPresent(module -> {
                        Button link = new Button(Localization.text(module.title()) + "  →");
                        link.getStyleClass().add("button-secondary");
                        link.setOnAction(event -> showModule(module, null));
                        quickLinks.getChildren().add(link);
                    });
        }
        workspace.getChildren().addAll(sectionTitle, sectionDescription, quickLinks);

        VBox statusPanel = new VBox(10);
        statusPanel.getStyleClass().add("empty-dashboard");
        Label statusTitle = new Label(Localization.text("Kết nối MySQL đang hoạt động"));
        statusTitle.getStyleClass().add("section-title");
        Label statusText = new Label(
                Localization.text("Ứng dụng chỉ kết nối tới schema đã cài đặt; không tạo bảng hoặc thêm dữ liệu nghiệp vụ mẫu."));
        statusText.setWrapText(true);
        statusText.getStyleClass().add("page-description");
        statusPanel.getChildren().addAll(statusTitle, statusText);

        VBox recentActivity = new VBox(14);
        recentActivity.getStyleClass().add("dashboard-panel");
        Label recentTitle = new Label(Localization.text("Hóa đơn gần đây"));
        recentTitle.getStyleClass().add("section-title");
        Label recentDescription = new Label(Localization.text("Hóa đơn gần đây được đọc từ MySQL."));
        recentDescription.getStyleClass().add("page-description");
        recentActivity.getChildren().addAll(recentTitle, recentDescription, recentSalesTable());
        page.getChildren().addAll(heading, cards, workspace, recentActivity, statusPanel);
        return page;
    }

    private Node createStaffDashboard() {
        VBox page = new VBox(24);
        page.getStyleClass().add("page");
        page.setPadding(new Insets(30, 36, 36, 36));

        VBox heading = new VBox(8);
        Label title = new Label(Localization.text("Xin chào, ") + username);
        title.getStyleClass().add("page-title");
        Label subtitle = new Label(Localization.text("Không gian làm việc của nhân viên"));
        subtitle.getStyleClass().add("page-description");
        heading.getChildren().addAll(title, subtitle);

        VBox workspace = new VBox(14);
        workspace.getStyleClass().add("dashboard-panel");
        Label sectionTitle = new Label(Localization.text("Chức năng công việc"));
        sectionTitle.getStyleClass().add("section-title");
        Label sectionDescription = new Label(Localization.text(
                "Các chức năng được cấp quyền cho tài khoản nhân viên của bạn."));
        sectionDescription.getStyleClass().add("page-description");

        FlowPane quickLinks = new FlowPane(12, 12);
        for (ModuleDefinition module : ModuleCatalog.MODULES) {
            if (!module.staffAccessible()) {
                continue;
            }
            Button link = new Button(Localization.text(module.title()) + "  →");
            link.getStyleClass().add("button-secondary");
            link.setOnAction(event -> showModule(module, findNavigationButton(module.id())));
            quickLinks.getChildren().add(link);
        }
        workspace.getChildren().addAll(sectionTitle, sectionDescription, quickLinks);

        VBox accountPanel = new VBox(10);
        accountPanel.getStyleClass().add("empty-dashboard");
        Label accountTitle = new Label(Localization.text("Tài khoản nhân viên"));
        accountTitle.getStyleClass().add("section-title");
        Label accountText = new Label(Localization.text(
                "Bạn đang đăng nhập với quyền Nhân viên. Các báo cáo quản trị và quản lý tài khoản không hiển thị trong giao diện này."));
        accountText.setWrapText(true);
        accountText.getStyleClass().add("page-description");
        accountPanel.getChildren().addAll(accountTitle, accountText);

        VBox connectionPanel = new VBox(10);
        connectionPanel.getStyleClass().add("empty-dashboard");
        Label connectionTitle = new Label(Localization.text("Kết nối MySQL đang hoạt động"));
        connectionTitle.getStyleClass().add("section-title");
        Label connectionText = new Label(Localization.text(
                "Dữ liệu được đọc và cập nhật trực tiếp theo quyền của từng chức năng."));
        connectionText.setWrapText(true);
        connectionText.getStyleClass().add("page-description");
        connectionPanel.getChildren().addAll(connectionTitle, connectionText);

        page.getChildren().addAll(heading, workspace, accountPanel, connectionPanel);
        return page;
    }

    private void showAccessDenied() {
        javafx.scene.control.Alert alert = new javafx.scene.control.Alert(
                javafx.scene.control.Alert.AlertType.WARNING);
        alert.setTitle(Localization.text("Không đủ quyền truy cập"));
        alert.setHeaderText(Localization.text("Chức năng này chỉ dành cho quản trị viên."));
        alert.setContentText(Localization.text(
                "Hãy liên hệ quản trị viên nếu bạn cần được cấp thêm quyền."));
        alert.showAndWait();
    }

    private void showPageLoadError(DataAccessException exception) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(Localization.text("Không thể mở trang"));
        alert.setHeaderText(Localization.text("Không thể tải dữ liệu của trang này."));
        Throwable cause = exception.getCause();
        String details = cause == null ? null : cause.getMessage();
        alert.setContentText(details == null || details.isBlank()
                ? exception.getMessage()
                : exception.getMessage() + "\n" + details);
        alert.showAndWait();
    }

    private TableView<java.util.List<String>> recentSalesTable() {
        TableView<java.util.List<String>> table = new TableView<>();
        table.getStyleClass().add("data-table");
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        String[] columnNames = {"Mã hóa đơn", "Thời điểm", "Khách hàng", "Tổng tiền"};
        int[] sourceColumns = {0, 1, 2, 4};
        for (int index = 0; index < columnNames.length; index++) {
            final int sourceIndex = sourceColumns[index];
            TableColumn<java.util.List<String>, String> column =
                    new TableColumn<>(Localization.text(columnNames[index]));
            column.setCellValueFactory(cell -> {
                String value = cell.getValue().get(sourceIndex);
                if (sourceIndex == 4) {
                    value = SalesMoney.capture(exchangeRateService).format(new BigDecimal(value), 2);
                }
                return new javafx.beans.property.ReadOnlyStringWrapper(value);
            });
            table.getColumns().add(column);
        }
        ModuleDefinition sales = moduleById("UC-17");
        List<List<String>> rows = featureServices.forModule(sales)
                .findAll(sales).stream()
                .map(ModuleRow::values)
                .filter(row -> "COMPLETED".equals(row.get(5)) || "Hoàn tất".equals(row.get(5)))
                .limit(3)
                .toList();
        table.setItems(FXCollections.observableArrayList(rows.stream()
                .map(row -> row.stream().map(Localization::text).toList())
                .toList()));
        table.setPrefHeight(170);
        return table;
    }

    private Button findNavigationButton(String moduleId) {
        return navigation.getChildren().stream()
                .filter(Button.class::isInstance)
                .map(Button.class::cast)
                .filter(button -> button.getText().startsWith(moduleId + "  "))
                .findFirst()
                .orElse(null);
    }

    private ModuleDefinition moduleById(String moduleId) {
        return ModuleCatalog.MODULES.stream()
                .filter(module -> module.id().equals(moduleId))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Unknown module id: " + moduleId));
    }

    private void applyLanguage() {
        brandCaptionLabel.setText(Localization.text("QUẢN LÝ NHÀ THUỐC"));
        demoBadgeLabel.setText(Localization.text("MYSQL"));
        logoutButton.setText(Localization.text("Đăng xuất"));
        languageButton.setText(Localization.languageButtonText());
        languageButton.setVisible(Localization.canSwitchLanguage());
        languageButton.setManaged(Localization.canSwitchLanguage());
        roleLabel.setText(role.displayName());
        if (exchangeRateService != null) {
            updateExchangeRateStatus(exchangeRateService.snapshot());
        }
        if (root.getScene() != null && root.getScene().getWindow() instanceof Stage stage) {
            stage.setTitle("Ninh Kieu Pharma | "
                    + Localization.text("Quản lý vận hành nhà thuốc"));
        }
    }

    private void updateExchangeRateStatus(ExchangeRateService.Snapshot snapshot) {
        if (snapshot == null || !snapshot.available()) {
            exchangeRateStatusLabel.setText(Localization.text("Tỷ giá chưa sẵn sàng"));
            exchangeRateStatusLabel.setTooltip(snapshot == null || snapshot.warning().isBlank()
                    ? null : new javafx.scene.control.Tooltip(snapshot.warning()));
            return;
        }
        NumberFormat rateFormat = NumberFormat.getNumberInstance(
                Localization.isEnglish() ? Locale.US : Locale.forLanguageTag("vi-VN"));
        rateFormat.setMaximumFractionDigits(2);
        String prefix = snapshot.warning().isBlank()
                ? "" : Localization.text("(đang dùng dữ liệu lưu gần nhất)") + " ";
        String message = Localization.isEnglish()
                ? "USD/VND: 1 USD = " + rateFormat.format(snapshot.usdToVnd()) + " VND"
                : "Tỷ giá USD/VNĐ: 1 USD = " + rateFormat.format(snapshot.usdToVnd()) + " VNĐ";
        String rateDate = snapshot.rateDate() == null ? "" : " · " + snapshot.rateDate();
        exchangeRateStatusLabel.setText(prefix + message + rateDate);
        if (!snapshot.warning().isBlank()) {
            exchangeRateStatusLabel.setTooltip(new javafx.scene.control.Tooltip(snapshot.warning()));
        } else {
            exchangeRateStatusLabel.setTooltip(null);
        }
    }

    private VBox overviewCard(String name, String range, String description) {
        VBox card = new VBox(12);
        card.getStyleClass().add("overview-card");
        Label category = new Label(name);
        category.getStyleClass().add("overview-label");
        Label number = new Label(range);
        number.getStyleClass().add("overview-value");
        Label detail = new Label(description);
        detail.setWrapText(true);
        detail.getStyleClass().add("overview-detail");
        card.getChildren().addAll(category, number, detail);
        HBox.setHgrow(card, javafx.scene.layout.Priority.ALWAYS);
        return card;
    }

    private int activeEmployeeCount() {
        ModuleDefinition employees = moduleById("UC-01");
        return (int) featureServices.forModule(employees).findAll(employees).stream()
                .filter(row -> row.values().stream()
                        .anyMatch(value -> value.contains("Đang hoạt động")
                                || value.equalsIgnoreCase("Active")
                                || value.equalsIgnoreCase("ACTIVE")))
                .count();
    }

    private long inventoryMovementQuantity() {
        ModuleDefinition movements = moduleById("UC-15");
        return Math.round(featureServices.forModule(movements).findAll(movements).stream()
                .mapToDouble(row -> Double.parseDouble(row.values().get(3).replace(',', '.')))
                .sum());
    }

}

final class SceneFactory {
    private SceneFactory() {
    }

    static void setLoginScene(Stage stage, Parent login) {
        javafx.scene.Scene scene = new javafx.scene.Scene(login, 1280, 800);
        scene.getStylesheets().add(Objects.requireNonNull(
                NinhKieuPharmaApp.class.getResource(
                        "/vn/ninhkieupharma/pharmacy/styles/app.css")).toExternalForm());
        stage.setScene(scene);
    }
}
