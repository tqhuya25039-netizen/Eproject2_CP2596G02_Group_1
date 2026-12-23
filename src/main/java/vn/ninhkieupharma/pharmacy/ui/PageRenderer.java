package vn.ninhkieupharma.pharmacy.ui;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.beans.binding.Bindings;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.event.ActionEvent;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.Point2D;
import javafx.print.PrinterJob;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.chart.AreaChart;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.Chart;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Control;
import javafx.scene.control.DatePicker;
import javafx.scene.control.DateCell;
import javafx.scene.control.Dialog;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.PasswordField;
import javafx.scene.control.RadioButton;
import javafx.scene.control.SelectionMode;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TitledPane;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.scene.control.TextInputControl;
import javafx.scene.control.Toggle;
import javafx.scene.control.ToggleGroup;
import javafx.scene.control.Tooltip;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.RowConstraints;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Popup;
import javafx.stage.FileChooser;
import vn.ninhkieupharma.pharmacy.common.model.ModuleRow;
import vn.ninhkieupharma.pharmacy.common.service.FeatureModuleService;
import vn.ninhkieupharma.pharmacy.common.service.FeatureServices;
import vn.ninhkieupharma.pharmacy.common.service.ExchangeRateService;
import vn.ninhkieupharma.pharmacy.common.model.ModuleDefinition;
import vn.ninhkieupharma.pharmacy.common.service.DemoData;
import vn.ninhkieupharma.pharmacy.common.service.Localization;
import vn.ninhkieupharma.pharmacy.common.service.ModuleCatalog;
import vn.ninhkieupharma.pharmacy.common.time.VietnamDate;
import vn.ninhkieupharma.pharmacy.common.auth.UserRole;
import vn.ninhkieupharma.pharmacy.common.dao.DataAccessException;
import vn.ninhkieupharma.pharmacy.common.dao.FeatureModuleDAO.SupplierCoveragePeriod;
import vn.ninhkieupharma.pharmacy.common.dao.InventoryWorkflowDAO;
import vn.ninhkieupharma.pharmacy.common.dao.RelationalFeatureModuleDAO;
import vn.ninhkieupharma.pharmacy.domain.inventory.InventoryWorkflowService;
import vn.ninhkieupharma.pharmacy.domain.sales.PromotionStatus;
import vn.ninhkieupharma.pharmacy.domain.sales.PromotionsLoyaltyService;
import vn.ninhkieupharma.pharmacy.domain.sales.CustomerBirthDate;
import vn.ninhkieupharma.pharmacy.domain.sales.CustomerLoyaltyService;
import vn.ninhkieupharma.pharmacy.domain.sales.SaleAgeWarning;
import vn.ninhkieupharma.pharmacy.domain.sales.SaleAllergyWarning;
import vn.ninhkieupharma.pharmacy.domain.sales.SaleLineKind;
import vn.ninhkieupharma.pharmacy.domain.sales.SaleLineRequest;
import vn.ninhkieupharma.pharmacy.domain.sales.SaleOrderRequest;
import vn.ninhkieupharma.pharmacy.domain.sales.SalePendingOrder;
import vn.ninhkieupharma.pharmacy.domain.sales.SaleQuote;
import vn.ninhkieupharma.pharmacy.domain.sales.SaleProduct;
import vn.ninhkieupharma.pharmacy.domain.sales.SaleReceipt;
import vn.ninhkieupharma.pharmacy.domain.sales.SaleStockPreview;
import vn.ninhkieupharma.pharmacy.domain.sales.SalesReport;
import vn.ninhkieupharma.pharmacy.domain.sales.SalesService;
import vn.ninhkieupharma.pharmacy.domain.catalog.ProductCategoriesService;
import vn.ninhkieupharma.pharmacy.domain.catalog.SuppliersService;
import vn.ninhkieupharma.pharmacy.domain.hr.AttendanceService;
import vn.ninhkieupharma.pharmacy.domain.hr.AvailabilityService;
import vn.ninhkieupharma.pharmacy.domain.hr.AvailabilitySlot;
import vn.ninhkieupharma.pharmacy.domain.hr.StoreScheduleService;
import vn.ninhkieupharma.pharmacy.domain.hr.StoreShift;

import java.awt.Desktop;
import java.io.BufferedWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.Normalizer;
import java.text.NumberFormat;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.YearMonth;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.time.format.DateTimeParseException;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.TreeMap;
import java.util.UUID;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.IntStream;
import javafx.util.StringConverter;

public class PageRenderer {
    private static final DateTimeFormatter VIETNAMESE_DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter VIETNAMESE_DATE_TIME_FORMAT =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final DateTimeFormatter ATTENDANCE_INPUT_DATE_TIME_FORMAT =
            DateTimeFormatter.ofPattern("HH:mm dd/MM/yyyy");
    private static final DateTimeFormatter TIME_INPUT_FORMAT =
            DateTimeFormatter.ofPattern("H:mm");
    private static final DateTimeFormatter ISO_DATE_TIME_WITH_SPACE =
            new DateTimeFormatterBuilder()
                    .appendPattern("yyyy-MM-dd HH:mm")
                    .optionalStart()
                    .appendPattern(":ss")
                    .optionalEnd()
                    .toFormatter();
    private static final Pattern CATEGORY_TREND_COUNTS =
            Pattern.compile("(\\d+) SP \\((\\d+) dạng / (\\d+) NCC\\)");
    private static final Pattern INVOICE_ACCENTS = Pattern.compile("\\p{M}+");
    private static final Pattern USD_AMOUNT_INPUT = Pattern.compile("(?:\\d{1,10}(?:\\.\\d{0,2})?)?");
    private static final List<String> DOSAGE_FORM_OPTIONS = List.of(
            "Viên nén", "Viên nang", "Viên nang mềm", "Viên sủi", "Viên nhai", "Viên ngậm",
            "Bột uống", "Siro", "Dung dịch", "Hỗn dịch", "Thuốc nhỏ mắt", "Thuốc nhỏ tai",
            "Thuốc xịt", "Kem", "Gel", "Thuốc mỡ", "Dung dịch tiêm", "Miếng dán");
    private static final List<String> PRODUCT_UNIT_OPTIONS = List.of(
            "Viên", "Vỉ", "Hộp", "Chai", "Gói", "Tuýp", "Lọ", "Ống", "Miếng", "Cái");

    private enum InvoicePeriod {
        ALL("Tất cả", null), CUSTOM("Khoảng ngày", null),
        WEEK("Tuần", SalesReport.Period.WEEK), MONTH("Tháng", SalesReport.Period.MONTH),
        QUARTER("Quý", SalesReport.Period.QUARTER);

        private final String label;
        private final SalesReport.Period period;

        InvoicePeriod(String label, SalesReport.Period period) {
            this.label = label;
            this.period = period;
        }
    }

    private enum ReportRange {
        CUSTOM("Khoảng ngày", null),
        WEEK("Tuần", SalesReport.Period.WEEK),
        MONTH("Tháng", SalesReport.Period.MONTH),
        QUARTER("Quý", SalesReport.Period.QUARTER),
        YEAR("Năm", SalesReport.Period.YEAR);

        private final String label;
        private final SalesReport.Period period;

        ReportRange(String label, SalesReport.Period period) {
            this.label = label;
            this.period = period;
        }
    }

    private enum ReportView {
        TIMELINE("Theo thời gian"), EMPLOYEES("Nhân viên"),
        CUSTOMERS("Khách hàng"), PRODUCTS("Thuốc / Sản phẩm"), CATEGORIES("Danh mục");

        private final String label;

        ReportView(String label) {
            this.label = label;
        }

        List<SalesReport.Breakdown> breakdown(SalesReport report) {
            return switch (this) {
                case EMPLOYEES -> report.employees();
                case CUSTOMERS -> report.customers();
                case PRODUCTS -> report.products();
                case CATEGORIES -> report.categories();
                case TIMELINE -> List.of();
            };
        }
    }

    private record ReportDates(LocalDate from, LocalDate to) {
    }

    private record InvoiceFilter(ReportDates dates, String employee, String customer,
            BigDecimal minimum, BigDecimal maximum) {
        private InvoiceFilter {
            if (dates.from() != null && dates.to() != null && dates.from().isAfter(dates.to())) {
                throw new IllegalArgumentException("Ngày kết thúc phải từ ngày bắt đầu trở đi.");
            }
            if (minimum != null && maximum != null && minimum.compareTo(maximum) > 0) {
                throw new IllegalArgumentException("Khoảng tổng tiền không hợp lệ.");
            }
        }

        private boolean matches(ModuleRow row, String query) {
            List<String> values = row.values();
            String customerName = values.get(2);
            String customerSearch = invoiceSearchText("Walk-in".equalsIgnoreCase(customerName)
                    ? customerName + " Khách lẻ" : customerName);
            String employeeSearch = invoiceSearchText(values.get(3));
            if (!employeeSearch.contains(employee) || !customerSearch.contains(customer)) {
                return false;
            }
            if (!query.isEmpty() && !invoiceSearchText(String.join(" ", values) + " "
                    + customerSearch + " " + Localization.saleStatusText(values.get(5))).contains(query)) {
                return false;
            }
            if (dates.from() != null || dates.to() != null) {
                LocalDate soldOn = parseDatePrefix(values.get(1));
                if (soldOn == null || (dates.from() != null && soldOn.isBefore(dates.from()))
                        || (dates.to() != null && soldOn.isAfter(dates.to()))) {
                    return false;
                }
            }
            if (minimum != null || maximum != null) {
                BigDecimal total = new BigDecimal(values.get(4));
                return (minimum == null || total.compareTo(minimum) >= 0)
                        && (maximum == null || total.compareTo(maximum) <= 0);
            }
            return true;
        }
    }

    private record RenderedTable(
            TableView<ModuleRow> table,
            ObservableList<ModuleRow> source,
            FilteredList<ModuleRow> filteredRows) {
    }

    private static final List<StoreShift> AVAILABILITY_SHIFTS = StoreShift.standardShifts();

    private record ProductCard(DemoData.Product product, Node node, Button addButton) {
    }

    private record SalesCustomerEntry(Node node, Runnable loadSelectedPending, Runnable refreshMoney) {
    }

    private record CheckoutLineControls(
            SaleProduct product,
            TextField quantity,
            CheckoutLineInstructions instructions,
            TextField treatmentDays,
            Label unitPrice,
            Label lineTotal,
            Label allergyWarning,
            Node row) {
    }

    private record CheckoutSummary(
            VBox section,
            TextField requestedPoints,
            Label pointsBalance,
            Label pointsError,
            TextArea note,
            Label subtotal,
            Label status,
            Label orderError,
            Label stockStatus,
            Button checkStockButton,
            Button savePendingButton,
            Button completeButton,
            Button cancelPendingButton,
            Button newOrderButton) {
    }

    private record PromotionFilters(
            VBox container,
            TextField code,
            TextField name,
            ComboBox<String> status,
            DatePicker accrualStartFrom,
            DatePicker redemptionEndTo,
            Button applyButton) {
    }

    private record CustomerFilters(VBox container, ComboBox<String> status, Button applyButton) {
    }

    private record SupplierCoverageFilters(
            VBox container,
            ComboBox<SupplierCoveragePeriod> period,
            DatePicker from,
            DatePicker to,
            Button applyButton) {
    }

    record TrendChartData(
            List<String> periods,
            Map<String, List<Number>> series,
            List<String> dimensions,
            List<Number> latestPeriodTotals) {
    }

    private record ProductFilters(
            GridPane container,
            List<Integer> columnIndexes,
            List<Node> fields,
            Map<Integer, SearchableChoiceField> selectors,
            TextField minimumPrice,
            TextField maximumPrice) {
    }

    static final class ProductRadioFilter extends VBox {
        private final ToggleGroup options = new ToggleGroup();

        ProductRadioFilter(String label, List<String> values) {
            Label heading = new Label(Localization.text(label));
            HBox choices = new HBox(8);
            choices.setAlignment(Pos.CENTER_LEFT);
            for (String value : values) {
                RadioButton option = new RadioButton(productFilterOptionText(value));
                option.setToggleGroup(options);
                option.setUserData(value);
                option.addEventFilter(MouseEvent.MOUSE_PRESSED, event -> {
                    if (option.isSelected()) {
                        options.selectToggle(null);
                        event.consume();
                    }
                });
                option.addEventFilter(KeyEvent.KEY_PRESSED, event -> {
                    if (event.getCode() == KeyCode.SPACE && option.isSelected()) {
                        options.selectToggle(null);
                        event.consume();
                    }
                });
                choices.getChildren().add(option);
            }
            getChildren().addAll(heading, choices);
        }

        String value() {
            Toggle selected = options.getSelectedToggle();
            return selected == null ? "" : selected.getUserData().toString();
        }

        private void setOnChange(Runnable action) {
            options.selectedToggleProperty().addListener(
                    (observable, oldValue, newValue) -> action.run());
        }
    }

    private static String productFilterOptionText(String value) {
        if (Localization.isEnglish()) {
            return Localization.productText(value);
        }
        return switch (value) {
            case "Yes" -> "Có";
            case "No" -> "Không";
            case "ACTIVE" -> Localization.text("Đang hoạt động");
            case "INACTIVE" -> Localization.text("Ngừng hoạt động");
            default -> Localization.productText(value);
        };
    }

    private record InventoryFilters(
            VBox container,
            DatePicker movementFrom,
            DatePicker movementTo,
            ComboBox<String> movementType,
            ComboBox<String> expiryStatus,
            ComboBox<String> location,
            Button applyButton) {
    }

    private record ReceiptLineInput(
            ComboBox<InventoryWorkflowDAO.ProductOption> product,
            TextField batchCode,
            DatePicker expiryDate,
            ComboBox<InventoryWorkflowDAO.LocationOption> location,
            TextField quantity,
            TextField unitCost,
            Node row) {
    }

    private record InventoryLossInput(
            long batchId, InventoryWorkflowDAO.LossType lossType, BigDecimal quantity, String note) {
    }

    private final FeatureServices featureServices;
    private final ExchangeRateService exchangeRateService;
    private final long authenticatedUserId;
    private final UserRole userRole;
    private Runnable refreshMoney = () -> {};

    public PageRenderer(FeatureServices featureServices, ExchangeRateService exchangeRateService) {
        this(featureServices, exchangeRateService, -1, UserRole.STAFF);
    }

    public PageRenderer(
            FeatureServices featureServices, ExchangeRateService exchangeRateService, long authenticatedUserId) {
        this(featureServices, exchangeRateService, authenticatedUserId, UserRole.STAFF);
    }

    public PageRenderer(
            FeatureServices featureServices, ExchangeRateService exchangeRateService,
            long authenticatedUserId, UserRole userRole) {
        this.featureServices = Objects.requireNonNull(featureServices);
        this.exchangeRateService = Objects.requireNonNull(exchangeRateService);
        this.authenticatedUserId = authenticatedUserId;
        this.userRole = Objects.requireNonNull(userRole);
    }

    void refreshCurrency() {
        refreshMoney.run();
    }

    public Node render(ModuleDefinition module) {
        VBox page = new VBox(22);
        page.getStyleClass().add("page");
        page.setPadding(new Insets(28, 36, 36, 36));

        Label title = new Label(module.title());
        title.getStyleClass().add("page-title");
        Label description = new Label(module.description());
        description.getStyleClass().add("page-description");
        description.setWrapText(true);

        if (userRole != UserRole.ADMIN && !module.staffAccessible()) {
            page.getChildren().addAll(title, description, new Label(
                    Localization.text("Chức năng này chỉ dành cho quản trị viên.")));
            return page;
        }
        if ("UC-19".equals(module.id())) {
            page.getChildren().addAll(title, description);
            configureSalesReport(page, module);
            return page;
        }
        if ("UC-10".equals(module.id())) {
            return renderCombinedSupplierReport(module, title, description);
        }

        FeatureModuleService featureService = featureServices.forModule(module);
        TextField search = new TextField();
        search.setPromptText(Localization.text("Tìm theo mã, tên hoặc nội dung..."));
        search.getStyleClass().add("search-input");
        HBox.setHgrow(search, Priority.ALWAYS);

        RenderedTable renderedTable = createTable(module, featureService, featureService.findAll(module));
        FlowPane supplierCoverageCharts = "UC-11".equals(module.id()) ? new FlowPane() : null;
        if (supplierCoverageCharts != null) {
            supplierCoverageCharts.getStyleClass().add("report-chart-row");
        }
        boolean adminInvoiceView = "UC-17".equals(module.id()) && userRole == UserRole.ADMIN;
        SalesCustomerEntry salesCustomerEntry = "UC-17".equals(module.id())
                && userRole == UserRole.STAFF
                ? createSalesCustomerEntry(module, featureService, renderedTable)
                : null;
        if (List.of("UC-16", "UC-17", "UC-18").contains(module.id())) {
            refreshMoney = () -> {
                renderedTable.table().refresh();
                if (salesCustomerEntry != null) {
                    salesCustomerEntry.refreshMoney().run();
                }
            };
        }
        List<Node> filterInputs = new ArrayList<>();
        PromotionFilters promotionFilters = null;
        CustomerFilters customerFilters = null;
        InventoryFilters inventoryFilters = null;
        SupplierCoverageFilters supplierCoverageFilters = null;
        ProductFilters productFilters = null;
        ComboBox<String> workflowStatusFilter = null;
        if ("UC-12".equals(module.id()) || "UC-14".equals(module.id())) {
            workflowStatusFilter = new ComboBox<>(FXCollections.observableArrayList(
                    Localization.text("Tất cả trạng thái"),
                    Localization.text("Chưa xác nhận"),
                    Localization.text("Đã xác nhận")));
            workflowStatusFilter.getSelectionModel().selectFirst();
        }
        Node filters = null;
        if (adminInvoiceView) {
            filters = createInvoiceFilters(renderedTable.filteredRows(), search);
        } else if (module.report()) {
            if ("UC-15".equals(module.id())) {
                inventoryFilters = createInventoryFilters();
                filters = inventoryFilters.container();
                InventoryFilters capturedFilters = inventoryFilters;
                capturedFilters.applyButton().setOnAction(event -> applyInventoryFilters(
                        renderedTable.filteredRows(), search, capturedFilters));
            } else if ("UC-11".equals(module.id())) {
                supplierCoverageFilters = createSupplierCoverageFilters();
                filters = supplierCoverageFilters.container();
                SupplierCoverageFilters capturedFilters = supplierCoverageFilters;
                capturedFilters.applyButton().setOnAction(event -> applySupplierCoverageFilters(
                        module, (SuppliersService) featureService, renderedTable, search,
                        capturedFilters, supplierCoverageCharts));
                supplierCoverageCharts.getChildren().setAll(
                        createReportCharts(module, featureService, renderedTable.source()).getChildren());
            } else {
                filters = createFilters(module, filterInputs, renderedTable.filteredRows(), search);
            }
        } else if ("UC-18".equals(module.id())) {
            promotionFilters = createPromotionFilters();
            filters = promotionFilters.container();
            PromotionFilters capturedFilters = promotionFilters;
            capturedFilters.applyButton().setOnAction(event -> applyPromotionFilters(
                            renderedTable.filteredRows(), search, capturedFilters));
        } else if ("UC-16".equals(module.id())) {
            customerFilters = createCustomerFilters();
            filters = customerFilters.container();
            CustomerFilters capturedFilters = customerFilters;
            capturedFilters.applyButton().setOnAction(event -> applyCustomerFilters(
                    renderedTable.filteredRows(), search, capturedFilters));
        } else if ("UC-08".equals(module.id())) {
            productFilters = createProductFilters(module, renderedTable.source());
            filters = productFilters.container();
            ProductFilters capturedFilters = productFilters;
            capturedFilters.fields().forEach(field -> {
                if (field instanceof TextInputControl textInput) {
                    textInput.textProperty().addListener(
                            (observable, oldValue, newValue) -> applyProductFilters(
                                    renderedTable.filteredRows(), search, capturedFilters));
                } else if (field instanceof ComboBox<?> comboBox) {
                    comboBox.valueProperty().addListener(
                            (observable, oldValue, newValue) -> applyProductFilters(
                                    renderedTable.filteredRows(), search, capturedFilters));
                } else if (field instanceof SearchableChoiceField choiceField) {
                    choiceField.textProperty().addListener(
                            (observable, oldValue, newValue) -> applyProductFilters(
                                    renderedTable.filteredRows(), search, capturedFilters));
                } else if (field instanceof ProductRadioFilter radioFilter) {
                    radioFilter.setOnChange(() -> applyProductFilters(
                            renderedTable.filteredRows(), search, capturedFilters));
                }
            });
            capturedFilters.minimumPrice().textProperty().addListener(
                    (observable, oldValue, newValue) -> applyProductFilters(
                            renderedTable.filteredRows(), search, capturedFilters));
            capturedFilters.maximumPrice().textProperty().addListener(
                    (observable, oldValue, newValue) -> applyProductFilters(
                            renderedTable.filteredRows(), search, capturedFilters));
            renderedTable.source().addListener((ListChangeListener<ModuleRow>) change ->
                    refreshProductFilterOptions(capturedFilters, renderedTable.source()));
        }
        if (renderedTable != null && !adminInvoiceView) {
            PromotionFilters capturedFilters = promotionFilters;
            CustomerFilters capturedCustomerFilters = customerFilters;
            InventoryFilters capturedInventoryFilters = inventoryFilters;
            SupplierCoverageFilters capturedSupplierCoverageFilters = supplierCoverageFilters;
            ProductFilters capturedProductFilters = productFilters;
            ComboBox<String> capturedWorkflowStatusFilter = workflowStatusFilter;
            search.textProperty().addListener((observable, oldValue, newValue) -> {
                if (capturedWorkflowStatusFilter != null) {
                    applyStatusFilters(
                            renderedTable.filteredRows(), search, capturedWorkflowStatusFilter);
                } else if (capturedInventoryFilters != null) {
                    applyInventoryFilters(
                            renderedTable.filteredRows(), search, capturedInventoryFilters);
                } else if (capturedSupplierCoverageFilters != null) {
                    applySupplierCoverageSearch(renderedTable.filteredRows(), search);
                } else if (capturedProductFilters != null) {
                    applyProductFilters(
                            renderedTable.filteredRows(), search, capturedProductFilters);
                } else if (capturedFilters == null) {
                    if (capturedCustomerFilters == null) {
                        applyFilters(renderedTable.filteredRows(), search, filterInputs);
                    } else {
                        applyCustomerFilters(
                                renderedTable.filteredRows(), search, capturedCustomerFilters);
                    }
                } else {
                    applyPromotionFilters(renderedTable.filteredRows(), search, capturedFilters);
                }
            });
            if (capturedWorkflowStatusFilter != null) {
                capturedWorkflowStatusFilter.valueProperty().addListener(
                        (observable, oldValue, newValue) -> applyStatusFilters(
                                renderedTable.filteredRows(), search, capturedWorkflowStatusFilter));
            }
        }

        FlowPane actions = new FlowPane(12, 8);
        actions.setAlignment(Pos.CENTER_LEFT);
        actions.setMaxWidth(Double.MAX_VALUE);
        actions.getStyleClass().add("action-bar");
        Node promotionActions = actions;
        search.setMinWidth(260);
        search.setPrefWidth(420);
        search.setMaxWidth(Double.MAX_VALUE);
        actions.getChildren().add(search);
        Button supplierProductsButton = null;
        if ("UC-09".equals(module.id())) {
            supplierProductsButton = new Button(Localization.text("Xem sản phẩm đang cung cấp"));
            supplierProductsButton.getStyleClass().add("button-secondary");
            supplierProductsButton.disableProperty().bind(
                    renderedTable.table().getSelectionModel().selectedItemProperty().isNull());
            supplierProductsButton.setOnAction(event -> {
                ModuleRow selected = renderedTable.table().getSelectionModel().getSelectedItem();
                if (selected != null) {
                    showSupplierProducts(selected);
                }
            });
        }
        if (workflowStatusFilter != null) {
            actions.getChildren().add(workflowStatusFilter);
        }
        if (module.report()) {
            Button exportButton = new Button(Localization.text("Xuất báo cáo"));
            exportButton.getStyleClass().add("button-secondary");
            exportButton.setOnAction(event -> exportReport(
                    module, renderedTable.filteredRows(), renderedTable.table().getScene().getWindow()));
            actions.getChildren().add(exportButton);
            Button refreshButton = new Button(Localization.text("Làm mới"));
            refreshButton.getStyleClass().add("button-secondary");
            InventoryFilters capturedInventoryFilters = inventoryFilters;
            SupplierCoverageFilters capturedCoverageFilters = supplierCoverageFilters;
            ComboBox<String> capturedRefreshStatusFilter = workflowStatusFilter;
            refreshButton.setOnAction(event -> {
                if (capturedCoverageFilters != null) {
                    applySupplierCoverageFilters(
                            module, (SuppliersService) featureService, renderedTable, search,
                            capturedCoverageFilters, supplierCoverageCharts);
                    return;
                }
                refreshRows(renderedTable, featureService, module);
                if (capturedInventoryFilters != null) {
                    applyInventoryFilters(renderedTable.filteredRows(), search, capturedInventoryFilters);
                } else if (capturedRefreshStatusFilter != null) {
                    applyStatusFilters(
                            renderedTable.filteredRows(), search, capturedRefreshStatusFilter);
                } else {
                    applyFilters(renderedTable.filteredRows(), search, filterInputs);
                }
            });
            actions.getChildren().add(refreshButton);
            if ("UC-15".equals(module.id())) {
                Button lossButton = new Button(Localization.text("Ghi nhận hư hỏng / hết hạn"));
                lossButton.getStyleClass().add("button-primary");
                lossButton.setOnAction(event -> createInventoryLossDialog()
                        .ifPresent(input -> runMutation(
                                () -> featureServices.inventoryWorkflowService().recordInventoryLoss(
                                        authenticatedUserId, input.batchId(), input.lossType(),
                                        input.quantity(), input.note()),
                                () -> refreshRows(renderedTable, featureService, module))));
                actions.getChildren().add(lossButton);
            }
        } else if ("UC-17".equals(module.id())) {
            Button refreshSales = new Button(Localization.text("Làm mới"));
            refreshSales.getStyleClass().add("button-secondary");
            refreshSales.setOnAction(event -> refreshSalesRows(renderedTable, featureService, module));
            Button detailsButton = new Button(Localization.text("Xem chi tiết"));
            detailsButton.getStyleClass().add("button-secondary");
            detailsButton.disableProperty().bind(
                    renderedTable.table().getSelectionModel().selectedItemProperty().isNull());
            detailsButton.setOnAction(event -> {
                ModuleRow selected = renderedTable.table().getSelectionModel().getSelectedItem();
                if (selected != null) {
                    showSaleDetails(featureServices.salesService(), selected);
                }
            });
            actions.getChildren().addAll(refreshSales, detailsButton);
            if (salesCustomerEntry != null) {
                Button loadPending = new Button(Localization.text("Tải đơn chờ đã chọn"));
                loadPending.getStyleClass().add("button-secondary");
                loadPending.disableProperty().bind(
                        renderedTable.table().getSelectionModel().selectedItemProperty().isNull());
                loadPending.setOnAction(event -> salesCustomerEntry.loadSelectedPending().run());
                actions.getChildren().add(loadPending);
            }
        } else if ("UC-12".equals(module.id())) {
            Button receiveButton = new Button(module.actionLabel());
            receiveButton.getStyleClass().add("button-primary");
            receiveButton.setOnAction(event -> createGoodsReceiptDialog()
                    .ifPresent(request -> runMutation(
                            () -> featureServices.inventoryWorkflowService()
                                    .createGoodsReceiptDraft(authenticatedUserId, request),
                            () -> refreshRows(renderedTable, featureService, module))));
            Button confirmButton = new Button(Localization.text("Xác nhận phiếu"));
            confirmButton.getStyleClass().add("button-primary");
            confirmButton.setVisible(canConfirmInventoryWorkflow(module.id(), userRole));
            confirmButton.setManaged(canConfirmInventoryWorkflow(module.id(), userRole));
            Button editButton = new Button(Localization.text("Sửa phiếu"));
            editButton.getStyleClass().add("button-secondary");
            Button cancelReceiptButton = new Button(Localization.text("Hủy phiếu"));
            cancelReceiptButton.getStyleClass().add("button-secondary");
            javafx.beans.value.ObservableValue<ModuleRow> selectedReceipt =
                    renderedTable.table().getSelectionModel().selectedItemProperty();
            Runnable updateReceiptActions = () -> {
                ModuleRow selected = renderedTable.table().getSelectionModel().getSelectedItem();
                boolean draft = isUnconfirmedReceipt(selected);
                confirmButton.setDisable(!draft || !canConfirmInventoryWorkflow(module.id(), userRole));
                editButton.setDisable(!draft);
                cancelReceiptButton.setDisable(!draft);
            };
            selectedReceipt.addListener((observable, oldValue, newValue) -> updateReceiptActions.run());
            updateReceiptActions.run();
            confirmButton.setOnAction(event -> {
                ModuleRow selected = renderedTable.table().getSelectionModel().getSelectedItem();
                if (canConfirmInventoryWorkflow(module.id(), userRole)
                        && isUnconfirmedReceipt(selected) && confirmGoodsReceipt(selected)) {
                    runMutation(
                            () -> featureServices.inventoryWorkflowService()
                                    .confirmReceipt(authenticatedUserId, selected.id()),
                            () -> refreshRows(renderedTable, featureService, module));
                }
            });
            editButton.setOnAction(event -> {
                ModuleRow selected = renderedTable.table().getSelectionModel().getSelectedItem();
                if (!isUnconfirmedReceipt(selected)) {
                    return;
                }
                try {
                    InventoryWorkflowDAO.ReceiptDraft draft =
                            featureServices.inventoryWorkflowService().findReceiptDraft(selected.id());
                    createGoodsReceiptDialog(draft).ifPresent(request -> runMutation(
                            () -> featureServices.inventoryWorkflowService().updateReceiptDraft(
                                    authenticatedUserId, selected.id(), request),
                            () -> refreshRows(renderedTable, featureService, module)));
                } catch (IllegalArgumentException | IllegalStateException
                         | vn.ninhkieupharma.pharmacy.common.dao.DataAccessException exception) {
                    showInformation(Localization.text("Không thể sửa phiếu nhập"),
                            Localization.text(exception.getMessage()));
                }
            });
            cancelReceiptButton.setOnAction(event -> {
                ModuleRow selected = renderedTable.table().getSelectionModel().getSelectedItem();
                if (isUnconfirmedReceipt(selected) && confirmCancelReceiptDraft(selected)) {
                    runMutation(
                            () -> featureServices.inventoryWorkflowService()
                                    .cancelReceiptDraft(authenticatedUserId, selected.id()),
                            () -> refreshRows(renderedTable, featureService, module));
                }
            });
            Button detailButton = new Button(Localization.text("Xem lô hàng"));
            detailButton.getStyleClass().add("button-secondary");
            detailButton.disableProperty().bind(
                    renderedTable.table().getSelectionModel().selectedItemProperty().isNull());
            detailButton.setOnAction(event -> {
                ModuleRow selected = renderedTable.table().getSelectionModel().getSelectedItem();
                if (selected != null) {
                    showGoodsReceiptDetails(selected);
                }
            });
            actions.getChildren().addAll(
                    receiveButton, confirmButton, editButton, cancelReceiptButton, detailButton);
        } else if ("UC-14".equals(module.id())) {
            Button stocktakeButton = new Button(module.actionLabel());
            stocktakeButton.getStyleClass().add("button-primary");
            stocktakeButton.setOnAction(event -> createStocktakeDialog()
                    .ifPresent(request -> runMutation(
                            () -> featureServices.inventoryWorkflowService()
                                    .createStocktakeDraft(authenticatedUserId, request),
                            () -> refreshRows(renderedTable, featureService, module))));
            Button confirmButton = new Button(Localization.text("Xác nhận phiên"));
            confirmButton.getStyleClass().add("button-primary");
            confirmButton.setVisible(canConfirmInventoryWorkflow(module.id(), userRole));
            confirmButton.setManaged(canConfirmInventoryWorkflow(module.id(), userRole));
            Button editButton = new Button(Localization.text("Sửa phiên"));
            editButton.getStyleClass().add("button-secondary");
            Button cancelStocktakeButton = new Button(Localization.text("Hủy phiên"));
            cancelStocktakeButton.getStyleClass().add("button-secondary");
            Button detailsButton = new Button(Localization.text("Xem chi tiết"));
            detailsButton.getStyleClass().add("button-secondary");
            javafx.beans.value.ObservableValue<ModuleRow> selectedStocktake =
                    renderedTable.table().getSelectionModel().selectedItemProperty();
            Runnable updateStocktakeActions = () -> {
                ModuleRow selected = renderedTable.table().getSelectionModel().getSelectedItem();
                boolean draft = isUnconfirmedStocktake(selected);
                confirmButton.setDisable(!draft || !canConfirmInventoryWorkflow(module.id(), userRole));
                editButton.setDisable(!draft);
                cancelStocktakeButton.setDisable(!draft);
                detailsButton.setDisable(selected == null);
            };
            selectedStocktake.addListener((observable, oldValue, newValue) -> updateStocktakeActions.run());
            updateStocktakeActions.run();
            confirmButton.setOnAction(event -> {
                ModuleRow selected = renderedTable.table().getSelectionModel().getSelectedItem();
                if (canConfirmInventoryWorkflow(module.id(), userRole)
                        && isUnconfirmedStocktake(selected) && confirmStocktake(selected)) {
                    runMutation(
                            () -> featureServices.inventoryWorkflowService()
                                    .confirmStocktake(authenticatedUserId, selected.id()),
                            () -> refreshRows(renderedTable, featureService, module));
                }
            });
            editButton.setOnAction(event -> {
                ModuleRow selected = renderedTable.table().getSelectionModel().getSelectedItem();
                if (!isUnconfirmedStocktake(selected)) {
                    return;
                }
                try {
                    InventoryWorkflowDAO.StocktakeDraft draft =
                            featureServices.inventoryWorkflowService().findStocktakeDraft(selected.id());
                    createStocktakeDialog(draft).ifPresent(request -> runMutation(
                            () -> featureServices.inventoryWorkflowService().updateStocktakeDraft(
                                    authenticatedUserId, selected.id(), request),
                            () -> refreshRows(renderedTable, featureService, module)));
                } catch (IllegalArgumentException | IllegalStateException
                         | vn.ninhkieupharma.pharmacy.common.dao.DataAccessException exception) {
                    showInformation(Localization.text("Không thể sửa phiên kiểm kê"),
                            Localization.text(exception.getMessage()));
                }
            });
            cancelStocktakeButton.setOnAction(event -> {
                ModuleRow selected = renderedTable.table().getSelectionModel().getSelectedItem();
                if (isUnconfirmedStocktake(selected) && confirmCancelStocktake(selected)) {
                    runMutation(
                            () -> featureServices.inventoryWorkflowService()
                                    .cancelStocktakeDraft(authenticatedUserId, selected.id()),
                            () -> refreshRows(renderedTable, featureService, module));
                }
            });
            detailsButton.setOnAction(event -> {
                ModuleRow selected = renderedTable.table().getSelectionModel().getSelectedItem();
                if (selected != null) {
                    showStocktakeDetails(selected);
                }
            });
            actions.getChildren().addAll(
                    stocktakeButton, confirmButton, editButton, cancelStocktakeButton, detailsButton);
        } else if ("UC-02".equals(module.id()) && userRole == UserRole.STAFF) {
            AvailabilityService availabilityService = (AvailabilityService) featureService;
            Button registerButton = new Button(Localization.text("Đăng ký lịch tuần"));
            registerButton.getStyleClass().add("button-primary");
            registerButton.setOnAction(event -> createWeeklyAvailabilityDialog(
                    module, availabilityService, featureService, renderedTable));

            Button editButton = new Button(Localization.text("Chỉnh sửa tuần"));
            editButton.getStyleClass().add("button-secondary");
            Button deleteButton = new Button(Localization.text("Xóa tuần"));
            deleteButton.getStyleClass().add("button-secondary");
            Runnable updateAvailabilityActions = () -> {
                ModuleRow selected = renderedTable.table().getSelectionModel().getSelectedItem();
                if (selected == null) {
                    editButton.setDisable(true);
                    deleteButton.setDisable(true);
                    return;
                }
                LocalDate weekStart = selectedAvailabilityWeekStart(selected);
                boolean weekEnded = weekStart.plusDays(6).isBefore(VietnamDate.today());
                editButton.setDisable(weekEnded);
                deleteButton.setDisable(weekEnded);
            };
            renderedTable.table().getSelectionModel().selectedItemProperty()
                    .addListener((observable, oldValue, newValue) -> updateAvailabilityActions.run());
            updateAvailabilityActions.run();

            editButton.setOnAction(event -> {
                ModuleRow selected = renderedTable.table().getSelectionModel().getSelectedItem();
                if (selected != null) {
                    createWeeklyAvailabilityDialog(
                            module, availabilityService, featureService, renderedTable, selected);
                }
            });
            deleteButton.setOnAction(event -> {
                ModuleRow selected = renderedTable.table().getSelectionModel().getSelectedItem();
                if (selected != null) {
                    LocalDate weekDate = LocalDate.parse(selected.values().get(1));
                    if (confirmDeleteAvailabilityWeek(selectedAvailabilityWeekStart(selected))) {
                        runMutation(
                                () -> availabilityService.deleteWeeklyAvailability(weekDate),
                                () -> refreshRows(renderedTable, featureService, module));
                    }
                }
            });
            actions.getChildren().addAll(registerButton, editButton, deleteButton);
        } else if ("UC-03".equals(module.id())) {
            if (userRole == UserRole.ADMIN) {
                Button addButton = new Button(Localization.text("Tạo lịch tuần"));
                addButton.getStyleClass().add("button-primary");
                addButton.setOnAction(event -> createWeeklyStoreScheduleDialog(
                        module, (StoreScheduleService) featureService, featureService, renderedTable));
                Button confirmButton = new Button(Localization.text("Xác nhận lịch"));
                confirmButton.getStyleClass().add("button-primary");
                Button editButton = new Button(Localization.text("Chỉnh sửa"));
                editButton.getStyleClass().add("button-secondary");
                Button deleteButton = new Button(Localization.text("Xóa"));
                deleteButton.getStyleClass().add("button-secondary");
                javafx.beans.value.ObservableValue<ModuleRow> selectedSchedule =
                        renderedTable.table().getSelectionModel().selectedItemProperty();
                Runnable updateScheduleActions = () -> {
                    ModuleRow selected = renderedTable.table().getSelectionModel().getSelectedItem();
                    boolean waiting = selected != null
                            && isWaitingStoreSchedule(selected);
                    boolean canConfirm = false;
                    if (waiting) {
                        try {
                            canConfirm = ((StoreScheduleService) featureService)
                                    .canAdminConfirmScheduleWeek(selected.id());
                        } catch (IllegalArgumentException | SecurityException | DataAccessException exception) {
                            showInformation(Localization.text("Không thể kiểm tra lịch"),
                                    Localization.text(exception.getMessage()));
                        }
                    }
                    confirmButton.setDisable(!canConfirm);
                    editButton.setDisable(!waiting);
                    deleteButton.setDisable(!waiting);
                };
                selectedSchedule.addListener((observable, oldValue, newValue) -> updateScheduleActions.run());
                updateScheduleActions.run();
                confirmButton.setOnAction(event -> {
                    ModuleRow selected = renderedTable.table().getSelectionModel().getSelectedItem();
                    if (selected != null) {
                        runMutation(
                                () -> ((StoreScheduleService) featureService)
                                        .confirmScheduleWeek(selected.id()),
                                () -> refreshRows(renderedTable, featureService, module));
                    }
                });
                editButton.setOnAction(event -> {
                    ModuleRow selected = renderedTable.table().getSelectionModel().getSelectedItem();
                    if (selected != null) {
                        editRow(module, featureService, selected)
                                .ifPresent(values -> runMutation(
                                        () -> featureService.update(module, selected.id(), values),
                                        () -> refreshRows(renderedTable, featureService, module)));
                    }
                });
                deleteButton.setOnAction(event -> {
                    ModuleRow selected = renderedTable.table().getSelectionModel().getSelectedItem();
                    if (selected != null && confirmDelete(module)) {
                        runMutation(() -> featureService.delete(module, selected.id()),
                                () -> refreshRows(renderedTable, featureService, module));
                    }
                });
                actions.getChildren().addAll(addButton, confirmButton, editButton, deleteButton);
            } else if (userRole == UserRole.STAFF) {
                Button confirmMyScheduleButton = new Button(Localization.text("Xác nhận lịch của tôi"));
                confirmMyScheduleButton.getStyleClass().add("button-primary");
                Runnable updateEmployeeConfirmationAction = () -> {
                    ModuleRow selected = renderedTable.table().getSelectionModel().getSelectedItem();
                    boolean waiting = selected != null && isWaitingStoreSchedule(selected);
                    boolean canConfirm = false;
                    if (waiting) {
                        try {
                            canConfirm = ((StoreScheduleService) featureService)
                                    .canConfirmEmployeeSchedule(selected.id());
                        } catch (IllegalArgumentException | SecurityException | DataAccessException exception) {
                            showInformation(Localization.text("Không thể kiểm tra lịch"),
                                    Localization.text(exception.getMessage()));
                        }
                    }
                    confirmMyScheduleButton.setDisable(!canConfirm);
                };
                renderedTable.table().getSelectionModel().selectedItemProperty()
                        .addListener((observable, oldValue, newValue) ->
                                updateEmployeeConfirmationAction.run());
                updateEmployeeConfirmationAction.run();
                confirmMyScheduleButton.setOnAction(event -> {
                    ModuleRow selected = renderedTable.table().getSelectionModel().getSelectedItem();
                    if (selected != null) {
                        runMutation(
                                () -> ((StoreScheduleService) featureService)
                                        .confirmEmployeeSchedule(selected.id()),
                                () -> refreshRows(renderedTable, featureService, module));
                    }
                });
                actions.getChildren().add(confirmMyScheduleButton);
            }
        } else if ("UC-04".equals(module.id()) && userRole == UserRole.STAFF) {
            Button clockInButton = new Button(Localization.text("Chấm công vào"));
            clockInButton.getStyleClass().add("button-primary");
            clockInButton.setOnAction(event -> runMutation(
                    () -> ((AttendanceService) featureService).clockIn(),
                    () -> refreshRows(renderedTable, featureService, module)));
            Button clockOutButton = new Button(Localization.text("Chấm công ra"));
            clockOutButton.getStyleClass().add("button-secondary");
            clockOutButton.setOnAction(event -> runMutation(
                    () -> ((AttendanceService) featureService).clockOut(),
                    () -> refreshRows(renderedTable, featureService, module)));
            Button recordButton = new Button(module.actionLabel());
            recordButton.getStyleClass().add("button-secondary");
            recordButton.setOnAction(event -> createStaffAttendanceDialog(
                    module, featureService, renderedTable));
            actions.getChildren().addAll(clockInButton, clockOutButton, recordButton);
        } else if ("UC-18".equals(module.id())) {
            promotionActions = configurePromotionActions(
                    module, (PromotionsLoyaltyService) featureService, renderedTable, actions);
        } else if (canWriteModule(module.id(), userRole)) {
            Button addButton = new Button(module.actionLabel());
            addButton.getStyleClass().add("button-primary");
            if ("UC-16".equals(module.id())) {
                addButton.setOnAction(event -> editCustomerRow(
                        module, featureService, renderedTable, null));
            } else {
                addButton.setOnAction(event -> editRow(module, featureService, null)
                        .ifPresent(values -> runModuleMutation(module, () -> featureService.create(module, values),
                                () -> refreshRows(renderedTable, featureService, module))));
            }

            actions.getChildren().add(addButton);
            {
                Button editButton = new Button(Localization.text("Chỉnh sửa"));
                editButton.getStyleClass().add("button-secondary");
                if (!"UC-13".equals(module.id())) {
                    editButton.disableProperty().bind(
                            renderedTable.table().getSelectionModel().selectedItemProperty().isNull());
                }
                editButton.setOnAction(event -> {
                    ModuleRow selected = renderedTable.table().getSelectionModel().getSelectedItem();
                    if (selected != null) {
                        if ("UC-16".equals(module.id())) {
                            editCustomerRow(module, featureService, renderedTable, selected);
                        } else {
                            editRow(module, featureService, selected)
                                    .ifPresent(values -> runModuleMutation(module,
                                            () -> featureService.update(module, selected.id(), values),
                                            () -> refreshRows(renderedTable, featureService, module)));
                        }
                    } else if ("UC-13".equals(module.id())) {
                        showInformation(
                                Localization.text("Chưa chọn vị trí"),
                                Localization.text("Hãy nhấp chọn một dòng trong bảng rồi bấm Chỉnh sửa."));
                    }
                });

                if ("UC-13".equals(module.id())) {
                    ComboBox<String> statusSelector = new ComboBox<>();
                    statusSelector.getStyleClass().add("button-secondary");
                    statusSelector.setPromptText(Localization.text("Trạng thái"));
                    statusSelector.getItems().addAll(
                            Localization.text("Đang sử dụng"),
                            Localization.text("Ngừng sử dụng"));
                    statusSelector.disableProperty().bind(
                            renderedTable.table().getSelectionModel().selectedItemProperty().isNull());
                    final boolean[] syncingStatus = {false};
                    renderedTable.table().getSelectionModel().selectedItemProperty()
                            .addListener((observable, oldValue, selected) -> {
                                syncingStatus[0] = true;
                                if (selected == null) {
                                    statusSelector.getSelectionModel().clearSelection();
                                } else {
                                    statusSelector.getSelectionModel().select(
                                            "INACTIVE".equalsIgnoreCase(selected.values().get(3)) ? 1 : 0);
                                }
                                syncingStatus[0] = false;
                            });
                    statusSelector.setOnAction(event -> {
                        if (syncingStatus[0]) {
                            return;
                        }
                        ModuleRow selected = renderedTable.table().getSelectionModel().getSelectedItem();
                        if (selected == null || statusSelector.getValue() == null) {
                            return;
                        }
                        String status = statusSelector.getSelectionModel().getSelectedIndex() == 0
                                ? "ACTIVE" : "INACTIVE";
                        String currentStatus = selected.values().get(3);
                        if (status.equalsIgnoreCase(currentStatus)) {
                            return;
                        }
                        List<String> updatedValues = new ArrayList<>(selected.values());
                        updatedValues.set(3, status);
                        runMutation(
                                () -> featureService.update(module, selected.id(), updatedValues),
                                () -> refreshRows(renderedTable, featureService, module));
                    });
                    actions.getChildren().addAll(editButton, statusSelector);
                    if (canDeleteModule(module.id(), userRole)) {
                        Button deleteLocationButton = new Button(Localization.text("Xóa vị trí"));
                        deleteLocationButton.getStyleClass().add("button-secondary");
                        deleteLocationButton.disableProperty().bind(
                                renderedTable.table().getSelectionModel().selectedItemProperty().isNull());
                        deleteLocationButton.setOnAction(event -> {
                            ModuleRow selected = renderedTable.table().getSelectionModel().getSelectedItem();
                            if (selected != null && confirmDeleteLocation(selected)) {
                                runMutation(() -> featureService.delete(module, selected.id()),
                                        () -> refreshRows(renderedTable, featureService, module));
                            }
                        });
                        actions.getChildren().add(deleteLocationButton);
                    }
                } else {
                    actions.getChildren().add(editButton);
                    if (canDeleteModule(module.id(), userRole)) {
                        Button deleteButton = new Button(Localization.text(
                                "UC-16".equals(module.id()) ? "Lưu trữ" : "Xóa"));
                        deleteButton.getStyleClass().add("button-secondary");
                        deleteButton.disableProperty().bind(
                                renderedTable.table().getSelectionModel().selectedItemProperty().isNull());
                        deleteButton.setOnAction(event -> {
                            ModuleRow selected = renderedTable.table().getSelectionModel().getSelectedItem();
                            if (selected != null && confirmDelete(module)) {
                                runModuleMutation(module, () -> featureService.delete(module, selected.id()),
                                        () -> refreshRows(renderedTable, featureService, module));
                            }
                        });
                        actions.getChildren().add(deleteButton);
                    }
                }
                if ("UC-16".equals(module.id())) {
                    if (canDeleteModule(module.id(), userRole)) {
                        Button removeProfile = new Button(Localization.text("Xóa hồ sơ"));
                        removeProfile.getStyleClass().add("button-secondary");
                        removeProfile.disableProperty().bind(
                                renderedTable.table().getSelectionModel().selectedItemProperty().isNull());
                        removeProfile.setOnAction(event -> {
                            ModuleRow selected = renderedTable.table().getSelectionModel().getSelectedItem();
                            if (selected != null && confirmPermanentCustomerDeletion(selected)) {
                                runModuleMutation(module, () -> featureServices.customerLoyaltyService()
                                                .deleteWithoutSales(selected.id()),
                                        () -> refreshRows(renderedTable, featureService, module));
                            }
                        });
                        actions.getChildren().add(removeProfile);
                    }
                    Button historyButton = new Button(Localization.text("Lịch sử mua và điểm"));
                    historyButton.getStyleClass().add("button-secondary");
                    historyButton.disableProperty().bind(
                            renderedTable.table().getSelectionModel().selectedItemProperty().isNull());
                    historyButton.setOnAction(event -> {
                        ModuleRow selected = renderedTable.table().getSelectionModel().getSelectedItem();
                        if (selected != null) {
                            showCustomerHistory(selected);
                        }
                    });
                    actions.getChildren().add(historyButton);
                }
            }
        }

        if (supplierProductsButton != null) {
            actions.getChildren().add(supplierProductsButton);
        }

        if (module.report()) {
            page.getChildren().addAll(title, description);
            if (!"UC-11".equals(module.id()) && !"UC-15".equals(module.id())
                    && !"UC-05".equals(module.id()) && !"UC-06".equals(module.id())) {
                page.getChildren().add(createReportSummary(module, featureService));
            }
            page.getChildren().addAll(
                    filters, actions,
                    supplierCoverageCharts == null
                            ? createReportCharts(module, featureService) : supplierCoverageCharts,
                    renderedTable.table());
        } else {
            String note = salesCustomerEntry != null
                    ? "Nhân viên lưu đơn Pending để có thể sửa/hủy; tồn kho và điểm chỉ cập nhật khi hoàn tất."
                    : "UC-17".equals(module.id())
                            ? "Quản trị viên chỉ xem hóa đơn và chi tiết; thao tác bán hàng dành cho nhân viên."
                    : "UC-02".equals(module.id())
                            ? "Nhân viên chỉ đăng ký và quản lý lịch khả dụng của chính mình theo từng tuần."
                    : canWriteModule(module.id(), userRole)
                            ? "Dữ liệu được đọc và ghi theo các bảng trong schema MySQL đã cung cấp."
                            : isWritableModule(module.id())
                                    ? "Nhân viên chỉ có thể xem và tìm kiếm; chỉ quản trị viên được thêm, sửa hoặc xóa."
                            : "Màn hình này hiện chỉ đọc. Thao tác ghi cần thêm thông tin liên quan để bảo toàn dữ liệu.";
            Label supportNote = new Label(Localization.text(note));
            supportNote.getStyleClass().add("helper-text");
            supportNote.setWrapText(true);
            if ("UC-18".equals(module.id())) {
                page.getChildren().addAll(title, description, supportNote,
                        createExchangeRateInformation(), filters, promotionActions, renderedTable.table());
            } else if (salesCustomerEntry != null) {
                Label ordersHeading = new Label(Localization.text("Danh sách đơn bán"));
                ordersHeading.getStyleClass().add("section-title");
                page.getChildren().addAll(
                        title, description, supportNote, salesCustomerEntry.node(), ordersHeading,
                        actions, renderedTable.table());
            } else if (productFilters != null || adminInvoiceView) {
                page.getChildren().addAll(title, description, supportNote,
                        actions, filters, renderedTable.table());
            } else {
                page.getChildren().addAll(title, description, supportNote, actions, renderedTable.table());
            }
        }
        return page;
    }

    private Node renderCombinedSupplierReport(
            ModuleDefinition module, Label title, Label description) {
        FeatureModuleService featureService = featureServices.forModule(module);
        SuppliersService suppliersService = (SuppliersService) featureService;
        ModuleDefinition supplierModule = Localization.localize(ModuleCatalog.MODULES.stream()
                .filter(candidate -> candidate.id().equals("UC-11"))
                .findFirst()
                .orElseThrow());

        SupplierCoverageFilters categoryFilters = createSupplierCoverageFilters();
        categoryFilters.period().setValue(SupplierCoveragePeriod.QUARTER);
        LocalDate today = LocalDate.now();
        categoryFilters.from().setValue(today.withDayOfYear(1));
        categoryFilters.to().setValue(today);
        List<ModuleRow> categoryRows = suppliersService.findCategoryTrend(
                module, categoryFilters.from().getValue(), categoryFilters.to().getValue(),
                categoryFilters.period().getValue());
        RenderedTable categoryTable = createTable(module, featureService, categoryRows);
        FlowPane categoryCharts = createReportCharts(module, featureService, categoryRows);
        categoryCharts.getStyleClass().add("report-chart-row");

        RenderedTable coverageTable = createTable(supplierModule, featureService, List.of());
        FlowPane coverageCharts = new FlowPane(16, 16);
        coverageCharts.getStyleClass().add("report-chart-row");
        SupplierCoverageFilters coverageFilters = createSupplierCoverageFilters();
        coverageFilters.from().setValue(today.withDayOfYear(1));
        coverageFilters.to().setValue(today);
        applySupplierCoverageFilters(supplierModule, suppliersService, coverageTable,
                new TextField(), coverageFilters, coverageCharts);

        TextField categorySearch = new TextField();
        categorySearch.setPromptText(Localization.text("Tìm theo mã, tên hoặc nội dung..."));
        categorySearch.getStyleClass().add("search-input");
        categorySearch.textProperty().addListener((observable, oldValue, newValue) ->
                applyFilters(categoryTable.filteredRows(), categorySearch, List.of()));
        categoryFilters.applyButton().setOnAction(event -> applyCategoryTrendFilters(
                module, suppliersService, categoryTable, categorySearch,
                categoryFilters, categoryCharts));
        Button categoryExport = new Button(Localization.text("Xuất báo cáo"));
        categoryExport.getStyleClass().add("button-secondary");
        categoryExport.setOnAction(event -> exportReport(
                module, categoryTable.filteredRows(), categoryTable.table().getScene().getWindow()));
        Button categoryRefresh = new Button(Localization.text("Làm mới"));
        categoryRefresh.getStyleClass().add("button-secondary");
        categoryRefresh.setOnAction(event -> applyCategoryTrendFilters(
                module, suppliersService, categoryTable, categorySearch,
                categoryFilters, categoryCharts));
        FlowPane categoryActions = new FlowPane(
                12, 8, categorySearch, categoryFilters.container(), categoryExport, categoryRefresh);
        categoryActions.getStyleClass().add("action-bar");

        TextField coverageSearch = new TextField();
        coverageSearch.setPromptText(Localization.text("Tìm theo mã, tên hoặc nội dung..."));
        coverageSearch.getStyleClass().add("search-input");
        coverageSearch.textProperty().addListener((observable, oldValue, newValue) ->
                applySupplierCoverageSearch(coverageTable.filteredRows(), coverageSearch));
        coverageFilters.applyButton().setOnAction(event -> applySupplierCoverageFilters(
                supplierModule, suppliersService, coverageTable, coverageSearch,
                coverageFilters, coverageCharts));
        Button coverageExport = new Button(Localization.text("Xuất báo cáo"));
        coverageExport.getStyleClass().add("button-secondary");
        coverageExport.setOnAction(event -> exportReport(
                supplierModule, coverageTable.filteredRows(),
                coverageTable.table().getScene().getWindow()));
        Button coverageRefresh = new Button(Localization.text("Làm mới"));
        coverageRefresh.getStyleClass().add("button-secondary");
        coverageRefresh.setOnAction(event -> applySupplierCoverageFilters(
                supplierModule, suppliersService, coverageTable, coverageSearch,
                coverageFilters, coverageCharts));
        FlowPane coverageActions = new FlowPane(
                12, 8, coverageSearch, coverageFilters.container(), coverageExport, coverageRefresh);
        coverageActions.getStyleClass().add("action-bar");

        Label categoryHeading = new Label(Localization.text("Xu hướng ngành hàng"));
        categoryHeading.getStyleClass().add("page-title");
        Label coverageHeading = new Label(Localization.text("Độ phủ nhà cung cấp"));
        coverageHeading.getStyleClass().add("page-title");
        VBox page = new VBox(22, title, description, categoryHeading, categoryActions,
                categoryCharts, categoryTable.table(), coverageHeading, coverageActions,
                coverageCharts, coverageTable.table());
        page.getStyleClass().add("page");
        page.setPadding(new Insets(28, 36, 36, 36));
        return page;
    }

    private boolean isWaitingStoreSchedule(ModuleRow row) {
        return row.values().size() > 3
                && ("Chờ".equalsIgnoreCase(row.values().get(3))
                || "PLANNED".equalsIgnoreCase(row.values().get(3)));
    }

    private Node configurePromotionActions(
            ModuleDefinition module, PromotionsLoyaltyService service, RenderedTable renderedTable, FlowPane actions) {
        var selection = renderedTable.table().getSelectionModel();
        ObjectProperty<LocalDate> today = refreshPromotionDateWhileAttached(renderedTable);
        Button view = new Button(Localization.text("Xem chi tiết"));
        view.getStyleClass().add("button-secondary");
        view.disableProperty().bind(selection.selectedItemProperty().isNull());
        view.setOnAction(event -> showPromotionDetails(module, selection.getSelectedItem()));
        if (!canWriteModule(module.id(), userRole)) {
            actions.getChildren().add(view);
            return actions;
        }

        var selectedStatus = Bindings.createObjectBinding(() -> {
            ModuleRow row = selection.getSelectedItem();
            return row == null ? null : PromotionStatus.at(row, today.get());
        }, selection.selectedItemProperty(), today);
        var pending = selectedStatus.isEqualTo(PromotionStatus.PENDING);
        var canConfirm = Bindings.createBooleanBinding(() -> {
            ModuleRow row = selection.getSelectedItem();
            return row != null && pending.get() && !LocalDate.parse(row.values().get(6)).isBefore(today.get());
        }, pending, selection.selectedItemProperty(), today);
        Runnable refresh = () -> refreshRows(renderedTable, service, module);

        Button add = new Button(module.actionLabel());
        add.getStyleClass().add("button-primary");
        add.setOnAction(event -> createPromotionDialog(module, service, null)
                .ifPresent(values -> runModuleMutation(module, () -> service.create(module, values), refresh)));
        Button edit = new Button(Localization.text("Chỉnh sửa"));
        edit.disableProperty().bind(pending.not());
        edit.setOnAction(event -> {
            ModuleRow row = selection.getSelectedItem();
            createPromotionDialog(module, service, row).ifPresent(values ->
                    runModuleMutation(module, () -> service.update(module, row.id(), values), refresh));
        });
        Button confirm = new Button(Localization.text("Xác nhận chương trình"));
        confirm.disableProperty().bind(canConfirm.not());
        confirm.setOnAction(event -> {
            ModuleRow row = selection.getSelectedItem();
            if (confirmPromotionAction(row, "Xác nhận chương trình",
                    "Bạn có chắc muốn xác nhận chương trình đang chọn?")) {
                runModuleMutation(module, () -> service.confirm(module, row.id()), refresh);
            }
        });
        Button delete = new Button(Localization.text("Xóa chương trình"));
        delete.disableProperty().bind(pending.not());
        delete.setOnAction(event -> {
            ModuleRow row = selection.getSelectedItem();
            if (confirmPromotionAction(row, "Xóa chương trình",
                    "Bạn có chắc muốn xóa chương trình đang chờ xác nhận?")) {
                runModuleMutation(module, () -> service.delete(module, row.id()), refresh);
            }
        });
        Button disable = new Button(Localization.text("Vô hiệu hóa ngay"));
        disable.disableProperty().bind(selectedStatus.isNotEqualTo(PromotionStatus.CONFIRMED)
                .and(selectedStatus.isNotEqualTo(PromotionStatus.ACTIVE)));
        disable.setOnAction(event -> {
            ModuleRow row = selection.getSelectedItem();
            if (confirmPromotionAction(row, "Vô hiệu hóa ngay",
                    "Bạn có chắc muốn vô hiệu hóa chương trình đang chọn?")) {
                runModuleMutation(module, () -> service.disable(module, row.id()), refresh);
            }
        });
        List.of(edit, confirm, delete, disable).forEach(button -> button.getStyleClass().add("button-secondary"));
        actions.getChildren().addAll(add, view, edit, confirm, delete, disable);
        return actions;
    }

    private ObjectProperty<LocalDate> refreshPromotionDateWhileAttached(RenderedTable renderedTable) {
        TableView<ModuleRow> table = renderedTable.table();
        ObjectProperty<LocalDate> today = new SimpleObjectProperty<>(VietnamDate.today());
        Timeline calendar = new Timeline(new KeyFrame(
                javafx.util.Duration.minutes(1), event -> today.set(VietnamDate.today())));
        calendar.setCycleCount(Timeline.INDEFINITE);
        today.addListener((observable, previous, current) -> {
            ModuleRow selected = table.getSelectionModel().getSelectedItem();
            // Reapply the current filters to the same rows when the date changes.
            renderedTable.source().setAll(List.copyOf(renderedTable.source()));
            if (selected != null && table.getItems().contains(selected)) {
                table.getSelectionModel().select(selected);
            }
            table.refresh();
        });
        table.sceneProperty().addListener((observable, previous, current) -> {
            if (current == null) {
                calendar.stop();
            } else {
                today.set(VietnamDate.today());
                calendar.playFromStart();
            }
        });
        return today;
    }

    private void createWeeklyAvailabilityDialog(
            ModuleDefinition module,
            AvailabilityService availabilityService,
            FeatureModuleService featureService,
            RenderedTable renderedTable) {
        createWeeklyAvailabilityDialog(
                module, availabilityService, featureService, renderedTable, null, List.of());
    }

    private void createWeeklyStoreScheduleDialog(
            ModuleDefinition module,
            StoreScheduleService scheduleService,
            FeatureModuleService featureService,
            RenderedTable renderedTable) {
        List<String> employeeNames;
        try {
            employeeNames = scheduleService.findActiveScheduleEmployeeNames();
        } catch (IllegalArgumentException | IllegalStateException | SecurityException
                 | DataAccessException exception) {
            showInformation(Localization.text("Không thể tải danh sách nhân viên"),
                    Localization.text(exception.getMessage()));
            return;
        }
        if (employeeNames.isEmpty()) {
            showInformation(Localization.text("Không thể tạo lịch tuần"),
                    Localization.text("Chưa có nhân viên đang hoạt động để phân công."));
            return;
        }

        LocalDate today = VietnamDate.today();
        LocalDate initialWeekStart = today.with(
                TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        if (initialWeekStart.isBefore(today)) {
            initialWeekStart = initialWeekStart.plusWeeks(1);
        }

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle(Localization.text("Tạo lịch tuần"));
        dialog.setHeaderText(Localization.text(module.title()));
        dialog.initModality(Modality.APPLICATION_MODAL);
        ButtonType cancel = new ButtonType(
                Localization.text("Hủy"), ButtonBar.ButtonData.CANCEL_CLOSE);
        ButtonType save = new ButtonType(
                Localization.text("Tạo lịch tuần"), ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(cancel, save);
        dialog.getDialogPane().getStyleClass().add("form-dialog");

        DatePicker weekDate = schedulingDatePicker(initialWeekStart);
        Label weekRange = new Label();
        weekRange.getStyleClass().add("helper-text");
        GridPane fields = new GridPane();
        fields.setHgap(16);
        fields.setVgap(12);
        fields.setPadding(new Insets(12, 0, 8, 0));
        fields.add(new Label(Localization.text("Ngày đại diện tuần")), 0, 0);
        fields.add(weekDate, 1, 0);
        fields.add(weekRange, 1, 1);

        List<ComboBox<String>> employeeSelectors = new ArrayList<>();
        List<StoreShift> shifts = StoreShift.standardShifts();
        for (int index = 0; index < shifts.size(); index++) {
            StoreShift shift = shifts.get(index);
            Label shiftLabel = new Label(Localization.text(shift.label()) + " ("
                    + shift.startTime() + "–" + shift.endTime() + ")");
            ComboBox<String> employeeSelector =
                    new ComboBox<>(FXCollections.observableArrayList(employeeNames));
            employeeSelector.setPromptText(Localization.text("Chọn nhân viên"));
            employeeSelector.setMaxWidth(Double.MAX_VALUE);
            fields.add(shiftLabel, 0, index + 2);
            fields.add(employeeSelector, 1, index + 2);
            GridPane.setHgrow(employeeSelector, Priority.ALWAYS);
            employeeSelectors.add(employeeSelector);
        }

        Label guidance = new Label(Localization.text(
                "Mỗi nhân viên được chọn sẽ cố định ở ca đó trong cả 7 ngày; 21 ca được lưu cùng lúc."));
        guidance.setWrapText(true);
        guidance.getStyleClass().add("helper-text");
        VBox content = new VBox(12, fields, guidance);
        dialog.getDialogPane().setContent(content);
        dialog.getDialogPane().setPrefWidth(680);
        dialog.setResultConverter(button -> button == save ? save : null);

        Button saveButton = (Button) dialog.getDialogPane().lookupButton(save);
        Runnable updateWeekRange = () -> {
            LocalDate selectedDate = weekDate.getValue();
            if (selectedDate == null) {
                weekRange.setText(Localization.text("Vui lòng chọn một ngày trong tuần."));
                saveButton.setDisable(true);
                return;
            }
            LocalDate weekStart = selectedDate.with(
                    TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
            LocalDate weekEnd = weekStart.plusDays(6);
            boolean allowedWeek = !weekStart.isBefore(VietnamDate.today())
                    && VietnamDate.isSchedulingDateAllowed(weekStart)
                    && VietnamDate.isSchedulingDateAllowed(weekEnd);
            weekRange.setText(Localization.text("Tuần được chọn: ")
                    + weekStart.format(VIETNAMESE_DATE_FORMAT) + " – "
                    + weekEnd.format(VIETNAMESE_DATE_FORMAT)
                    + (allowedWeek ? "" : " · " + Localization.text(
                            "Tuần phải bắt đầu từ hôm nay và nằm trong phạm vi đăng ký.")));
            saveButton.setDisable(!allowedWeek
                    || employeeSelectors.stream().anyMatch(selector -> selector.getValue() == null));
        };
        weekDate.valueProperty().addListener((observable, oldValue, newValue) -> updateWeekRange.run());
        employeeSelectors.forEach(selector ->
                selector.valueProperty().addListener((observable, oldValue, newValue) -> updateWeekRange.run()));
        updateWeekRange.run();

        if (dialog.showAndWait().filter(save::equals).isEmpty()) {
            return;
        }
        LocalDate selectedDate = weekDate.getValue();
        LocalDate weekStart = selectedDate.with(
                TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        List<String> selectedEmployees = employeeSelectors.stream()
                .map(ComboBox::getValue)
                .toList();
        int[] createdCount = new int[1];
        runMutation(
                () -> createdCount[0] = scheduleService.createWeeklySchedule(weekStart, selectedEmployees),
                () -> {
                    refreshRows(renderedTable, featureService, module);
                    showInformation(
                            Localization.text("Đã tạo lịch tuần"),
                            Localization.text("Lịch đã được tạo thành công.") + "\n"
                                    + Localization.text("Số ca:") + " " + createdCount[0] + "\n"
                                    + Localization.text("Thời gian:") + " "
                                    + weekStart.format(VIETNAMESE_DATE_FORMAT) + " – "
                                    + weekStart.plusDays(6).format(VIETNAMESE_DATE_FORMAT));
                });
    }

    private void createWeeklyAvailabilityDialog(
            ModuleDefinition module,
            AvailabilityService availabilityService,
            FeatureModuleService featureService,
            RenderedTable renderedTable,
            ModuleRow selected) {
        LocalDate selectedDate = LocalDate.parse(selected.values().get(1));
        LocalDate weekStart = selectedDate.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        LocalDate today = VietnamDate.today();
        if (weekStart.plusDays(6).isBefore(today)) {
            showInformation(
                    Localization.text("Không thể chỉnh sửa lịch"),
                    Localization.text("Chỉ có thể chỉnh sửa tuần hiện tại hoặc tuần sắp tới."));
            return;
        }
        createWeeklyAvailabilityDialog(
                module, availabilityService, featureService, renderedTable, selectedDate,
                availabilityRowsForWeek(renderedTable, weekStart));
    }

    private void createWeeklyAvailabilityDialog(
            ModuleDefinition module,
            AvailabilityService availabilityService,
            FeatureModuleService featureService,
            RenderedTable renderedTable,
            LocalDate editingDate,
            List<ModuleRow> existingRows) {
        boolean editing = editingDate != null;
        LocalDate today = VietnamDate.today();
        LocalDate initialDate = editing && editingDate.isBefore(today) ? today
                : editing ? editingDate : today;
        LocalDate initialWeekStart = initialDate.with(
                TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle(Localization.text(editing ? "Chỉnh sửa lịch tuần" : module.actionLabel()));
        dialog.setHeaderText(Localization.text(module.title()));
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.CANCEL, ButtonType.OK);
        dialog.getDialogPane().getStyleClass().add("form-dialog");

        TextField employee = new TextField();
        employee.setEditable(false);
        employee.setMaxWidth(Double.MAX_VALUE);
        try {
            employee.setText(availabilityService.findCurrentEmployeeName());
        } catch (IllegalArgumentException | IllegalStateException | SecurityException
                 | DataAccessException exception) {
            showInformation(Localization.text("Không thể xác định nhân viên"),
                    Localization.text(exception.getMessage()));
            return;
        }

        DatePicker weekDate = schedulingDatePicker(initialDate);
        weekDate.setDisable(editing);
        Label weekRange = new Label();
        weekRange.getStyleClass().add("helper-text");
        Runnable updateWeekRange = () -> {
            LocalDate selectedDate = weekDate.getValue();
            if (selectedDate == null) {
                weekRange.setText(Localization.text("Vui lòng chọn một ngày trong tuần."));
                return;
            }
            LocalDate start = selectedDate.with(
                    TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
            LocalDate end = start.plusDays(6);
            weekRange.setText(Localization.text("Tuần được chọn: ")
                    + start.format(VIETNAMESE_DATE_FORMAT) + " – "
                    + end.format(VIETNAMESE_DATE_FORMAT));
        };
        String[] dayNames = {"Thứ Hai", "Thứ Ba", "Thứ Tư", "Thứ Năm", "Thứ Sáu", "Thứ Bảy", "Chủ Nhật"};
        List<Label> dayLabels = new ArrayList<>();
        List<List<CheckBox>> shiftSelections = new ArrayList<>();
        GridPane availabilityGrid = new GridPane();
        availabilityGrid.setHgap(12);
        availabilityGrid.setVgap(10);
        availabilityGrid.add(new Label(Localization.text("Ngày")), 0, 0);
        for (int shift = 0; shift < AVAILABILITY_SHIFTS.size(); shift++) {
            StoreShift availabilityShift = AVAILABILITY_SHIFTS.get(shift);
            Label heading = new Label(Localization.text(availabilityShift.label()) + "\n"
                    + availabilityShift.startTime() + "–" + availabilityShift.endTime());
            heading.setWrapText(true);
            availabilityGrid.add(heading, shift + 1, 0);
        }
        for (int day = 0; day < dayNames.length; day++) {
            Label dayLabel = new Label();
            dayLabels.add(dayLabel);
            availabilityGrid.add(dayLabel, 0, day + 1);
            List<CheckBox> daySelections = new ArrayList<>();
            for (int shift = 0; shift < AVAILABILITY_SHIFTS.size(); shift++) {
                CheckBox selection = new CheckBox();
                selection.setAccessibleText(Localization.text(dayNames[day]) + " "
                        + Localization.text(AVAILABILITY_SHIFTS.get(shift).label()));
                daySelections.add(selection);
                availabilityGrid.add(selection, shift + 1, day + 1);
            }
            shiftSelections.add(daySelections);
        }
        for (ModuleRow existing : existingRows) {
            if (existing.values().size() < 5) {
                continue;
            }
            LocalDate availableDate = LocalDate.parse(existing.values().get(1));
            int day = (int) (availableDate.toEpochDay() - initialWeekStart.toEpochDay());
            if (day < 0 || day >= shiftSelections.size()) {
                continue;
            }
            LocalTime start = LocalTime.parse(existing.values().get(2));
            LocalTime end = LocalTime.parse(existing.values().get(3));
            for (int shift = 0; shift < AVAILABILITY_SHIFTS.size(); shift++) {
                StoreShift shiftDefinition = AVAILABILITY_SHIFTS.get(shift);
                if (!start.isAfter(shiftDefinition.startTime()) && !end.isBefore(shiftDefinition.endTime())) {
                    shiftSelections.get(day).get(shift).setSelected(true);
                }
            }
        }

        Runnable updateWeekGrid = () -> {
            LocalDate selectedDate = weekDate.getValue();
            if (selectedDate == null) {
                return;
            }
            LocalDate selectedWeekStart = selectedDate.with(
                    TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
            for (int day = 0; day < shiftSelections.size(); day++) {
                LocalDate dayDate = selectedWeekStart.plusDays(day);
                dayLabels.get(day).setText(Localization.text(dayNames[day]) + " "
                        + dayDate.format(DateTimeFormatter.ofPattern("dd/MM")));
                boolean allowed = VietnamDate.isSchedulingDateAllowed(dayDate);
                for (CheckBox selection : shiftSelections.get(day)) {
                    selection.setDisable(!allowed);
                    if (!allowed && !editing) {
                        selection.setSelected(false);
                    }
                }
            }
        };
        weekDate.valueProperty().addListener((observable, oldValue, newValue) -> {
            updateWeekRange.run();
            updateWeekGrid.run();
        });
        updateWeekRange.run();
        updateWeekGrid.run();

        TextField note = new TextField();
        note.setPromptText(Localization.text("Ghi chú chung cho các ca"));
        existingRows.stream().map(row -> row.values().get(4))
                .filter(value -> !value.isBlank()).findFirst().ifPresent(note::setText);
        Label guidance = new Label(Localization.text(
                "Chọn bất kỳ ngày nào trong tuần làm ngày đại diện, sau đó đánh dấu các ca khả dụng của từng ngày."));
        guidance.setWrapText(true);
        guidance.getStyleClass().add("helper-text");
        GridPane fields = new GridPane();
        fields.setHgap(16);
        fields.setVgap(12);
        fields.setPadding(new Insets(12, 0, 8, 0));
        fields.add(new Label(Localization.text("Nhân viên")), 0, 0);
        fields.add(employee, 1, 0);
        fields.add(new Label(Localization.text("Ngày đại diện tuần")), 0, 1);
        fields.add(weekDate, 1, 1);
        fields.add(weekRange, 1, 2);
        fields.add(availabilityGrid, 0, 3, 2, 1);
        fields.add(note, 0, 4, 2, 1);
        GridPane.setHgrow(employee, Priority.ALWAYS);
        GridPane.setHgrow(weekDate, Priority.ALWAYS);
        VBox content = new VBox(12, fields, guidance);
        dialog.getDialogPane().setContent(content);
        dialog.getDialogPane().setPrefWidth(760);
        dialog.setResultConverter(button -> button == ButtonType.OK ? ButtonType.OK : null);

        if (dialog.showAndWait().filter(ButtonType.OK::equals).isEmpty()) {
            return;
        }
        LocalDate selectedDate = weekDate.getValue();
        if (!VietnamDate.isSchedulingDateAllowed(selectedDate)) {
            showInformation(
                    Localization.text("Không thể đăng ký khả dụng"),
                    Localization.text("Chọn ngày từ hôm nay đến hết một năm tới."));
            return;
        }
        LocalDate weekStart = selectedDate.with(
                TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        List<AvailabilitySlot> slots = new ArrayList<>();
        for (int day = 0; day < shiftSelections.size(); day++) {
            for (int shift = 0; shift < AVAILABILITY_SHIFTS.size(); shift++) {
                CheckBox selection = shiftSelections.get(day).get(shift);
                if (selection.isSelected() && !selection.isDisabled()) {
                    StoreShift shiftDefinition = AVAILABILITY_SHIFTS.get(shift);
                    slots.add(new AvailabilitySlot(
                            weekStart.plusDays(day), shiftDefinition.startTime(), shiftDefinition.endTime(),
                            note.getText().trim()));
                }
            }
        }
        int[] createdCount = new int[1];
        runMutation(
                () -> createdCount[0] = editing
                        ? availabilityService.updateWeeklyAvailability(selectedDate, slots)
                        : availabilityService.createWeeklyAvailability(selectedDate, slots),
                () -> {
                    refreshRows(renderedTable, featureService, module);
                    showInformation(
                            Localization.text(editing ? "Cập nhật lịch thành công" : "Đăng ký lịch thành công"),
                            Localization.text(editing ? "Đã lưu " : "Đã đăng ký ")
                                    + createdCount[0] + Localization.text(" ca khả dụng."));
                });
    }

    private LocalDate selectedAvailabilityWeekStart(ModuleRow selected) {
        return LocalDate.parse(selected.values().get(1))
                .with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
    }

    private List<ModuleRow> availabilityRowsForWeek(RenderedTable renderedTable, LocalDate weekStart) {
        LocalDate weekEnd = weekStart.plusDays(6);
        return renderedTable.source().stream()
                .filter(row -> row.values().size() >= 5)
                .filter(row -> {
                    LocalDate date = LocalDate.parse(row.values().get(1));
                    return !date.isBefore(weekStart) && !date.isAfter(weekEnd);
                })
                .toList();
    }

    private boolean confirmDeleteAvailabilityWeek(LocalDate weekStart) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle(Localization.text("Xóa lịch khả dụng"));
        alert.setHeaderText(Localization.text("Xóa toàn bộ lịch khả dụng của tuần này?"));
        alert.setContentText(weekStart.format(VIETNAMESE_DATE_FORMAT) + " – "
                + weekStart.plusDays(6).format(VIETNAMESE_DATE_FORMAT));
        ButtonType delete = new ButtonType(
                Localization.text("Xóa lịch tuần"), ButtonBar.ButtonData.OK_DONE);
        alert.getButtonTypes().setAll(delete, ButtonType.CANCEL);
        return alert.showAndWait().filter(delete::equals).isPresent();
    }

    private Node createInvoiceFilters(FilteredList<ModuleRow> rows, TextField search) {
        search.setId("invoice-search");
        search.setPromptText(Localization.text("Tìm theo mã, tên hoặc trạng thái"));
        LocalDate today = VietnamDate.today();
        ComboBox<InvoicePeriod> period = reportCombo(List.of(InvoicePeriod.values()),
                option -> Localization.text(option.label));
        period.setId("invoice-filter-period");
        DatePicker from = reportDatePicker(null);
        from.setId("invoice-filter-from");
        DatePicker to = reportDatePicker(null);
        to.setId("invoice-filter-to");
        DatePicker date = reportDatePicker(today);
        date.setId("invoice-filter-date");

        FlowPane dates = new FlowPane(10, 8, reportField("Từ ngày", from), reportField("Đến ngày", to));
        dates.visibleProperty().bind(period.valueProperty().isEqualTo(InvoicePeriod.CUSTOM));
        dates.managedProperty().bind(dates.visibleProperty());
        VBox presetDate = reportField("Ngày trong kỳ", date);
        presetDate.visibleProperty().bind(period.valueProperty().isNotEqualTo(InvoicePeriod.ALL)
                .and(period.valueProperty().isNotEqualTo(InvoicePeriod.CUSTOM)));
        presetDate.managedProperty().bind(presetDate.visibleProperty());
        FlowPane periods = new FlowPane(10, 8, reportField("Lọc theo thời gian", period), dates, presetDate);
        periods.setAlignment(Pos.BOTTOM_LEFT);

        TextField employee = invoiceFilterInput("invoice-filter-employee", 170);
        TextField customer = invoiceFilterInput("invoice-filter-customer", 170);
        TextField minimum = invoiceFilterInput("invoice-filter-minimum-total", 145);
        TextField maximum = invoiceFilterInput("invoice-filter-maximum-total", 145);
        minimum.setPromptText(Localization.text("Ví dụ: 100000"));
        maximum.setPromptText(Localization.text("Ví dụ: 500000"));
        FlowPane criteria = new FlowPane(10, 8, reportField("Nhân viên", employee),
                reportField("Khách hàng", customer), reportField("Từ tổng tiền (VNĐ)", minimum),
                reportField("Đến tổng tiền (VNĐ)", maximum));

        Button apply = new Button(Localization.text("Áp dụng bộ lọc"));
        apply.setId("invoice-filter-apply");
        apply.getStyleClass().add("button-primary");
        Button reset = new Button(Localization.text("Xóa bộ lọc"));
        reset.setId("invoice-filter-reset");
        reset.getStyleClass().add("button-secondary");
        Label error = formErrorLabel();
        InvoiceFilter empty = new InvoiceFilter(new ReportDates(null, null), "", "", null, null);
        ObjectProperty<InvoiceFilter> applied = new SimpleObjectProperty<>(empty);
        Runnable update = () -> {
            InvoiceFilter filter = applied.get();
            String query = invoiceSearchText(search.getText());
            rows.setPredicate(row -> filter.matches(row, query));
        };
        search.textProperty().addListener((observable, previous, current) -> update.run());
        apply.setOnAction(event -> {
            try {
                ReportDates bounds = invoiceDateBounds(period.getValue(), from, to, date);
                applied.set(new InvoiceFilter(bounds, invoiceSearchText(employee.getText()),
                        invoiceSearchText(customer.getText()), parseReportAmount(minimum.getText()),
                        parseReportAmount(maximum.getText())));
                update.run();
                error.setText("");
            } catch (IllegalArgumentException exception) {
                error.setText(Localization.text(exception.getMessage()));
            }
        });
        reset.setOnAction(event -> {
            period.getSelectionModel().select(InvoicePeriod.ALL);
            from.setValue(null);
            from.getEditor().clear();
            to.setValue(null);
            to.getEditor().clear();
            date.setValue(today);
            date.getEditor().setText(today.toString());
            employee.clear();
            customer.clear();
            minimum.clear();
            maximum.clear();
            applied.set(empty);
            search.clear();
            update.run();
            error.setText("");
        });
        VBox filters = new VBox(10, periods, criteria, new FlowPane(10, 8, apply, reset), error);
        filters.getStyleClass().add("filter-bar");
        return filters;
    }

    private static TextField invoiceFilterInput(String id, double width) {
        TextField field = new TextField();
        field.setId(id);
        field.setPrefWidth(width);
        return field;
    }

    private static ReportDates invoiceDateBounds(
            InvoicePeriod period, DatePicker from, DatePicker to, DatePicker date) {
        if (period == InvoicePeriod.ALL) {
            return new ReportDates(null, null);
        }
        if (period == InvoicePeriod.CUSTOM) {
            return new ReportDates(readReportDate(from), readReportDate(to));
        }
        LocalDate selected = readReportDate(date);
        if (selected == null) {
            throw new IllegalArgumentException("Hãy chọn một ngày trong kỳ.");
        }
        if (selected.getYear() < 1000 || selected.getYear() > 9998) {
            throw new IllegalArgumentException("Hãy nhập năm từ 1000 đến 9998.");
        }
        LocalDate first = switch (period) {
            case WEEK -> selected.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
            case MONTH -> selected.withDayOfMonth(1);
            case QUARTER -> period.period.start(selected.getYear(), (selected.getMonthValue() - 1) / 3 + 1);
            default -> throw new IllegalArgumentException("Kỳ lọc hóa đơn không hợp lệ.");
        };
        return new ReportDates(first, period.period.endExclusive(first).minusDays(1));
    }

    private static String invoiceSearchText(String value) {
        String decomposed = Normalizer.normalize(normalize(value), Normalizer.Form.NFD);
        return INVOICE_ACCENTS.matcher(decomposed).replaceAll("").replace('đ', 'd');
    }

    private void configureSalesReport(VBox page, ModuleDefinition module) {
        LocalDate today = LocalDate.now(ZoneId.of("Asia/Ho_Chi_Minh"));
        SalesService sales = featureServices.salesService();
        ComboBox<ReportRange> range = reportCombo(List.of(ReportRange.values()),
                option -> Localization.text(option.label));
        DatePicker from = reportDatePicker(today.withDayOfMonth(1));
        DatePicker to = reportDatePicker(today);
        FlowPane dates = new FlowPane(10, 8, requiredReportField("Từ ngày", from), requiredReportField("Đến ngày", to));
        DatePicker weekDate = reportDatePicker(today);
        FlowPane week = new FlowPane(10, 8, requiredReportField("Ngày trong tuần", weekDate));
        TextField year = new TextField(Integer.toString(today.getYear()));
        year.setPrefWidth(88);
        ComboBox<Integer> selection = new ComboBox<>();
        Label selectionLabel = new Label();
        selectionLabel.getStyleClass().add("field-label");
        selectionLabel.setLabelFor(selection);
        VBox selectionField = new VBox(5, selectionLabel, selection);
        FlowPane preset = new FlowPane(10, 8, requiredReportField("Năm", year), selectionField);
        dates.visibleProperty().bind(range.valueProperty().isEqualTo(ReportRange.CUSTOM));
        dates.managedProperty().bind(dates.visibleProperty());
        week.visibleProperty().bind(range.valueProperty().isEqualTo(ReportRange.WEEK));
        week.managedProperty().bind(week.visibleProperty());
        preset.visibleProperty().bind(range.valueProperty().isNotEqualTo(ReportRange.CUSTOM)
                .and(range.valueProperty().isNotEqualTo(ReportRange.WEEK)));
        preset.managedProperty().bind(preset.visibleProperty());
        selectionField.visibleProperty().bind(range.valueProperty().isEqualTo(ReportRange.MONTH)
                .or(range.valueProperty().isEqualTo(ReportRange.QUARTER)));
        selectionField.managedProperty().bind(selectionField.visibleProperty());
        range.valueProperty().addListener((observable, previous, current) -> {
            if (current == ReportRange.MONTH || current == ReportRange.QUARTER) {
                boolean monthly = current == ReportRange.MONTH;
                selectionLabel.setText(Localization.text(current.label));
                selection.getItems().setAll(IntStream.rangeClosed(1, monthly ? 12 : 4).boxed().toList());
                selection.setValue(monthly ? today.getMonthValue() : (today.getMonthValue() + 2) / 3);
            }
        });

        SalesReport.Option all = new SalesReport.Option(0, Localization.text("Tất cả"));
        ComboBox<SalesReport.Option> employee = reportCombo(List.of(all), SalesReport.Option::label);
        ComboBox<SalesReport.Option> customer = reportCombo(List.of(all), SalesReport.Option::label);
        ComboBox<SalesReport.Option> product = reportCombo(List.of(all), SalesReport.Option::label);
        ComboBox<SalesReport.Option> category = reportCombo(List.of(all), SalesReport.Option::label);
        employee.setPrefWidth(200);
        customer.setPrefWidth(220);
        product.setPrefWidth(230);
        category.setPrefWidth(200);
        TextField minimumTotal = new TextField();
        minimumTotal.setPromptText(Localization.text("Ví dụ: 100000"));
        minimumTotal.setPrefWidth(150);
        TextField maximumTotal = new TextField();
        maximumTotal.setPromptText(Localization.text("Ví dụ: 500000"));
        maximumTotal.setPrefWidth(150);

        Button generate = new Button(module.actionLabel());
        generate.getStyleClass().add("button-primary");
        Button export = new Button(Localization.text("Xuất báo cáo"));
        export.getStyleClass().add("button-secondary");
        Button print = new Button(Localization.text("In báo cáo"));
        print.getStyleClass().add("button-secondary");
        export.setDisable(true);
        print.setDisable(true);
        FlowPane periods = new FlowPane(10, 8, requiredReportField("Kỳ báo cáo", range), dates, week, preset);
        FlowPane dimensions = new FlowPane(10, 8, reportField("Nhân viên", employee),
                reportField("Khách hàng", customer), reportField("Thuốc / Sản phẩm", product),
                reportField("Danh mục", category));
        FlowPane amountFilters = new FlowPane(10, 8,
                reportField("Từ tổng tiền (VNĐ)", minimumTotal),
                reportField("Đến tổng tiền (VNĐ)", maximumTotal));
        Label filterError = formErrorLabel();
        VBox filters = new VBox(12, periods, dimensions, amountFilters, new FlowPane(10, 8, generate), filterError);
        filters.getStyleClass().add("filter-bar");

        Label appliedFilters = new Label();
        appliedFilters.setWrapText(true);
        appliedFilters.getStyleClass().add("section-title");
        Label orderCountNote = new Label(Localization.text("Một đơn có thể được tính vào nhiều thuốc hoặc danh mục."));
        orderCountNote.setWrapText(true);
        orderCountNote.getStyleClass().add("report-note");
        Label customerBreakdownNote = new Label(Localization.text(
                "Hóa đơn không gắn hồ sơ khách hàng không xuất hiện trong phân tích khách hàng."));
        customerBreakdownNote.setWrapText(true);
        customerBreakdownNote.getStyleClass().add("report-note");
        ComboBox<ReportView> view = reportCombo(List.of(ReportView.values()),
                option -> Localization.text(option.label));
        orderCountNote.visibleProperty().bind(view.valueProperty().isEqualTo(ReportView.PRODUCTS)
                .or(view.valueProperty().isEqualTo(ReportView.CATEGORIES)));
        orderCountNote.managedProperty().bind(orderCountNote.visibleProperty());
        customerBreakdownNote.visibleProperty().bind(view.valueProperty().isEqualTo(ReportView.CUSTOMERS));
        customerBreakdownNote.managedProperty().bind(customerBreakdownNote.visibleProperty());
        FlowPane summary = new FlowPane(12, 8);
        summary.getStyleClass().add("demo-summary");
        FlowPane charts = new FlowPane(16, 16);
        charts.getStyleClass().add("report-chart-row");
        RenderedTable table = createTable(module, sales, List.of());
        FlowPane actions = new FlowPane(10, 8, reportField("Xem theo", view), export, print);
        actions.setAlignment(Pos.BOTTOM_LEFT);
        VBox result = new VBox(16, appliedFilters, summary, actions, charts,
                orderCountNote, customerBreakdownNote, table.table());
        ObjectProperty<SalesReport> displayed = new SimpleObjectProperty<>();
        result.visibleProperty().bind(displayed.isNotNull());
        result.managedProperty().bind(result.visibleProperty());
        page.getChildren().addAll(filters, result);

        Consumer<SalesReport> renderResult = report -> {
            SalesMoney money = SalesMoney.capture(exchangeRateService);
            SalesReport.Totals totals = report.totals();
            ReportView selectedView = view.getValue();
            List<SalesReport.Breakdown> breakdown = selectedView.breakdown(report);
            List<ModuleRow> reportRows = selectedView == ReportView.TIMELINE
                    ? salesReportOutput(report, totals) : salesBreakdownOutput(breakdown, totals);
            String rowLabel = selectedView == ReportView.TIMELINE
                    ? reportIntervalLabel(report.grouping()) : selectedView.label;
            ModuleDefinition displayedModule = salesReportViewDefinition(module, rowLabel);
            table.table().getColumns().getFirst().setText(displayedModule.columns().getFirst());
            table.source().setAll(reportRows.subList(0, reportRows.size() - 1));
            table.table().refresh();
            summary.getChildren().setAll(
                    summaryCard(Localization.text("Số đơn"), Long.toString(totals.orderCount())),
                    summaryCard(Localization.text("Doanh thu"), money.format(totals.revenue(), 2)),
                    summaryCard(Localization.text("Giảm giá"), money.format(totals.discount(), 2)),
                    summaryCard(Localization.text("Giá trị trung bình"), money.format(totals.averageOrderValue(), 2)));
            if (selectedView == ReportView.TIMELINE) {
                updateSalesReportCharts(charts, report, money);
            } else {
                updateSalesBreakdownChart(charts, selectedView, breakdown, money);
            }
            String viewSuffix = selectedView == ReportView.TIMELINE ? ""
                    : "-" + selectedView.name().toLowerCase(Locale.ROOT);
            String fileName = module.id() + "-" + report.start()
                    + "-" + report.endExclusive().minusDays(1) + viewSuffix + ".csv";
            export.setOnAction(event -> exportReport(salesReportExportDefinition(displayedModule, money),
                    salesReportExportRows(reportRows, money), page.getScene().getWindow(), fileName));
            print.setOnAction(event -> printSalesReport(
                    displayedModule, appliedFilters.getText(), reportRows, money, page.getScene().getWindow()));
            export.setDisable(!money.available());
            print.setDisable(!money.available());
        };
        Runnable refreshReportDisplay = () -> {
            if (displayed.get() != null) {
                renderResult.accept(displayed.get());
            }
        };
        refreshMoney = refreshReportDisplay;
        view.valueProperty().addListener((observable, previous, current) -> refreshReportDisplay.run());
        displayed.addListener((observable, previous, current) -> renderResult.accept(current));
        Runnable loadOptions = () -> {
            SalesReport.FilterOptions options = sales.salesReportOptions();
            setReportOptions(employee, all, options.employees());
            setReportOptions(customer, all, options.customers());
            setReportOptions(product, all, options.products());
            setReportOptions(category, all, options.categories());
        };
        boolean[] optionsLoaded = {false};
        Runnable refresh = () -> {
            try {
                if (!optionsLoaded[0]) {
                    loadOptions.run();
                    optionsLoaded[0] = true;
                }
                ReportRange selectedRange = range.getValue();
                ReportDates bounds;
                if (selectedRange == ReportRange.CUSTOM) {
                    bounds = new ReportDates(readReportDate(from), readReportDate(to));
                } else if (selectedRange == ReportRange.WEEK) {
                    LocalDate weekStart = weekDate.getValue().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
                    bounds = new ReportDates(weekStart, weekStart.plusDays(6));
                } else {
                    bounds = salesReportPreset(selectedRange, year.getText(), selection.getValue());
                }
                SalesReport.Filter filter = new SalesReport.Filter(bounds.from(), bounds.to(),
                        reportOptionId(employee.getValue()), reportOptionId(product.getValue()),
                        reportOptionId(category.getValue()), reportOptionId(customer.getValue()),
                        parseReportAmount(minimumTotal.getText()), parseReportAmount(maximumTotal.getText()));
                SalesReport report = selectedRange.period == null ? sales.salesReport(filter)
                        : sales.salesReport(filter, selectedRange.period);
                List<String> applied = new ArrayList<>();
                applied.add(report.start() + " – " + report.endExclusive().minusDays(1));
                for (SalesReport.Option option : List.of(
                        employee.getValue(), customer.getValue(), product.getValue(), category.getValue())) {
                    if (option.id() != 0) {
                        applied.add(option.label());
                    }
                }
                if (filter.minimumTotal() != null) {
                    applied.add(Localization.text("Từ tổng tiền") + ": " + filter.minimumTotal().toPlainString());
                }
                if (filter.maximumTotal() != null) {
                    applied.add(Localization.text("Đến tổng tiền") + ": " + filter.maximumTotal().toPlainString());
                }
                appliedFilters.setText(String.join(" · ", applied));
                displayed.set(report);
                filterError.setText("");
            } catch (IllegalArgumentException | DataAccessException exception) {
                filterError.setText(Localization.text(exception.getMessage()));
            }
        };
        generate.setOnAction(event -> refresh.run());
        refresh.run();
    }

    private static VBox reportField(String title, Node control) {
        Label label = new Label(Localization.text(title));
        label.setLabelFor(control);
        return new VBox(5, label, control);
    }

    private static VBox requiredReportField(String title, Node control) {
        return new VBox(5, formFieldLabel(Localization.text(title), control), control);
    }

    private static <T> ComboBox<T> reportCombo(List<T> options, Function<T, String> label) {
        ComboBox<T> combo = new ComboBox<>(FXCollections.observableArrayList(options));
        combo.setConverter(new StringConverter<>() {
            @Override
            public String toString(T value) {
                return value == null ? "" : label.apply(value);
            }

            @Override
            public T fromString(String text) {
                return null;
            }
        });
        combo.getSelectionModel().selectFirst();
        return combo;
    }

    private static void setReportOptions(ComboBox<SalesReport.Option> combo, SalesReport.Option all,
            List<SalesReport.Option> options) {
        combo.getItems().setAll(all);
        combo.getItems().addAll(options);
        combo.setValue(all);
    }

    private static Long reportOptionId(SalesReport.Option option) {
        return option.id() == 0 ? null : option.id();
    }

    private static DatePicker reportDatePicker(LocalDate date) {
        DatePicker picker = new DatePicker(date);
        picker.setPrefWidth(145);
        picker.setPromptText("YYYY-MM-DD");
        picker.setConverter(new StringConverter<>() {
            @Override
            public String toString(LocalDate value) {
                return value == null ? "" : value.toString();
            }

            @Override
            public LocalDate fromString(String text) {
                try {
                    return parseReportDate(text);
                } catch (DateTimeParseException exception) {
                    // DatePicker commits on focus loss. Keep the text for validation when generating the report.
                    return picker.getValue();
                }
            }
        });
        picker.getEditor().setText(date == null ? "" : date.toString());
        return picker;
    }

    private static LocalDate parseReportDate(String text) {
        return text == null || text.isBlank() ? null : LocalDate.parse(text.strip());
    }

    private static LocalDate readReportDate(DatePicker picker) {
        try {
            return parseReportDate(picker.getEditor().getText());
        } catch (DateTimeParseException exception) {
            throw new IllegalArgumentException("Hãy nhập ngày theo định dạng YYYY-MM-DD.", exception);
        }
    }

    private static ReportDates salesReportPreset(ReportRange range, String yearText, Integer selection) {
        String rawYear = yearText.strip();
        if (!rawYear.matches("[0-9]{4}")) {
            throw new IllegalArgumentException("Hãy nhập năm từ 1000 đến 9998.");
        }
        LocalDate first = range.period.start(Integer.parseInt(rawYear), range == ReportRange.YEAR ? 1 : selection);
        return new ReportDates(first, range.period.endExclusive(first).minusDays(1));
    }

    static BigDecimal parseReportAmount(String raw) {
        String value = raw.strip();
        if (value.isEmpty()) {
            return null;
        }
        if (!value.matches("[0-9]+|[0-9]{1,3}(?:[.,\\s][0-9]{3})+")) {
            throw new IllegalArgumentException(Localization.text(
                    "Số tiền phải là số nguyên không âm, có thể dùng dấu tách hàng nghìn."));
        }
        String digits = value.replaceAll("[.,\\s]", "");
        if (digits.length() > 10) {
            throw new IllegalArgumentException(Localization.text("Số tiền vượt quá giới hạn của hóa đơn."));
        }
        return new BigDecimal(digits);
    }

    static List<ModuleRow> salesReportOutput(SalesReport report, SalesReport.Totals totals) {
        List<ModuleRow> rows = new ArrayList<>();
        for (SalesReport.Row row : report.rows()) {
            String date = reportBucketLabel(report.grouping(), row.start());
            rows.add(salesReportDisplayRow(new UUID(0, row.start().toEpochDay()), date, row.totals()));
        }
        rows.add(salesReportDisplayRow(new UUID(0, Long.MAX_VALUE), Localization.text("Tổng cộng"), totals));
        return List.copyOf(rows);
    }

    private static String reportBucketLabel(SalesReport.Grouping grouping, LocalDate start) {
        return switch (grouping) {
            case DAILY -> start.toString();
            case MONTHLY -> YearMonth.from(start).toString();
            case YEARLY -> Integer.toString(start.getYear());
        };
    }

    private static List<ModuleRow> salesBreakdownOutput(List<SalesReport.Breakdown> breakdown,
            SalesReport.Totals totals) {
        List<ModuleRow> rows = new ArrayList<>();
        for (SalesReport.Breakdown item : breakdown) {
            rows.add(salesReportDisplayRow(new UUID(1, item.option().id()), item.option().label(), item.totals()));
        }
        rows.add(salesReportDisplayRow(new UUID(0, Long.MAX_VALUE), Localization.text("Tổng cộng"), totals));
        return List.copyOf(rows);
    }

    private static ModuleRow salesReportDisplayRow(UUID id, String period, SalesReport.Totals totals) {
        return new ModuleRow(id, List.of(period, Long.toString(totals.orderCount()),
                totals.revenue().toPlainString(), totals.discount().toPlainString(),
                totals.averageOrderValue().toPlainString()));
    }

    private static ModuleDefinition salesReportViewDefinition(ModuleDefinition module, String rowLabel) {
        List<String> columns = new ArrayList<>(module.columns());
        columns.set(0, Localization.text(rowLabel));
        return new ModuleDefinition(module.id(), module.title(), module.group(), module.description(),
                module.actionLabel(), List.copyOf(columns), module.formFields(), module.report(), module.staffAccessible());
    }

    static ModuleDefinition salesReportExportDefinition(ModuleDefinition module, SalesMoney money) {
        List<String> columns = new ArrayList<>(module.columns());
        for (int column = 2; column < columns.size(); column++) {
            columns.set(column, Localization.text(columns.get(column)) + " (" + money.currency() + ")");
        }
        return new ModuleDefinition(module.id(), module.title(), module.group(), module.description(),
                module.actionLabel(), List.copyOf(columns), module.formFields(), module.report(), module.staffAccessible());
    }

    static List<ModuleRow> salesReportExportRows(List<ModuleRow> rows, SalesMoney money) {
        return rows.stream().map(row -> {
            List<String> values = new ArrayList<>(row.values());
            for (int column = 2; column < values.size(); column++) {
                values.set(column, money.displayAmount(new BigDecimal(values.get(column)), 2).toPlainString());
            }
            return new ModuleRow(row.id(), values);
        }).toList();
    }

    private void updateSalesReportCharts(FlowPane charts, SalesReport report, SalesMoney money) {
        if (report.rows().isEmpty()) {
            charts.getChildren().setAll(salesReportEmptyChart());
            return;
        }
        SalesReport.Grouping grouping = report.grouping();
        List<SalesReport.Row> timeline = salesChartTimeline(report);
        DateTimeFormatter dayLabel = DateTimeFormatter.ofPattern("dd/MM");
        List<String> labels = timeline.stream()
                .map(row -> grouping == SalesReport.Grouping.DAILY
                        ? row.start().format(dayLabel) : reportBucketLabel(grouping, row.start()))
                .toList();
        List<Number> counts = timeline.stream()
                .<Number>map(row -> row.totals().orderCount()).toList();
        String interval = reportIntervalLabel(grouping);
        charts.getChildren().clear();
        if (money.available()) {
            List<Number> revenue = timeline.stream()
                    .<Number>map(row -> chartRevenue(money, row.totals().revenue())).toList();
            LineChart<String, Number> trend = lineChart(interval, chartRevenueLabel(money), labels,
                    seriesFromList("Doanh thu", revenue));
            trend.setCreateSymbols(labels.size() <= 36);
            formatSalesTrend(trend, labels);
            charts.getChildren().add(chartCard("Xu hướng doanh thu", trend));
        }
        AreaChart<String, Number> volume = areaChart(interval, "Số đơn", labels, seriesFromList("Số đơn", counts));
        volume.setCreateSymbols(labels.size() <= 36);
        formatSalesTrend(volume, labels);
        charts.getChildren().add(chartCard("Số lượng hóa đơn", volume));
    }

    private static void formatSalesTrend(XYChart<String, Number> chart, List<String> labels) {
        chart.setLegendVisible(false);
        chart.getXAxis().setTickLabelRotation(labels.size() > 12 ? -55 : 0);
    }

    private static String reportIntervalLabel(SalesReport.Grouping grouping) {
        return switch (grouping) {
            case DAILY -> "Ngày";
            case MONTHLY -> "Tháng";
            case YEARLY -> "Năm";
        };
    }

    private static List<SalesReport.Row> salesChartTimeline(SalesReport report) {
        if (report.endExclusive().getYear() - report.start().getYear() > 100) {
            return report.rows();
        }
        Map<LocalDate, SalesReport.Totals> byDate = new LinkedHashMap<>();
        report.rows().forEach(row -> byDate.put(row.start(), row.totals()));
        SalesReport.Grouping grouping = report.grouping();
        List<SalesReport.Row> timeline = new ArrayList<>();
        for (LocalDate date = grouping.bucketStart(report.start()); date.isBefore(report.endExclusive());
                date = grouping.nextBucket(date)) {
            timeline.add(new SalesReport.Row(date, byDate.getOrDefault(date, SalesReport.Totals.ZERO)));
        }
        return timeline;
    }

    private void updateSalesBreakdownChart(FlowPane charts, ReportView view,
            List<SalesReport.Breakdown> breakdown, SalesMoney money) {
        if (breakdown.isEmpty()) {
            charts.getChildren().setAll(salesReportEmptyChart());
            return;
        }
        VBox card = view == ReportView.CATEGORIES
                ? salesCategoryShare(breakdown, money) : salesRevenueRanking(view, breakdown, money);
        card.setPrefWidth(650);
        charts.getChildren().setAll(card);
    }

    private VBox salesRevenueRanking(ReportView view, List<SalesReport.Breakdown> breakdown, SalesMoney money) {
        NumberAxis amount = new NumberAxis();
        amount.setLabel(money.available() ? chartRevenueLabel(money) : Localization.text("Số đơn"));
        CategoryAxis category = new CategoryAxis();
        BarChart<Number, String> chart = new BarChart<>(amount, category);
        chart.setAnimated(false);
        chart.setLegendVisible(false);
        chart.setCategoryGap(10);
        Comparator<SalesReport.Breakdown> metric = money.available()
                ? Comparator.comparing(row -> row.totals().revenue())
                : Comparator.comparingLong(row -> row.totals().orderCount());
        List<SalesReport.Breakdown> ranking = breakdown.stream().sorted(metric.reversed()).limit(8).toList();
        XYChart.Series<Number, String> series = new XYChart.Series<>();
        for (SalesReport.Breakdown row : ranking.reversed()) {
            String label = row.option().label();
            Number value = money.available() ? chartRevenue(money, row.totals().revenue()) : row.totals().orderCount();
            XYChart.Data<Number, String> data = new XYChart.Data<>(value, label);
            String detail = money.available() ? money.format(row.totals().revenue(), 2)
                    : Long.toString(row.totals().orderCount());
            data.nodeProperty().addListener((observable, previous, node) ->
                    Tooltip.install(node, new Tooltip(label + " · " + detail)));
            series.getData().add(data);
        }
        chart.getData().add(series);
        String title = money.available() ? "Doanh thu theo" : "Số đơn theo";
        VBox card = chartCard(Localization.text(title) + " · " + Localization.text(view.label), chart);
        if (breakdown.size() > ranking.size()) {
            Label limit = new Label(Localization.text("Biểu đồ hiển thị 8 mục đứng đầu. Bảng bên dưới có đầy đủ các mục."));
            limit.setWrapText(true);
            card.getChildren().add(limit);
        }
        return card;
    }

    private VBox salesCategoryShare(List<SalesReport.Breakdown> breakdown, SalesMoney money) {
        List<SalesReport.Breakdown> positive = breakdown.stream()
                .filter(row -> row.totals().revenue().signum() > 0)
                .sorted(Comparator.comparing((SalesReport.Breakdown row) -> row.totals().revenue()).reversed())
                .toList();
        if (positive.isEmpty()) {
            return new VBox(new Label(Localization.text("Không có doanh thu để tính tỷ trọng.")));
        }
        BigDecimal total = positive.stream().map(row -> row.totals().revenue()).reduce(BigDecimal.ZERO, BigDecimal::add);
        PieChart chart = new PieChart();
        chart.setLabelsVisible(false);
        chart.setAccessibleText(Localization.text("Tỷ trọng doanh thu theo danh mục"));
        int shown = Math.min(7, positive.size());
        for (SalesReport.Breakdown item : positive.subList(0, shown)) {
            addSalesShare(chart, item.option().label(), item.totals().revenue(), total, money);
        }
        if (shown < positive.size()) {
            BigDecimal others = positive.subList(shown, positive.size()).stream()
                    .map(row -> row.totals().revenue()).reduce(BigDecimal.ZERO, BigDecimal::add);
            addSalesShare(chart, Localization.text("Các danh mục còn lại"), others, total, money);
        }
        return chartCard("Tỷ trọng doanh thu theo danh mục", chart);
    }

    private static void addSalesShare(PieChart chart, String label, BigDecimal value, BigDecimal total, SalesMoney money) {
        NumberFormat formatter = NumberFormat.getPercentInstance(money.english() ? Locale.US : Locale.forLanguageTag("vi-VN"));
        formatter.setMaximumFractionDigits(1);
        String share = formatter.format(value.divide(total, 8, RoundingMode.HALF_UP));
        String legend = label + " · " + share;
        String detail = money.available() ? legend + " · " + money.format(value, 2) : legend;
        PieChart.Data slice = new PieChart.Data(legend, value.doubleValue());
        slice.nodeProperty().addListener((observable, previous, node) -> Tooltip.install(node, new Tooltip(detail)));
        chart.getData().add(slice);
    }

    private static Label salesReportEmptyChart() {
        return new Label(Localization.text("Không có đơn hoàn tất trong phạm vi đã chọn."));
    }

    private static String chartRevenueLabel(SalesMoney money) {
        String currency = money.english() ? money.currency() : "triệu " + money.currency();
        return Localization.text("Doanh thu") + " (" + currency + ")";
    }

    private static BigDecimal chartRevenue(SalesMoney money, BigDecimal value) {
        return money.english() ? money.displayAmount(value, 4) : value.movePointLeft(6);
    }

    private void printSalesReport(
            ModuleDefinition module, String dateRange, List<ModuleRow> rows,
            SalesMoney money, javafx.stage.Window owner) {
        String title = Localization.text("In báo cáo");
        PrinterJob job = PrinterJob.createPrinterJob();
        if (job == null) {
            showInformation(title, Localization.text("Không tìm thấy máy in."));
            return;
        }
        if (!job.showPrintDialog(owner)) {
            job.cancelJob();
            return;
        }
        try {
            var layout = job.getJobSettings().getPageLayout();
            int perPage = Math.max(1, (int) ((layout.getPrintableHeight() - 130) / 22));
            int pageCount = (rows.size() + perPage - 1) / perPage;
            for (int index = 0; index < pageCount; index++) {
                int start = index * perPage;
                List<ModuleRow> pageRows = rows.subList(start, Math.min(start + perPage, rows.size()));
                GridPane printedTable = new GridPane();
                for (double width : new double[] { 32, 12, 18, 18, 20 }) {
                    ColumnConstraints column = new ColumnConstraints();
                    column.setPercentWidth(width);
                    printedTable.getColumnConstraints().add(column);
                }
                addPrintedReportRow(printedTable, 0, module.columns(), true);
                for (int row = 0; row < pageRows.size(); row++) {
                    List<String> values = new ArrayList<>(pageRows.get(row).values());
                    for (int column = 2; column < values.size(); column++) {
                        values.set(column, money.format(new BigDecimal(values.get(column)), 2));
                    }
                    addPrintedReportRow(printedTable, row + 1, values, start + row == rows.size() - 1);
                }
                Label heading = new Label(module.title());
                heading.setStyle("-fx-font-size: 16pt; -fx-font-weight: bold;");
                Label printedFilters = new Label(dateRange);
                printedFilters.setWrapText(true);
                Label pageNumber = new Label(Localization.text("Trang") + " " + (index + 1) + "/" + pageCount);
                VBox printedPage = new VBox(8, heading, printedFilters, printedTable, pageNumber);
                new Scene(printedPage, layout.getPrintableWidth(), layout.getPrintableHeight());
                printedPage.applyCss();
                printedPage.layout();
                if (!job.printPage(printedPage)) {
                    job.cancelJob();
                    showInformation(title, Localization.text("Không thể in báo cáo."));
                    return;
                }
            }
            if (!job.endJob()) {
                showInformation(title, Localization.text("Không thể in báo cáo."));
            }
        } catch (RuntimeException exception) {
            job.cancelJob();
            showInformation(title, Localization.text("Không thể in báo cáo."));
        }
    }

    private void addPrintedReportRow(GridPane table, int row, List<String> values, boolean bold) {
        table.getRowConstraints().add(new RowConstraints(22));
        for (int column = 0; column < values.size(); column++) {
            Label cell = new Label(values.get(column));
            cell.setStyle(bold ? "-fx-font-size: 9pt; -fx-font-weight: bold;" : "-fx-font-size: 9pt;");
            table.add(cell, column, row);
        }
    }

    private FlowPane createFilters(
            ModuleDefinition module,
            List<Node> filterInputs,
            FilteredList<ModuleRow> rows,
            TextField search) {
        FlowPane filters = new FlowPane(12, 8);
        filters.setAlignment(Pos.CENTER_LEFT);
        filters.getStyleClass().add("filter-bar");
        for (int index = 0; index < Math.min(module.formFields().size(), 2); index++) {
            TextField filter = new TextField();
            filter.setPromptText(module.formFields().get(index));
            filter.getStyleClass().add("filter-input");
            filterInputs.add(filter);
            filters.getChildren().add(filter);
        }
        Button applyButton = new Button(Localization.text("Áp dụng"));
        applyButton.getStyleClass().add("button-secondary");
        applyButton.setOnAction(event -> applyFilters(rows, search, filterInputs));
        filters.getChildren().add(applyButton);
        return filters;
    }

    private SupplierCoverageFilters createSupplierCoverageFilters() {
        LocalDate today = LocalDate.now();
        ComboBox<SupplierCoveragePeriod> period = new ComboBox<>(
                FXCollections.observableArrayList(SupplierCoveragePeriod.values()));
        period.setValue(SupplierCoveragePeriod.MONTH);
        period.setMaxWidth(Double.MAX_VALUE);
        period.setConverter(new StringConverter<>() {
            @Override
            public String toString(SupplierCoveragePeriod value) {
                if (value == null) {
                    return "";
                }
                return Localization.text(switch (value) {
                    case MONTH -> "Tháng";
                    case QUARTER -> "Quý";
                    case YEAR -> "Năm";
                });
            }

            @Override
            public SupplierCoveragePeriod fromString(String value) {
                return java.util.Arrays.stream(SupplierCoveragePeriod.values())
                        .filter(candidate -> toString(candidate).equals(value))
                        .findFirst()
                        .orElseThrow(() -> new IllegalArgumentException("Invalid coverage period."));
            }
        });
        DatePicker from = new DatePicker(today.withDayOfYear(1));
        from.setPromptText(Localization.text("Từ ngày"));
        DatePicker to = new DatePicker(today);
        to.setPromptText(Localization.text("Đến ngày"));
        from.setMaxWidth(Double.MAX_VALUE);
        to.setMaxWidth(Double.MAX_VALUE);

        GridPane fieldsGrid = new GridPane();
        fieldsGrid.setHgap(12);
        fieldsGrid.setVgap(10);
        ColumnConstraints periodColumn = new ColumnConstraints();
        periodColumn.setPercentWidth(28);
        periodColumn.setHgrow(Priority.ALWAYS);
        ColumnConstraints rangeColumn = new ColumnConstraints();
        rangeColumn.setPercentWidth(72);
        rangeColumn.setHgrow(Priority.ALWAYS);
        fieldsGrid.getColumnConstraints().addAll(periodColumn, rangeColumn);
        VBox periodField = new VBox(5, new Label(Localization.text("Gộp theo")), period);
        HBox dateRange = new HBox(10, from, to);
        HBox.setHgrow(from, Priority.ALWAYS);
        HBox.setHgrow(to, Priority.ALWAYS);
        VBox dateField = new VBox(5, new Label(Localization.text("Khoảng ngày")), dateRange);
        fieldsGrid.add(periodField, 0, 0);
        fieldsGrid.add(dateField, 1, 0);
        GridPane.setHgrow(periodField, Priority.ALWAYS);
        GridPane.setHgrow(dateField, Priority.ALWAYS);
        Button applyButton = new Button(Localization.text("Áp dụng"));
        applyButton.getStyleClass().add("button-secondary");
        HBox actions = new HBox(applyButton);
        actions.setAlignment(Pos.CENTER_RIGHT);

        VBox container = new VBox(10, fieldsGrid, actions);
        container.setMaxWidth(Double.MAX_VALUE);
        container.getStyleClass().add("filter-bar");
        return new SupplierCoverageFilters(container, period, from, to, applyButton);
    }

    private ProductFilters createProductFilters(ModuleDefinition module, List<ModuleRow> products) {
        GridPane container = new GridPane();
        container.setHgap(10);
        container.setVgap(8);
        container.setMaxWidth(Double.MAX_VALUE);
        container.getStyleClass().add("filter-bar");
        for (int index = 0; index < 5; index++) {
            ColumnConstraints column = new ColumnConstraints();
            column.setPercentWidth(20);
            column.setHgrow(Priority.ALWAYS);
            column.setFillWidth(true);
            container.getColumnConstraints().add(column);
        }

        List<Integer> columnIndexes = new ArrayList<>();
        List<Node> fields = new ArrayList<>();
        Map<Integer, SearchableChoiceField> selectors = new LinkedHashMap<>();
        TextField minimumPrice = null;
        TextField maximumPrice = null;
        for (int index = 0; index < module.columns().size(); index++) {
            if (index == 5) {
                minimumPrice = createPriceFilterField("Giá bán từ (USD)");
                maximumPrice = createPriceFilterField("Giá bán đến (USD)");
                HBox priceRange = new HBox(8,
                        minimumPrice, new Label("–"), maximumPrice);
                priceRange.setAlignment(Pos.CENTER_LEFT);
                container.add(priceRange, 0, 1);
                continue;
            }
            if (index == 9) {
                continue;
            }
            if (index == 10 || index == 11) {
                continue;
            }
            Node field;
            if (index == 6 || index == 7) {
                field = new ProductRadioFilter(
                        productFilterFieldLabel(index), productFilterOptions(index, products));
            } else if (List.of(2, 3, 4, 8).contains(index)) {
                SearchableChoiceField selector = createProductChoiceFilter(index, products);
                selectors.put(index, selector);
                field = selector;
            } else {
                field = createProductFilterField(module.columns().get(index));
            }
            fields.add(field);
            columnIndexes.add(index);
            int row = index < 5 ? 0 : 1;
            int column = index < 5 ? index : index - 5;
            container.add(field, column, row);
            GridPane.setHgrow(field, Priority.ALWAYS);
        }

        return new ProductFilters(container, List.copyOf(columnIndexes), List.copyOf(fields), Map.copyOf(selectors),
                minimumPrice, maximumPrice);
    }

    private SearchableChoiceField createProductChoiceFilter(
            int columnIndex, List<ModuleRow> products) {
        SearchableChoiceField filter = new SearchableChoiceField(
                productFilterOptions(columnIndex, products), "", productFilterFieldLabel(columnIndex), true);
        filter.setMinWidth(90);
        filter.setPrefWidth(140);
        filter.setMaxWidth(Double.MAX_VALUE);
        return filter;
    }

    private String productFilterFieldLabel(int columnIndex) {
        return Localization.text(switch (columnIndex) {
            case 2 -> "Danh mục";
            case 3 -> "Dạng bào chế";
            case 4 -> "Đơn vị";
            case 6 -> "Kê đơn";
            case 7 -> "Trạng thái";
            case 8 -> "Nhà cung cấp";
            default -> throw new IllegalArgumentException("Unsupported product filter column: " + columnIndex);
        });
    }

    private List<String> productFilterOptions(int columnIndex, List<ModuleRow> products) {
        List<String> values = switch (columnIndex) {
            case 6 -> List.of("Yes", "No");
            case 7 -> List.of("ACTIVE", "INACTIVE");
            default -> products.stream()
                    .filter(row -> row.values().size() > columnIndex)
                    .map(row -> row.values().get(columnIndex))
                    .filter(value -> !value.isBlank())
                    .distinct()
                    .sorted(String.CASE_INSENSITIVE_ORDER)
                    .toList();
        };
        return List.copyOf(values);
    }

    private void refreshProductFilterOptions(ProductFilters filters, List<ModuleRow> products) {
        filters.selectors().forEach((columnIndex, selector) ->
                selector.setOptions(productFilterOptions(columnIndex, products)));
    }

    private TextField createProductFilterField(String prompt) {
        TextField field = new TextField();
        field.setPromptText(Localization.text(prompt));
        field.setMinWidth(90);
        field.setPrefWidth(140);
        field.getStyleClass().add("filter-input");
        return field;
    }

    private TextField createPriceFilterField(String prompt) {
        TextField field = new TextField();
        field.setPromptText(Localization.text(prompt));
        field.setMinWidth(40);
        field.setPrefWidth(100);
        field.getStyleClass().add("filter-input");
        field.setTextFormatter(new TextFormatter<String>(change ->
                change.getControlNewText().matches("[\\d.,]{0,20}") ? change : null));
        return field;
    }

    private void applyProductFilters(
            FilteredList<ModuleRow> rows,
            TextField search,
            ProductFilters filters) {
        BigDecimal minimumPrice = parseProductPriceBound(filters.minimumPrice().getText());
        BigDecimal maximumPrice = parseProductPriceBound(filters.maximumPrice().getText());
        if (minimumPrice != null) {
            minimumPrice = exchangeRateService.convertUsdToVnd(minimumPrice);
        }
        if (maximumPrice != null) {
            maximumPrice = exchangeRateService.convertUsdToVnd(maximumPrice);
        }

        List<String> columnQueries = new ArrayList<>(Collections.nCopies(12, ""));
        for (int index = 0; index < filters.fields().size(); index++) {
            int columnIndex = filters.columnIndexes().get(index);
            String value = productFilterValue(filters.fields().get(index));
            columnQueries.set(columnIndex, value);
        }
        BigDecimal capturedMinimumPrice = minimumPrice;
        BigDecimal capturedMaximumPrice = maximumPrice;
        rows.setPredicate(row -> matchesProductFilters(
                row, search.getText(), columnQueries, capturedMinimumPrice, capturedMaximumPrice));
    }

    private String productFilterValue(Node field) {
        if (field instanceof SearchableChoiceField choiceField) {
            return choiceField.value();
        }
        if (field instanceof ProductRadioFilter radioFilter) {
            return radioFilter.value();
        }
        return inputValue(field);
    }

    static BigDecimal parseProductPriceBound(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        String normalized = value.replaceAll("\\s+", "");
        if (normalized.matches("\\d+(?:[.,]\\d{0,2})?")) {
            normalized = normalized.replace(',', '.');
        } else if (normalized.matches("\\d{1,3}(?:\\.\\d{3})+(?:,\\d{1,2})?")) {
            normalized = normalized.replace(".", "").replace(',', '.');
        } else if (normalized.matches("\\d{1,3}(?:,\\d{3})+(?:\\.\\d{1,2})?")) {
            normalized = normalized.replace(",", "");
        } else {
            return null;
        }
        return new BigDecimal(normalized);
    }

    static boolean matchesProductFilters(
            ModuleRow row,
            String searchQuery,
            List<String> columnQueries,
            BigDecimal minimumPrice,
            BigDecimal maximumPrice) {
        List<String> values = row.values();
        if (values.size() != 12 || columnQueries.size() != 12) {
            throw new IllegalArgumentException("Product filters require 12 product columns.");
        }

        String searchableRow = values.subList(0, 10).stream()
                .map(value -> normalizeProductSearch(value + " " + Localization.text(value)))
                .reduce("", (left, right) -> left + " " + right)
                .trim();
        if (!normalizeProductSearch(searchQuery).isBlank()
                && !searchableRow.contains(normalizeProductSearch(searchQuery))) {
            return false;
        }
        for (int index = 0; index < columnQueries.size(); index++) {
            String rawQuery = columnQueries.get(index);
            String query = normalizeProductSearch(rawQuery);
            if (query.isBlank()) {
                continue;
            }
            if (index == 6 || index == 7) {
                if (!normalizeProductFilterValue(index, rawQuery)
                        .equals(normalizeProductFilterValue(index, values.get(index)))) {
                    return false;
                }
                continue;
            }
            String cellValue = normalizeProductSearch(values.get(index) + " " + Localization.text(values.get(index))
                    + " " + Localization.productText(values.get(index)));
            if (!cellValue.contains(query)) {
                return false;
            }
        }

        BigDecimal price = new BigDecimal(values.get(5));
        return (minimumPrice == null || price.compareTo(minimumPrice) >= 0)
                && (maximumPrice == null || price.compareTo(maximumPrice) <= 0);
    }

    private static String normalizeProductFilterValue(int columnIndex, String value) {
        String normalized = normalizeProductSearch(value);
        if (columnIndex == 6) {
            return switch (normalized) {
                case "yes", "true", "co" -> "yes";
                case "no", "false", "khong" -> "no";
                default -> normalized;
            };
        }
        if (columnIndex == 7) {
            return switch (normalized) {
                case "active", "dang hoat dong" -> "active";
                case "inactive", "ngung hoat dong" -> "inactive";
                default -> normalized;
            };
        }
        return normalized;
    }

    static String normalizeProductSearch(String value) {
        String decomposed = Normalizer.normalize(
                value == null ? "" : value.toLowerCase(Locale.ROOT).replace('đ', 'd'),
                Normalizer.Form.NFD);
        return INVOICE_ACCENTS.matcher(decomposed).replaceAll("").trim();
    }

    private InventoryFilters createInventoryFilters() {
        DatePicker movementFrom = new DatePicker();
        movementFrom.setPromptText(Localization.text("Biến động từ ngày"));
        DatePicker movementTo = new DatePicker();
        movementTo.setPromptText(Localization.text("Đến ngày"));

        ComboBox<String> movementType = new ComboBox<>(FXCollections.observableArrayList(
                "ALL", "RECEIPT", "SALE", "ADJUSTMENT", "DAMAGED", "EXPIRED"));
        movementType.getSelectionModel().selectFirst();
        movementType.setConverter(new StringConverter<>() {
            @Override
            public String toString(String value) {
                return switch (value == null ? "ALL" : value) {
                    case "RECEIPT" -> Localization.text("Nhập hàng");
                    case "SALE" -> Localization.text("Bán hàng");
                    case "ADJUSTMENT" -> Localization.text("Điều chỉnh");
                    case "DAMAGED" -> Localization.text("Hư hỏng");
                    case "EXPIRED" -> Localization.text("Hết hạn");
                    default -> Localization.text("Tất cả biến động");
                };
            }

            @Override
            public String fromString(String value) {
                return value;
            }
        });

        ComboBox<String> expiryStatus = new ComboBox<>(FXCollections.observableArrayList(
                "ALL", "VALID", "EXPIRING", "EXPIRED", "NO_DATE"));
        expiryStatus.getSelectionModel().selectFirst();
        expiryStatus.setConverter(new StringConverter<>() {
            @Override
            public String toString(String value) {
                return switch (value == null ? "ALL" : value) {
                    case "VALID" -> Localization.text("Còn hạn trên 30 ngày");
                    case "EXPIRING" -> Localization.text("Sắp hết hạn trong 30 ngày");
                    case "EXPIRED" -> Localization.text("Đã hết hạn");
                    case "NO_DATE" -> Localization.text("Chưa có hạn sử dụng");
                    default -> Localization.text("Tất cả hạn sử dụng");
                };
            }

            @Override
            public String fromString(String value) {
                return value;
            }
        });

        ComboBox<String> location = new ComboBox<>();
        location.getItems().add("ALL");
        featureServices.inventoryWorkflowService().findLocations().stream()
                .map(InventoryWorkflowDAO.LocationOption::toString)
                .forEach(location.getItems()::add);
        location.getSelectionModel().selectFirst();
        location.setConverter(new StringConverter<>() {
            @Override
            public String toString(String value) {
                return "ALL".equals(value) ? Localization.text("Tất cả vị trí")
                        : value == null ? "" : value;
            }

            @Override
            public String fromString(String value) {
                return value;
            }
        });

        Button applyButton = new Button(Localization.text("Áp dụng bộ lọc"));
        applyButton.getStyleClass().add("button-secondary");
        FlowPane filters = new FlowPane(10, 8,
                movementFrom, movementTo, movementType, expiryStatus, location, applyButton);
        filters.setAlignment(Pos.CENTER_LEFT);
        filters.getStyleClass().add("filter-bar");
        return new InventoryFilters(
                new VBox(filters), movementFrom, movementTo, movementType, expiryStatus, location, applyButton);
    }

    private void applyInventoryFilters(
            FilteredList<ModuleRow> rows, TextField search, InventoryFilters filters) {
        String query = normalize(search.getText());
        LocalDate movementFrom = filters.movementFrom().getValue();
        LocalDate movementTo = filters.movementTo().getValue();
        if (movementFrom != null && movementTo != null && movementFrom.isAfter(movementTo)) {
            showInformation(
                    Localization.text("Bộ lọc"),
                    Localization.text("Ngày bắt đầu không được sau ngày kết thúc."));
            return;
        }
        String movementType = filters.movementType().getValue();
        String expiryStatus = filters.expiryStatus().getValue();
        String location = filters.location().getValue();
        LocalDate today = LocalDate.now();
        rows.setPredicate(row -> {
            List<String> values = row.values();
            return matchesInventoryRow(
                    values, query, movementFrom, movementTo, movementType, expiryStatus, location, today);
        });
    }

    static boolean matchesInventoryRow(
            List<String> values,
            String query,
            LocalDate movementFrom,
            LocalDate movementTo,
            String movementType,
            String expiryStatus,
            String location,
            LocalDate today) {
        if (values == null || values.size() < 7) {
            return false;
        }
        String searchableText = String.join(" ", values);
        searchableText += " " + Localization.movementTypeText(values.get(2));
        String searchable = normalize(searchableText);
        String normalizedQuery = normalize(query);
        if (!normalizedQuery.isBlank() && !searchable.contains(normalizedQuery)) {
            return false;
        }

        LocalDate movementDate = parseDatePrefix(values.get(0));
        if (movementDate != null
                && ((movementFrom != null && movementDate.isBefore(movementFrom))
                || (movementTo != null && movementDate.isAfter(movementTo)))) {
            return false;
        }
        if (movementType != null && !"ALL".equals(movementType)
                && !matchesMovementType(movementType, values.get(2))) {
            return false;
        }
        if (location != null && !"ALL".equals(location)
                && !normalize(location).equals(normalize(values.get(6)))) {
            return false;
        }

        LocalDate expiryDate = parseInventoryExpiry(values.get(5));
        return switch (expiryStatus == null ? "ALL" : expiryStatus) {
            case "VALID" -> expiryDate != null && expiryDate.isAfter(today.plusDays(30));
            case "EXPIRING" -> expiryDate != null && expiryDate.isAfter(today)
                    && !expiryDate.isAfter(today.plusDays(30));
            case "EXPIRED" -> expiryDate != null && !expiryDate.isAfter(today);
            case "NO_DATE" -> expiryDate == null;
            default -> true;
        };
    }

    private static LocalDate parseDatePrefix(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        String date = value.substring(0, Math.min(10, value.length()));
        try {
            return LocalDate.parse(date);
        } catch (java.time.format.DateTimeParseException ignored) {
            try {
                return LocalDate.parse(date,
                        java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy"));
            } catch (java.time.format.DateTimeParseException invalidFormat) {
                return null;
            }
        }
    }

    private static LocalDate parseInventoryExpiry(String value) {
        if (value == null || value.isBlank()
                || "—".equals(value.trim()) || "-".equals(value.trim())) {
            return null;
        }
        return parseDatePrefix(value);
    }

    private LocalDate parseInventoryDate(String value) {
        String date = value.substring(0, Math.min(10, value.length()));
        try {
            return LocalDate.parse(date);
        } catch (java.time.format.DateTimeParseException ignored) {
            return LocalDate.parse(date, java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy"));
        }
    }

    private void exportReport(
            ModuleDefinition module, List<ModuleRow> rows, javafx.stage.Window owner) {
        exportReport(module, rows, owner, module.id() + "-" + LocalDate.now() + ".csv");
    }

    private void exportReport(
            ModuleDefinition module, List<ModuleRow> rows, javafx.stage.Window owner, String fileName) {
        FileChooser chooser = new FileChooser();
        chooser.setTitle(Localization.text("Xuất báo cáo"));
        chooser.setInitialFileName(fileName);
        chooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter(Localization.text("CSV"), "*.csv"));
        java.io.File selectedFile = chooser.showSaveDialog(owner);
        if (selectedFile == null) {
            return;
        }
        Path file = selectedFile.toPath();
        if (file == null) {
            return;
        }
        if (!file.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".csv")) {
            file = file.resolveSibling(file.getFileName() + ".csv");
        }
        try {
            writeCsvReport(file, module, List.copyOf(rows));
            showInformation(Localization.text("Xuất báo cáo"),
                    Localization.text("Đã xuất báo cáo thành công.") + "\n" + file);
        } catch (IOException exception) {
            showInformation(Localization.text("Xuất báo cáo"),
                    Localization.text("Không thể xuất báo cáo.") + "\n" + exception.getMessage());
        }
    }

    private static List<ModuleRow> catalogReportExportRows(String moduleId, List<ModuleRow> rows) {
        boolean categoryTrend = "UC-10".equals(moduleId);
        boolean english = Localization.isEnglish();
        return rows.stream()
                .map(row -> {
                    if (row.values().size() != 5) {
                        throw new IllegalArgumentException(moduleId + " report rows must have five columns.");
                    }
                    if (!english) {
                        return row;
                    }
                    List<String> values = new ArrayList<>(row.values());
                    if (categoryTrend) {
                        values.set(1, Localization.categoryNameText(values.get(1)));
                        values.set(2, categoryTrendCountsInEnglish(values.get(2)));
                    }
                    values.set(3, values.get(3).replace(',', '.'));
                    values.set(4, Localization.text(values.get(4)));
                    return new ModuleRow(row.id(), values);
                })
                .toList();
    }

    private static String categoryTrendCountsInEnglish(String value) {
        var counts = CATEGORY_TREND_COUNTS.matcher(value);
        if (!counts.matches()) {
            return value;
        }
        String items = counts.group(1);
        String forms = counts.group(2);
        String suppliers = counts.group(3);
        return "%s item%s (%s form%s / %s supplier%s)".formatted(
                items, items.equals("1") ? "" : "s",
                forms, forms.equals("1") ? "" : "s",
                suppliers, suppliers.equals("1") ? "" : "s");
    }

    static void writeCsvReport(Path file, ModuleDefinition module, List<ModuleRow> rows)
            throws IOException {
        List<ModuleRow> exportRows = switch (module.id()) {
            case "UC-10", "UC-11" -> catalogReportExportRows(module.id(), rows);
            case "UC-05", "UC-06", "UC-15" -> Localization.isEnglish()
                    ? rows.stream().map(row -> new ModuleRow(row.id(),
                            java.util.stream.IntStream.range(0, row.values().size())
                                    .mapToObj(index -> reportCellText(module.id(), index, row.values().get(index)))
                                    .toList())).toList()
                    : rows;
            default -> rows;
        };
        try (BufferedWriter writer = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
            writer.write("\uFEFF");
            writer.write(module.columns().stream().map(PageRenderer::csvValue).toList()
                    .stream().collect(java.util.stream.Collectors.joining(",")));
            writer.newLine();
            for (ModuleRow row : exportRows) {
                writer.write(row.values().stream()
                        .map(PageRenderer::csvValue)
                        .collect(java.util.stream.Collectors.joining(",")));
                writer.newLine();
            }
        }
    }

    private static String csvValue(String value) {
        String safe = value == null ? "" : value;
        if (safe.indexOf(',') >= 0 || safe.indexOf('"') >= 0
                || safe.indexOf('\n') >= 0 || safe.indexOf('\r') >= 0) {
            return "\"" + safe.replace("\"", "\"\"") + "\"";
        }
        return safe;
    }

    private static boolean matchesMovementType(String selectedType, String displayedType) {
        return switch (selectedType) {
            case "RECEIPT" -> displayedType.equals("RECEIPT")
                    || displayedType.equals("Nhập hàng") || displayedType.equals("Goods Receipt");
            case "SALE" -> displayedType.equals("SALE")
                    || displayedType.equals("Bán hàng") || displayedType.equals("Sale");
            case "ADJUSTMENT" -> displayedType.equals("ADJUSTMENT")
                    || displayedType.equals("Điều chỉnh") || displayedType.equals("Adjustment");
            case "DAMAGED" -> displayedType.equals("DAMAGED")
                    || displayedType.equals("Hư hỏng") || displayedType.equals("Damaged");
            case "EXPIRED" -> displayedType.equals("EXPIRED")
                    || displayedType.equals("Hết hạn") || displayedType.equals("Expired");
            default -> true;
        };
    }

    private PromotionFilters createPromotionFilters() {
        TextField code = new TextField();
        code.setPromptText(Localization.text("Mã chương trình"));
        TextField name = new TextField();
        name.setPromptText(Localization.text("Tên chương trình"));
        ComboBox<String> status = new ComboBox<>();
        status.getItems().add(Localization.text("Tất cả trạng thái"));
        for (PromotionStatus state : PromotionStatus.values()) {
            status.getItems().add(Localization.text(state.label()));
        }
        status.getSelectionModel().selectFirst();
        DatePicker accrualStartFrom = new DatePicker();
        accrualStartFrom.setPromptText(Localization.text("Ngày bắt đầu từ"));
        DatePicker redemptionEndTo = new DatePicker();
        redemptionEndTo.setPromptText(Localization.text("Ngày kết thúc đến"));
        Button applyButton = new Button(Localization.text("Áp dụng bộ lọc"));
        applyButton.getStyleClass().add("button-secondary");

        FlowPane textFields = new FlowPane(10, 8, code, name, status);
        FlowPane datesAndApply = new FlowPane(10, 8, accrualStartFrom, redemptionEndTo, applyButton);
        textFields.setAlignment(Pos.CENTER_LEFT);
        datesAndApply.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(code, Priority.ALWAYS);
        HBox.setHgrow(name, Priority.ALWAYS);
        VBox filters = new VBox(10, textFields, datesAndApply);
        filters.getStyleClass().add("filter-bar");
        return new PromotionFilters(
                filters, code, name, status, accrualStartFrom, redemptionEndTo, applyButton);
    }

    private CustomerFilters createCustomerFilters() {
        ComboBox<String> status = new ComboBox<>();
        status.getItems().addAll(
                Localization.text("Tất cả trạng thái"),
                Localization.text("Đang hoạt động"),
                Localization.text("Hạn chế bán"),
                Localization.text("Đã lưu trữ"));
        status.getSelectionModel().selectFirst();
        Button applyButton = new Button(Localization.text("Áp dụng bộ lọc"));
        applyButton.getStyleClass().add("button-secondary");
        FlowPane filters = new FlowPane(10, 8, status, applyButton);
        filters.setAlignment(Pos.CENTER_LEFT);
        filters.getStyleClass().add("filter-bar");
        return new CustomerFilters(new VBox(filters), status, applyButton);
    }

    private void applyCustomerFilters(
            FilteredList<ModuleRow> rows, TextField search, CustomerFilters filters) {
        String query = normalize(search.getText());
        String phoneQuery = normalize(search.getText() == null
                ? "" : search.getText().replaceAll("[\\s().-]", ""));
        int selectedStatus = filters.status().getSelectionModel().getSelectedIndex();
        rows.setPredicate(row -> {
            String searchableText = normalize(String.join(" ", row.values()));
            String customerPhone = row.values().get(2).replaceAll("[\\s().-]", "");
            if (!searchableText.contains(query) && !customerPhone.contains(phoneQuery)) {
                return false;
            }
            String status = row.values().get(6);
            return switch (selectedStatus) {
                case 1 -> "ACTIVE".equals(status);
                case 2 -> "BLOCKED".equals(status) || "ARCHIVED_BLOCKED".equals(status);
                case 3 -> "ARCHIVED".equals(status) || "ARCHIVED_BLOCKED".equals(status);
                default -> true;
            };
        });
    }

    private void applyPromotionFilters(
            FilteredList<ModuleRow> rows, TextField search, PromotionFilters filters) {
        String query = normalize(search.getText());
        String code = normalize(filters.code().getText());
        String name = normalize(filters.name().getText());
        int statusIndex = filters.status().getSelectionModel().getSelectedIndex();
        PromotionStatus status = statusIndex > 0 ? PromotionStatus.values()[statusIndex - 1] : null;
        LocalDate accrualStartFrom = filters.accrualStartFrom().getValue();
        LocalDate redemptionEndTo = filters.redemptionEndTo().getValue();
        rows.setPredicate(row -> {
            List<String> values = row.values();
            PromotionStatus current = PromotionStatus.at(row, VietnamDate.today());
            String searchable = values.subList(0, 9).stream()
                    .map(Localization::text)
                    .map(PageRenderer::normalize)
                    .collect(java.util.stream.Collectors.joining(" "))
                    + " " + normalize(Localization.text(current.label()));
            boolean searchMatches = query.isBlank() || searchable.contains(query);
            boolean codeMatches = code.isBlank()
                    || values.get(0).toLowerCase(Locale.ROOT).contains(code);
            boolean nameMatches = name.isBlank()
                    || values.get(1).toLowerCase(Locale.ROOT).contains(name);
            boolean statusMatches = status == null || current == status;
            boolean startMatches = accrualStartFrom == null
                    || !LocalDate.parse(values.get(3)).isBefore(accrualStartFrom);
            boolean endMatches = redemptionEndTo == null
                    || !LocalDate.parse(values.get(6)).isAfter(redemptionEndTo);
            return searchMatches && codeMatches && nameMatches
                    && statusMatches && startMatches && endMatches;
        });
    }

    private static String normalize(String value) {
        return value == null ? "" : value.trim().toLowerCase(Locale.ROOT);
    }

    private Node createExchangeRateInformation() {
        VBox information = new VBox(5);
        information.getStyleClass().add("helper-text");
        Label note = new Label(Localization.text(
                "Tỷ giá tham chiếu USD/VNĐ được cập nhật mỗi ngày khi đăng nhập."));
        note.setWrapText(true);
        Hyperlink attribution = new Hyperlink(Localization.text("Rates By Exchange Rate API"));
        attribution.setOnAction(event -> {
            try {
                if (!Desktop.isDesktopSupported()) {
                    throw new UnsupportedOperationException("Desktop browsing is unavailable.");
                }
                Desktop.getDesktop().browse(URI.create("https://www.exchangerate-api.com/"));
            } catch (IOException | UnsupportedOperationException | SecurityException exception) {
                showInformation(
                        Localization.text("Tỷ giá USD/VNĐ"),
                        Localization.text("Không thể mở liên kết tỷ giá.")
                                + " " + exception.getMessage());
            }
        });
        information.getChildren().addAll(note, attribution);
        return information;
    }

    private String formatPromotionColumn(ModuleRow row, int columnIndex) {
        String value = row.values().get(columnIndex);
        return switch (columnIndex) {
            case 2 -> new BigDecimal(value).stripTrailingZeros().toPlainString() + "%";
            case 7 -> formatPromotionMoney(new BigDecimal(value), true);
            case 8 -> formatPromotionTiers(value);
            case 9 -> Localization.text(PromotionStatus.at(row, VietnamDate.today()).label());
            default -> value;
        };
    }

    private String formatPromotionTiers(String encodedTiers) {
        if (encodedTiers.isBlank()) {
            return "";
        }
        List<String> formattedTiers = new ArrayList<>();
        for (String encoded : encodedTiers.split(";")) {
            String[] parts = encoded.split(":", -1);
            BigDecimal thresholdVnd = new BigDecimal(parts[0]);
            String threshold = formatPromotionMoney(thresholdVnd, false);
            String rate = new BigDecimal(parts[1]).stripTrailingZeros().toPlainString();
            formattedTiers.add(threshold + " → " + rate + "%");
        }
        return String.join(" · ", formattedTiers);
    }

    private String formatPromotionMoney(BigDecimal vndAmount, boolean perPoint) {
        SalesMoney money = SalesMoney.capture(exchangeRateService);
        return money.format(vndAmount, perPoint || money.english() ? 8 : 2);
    }

    private RenderedTable createTable(
            ModuleDefinition module, FeatureModuleService featureService, List<ModuleRow> rows) {
        TableView<ModuleRow> table = new TableView<>();
        table.getStyleClass().add("data-table");
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        table.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);
        table.setMinHeight(240);
        table.setPrefHeight(360);
        for (int index = 0; index < module.columns().size(); index++) {
            final int columnIndex = index;
            TableColumn<ModuleRow, String> column = new TableColumn<>(module.columns().get(index));
            if ("UC-08".equals(module.id()) && (index == 10 || index == 11)) {
                column.setVisible(false);
            }
            double columnWidth = reportColumnWidth(module.id(), index);
            if (columnWidth > 0) {
                column.setMinWidth(columnWidth);
                column.setPrefWidth(columnWidth);
            }
            column.setCellValueFactory(cell -> {
                String value = cell.getValue().values().get(columnIndex);
                if ("UC-18".equals(module.id())) {
                    value = formatPromotionColumn(cell.getValue(), columnIndex);
                }
                if ("UC-16".equals(module.id()) && columnIndex == 6) {
                    value = customerStatusLabel(value);
                }
                if ("UC-16".equals(module.id()) && columnIndex == 5) {
                    value = NumberFormat.getIntegerInstance(Localization.isEnglish()
                                    ? Locale.US : Locale.forLanguageTag("vi-VN"))
                            .format(Long.parseLong(value));
                }
                if ("UC-08".equals(module.id()) && columnIndex == 5 && !value.isBlank()) {
                    value = formatProductMoney(new BigDecimal(value));
                }
                if ("UC-08".equals(module.id())) {
                    value = Localization.productText(value);
                }
                if ("UC-03".equals(module.id()) && columnIndex == 4) {
                    value = Localization.scheduleNoteText(value);
                }
                if (module.report()) {
                    value = reportCellText(module.id(), columnIndex, value);
                }
                if (("UC-17".equals(module.id()) && columnIndex == 4)
                        || ("UC-19".equals(module.id()) && columnIndex >= 2)) {
                    value = formatSaleMoney(new BigDecimal(value));
                }
                if ("UC-17".equals(module.id()) && columnIndex == 5) {
                    value = Localization.saleStatusText(value);
                }
                return new javafx.beans.property.ReadOnlyStringWrapper(Localization.text(value));
            });
            table.getColumns().add(column);
        }

        ObservableList<ModuleRow> source = FXCollections.observableArrayList(rows);
        FilteredList<ModuleRow> filteredRows = new FilteredList<>(source, row -> true);
        table.setItems(filteredRows);
        if ("UC-09".equals(module.id()) || "UC-12".equals(module.id()) || "UC-13".equals(module.id())
                || "UC-14".equals(module.id()) || "UC-15".equals(module.id())) {
            table.setRowFactory(view -> {
                javafx.scene.control.TableRow<ModuleRow> row =
                        new javafx.scene.control.TableRow<>();
                row.setOnMouseClicked(event -> {
                    if (row.isEmpty()) {
                        return;
                    }
                    table.getSelectionModel().select(row.getItem());
                    if (event.getButton() == javafx.scene.input.MouseButton.PRIMARY
                            && event.getClickCount() == 2) {
                        if ("UC-12".equals(module.id())) {
                            showGoodsReceiptDetails(row.getItem());
                        } else if ("UC-09".equals(module.id())) {
                            showSupplierProducts(row.getItem());
                        } else if ("UC-14".equals(module.id())) {
                            showStocktakeDetails(row.getItem());
                        } else if ("UC-15".equals(module.id())) {
                            showInventoryMovementDetails(row.getItem());
                        } else {
                            if ("UC-13".equals(module.id())) {
                                editRow(module, featureService, row.getItem())
                                        .ifPresent(values -> runMutation(
                                                () -> featureService.update(module, row.getItem().id(), values),
                                                () -> source.setAll(featureService.findAll(module))));
                            }
                        }
                    }
                });
                return row;
            });
        }
        Label emptyState = new Label(Localization.text("Không tìm thấy dữ liệu phù hợp."));
        emptyState.getStyleClass().add("table-empty-state");
        emptyState.setWrapText(true);
        table.setPlaceholder(emptyState);
        VBox.setVgrow(table, Priority.ALWAYS);

        RenderedTable result = new RenderedTable(table, source, filteredRows);
        return result;
    }

    private double reportColumnWidth(String moduleId, int columnIndex) {
        double[] widths = switch (moduleId) {
            case "UC-11" -> new double[] {105, 180, 125, 100, 200};
            default -> new double[0];
        };
        return columnIndex < widths.length ? widths[columnIndex] : 0;
    }

    private Node createReportSummary(ModuleDefinition module, FeatureModuleService featureService) {
        FlowPane summary = new FlowPane(12, 8);
        summary.getStyleClass().add("demo-summary");
        summary.getChildren().add(summaryCard(Localization.text("BẢN GHI"),
                featureService.findAll(module).size() + Localization.text(" dòng")));
        summary.getChildren().add(summaryCard(Localization.text("PHẠM VI"), module.id()));
        summary.getChildren().add(summaryCard(Localization.text("TRẠNG THÁI"),
                Localization.text("Đọc từ MySQL")));
        return summary;
    }

    private FlowPane createReportCharts(ModuleDefinition module, FeatureModuleService featureService) {
        return createReportCharts(module, featureService, null);
    }

    private FlowPane createReportCharts(
            ModuleDefinition module, FeatureModuleService featureService, List<ModuleRow> coverageRows) {
        FlowPane charts = new FlowPane(16, 16);
        charts.getStyleClass().add("report-chart-row");
        switch (module.id()) {
            case "UC-05" -> {
                List<ModuleRow> employees = featureService.findAll(module);
                List<String> names = employees.stream().map(row -> row.values().get(0)).toList();
                List<Number> hours = employees.stream()
                        .map(row -> (Number) parseDecimal(row.values().get(3).replace(" giờ", "")))
                        .toList();
                List<Number> shifts = employees.stream()
                        .map(row -> (Number) completedShiftCount(row.values().get(2)))
                        .toList();
                charts.getChildren().add(chartCard("Giờ làm theo nhân viên", barChart(
                        "Nhân viên", "Số giờ", names, seriesFromList("Thực tế", hours))));
                charts.getChildren().add(chartCard("Phân bổ số ca", pieChart(
                        "Ca làm", seriesPairs(names, shifts))));
            }
            case "UC-06" -> {
                List<ModuleRow> attendance = featureService.findAll(module);
                List<String> names = attendance.stream().map(row -> row.values().get(0)).toList();
                List<Number> lateMinutes = attendance.stream()
                        .map(row -> (Number) parseLateMinutes(row.values().get(4)))
                        .toList();
                charts.getChildren().add(chartCard("Phút đi trễ theo nhân viên", barChart(
                        "Nhân viên", "Phút", names, seriesFromList("Đi trễ", lateMinutes))));
                long lateCount = lateMinutes.stream().filter(minutes -> minutes.intValue() > 0).count();
                charts.getChildren().add(chartCard("Tỷ lệ đúng giờ", pieChart(
                        "Trạng thái", "Đúng giờ", attendance.size() - lateCount,
                        "Đi trễ", lateCount)));
            }
            case "UC-11" -> {
                List<ModuleRow> rows = coverageRows == null ? featureService.findAll(module) : coverageRows;
                TrendChartData data = createTrendChartData(rows, 0, 1);
                charts.getChildren().add(chartCard("Biểu đồ cột: Số mặt hàng theo kỳ và nhà cung cấp",
                        barChart("Kỳ", "Số mặt hàng", data.periods(), data.series())));
                charts.getChildren().add(chartCard("Biểu đồ đường: Xu hướng độ phủ nhà cung cấp",
                        lineChart("Kỳ", "Số mặt hàng", data.periods(), data.series())));
                charts.getChildren().add(chartCard("Biểu đồ hình bánh: Tỷ trọng nhà cung cấp",
                        pieChart("Nhà cung cấp", seriesPairs(data.dimensions(), data.latestPeriodTotals()))));
            }
            case "UC-10" -> {
                List<ModuleRow> rows = coverageRows == null ? featureService.findAll(module) : coverageRows;
                TrendChartData data = createTrendChartData(rows, 0, 1);
                charts.getChildren().add(chartCard("Số mặt hàng theo quý và danh mục",
                        barChart("Quý", "Số mặt hàng", data.periods(), data.series())));
                charts.getChildren().add(chartCard("Xu hướng ngành hàng theo quý",
                        lineChart("Quý", "Số mặt hàng", data.periods(), data.series())));
                charts.getChildren().add(chartCard("Tỷ trọng danh mục trong quý gần nhất",
                        pieChart("Danh mục", seriesPairs(data.dimensions(), data.latestPeriodTotals()))));
            }
            case "UC-15" -> {
                List<ModuleRow> movementRows = featureService.findAll(module);
                Map<String, Double> quantitiesByType = new LinkedHashMap<>();
                Map<String, Integer> countsByType = new LinkedHashMap<>();
                for (ModuleRow row : movementRows) {
                    String type = Localization.movementTypeText(row.values().get(2));
                    quantitiesByType.merge(type, parseSignedQuantity(row.values().get(3)), Double::sum);
                    countsByType.merge(type, 1, Integer::sum);
                }
                List<String> movementTypes = new ArrayList<>(quantitiesByType.keySet());
                List<Number> movementQuantities = movementTypes.stream()
                        .map(type -> (Number) quantitiesByType.get(type))
                        .toList();
                List<Number> movementCounts = movementTypes.stream()
                        .map(type -> (Number) countsByType.get(type))
                        .toList();
                charts.getChildren().add(chartCard("Biến động tồn kho theo loại", areaChart(
                        "Loại biến động", "Số lượng", movementTypes,
                        seriesFromList("Biến động ròng", movementQuantities))));
                charts.getChildren().add(chartCard("Tỷ trọng loại biến động",
                        pieChart("Loại biến động", seriesPairs(movementTypes, movementCounts))));
            }
            default -> throw new IllegalArgumentException(
                    Localization.text("Chưa cấu hình biểu đồ cho báo cáo ") + module.id());
        }
        return charts;
    }

    static TrendChartData createTrendChartData(
            List<ModuleRow> rows, int periodIndex, int dimensionIndex) {
        Map<String, Map<String, Integer>> countsByPeriod = new TreeMap<>();
        for (ModuleRow row : rows) {
            if (row.values().size() < 3) {
                throw new IllegalArgumentException("Trend report rows require period, dimension, and count values.");
            }
            String period = row.values().get(periodIndex);
            String dimension = row.values().get(dimensionIndex);
            int count = parseReportCount(row.values().get(2));
            countsByPeriod.computeIfAbsent(period, ignored -> new LinkedHashMap<>())
                    .merge(dimension, count, Integer::sum);
        }

        List<String> periods = List.copyOf(countsByPeriod.keySet());
        List<String> dimensions = countsByPeriod.values().stream()
                .flatMap(counts -> counts.keySet().stream())
                .distinct()
                .sorted(String.CASE_INSENSITIVE_ORDER)
                .toList();
        Map<String, List<Number>> series = new LinkedHashMap<>();
        List<Number> latestPeriodTotals = new ArrayList<>();
        for (String dimension : dimensions) {
            List<Number> values = periods.stream()
                    .map(period -> (Number) countsByPeriod.get(period).getOrDefault(dimension, 0))
                    .toList();
            series.put(dimension, values);
            int latestCount = periods.isEmpty()
                    ? 0
                    : countsByPeriod.get(periods.get(periods.size() - 1)).getOrDefault(dimension, 0);
            latestPeriodTotals.add(latestCount);
        }
        return new TrendChartData(
                periods, Collections.unmodifiableMap(series), dimensions, List.copyOf(latestPeriodTotals));
    }

    static int completedShiftCount(String value) {
        int separator = value.indexOf('/');
        return parseReportCount(separator < 0 ? value : value.substring(0, separator));
    }

    private static int parseReportCount(String value) {
        String count = value.trim().split("\\s+", 2)[0];
        try {
            return Integer.parseInt(count);
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("Expected a numeric report count: " + value, exception);
        }
    }

    private VBox chartCard(String title, Chart chart) {
        VBox card = new VBox(10);
        card.getStyleClass().add("chart-card");
        Label heading = new Label(Localization.text(title));
        heading.getStyleClass().add("section-title");
        chart.setAnimated(false);
        chart.setTitle(null);
        chart.setMinHeight(280);
        chart.setPrefHeight(310);
        chart.setMaxWidth(Double.MAX_VALUE);
        chart.getStyleClass().add("report-chart");
        card.setPrefWidth(510);
        card.setMaxWidth(Double.MAX_VALUE);
        card.getChildren().addAll(heading, chart);
        HBox.setHgrow(card, Priority.ALWAYS);
        return card;
    }

    private BarChart<String, Number> barChart(
            String categoryLabel, String valueLabel, List<String> categories,
            Map<String, List<Number>> values) {
        CategoryAxis xAxis = new CategoryAxis();
        xAxis.setLabel(Localization.text(categoryLabel));
        xAxis.setTickLabelRotation(categories.size() > 5 ? 35 : 0);
        NumberAxis yAxis = new NumberAxis();
        yAxis.setLabel(Localization.text(valueLabel));
        BarChart<String, Number> chart = new BarChart<>(xAxis, yAxis);
        chart.setCategoryGap(18);
        chart.setBarGap(5);
        addSeries(chart, categories, values);
        return chart;
    }

    private LineChart<String, Number> lineChart(
            String categoryLabel, String valueLabel, List<String> categories,
            Map<String, List<Number>> values) {
        CategoryAxis xAxis = new CategoryAxis();
        xAxis.setLabel(Localization.text(categoryLabel));
        xAxis.setTickLabelRotation(categories.size() > 5 ? 35 : 0);
        NumberAxis yAxis = new NumberAxis();
        yAxis.setLabel(Localization.text(valueLabel));
        LineChart<String, Number> chart = new LineChart<>(xAxis, yAxis);
        addSeries(chart, categories, values);
        return chart;
    }

    private AreaChart<String, Number> areaChart(
            String categoryLabel, String valueLabel, List<String> categories,
            Map<String, List<Number>> values) {
        CategoryAxis xAxis = new CategoryAxis();
        xAxis.setLabel(Localization.text(categoryLabel));
        xAxis.setTickLabelRotation(categories.size() > 5 ? 35 : 0);
        NumberAxis yAxis = new NumberAxis();
        yAxis.setLabel(Localization.text(valueLabel));
        AreaChart<String, Number> chart = new AreaChart<>(xAxis, yAxis);
        addSeries(chart, categories, values);
        return chart;
    }

    private PieChart pieChart(String nameLabel, Object... nameValuePairs) {
        PieChart chart = new PieChart();
        chart.setLabelsVisible(false);
        chart.setLegendVisible(true);
        for (int index = 0; index < nameValuePairs.length; index += 2) {
            chart.getData().add(new PieChart.Data(
                    Localization.text((String) nameValuePairs[index]),
                    ((Number) nameValuePairs[index + 1]).doubleValue()));
        }
        chart.setAccessibleText(nameLabel);
        return chart;
    }

    private void addSeries(
            XYChart<String, Number> chart, List<String> categories, Map<String, List<Number>> values) {
        for (Map.Entry<String, List<Number>> entry : values.entrySet()) {
            XYChart.Series<String, Number> series = new XYChart.Series<>();
            series.setName(Localization.text(entry.getKey()));
            for (int index = 0; index < categories.size(); index++) {
                series.getData().add(new XYChart.Data<>(categories.get(index), entry.getValue().get(index)));
            }
            chart.getData().add(series);
        }
    }

    private Map<String, List<Number>> series(Object... nameValues) {
        Map<String, List<Number>> result = new LinkedHashMap<>();
        int index = 0;
        while (index < nameValues.length) {
            String name = (String) nameValues[index++];
            List<Number> values = new ArrayList<>();
            while (index < nameValues.length && nameValues[index] instanceof Number value) {
                values.add(value);
                index++;
            }
            result.put(name, List.copyOf(values));
        }
        return result;
    }

    private Map<String, List<Number>> seriesFromList(String name, List<Number> values) {
        return Map.of(name, List.copyOf(values));
    }

    private Object[] seriesPairs(List<String> labels, List<Number> values) {
        if (labels.size() != values.size()) {
            throw new IllegalArgumentException("Chart labels and values must have the same size.");
        }
        List<Object> pairs = new ArrayList<>();
        for (int index = 0; index < labels.size(); index++) {
            pairs.add(labels.get(index));
            pairs.add(values.get(index));
        }
        return pairs.toArray();
    }

    private double parseDecimal(String value) {
        try {
            return Double.parseDouble(value.trim().replace(',', '.'));
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("Expected a numeric report value: " + value, exception);
        }
    }

    private int parseLateMinutes(String status) {
        if (!status.contains("Trễ") && !status.startsWith("Đi muộn ")
                && !status.toLowerCase(Locale.ROOT).contains("late")) {
            return 0;
        }
        String digits = status.replaceAll("[^0-9]", "");
        if (digits.isEmpty()) {
            throw new IllegalArgumentException("Late attendance status must include the delay in minutes.");
        }
        return Integer.parseInt(digits);
    }

    private static String reportCellText(String moduleId, int index, String value) {
        if (Localization.isEnglish() && "UC-10".equals(moduleId) && index == 2) {
            return categoryTrendCountsInEnglish(value);
        }
        if ("UC-15".equals(moduleId)) {
            return switch (index) {
                case 2 -> Localization.movementTypeText(value);
                case 3 -> Localization.text(value);
                case 4 -> Localization.inventoryMovementNoteText(value);
                default -> value;
            };
        }
        return Localization.attendanceReportText(moduleId, index, value);
    }

    private double parseSignedQuantity(String quantity) {
        java.util.regex.Matcher matcher = java.util.regex.Pattern
                .compile("[+-]?\\d+(?:[,.]\\d+)?")
                .matcher(quantity);
        if (!matcher.find()) {
            throw new IllegalArgumentException("Expected a numeric inventory quantity: " + quantity);
        }
        return parseDecimal(matcher.group());
    }

    private VBox summaryCard(String heading, String value) {
        VBox card = new VBox(7);
        card.getStyleClass().add("summary-card");
        Label title = new Label(Localization.text(heading));
        title.getStyleClass().add("overview-label");
        Label content = new Label(Localization.text(value));
        content.getStyleClass().add("overview-value");
        card.getChildren().addAll(title, content);
        HBox.setHgrow(card, Priority.ALWAYS);
        return card;
    }

    private void applyFilters(
            FilteredList<ModuleRow> rows, TextField search, List<Node> filterInputs) {
        String query = search.getText() == null
                ? "" : search.getText().trim().toLowerCase(Locale.ROOT);
        List<String> criteria = filterInputs.stream()
                .map(this::inputValue)
                .filter(value -> !value.isBlank())
                .map(value -> value.toLowerCase(Locale.ROOT))
                .toList();
        rows.setPredicate(row -> {
            String searchableRow = row.values().stream()
                    .map(value -> value + " " + Localization.text(value))
                    .reduce("", (left, right) -> left + " " + right)
                    .toLowerCase(Locale.ROOT);
            return (query.isBlank() || searchableRow.contains(query))
                    && criteria.stream().allMatch(searchableRow::contains);
        });
    }

    private void applyCategoryTrendFilters(
            ModuleDefinition module,
            SuppliersService service,
            RenderedTable renderedTable,
            TextField search,
            SupplierCoverageFilters filters,
            FlowPane charts) {
        LocalDate from = filters.from().getValue();
        LocalDate to = filters.to().getValue();
        if (from == null || to == null || filters.period().getValue() == null) {
            showInformation(
                    Localization.text("Bộ lọc báo cáo không hợp lệ."),
                    Localization.text("Hãy chọn kỳ báo cáo và khoảng ngày."));
            return;
        }
        if (to.isBefore(from)) {
            showInformation(
                    Localization.text("Bộ lọc báo cáo không hợp lệ."),
                    Localization.text("Ngày kết thúc phải từ ngày bắt đầu trở đi."));
            return;
        }
        try {
            List<ModuleRow> rows = service.findCategoryTrend(
                    module, from, to, filters.period().getValue());
            renderedTable.source().setAll(rows);
            applyFilters(renderedTable.filteredRows(), search, List.of());
            charts.getChildren().setAll(createReportCharts(module, service, rows).getChildren());
        } catch (IllegalArgumentException | IllegalStateException | SecurityException
                 | DataAccessException exception) {
            showInformation(
                    Localization.text("Không thể tải báo cáo xu hướng ngành hàng."),
                    Localization.text(exception.getMessage()));
        }
    }

    private void applySupplierCoverageFilters(
            ModuleDefinition module,
            SuppliersService service,
            RenderedTable renderedTable,
            TextField search,
            SupplierCoverageFilters filters,
            FlowPane charts) {
        LocalDate from = filters.from().getValue();
        LocalDate to = filters.to().getValue();
        if (from == null || to == null || filters.period().getValue() == null) {
            showInformation(
                    Localization.text("Bộ lọc báo cáo không hợp lệ."),
                    Localization.text("Hãy chọn kỳ báo cáo và khoảng ngày."));
            return;
        }
        if (to.isBefore(from)) {
            showInformation(
                    Localization.text("Bộ lọc báo cáo không hợp lệ."),
                    Localization.text("Ngày kết thúc phải từ ngày bắt đầu trở đi."));
            return;
        }
        try {
            List<ModuleRow> rows = service.findCoverage(module, from, to, filters.period().getValue());
            renderedTable.source().setAll(rows);
            applySupplierCoverageSearch(renderedTable.filteredRows(), search);
            charts.getChildren().setAll(createReportCharts(module, service, rows).getChildren());
        } catch (IllegalArgumentException | IllegalStateException | SecurityException
                 | DataAccessException exception) {
            showInformation(
                    Localization.text("Không thể tải báo cáo độ phủ nhà cung cấp."),
                    Localization.text(exception.getMessage()));
        }
    }

    private void applySupplierCoverageSearch(FilteredList<ModuleRow> rows, TextField search) {
        String query = normalize(search.getText());
        rows.setPredicate(row -> row.values().stream()
                .map(value -> value + " " + Localization.text(value))
                .anyMatch(value -> normalize(value).contains(query)));
    }

    private void applyStatusFilters(
            FilteredList<ModuleRow> rows, TextField search, ComboBox<String> statusFilter) {
        String query = search.getText() == null
                ? "" : search.getText().trim().toLowerCase(Locale.ROOT);
        String status = statusFilter.getValue();
        rows.setPredicate(row -> {
            String searchableRow = row.values().stream()
                    .map(Localization::text)
                    .reduce("", (left, right) -> left + " " + right)
                    .toLowerCase(Locale.ROOT);
            return (query.isBlank() || searchableRow.contains(query))
                    && (status == null || Localization.text("Tất cả trạng thái").equals(status)
                    || row.values().size() > 4 && status.equals(Localization.text(row.values().get(4))));
        });
    }

    private boolean isUnconfirmedReceipt(ModuleRow receipt) {
        return receipt != null && receipt.values().size() > 4
                && "Chưa xác nhận".equals(receipt.values().get(4));
    }

    private boolean isUnconfirmedStocktake(ModuleRow stocktake) {
        return stocktake != null && stocktake.values().size() > 4
                && "Chưa xác nhận".equals(stocktake.values().get(4));
    }

    private boolean confirmGoodsReceipt(ModuleRow receipt) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle(Localization.text("Xác nhận phiếu nhập"));
        alert.setHeaderText(receipt.values().get(0));
        alert.setContentText(Localization.text(
                "Xác nhận phiếu sẽ cập nhật tồn kho. Sau khi xác nhận, không thể sửa hoặc xóa phiếu."));
        alert.getButtonTypes().setAll(ButtonType.CANCEL, ButtonType.OK);
        return alert.showAndWait().filter(ButtonType.OK::equals).isPresent();
    }

    private boolean confirmCancelReceiptDraft(ModuleRow receipt) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle(Localization.text("Hủy phiếu nhập"));
        alert.setHeaderText(receipt.values().get(0));
        alert.setContentText(Localization.text(
                "Phiếu nháp và các dòng hàng sẽ bị xóa vĩnh viễn. Tồn kho không thay đổi."));
        alert.getButtonTypes().setAll(ButtonType.CANCEL, ButtonType.OK);
        return alert.showAndWait().filter(ButtonType.OK::equals).isPresent();
    }

    private boolean confirmStocktake(ModuleRow stocktake) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle(Localization.text("Xác nhận phiên kiểm kê"));
        alert.setHeaderText(stocktake.values().get(0));
        alert.setContentText(Localization.text(
                "Xác nhận sẽ điều chỉnh tồn kho theo số đếm. Sau đó không thể sửa hoặc xóa phiên."));
        alert.getButtonTypes().setAll(ButtonType.CANCEL, ButtonType.OK);
        return alert.showAndWait().filter(ButtonType.OK::equals).isPresent();
    }

    private boolean confirmCancelStocktake(ModuleRow stocktake) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle(Localization.text("Hủy phiên kiểm kê"));
        alert.setHeaderText(stocktake.values().get(0));
        alert.setContentText(Localization.text(
                "Phiên kiểm kê nháp và các dòng kiểm kê sẽ bị xóa vĩnh viễn. Tồn kho không thay đổi."));
        alert.getButtonTypes().setAll(ButtonType.CANCEL, ButtonType.OK);
        return alert.showAndWait().filter(ButtonType.OK::equals).isPresent();
    }

    private String inputValue(Node node) {
        if (node instanceof TextInputControl textInput) {
            return textInput.getText().trim();
        }
        if (node instanceof ComboBox<?> comboBox) {
            Object value = comboBox.getValue();
            return value == null ? "" : value.toString().trim();
        }
        return "";
    }

    private void refreshRows(
            RenderedTable renderedTable,
            FeatureModuleService featureService,
            ModuleDefinition module) {
        renderedTable.source().setAll(featureService.findAll(module));
    }

    private void showSupplierProducts(ModuleRow supplier) {
        String supplierName = supplier.values().get(1);
        ModuleDefinition productModule = moduleDefinition("UC-08");
        List<ModuleRow> products;
        try {
            products = featureServices.forModule(productModule).findAll(productModule).stream()
                    .filter(product -> product.values().size() > 8
                            && productSuppliedBySupplier(product.values().get(8), supplierName))
                    .toList();
        } catch (IllegalArgumentException | IllegalStateException | SecurityException
                 | DataAccessException exception) {
            showInformation(
                    Localization.text("Không thể tải sản phẩm nhà cung cấp"),
                    Localization.text(exception.getMessage()));
            return;
        }

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle(Localization.text("Sản phẩm nhà cung cấp"));
        dialog.setHeaderText(supplier.values().get(0) + " · " + Localization.productText(supplierName));
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);
        dialog.getDialogPane().getStyleClass().add("form-dialog");
        dialog.getDialogPane().setPrefWidth(820);
        dialog.setResizable(true);

        TableView<ModuleRow> table = new TableView<>();
        table.getStyleClass().add("data-table");
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        table.setItems(FXCollections.observableArrayList(products));
        table.setPrefHeight(Math.min(420, Math.max(130, 90 + products.size() * 38)));
        addSupplierProductColumn(table, "Mã sản phẩm", 0, 120);
        addSupplierProductColumn(table, "Tên sản phẩm", 1, 220);
        addSupplierProductColumn(table, "Danh mục", 2, 150);
        addSupplierProductColumn(table, "Dạng bào chế", 3, 150);
        addSupplierProductColumn(table, "Đơn vị", 4, 90);

        Label emptyState = new Label(Localization.text("Nhà cung cấp chưa có sản phẩm nào."));
        emptyState.getStyleClass().add("table-empty-state");
        table.setPlaceholder(emptyState);

        VBox content = new VBox(12, table);
        content.setPadding(new Insets(12, 0, 8, 0));
        dialog.getDialogPane().setContent(content);
        dialog.showAndWait();
    }

    private void addSupplierProductColumn(
            TableView<ModuleRow> table, String title, int valueIndex, double width) {
        TableColumn<ModuleRow, String> column = new TableColumn<>(Localization.text(title));
        column.setCellValueFactory(cell ->
                new javafx.beans.property.ReadOnlyStringWrapper(
                        Localization.text(cell.getValue().values().get(valueIndex))));
        column.setPrefWidth(width);
        table.getColumns().add(column);
    }

    static boolean productSuppliedBySupplier(String supplierNames, String supplierName) {
        if (supplierNames == null || supplierName == null || supplierName.isBlank()) {
            return false;
        }
        String delimiter = supplierNames.contains(" | ") ? "\\s*\\|\\s*" : ",\\s*";
        String normalizedSupplier = normalizeProductSearch(supplierName);
        return java.util.Arrays.stream(supplierNames.split(delimiter))
                .map(PageRenderer::normalizeProductSearch)
                .anyMatch(normalizedSupplier::equals);
    }

    private void showGoodsReceiptDetails(ModuleRow receipt) {
        List<InventoryWorkflowDAO.ReceiptDetail> details;
        try {
            details = featureServices.inventoryWorkflowService().findReceiptDetails(receipt.id());
        } catch (IllegalArgumentException | IllegalStateException
                 | vn.ninhkieupharma.pharmacy.common.dao.DataAccessException exception) {
            showInformation(
                    Localization.text("Không thể xem lô hàng"),
                    Localization.text(exception.getMessage()));
            return;
        }

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle(Localization.text("Chi tiết lô hàng nhập"));
        dialog.setHeaderText(
                Localization.text("Phiếu nhập") + " " + receipt.values().get(0) + " · " + receipt.values().get(1));
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);
        dialog.getDialogPane().getStyleClass().add("form-dialog");
        dialog.getDialogPane().setPrefWidth(980);

        TableView<InventoryWorkflowDAO.ReceiptDetail> table = new TableView<>();
        table.getStyleClass().add("data-table");
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        table.setItems(FXCollections.observableArrayList(details));
        table.setPrefHeight(Math.min(420, 90 + details.size() * 42));

        addReceiptDetailColumn(table, "Mã sản phẩm", detail -> detail.productCode(), 110);
        addReceiptDetailColumn(table, "Tên sản phẩm", detail -> detail.productName(), 180);
        addReceiptDetailColumn(table, "Đơn vị", detail -> Localization.saleUnitText(detail.unitName()), 80);
        addReceiptDetailColumn(table, "Mã lô", detail -> detail.batchCode(), 110);
        addReceiptDetailColumn(table, "Hạn sử dụng",
                detail -> detail.expiryDate() == null ? "Chưa có hạn sử dụng" : detail.expiryDate().toString(), 115);
        addReceiptDetailColumn(table, "Số lượng",
                detail -> detail.quantity().stripTrailingZeros().toPlainString(), 90);
        addReceiptDetailColumn(table, "Đơn giá",
                detail -> formatInventoryMoney(detail.unitCost()), 110);
        addReceiptDetailColumn(table, "Vị trí kho",
                detail -> detail.locationCode() + " · " + detail.locationName(), 170);

        Label emptyState = new Label(Localization.text("Phiếu nhập này chưa có lô hàng."));
        emptyState.getStyleClass().add("table-empty-state");
        table.setPlaceholder(emptyState);

        VBox content = new VBox(12, table);
        content.setPadding(new Insets(12, 0, 8, 0));
        dialog.getDialogPane().setContent(content);
        dialog.showAndWait();
    }

    private void addReceiptDetailColumn(
            TableView<InventoryWorkflowDAO.ReceiptDetail> table,
            String title,
            java.util.function.Function<InventoryWorkflowDAO.ReceiptDetail, String> value,
            double width) {
        TableColumn<InventoryWorkflowDAO.ReceiptDetail, String> column =
                new TableColumn<>(Localization.text(title));
        column.setCellValueFactory(cell ->
                new javafx.beans.property.ReadOnlyStringWrapper(
                        Localization.text(value.apply(cell.getValue()))));
        column.setPrefWidth(width);
        table.getColumns().add(column);
    }

    private void showStocktakeDetails(ModuleRow stocktake) {
        InventoryWorkflowDAO.StocktakeDetails details;
        try {
            details = featureServices.inventoryWorkflowService().findStocktakeDetails(stocktake.id());
        } catch (IllegalArgumentException | IllegalStateException
                 | vn.ninhkieupharma.pharmacy.common.dao.DataAccessException exception) {
            showInformation(
                    Localization.text("Không thể xem phiên kiểm kê"),
                    Localization.text(exception.getMessage()));
            return;
        }

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle(Localization.text("Chi tiết kiểm kê"));
        dialog.setHeaderText(
                Localization.text("Phiên kiểm kê") + " " + stocktake.values().get(0)
                        + " · " + stocktake.values().get(1));
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);
        dialog.getDialogPane().getStyleClass().add("form-dialog");
        dialog.getDialogPane().setPrefWidth(1040);

        GridPane summary = new GridPane();
        summary.setPadding(new Insets(8, 12, 8, 12));
        summary.setHgap(18);
        summary.setVgap(8);
        addCustomerField(summary, 0, "Ngày kiểm kê", new Label(stocktake.values().get(2)));
        addCustomerField(summary, 1, "Chênh lệch", new Label(stocktake.values().get(3)));
        addCustomerField(summary, 2, "Trạng thái", new Label(
                Localization.text(stocktake.values().get(4))));
        if (!details.note().isBlank()) {
            Label note = new Label(details.note());
            note.setWrapText(true);
            note.setMaxWidth(Double.MAX_VALUE);
            addCustomerField(summary, 3, "Ghi chú", note);
        }

        TableView<InventoryWorkflowDAO.StocktakeDetail> table = new TableView<>();
        table.getStyleClass().add("data-table");
        table.getStyleClass().add("stocktake-detail-table");
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        table.setItems(FXCollections.observableArrayList(details.items()));
        table.setPrefHeight(Math.min(420, 90 + details.items().size() * 42));

        addStocktakeDetailColumn(table, "Mã sản phẩm", detail -> detail.productCode(), 110);
        addStocktakeDetailColumn(table, "Tên sản phẩm", detail -> detail.productName(), 180);
        addStocktakeDetailColumn(table, "Đơn vị", detail -> detail.unitName(), 70);
        addStocktakeDetailColumn(table, "Mã lô", detail -> detail.batchCode(), 100);
        addStocktakeDetailColumn(table, "Hạn sử dụng",
                detail -> detail.expiryDate() == null ? "Chưa có hạn sử dụng" : detail.expiryDate().toString(), 115);
        addStocktakeDetailColumn(table, "Tồn hệ thống",
                detail -> detail.expectedQuantity().stripTrailingZeros().toPlainString(), 100);
        addStocktakeDetailColumn(table, "Tồn đếm",
                detail -> detail.countedQuantity().stripTrailingZeros().toPlainString(), 90);
        addStocktakeDetailColumn(table, "Chênh lệch",
                detail -> formatSignedQuantity(detail.differenceQuantity()), 90);
        addStocktakeDetailColumn(table, "Vị trí",
                detail -> detail.locationCode() + " · " + detail.locationName(), 170);

        Label emptyState = new Label(Localization.text("Phiên kiểm kê này chưa có chi tiết lô hàng."));
        emptyState.getStyleClass().add("table-empty-state");
        table.setPlaceholder(emptyState);

        VBox content = new VBox(18, summary, table);
        content.setPadding(new Insets(12, 0, 8, 0));
        dialog.getDialogPane().setContent(content);
        dialog.showAndWait();
    }

    private void showInventoryMovementDetails(ModuleRow movement) {
        List<String> values = movement.values();

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle(Localization.text("Chi tiết biến động kho"));
        dialog.setHeaderText(Localization.text(values.get(1)));
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);
        dialog.getDialogPane().getStyleClass().add("form-dialog");
        dialog.getDialogPane().setPrefWidth(720);

        GridPane fields = new GridPane();
        fields.setPadding(new Insets(8, 12, 8, 12));
        fields.setHgap(16);
        fields.setVgap(16);
        addCustomerField(fields, 0, "Thời điểm", new Label(Localization.text(values.get(0))));
        addCustomerField(fields, 1, "Sản phẩm / lô", new Label(Localization.text(values.get(1))));
        addCustomerField(fields, 2, "Loại biến động",
                new Label(Localization.movementTypeText(values.get(2))));
        addCustomerField(fields, 3, "Số lượng", new Label(Localization.text(values.get(3))));
        String movementNote = values.get(4).isBlank()
                ? "Không có ghi chú" : Localization.inventoryMovementNoteText(values.get(4));
        Label explanation = new Label(Localization.text(movementNote));
        explanation.setWrapText(true);
        addCustomerField(fields, 4, "Diễn giải", explanation);
        addCustomerField(fields, 5, "Hạn sử dụng",
                new Label(Localization.text("—".equals(values.get(5))
                        ? "Không có hạn sử dụng" : values.get(5))));
        addCustomerField(fields, 6, "Vị trí kho", new Label(Localization.text(values.get(6))));

        VBox content = new VBox(12, fields);
        content.setPadding(new Insets(12, 0, 8, 0));
        dialog.getDialogPane().setContent(content);
        dialog.showAndWait();
    }

    private String formatSignedQuantity(BigDecimal quantity) {
        String formatted = quantity.stripTrailingZeros().toPlainString();
        if (quantity.signum() > 0) {
            return "+" + formatted;
        }
        return formatted;
    }

    private void addStocktakeDetailColumn(
            TableView<InventoryWorkflowDAO.StocktakeDetail> table,
            String title,
            java.util.function.Function<InventoryWorkflowDAO.StocktakeDetail, String> value,
            double width) {
        TableColumn<InventoryWorkflowDAO.StocktakeDetail, String> column =
                new TableColumn<>(Localization.text(title));
        column.setCellValueFactory(cell ->
                new javafx.beans.property.ReadOnlyStringWrapper(
                        Localization.text(value.apply(cell.getValue()))));
        column.setPrefWidth(width);
        table.getColumns().add(column);
    }

    private java.util.Optional<InventoryWorkflowDAO.ReceiptRequest> createGoodsReceiptDialog() {
        return createGoodsReceiptDialog(null);
    }

    private java.util.Optional<InventoryWorkflowDAO.ReceiptRequest> createGoodsReceiptDialog(
            InventoryWorkflowDAO.ReceiptDraft initialDraft) {
        InventoryWorkflowService service = featureServices.inventoryWorkflowService();
        List<InventoryWorkflowDAO.SupplierOption> suppliers = service.findSuppliers();
        List<InventoryWorkflowDAO.ProductOption> products = service.findProducts();
        List<InventoryWorkflowDAO.LocationOption> locations = service.findLocations();
        if (suppliers.isEmpty() || products.isEmpty() || locations.isEmpty()) {
            showInformation(Localization.text("Chưa thể nhập hàng"),
                    Localization.text("Cần có nhà cung cấp, sản phẩm đang hoạt động và vị trí kho đang sử dụng."));
            return java.util.Optional.empty();
        }

        Dialog<InventoryWorkflowDAO.ReceiptRequest> dialog = new Dialog<>();
        dialog.setTitle(Localization.text(initialDraft == null ? "Tạo phiếu nhập" : "Sửa phiếu nhập"));
        dialog.setHeaderText(Localization.text(initialDraft == null
                ? "Nhập hàng vào kho" : "Chỉnh sửa phiếu chưa xác nhận"));
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.CANCEL, ButtonType.OK);
        dialog.getDialogPane().getStyleClass().add("form-dialog");
        dialog.getDialogPane().setPrefWidth(1040);

        ComboBox<InventoryWorkflowDAO.SupplierOption> supplier = new ComboBox<>(
                FXCollections.observableArrayList(suppliers));
        if (initialDraft == null) {
            supplier.getSelectionModel().selectFirst();
        } else {
            supplier.getItems().stream()
                    .filter(option -> option.id() == initialDraft.supplierId())
                    .findFirst()
                    .ifPresent(supplier.getSelectionModel()::select);
        }
        supplier.setMaxWidth(Double.MAX_VALUE);
        Node supplierSelector = searchableInventorySelector(
                supplier, "Tìm nhà cung cấp...", 460);
        DatePicker receivedDate = new DatePicker(
                initialDraft == null ? LocalDate.now() : initialDraft.receivedDate());
        TextArea note = new TextArea();
        note.setPromptText(Localization.text("Số hóa đơn nhà cung cấp / ghi chú"));
        note.setPrefRowCount(2);
        note.setWrapText(true);
        note.getStyleClass().add("text-input");
        if (initialDraft != null && initialDraft.note() != null) {
            note.setText(initialDraft.note());
        }

        GridPane header = new GridPane();
        header.setHgap(16);
        header.setVgap(10);
        addCustomerField(header, 0, "Nhà cung cấp", supplierSelector);
        addCustomerField(header, 1, "Ngày nhập", receivedDate);
        addCustomerField(header, 2, "Số hóa đơn NCC / Ghi chú", note);

        VBox lineRows = new VBox(8);
        ScrollPane lineScroll = new ScrollPane(lineRows);
        lineScroll.setFitToWidth(true);
        lineScroll.setPrefViewportHeight(260);
        List<ReceiptLineInput> lines = new ArrayList<>();
        Button addLine = new Button(Localization.text("Thêm mặt hàng"));
        addLine.getStyleClass().add("button-primary");
        addLine.setMinSize(144, 42);
        addLine.setOnAction(event -> addReceiptLine(lines, lineRows, products));
        HBox lineActions = new HBox(addLine);
        lineActions.setAlignment(Pos.CENTER_RIGHT);
        if (initialDraft == null) {
            addReceiptLine(lines, lineRows, products);
        } else {
            for (InventoryWorkflowDAO.ReceiptLine line : initialDraft.lines()) {
                addReceiptLine(lines, lineRows, products, line);
            }
        }

        VBox content = new VBox(12,
                header,
                new Label(Localization.text(
                        initialDraft == null
                                ? "Phiếu mới sẽ ở trạng thái chưa xác nhận và chưa làm thay đổi tồn kho."
                                : "Chỉnh sửa phiếu chưa xác nhận; tồn kho vẫn chưa thay đổi.")),
                new Label(Localization.text(
                        "Mỗi dòng hàng ghi nhận sản phẩm, mã lô, hạn sử dụng, vị trí lưu kho, số lượng và giá nhập.")),
                lineActions,
                lineScroll);
        content.setPadding(new Insets(12, 16, 12, 16));
        dialog.getDialogPane().setContent(content);

        Button okButton = (Button) dialog.getDialogPane().lookupButton(ButtonType.OK);
        okButton.addEventFilter(ActionEvent.ACTION, event -> {
            try {
                buildReceiptRequest(supplier, receivedDate, note, lines);
            } catch (IllegalArgumentException exception) {
                showInformation(Localization.text("Thông tin phiếu nhập chưa hợp lệ"),
                        Localization.text(exception.getMessage()));
                event.consume();
            }
        });
        dialog.setResultConverter(button -> button == ButtonType.OK
                ? buildReceiptRequest(supplier, receivedDate, note, lines) : null);
        return dialog.showAndWait();
    }

    private <T> VBox searchableInventorySelector(ComboBox<T> combo, String prompt, double width) {
        TextField search = new TextField();
        search.setPromptText(Localization.text(prompt));
        search.setPrefWidth(width);
        search.getStyleClass().add("text-input");

        FilteredList<T> filteredItems = new FilteredList<>(combo.getItems(), item -> true);
        combo.setItems(filteredItems);
        combo.setPrefWidth(width);
        combo.setMaxWidth(Double.MAX_VALUE);
        search.textProperty().addListener((observable, oldValue, newValue) -> {
            String query = normalize(newValue);
            filteredItems.setPredicate(item ->
                    query.isBlank() || normalize(String.valueOf(item)).contains(query));
            T selected = combo.getValue();
            if (selected != null && !filteredItems.contains(selected)) {
                combo.getSelectionModel().clearSelection();
            }
            if (query.isBlank() || filteredItems.isEmpty()) {
                combo.hide();
            } else {
                combo.show();
            }
        });
        VBox selector = new VBox(8, search, combo);
        selector.setPrefWidth(width);
        selector.setMinWidth(0);
        return selector;
    }

    private void addReceiptLine(
            List<ReceiptLineInput> lines,
            VBox lineRows,
            List<InventoryWorkflowDAO.ProductOption> products) {
        addReceiptLine(lines, lineRows, products, null);
    }

    private void addReceiptLine(
            List<ReceiptLineInput> lines,
            VBox lineRows,
            List<InventoryWorkflowDAO.ProductOption> products,
            InventoryWorkflowDAO.ReceiptLine initialLine) {
        ComboBox<InventoryWorkflowDAO.ProductOption> product =
                new ComboBox<>(FXCollections.observableArrayList(products));
        product.setPromptText(Localization.text("Sản phẩm"));
        Node productSelector = searchableInventorySelector(product, "Tìm sản phẩm...", 220);
        List<InventoryWorkflowDAO.LocationOption> locations =
                featureServices.inventoryWorkflowService().findLocations();
        ComboBox<InventoryWorkflowDAO.LocationOption> location =
                new ComboBox<>(FXCollections.observableArrayList(locations));
        if (initialLine == null) {
            location.getSelectionModel().selectFirst();
        } else {
            location.getItems().stream()
                    .filter(option -> option.id() == initialLine.locationId())
                    .findFirst()
                    .ifPresent(location.getSelectionModel()::select);
        }
        Node locationSelector = searchableInventorySelector(location, "Tìm kệ / vị trí...", 150);
        TextField batchCode = new TextField();
        batchCode.setPromptText(Localization.text("Mã lô"));
        batchCode.setPrefWidth(110);
        DatePicker expiryDate = new DatePicker();
        expiryDate.setPromptText(Localization.text("Hạn dùng"));
        expiryDate.setPrefWidth(140);
        TextField quantity = new TextField();
        quantity.setPromptText(Localization.text("Số lượng"));
        quantity.setPrefWidth(90);
        TextField unitCost = new TextField();
        unitCost.setPromptText(Localization.text("Giá nhập"));
        unitCost.setPrefWidth(100);
        if (initialLine != null) {
            product.getItems().stream()
                    .filter(option -> option.id() == initialLine.productId())
                    .findFirst()
                    .ifPresent(product.getSelectionModel()::select);
            batchCode.setText(initialLine.batchCode());
            expiryDate.setValue(initialLine.expiryDate());
            quantity.setText(initialLine.quantity().stripTrailingZeros().toPlainString());
            unitCost.setText(initialLine.unitCost().stripTrailingZeros().toPlainString());
        }
        Button remove = new Button(Localization.text("Bỏ"));
        HBox row = new HBox(
                8, productSelector, batchCode, expiryDate, locationSelector, quantity, unitCost, remove);
        row.setAlignment(Pos.CENTER_LEFT);
        ReceiptLineInput line = new ReceiptLineInput(
                product, batchCode, expiryDate, location, quantity, unitCost, row);
        remove.setOnAction(event -> {
            lines.remove(line);
            lineRows.getChildren().remove(row);
        });
        lines.add(line);
        lineRows.getChildren().add(row);
    }

    private InventoryWorkflowDAO.ReceiptRequest buildReceiptRequest(
            ComboBox<InventoryWorkflowDAO.SupplierOption> supplier,
            DatePicker receivedDate,
            TextArea note,
            List<ReceiptLineInput> lines) {
        if (supplier.getValue() == null || receivedDate.getValue() == null || lines.isEmpty()) {
            throw new IllegalArgumentException("Chọn nhà cung cấp, ngày nhập và nhập ít nhất một mặt hàng.");
        }
        if (receivedDate.getValue().isAfter(LocalDate.now()) || note.getText().length() > 255) {
            throw new IllegalArgumentException("Ngày nhập không được trong tương lai; ghi chú tối đa 255 ký tự.");
        }
        List<InventoryWorkflowDAO.ReceiptLine> requestLines = new ArrayList<>();
        java.util.Set<String> batchKeys = new java.util.HashSet<>();
        for (ReceiptLineInput line : lines) {
            if (line.product().getValue() == null || line.location().getValue() == null
                    || line.batchCode().getText().isBlank() || line.batchCode().getText().trim().length() > 50) {
                throw new IllegalArgumentException("Mỗi dòng phải có sản phẩm, vị trí và mã lô.");
            }
            BigDecimal quantity = parseInventoryDecimal(line.quantity().getText(), "Số lượng");
            BigDecimal unitCost = parseInventoryDecimal(line.unitCost().getText(), "Giá nhập");
            if (quantity.signum() <= 0 || unitCost.signum() < 0
                    || line.expiryDate().getValue() != null
                    && line.expiryDate().getValue().isBefore(receivedDate.getValue())) {
                throw new IllegalArgumentException(
                        "Số lượng phải lớn hơn 0, giá nhập không âm và hạn dùng không trước ngày nhập.");
            }
            if (!isValidInventoryQuantity(quantity)) {
                throw new IllegalArgumentException(
                        "Số lượng tối đa 9 chữ số phần nguyên và 3 chữ số thập phân.");
            }
            if (!isValidInventoryMoney(unitCost)) {
                throw new IllegalArgumentException(
                        "Giá nhập tối đa 10 chữ số phần nguyên và 2 chữ số thập phân.");
            }
            String batchKey = line.product().getValue().id() + ":" + line.location().getValue().id() + ":"
                    + line.batchCode().getText().trim().toLowerCase(Locale.ROOT);
            if (!batchKeys.add(batchKey)) {
                throw new IllegalArgumentException("Không được nhập trùng sản phẩm, vị trí và mã lô.");
            }
            requestLines.add(new InventoryWorkflowDAO.ReceiptLine(
                    line.product().getValue().id(),
                    line.location().getValue().id(),
                    line.batchCode().getText().trim(),
                    line.expiryDate().getValue(),
                    quantity, unitCost));
        }
        return new InventoryWorkflowDAO.ReceiptRequest(
                supplier.getValue().id(), receivedDate.getValue(), note.getText().trim(), requestLines);
    }

    private java.util.Optional<InventoryWorkflowDAO.StocktakeRequest> createStocktakeDialog() {
        return createStocktakeDialog(null);
    }

    private java.util.Optional<InventoryWorkflowDAO.StocktakeRequest> createStocktakeDialog(
            InventoryWorkflowDAO.StocktakeDraft initialDraft) {
        InventoryWorkflowService service = featureServices.inventoryWorkflowService();
        List<InventoryWorkflowDAO.LocationOption> locations = service.findLocations();
        if (locations.isEmpty()) {
            showInformation(Localization.text("Chưa thể kiểm kê"),
                    Localization.text("Hãy tạo và kích hoạt vị trí kho trước khi kiểm kê."));
            return java.util.Optional.empty();
        }

        Dialog<InventoryWorkflowDAO.StocktakeRequest> dialog = new Dialog<>();
        dialog.setTitle(Localization.text(initialDraft == null ? "Tạo phiên kiểm kê" : "Sửa phiên kiểm kê"));
        dialog.setHeaderText(Localization.text(initialDraft == null
                ? "Ghi nhận tồn thực tế theo từng lô" : "Chỉnh sửa phiên chưa xác nhận"));
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.CANCEL, ButtonType.OK);
        dialog.getDialogPane().getStyleClass().add("form-dialog");
        dialog.getDialogPane().setPrefWidth(900);
        dialog.setResizable(true);

        ComboBox<InventoryWorkflowDAO.LocationOption> location = new ComboBox<>(
                FXCollections.observableArrayList(locations));
        if (initialDraft == null) {
            location.getSelectionModel().selectFirst();
        } else {
            location.getItems().stream()
                    .filter(option -> option.id() == initialDraft.locationId())
                    .findFirst()
                    .ifPresent(location.getSelectionModel()::select);
        }
        DatePicker stocktakeDate = new DatePicker(
                initialDraft == null ? LocalDate.now() : initialDraft.stocktakeDate());
        TextArea note = new TextArea();
        note.setPromptText(Localization.text("Ghi chú kiểm kê"));
        note.setPrefRowCount(2);
        note.setWrapText(true);
        if (initialDraft != null && initialDraft.note() != null) {
            note.setText(initialDraft.note());
        }
        GridPane header = new GridPane();
        header.setHgap(16);
        header.setVgap(10);
        addCustomerField(header, 0, "Vị trí kho", location);
        addCustomerField(header, 1, "Ngày kiểm kê", stocktakeDate);
        addCustomerField(header, 2, "Ghi chú", note);

        GridPane batchRows = new GridPane();
        batchRows.setHgap(12);
        batchRows.setVgap(10);
        batchRows.setPadding(new Insets(10, 12, 10, 12));
        for (double width : new double[] {46, 16, 18, 20}) {
            ColumnConstraints column = new ColumnConstraints();
            column.setPercentWidth(width);
            batchRows.getColumnConstraints().add(column);
        }
        Map<Long, TextField> countedQuantities = new java.util.LinkedHashMap<>();
        Map<Long, BigDecimal> savedCounts = initialDraft == null
                ? Map.of()
                : initialDraft.counts().stream().collect(java.util.stream.Collectors.toMap(
                        InventoryWorkflowDAO.StocktakeCount::batchId,
                        InventoryWorkflowDAO.StocktakeCount::countedQuantity));
        Label batchStatus = new Label();
        batchStatus.setWrapText(true);
        Runnable reloadBatches = () -> {
            batchRows.getChildren().clear();
            countedQuantities.clear();
            batchRows.addRow(0, inventoryColumnHeader("Sản phẩm / lô"),
                    inventoryColumnHeader("Hạn dùng"), inventoryColumnHeader("Tồn hệ thống"),
                    inventoryColumnHeader("Đếm thực tế"));
            List<InventoryWorkflowDAO.BatchOption> batches = location.getValue() == null
                    ? List.of() : service.findBatches(location.getValue().id());
            int row = 1;
            for (InventoryWorkflowDAO.BatchOption batch : batches) {
                BigDecimal savedCount = initialDraft != null
                        && location.getValue().id() == initialDraft.locationId()
                        ? savedCounts.get(batch.id()) : null;
                TextField counted = new TextField((savedCount == null
                        ? batch.quantityOnHand() : savedCount).stripTrailingZeros().toPlainString());
                counted.setPromptText(Localization.text("Số lượng thực tế"));
                counted.setMinWidth(0);
                countedQuantities.put(batch.id(), counted);
                batchRows.addRow(row++,
                        inventoryColumnValue(batch.productCode() + " · " + batch.productName()
                                + " · " + batch.batchCode()),
                        inventoryColumnValue(batch.expiryDate() == null ? "—" : batch.expiryDate().toString()),
                        inventoryColumnValue(batch.quantityOnHand().stripTrailingZeros().toPlainString()),
                        counted);
            }
            batchStatus.setText(batches.isEmpty()
                    ? Localization.text("Vị trí này chưa có lô tồn kho để kiểm kê.")
                    : Localization.text(
                            "Phiên chưa xác nhận sẽ chưa thay đổi tồn kho; xác nhận để áp dụng chênh lệch."));
        };
        location.valueProperty().addListener((observable, oldValue, newValue) -> reloadBatches.run());
        reloadBatches.run();

        ScrollPane batchScroll = new ScrollPane(batchRows);
        batchScroll.setFitToWidth(true);
        batchScroll.setPrefViewportHeight(340);
        Label guidance = new Label(Localization.text(initialDraft == null
                ? "Phiên mới ở trạng thái chưa xác nhận; tồn kho chỉ đổi sau khi xác nhận."
                : "Chỉnh sửa phiên chưa xác nhận; tồn kho vẫn chưa thay đổi."));
        guidance.setWrapText(true);
        VBox content = new VBox(10, header, guidance, batchStatus, batchScroll);
        content.setPadding(new Insets(12, 16, 12, 16));
        VBox.setVgrow(batchScroll, Priority.ALWAYS);
        dialog.getDialogPane().setContent(content);

        Button okButton = (Button) dialog.getDialogPane().lookupButton(ButtonType.OK);
        okButton.addEventFilter(ActionEvent.ACTION, event -> {
            try {
                buildStocktakeRequest(location, stocktakeDate, note, countedQuantities);
            } catch (IllegalArgumentException exception) {
                showInformation(Localization.text("Thông tin kiểm kê chưa hợp lệ"),
                        Localization.text(exception.getMessage()));
                event.consume();
            }
        });
        dialog.setResultConverter(button -> button == ButtonType.OK
                ? buildStocktakeRequest(location, stocktakeDate, note, countedQuantities) : null);
        return dialog.showAndWait();
    }

    private InventoryWorkflowDAO.StocktakeRequest buildStocktakeRequest(
            ComboBox<InventoryWorkflowDAO.LocationOption> location,
            DatePicker stocktakeDate,
            TextArea note,
            Map<Long, TextField> countedQuantities) {
        if (location.getValue() == null || stocktakeDate.getValue() == null || countedQuantities.isEmpty()) {
            throw new IllegalArgumentException("Chọn vị trí có lô tồn kho và ngày kiểm kê.");
        }
        if (stocktakeDate.getValue().isAfter(LocalDate.now()) || note.getText().length() > 255) {
            throw new IllegalArgumentException("Ngày kiểm kê không được trong tương lai; ghi chú tối đa 255 ký tự.");
        }
        List<InventoryWorkflowDAO.StocktakeCount> counts = countedQuantities.entrySet().stream()
                .map(entry -> {
                    BigDecimal quantity = parseInventoryDecimal(entry.getValue().getText(), "Số lượng thực tế");
                    if (quantity.signum() < 0) {
                        throw new IllegalArgumentException("Số lượng kiểm kê không được âm.");
                    }
                    return new InventoryWorkflowDAO.StocktakeCount(entry.getKey(), quantity);
                })
                .toList();
        return new InventoryWorkflowDAO.StocktakeRequest(
                location.getValue().id(), stocktakeDate.getValue(), note.getText().trim(), counts);
    }

    private java.util.Optional<InventoryLossInput> createInventoryLossDialog() {
        InventoryWorkflowService service = featureServices.inventoryWorkflowService();
        List<InventoryWorkflowDAO.BatchOption> batches = service.findBatches(null).stream()
                .filter(batch -> batch.quantityOnHand().signum() > 0)
                .toList();
        if (batches.isEmpty()) {
            showInformation(Localization.text("Không có lô tồn để điều chỉnh"),
                    Localization.text("Nhập hàng trước khi ghi nhận hư hỏng hoặc hết hạn."));
            return java.util.Optional.empty();
        }

        Dialog<InventoryLossInput> dialog = new Dialog<>();
        dialog.setTitle(Localization.text("Ghi nhận hư hỏng / hết hạn"));
        dialog.setHeaderText(Localization.text("Số lượng được trừ khỏi tồn kho và ghi vào nhật ký."));
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.CANCEL, ButtonType.OK);
        dialog.getDialogPane().getStyleClass().add("form-dialog");

        ComboBox<InventoryWorkflowDAO.BatchOption> batch = new ComboBox<>(
                FXCollections.observableArrayList(batches));
        batch.setMaxWidth(Double.MAX_VALUE);
        batch.getSelectionModel().selectFirst();
        batch.setConverter(new StringConverter<>() {
            @Override
            public String toString(InventoryWorkflowDAO.BatchOption value) {
                return value == null ? ""
                        : value.productCode() + " · " + value.productName() + " · " + value.batchCode()
                                + " · " + value.quantityOnHand().stripTrailingZeros().toPlainString()
                                + " · " + Localization.text(value.expiryDate() == null
                                        ? "Không có HSD" : value.expiryDate().toString())
                                + " · " + value.locationCode();
            }

            @Override
            public InventoryWorkflowDAO.BatchOption fromString(String value) {
                return null;
            }
        });
        ComboBox<InventoryWorkflowDAO.LossType> lossType = new ComboBox<>(
                FXCollections.observableArrayList(InventoryWorkflowDAO.LossType.values()));
        lossType.getSelectionModel().selectFirst();
        lossType.setConverter(new StringConverter<>() {
            @Override
            public String toString(InventoryWorkflowDAO.LossType value) {
                return value == InventoryWorkflowDAO.LossType.EXPIRED
                        ? Localization.text("Hết hạn") : Localization.text("Hư hỏng");
            }

            @Override
            public InventoryWorkflowDAO.LossType fromString(String value) {
                return null;
            }
        });
        TextField quantity = new TextField();
        quantity.setPromptText(Localization.text("Số lượng cần trừ"));
        TextArea note = new TextArea();
        note.setPromptText(Localization.text("Lý do / ghi chú (không bắt buộc)"));
        note.setPrefRowCount(3);
        note.setWrapText(true);

        GridPane fields = new GridPane();
        fields.setHgap(16);
        fields.setVgap(12);
        fields.setPadding(new Insets(12, 16, 12, 16));
        addCustomerField(fields, 0, "Lô hàng", batch);
        addCustomerField(fields, 1, "Loại biến động", lossType);
        addCustomerField(fields, 2, "Số lượng", quantity);
        addCustomerField(fields, 3, "Ghi chú", note);
        dialog.getDialogPane().setContent(fields);

        Button okButton = (Button) dialog.getDialogPane().lookupButton(ButtonType.OK);
        okButton.addEventFilter(ActionEvent.ACTION, event -> {
            try {
                buildInventoryLossInput(batch, lossType, quantity, note);
            } catch (IllegalArgumentException exception) {
                showInformation(Localization.text("Thông tin điều chỉnh chưa hợp lệ"),
                        Localization.text(exception.getMessage()));
                event.consume();
            }
        });
        dialog.setResultConverter(button -> button == ButtonType.OK
                ? buildInventoryLossInput(batch, lossType, quantity, note) : null);
        return dialog.showAndWait();
    }

    private InventoryLossInput buildInventoryLossInput(
            ComboBox<InventoryWorkflowDAO.BatchOption> batch,
            ComboBox<InventoryWorkflowDAO.LossType> lossType,
            TextField quantity,
            TextArea note) {
        if (batch.getValue() == null || lossType.getValue() == null) {
            throw new IllegalArgumentException("Chọn lô hàng và loại biến động.");
        }
        BigDecimal parsedQuantity = parseInventoryDecimal(quantity.getText(), "Số lượng");
        if (parsedQuantity.signum() <= 0 || parsedQuantity.compareTo(batch.getValue().quantityOnHand()) > 0) {
            throw new IllegalArgumentException("Số lượng phải lớn hơn 0 và không vượt quá tồn hiện tại.");
        }
        if (note.getText().length() > 255) {
            throw new IllegalArgumentException("Ghi chú điều chỉnh không được vượt quá 255 ký tự.");
        }
        if (lossType.getValue() == InventoryWorkflowDAO.LossType.EXPIRED
                && (batch.getValue().expiryDate() == null
                || batch.getValue().expiryDate().isAfter(LocalDate.now()))) {
            throw new IllegalArgumentException("Chỉ ghi nhận hết hạn cho lô đã đến hạn sử dụng.");
        }
        return new InventoryLossInput(
                batch.getValue().id(), lossType.getValue(), parsedQuantity, note.getText().trim());
    }

    private BigDecimal parseInventoryDecimal(String raw, String field) {
        try {
            return new BigDecimal(raw == null ? "" : raw.trim().replace(",", "."));
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException(
                    Localization.text(field) + Localization.text(" phải là số hợp lệ."));
        }
    }

    private boolean isValidInventoryQuantity(BigDecimal quantity) {
        BigDecimal normalized = quantity.stripTrailingZeros();
        return normalized.scale() <= 3
                && normalized.precision() - normalized.scale() <= 9;
    }

    private boolean isValidInventoryMoney(BigDecimal amount) {
        BigDecimal normalized = amount.stripTrailingZeros();
        return normalized.scale() <= 2
                && normalized.precision() - normalized.scale() <= 10;
    }

    private Label inventoryColumnHeader(String text) {
        Label label = inventoryColumnValue(Localization.text(text));
        label.getStyleClass().add("field-label");
        return label;
    }

    private Label inventoryColumnValue(String text) {
        Label label = new Label(text);
        label.setMinWidth(0);
        label.setMaxWidth(Double.MAX_VALUE);
        label.setWrapText(true);
        return label;
    }

    private java.util.Optional<List<String>> createLocationDialog(ModuleRow existingRow) {
        List<String> oldValues = existingRow == null
                ? List.of("", "", "", "ACTIVE")
                : existingRow.values();
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle(Localization.text(existingRow == null
                ? "Thêm vị trí" : "Chỉnh sửa vị trí"));
        dialog.setHeaderText(Localization.text(existingRow == null
                ? "Tạo vị trí kho" : "Cập nhật vị trí kho"));
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.CANCEL, ButtonType.OK);
        dialog.getDialogPane().getStyleClass().add("form-dialog");

        TextField code = new TextField(oldValues.get(0));
        code.setPromptText(Localization.text("Mã vị trí"));
        code.getStyleClass().add("text-input");
        TextField name = new TextField(oldValues.get(1));
        name.setPromptText(Localization.text("Tên vị trí"));
        name.getStyleClass().add("text-input");
        TextArea description = new TextArea(oldValues.get(2));
        description.setPromptText(Localization.text("Mô tả"));
        description.setPrefRowCount(3);
        description.setWrapText(true);
        description.getStyleClass().add("text-input");
        ComboBox<String> status = new ComboBox<>();
        status.getItems().addAll(
                Localization.text("Đang sử dụng"), Localization.text("Ngừng sử dụng"));
        status.getSelectionModel().select(
                "INACTIVE".equalsIgnoreCase(oldValues.get(3)) ? 1 : 0);

        GridPane fields = new GridPane();
        fields.setHgap(16);
        fields.setVgap(12);
        fields.setPadding(new Insets(12, 16, 8, 16));
        addCustomerField(fields, 0, requiredFieldLabel("Mã vị trí", code), code);
        addCustomerField(fields, 1, requiredFieldLabel("Tên vị trí", name), name);
        addCustomerField(fields, 2, "Mô tả", description);
        addCustomerField(fields, 3, "Trạng thái", status);

        VBox content = new VBox(12, fields);
        content.setPrefWidth(620);
        dialog.getDialogPane().setContent(content);
        dialog.setResultConverter(button -> button == ButtonType.OK ? ButtonType.OK : null);
        return dialog.showAndWait()
                .filter(ButtonType.OK::equals)
                .map(ignored -> List.of(
                        code.getText().trim(),
                        name.getText().trim(),
                        description.getText().trim(),
                        status.getSelectionModel().getSelectedIndex() == 0 ? "ACTIVE" : "INACTIVE"));
    }

    private java.util.Optional<List<String>> editRow(
            ModuleDefinition module,
            FeatureModuleService featureService,
            ModuleRow existingRow) {
        return editRow(module, featureService, existingRow, null);
    }

    private java.util.Optional<List<String>> editRow(
            ModuleDefinition module,
            FeatureModuleService featureService,
            ModuleRow existingRow,
            String currentEmployeeName) {
        if ("UC-01".equals(module.id())) {
            return createEmployeeAccountDialog(module, existingRow);
        }
        if ("UC-13".equals(module.id())) {
            return createLocationDialog(existingRow);
        }
        if ("UC-08".equals(module.id())) {
            return createProductDialog(module, existingRow);
        }
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle(existingRow == null
                ? Localization.text(module.actionLabel())
                : Localization.text("Chỉnh sửa") + " · " + module.title());
        dialog.setHeaderText(module.title());
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.CANCEL, ButtonType.OK);
        dialog.getDialogPane().getStyleClass().add("form-dialog");

        GridPane fields = new GridPane();
        fields.setHgap(16);
        fields.setVgap(12);
        fields.setPadding(new Insets(12, 0, 8, 0));
        List<Node> inputs = new ArrayList<>();
        List<String> fieldLabels = module.formFields();
        for (int index = 0; index < fieldLabels.size(); index++) {
            Node input;
            if (existingRow == null
                    && (("UC-02".equals(module.id()) && index == 1)
                    || ("UC-03".equals(module.id()) && index == 0))) {
                DatePicker dateInput = schedulingDatePicker(VietnamDate.today());
                input = dateInput;
            } else if ("UC-03".equals(module.id()) && index == 3) {
                ComboBox<String> statusInput = new ComboBox<>();
                statusInput.getItems().setAll("PLANNED", "COMPLETED", "CANCELLED");
                String existingStatus = existingRow == null ? "PLANNED" : existingRow.values().get(index);
                statusInput.setValue("Chờ".equalsIgnoreCase(existingStatus) ? "PLANNED" : existingStatus);
                statusInput.getStyleClass().add("text-input");
                statusInput.setMaxWidth(Double.MAX_VALUE);
                input = statusInput;
            } else if ("UC-09".equals(module.id()) && index == 5) {
                ComboBox<String> status = new ComboBox<>(FXCollections.observableArrayList(
                        Localization.text("Đang hoạt động"), Localization.text("Ngừng hoạt động")));
                status.setMaxWidth(Double.MAX_VALUE);
                status.getSelectionModel().select(existingRow != null
                        && "INACTIVE".equalsIgnoreCase(existingRow.values().get(index)) ? 1 : 0);
                input = status;
            } else if ("UC-07".equals(module.id()) && index == 2) {
                ComboBox<String> status = new ComboBox<>(FXCollections.observableArrayList(
                        Localization.text("Đang hoạt động"), Localization.text("Ngừng hoạt động")));
                status.setMaxWidth(Double.MAX_VALUE);
                status.getSelectionModel().select(existingRow != null
                        && !isActiveOption(existingRow.values().get(index)) ? 1 : 0);
                input = status;
            } else {
                TextField textField = new TextField();
                textField.setPromptText(fieldLabels.get(index));
                textField.getStyleClass().add("text-input");
                if ("UC-09".equals(module.id()) && index == 2) {
                    restrictSupplierPhoneInput(textField);
                }
                if ("UC-09".equals(module.id()) && index == 0) {
                    textField.setText(existingRow == null
                            ? nextCatalogCode("NCC", featureService.findAll(module), 0)
                            : existingRow.values().get(0));
                    textField.setEditable(false);
                } else if (existingRow != null) {
                    String value = Localization.text(existingRow.values().get(index));
                    if ("UC-04".equals(module.id()) && index >= 2) {
                        value = formatAttendanceInput(value);
                    }
                    textField.setText(value);
                } else if ("UC-04".equals(module.id()) && index == 0
                        && currentEmployeeName != null) {
                    textField.setText(currentEmployeeName);
                }
                input = textField;
            }
            if (("UC-03".equals(module.id()) && index == 3)
                    || ("UC-02".equals(module.id()) && index == 0)
                    || ("UC-04".equals(module.id())
                    && (existingRow != null && index < 2
                    || currentEmployeeName != null && index == 0))) {
                input.setDisable(true);
            }
            Node label;
            if (isRequiredFormField(module.id(), index)) {
                label = requiredFieldLabel(fieldLabels.get(index), input);
            } else {
                Label optionalLabel = new Label(fieldLabels.get(index));
                optionalLabel.getStyleClass().add("field-label");
                label = optionalLabel;
            }
            fields.add(label, 0, index);
            fields.add(input, 1, index);
            GridPane.setHgrow(input, Priority.ALWAYS);
            inputs.add(input);
        }
        Label note = new Label(Localization.text(
                "Dữ liệu nghiệp vụ được lưu trong MySQL; kết quả báo cáo được tính lại khi mở."));
        note.setWrapText(true);
        note.getStyleClass().add("helper-text");
        Label validationMessage = new Label();
        validationMessage.getStyleClass().add("form-error");
        validationMessage.setTextFill(javafx.scene.paint.Color.web("#B91C1C"));
        validationMessage.setWrapText(true);
        boolean reserveValidationSpace = "UC-07".equals(module.id()) || "UC-09".equals(module.id());
        if (reserveValidationSpace) {
            validationMessage.setMinHeight(48);
            validationMessage.setPrefHeight(48);
            validationMessage.setMaxHeight(48);
        } else {
            validationMessage.setManaged(false);
        }
        validationMessage.setVisible(false);
        VBox content = new VBox(12);
        content.getChildren().add(fields);
        if ("UC-09".equals(module.id())) {
            content.getChildren().add(supplierContactRequirementHint());
        }
        content.getChildren().addAll(note, validationMessage);
        dialog.getDialogPane().setContent(content);
        dialog.getDialogPane().setPrefWidth(620);
        dialog.setResultConverter(button -> button == ButtonType.OK ? ButtonType.OK : null);
        Button okButton = (Button) dialog.getDialogPane().lookupButton(ButtonType.OK);
        okButton.addEventFilter(ActionEvent.ACTION, event -> {
            try {
                String validationError = validateCatalogForm(
                        module, featureService, existingRow, formValues(module.id(), inputs));
                if (validationError != null) {
                    validationMessage.setText(Localization.text(validationError));
                    if (!reserveValidationSpace) {
                        validationMessage.setManaged(true);
                    }
                    validationMessage.setVisible(true);
                    event.consume();
                }
            } catch (IllegalArgumentException | IllegalStateException | SecurityException
                     | DataAccessException exception) {
                validationMessage.setText(Localization.text(exception.getMessage()));
                if (!reserveValidationSpace) {
                    validationMessage.setManaged(true);
                }
                validationMessage.setVisible(true);
                event.consume();
            }
        });
        return dialog.showAndWait()
                .filter(ButtonType.OK::equals)
                .map(ignored -> formValues(module.id(), inputs))
                .map(values -> preserveUnchangedValues(existingRow, values));
    }

    private List<String> formValues(String moduleId, List<Node> inputs) {
        return inputs.stream()
                .map(input -> {
                    if (input instanceof DatePicker datePicker) {
                        return datePicker.getValue() == null ? "" : datePicker.getValue().toString();
                    }
                    if (input instanceof ComboBox<?> comboBox) {
                        if ("UC-07".equals(moduleId) || "UC-09".equals(moduleId)) {
                            return comboBox.getSelectionModel().getSelectedIndex() == 0
                                    ? "ACTIVE" : "INACTIVE";
                        }
                        Object value = comboBox.getValue();
                        return value == null ? "" : value.toString();
                    }
                    return ((TextField) input).getText().trim();
                })
                .toList();
    }

    private String validateCatalogForm(
            ModuleDefinition module,
            FeatureModuleService featureService,
            ModuleRow existingRow,
            List<String> values) {
        if ("UC-07".equals(module.id())) {
            String categoryName = values.get(0).trim();
            if (categoryName.isBlank()) {
                return "Tên danh mục không được để trống.";
            }
            if (categoryName.length() > 100 || values.get(1).length() > 255) {
                return "Tên danh mục hoặc mô tả vượt quá độ dài cho phép.";
            }
            boolean duplicate = ((ProductCategoriesService) featureService)
                    .nameExists(categoryName, existingRow == null ? null : existingRow.id());
            return duplicate ? "Tên danh mục này đã tồn tại." : null;
        }
        if ("UC-09".equals(module.id())) {
            try {
                RelationalFeatureModuleDAO.validateSupplierFields(values);
            } catch (IllegalArgumentException exception) {
                return exception.getMessage();
            }
            UUID existingId = existingRow == null ? null : existingRow.id();
            boolean duplicateCode = featureService.findAll(module).stream()
                    .anyMatch(row -> !row.id().equals(existingId)
                            && row.values().get(0).trim().equalsIgnoreCase(values.get(0)));
            if (duplicateCode) {
                return "Mã nhà cung cấp này đã tồn tại.";
            }
        }
        return null;
    }

    private DatePicker schedulingDatePicker(LocalDate initialDate) {
        DatePicker datePicker = new DatePicker(initialDate);
        datePicker.setConverter(new StringConverter<>() {
            @Override
            public String toString(LocalDate date) {
                return date == null ? "" : date.format(VIETNAMESE_DATE_FORMAT);
            }

            @Override
            public LocalDate fromString(String value) {
                return value == null || value.isBlank()
                        ? null : LocalDate.parse(value, VIETNAMESE_DATE_FORMAT);
            }
        });
        datePicker.setDayCellFactory(picker -> new DateCell() {
            @Override
            public void updateItem(LocalDate date, boolean empty) {
                super.updateItem(date, empty);
                setDisable(empty || !VietnamDate.isSchedulingDateAllowed(date));
            }
        });
        return datePicker;
    }

    private void createStaffAttendanceDialog(
            ModuleDefinition module,
            FeatureModuleService featureService,
            RenderedTable renderedTable) {
        try {
            String employeeName = ((AttendanceService) featureService).findCurrentEmployeeName();
            editRow(module, featureService, null, employeeName)
                    .ifPresent(values -> runMutation(
                            () -> featureService.create(module, values),
                            () -> refreshRows(renderedTable, featureService, module)));
        } catch (IllegalArgumentException | IllegalStateException | SecurityException
                 | java.util.NoSuchElementException
                 | vn.ninhkieupharma.pharmacy.common.dao.DataAccessException exception) {
            showInformation(Localization.text("Không thể cập nhật dữ liệu"),
                    Localization.text(exception.getMessage()));
        } catch (UnsupportedOperationException exception) {
            showInformation(Localization.text("Thao tác chưa hỗ trợ"),
                    Localization.text(exception.getMessage()));
        }
    }

    private java.util.Optional<List<String>> createProductDialog(
            ModuleDefinition module,
            ModuleRow existingRow) {
        List<String> oldValues = existingRow == null ? List.of() : existingRow.values();
        List<ModuleRow> existingProducts = featureServices.forModule(module).findAll(module);
        TextField code = productTextField(module, oldValues, 0, "");
        if (existingRow == null) {
            code.setText(nextCatalogCode("SP", existingProducts, 0));
        }
        code.setEditable(false);
        TextField name = productTextField(module, oldValues, 1, "");
        SearchableChoiceField dosageForm = productChoiceField(
                productChoiceOptions(DOSAGE_FORM_OPTIONS, existingProducts, 3, productValue(oldValues, 3)),
                productValue(oldValues, 3), "Chọn hoặc nhập dạng bào chế");
        SearchableChoiceField unit = productChoiceField(
                productChoiceOptions(PRODUCT_UNIT_OPTIONS, existingProducts, 4, productValue(oldValues, 4)),
                productValue(oldValues, 4), "Chọn hoặc nhập đơn vị");
        TextField price = productTextField(module, oldValues, 5, "");
        restrictUsdAmountInput(price);
        price.setPromptText("USD");
        if (oldValues.size() > 5 && !oldValues.get(5).isBlank()) {
            price.setText(exchangeRateService.convertVndToUsd(new BigDecimal(oldValues.get(5)))
                    .setScale(2, java.math.RoundingMode.HALF_UP).toPlainString());
        }
        Spinner<Integer> minimumAge = new Spinner<>();
        SpinnerValueFactory.IntegerSpinnerValueFactory ageFactory =
                new SpinnerValueFactory.IntegerSpinnerValueFactory(
                        0, 120, parseProductMinimumAge(productValue(oldValues, 9)));
        ageFactory.setConverter(new StringConverter<>() {
            @Override
            public String toString(Integer value) {
                return value == null ? "" : value.toString();
            }

            @Override
            public Integer fromString(String value) {
                return parseProductMinimumAge(value);
            }
        });
        minimumAge.setValueFactory(ageFactory);
        minimumAge.setEditable(true);
        minimumAge.getEditor().setTextFormatter(new TextFormatter<String>(change ->
                isValidProductAgeInput(change.getControlNewText()) ? change : null));
        minimumAge.setMaxWidth(Double.MAX_VALUE);
        minimumAge.getStyleClass().add("form-spinner");
        minimumAge.getEditor().getStyleClass().add("spinner-editor");

        List<String> categoryNames = new ArrayList<>();
        ModuleDefinition categoriesModule = moduleDefinition("UC-07");
        for (ModuleRow row : featureServices.forModule(categoriesModule).findAll(categoriesModule)) {
            if (row.values().size() >= 3 && isActiveOption(row.values().get(2))) {
                categoryNames.add(row.values().get(0));
            }
        }
        String oldCategory = productValue(oldValues, 2);
        if (!oldCategory.isBlank() && !categoryNames.contains(oldCategory)) {
            categoryNames.add(oldCategory);
        }
        SearchableChoiceField category = new SearchableChoiceField(
                categoryNames, oldCategory, Localization.text("Chọn hoặc tìm danh mục"), false);

        String oldSupplierValue = singleSupplierValue(productValue(oldValues, 8));
        ModuleDefinition suppliersModule = moduleDefinition("UC-09");
        List<ModuleRow> supplierRows =
                featureServices.forModule(suppliersModule).findAll(suppliersModule);
        List<String> supplierNames = new ArrayList<>();
        for (ModuleRow row : supplierRows) {
            if (row.values().size() >= 6
                    && (isActiveOption(row.values().get(5)) || oldSupplierValue.equals(row.values().get(1)))) {
                supplierNames.add(row.values().get(1));
            }
        }
        if (!oldSupplierValue.isBlank() && !supplierNames.contains(oldSupplierValue)) {
            supplierNames.add(oldSupplierValue);
        }
        supplierNames.sort(String.CASE_INSENSITIVE_ORDER);
        SearchableChoiceField supplier = new SearchableChoiceField(
                supplierNames, oldSupplierValue, Localization.text("Chọn hoặc tìm nhà cung cấp"), false);

        ToggleGroup prescriptionOptionsGroup = new ToggleGroup();
        RadioButton prescriptionRequired = new RadioButton(Localization.text("Kê đơn"));
        RadioButton nonPrescription = new RadioButton(Localization.text("Không kê đơn"));
        prescriptionRequired.setToggleGroup(prescriptionOptionsGroup);
        nonPrescription.setToggleGroup(prescriptionOptionsGroup);
        String oldPrescription = productValue(oldValues, 6);
        prescriptionRequired.setSelected("YES".equalsIgnoreCase(oldPrescription)
                || "TRUE".equalsIgnoreCase(oldPrescription)
                || "Có".equalsIgnoreCase(oldPrescription));
        if (!prescriptionRequired.isSelected()) {
            nonPrescription.setSelected(true);
        }
        ToggleGroup statusOptionsGroup = new ToggleGroup();
        RadioButton active = new RadioButton(Localization.text("Đang hoạt động"));
        RadioButton inactive = new RadioButton(Localization.text("Ngừng hoạt động"));
        active.setToggleGroup(statusOptionsGroup);
        inactive.setToggleGroup(statusOptionsGroup);
        String oldStatus = productValue(oldValues, 7);
        boolean isProductActive = !"INACTIVE".equalsIgnoreCase(oldStatus)
                && !"Ngừng hoạt động".equalsIgnoreCase(oldStatus);
        (isProductActive ? active : inactive).setSelected(true);
        HBox prescriptionOptions = new HBox(12, prescriptionRequired, nonPrescription);
        prescriptionOptions.setAlignment(Pos.CENTER_LEFT);
        HBox statusOptions = new HBox(12, active, inactive);
        statusOptions.setAlignment(Pos.CENTER_LEFT);

        GridPane fields = new GridPane();
        fields.setHgap(16);
        fields.setVgap(12);
        fields.setPadding(new Insets(12, 0, 8, 0));
        Node[] inputs = {
                code, name, category, dosageForm, unit, price, prescriptionOptions, statusOptions, supplier, minimumAge
        };
        for (int index = 0; index < inputs.length; index++) {
            String labelText = Localization.text(module.formFields().get(index));
            Node label = List.of(1, 2, 4, 5, 8).contains(index)
                    ? requiredFieldLabel(labelText, inputs[index])
                    : catalogFieldLabel(labelText, inputs[index]);
            fields.add(label, 0, index);
            fields.add(inputs[index], 1, index);
            GridPane.setHgrow(inputs[index], Priority.ALWAYS);
        }

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle(Localization.text(existingRow == null
                ? module.actionLabel() : "Chỉnh sửa") + (existingRow == null ? "" : " · " + module.title()));
        dialog.setHeaderText(module.title());
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.CANCEL, ButtonType.OK);
        dialog.getDialogPane().getStyleClass().add("form-dialog");
        Label validationMessage = new Label();
        validationMessage.getStyleClass().add("form-error");
        validationMessage.setTextFill(javafx.scene.paint.Color.web("#B91C1C"));
        validationMessage.setWrapText(true);
        validationMessage.setManaged(false);
        validationMessage.setVisible(false);
        ScrollPane formScroll = new ScrollPane(new VBox(10, fields, validationMessage));
        formScroll.setFitToWidth(true);
        formScroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        formScroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        formScroll.setPrefViewportHeight(520);
        formScroll.setMinHeight(0);
        dialog.getDialogPane().setContent(formScroll);
        dialog.getDialogPane().setPrefWidth(680);
        dialog.getDialogPane().setPrefHeight(570);
        dialog.setResultConverter(button -> button == ButtonType.OK ? ButtonType.OK : null);
        Button okButton = (Button) dialog.getDialogPane().lookupButton(ButtonType.OK);
        okButton.addEventFilter(ActionEvent.ACTION, event -> {
            try {
                List<String> values = productFormValues(
                        code, name, category, dosageForm, unit, price, prescriptionRequired, active,
                        supplier, minimumAge, oldValues);
                String validationError = validateProductForm(module, existingRow, values);
                if (validationError != null) {
                    validationMessage.setText(Localization.text(validationError));
                    validationMessage.setManaged(true);
                    validationMessage.setVisible(true);
                    javafx.application.Platform.runLater(
                            () -> formScroll.setVvalue(formScroll.getVmax()));
                    event.consume();
                }
            } catch (IllegalArgumentException | IllegalStateException | SecurityException
                     | DataAccessException exception) {
                validationMessage.setText(Localization.text(exception.getMessage()));
                validationMessage.setManaged(true);
                validationMessage.setVisible(true);
                javafx.application.Platform.runLater(
                        () -> formScroll.setVvalue(formScroll.getVmax()));
                event.consume();
            }
        });
        return dialog.showAndWait()
                .filter(ButtonType.OK::equals)
                .map(ignored -> productFormValues(
                        code, name, category, dosageForm, unit, price, prescriptionRequired, active,
                        supplier, minimumAge, oldValues));
    }

    private List<String> productFormValues(
            TextField code,
            TextField name,
            SearchableChoiceField category,
            SearchableChoiceField dosageForm,
            SearchableChoiceField unit,
            TextField price,
            RadioButton prescriptionRequired,
            RadioButton active,
            SearchableChoiceField supplier,
            Spinner<Integer> minimumAge,
            List<String> oldValues) {
        BigDecimal priceUsd = RelationalFeatureModuleDAO.parseUnitPrice(price.getText());
        BigDecimal priceVnd = exchangeRateService.convertUsdToVnd(priceUsd)
                .setScale(2, java.math.RoundingMode.HALF_UP);
        RelationalFeatureModuleDAO.parseUnitPrice(priceVnd.toPlainString());
        return List.of(
                code.getText().trim(),
                name.getText().trim(),
                category.value(),
                dosageForm.value(),
                unit.value(),
                priceVnd.toPlainString(),
                prescriptionRequired.isSelected() ? "Yes" : "No",
                active.isSelected() ? "ACTIVE" : "INACTIVE",
                supplier.value(),
                minimumAge.getValue().toString(),
                productValue(oldValues, 10),
                "");
    }

    private String validateProductForm(
            ModuleDefinition module, ModuleRow existingRow, List<String> values) {
        if (values.get(0).isBlank() || values.get(1).isBlank()
                || values.get(2).isBlank() || values.get(4).isBlank()) {
            return "Tên sản phẩm, danh mục và đơn vị tính là bắt buộc.";
        }
        if (!values.get(0).matches("SP\\d{4}")) {
            return Localization.text("Mã sản phẩm phải có định dạng SP + 4 chữ số (ví dụ SP0001).");
        }
        if (values.get(0).length() > 30 || values.get(1).length() > 180
                || values.get(3).length() > 80 || values.get(4).length() > 30) {
            return "Mã, tên, dạng bào chế hoặc đơn vị sản phẩm vượt quá độ dài cho phép.";
        }
        if (values.get(8).isBlank()) {
            return "Mỗi sản phẩm phải có ít nhất một nhà cung cấp.";
        }
        BigDecimal sellingPrice;
        try {
            sellingPrice = RelationalFeatureModuleDAO.parseUnitPrice(values.get(5));
        } catch (IllegalArgumentException exception) {
            return exception.getMessage();
        }
        if (sellingPrice.signum() <= 0) {
            return "Giá bán là bắt buộc và phải lớn hơn 0.";
        }
        try {
            int minimumAge = values.get(9).isBlank() ? 0 : Integer.parseInt(values.get(9));
            if (minimumAge < 0 || minimumAge > 120) {
                return "Tuổi tối thiểu phải là số nguyên từ 0 đến 120.";
            }
        } catch (NumberFormatException exception) {
            return "Tuổi tối thiểu phải là số nguyên từ 0 đến 120.";
        }
        UUID existingId = existingRow == null ? null : existingRow.id();
        boolean duplicateCode = featureServices.forModule(module).findAll(module).stream()
                .anyMatch(row -> !row.id().equals(existingId)
                        && row.values().get(0).trim().equalsIgnoreCase(values.get(0)));
        return duplicateCode ? "Mã sản phẩm này đã tồn tại." : null;
    }

    private TextField productTextField(
            ModuleDefinition module, List<String> values, int index, String defaultValue) {
        TextField field = new TextField(values.size() > index ? values.get(index) : defaultValue);
        field.getStyleClass().add("text-input");
        field.setPromptText(Localization.text(module.formFields().get(index)));
        return field;
    }

    static boolean isRequiredFormField(String moduleId, int index) {
        return "UC-02".equals(moduleId) && index <= 3
                || "UC-03".equals(moduleId) && index <= 3
                || "UC-04".equals(moduleId) && index <= 2
                || "UC-07".equals(moduleId) && index == 0
                || "UC-09".equals(moduleId) && index <= 1;
    }

    private static Label catalogFieldLabel(String labelText, Node input) {
        Label label = new Label(labelText);
        label.getStyleClass().add("field-label");
        label.setLabelFor(input);
        return label;
    }

    private static Node requiredFieldLabel(String labelText, Node input) {
        Label label = catalogFieldLabel(labelText, input);
        return new HBox(3, label, requiredMarker());
    }

    private static Label requiredMarker() {
        Label marker = new Label("*");
        marker.getStyleClass().add("required-marker");
        marker.setTextFill(javafx.scene.paint.Color.web("#B91C1C"));
        return marker;
    }

    private static Node supplierContactRequirementHint() {
        Label hint = new Label(Localization.text("Nhà cung cấp cần có ít nhất số điện thoại hoặc email."));
        hint.getStyleClass().add("helper-text");
        return new HBox(4, requiredMarker(), hint);
    }

    private SearchableChoiceField productChoiceField(
            List<String> options, String initialValue, String prompt) {
        return new SearchableChoiceField(options, initialValue, prompt, true);
    }

    static List<String> productChoiceOptions(
            List<String> predefinedOptions,
            List<ModuleRow> existingProducts,
            int valueIndex,
            String currentValue) {
        Map<String, String> options = new LinkedHashMap<>();
        predefinedOptions.forEach(option -> addProductChoiceOption(options, option));
        for (ModuleRow product : existingProducts) {
            if (product.values().size() > valueIndex) {
                addProductChoiceOption(options, product.values().get(valueIndex));
            }
        }
        addProductChoiceOption(options, currentValue);
        return List.copyOf(options.values());
    }

    private static void addProductChoiceOption(Map<String, String> options, String value) {
        String option = value == null ? "" : value.trim();
        if (!option.isEmpty()) {
            options.putIfAbsent(normalizeProductSearch(option), option);
        }
    }

    private void restrictUsdAmountInput(TextField field) {
        field.setTextFormatter(new TextFormatter<String>(change ->
                USD_AMOUNT_INPUT.matcher(change.getControlNewText()).matches() ? change : null));
    }

    private void restrictSupplierPhoneInput(TextField field) {
        field.setTextFormatter(new TextFormatter<String>(change ->
                isValidSupplierPhoneInput(change.getControlNewText()) ? change : null));
    }

    static int parseProductMinimumAge(String value) {
        if (value == null || value.isBlank()) {
            return 0;
        }
        try {
            int age = Integer.parseInt(value.trim());
            if (age < 0 || age > 120) {
                throw new IllegalArgumentException("Tuổi tối thiểu phải là số nguyên từ 0 đến 120.");
            }
            return age;
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("Tuổi tối thiểu phải là số nguyên từ 0 đến 120.", exception);
        }
    }

    static boolean isValidProductAgeInput(String value) {
        return value != null && (value.isEmpty()
                || value.matches("\\d{1,3}") && Integer.parseInt(value) <= 120);
    }

    static boolean isValidSupplierPhoneInput(String value) {
        return value != null && (value.isEmpty() || value.equals("+")
                || value.matches("\\+?[0-9][0-9 ()-]{0,18}"));
    }

    static String nextCatalogCode(String prefix, List<ModuleRow> rows, int codeIndex) {
        Pattern pattern = Pattern.compile("^" + Pattern.quote(prefix) + "(\\d+)$");
        long highest = 0;
        for (ModuleRow row : rows) {
            if (row.values().size() <= codeIndex) {
                continue;
            }
            Matcher matcher = pattern.matcher(row.values().get(codeIndex).trim());
            if (matcher.matches()) {
                try {
                    highest = Math.max(highest, Long.parseLong(matcher.group(1)));
                } catch (NumberFormatException exception) {
                    throw new IllegalStateException("The " + prefix + " code sequence is out of range.", exception);
                }
            }
        }
        if (highest >= 9999) {
            throw new IllegalStateException("No four-digit " + prefix + " codes remain.");
        }
        return prefix + String.format(Locale.ROOT, "%04d", highest + 1);
    }

    static boolean isValidUsdAmountInput(String value) {
        return value != null && USD_AMOUNT_INPUT.matcher(value).matches();
    }

    private String productValue(List<String> values, int index) {
        return values.size() > index ? values.get(index) : "";
    }

    static String singleSupplierValue(String supplierValue) {
        if (supplierValue == null || supplierValue.isBlank()) {
            return "";
        }
        return java.util.Arrays.stream(supplierValue.split("\\s*\\|\\s*"))
                .map(String::trim)
                .filter(value -> !value.isEmpty())
                .findFirst()
                .orElse("");
    }

    private boolean isActiveOption(String value) {
        return "ACTIVE".equalsIgnoreCase(value)
                || "Active".equalsIgnoreCase(value)
                || "Đang hoạt động".equalsIgnoreCase(value)
                || "Đang hợp tác".equalsIgnoreCase(value);
    }

    private static ModuleDefinition moduleDefinition(String moduleId) {
        return ModuleCatalog.MODULES.stream()
                .filter(module -> module.id().equals(moduleId))
                .findFirst()
                .orElseThrow();
    }

    private java.util.Optional<List<String>> createCustomerDialog(ModuleRow existingRow) {
        List<String> oldValues = existingRow == null ? List.of() : existingRow.values();
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle(Localization.text(existingRow == null ? "Thêm khách hàng" : "Chỉnh sửa khách hàng"));
        dialog.setHeaderText(Localization.text(existingRow == null
                ? "Tạo hồ sơ khách hàng" : "Hồ sơ khách hàng"));
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.CANCEL, ButtonType.OK);
        localizeSalesDialogButtons(dialog);
        dialog.getDialogPane().getStyleClass().add("form-dialog");

        TextField name = customerTextField(oldValues, 1);
        TextField phone = customerTextField(oldValues, 2);
        TextField email = customerTextField(oldValues, 3);
        CustomerBirthDateFields dateOfBirth = customerBirthDateFields(oldValues, 8);
        TextArea allergies = new TextArea(oldValues.isEmpty() ? "" : oldValues.get(4));
        allergies.setPromptText(Localization.text("Mỗi dòng: một chất dị ứng"));
        allergies.setPrefRowCount(4);
        allergies.setWrapText(true);
        allergies.getStyleClass().add("text-input");
        CheckBox blocked = new CheckBox(Localization.text("Hạn chế bán"));
        CheckBox archived = new CheckBox(Localization.text("Lưu trữ hồ sơ"));
        blocked.setDisable(userRole == UserRole.STAFF);
        archived.setDisable(userRole == UserRole.STAFF);
        String oldStatus = oldValues.isEmpty() ? "ACTIVE" : oldValues.get(6);
        blocked.setSelected(oldStatus.equals("BLOCKED") || oldStatus.equals("ARCHIVED_BLOCKED"));
        archived.setSelected(oldStatus.equals("ARCHIVED") || oldStatus.equals("ARCHIVED_BLOCKED"));
        TextField reason = customerTextField(oldValues, 7);
        reason.setPromptText(Localization.text("Bắt buộc nếu hạn chế bán"));
        reason.setDisable(userRole == UserRole.STAFF);

        GridPane fields = new GridPane();
        fields.setHgap(16);
        fields.setVgap(12);
        fields.setPadding(new Insets(12, 0, 8, 0));
        addCustomerProfileFields(fields, name, phone, email, dateOfBirth);
        addCustomerField(fields, 3, "Chất dị ứng", allergies);
        addCustomerField(fields, 4, "Trạng thái", new VBox(8, blocked, archived));
        Label reasonLabel = catalogFieldLabel(Localization.text("Lý do hạn chế"), reason);
        Label reasonMarker = requiredMarker();
        reasonMarker.visibleProperty().bind(blocked.selectedProperty());
        reasonMarker.managedProperty().bind(blocked.selectedProperty());
        addCustomerField(fields, 5, new HBox(3, reasonLabel, reasonMarker), reason);
        if (!oldValues.isEmpty()) {
            String points = NumberFormat.getIntegerInstance(Localization.isEnglish()
                            ? Locale.US : Locale.forLanguageTag("vi-VN"))
                    .format(Long.parseLong(oldValues.get(5)));
            Label loyaltyPoints = new Label(Localization.text("Điểm hiện có: ") + points);
            loyaltyPoints.getStyleClass().add("helper-text");
            addCustomerField(fields, 6, "Điểm", loyaltyPoints);
        }

        Label validationMessage = dialogErrorLabel();
        Label note = new Label(Localization.text("Mỗi chất dị ứng nhập trên một dòng."));
        note.getStyleClass().add("helper-text");
        VBox content = new VBox(12, validationMessage, fields, note);
        dialog.getDialogPane().setContent(content);
        dialog.getDialogPane().setPrefWidth(680);

        javafx.scene.Node okButton = dialog.getDialogPane().lookupButton(ButtonType.OK);
        okButton.addEventFilter(ActionEvent.ACTION, event -> {
            String validationError = validateCustomerForm(
                    name, phone, email, dateOfBirth, blocked.isSelected(), reason.getText());
            if (!validationError.isEmpty()) {
                validationMessage.setText(Localization.text(validationError));
                event.consume();
            }
        });
        dialog.setResultConverter(button -> button == ButtonType.OK ? ButtonType.OK : null);
        return dialog.showAndWait()
                .filter(ButtonType.OK::equals)
                .map(ignored -> {
                    String status = blocked.isSelected()
                            ? (archived.isSelected() ? "ARCHIVED_BLOCKED" : "BLOCKED")
                            : (archived.isSelected() ? "ARCHIVED" : "ACTIVE");
                    return List.of(
                            oldValues.isEmpty() ? "" : oldValues.get(0),
                            name.getText().trim(),
                            phone.getText().trim(),
                            email.getText().trim(),
                            allergies.getText().trim(),
                            oldValues.isEmpty() ? "0" : oldValues.get(5),
                            status,
                            reason.getText().trim(),
                            dateOfBirth.value());
                });
    }

    private void editCustomerRow(
            ModuleDefinition module,
            FeatureModuleService featureService,
            RenderedTable renderedTable,
            ModuleRow selectedRow) {
        ModuleRow draft = selectedRow;
        while (true) {
            java.util.Optional<List<String>> submitted = createCustomerDialog(draft);
            if (submitted.isEmpty()) {
                return;
            }
            List<String> values = submitted.orElseThrow();
            try {
                if (selectedRow == null) {
                    featureService.create(module, values);
                } else if (userRole == UserRole.STAFF
                        || values.subList(6, 8).equals(selectedRow.values().subList(6, 8))) {
                    featureServices.customerLoyaltyService().updateProfile(selectedRow.id(), values);
                } else {
                    featureService.update(module, selectedRow.id(), values);
                }
                refreshRows(renderedTable, featureService, module);
                return;
            } catch (IllegalArgumentException | IllegalStateException
                     | java.util.NoSuchElementException
                     | vn.ninhkieupharma.pharmacy.common.dao.DataAccessException exception) {
                showSalesError(Localization.text("Không thể cập nhật dữ liệu"), Localization.text(exception.getMessage()));
                draft = new ModuleRow(selectedRow == null ? UUID.randomUUID() : selectedRow.id(), values);
            } catch (UnsupportedOperationException exception) {
                showSalesError(Localization.text("Thao tác chưa hỗ trợ"), Localization.text(exception.getMessage()));
                draft = new ModuleRow(selectedRow == null ? UUID.randomUUID() : selectedRow.id(), values);
            }
        }
    }

    private TextField customerTextField(List<String> values, int index) {
        TextField field = new TextField();
        field.setText(values.size() > index ? values.get(index) : "");
        field.getStyleClass().add("text-input");
        return field;
    }

    private record CustomerBirthDateFields(HBox container, TextField day, TextField month, TextField year) {
        String value() {
            String dayText = day.getText().strip();
            String monthText = month.getText().strip();
            String yearText = year.getText().strip();
            if (yearText.isEmpty()) {
                if (!dayText.isEmpty() || !monthText.isEmpty()) {
                    throw new IllegalArgumentException("Cần nhập năm sinh khi đã nhập ngày hoặc tháng.");
                }
                return "";
            }
            if (!dayText.isEmpty() && monthText.isEmpty()) {
                throw new IllegalArgumentException("Cần nhập tháng sinh khi đã nhập ngày.");
            }

            String invalidDate = "Ngày sinh phải hợp lệ và không ở tương lai.";
            if (!yearText.matches("[0-9]{4}") || !monthText.matches("[0-9]{0,2}")
                    || !dayText.matches("[0-9]{0,2}")) {
                throw new IllegalArgumentException(invalidDate);
            }
            String value = yearText;
            if (!monthText.isEmpty()) {
                value += "-" + (monthText.length() == 1 ? "0" : "") + monthText;
            }
            if (!dayText.isEmpty()) {
                value += "-" + (dayText.length() == 1 ? "0" : "") + dayText;
            }
            try {
                return CustomerBirthDate.parse(value).format();
            } catch (IllegalArgumentException exception) {
                throw new IllegalArgumentException(invalidDate, exception);
            }
        }
    }

    private CustomerBirthDateFields customerBirthDateFields(List<String> values, int index) {
        String birthDate = values.size() > index ? values.get(index) : "";
        List<String> parts = List.of(birthDate.split("-", -1));
        TextField day = customerBirthDatePart(parts, 2, "customer-birth-day");
        TextField month = customerBirthDatePart(parts, 1, "customer-birth-month");
        TextField year = customerBirthDatePart(parts, 0, "customer-birth-year");
        HBox inputs = new HBox(10,
                customerLabeledInput(Localization.isEnglish() ? "Day" : "Ngày", day),
                customerLabeledInput(Localization.text("Tháng"), month),
                customerLabeledInput(Localization.text("Năm"), year));
        return new CustomerBirthDateFields(inputs, day, month, year);
    }

    private TextField customerBirthDatePart(List<String> parts, int index, String id) {
        TextField field = customerTextField(parts, index);
        field.setId(id);
        field.setPrefColumnCount(5);
        return field;
    }

    private void addCustomerProfileFields(GridPane fields, TextField name, TextField phone, TextField email,
                                          CustomerBirthDateFields dateOfBirth) {
        addCustomerField(fields, 0, requiredFieldLabel(Localization.text("Họ và tên"), name), name);

        VBox phoneInput = customerLabeledInput(Localization.text("Điện thoại"), phone);
        VBox emailInput = customerLabeledInput(Localization.text("Email"), email);
        HBox.setHgrow(phoneInput, Priority.ALWAYS);
        HBox.setHgrow(emailInput, Priority.ALWAYS);
        HBox contacts = new HBox(10, phoneInput, emailInput);
        addCustomerField(fields, 1,
                requiredFieldLabel(Localization.text("Điện thoại hoặc email"), phone), contacts);
        addCustomerField(fields, 2, "Ngày sinh", dateOfBirth.container());
    }

    private VBox customerLabeledInput(String labelText, TextField input) {
        return new VBox(4, formFieldLabel(labelText, input), input);
    }

    static Label formFieldLabel(String labelText, Node input) {
        Label label = new Label(labelText);
        label.getStyleClass().add("field-label");
        label.setLabelFor(input);
        return label;
    }

    private void addCustomerField(GridPane fields, int row, String labelText, Node input) {
        Label label = new Label(Localization.text(labelText));
        label.getStyleClass().add("field-label");
        addCustomerField(fields, row, label, input);
    }

    private void addCustomerField(GridPane fields, int row, Node label, Node input) {
        fields.add(label, 0, row);
        fields.add(input, 1, row);
        GridPane.setHgrow(input, Priority.ALWAYS);
    }

    private String validateCustomerForm(
            TextField name, TextField phone, TextField email, CustomerBirthDateFields dateOfBirth,
            boolean blocked, String reason) {
        if (name.getText().isBlank()) {
            return "Tên khách hàng là bắt buộc.";
        }
        String normalizedPhone = normalizeCustomerPhone(phone.getText());
        if (!normalizedPhone.isEmpty() && !isValidCustomerPhone(normalizedPhone)) {
            return "Số điện thoại cần có từ 7 đến 15 chữ số.";
        }
        String emailValue = email.getText().trim();
        if (!emailValue.isEmpty() && !emailValue.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            return "Email không hợp lệ.";
        }
        if (normalizedPhone.isEmpty() && emailValue.isEmpty()) {
            return "Cần nhập số điện thoại hoặc email của khách hàng.";
        }
        if (blocked && reason.isBlank()) {
            return "Cần nhập lý do khi hạn chế bán.";
        }
        try {
            dateOfBirth.value();
        } catch (IllegalArgumentException exception) {
            return exception.getMessage();
        }
        return "";
    }

    private static String normalizeCustomerPhone(String phone) {
        return phone.replaceAll("[\\s().-]", "");
    }

    private static boolean isValidCustomerPhone(String normalizedPhone) {
        return normalizedPhone.matches("\\+?[0-9]{7,15}");
    }

    private String customerStatusLabel(String status) {
        return switch (status) {
            case "BLOCKED" -> Localization.text("Hạn chế bán");
            case "ARCHIVED" -> Localization.text("Đã lưu trữ");
            case "ARCHIVED_BLOCKED" -> Localization.text("Đã lưu trữ · hạn chế bán");
            default -> Localization.text("Đang hoạt động");
        };
    }

    private void showCustomerHistory(ModuleRow customer) {
        CustomerLoyaltyService customerService = featureServices.customerLoyaltyService();
        List<ModuleRow> purchases;
        List<ModuleRow> loyalty;
        try {
            purchases = customerService.findPurchaseHistory(customer.id());
            loyalty = customerService.findLoyaltyHistory(customer.id());
        } catch (vn.ninhkieupharma.pharmacy.common.dao.DataAccessException | UnsupportedOperationException exception) {
            showSalesError(Localization.text("Không thể tải lịch sử khách hàng"),
                    Localization.text(exception.getMessage()));
            return;
        }

        TableView<ModuleRow> purchasesTable = createCustomerHistoryTable(
                List.of("Mã hóa đơn", "Ngày giao dịch", "Tổng tiền", "Trạng thái"),
                purchases, "Khách hàng chưa có giao dịch.", false);
        Tab purchasesTab = new Tab(Localization.text("Lịch sử mua"), purchasesTable);
        Tab loyaltyTab = new Tab(Localization.text("Lịch sử điểm"), createCustomerHistoryTable(
                List.of("Mã hóa đơn", "Ngày giao dịch", "Loại giao dịch", "Điểm thay đổi"),
                loyalty, "Khách hàng chưa có giao dịch điểm.", true));
        TabPane tabs = new TabPane(purchasesTab, loyaltyTab);
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle(Localization.text("Lịch sử mua và điểm"));
        dialog.setHeaderText(customer.values().get(1));
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);
        localizeSalesDialogButtons(dialog);
        dialog.getDialogPane().getStyleClass().add("form-dialog");
        dialog.getDialogPane().setContent(tabs);
        dialog.getDialogPane().setPrefSize(760, 420);
        Runnable refreshPage = refreshMoney;
        refreshMoney = () -> {
            refreshPage.run();
            purchasesTable.refresh();
        };
        try {
            dialog.showAndWait();
        } finally {
            refreshMoney = refreshPage;
        }
    }

    private TableView<ModuleRow> createCustomerHistoryTable(
            List<String> columns, List<ModuleRow> rows, String emptyMessage, boolean loyaltyHistory) {
        TableView<ModuleRow> historyTable = new TableView<>(FXCollections.observableArrayList(rows));
        historyTable.getStyleClass().add("data-table");
        historyTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        Locale locale = Localization.isEnglish() ? Locale.US : Locale.forLanguageTag("vi-VN");
        NumberFormat numberFormat = NumberFormat.getNumberInstance(locale);
        for (int index = 0; index < columns.size(); index++) {
            final int columnIndex = index;
            TableColumn<ModuleRow, String> column = new TableColumn<>(Localization.text(columns.get(index)));
            column.setCellValueFactory(cell -> {
                String value = cell.getValue().values().get(columnIndex);
                if (loyaltyHistory) {
                    if (columnIndex == 2) {
                        value = Localization.text(value);
                    } else if (columnIndex == 3) {
                        long change = Long.parseLong(value);
                        value = (change > 0 ? "+" : "") + numberFormat.format(change);
                    }
                } else if (columnIndex == 2) {
                    value = formatSaleMoney(new BigDecimal(value));
                } else if (columnIndex == 3) {
                    value = Localization.saleStatusText(value);
                }
                return new javafx.beans.property.ReadOnlyStringWrapper(Localization.text(value));
            });
            historyTable.getColumns().add(column);
        }
        Label emptyState = new Label(Localization.text(emptyMessage));
        emptyState.getStyleClass().add("table-empty-state");
        historyTable.setPlaceholder(emptyState);
        return historyTable;
    }

    private record TierInput(TextField threshold, TextField rate) {
    }

    private void showPromotionDetails(ModuleDefinition module, ModuleRow row) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle(Localization.text("Xem chi tiết"));
        dialog.setHeaderText(row.values().get(0) + " · " + row.values().get(1));
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);
        localizeSalesDialogButtons(dialog);
        dialog.getDialogPane().getStyleClass().add("form-dialog");

        GridPane fields = new GridPane();
        fields.setHgap(16);
        fields.setVgap(10);
        fields.setPadding(new Insets(10));
        for (int index = 0; index < module.columns().size(); index++) {
            Label title = new Label(Localization.text(module.columns().get(index)));
            title.getStyleClass().add("field-label");
            Label value = new Label(formatPromotionColumn(row, index));
            value.setWrapText(true);
            fields.addRow(index, title, value);
            GridPane.setHgrow(value, Priority.ALWAYS);
        }
        ScrollPane scroll = new ScrollPane(fields);
        scroll.setFitToWidth(true);
        scroll.getStyleClass().add("edge-to-edge");
        dialog.getDialogPane().setContent(scroll);
        dialog.getDialogPane().setPrefWidth(640);
        dialog.showAndWait();
    }

    private java.util.Optional<List<String>> createPromotionDialog(
            ModuleDefinition module, PromotionsLoyaltyService service, ModuleRow existingRow) {
        SalesMoney money = SalesMoney.capture(exchangeRateService);
        if (!money.available()) {
            showSalesError(
                    Localization.text("Tỷ giá USD/VNĐ"),
                    Localization.text("Tỷ giá chưa sẵn sàng"));
            return java.util.Optional.empty();
        }

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle(existingRow == null
                ? Localization.text(module.actionLabel())
                : Localization.text("Chỉnh sửa") + " · " + module.title());
        dialog.setHeaderText(module.title());
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.CANCEL, ButtonType.OK);
        localizeSalesDialogButtons(dialog);
        dialog.getDialogPane().getStyleClass().add("form-dialog");

        List<String> oldValues = existingRow == null ? List.of() : existingRow.values();
        LocalDate today = VietnamDate.today();
        TextField code = promotionTextField(oldValues, 0, "KM" + today.toString().replace("-", ""));
        TextField name = promotionTextField(oldValues, 1, "");
        TextField discount = promotionTextField(oldValues, 2, "0");
        BigDecimal redemptionVnd = new BigDecimal(oldValues.isEmpty() ? "1000" : oldValues.get(7));
        TextField redemptionValue = promotionMoneyInput(redemptionVnd, money);

        DatePicker accrualStart = promotionDatePicker(oldValues, 3, today);
        DatePicker redemptionStart = promotionDatePicker(oldValues, 4, today);
        DatePicker accrualEnd = promotionDatePicker(oldValues, 5, today);
        DatePicker redemptionEnd = promotionDatePicker(oldValues, 6, today);
        Label status = new Label(Localization.text(PromotionStatus.PENDING.label()));

        GridPane fields = new GridPane();
        fields.setHgap(16);
        fields.setVgap(10);
        fields.setPadding(new Insets(10, 0, 0, 0));
        addPromotionField(fields, 0, "Mã chương trình", code);
        addPromotionField(fields, 1, "Tên chương trình", name);
        addPromotionField(fields, 2, "Giảm giá (%)", discount);
        addPromotionField(fields, 3, "Bắt đầu tích điểm", accrualStart);
        addPromotionField(fields, 4, "Bắt đầu đổi điểm", redemptionStart);
        addPromotionField(fields, 5, "Kết thúc tích điểm", accrualEnd);
        addPromotionField(fields, 6, "Kết thúc đổi điểm", redemptionEnd);
        addPromotionField(fields, 7, Localization.text("Giá trị quy đổi mỗi điểm")
                + " (" + money.currency() + ")", redemptionValue);
        fields.addRow(8, formFieldLabel(Localization.text("Trạng thái"), status), status);

        VBox tierInputs = new VBox(8);
        List<TierInput> tiers = new ArrayList<>();
        if (oldValues.isEmpty()) {
            addTierInput(tierInputs, tiers, BigDecimal.ZERO, "1", money);
        } else if (!oldValues.get(8).isBlank()) {
            for (String encoded : oldValues.get(8).split(";")) {
                String[] parts = encoded.split(":", -1);
                addTierInput(tierInputs, tiers, new BigDecimal(parts[0]), parts[1], money);
            }
        }
        Button addTier = new Button(Localization.text("Thêm bậc"));
        addTier.getStyleClass().add("button-secondary");
        addTier.setOnAction(event -> addTierInput(tierInputs, tiers, null, "", money));
        Node tierLabel = formFieldLabel(Localization.text("Bậc tích điểm"), addTier);
        VBox tierSection = new VBox(8, tierLabel, tierInputs, addTier);
        Label note = new Label(Localization.text(
                "Bậc có dạng: ngưỡng hóa đơn → phần trăm điểm. Điểm = hóa đơn cuối × phần trăm, làm tròn xuống.")
                + " " + Localization.text(
                "Điều kiện ngày: bắt đầu tích ≤ bắt đầu đổi ≤ kết thúc tích ≤ kết thúc đổi."));
        note.setWrapText(true);
        note.getStyleClass().add("helper-text");
        VBox content = new VBox(12, fields, tierSection, note);
        ScrollPane scrollPane = new ScrollPane(content);
        scrollPane.setFitToWidth(true);
        scrollPane.setPrefViewportHeight(560);
        scrollPane.getStyleClass().add("edge-to-edge");
        Label validationMessage = dialogErrorLabel();
        dialog.getDialogPane().setContent(new VBox(8, validationMessage, scrollPane));
        VBox.setVgrow(scrollPane, Priority.ALWAYS);
        dialog.getDialogPane().setPrefWidth(720);
        dialog.getDialogPane().setPrefHeight(680);
        dialog.setResultConverter(button -> button == ButtonType.OK ? ButtonType.OK : null);

        Button okButton = (Button) dialog.getDialogPane().lookupButton(ButtonType.OK);
        okButton.addEventFilter(ActionEvent.ACTION, event -> {
            try {
                List<String> values = promotionValues(
                        code, name, discount, accrualStart, redemptionStart,
                        accrualEnd, redemptionEnd, redemptionValue, tiers, money);
                boolean validateStart = existingRow == null
                        || !existingRow.values().get(3).equals(values.get(3));
                service.validateConfiguration(module, values, validateStart, existingRow);
            } catch (IllegalArgumentException | DataAccessException exception) {
                event.consume();
                validationMessage.setText(Localization.text(exception.getMessage()));
            }
        });
        return dialog.showAndWait().filter(ButtonType.OK::equals)
                .map(ignored -> promotionValues(
                        code, name, discount, accrualStart, redemptionStart,
                        accrualEnd, redemptionEnd, redemptionValue, tiers, money));
    }

    private TextField promotionTextField(List<String> values, int index, String defaultValue) {
        TextField input = new TextField(values.isEmpty() ? defaultValue : values.get(index));
        input.getStyleClass().add("text-input");
        return input;
    }

    private DatePicker promotionDatePicker(List<String> values, int index, LocalDate defaultDate) {
        DatePicker picker = new DatePicker(values.isEmpty()
                ? defaultDate : LocalDate.parse(values.get(index)));
        picker.getStyleClass().add("text-input");
        return picker;
    }

    private void addPromotionField(GridPane grid, int row, String labelText, Node input) {
        String localizedLabel = Localization.text(labelText);
        Node label = row <= 7
                ? requiredFieldLabel(localizedLabel, input)
                : formFieldLabel(localizedLabel, input);
        grid.add(label, 0, row);
        grid.add(input, 1, row);
        GridPane.setHgrow(input, Priority.ALWAYS);
        if (input instanceof TextField textField) {
            textField.setPromptText(localizedLabel);
        }
    }

    private void addTierInput(
            VBox container, List<TierInput> tiers, BigDecimal thresholdVnd, String rateValue, SalesMoney money) {
        String thresholdLabel = Localization.text("Ngưỡng hóa đơn tối thiểu") + " (" + money.currency() + ")";
        String rateLabel = Localization.text("Tỷ lệ điểm (%)");
        TextField threshold = promotionMoneyInput(thresholdVnd, money);
        threshold.setPromptText(thresholdLabel);
        TextField rate = new TextField(rateValue);
        rate.setPromptText(rateLabel);
        rate.getStyleClass().add("text-input");
        Button remove = new Button(Localization.text("Xóa bậc"));
        remove.getStyleClass().add("button-secondary");
        VBox thresholdField = new VBox(4, requiredFieldLabel(thresholdLabel, threshold), threshold);
        VBox rateField = new VBox(4, requiredFieldLabel(rateLabel, rate), rate);
        HBox row = new HBox(8, thresholdField, rateField, remove);
        row.setAlignment(Pos.BOTTOM_LEFT);
        HBox.setHgrow(thresholdField, Priority.ALWAYS);
        HBox.setHgrow(rateField, Priority.ALWAYS);
        TierInput tier = new TierInput(threshold, rate);
        tiers.add(tier);
        container.getChildren().add(row);
        remove.setOnAction(event -> {
            tiers.remove(tier);
            container.getChildren().remove(row);
        });
    }

    private TextField promotionMoneyInput(BigDecimal amountVnd, SalesMoney money) {
        TextField field = new TextField(amountVnd == null ? "" : formatInputMoney(amountVnd, money));
        field.setUserData(amountVnd);
        field.getStyleClass().add("text-input");
        return field;
    }

    private String formatInputMoney(BigDecimal vndAmount, SalesMoney money) {
        String value = money.displayAmount(vndAmount, 8).stripTrailingZeros().toPlainString();
        return money.english() ? value : value.replace('.', ',');
    }

    private List<String> promotionValues(
            TextField code,
            TextField name,
            TextField discount,
            DatePicker accrualStart,
            DatePicker redemptionStart,
            DatePicker accrualEnd,
            DatePicker redemptionEnd,
            TextField redemptionValue,
            List<TierInput> tiers,
            SalesMoney money) {
        BigDecimal redemptionVnd = promotionInputVnd(redemptionValue, 8, money);
        List<String> encodedTiers = new ArrayList<>();
        for (TierInput tier : tiers) {
            BigDecimal thresholdVnd = promotionInputVnd(tier.threshold(), 2, money);
            encodedTiers.add(thresholdVnd.toPlainString() + ":"
                    + parseDecimalInput(tier.rate()).toPlainString());
        }
        LocalDate start = requireDate(accrualStart, "Accrual start");
        LocalDate redemptionStartDate = requireDate(redemptionStart, "Redemption start");
        LocalDate end = requireDate(accrualEnd, "Accrual end");
        LocalDate redemptionEndDate = requireDate(redemptionEnd, "Redemption end");
        return List.of(
                code.getText().trim(),
                name.getText().trim(),
                parseDecimalInput(discount).toPlainString(),
                start.toString(),
                redemptionStartDate.toString(),
                end.toString(),
                redemptionEndDate.toString(),
                redemptionVnd.toPlainString(),
                String.join(";", encodedTiers),
                PromotionStatus.PENDING.name());
    }

    private BigDecimal promotionInputVnd(TextField input, int scale, SalesMoney money) {
        if (input.getUserData() instanceof BigDecimal previousVnd
                && formatInputMoney(previousVnd, money).equals(input.getText().trim())) {
            return previousVnd;
        }
        return money.toVnd(parseDecimalInput(input)).setScale(scale, RoundingMode.HALF_UP);
    }

    private BigDecimal parseDecimalInput(TextField input) {
        String text = normalizeDecimalInput(input.getText());
        try {
            return new BigDecimal(text);
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException(
                    Localization.text("Enter a valid decimal number: ") + text, exception);
        }
    }

    private String normalizeDecimalInput(String input) {
        String value = input == null ? "" : input.trim();
        if (Localization.isEnglish()) {
            if (value.contains(".") && value.contains(",")) {
                return value.replace(",", "");
            }
            if (value.matches("\\d{1,3}(,\\d{3})+")) {
                return value.replace(",", "");
            }
            return value.replace(',', '.');
        }
        if (value.contains(",") && value.contains(".")) {
            return value.replace(".", "").replace(',', '.');
        }
        if (value.matches("\\d{1,3}(\\.\\d{3})+")) {
            return value.replace(".", "");
        }
        return value.replace(',', '.');
    }

    private LocalDate requireDate(DatePicker picker, String field) {
        if (picker.getValue() == null) {
            throw new IllegalArgumentException(field + " is required.");
        }
        return picker.getValue();
    }

    private java.util.Optional<List<String>> createEmployeeAccountDialog(
            ModuleDefinition module, ModuleRow existingRow) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle(existingRow == null ? Localization.text(module.actionLabel())
                : Localization.text("Chỉnh sửa") + " · " + module.title());
        dialog.setHeaderText(module.title());
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.CANCEL, ButtonType.OK);
        dialog.getDialogPane().getStyleClass().add("form-dialog");

        GridPane fields = new GridPane();
        fields.setHgap(16);
        fields.setVgap(12);
        fields.setPadding(new Insets(12, 0, 8, 0));
        List<TextField> inputs = new ArrayList<>();
        for (int index = 0; index < 5; index++) {
            TextField input = new TextField();
            input.setPromptText(module.formFields().get(index));
            input.getStyleClass().add("text-input");
            if (existingRow != null) {
                input.setText(existingRow.values().get(index));
            }
            Node label = requiredFieldLabel(module.formFields().get(index), input);
            fields.add(label, 0, index);
            fields.add(input, 1, index);
            GridPane.setHgrow(input, Priority.ALWAYS);
            inputs.add(input);
        }

        String passwordLabelText = Localization.text("Mật khẩu");
        PasswordField password = new PasswordField();
        password.setPromptText(existingRow == null
                ? passwordLabelText
                : Localization.text("Để trống nếu không đổi mật khẩu"));
        password.getStyleClass().add("text-input");
        TextField visiblePassword = new TextField();
        visiblePassword.setPromptText(passwordLabelText);
        visiblePassword.getStyleClass().add("text-input");
        visiblePassword.textProperty().bindBidirectional(password.textProperty());
        visiblePassword.setVisible(false);
        visiblePassword.setManaged(false);
        StackPane passwordFields = new StackPane(password, visiblePassword);
        Button passwordVisibilityButton = new Button(Localization.text("Hiện"));
        passwordVisibilityButton.getStyleClass().add("button-secondary");
        passwordVisibilityButton.setOnAction(event -> {
            boolean showPassword = !visiblePassword.isVisible();
            visiblePassword.setVisible(showPassword);
            visiblePassword.setManaged(showPassword);
            password.setVisible(!showPassword);
            password.setManaged(!showPassword);
            passwordVisibilityButton.setText(Localization.text(showPassword ? "Ẩn" : "Hiện"));
            (showPassword ? visiblePassword : password).requestFocus();
        });
        Node passwordLabel = existingRow == null
                ? requiredFieldLabel(passwordLabelText, passwordFields)
                : catalogFieldLabel(passwordLabelText, passwordFields);
        HBox passwordEntry = new HBox(8, passwordFields, passwordVisibilityButton);
        HBox.setHgrow(passwordFields, Priority.ALWAYS);
        fields.add(passwordLabel, 0, 5);
        fields.add(passwordEntry, 1, 5);

        Label note = new Label(Localization.text(
                "Tài khoản mới luôn có vai trò Nhân viên; mật khẩu được lưu dưới dạng mã hóa."));
        note.setWrapText(true);
        note.getStyleClass().add("helper-text");
        dialog.getDialogPane().setContent(new VBox(12, fields, note));
        dialog.getDialogPane().setPrefWidth(680);
        java.util.function.Supplier<List<String>> accountValues = () -> List.of(
                inputs.get(0).getText().trim(),
                inputs.get(1).getText().trim(),
                inputs.get(2).getText().trim(),
                inputs.get(3).getText().trim(),
                inputs.get(4).getText().trim(),
                existingRow == null ? "STAFF" : existingRow.values().get(5),
                password.getText());
        Button okButton = (Button) dialog.getDialogPane().lookupButton(ButtonType.OK);
        okButton.addEventFilter(ActionEvent.ACTION, event -> {
            try {
                vn.ninhkieupharma.pharmacy.common.dao.RelationalFeatureModuleDAO
                        .validateEmployeeAccountFields(accountValues.get());
                if (existingRow == null && password.getText().isBlank()) {
                    throw new IllegalArgumentException("Mật khẩu không được để trống.");
                }
            } catch (IllegalArgumentException error) {
                event.consume();
                showInformation(Localization.text("Dữ liệu không hợp lệ"), Localization.text(error.getMessage()));
            }
        });
        dialog.setResultConverter(button -> button == ButtonType.OK ? ButtonType.OK : null);
        return dialog.showAndWait().filter(ButtonType.OK::equals).map(ignored -> {
            List<String> values = accountValues.get();
            if (existingRow != null) {
                return values;
            }
            List<String> creationValues = new ArrayList<>(values);
            creationValues.remove(5);
            return creationValues;
        });
    }

    private List<String> preserveUnchangedValues(ModuleRow original, List<String> editedValues) {
        if (original == null) {
            return editedValues;
        }
        List<String> values = new ArrayList<>(editedValues);
        for (int index = 0; index < values.size(); index++) {
            if (values.get(index).equals(Localization.text(original.values().get(index)))) {
                values.set(index, original.values().get(index));
            }
        }
        return List.copyOf(values);
    }

    static String formatDisplayDate(String value) {
        if (value == null || value.isBlank()) {
            return value;
        }
        try {
            LocalDateTime dateTime;
            try {
                dateTime = LocalDateTime.parse(value, DateTimeFormatter.ISO_LOCAL_DATE_TIME);
            } catch (DateTimeParseException ignored) {
                dateTime = LocalDateTime.parse(value, ISO_DATE_TIME_WITH_SPACE);
            }
            DateTimeFormatter outputFormat = value.length() > 16
                    ? DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss")
                    : VIETNAMESE_DATE_TIME_FORMAT;
            return dateTime.format(outputFormat);
        } catch (DateTimeParseException ignored) {
            try {
                return LocalDate.parse(value, DateTimeFormatter.ISO_LOCAL_DATE)
                        .format(VIETNAMESE_DATE_FORMAT);
            } catch (DateTimeParseException notAnIsoDate) {
                return value;
            }
        }
    }

    private String formatAttendanceInput(String value) {
        String displayValue = formatDisplayDate(value);
        try {
            return LocalDateTime.parse(displayValue, VIETNAMESE_DATE_TIME_FORMAT)
                    .format(ATTENDANCE_INPUT_DATE_TIME_FORMAT);
        } catch (DateTimeParseException exception) {
            return displayValue;
        }
    }

    private boolean confirmDelete(ModuleDefinition module) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        boolean customer = "UC-16".equals(module.id());
        alert.setTitle(Localization.text(customer ? "Xác nhận lưu trữ" : "Xác nhận xóa"));
        alert.setHeaderText(module.title());
        alert.setContentText(Localization.text(customer ? "Hồ sơ được lưu trữ, lịch sử mua hàng và điểm vẫn được giữ."
                : "Bạn có chắc muốn xóa dòng dữ liệu đang chọn?"));
        alert.getButtonTypes().setAll(ButtonType.CANCEL, ButtonType.OK);
        if (customer) {
            localizeSalesDialogButtons(alert);
        }
        return alert.showAndWait().filter(ButtonType.OK::equals).isPresent();
    }

    private boolean confirmDeleteLocation(ModuleRow location) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle(Localization.text("Xác nhận xóa vị trí"));
        alert.setHeaderText(location.values().get(0) + " · " + location.values().get(1));
        alert.setContentText(Localization.text(
                "Chỉ xóa được vị trí không còn hàng tồn và không có dữ liệu lô hàng, phiếu nhập hoặc kiểm kê tham chiếu."));
        alert.getButtonTypes().setAll(ButtonType.CANCEL, ButtonType.OK);
        return alert.showAndWait().filter(ButtonType.OK::equals).isPresent();
    }

    private boolean confirmPermanentCustomerDeletion(ModuleRow customer) {
        ButtonType delete = new ButtonType(Localization.text("Xóa hồ sơ"), ButtonBar.ButtonData.OK_DONE);
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, Localization.text(
                "Hồ sơ chưa có đơn hàng sẽ bị xóa vĩnh viễn cùng thông tin dị ứng."),
                delete, ButtonType.CANCEL);
        alert.setTitle(Localization.text("Xác nhận xóa"));
        alert.setHeaderText(customer.values().get(1));
        localizeSalesDialogButtons(alert);
        ((Button) alert.getDialogPane().lookupButton(delete)).setDefaultButton(false);
        ((Button) alert.getDialogPane().lookupButton(ButtonType.CANCEL)).setDefaultButton(true);
        return alert.showAndWait().filter(delete::equals).isPresent();
    }

    private boolean confirmPromotionAction(ModuleRow row, String title, String message) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle(Localization.text(title));
        alert.setHeaderText(row.values().get(0) + " · " + row.values().get(1));
        alert.setContentText(Localization.text(message));
        alert.getButtonTypes().setAll(ButtonType.CANCEL, ButtonType.OK);
        localizeSalesDialogButtons(alert);
        ((Button) alert.getDialogPane().lookupButton(ButtonType.OK)).setDefaultButton(false);
        ((Button) alert.getDialogPane().lookupButton(ButtonType.CANCEL)).setDefaultButton(true);
        return alert.showAndWait().filter(ButtonType.OK::equals).isPresent();
    }

    private void runMutation(Runnable mutation, Runnable onSuccess) {
        runMutation(mutation, onSuccess, this::showInformation);
    }

    private void runModuleMutation(ModuleDefinition module, Runnable mutation, Runnable onSuccess) {
        runMutation(mutation, onSuccess, List.of("UC-16", "UC-18").contains(module.id())
                ? this::showSalesError : this::showInformation);
    }

    private void runMutation(Runnable mutation, Runnable onSuccess, BiConsumer<String, String> showFailure) {
        try {
            mutation.run();
            onSuccess.run();
        } catch (IllegalArgumentException | IllegalStateException | SecurityException | java.util.NoSuchElementException
                 | vn.ninhkieupharma.pharmacy.common.dao.DataAccessException exception) {
            showFailure.accept(Localization.text("Không thể cập nhật dữ liệu"),
                    Localization.text(exception.getMessage()));
        } catch (UnsupportedOperationException exception) {
            showFailure.accept(Localization.text("Thao tác chưa hỗ trợ"),
                    Localization.text(exception.getMessage()));
        }
    }

    private static boolean isWritableModule(String moduleId) {
        return List.of("UC-01", "UC-03", "UC-04", "UC-07", "UC-08", "UC-09", "UC-13", "UC-16", "UC-18")
                .contains(moduleId);
    }

    static boolean canWriteModule(String moduleId, UserRole role) {
        return role != null && isWritableModule(moduleId)
                && (role == UserRole.ADMIN
                || role == UserRole.STAFF && !List.of("UC-07", "UC-08", "UC-09", "UC-13", "UC-18")
                        .contains(moduleId));
    }

    static boolean canConfirmInventoryWorkflow(String moduleId, UserRole role) {
        return role == UserRole.ADMIN && List.of("UC-12", "UC-14").contains(moduleId);
    }

    static boolean canDeleteModule(String moduleId, UserRole role) {
        return role == UserRole.ADMIN && isWritableModule(moduleId);
    }

    private SalesCustomerEntry createSalesCustomerEntry(
            ModuleDefinition module, FeatureModuleService featureService, RenderedTable renderedTable) {
        CustomerLoyaltyService customerService = featureServices.customerLoyaltyService();
        SalesService salesService = featureServices.salesService();
        ObservableList<SaleProduct> saleProducts = FXCollections.observableArrayList();
        refreshSaleProducts(salesService, saleProducts);
        ObservableList<ModuleRow> customers = FXCollections.observableArrayList();
        FilteredList<ModuleRow> filteredCustomers = new FilteredList<>(customers, customer -> true);
        ObjectProperty<ModuleRow> selectedCustomer = new SimpleObjectProperty<>();
        SalePendingOrder[] activePendingSale = {null};
        SimpleBooleanProperty hasPendingSale = new SimpleBooleanProperty(false);
        boolean[] updatingSearch = {false};

        VBox form = new VBox(16);
        form.getStyleClass().add("order-form");
        VBox customerSection = new VBox(12);
        customerSection.getStyleClass().add("dashboard-panel");
        Label customerHeading = new Label(Localization.text("1. Thông tin khách hàng"));
        customerHeading.getStyleClass().add("section-title");
        TextField customerSearch = new TextField();
        customerSearch.setPromptText(Localization.text("Nhập tên, số điện thoại hoặc email khách hàng"));
        customerSearch.setPrefWidth(300);
        customerSearch.getStyleClass().add("search-input");
        customerHeading.setLabelFor(customerSearch);
        ListView<ModuleRow> suggestions = new ListView<>(filteredCustomers);
        suggestions.setPrefHeight(132);
        suggestions.setMaxHeight(190);
        suggestions.getStyleClass().add("customer-suggestions");
        suggestions.setCellFactory(list -> customerPickerCell());
        Popup suggestionsPopup = new Popup();
        suggestionsPopup.getContent().add(suggestions);
        suggestionsPopup.setAutoFix(true);
        suggestionsPopup.setAutoHide(true);
        suggestionsPopup.setHideOnEscape(true);
        Label customerDetails = new Label(Localization.text("Chưa gắn khách hàng với đơn này."));
        customerDetails.setWrapText(true);
        customerDetails.getStyleClass().add("customer-details");
        Label customerStatus = new Label();
        customerStatus.getStyleClass().add("helper-text");
        customerStatus.setWrapText(true);
        customerStatus.managedProperty().bind(customerStatus.textProperty().isNotEmpty());
        customerStatus.visibleProperty().bind(customerStatus.managedProperty());

        customerSearch.textProperty().addListener((observable, oldValue, query) -> {
            if (!updatingSearch[0]) {
                selectedCustomer.set(null);
            }
            filteredCustomers.setPredicate(customer -> matchesSalesCustomerQuery(customer, query));
            showCustomerSuggestions(suggestionsPopup, customerSearch, suggestions, filteredCustomers, query);
        });
        suggestions.setOnMouseClicked(event -> {
            ModuleRow highlighted = suggestions.getSelectionModel().getSelectedItem();
            if (highlighted != null) {
                selectSalesCustomer(customerService, highlighted, customers, selectedCustomer,
                        updatingSearch, customerSearch, suggestionsPopup, suggestions, customerStatus);
            }
        });
        suggestions.setOnKeyPressed(event -> {
            if (event.getCode() == javafx.scene.input.KeyCode.ENTER) {
                ModuleRow highlighted = suggestions.getSelectionModel().getSelectedItem();
                if (highlighted != null) {
                    selectSalesCustomer(customerService, highlighted, customers, selectedCustomer,
                            updatingSearch, customerSearch, suggestionsPopup, suggestions, customerStatus);
                }
            }
        });
        customerSearch.setOnKeyPressed(event -> {
            if (event.getCode() == javafx.scene.input.KeyCode.DOWN
                    && suggestionsPopup.isShowing()
                    && !filteredCustomers.isEmpty()) {
                suggestions.requestFocus();
                suggestions.getSelectionModel().selectFirst();
                event.consume();
            }
        });

        Button refreshCustomers = new Button(Localization.text("Làm mới danh sách khách"));
        refreshCustomers.getStyleClass().add("button-secondary");
        refreshCustomers.setOnAction(event -> refreshSalesCustomers(
                customerService, customers, selectedCustomer, updatingSearch, customerSearch,
                suggestionsPopup, customerStatus));
        Button addCustomer = new Button(Localization.text("Thêm khách hàng"));
        addCustomer.getStyleClass().add("button-secondary");
        addCustomer.setOnAction(event -> editSalesCustomer(
                customerService, null, salesCustomerPhonePrefill(customerSearch.getText(), customers),
                customers, selectedCustomer, updatingSearch,
                customerSearch, suggestionsPopup, suggestions, customerStatus));
        Button editCustomer = new Button(Localization.text("Sửa thông tin khách"));
        editCustomer.getStyleClass().add("button-secondary");
        editCustomer.disableProperty().bind(selectedCustomer.isNull());
        editCustomer.setOnAction(event -> {
            if (selectedCustomer.get() != null) {
                editSalesCustomer(customerService, selectedCustomer.get(), "", customers, selectedCustomer,
                        updatingSearch, customerSearch, suggestionsPopup, suggestions, customerStatus);
            }
        });
        FlowPane customerActions = new FlowPane(10, 8, customerSearch, addCustomer, editCustomer, refreshCustomers);
        customerActions.setAlignment(Pos.CENTER_LEFT);
        customerSection.getChildren().addAll(customerHeading, customerActions, customerDetails, customerStatus);

        ObservableList<CheckoutLineControls> saleLines = FXCollections.observableArrayList();
        TextField prescriptionCode = new TextField();
        DatePicker prescriptionDate = new DatePicker();
        prescriptionDate.setPromptText(Localization.text("Ngày kê đơn"));
        prescriptionDate.setPrefWidth(174);
        TextField doctor = new TextField();
        TextField clinic = new TextField();
        TextField diagnosis = new TextField();
        FlowPane prescriptionFields = new FlowPane(12, 8,
                checkoutLineField("Mã toa thuốc", prescriptionCode, 182),
                new VBox(4, formFieldLabel(Localization.text("Ngày kê đơn"), prescriptionDate),
                        prescriptionDate),
                checkoutLineField("Bác sĩ kê đơn", doctor, 220),
                checkoutLineField("Cơ sở khám", clinic, 230),
                checkoutLineField("Chẩn đoán", diagnosis, 290));
        Label prescriptionHint = new Label(Localization.text(
                "Bắt buộc điền mã toa, ngày kê và bác sĩ nếu có thuốc kê đơn."));
        prescriptionHint.setWrapText(true);
        VBox prescriptionContent = new VBox(8, prescriptionHint, prescriptionFields);
        TitledPane prescriptionSection = new TitledPane(
                Localization.text("2. Thông tin toa thuốc"), prescriptionContent);
        prescriptionSection.setId("checkout-prescription");
        prescriptionSection.getStyleClass().add("checkout-prescription");
        prescriptionSection.setAnimated(false);
        Runnable showPrescription = () -> prescriptionSection.setExpanded(true);

        CheckoutSummary summary = createOrderSummarySection();
        Runnable refreshCheckout = () -> {
            refreshCheckoutPreview(saleLines, summary.subtotal());
            summary.orderError().setText("");
            summary.stockStatus().setText("");
        };
        Runnable refreshAllergyWarnings = () -> {
            updateSaleAllergyWarnings(
                    salesService, selectedCustomer.get(), saleLines, summary.status());
            refreshCheckout.run();
        };
        VBox saleItems = new VBox(8);
        saleItems.getStyleClass().add("checkout-cart");
        CheckoutProductPicker productPicker = new CheckoutProductPicker(saleProducts, exchangeRateService, product -> {
            if (!incrementCheckoutLine(saleLines, product)) {
                BigDecimal firstQuantity = product.stockOnHand().signum() > 0
                        ? BigDecimal.ONE.min(product.stockOnHand()) : BigDecimal.ONE;
                addCheckoutLine(product, new SaleLineRequest(product.id(), firstQuantity, "", 1),
                        saleLines, saleItems, refreshCheckout, refreshAllergyWarnings, showPrescription);
                refreshAllergyWarnings.run();
            }
            if (product.prescriptionRequired()) {
                prescriptionSection.setExpanded(true);
            }
        });
        VBox medicationSection = createCheckoutItemsSection(productPicker, saleItems);
        var invalidPoints = summary.pointsError().textProperty().isNotEmpty();
        summary.savePendingButton().disableProperty().bind(invalidPoints);
        summary.completeButton().disableProperty().bind(hasPendingSale.not().or(invalidPoints));
        summary.cancelPendingButton().disableProperty().bind(hasPendingSale.not());
        summary.requestedPoints().disableProperty().bind(selectedCustomer.isNull());
        Runnable refreshPoints = () -> updateCheckoutPoints(summary, selectedCustomer.get(), activePendingSale[0]);
        summary.requestedPoints().textProperty().addListener((observable, oldValue, newValue) -> refreshPoints.run());
        selectedCustomer.addListener((observable, previous, customer) -> {
            if (previous != null && (customer == null || !previous.id().equals(customer.id()))) {
                summary.requestedPoints().setText("0");
                summary.requestedPoints().setPromptText(Localization.text("Nhập số điểm khách muốn đổi"));
            }
            updateSalesCustomerDetails(customer, customerDetails);
            refreshPoints.run();
            refreshAllergyWarnings.run();
        });
        refreshPoints.run();
        refreshAllergyWarnings.run();

        Runnable resetOrder = () -> {
            activePendingSale[0] = null;
            hasPendingSale.set(false);
            customerSearch.clear();
            customerStatus.setText("");
            productPicker.clear();
            clearSalesForm(saleLines, saleItems, prescriptionCode, prescriptionDate,
                    doctor, clinic, diagnosis, summary, refreshAllergyWarnings);
            summary.status().setText("");
        };
        summary.newOrderButton().setOnAction(event -> {
            resetOrder.run();
            refreshSaleProducts(salesService, saleProducts);
        });

        summary.checkStockButton().setOnAction(event -> {
            Label feedback = summary.stockStatus();
            try {
                SaleStockPreview preview = salesService.previewSalePicking(buildSaleLines(saleLines));
                var shortages = preview.shortages();
                feedback.getStyleClass().setAll("checkout-stock-status",
                        shortages.isEmpty() ? "helper-text" : "form-error");
                if (shortages.isEmpty()) {
                    feedback.setText(preview.picks().isEmpty()
                            ? Localization.text("Đủ tồn ở các lô còn hạn cho số ngày điều trị đã nhập.")
                            : Localization.text("Vị trí lấy thuốc dự kiến") + "\n\n"
                                    + formatSalePicks(preview.picks()));
                } else {
                    feedback.setText(shortages.stream().map(shortage -> shortage.productName() + " · "
                                + Localization.text("Cần ") + shortage.requested().stripTrailingZeros().toPlainString()
                                + ", " + Localization.text("có ") + shortage.available().stripTrailingZeros().toPlainString()
                                + " · " + Localization.text("Lô cần còn hạn đến ") + shortage.requiredExpiry())
                                .collect(java.util.stream.Collectors.joining("\n")));
                }
            } catch (IllegalArgumentException | IllegalStateException | UnsupportedOperationException
                     | vn.ninhkieupharma.pharmacy.common.dao.DataAccessException exception) {
                feedback.setText(Localization.text(exception.getMessage()));
                feedback.getStyleClass().setAll("checkout-stock-status", "form-error");
            }
        });

        summary.savePendingButton().setOnAction(event -> {
            summary.orderError().setText("");
            try {
                SalePendingOrder existing = activePendingSale[0];
                SaleOrderRequest request = buildSaleOrderRequest(
                        selectedCustomer.get(), saleLines, prescriptionCode, prescriptionDate,
                        doctor, clinic, diagnosis, summary, existing);
                SalePendingOrder pending = existing == null
                        ? salesService.createPendingSale(authenticatedUserId, request)
                        : salesService.updatePendingSale(authenticatedUserId, existing.id(), existing.revision(), request);
                activePendingSale[0] = pending;
                hasPendingSale.set(true);
                summary.status().setText(Localization.text("Đã lưu đơn Pending ") + pending.saleCode());
                summary.status().getStyleClass().setAll("helper-text");
            } catch (IllegalArgumentException | IllegalStateException
                     | vn.ninhkieupharma.pharmacy.common.dao.DataAccessException exception) {
                summary.orderError().setText(Localization.text(exception.getMessage()));
                return;
            }
            refreshSalesRows(renderedTable, featureService, module);
        });

        summary.completeButton().setOnAction(event -> {
            summary.orderError().setText("");
            SalePendingOrder pending = activePendingSale[0];
            if (pending == null) {
                summary.orderError().setText(Localization.text("Hãy lưu đơn Pending trước khi hoàn tất."));
                return;
            }
            SaleReceipt receipt;
            try {
                SaleOrderRequest request = buildSaleOrderRequest(
                        selectedCustomer.get(), saleLines, prescriptionCode, prescriptionDate,
                        doctor, clinic, diagnosis, summary, pending);
                SaleQuote quote = salesService.quotePendingSale(
                        authenticatedUserId, pending.id(), pending.revision(), request);
                if (!quote.ageWarnings().isEmpty()) {
                    showSaleAgeWarnings(quote.ageWarnings(), summary.section().getScene().getWindow());
                }
                if (!quote.warnings().isEmpty() && !confirmAllergyWarnings(quote.warnings())) {
                    return;
                }
                if (!confirmSalePayment(quote, summary.section().getScene().getWindow())) {
                    return;
                }
                receipt = salesService.completePendingSale(
                        authenticatedUserId, pending.id(), pending.revision(), request, quote);
            } catch (IllegalArgumentException | IllegalStateException
                     | vn.ninhkieupharma.pharmacy.common.dao.DataAccessException exception) {
                summary.stockStatus().setText("");
                summary.orderError().setText(Localization.text(exception.getMessage()));
                return;
            }
            resetOrder.run();
            String receiptDetails = formatSaleReceipt(receipt);
            summary.status().setText(receiptDetails);
            summary.status().getStyleClass().setAll("helper-text");
            showInformation(Localization.text("Đã hoàn tất đơn hàng"), receiptDetails);
            refreshSaleProducts(salesService, saleProducts);
            refreshSalesRows(renderedTable, featureService, module);
            refreshSalesCustomers(customerService, customers, selectedCustomer,
                    updatingSearch, customerSearch, suggestionsPopup, customerStatus);
        });

        summary.cancelPendingButton().setOnAction(event -> {
            SalePendingOrder pending = activePendingSale[0];
            if (pending == null || !confirmCancelPendingSale()) {
                return;
            }
            try {
                salesService.cancelPendingSale(authenticatedUserId, pending.id(), pending.revision());
            } catch (IllegalArgumentException | IllegalStateException
                     | vn.ninhkieupharma.pharmacy.common.dao.DataAccessException exception) {
                showSalesError(Localization.text("Không thể hủy đơn đang chờ"),
                        Localization.text(exception.getMessage()));
                return;
            }
            resetOrder.run();
            summary.status().setText(Localization.text("Đơn Pending đã được hủy."));
            summary.status().getStyleClass().setAll("helper-text");
            refreshSalesRows(renderedTable, featureService, module);
        });

        Runnable loadSelectedPending = () -> {
            ModuleRow selected = renderedTable.table().getSelectionModel().getSelectedItem();
            if (selected == null || selected.values().size() < 6
                    || !"PENDING".equalsIgnoreCase(selected.values().get(5))) {
                showSalesError(Localization.text("Chưa chọn đơn Pending"),
                        Localization.text("Hãy chọn một đơn đang chờ trong bảng."));
                return;
            }
            try {
                SalePendingOrder pending = salesService.findPendingSale(selected.id());
                UUID customerId = pending.request().customerId().orElse(null);
                customerSearch.clear();
                refreshSalesCustomers(customerService, customers, selectedCustomer,
                        updatingSearch, customerSearch, suggestionsPopup, customerStatus);
                ModuleRow customer = customers.stream()
                        .filter(candidate -> candidate.id().equals(customerId))
                        .findFirst()
                        .orElse(null);
                if (customer != null) {
                    selectSalesCustomer(customerService, customer, customers, selectedCustomer,
                            updatingSearch, customerSearch, suggestionsPopup, suggestions, customerStatus);
                }
                activePendingSale[0] = pending;
                hasPendingSale.set(true);
                SaleOrderRequest request = pending.request();
                productPicker.clear();
                saleLines.clear();
                saleItems.getChildren().clear();
                boolean missingProduct = false;
                for (SaleLineRequest requestLine : request.lines()) {
                    SaleProduct product = saleProducts.stream()
                            .filter(candidate -> candidate.id().equals(requestLine.productId()))
                            .findFirst()
                            .orElse(null);
                    missingProduct |= product == null;
                    addCheckoutLine(product, requestLine, saleLines, saleItems,
                            refreshCheckout, refreshAllergyWarnings, showPrescription);
                }
                prescriptionCode.setText(request.prescriptionCode() == null ? "" : request.prescriptionCode());
                prescriptionDate.setValue(request.prescriptionDate());
                doctor.setText(request.prescribingDoctor() == null ? "" : request.prescribingDoctor());
                clinic.setText(request.clinic() == null ? "" : request.clinic());
                diagnosis.setText(request.diagnosis() == null ? "" : request.diagnosis());
                if (!prescriptionCode.getText().isBlank()
                        || request.prescriptionDate() != null || !doctor.getText().isBlank()
                        || !clinic.getText().isBlank() || !diagnosis.getText().isBlank()
                        || saleLines.stream().anyMatch(line -> line.instructions().kind() == SaleLineKind.PRESCRIBED)) {
                    showPrescription.run();
                }
                summary.note().setText(request.note() == null ? "" : request.note());
                boolean legacyRedemption = request.requestedPoints() == SaleOrderRequest.REDEEM_MAXIMUM;
                summary.requestedPoints().setText(legacyRedemption ? "" : Long.toString(request.requestedPoints()));
                summary.requestedPoints().setPromptText(Localization.text(legacyRedemption
                        ? "Đơn cũ dùng tối đa. Nhập 0 để bỏ đổi điểm."
                        : "Nhập số điểm khách muốn đổi"));
                refreshPoints.run();
                summary.status().setText(Localization.text("Đang chỉnh sửa đơn Pending ")
                        + pending.saleCode());
                summary.status().getStyleClass().setAll("helper-text");
                refreshAllergyWarnings.run();
                if (selectedCustomer.get() == null || missingProduct) {
                    summary.status().setText(Localization.text(
                            "Khách hàng hoặc sản phẩm trong đơn không còn khả dụng. Hãy chọn lại hoặc hủy đơn."));
                    summary.status().getStyleClass().setAll("form-error");
                }
            } catch (IllegalArgumentException | IllegalStateException
                     | vn.ninhkieupharma.pharmacy.common.dao.DataAccessException exception) {
                showSalesError(Localization.text("Không thể tải đơn Pending"),
                        Localization.text(exception.getMessage()));
            }
        };

        form.getChildren().addAll(
                customerSection, prescriptionSection, medicationSection, summary.section());
        refreshSalesCustomers(customerService, customers, selectedCustomer,
                updatingSearch, customerSearch, suggestionsPopup, customerStatus);
        if (customerStatus.getStyleClass().contains("helper-text")) {
            customerStatus.setText("");
        }
        return new SalesCustomerEntry(form, loadSelectedPending, () -> {
            productPicker.refreshCurrency();
            refreshCheckoutPreview(saleLines, summary.subtotal());
        });
    }

    private void refreshSaleProducts(SalesService service, ObservableList<SaleProduct> products) {
        try {
            products.setAll(service.findSaleProducts());
        } catch (DataAccessException exception) {
            showSalesError(Localization.text("Không thể tải danh sách sản phẩm bán."),
                    Localization.text(exception.getMessage()));
        }
    }

    private ListCell<ModuleRow> customerPickerCell() {
        return new ListCell<>() {
            @Override
            protected void updateItem(ModuleRow customer, boolean empty) {
                super.updateItem(customer, empty);
                setText(empty || customer == null ? "" : customerPickerText(customer));
            }
        };
    }

    private void showCustomerSuggestions(
            Popup popup,
            TextField search,
            ListView<ModuleRow> suggestions,
            FilteredList<ModuleRow> filteredCustomers,
            String query) {
        if (query == null || query.isBlank() || filteredCustomers.isEmpty()
                || search.getScene() == null || search.getScene().getWindow() == null) {
            popup.hide();
            return;
        }
        Point2D location = search.localToScreen(0, search.getHeight());
        if (location == null) {
            popup.hide();
            return;
        }
        suggestions.setPrefWidth(search.getWidth());
        suggestions.setPrefHeight(Math.min(190, Math.max(42, filteredCustomers.size() * 38.0)));
        if (popup.isShowing()) {
            popup.setX(location.getX());
            popup.setY(location.getY());
        } else {
            popup.show(search.getScene().getWindow(), location.getX(), location.getY());
            popup.getScene().getStylesheets().setAll(search.getScene().getStylesheets());
        }
    }

    static boolean matchesSalesCustomerQuery(ModuleRow customer, String query) {
        String normalizedQuery = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
        if (normalizedQuery.isEmpty()) {
            return true;
        }
        String normalizedPhoneQuery = normalizeCustomerPhone(query);
        List<String> values = customer.values();
        return values.get(0).toLowerCase(Locale.ROOT).contains(normalizedQuery)
                || normalizeCustomerPhone(values.get(1)).contains(normalizedPhoneQuery)
                || values.get(2).toLowerCase(Locale.ROOT).contains(normalizedQuery);
    }

    static String salesCustomerPhonePrefill(String query, List<ModuleRow> customers) {
        String enteredPhone = query == null ? "" : query.trim();
        String normalizedPhone = normalizeCustomerPhone(enteredPhone);
        if (!isValidCustomerPhone(normalizedPhone)) {
            return "";
        }
        boolean alreadyExists = customers.stream()
                .anyMatch(customer -> normalizeCustomerPhone(customer.values().get(1)).equals(normalizedPhone));
        return alreadyExists ? "" : enteredPhone;
    }

    private void refreshSalesRows(RenderedTable table, FeatureModuleService service, ModuleDefinition module) {
        try {
            refreshRows(table, service, module);
        } catch (vn.ninhkieupharma.pharmacy.common.dao.DataAccessException exception) {
            showSalesError(Localization.text("Không thể làm mới danh sách đơn"), Localization.text(exception.getMessage()));
        }
    }

    private void refreshSalesCustomers(
            CustomerLoyaltyService customerService,
            ObservableList<ModuleRow> customers,
            ObjectProperty<ModuleRow> selectedCustomer,
            boolean[] updatingSearch,
            TextField customerSearch,
            Popup suggestionsPopup,
            Label customerStatus) {
        try {
            List<ModuleRow> availableCustomers = customerService.findAvailableForSale();
            customers.setAll(availableCustomers);
            ModuleRow previous = selectedCustomer.get();
            if (previous != null) {
                ModuleRow refreshed = availableCustomers.stream()
                        .filter(customer -> customer.id().equals(previous.id()))
                        .findFirst()
                        .orElse(null);
                selectedCustomer.set(refreshed);
                suggestionsPopup.hide();
                if (refreshed == null) {
                    customerStatus.setText(Localization.text(
                            "Khách hàng đã đổi trạng thái và không còn đủ điều kiện bán."));
                    customerStatus.getStyleClass().setAll("form-error");
                    return;
                }
                updatingSearch[0] = true;
                customerSearch.setText(customerPickerText(refreshed));
                updatingSearch[0] = false;
            }
            customerStatus.setText(Localization.text("Danh sách khách hàng đã được cập nhật."));
            customerStatus.getStyleClass().setAll("helper-text");
        } catch (vn.ninhkieupharma.pharmacy.common.dao.DataAccessException
                 | UnsupportedOperationException exception) {
            customerStatus.setText(Localization.text(exception.getMessage()));
            customerStatus.getStyleClass().setAll("form-error");
        }
    }

    private void selectSalesCustomer(
            CustomerLoyaltyService customerService,
            ModuleRow candidate,
            ObservableList<ModuleRow> customers,
            ObjectProperty<ModuleRow> selectedCustomer,
            boolean[] updatingSearch,
            TextField customerSearch,
            Popup suggestionsPopup,
            ListView<ModuleRow> suggestions,
            Label customerStatus) {
        try {
            List<ModuleRow> availableCustomers = customerService.findAvailableForSale();
            customers.setAll(availableCustomers);
            ModuleRow eligibleCustomer = availableCustomers.stream()
                    .filter(customer -> customer.id().equals(candidate.id()))
                    .findFirst()
                    .orElse(null);
            if (eligibleCustomer == null) {
                selectedCustomer.set(null);
                suggestionsPopup.hide();
                customerStatus.setText(Localization.text(
                        "Khách hàng đã đổi trạng thái và không còn đủ điều kiện bán."));
                customerStatus.getStyleClass().setAll("form-error");
                return;
            }
            selectedCustomer.set(eligibleCustomer);
            updatingSearch[0] = true;
            customerSearch.setText(customerPickerText(eligibleCustomer));
            updatingSearch[0] = false;
            suggestionsPopup.hide();
            suggestions.getSelectionModel().clearSelection();
            customerStatus.setText(Localization.text("Khách hàng đã được gắn với đơn kê."));
            customerStatus.getStyleClass().setAll("helper-text");
        } catch (vn.ninhkieupharma.pharmacy.common.dao.DataAccessException
                 | UnsupportedOperationException exception) {
            suggestionsPopup.hide();
            customerStatus.setText(Localization.text(exception.getMessage()));
            customerStatus.getStyleClass().setAll("form-error");
        }
    }

    private VBox createCheckoutItemsSection(CheckoutProductPicker productPicker, VBox saleItems) {
        VBox section = new VBox(12);
        section.setId("checkout-medications");
        section.getStyleClass().add("checkout-workspace");
        Label heading = new Label(Localization.text("3. Chọn thuốc"));
        heading.getStyleClass().add("section-title");
        Label cartHeading = new Label(Localization.text("Giỏ hàng"));
        cartHeading.getStyleClass().add("section-title");
        Label emptyCart = new Label(Localization.text("Giỏ hàng chưa có sản phẩm."));
        emptyCart.getStyleClass().add("checkout-cart-empty");
        emptyCart.setMaxWidth(Double.MAX_VALUE);
        emptyCart.visibleProperty().bind(javafx.beans.binding.Bindings.isEmpty(saleItems.getChildren()));
        emptyCart.managedProperty().bind(emptyCart.visibleProperty());
        section.getChildren().addAll(heading, productPicker, cartHeading,
                emptyCart, saleItems);
        return section;
    }

    private CheckoutSummary createOrderSummarySection() {
        VBox section = new VBox(12);
        section.getStyleClass().add("dashboard-panel");
        Label heading = new Label(Localization.text("4. Thanh toán"));
        heading.getStyleClass().add("section-title");
        TextArea notes = new TextArea();
        notes.setPromptText(Localization.text("Ghi chú thêm cho đơn thuốc hoặc khách hàng"));
        notes.setPrefRowCount(2);
        notes.setWrapText(true);
        notes.getStyleClass().add("text-input");
        Label pointsLabel = new Label(Localization.text("Điểm muốn đổi"));
        pointsLabel.getStyleClass().add("field-label");
        Label pointsBalance = new Label();
        pointsBalance.setId("checkout-points-balance");
        pointsBalance.getStyleClass().add("helper-text");
        FlowPane pointsHeading = new FlowPane(14, 4, pointsLabel, pointsBalance);
        pointsHeading.setAlignment(Pos.CENTER_LEFT);
        TextField requestedPoints = new TextField("0");
        requestedPoints.setId("checkout-points-requested");
        requestedPoints.setPromptText(Localization.text("Nhập số điểm khách muốn đổi"));
        requestedPoints.setMaxWidth(300);
        pointsLabel.setLabelFor(requestedPoints);
        Label pointsError = formErrorLabel();
        pointsError.setId("checkout-points-error");
        Label pointsLimit = new Label(Localization.text(
                "Tiền giảm từ điểm tối đa bằng 50% tiền hàng ban đầu."));
        pointsLimit.getStyleClass().add("helper-text");
        Label subtotal = new Label(Localization.text("Tạm tính: ") + formatSaleMoney(BigDecimal.ZERO));
        subtotal.getStyleClass().add("invoice-total");
        subtotal.setWrapText(true);
        Label status = new Label(Localization.text(
                "Ưu đãi cố định đủ điều kiện tốt nhất sẽ được áp dụng tự động."));
        status.setWrapText(true);
        status.getStyleClass().add("helper-text");
        Label orderError = formErrorLabel();
        orderError.setId("checkout-order-error");
        Button savePending = new Button(Localization.text("Lưu đơn Pending"));
        savePending.getStyleClass().add("button-primary");
        Button completeOrder = new Button(Localization.text("Tính tiền và xác nhận"));
        completeOrder.getStyleClass().add("button-primary");
        Button cancelPending = new Button(Localization.text("Hủy đơn Pending"));
        cancelPending.getStyleClass().add("button-secondary");
        Button newOrder = new Button(Localization.text("Đơn mới"));
        newOrder.getStyleClass().add("button-secondary");
        Button checkStock = new Button(Localization.text("Kiểm tra tồn theo lô"));
        checkStock.setId("checkout-check-stock");
        checkStock.getStyleClass().add("button-secondary");
        Label stockStatus = new Label();
        stockStatus.setId("checkout-stock-status");
        stockStatus.getStyleClass().add("checkout-stock-status");
        stockStatus.setWrapText(true);
        stockStatus.managedProperty().bind(stockStatus.textProperty().isNotEmpty());
        stockStatus.visibleProperty().bind(stockStatus.managedProperty());
        FlowPane actions = new FlowPane(10, 8, checkStock, savePending, completeOrder, cancelPending, newOrder);
        VBox pointsSection = new VBox(6, pointsHeading, requestedPoints, pointsError, pointsLimit);
        section.getChildren().addAll(heading, subtotal, pointsSection, notes, status, orderError, actions, stockStatus);
        return new CheckoutSummary(
                section, requestedPoints, pointsBalance, pointsError, notes, subtotal, status, orderError, stockStatus,
                checkStock, savePending, completeOrder, cancelPending, newOrder);
    }

    private void addCheckoutLine(
            SaleProduct product,
            SaleLineRequest request,
            List<CheckoutLineControls> lines,
            VBox container,
            Runnable refreshAmounts,
            Runnable refreshProducts,
            Runnable showPrescription) {
        Label name = new Label(product == null
                ? Localization.text("Một sản phẩm đã chọn không còn hoạt động.") : product.name());
        name.getStyleClass().add(product == null ? "form-error" : "checkout-product-name");
        name.setWrapText(true);
        Label unitPrice = new Label();
        unitPrice.getStyleClass().add("checkout-product-meta");
        unitPrice.setWrapText(true);
        Label lineTotal = new Label();
        lineTotal.getStyleClass().add("checkout-product-name");
        VBox identity = new VBox(3, name, unitPrice);
        HBox.setHgrow(identity, Priority.ALWAYS);

        Button remove = new Button(Localization.text("Bỏ sản phẩm"));
        remove.getStyleClass().add("button-secondary");
        HBox header = new HBox(10, identity, lineTotal, remove);
        header.getStyleClass().add("checkout-section-header");

        TextField quantity = new TextField(request.quantity().stripTrailingZeros().toPlainString());
        TextField treatmentDays = new TextField(Integer.toString(request.treatmentDays()));
        FlowPane inputs = new FlowPane(10, 8,
                checkoutLineField("Số lượng", quantity, 90),
                checkoutLineField("Ngày điều trị", treatmentDays, 130));
        CheckoutLineInstructions instructions = new CheckoutLineInstructions(product, request, kind -> {
            if (kind == SaleLineKind.PRESCRIBED) {
                showPrescription.run();
            }
        });
        Label allergyWarning = new Label();
        allergyWarning.setWrapText(true);
        allergyWarning.getStyleClass().add("allergy-warning");
        allergyWarning.setVisible(false);
        allergyWarning.setManaged(false);

        VBox line = new VBox(8, header, inputs, instructions, allergyWarning);
        line.getStyleClass().add("checkout-line");
        CheckoutLineControls controls = new CheckoutLineControls(
                product, quantity, instructions, treatmentDays, unitPrice, lineTotal, allergyWarning, line);
        lines.add(controls);
        container.getChildren().add(line);
        remove.setOnAction(event -> {
            lines.remove(controls);
            container.getChildren().remove(line);
            refreshProducts.run();
        });
        quantity.textProperty().addListener((observable, oldValue, newValue) -> refreshAmounts.run());
        treatmentDays.textProperty().addListener((observable, oldValue, newValue) -> refreshAmounts.run());
    }

    private VBox checkoutLineField(String title, TextField input, double width) {
        String label = Localization.text(title);
        input.setPromptText(label);
        input.setPrefWidth(width);
        return new VBox(4, formFieldLabel(label, input), input);
    }

    private boolean incrementCheckoutLine(List<CheckoutLineControls> lines, SaleProduct product) {
        SaleLineKind scanKind = product.prescriptionRequired() ? SaleLineKind.PRESCRIBED : SaleLineKind.ADD_ON;
        for (CheckoutLineControls line : lines) {
            if (line.product() == null || !line.product().id().equals(product.id())
                    || line.instructions().kind() != scanKind || line.instructions().hasInstructions()
                    || !"1".equals(line.treatmentDays().getText().trim())) {
                continue;
            }
            try {
                String next = parseCheckoutQuantity(line.quantity().getText()).add(BigDecimal.ONE)
                        .stripTrailingZeros().toPlainString();
                parseCheckoutQuantity(next);
                line.quantity().setText(next);
                return true;
            } catch (IllegalArgumentException invalidQuantity) {
                // The edited quantity belongs to this line. Keep it and add a new line.
            }
        }
        return false;
    }

    private List<SaleLineRequest> buildSaleLines(List<CheckoutLineControls> controls) {
        if (controls.isEmpty()) {
            throw new IllegalArgumentException(Localization.text("Vui lòng thêm ít nhất một sản phẩm vào giỏ."));
        }
        List<SaleLineRequest> lines = new ArrayList<>();
        for (CheckoutLineControls line : controls) {
            SaleProduct product = line.product();
            if (product == null) {
                throw new IllegalArgumentException(Localization.text(
                        "Hãy bỏ dòng không còn khả dụng và tìm sản phẩm thay thế."));
            }
            if (!CheckoutProductPicker.hasPrice(product)) {
                throw new IllegalArgumentException(
                        Localization.text("Sản phẩm chưa có giá bán hợp lệ. Hãy cập nhật giá trong quản lý sản phẩm."));
            }
            BigDecimal quantity = parseCheckoutQuantity(line.quantity().getText());
            int treatmentDays;
            try {
                treatmentDays = Integer.parseInt(line.treatmentDays().getText().trim());
                if (treatmentDays < 1 || treatmentDays > 3650) {
                    throw new NumberFormatException();
                }
            } catch (NumberFormatException exception) {
                throw new IllegalArgumentException(
                        Localization.text("Số ngày điều trị phải là số nguyên từ 1 đến 3650."), exception);
            }
            lines.add(line.instructions().buildRequest(product.id(), quantity, treatmentDays));
        }
        return List.copyOf(lines);
    }

    static BigDecimal parseCheckoutQuantity(String value) {
        String text = value.trim().replace(',', '.');
        if (text.matches("(?:[0-9]{1,9}(?:\\.[0-9]{1,3})?|\\.[0-9]{1,3})")) {
            BigDecimal quantity = new BigDecimal(text);
            if (quantity.signum() > 0) {
                return quantity;
            }
        }
        throw new IllegalArgumentException(Localization.text(
                "Số lượng phải lớn hơn 0, có tối đa 9 chữ số nguyên và 3 chữ số thập phân."));
    }

    private SaleOrderRequest buildSaleOrderRequest(
            ModuleRow customer,
            List<CheckoutLineControls> lines,
            TextField prescriptionCode,
            DatePicker prescriptionDate,
            TextField doctor,
            TextField clinic,
            TextField diagnosis,
            CheckoutSummary summary,
            SalePendingOrder existing) {
        if (customer == null) {
            throw new IllegalArgumentException(Localization.text("Hãy chọn hồ sơ khách hàng trước khi lưu đơn."));
        }
        try {
            prescriptionDate.commitValue();
        } catch (java.time.DateTimeException exception) {
            throw new IllegalArgumentException(Localization.text("Ngày kê đơn không hợp lệ."), exception);
        }
        return new SaleOrderRequest(
                Optional.of(customer.id()),
                buildSaleLines(lines),
                prescriptionCode.getText().trim(),
                prescriptionDate.getValue(),
                doctor.getText().trim(),
                clinic.getText().trim(),
                diagnosis.getText().trim(),
                summary.note().getText().trim(),
                readRequestedPoints(summary.requestedPoints().getText(), existing, customer),
                List.of());
    }

    private void updateCheckoutPoints(CheckoutSummary summary, ModuleRow customer, SalePendingOrder existing) {
        if (customer == null) {
            summary.pointsBalance().setText(Localization.text("Chọn khách hàng để xem điểm hiện có."));
            summary.pointsError().setText("");
            return;
        }
        summary.pointsBalance().setText(Localization.text("Điểm hiện có: ") + formatLoyaltyPoints(customer));
        try {
            readRequestedPoints(summary.requestedPoints().getText(), existing, customer);
            summary.pointsError().setText("");
        } catch (IllegalArgumentException exception) {
            summary.pointsError().setText(exception.getMessage());
        }
    }

    private static long readRequestedPoints(String input, SalePendingOrder existing, ModuleRow customer) {
        String text = input.trim();
        if (text.isEmpty()) {
            return existing != null && existing.request().requestedPoints() == SaleOrderRequest.REDEEM_MAXIMUM
                    && existing.request().customerId().filter(customer.id()::equals).isPresent()
                    ? SaleOrderRequest.REDEEM_MAXIMUM : 0;
        }
        long points;
        try {
            points = text.matches("[0-9]+") ? Long.parseLong(text) : -1;
        } catch (NumberFormatException exception) {
            points = -1;
        }
        if (points < 0 || points > SaleOrderRequest.MAX_POINT_BALANCE) {
            throw new IllegalArgumentException(Localization.text("Số điểm muốn đổi phải là số nguyên không âm hợp lệ."));
        }
        if (points > Long.parseLong(customer.values().get(4))) {
            throw new IllegalArgumentException(Localization.text("Số điểm muốn đổi vượt quá điểm hiện có của khách hàng."));
        }
        return points;
    }

    private void clearSalesForm(
            List<CheckoutLineControls> lines,
            VBox saleItems,
            TextField prescriptionCode,
            DatePicker prescriptionDate,
            TextField doctor,
            TextField clinic,
            TextField diagnosis,
            CheckoutSummary summary,
            Runnable refreshAllergyWarnings) {
        lines.clear();
        saleItems.getChildren().clear();
        prescriptionCode.clear();
        prescriptionDate.setValue(null);
        doctor.clear();
        clinic.clear();
        diagnosis.clear();
        summary.note().clear();
        summary.requestedPoints().setText("0");
        summary.requestedPoints().setPromptText(Localization.text("Nhập số điểm khách muốn đổi"));
        refreshAllergyWarnings.run();
    }

    private boolean confirmCancelPendingSale() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle(Localization.text("Xác nhận hủy đơn"));
        alert.setHeaderText(Localization.text("Hủy đơn Pending"));
        alert.setContentText(Localization.text(
                "Đơn đang chờ sẽ chuyển sang trạng thái đã hủy và không thể chỉnh sửa."));
        alert.getButtonTypes().setAll(ButtonType.CANCEL, ButtonType.OK);
        localizeSalesDialogButtons(alert);
        return alert.showAndWait().filter(ButtonType.OK::equals).isPresent();
    }

    private void showSaleDetails(SalesService service, ModuleRow sale) {
        try {
            Dialog<ButtonType> dialog = new Dialog<>();
            dialog.setTitle(Localization.text("Chi tiết đơn hàng"));
            dialog.setHeaderText(sale.values().get(0));
            dialog.initModality(Modality.APPLICATION_MODAL);
            dialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);
            localizeSalesDialogButtons(dialog);
            dialog.getDialogPane().getStyleClass().add("form-dialog");
            TableView<ModuleRow> details = new TableView<>();
            details.getStyleClass().add("data-table");
            details.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
            List<String> columns = List.of(
                    "Mã sản phẩm", "Sản phẩm", "Đơn vị", "Số lượng",
                    "Đơn giá", "Thành tiền", "Hướng dẫn", "Ngày điều trị", "Loại thuốc");
            for (int index = 0; index < columns.size(); index++) {
                final int columnIndex = index;
                TableColumn<ModuleRow, String> column = new TableColumn<>(Localization.text(columns.get(index)));
                column.setCellValueFactory(cell -> {
                    List<String> values = cell.getValue().values();
                    String value = columnIndex < values.size() ? values.get(columnIndex) : "—";
                    if (columnIndex == 4 || columnIndex == 5) {
                        value = formatSaleMoney(new BigDecimal(value));
                    } else if (columnIndex == 2) {
                        value = Localization.saleUnitText(value);
                    }
                    return new javafx.beans.property.ReadOnlyStringWrapper(value);
                });
                if (index == 6 || index == 8) {
                    column.setPrefWidth(index == 6 ? 260 : 134);
                    column.setCellFactory(ignored -> new TableCell<>() {
                        private final Label label = new Label();

                        {
                            label.setWrapText(true);
                            label.maxWidthProperty().bind(widthProperty().subtract(16));
                        }

                        @Override
                        protected void updateItem(String value, boolean empty) {
                            super.updateItem(value, empty);
                            label.setText(value);
                            setGraphic(empty ? null : label);
                        }
                    });
                }
                details.getColumns().add(column);
            }
            details.setItems(FXCollections.observableArrayList(service.findSaleDetails(sale.id())));
            details.setPlaceholder(new Label(Localization.text("Đơn hàng chưa có dòng sản phẩm.")));
            dialog.getDialogPane().setContent(details);
            dialog.getDialogPane().setPrefSize(1000, 480);
            dialog.showAndWait();
        } catch (IllegalArgumentException | IllegalStateException
                 | vn.ninhkieupharma.pharmacy.common.dao.DataAccessException exception) {
            showSalesError(Localization.text("Không thể tải chi tiết đơn hàng"),
                    Localization.text(exception.getMessage()));
        }
    }

    private void refreshCheckoutPreview(List<CheckoutLineControls> lines, Label subtotalLabel) {
        SalesMoney money = SalesMoney.capture(exchangeRateService);
        BigDecimal subtotal = BigDecimal.ZERO;
        boolean invalidQuantity = false;
        for (CheckoutLineControls line : lines) {
            SaleProduct product = line.product();
            line.lineTotal().setText("—");
            if (product == null) {
                line.unitPrice().setText("");
                continue;
            }
            String unitPrice = CheckoutProductPicker.hasPrice(product)
                    ? money.format(product.sellingPrice(), 2) + " / " + Localization.saleUnitText(product.unit())
                    : Localization.text("Chưa đặt giá");
            line.unitPrice().setText(product.code() + " · " + Localization.text("Đơn giá") + " " + unitPrice);
            if (!CheckoutProductPicker.hasPrice(product)) {
                continue;
            }
            try {
                BigDecimal quantity = parseCheckoutQuantity(line.quantity().getText());
                BigDecimal amount = product.sellingPrice().multiply(quantity).setScale(2, RoundingMode.HALF_UP);
                line.lineTotal().setText(money.format(amount, 2));
                subtotal = subtotal.add(amount);
            } catch (IllegalArgumentException ignored) {
                invalidQuantity = true;
            }
        }
        subtotalLabel.getStyleClass().removeAll("form-error", "invoice-total");
        subtotalLabel.getStyleClass().add(invalidQuantity ? "form-error" : "invoice-total");
        subtotalLabel.setText(invalidQuantity
                ? Localization.text("Nhập số lượng hợp lệ để xem tạm tính.")
                : Localization.text("Tạm tính (chưa trừ ưu đãi/điểm): ")
                        + money.format(subtotal, 2));
    }

    private void updateSaleAllergyWarnings(
            SalesService salesService,
            ModuleRow customer,
            List<CheckoutLineControls> lines,
            Label status) {
        try {
            Optional<UUID> customerId = Optional.ofNullable(customer).map(ModuleRow::id);
            List<UUID> productIds = lines.stream()
                    .map(CheckoutLineControls::product)
                    .filter(Objects::nonNull)
                    .map(SaleProduct::id)
                    .distinct()
                    .toList();
            List<SaleAllergyWarning> warnings = customerId.isEmpty() || productIds.isEmpty()
                    ? List.of() : salesService.findAllergyWarnings(customerId, productIds);
            for (CheckoutLineControls line : lines) {
                List<SaleAllergyWarning> productWarnings = warnings.stream()
                        .filter(warning -> line.product() != null
                                && warning.productId().equals(line.product().id()))
                        .toList();
                boolean hasWarning = !productWarnings.isEmpty();
                line.allergyWarning().setVisible(hasWarning);
                line.allergyWarning().setManaged(hasWarning);
                line.row().getStyleClass().remove("allergy-warning-line");
                if (hasWarning) {
                    line.row().getStyleClass().add("allergy-warning-line");
                    line.allergyWarning().setText(productWarnings.stream()
                            .map(warning -> Localization.text("Dị ứng: ")
                                    + warning.allergenName() + " · "
                                    + Localization.text("Thành phần: ")
                                    + warning.ingredientName())
                            .distinct()
                            .collect(java.util.stream.Collectors.joining("\n")));
                } else {
                    line.allergyWarning().setText("");
                }
            }
            status.getStyleClass().setAll("helper-text");
        } catch (vn.ninhkieupharma.pharmacy.common.dao.DataAccessException exception) {
            status.setText(Localization.text(exception.getMessage()));
            status.getStyleClass().setAll("form-error");
        }
    }

    private boolean confirmAllergyWarnings(List<SaleAllergyWarning> warnings) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle(Localization.text("Cảnh báo dị ứng"));
        alert.setHeaderText(Localization.text("Có thành phần trùng với dị ứng đã khai báo"));
        Label warningMessage = dialogErrorLabel();
        warningMessage.setText(Localization.text(
                "Chỉ tiếp tục sau khi đã kiểm tra và xác nhận tư vấn với khách hàng:") + "\n"
                + warnings.stream()
                        .map(warning -> warning.productName() + " — "
                                + warning.ingredientName() + " (" + warning.allergenName() + ")")
                        .distinct()
                        .collect(java.util.stream.Collectors.joining("\n")));
        alert.getDialogPane().setContent(warningMessage);
        alert.getButtonTypes().setAll(ButtonType.CANCEL, ButtonType.OK);
        localizeSalesDialogButtons(alert);
        return alert.showAndWait().filter(ButtonType.OK::equals).isPresent();
    }

    private void showSaleAgeWarnings(List<SaleAgeWarning> warnings, javafx.stage.Window owner) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(Localization.text("Cảnh báo tuổi khách hàng"));
        alert.setHeaderText(Localization.text("Đơn hàng có sản phẩm giới hạn độ tuổi."));
        Label warningMessage = dialogErrorLabel();
        warningMessage.setText(warnings.stream()
                .map(warning -> switch (warning.status()) {
                    case UNDERAGE -> Localization.text(
                            "Khách hàng chưa đủ tuổi dùng %s. Tuổi tối thiểu là %d.").formatted(
                            warning.productName(), warning.minimumAge());
                    case UNVERIFIED -> Localization.text(
                            "Chưa xác minh được tuổi khách hàng cho %s (tối thiểu %d tuổi). "
                                    + "Vẫn có thể tiếp tục bán.").formatted(
                            warning.productName(), warning.minimumAge());
                })
                .distinct()
                .collect(java.util.stream.Collectors.joining("\n")));
        alert.getDialogPane().setContent(warningMessage);
        alert.getButtonTypes().setAll(ButtonType.OK);
        alert.initOwner(owner);
        localizeSalesDialogButtons(alert);
        alert.showAndWait();
    }

    private boolean confirmSalePayment(SaleQuote quote, javafx.stage.Window owner) {
        SalesMoney money = SalesMoney.capture(exchangeRateService);
        if (!money.available()) {
            showSalesError(Localization.text("Xác nhận thanh toán"), Localization.text("Tỷ giá chưa sẵn sàng"));
            return false;
        }
        SaleReceipt amounts = quote.amounts();
        ButtonType confirm = new ButtonType(Localization.text("Đã thu tiền"), ButtonBar.ButtonData.OK_DONE);
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION,
                formatSaleReceipt(amounts, money), confirm, ButtonType.CANCEL);
        alert.setTitle(Localization.text("Xác nhận thanh toán"));
        alert.setHeaderText(Localization.text("Số tiền cần thu: ") + money.format(amounts.total(), 2));
        alert.initOwner(owner);
        if (!quote.picks().isEmpty()) {
            Label receipt = new Label(formatSaleReceipt(amounts, money));
            receipt.setWrapText(true);
            Label heading = new Label(Localization.text("Vị trí lấy thuốc"));
            heading.getStyleClass().add("field-label");
            Label picks = new Label(formatSalePicks(quote.picks()));
            picks.setId("checkout-payment-picks");
            picks.setWrapText(true);
            picks.setPadding(new Insets(6));
            ScrollPane scroll = new ScrollPane(picks);
            scroll.setFitToWidth(true);
            scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
            scroll.setPrefViewportHeight(Math.min(210, 54.0 * quote.picks().size()));
            alert.getDialogPane().setContent(new VBox(8, receipt, heading, scroll));
            alert.getDialogPane().setPrefWidth(480);
        }
        localizeSalesDialogButtons(alert);
        ((Button) alert.getDialogPane().lookupButton(confirm)).setDefaultButton(false);
        ((Button) alert.getDialogPane().lookupButton(ButtonType.CANCEL)).setDefaultButton(true);
        return alert.showAndWait().filter(confirm::equals).isPresent();
    }

    private static String formatSalePicks(List<SaleStockPreview.Pick> picks) {
        return picks.stream().map(pick -> pick.productName() + " · "
                + pick.quantity().stripTrailingZeros().toPlainString() + " "
                + Localization.saleUnitText(pick.unit()) + "\n"
                + Localization.text("Vị trí kho") + " " + pick.locationCode() + " (" + pick.locationName() + ")"
                + " · " + Localization.text("Mã lô") + " " + pick.batchCode()
                + " · " + Localization.text("Hạn dùng") + " " + pick.expiryDate())
                .collect(java.util.stream.Collectors.joining("\n\n"));
    }

    private void localizeSalesDialogButtons(Dialog<?> dialog) {
        var pane = dialog.getDialogPane();
        for (ButtonType type : pane.getButtonTypes()) {
            if (pane.lookupButton(type) instanceof Button button) {
                if (type == ButtonType.OK) {
                    button.setText(Localization.text("Xác nhận"));
                } else if (type == ButtonType.CANCEL) {
                    button.setText(Localization.text("Hủy"));
                } else if (type == ButtonType.CLOSE) {
                    button.setText(Localization.text("Đóng"));
                }
            }
        }
    }

    private String formatSaleReceipt(SaleReceipt receipt) {
        return formatSaleReceipt(receipt, SalesMoney.capture(exchangeRateService));
    }

    private String formatSaleReceipt(SaleReceipt receipt, SalesMoney money) {
        return Localization.text("Mã đơn: ") + receipt.saleCode()
                + "\n" + Localization.text("Tạm tính: ") + money.format(receipt.subtotal(), 2)
                + "\n" + Localization.text("Giảm khuyến mãi: ") + money.format(receipt.promotionDiscount(), 2)
                + (receipt.promotionCode().isBlank() ? "" : " (" + receipt.promotionCode() + ")")
                + "\n" + Localization.text("Giảm bằng điểm: ") + money.format(receipt.pointsDiscount(), 2)
                + "\n" + Localization.text("Tổng thanh toán: ") + money.format(receipt.total(), 2)
                + "\n" + Localization.text("Điểm đã dùng / tích lũy / còn lại: ")
                + receipt.pointsRedeemed() + " / " + receipt.pointsEarned() + " / " + receipt.remainingPoints();
    }

    private String formatSaleMoney(BigDecimal amount) {
        return SalesMoney.capture(exchangeRateService).format(amount, 2);
    }

    private String formatInventoryMoney(BigDecimal amount) {
        NumberFormat formatter = NumberFormat.getNumberInstance(
                Localization.isEnglish() ? Locale.US : Locale.forLanguageTag("vi-VN"));
        formatter.setMaximumFractionDigits(2);
        formatter.setMinimumFractionDigits(amount.stripTrailingZeros().scale() > 0 ? 2 : 0);
        return formatter.format(amount) + " ₫";
    }

    private String formatProductMoney(BigDecimal amountVnd) {
        return new SalesMoney(true, exchangeRateService.snapshot().usdToVnd()).format(amountVnd, 2);
    }

    private String customerPickerText(ModuleRow customer) {
        String phone = customer.values().get(1);
        String email = customer.values().get(2);
        String contact = !phone.isBlank() ? phone : email;
        return customer.values().get(0) + (contact.isBlank() ? "" : " · " + contact);
    }

    private void updateSalesCustomerDetails(ModuleRow customer, Label details) {
        if (customer == null) {
            details.setText(Localization.text("Chưa gắn khách hàng với đơn này."));
            details.getStyleClass().remove("form-error");
            return;
        }
        List<String> values = customer.values();
        String phone = values.get(1).isBlank()
                ? Localization.text("Chưa có số điện thoại")
                : values.get(1);
        String email = values.get(2).isBlank()
                ? Localization.text("Chưa có email")
                : values.get(2);
        String allergies = values.get(3).isBlank()
                ? Localization.text("Chưa ghi nhận")
                : values.get(3);
        String birthDate = values.size() > 5 ? values.get(5) : "";
        String birthDetails = switch (birthDate.length()) {
            case 0 -> Localization.text("Chưa có ngày sinh");
            case 10 -> Localization.text("Tuổi: ") + java.time.Period.between(
                    LocalDate.parse(birthDate), LocalDate.now(ZoneId.of("Asia/Ho_Chi_Minh"))).getYears();
            default -> Localization.text("Ngày sinh: ") + birthDate;
        };
        details.setText(Localization.text("Tên: ") + values.get(0)
                + " · " + Localization.text("Điện thoại: ") + phone
                + " · " + Localization.text("Email: ") + email
                + "\n" + birthDetails
                + " · " + Localization.text("Điểm tích lũy hiện có: ") + formatLoyaltyPoints(customer)
                + "\n" + Localization.text("Dị ứng: ") + allergies);
        if (values.get(3).isBlank()) {
            details.getStyleClass().remove("form-error");
        } else if (!details.getStyleClass().contains("form-error")) {
            details.getStyleClass().add("form-error");
        }
    }

    private static String formatLoyaltyPoints(ModuleRow customer) {
        return NumberFormat.getIntegerInstance(Localization.isEnglish() ? Locale.US : Locale.forLanguageTag("vi-VN"))
                .format(Long.parseLong(customer.values().get(4)));
    }

    private void editSalesCustomer(
            CustomerLoyaltyService customerService,
            ModuleRow selectedCustomer,
            String initialPhone,
            ObservableList<ModuleRow> customers,
            ObjectProperty<ModuleRow> selectedCustomerState,
            boolean[] updatingSearch,
            TextField customerSearch,
            Popup suggestionsPopup,
            ListView<ModuleRow> suggestions,
            Label customerStatus) {
        ModuleRow draft = selectedCustomer;
        while (true) {
            java.util.Optional<List<String>> submitted = createSalesCustomerProfileDialog(draft, initialPhone);
            if (submitted.isEmpty()) {
                return;
            }
            List<String> values = submitted.orElseThrow();
            try {
                ModuleRow savedCustomer = selectedCustomer == null
                        ? customerService.createFromSale(values)
                        : customerService.updateFromSale(selectedCustomer.id(), values);
                customers.removeIf(customer -> customer.id().equals(savedCustomer.id()));
                customers.add(savedCustomer);
                customers.sort(java.util.Comparator.comparing(
                        customer -> customer.values().get(0), String.CASE_INSENSITIVE_ORDER));
                selectSalesCustomer(customerService, savedCustomer, customers, selectedCustomerState,
                        updatingSearch, customerSearch, suggestionsPopup, suggestions, customerStatus);
                return;
            } catch (IllegalArgumentException | IllegalStateException | java.util.NoSuchElementException
                     | vn.ninhkieupharma.pharmacy.common.dao.DataAccessException
                     | UnsupportedOperationException exception) {
                showSalesError(Localization.text("Không thể cập nhật khách hàng"),
                        Localization.text(exception.getMessage()));
                draft = new ModuleRow(
                        selectedCustomer == null ? UUID.randomUUID() : selectedCustomer.id(),
                        salesCustomerDraft(values,
                                selectedCustomer == null ? "0" : selectedCustomer.values().get(4)));
            }
        }
    }

    private java.util.Optional<List<String>> createSalesCustomerProfileDialog(
            ModuleRow existingCustomer, String initialPhone) {
        List<String> oldValues = existingCustomer == null ? List.of() : existingCustomer.values();
        Dialog<List<String>> dialog = new Dialog<>();
        dialog.setTitle(Localization.text(existingCustomer == null ? "Thêm khách hàng" : "Sửa thông tin khách hàng"));
        dialog.setHeaderText(Localization.text("Thông tin khách hàng dùng tại quầy"));
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.getDialogPane().getButtonTypes().setAll(ButtonType.CANCEL, ButtonType.OK);
        localizeSalesDialogButtons(dialog);
        dialog.getDialogPane().getStyleClass().add("form-dialog");

        TextField name = customerTextField(oldValues, 0);
        TextField phone = customerTextField(oldValues, 1);
        if (existingCustomer == null) {
            phone.setText(initialPhone);
        }
        TextField email = customerTextField(oldValues, 2);
        CustomerBirthDateFields dateOfBirth = customerBirthDateFields(oldValues, 5);
        TextArea allergies = new TextArea(oldValues.size() > 3 ? oldValues.get(3) : "");
        allergies.setPromptText(Localization.text("Mỗi dòng: một chất dị ứng"));
        allergies.setPrefRowCount(4);
        allergies.setWrapText(true);
        allergies.getStyleClass().add("text-input");

        GridPane fields = new GridPane();
        fields.setHgap(16);
        fields.setVgap(12);
        fields.setPadding(new Insets(12, 0, 8, 0));
        addCustomerProfileFields(fields, name, phone, email, dateOfBirth);
        addCustomerField(fields, 3, "Chất dị ứng", allergies);
        if (oldValues.size() > 4) {
            Label loyaltyPoints = new Label(Localization.text("Điểm hiện có: ") + oldValues.get(4));
            loyaltyPoints.getStyleClass().add("helper-text");
            addCustomerField(fields, 4, "Điểm", loyaltyPoints);
        }
        Label validationMessage = dialogErrorLabel();
        Label note = new Label(Localization.text(
                "Nhân viên không thể thay đổi điểm tích lũy hoặc trạng thái hạn chế bán."));
        note.getStyleClass().add("helper-text");
        VBox content = new VBox(12, validationMessage, fields, note);
        dialog.getDialogPane().setContent(content);
        dialog.getDialogPane().setPrefWidth(620);

        javafx.scene.Node okButton = dialog.getDialogPane().lookupButton(ButtonType.OK);
        okButton.addEventFilter(ActionEvent.ACTION, event -> {
            String validationError = validateCustomerForm(
                    name, phone, email, dateOfBirth, false, "");
            if (!validationError.isEmpty()) {
                validationMessage.setText(Localization.text(validationError));
                event.consume();
            }
        });
        dialog.setResultConverter(button -> button == ButtonType.OK
                ? List.of(name.getText().trim(), phone.getText().trim(),
                        email.getText().trim(), allergies.getText().trim(),
                        dateOfBirth.value())
                : null);
        return dialog.showAndWait();
    }

    private List<String> salesCustomerDraft(List<String> values, String points) {
        return List.of(values.get(0), values.get(1), values.get(2), values.get(3), points, values.get(4));
    }

    private Node createSalesWorkspace(
            ModuleDefinition module, FeatureModuleService featureService) {
        HBox workspace = new HBox(18);
        workspace.setFillHeight(true);
        VBox catalog = new VBox(12);
        catalog.getStyleClass().add("dashboard-panel");
        catalog.setMinWidth(420);
        HBox.setHgrow(catalog, Priority.ALWAYS);
        List<DemoData.Product> catalogProducts = productsInCatalog();
        Label catalogTitle = new Label(Localization.text("Sản phẩm mẫu · ")
                + catalogProducts.size() + Localization.text(" mặt hàng"));
        catalogTitle.getStyleClass().add("section-title");
        Label inventoryNote = new Label(Localization.text("Tồn kho và giá bán chỉ mang tính minh họa."));
        inventoryNote.getStyleClass().add("helper-text");
        TextField productSearch = new TextField();
        productSearch.setPromptText(Localization.text("Tìm tên sản phẩm hoặc mã hàng..."));
        productSearch.getStyleClass().add("search-input");

        FlowPane productGrid = new FlowPane(12, 12);
        productGrid.getStyleClass().add("product-grid");
        List<ProductCard> products = catalogProducts.stream()
                .map(this::productCard)
                .toList();
        productGrid.getChildren().setAll(products.stream().map(ProductCard::node).toList());
        productSearch.textProperty().addListener((observable, oldValue, query) -> {
            String normalizedQuery = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
            List<Node> matches = products.stream()
                    .filter(card -> (card.product().name() + " " + card.product().code() + " "
                                    + Localization.text(card.product().category()))
                            .toLowerCase(Locale.ROOT).contains(normalizedQuery))
                    .map(ProductCard::node)
                    .toList();
            productGrid.getChildren().setAll(matches);
        });
        catalog.getChildren().addAll(catalogTitle, inventoryNote, productSearch, productGrid);

        VBox invoice = new VBox(12);
        invoice.setPrefWidth(320);
        invoice.setMinWidth(300);
        invoice.setMaxWidth(360);
        invoice.getStyleClass().add("invoice-panel");
        Label invoiceTitle = new Label(Localization.text("Hóa đơn mẫu"));
        invoiceTitle.getStyleClass().add("section-title");
        ComboBox<String> customer = new ComboBox<>();
        customer.getItems().addAll(
                Localization.text("Khách lẻ"),
                Localization.text("Nguyễn Thị Mai · KH0001"),
                Localization.text("Trần Văn Nam · KH0002"));
        customer.getSelectionModel().select(1);
        customer.setMaxWidth(Double.MAX_VALUE);
        customer.getStyleClass().add("text-input");

        ObservableList<DemoData.Product> cart = FXCollections.observableArrayList(
                catalogProducts.stream().limit(2).toList());
        VBox cartItems = new VBox(8);
        VBox.setVgrow(cartItems, Priority.ALWAYS);
        Label loyalty = new Label(Localization.text("Điểm tích lũy mẫu: 1.250 điểm"));
        loyalty.getStyleClass().add("helper-text");
        Label total = new Label();
        total.getStyleClass().add("invoice-total");
        refreshCart(cart, cartItems, total);

        for (ProductCard card : products) {
            card.addButton().setOnAction(event -> {
                if (card.product().stock() > 0) {
                    cart.add(card.product());
                    refreshCart(cart, cartItems, total);
                } else {
                    showInformation(Localization.text("Hết hàng mẫu"),
                            Localization.text("Sản phẩm minh họa này hiện không còn tồn kho."));
                }
            });
        }

        Button clear = new Button(Localization.text("Xóa giỏ"));
        clear.getStyleClass().add("button-secondary");
        clear.setMaxWidth(Double.MAX_VALUE);
        clear.setOnAction(event -> {
            cart.clear();
            refreshCart(cart, cartItems, total);
        });
        Button checkout = new Button(Localization.text("Hoàn tất hóa đơn"));
        checkout.getStyleClass().add("button-primary");
        checkout.setMaxWidth(Double.MAX_VALUE);
        checkout.setOnAction(event -> {
            if (cart.isEmpty()) {
                showInformation(Localization.text("Không thể tạo hóa đơn"),
                        Localization.text("Vui lòng thêm ít nhất một sản phẩm vào giỏ."));
                return;
            }
            long invoiceNumber = 842L + featureService.findAll(module).size();
            String invoiceId = "HD" + String.format(Locale.ROOT, "%05d", invoiceNumber);
            String dateTime = java.time.LocalDateTime.now().format(
                    java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
            long amount = cart.stream().mapToLong(DemoData.Product::price).sum();
            List<String> invoiceRow = List.of(
                    invoiceId,
                    dateTime,
                    List.of("Khách lẻ", "Nguyễn Thị Mai · KH0001", "Trần Văn Nam · KH0002")
                            .get(customer.getSelectionModel().getSelectedIndex()),
                    "Nhân viên demo",
                    Long.toString(amount),
                    "Hoàn tất");
            runMutation(() -> featureService.create(module, invoiceRow), () -> {
                cart.clear();
                refreshCart(cart, cartItems, total);
                showInformation(Localization.text("Đã tạo hóa đơn"),
                        Localization.text("Hóa đơn mẫu đã được thêm vào dữ liệu phiên chạy: ") + invoiceId);
            });
        });
        invoice.getChildren().addAll(invoiceTitle, customer, cartItems, loyalty, total, clear, checkout);
        workspace.getChildren().addAll(catalog, invoice);
        VBox.setVgrow(workspace, Priority.ALWAYS);
        return workspace;
    }

    private List<DemoData.Product> productsInCatalog() {
        ModuleDefinition productsModule = ModuleCatalog.MODULES.stream()
                .filter(module -> module.id().equals("UC-08"))
                .findFirst()
                .orElseThrow();
        Map<String, DemoData.Product> sampleProducts = DemoData.products().stream()
                .collect(java.util.stream.Collectors.toMap(DemoData.Product::code, product -> product));
        return featureServices.forModule(productsModule).findAll(productsModule).stream()
                .filter(row -> row.values().size() >= 5)
                .map(row -> {
                    List<String> values = row.values();
                    DemoData.Product sample = sampleProducts.get(values.get(0));
                    return new DemoData.Product(
                            values.get(0),
                            values.get(1),
                            values.get(2),
                            values.get(3),
                            values.get(4),
                            sample == null ? 0 : sample.price(),
                            sample == null ? 0 : sample.stock());
                })
                .toList();
    }

    private void refreshCart(
            ObservableList<DemoData.Product> cart,
            VBox cartItems,
            Label total) {
        cartItems.getChildren().clear();
        for (DemoData.Product product : cart) {
            HBox item = new HBox(8);
            item.setAlignment(Pos.CENTER_LEFT);
            item.getStyleClass().add("cart-item");
            VBox details = new VBox(4);
            Label name = new Label(product.name());
            name.getStyleClass().add("cart-item-name");
            Label price = new Label(formatCurrency(product.price()));
            price.getStyleClass().add("helper-text");
            details.getChildren().addAll(name, price);
            HBox.setHgrow(details, Priority.ALWAYS);
            Button remove = new Button("−");
            remove.getStyleClass().add("button-secondary");
            remove.setOnAction(event -> {
                cart.remove(product);
                refreshCart(cart, cartItems, total);
            });
            item.getChildren().addAll(details, remove);
            cartItems.getChildren().add(item);
        }
        long subtotal = cart.stream().mapToLong(DemoData.Product::price).sum();
        total.setText(Localization.text("Tổng thanh toán     ") + formatCurrency(subtotal));
    }

    private ProductCard productCard(DemoData.Product product) {
        VBox card = new VBox(8);
        card.setPrefWidth(190);
        card.getStyleClass().add("product-card");
        Label category = new Label(Localization.text(product.category()));
        category.getStyleClass().add("overview-label");
        Label name = new Label(product.name());
        name.setWrapText(true);
        name.getStyleClass().add("cart-item-name");
        Label code = new Label(product.code() + " · " + Localization.text(product.unit()));
        code.getStyleClass().add("helper-text");
        Label price = new Label(formatCurrency(product.price()));
        price.getStyleClass().add("overview-value");
        Label stock = new Label(Localization.text("Tồn mẫu: ") + product.stock());
        stock.getStyleClass().add("helper-text");
        Button add = new Button(Localization.text("Thêm vào hóa đơn"));
        add.getStyleClass().add("button-secondary");
        add.setMaxWidth(Double.MAX_VALUE);
        card.getChildren().addAll(category, name, code, price, stock, add);
        return new ProductCard(product, card, add);
    }

    private String formatCurrency(long amount) {
        return formatSaleMoney(BigDecimal.valueOf(amount));
    }

    private static Label formErrorLabel() {
        Label label = new Label();
        label.getStyleClass().add("form-error");
        label.setWrapText(true);
        label.setMinHeight(Region.USE_PREF_SIZE);
        label.visibleProperty().bind(label.textProperty().isNotEmpty());
        label.managedProperty().bind(label.visibleProperty());
        return label;
    }

    private static Label dialogErrorLabel() {
        Label label = formErrorLabel();
        label.getStylesheets().add(appStylesheet());
        return label;
    }

    private static String appStylesheet() {
        return Objects.requireNonNull(PageRenderer.class.getResource(
                "/vn/ninhkieupharma/pharmacy/styles/app.css")).toExternalForm();
    }

    private void showSalesError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.getButtonTypes().setAll(ButtonType.CLOSE);
        localizeSalesDialogButtons(alert);
        Label content = dialogErrorLabel();
        content.setText(message);
        alert.getDialogPane().setContent(content);
        alert.getDialogPane().setPrefWidth(480);
        alert.showAndWait();
    }

    private void showInformation(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

}
