package vn.ninhkieupharma.pharmacy.ui;

import javafx.application.Platform;
import javafx.event.Event;
import javafx.scene.control.RadioButton;
import javafx.scene.layout.HBox;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import org.junit.jupiter.api.Test;
import vn.ninhkieupharma.pharmacy.common.auth.UserRole;
import org.junit.jupiter.api.io.TempDir;
import vn.ninhkieupharma.pharmacy.common.service.Localization;
import vn.ninhkieupharma.pharmacy.common.service.ModuleCatalog;
import vn.ninhkieupharma.pharmacy.common.model.ModuleRow;
import vn.ninhkieupharma.pharmacy.common.model.ModuleDefinition;
import vn.ninhkieupharma.pharmacy.domain.sales.SalesReport;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PageRendererTest {
    @Test
    void productRadioFilterAllowsClearingTheSelectedOption() throws Exception {
        CountDownLatch started = new CountDownLatch(1);
        boolean ownsToolkit;
        try {
            Platform.startup(started::countDown);
            ownsToolkit = true;
        } catch (IllegalStateException alreadyStarted) {
            started.countDown();
            ownsToolkit = false;
        }
        try {
            assertTrue(started.await(15, TimeUnit.SECONDS));
            FutureTask<Void> scenario = new FutureTask<>(() -> {
                PageRenderer.ProductRadioFilter filter =
                        new PageRenderer.ProductRadioFilter("Status", List.of("ACTIVE", "INACTIVE"));
                HBox choices = (HBox) filter.getChildren().get(1);
                RadioButton active = (RadioButton) choices.getChildren().get(0);
                RadioButton inactive = (RadioButton) choices.getChildren().get(1);

                active.setSelected(true);
                assertEquals("ACTIVE", filter.value());
                inactive.setSelected(true);
                assertFalse(active.isSelected());
                assertEquals("INACTIVE", filter.value());
                Event.fireEvent(inactive, new MouseEvent(
                        MouseEvent.MOUSE_PRESSED, 0, 0, 0, 0, MouseButton.PRIMARY, 1,
                        false, false, false, false, true, false, false,
                        false, false, true, null));
                assertEquals("", filter.value());
                return null;
            });
            Platform.runLater(scenario);
            scenario.get(15, TimeUnit.SECONDS);
        } finally {
            if (ownsToolkit) {
                Platform.exit();
            }
        }
    }

    @Test
    void requiredFieldsAreMarkedForGenericCreateAndEditForms() {
        assertTrue(PageRenderer.isRequiredFormField("UC-02", 3));
        assertFalse(PageRenderer.isRequiredFormField("UC-02", 4));
        assertTrue(PageRenderer.isRequiredFormField("UC-03", 2));
        assertFalse(PageRenderer.isRequiredFormField("UC-03", 4));
        assertTrue(PageRenderer.isRequiredFormField("UC-04", 2));
        assertFalse(PageRenderer.isRequiredFormField("UC-04", 3));
        assertTrue(PageRenderer.isRequiredFormField("UC-07", 0));
        assertTrue(PageRenderer.isRequiredFormField("UC-09", 0));
        assertTrue(PageRenderer.isRequiredFormField("UC-09", 1));
        assertFalse(PageRenderer.isRequiredFormField("UC-09", 2));
    }

    @Test
    void countsCompletedShiftsFromTheWorkHoursReport() {
        assertEquals(3, PageRenderer.completedShiftCount("3/5 ca (Phủ 60.0%)"));
        assertEquals(0, PageRenderer.completedShiftCount("0/0 ca (Phủ 0.0%)"));
        assertEquals(7, PageRenderer.completedShiftCount("7"));
    }

    @Test
    void formatsSalesMoneyInUsdOrVndWithoutChangingTheOriginalAmount() {
        BigDecimal amountVnd = new BigDecimal("50500.25");
        SalesMoney vietnamese = new SalesMoney(false, null);
        SalesMoney english = new SalesMoney(true, new BigDecimal("25000"));

        assertEquals("50.500,25 VNĐ", vietnamese.format(amountVnd, 2));
        assertEquals("2.02 USD", english.format(amountVnd, 2));
        assertEquals("0.000004 USD", english.format(new BigDecimal("0.1"), 8));
        assertEquals(amountVnd, vietnamese.displayAmount(amountVnd, 2));
        assertEquals(new BigDecimal("50500.00"), english.toVnd(new BigDecimal("2.02")));
        assertFalse(new SalesMoney(true, null).available());
        assertEquals(Localization.text("Tỷ giá chưa sẵn sàng"), new SalesMoney(true, null).format(amountVnd, 2));
    }

    @Test
    void salesReportExportsNumericUsdWithCurrencyHeaders(@TempDir Path tempDir) throws Exception {
        var money = new SalesMoney(true, new BigDecimal("25000"));
        var module = ModuleCatalog.MODULES.stream()
                .filter(candidate -> candidate.id().equals("UC-19")).findFirst().orElseThrow();
        var rows = List.of(new ModuleRow(UUID.randomUUID(), List.of("2026-11", "2", "125000", "2500", "62500")));
        Path csv = tempDir.resolve("revenue.csv");

        PageRenderer.writeCsvReport(csv, PageRenderer.salesReportExportDefinition(module, money),
                PageRenderer.salesReportExportRows(rows, money));

        List<String> lines = Files.readAllLines(csv);
        assertTrue(lines.get(0).contains("(USD)"));
        assertEquals("2026-11,2,5.00,0.10,2.50", lines.get(1));
        assertEquals("125000", rows.getFirst().values().get(2));
    }

    @Test
    void parsesOptionalSalesReportAmountsWithVietnameseThousandsSeparators() {
        assertNull(PageRenderer.parseReportAmount(" "));
        assertEquals(new BigDecimal("1000000"), PageRenderer.parseReportAmount("1.000.000"));
        assertEquals(new BigDecimal("500000"), PageRenderer.parseReportAmount("500,000"));
        assertThrows(IllegalArgumentException.class, () -> PageRenderer.parseReportAmount("1.5"));
        assertThrows(IllegalArgumentException.class, () -> PageRenderer.parseReportAmount("-1"));
    }

    @Test
    void parsesPositiveCheckoutQuantitiesAtSchemaPrecision() {
        assertEquals(new BigDecimal("1.250"), PageRenderer.parseCheckoutQuantity("1,250"));
        for (String invalid : List.of("0", "-1", "1.2345", "1e2", "1000000000")) {
            assertThrows(IllegalArgumentException.class, () -> PageRenderer.parseCheckoutQuantity(invalid));
        }
    }

    @Test
    void customerSuggestionsNarrowAsPhoneDigitsAreTyped() {
        ModuleRow customer = new ModuleRow(
                UUID.randomUUID(),
                List.of("Nguyễn Thị Mai", "0912345678", "", "", "125"));

        assertTrue(PageRenderer.matchesSalesCustomerQuery(customer, "0"));
        assertTrue(PageRenderer.matchesSalesCustomerQuery(customer, "09"));
        assertFalse(PageRenderer.matchesSalesCustomerQuery(customer, "08"));
    }

    @Test
    void customerSuggestionsMatchNamesWithoutCaseSensitivity() {
        ModuleRow customer = new ModuleRow(
                UUID.randomUUID(),
                List.of("Nguyễn Thị Mai", "0912345678", "", "", "125"));

        assertTrue(PageRenderer.matchesSalesCustomerQuery(customer, "nguyễn"));
    }

    @Test
    void supplierProductLookupMatchesExactSupplierNamesWithoutVietnameseAccents() {
        String supplierNames = "Công ty An Bình | An Bình Logistics";

        assertTrue(PageRenderer.productSuppliedBySupplier(supplierNames, "cong ty an binh"));
        assertFalse(PageRenderer.productSuppliedBySupplier(supplierNames, "An Bình Logistics Plus"));
        assertFalse(PageRenderer.productSuppliedBySupplier(supplierNames, "Không liên quan"));
    }

    @Test
    void searchableChoiceFieldsKeepCustomDosageAndUnitValuesButRejectUnknownCategories() {
        List<String> options = List.of("Viên nén", "Viên nang");

        assertEquals("Viên nén",
                SearchableChoiceField.resolveValue(options, "vien nen", false));
        assertNull(SearchableChoiceField.resolveValue(options, "tự nhập", false));
        assertEquals("tự nhập",
                SearchableChoiceField.resolveValue(options, " tự nhập ", true));
    }

    @Test
    void productSupplierSelectionUsesOnlyTheFirstLegacySupplier() {
        assertEquals("Công ty An Bình", PageRenderer.singleSupplierValue(
                "Công ty An Bình | An Bình Logistics"));
        assertEquals("Công ty An Bình", PageRenderer.singleSupplierValue("  Công ty An Bình  "));
        assertEquals("", PageRenderer.singleSupplierValue(" | "));
        assertEquals("", PageRenderer.singleSupplierValue(null));
    }

    @Test
    void productChoiceSuggestionsIncludeDistinctValuesSavedOnExistingProducts() {
        ModuleRow savedProduct = new ModuleRow(
                UUID.randomUUID(),
                List.of("SP0001", "Sản phẩm", "Danh mục", "Dạng tự nhập", "Đơn vị tự nhập"));

        assertEquals(
                List.of("Viên nén", "Dạng tự nhập"),
                PageRenderer.productChoiceOptions(List.of("Viên nén"), List.of(savedProduct), 3, ""));
        assertEquals(
                List.of("Viên", "Đơn vị tự nhập"),
                PageRenderer.productChoiceOptions(List.of("Viên"), List.of(savedProduct), 4, ""));
    }

    @Test
    void checkoutPrefillsOnlyUnusedPhoneNumberSearches() {
        ModuleRow customer = new ModuleRow(UUID.randomUUID(), List.of("Mai", "0912345678"));
        List<ModuleRow> customers = List.of(customer);

        assertEquals("091 234 5679", PageRenderer.salesCustomerPhonePrefill(" 091 234 5679 ", customers));
        assertEquals("+84 (912) 345-679", PageRenderer.salesCustomerPhonePrefill("+84 (912) 345-679", customers));
        assertEquals("0912345", PageRenderer.salesCustomerPhonePrefill("0912345", customers));
        assertEquals("", PageRenderer.salesCustomerPhonePrefill("091-234-5678", customers));
        assertEquals("", PageRenderer.salesCustomerPhonePrefill("09123", customers));
        assertEquals("", PageRenderer.salesCustomerPhonePrefill("mai@example.com", customers));
        assertEquals("", PageRenderer.salesCustomerPhonePrefill("Mai · 0912345678", customers));
    }

    @Test
    void catalogMutationsAreAdminOnly() {
        for (String moduleId : List.of("UC-07", "UC-08", "UC-09", "UC-13")) {
            assertTrue(PageRenderer.canWriteModule(moduleId, UserRole.ADMIN));
            assertFalse(PageRenderer.canWriteModule(moduleId, UserRole.STAFF));
        }
        assertTrue(PageRenderer.canWriteModule("UC-13", UserRole.ADMIN));
        assertFalse(PageRenderer.canWriteModule("UC-13", UserRole.STAFF));
    }

    @Test
    void availabilityDoesNotUseGenericEmployeeSelectionActions() {
        assertFalse(PageRenderer.canWriteModule("UC-02", UserRole.ADMIN));
        assertFalse(PageRenderer.canWriteModule("UC-02", UserRole.STAFF));
        var availability = ModuleCatalog.MODULES.stream()
                .filter(module -> module.id().equals("UC-02"))
                .findFirst()
                .orElseThrow();
        assertEquals(5, availability.columns().size());
    }

    @Test
    void onlyAdminsCanConfirmInventoryWorkflows() {
        for (String moduleId : List.of("UC-12", "UC-14")) {
            assertTrue(PageRenderer.canConfirmInventoryWorkflow(moduleId, UserRole.ADMIN));
            assertFalse(PageRenderer.canConfirmInventoryWorkflow(moduleId, UserRole.STAFF));
        }
        assertFalse(PageRenderer.canConfirmInventoryWorkflow("UC-13", UserRole.ADMIN));
    }

    @Test
    void productDefinitionRetainsItsDataFields() {
        ModuleDefinition products = ModuleCatalog.MODULES.stream()
                .filter(module -> module.id().equals("UC-08"))
                .findFirst()
                .orElseThrow();

        assertEquals(12, products.columns().size());
        assertEquals("Giá bán (USD)", products.columns().get(5));
        assertEquals("Tuổi tối thiểu", products.columns().get(9));
        assertEquals("Hoạt chất (phân tách bằng ;)", products.columns().get(10));
        assertEquals("Giá nhập từng NCC (USD)", products.columns().get(11));
        assertEquals(products.columns(), products.formFields());
    }

    @Test
    void productPriceEntryAcceptsOnlyDigitsAndTwoDecimalPlaces() {
        assertTrue(PageRenderer.isValidUsdAmountInput(""));
        assertTrue(PageRenderer.isValidUsdAmountInput("250"));
        assertTrue(PageRenderer.isValidUsdAmountInput("1.25"));
        assertFalse(PageRenderer.isValidUsdAmountInput("12usd"));
        assertFalse(PageRenderer.isValidUsdAmountInput("1.234"));
        assertFalse(PageRenderer.isValidUsdAmountInput("1,000"));
        assertFalse(PageRenderer.isValidUsdAmountInput(".25"));
        assertFalse(PageRenderer.isValidUsdAmountInput("-1"));
    }

    @Test
    void productMinimumAgeAcceptsOnlyValuesFromZeroToOneHundredTwenty() {
        assertEquals(0, PageRenderer.parseProductMinimumAge(""));
        assertEquals(0, PageRenderer.parseProductMinimumAge("0"));
        assertEquals(120, PageRenderer.parseProductMinimumAge("120"));
        assertThrows(IllegalArgumentException.class, () -> PageRenderer.parseProductMinimumAge("abc"));
        assertThrows(IllegalArgumentException.class, () -> PageRenderer.parseProductMinimumAge("-1"));
        assertThrows(IllegalArgumentException.class, () -> PageRenderer.parseProductMinimumAge("121"));
        assertTrue(PageRenderer.isValidProductAgeInput(""));
        assertTrue(PageRenderer.isValidProductAgeInput("120"));
        assertFalse(PageRenderer.isValidProductAgeInput("121"));
        assertFalse(PageRenderer.isValidProductAgeInput("-1"));
        assertFalse(PageRenderer.isValidProductAgeInput("abc"));
    }

    @Test
    void supplierPhoneInputAllowsPhoneFormattingButRejectsLetters() {
        assertTrue(PageRenderer.isValidSupplierPhoneInput(""));
        assertTrue(PageRenderer.isValidSupplierPhoneInput("+1 (202) 555-0144"));
        assertTrue(PageRenderer.isValidSupplierPhoneInput("012-345-6789"));
        assertFalse(PageRenderer.isValidSupplierPhoneInput("01234abc"));
        assertFalse(PageRenderer.isValidSupplierPhoneInput("++12025550144"));
        assertFalse(PageRenderer.isValidSupplierPhoneInput("-1234567"));
    }

    @Test
    void catalogCodesIncrementTheLargestNumericSuffix() {
        List<ModuleRow> products = List.of(
                new ModuleRow(UUID.randomUUID(), List.of("SP0008")),
                new ModuleRow(UUID.randomUUID(), List.of("SP0012")),
                new ModuleRow(UUID.randomUUID(), List.of("SP-99")));
        List<ModuleRow> suppliers = List.of(
                new ModuleRow(UUID.randomUUID(), List.of("NCC001")),
                new ModuleRow(UUID.randomUUID(), List.of("NCC1103")));

        assertEquals("SP0013", PageRenderer.nextCatalogCode("SP", products, 0));
        assertEquals("NCC1104", PageRenderer.nextCatalogCode("NCC", suppliers, 0));
    }

    @Test
    void productFiltersMatchFieldsAndInclusivePriceRange() {
        ModuleRow product = new ModuleRow(UUID.randomUUID(),
                List.of("SP0001", "Paracetamol 500mg", "Thuốc giảm đau", "Viên nén", "Vỉ",
                        "15000.00", "No", "ACTIVE", "Dược phẩm Hậu Giang", "0", "hidden ingredient", "NCC001=8000"));
        ModuleRow inactiveProduct = new ModuleRow(UUID.randomUUID(),
                List.of("SP0002", "Vitamin C", "Vitamin & khoáng chất", "Viên nén", "Hộp",
                        "68000", "No", "INACTIVE", "Dược phẩm Hậu Giang", "0", "Vitamin C", "NCC001=40000"));
        List<String> columnQueries = List.of("", "para", "", "", "", "", "", "", "HẬU", "", "", "");

        assertTrue(PageRenderer.matchesProductFilters(
                product, "", columnQueries, new BigDecimal("15000"), new BigDecimal("15000")));
        assertFalse(PageRenderer.matchesProductFilters(
                product, "", columnQueries, new BigDecimal("15000.01"), null));
        assertFalse(PageRenderer.matchesProductFilters(
                product, "", List.of("", "para", "", "", "", "", "", "INACTIVE", "", "", "", ""),
                null, null));
        assertTrue(PageRenderer.matchesProductFilters(
                product, "", List.of("", "", "", "", "", "", "", "ACTIVE", "", "", "", ""), null, null));
        assertFalse(PageRenderer.matchesProductFilters(
                inactiveProduct, "", List.of("", "", "", "", "", "", "", "ACTIVE", "", "", "", ""), null, null));
        assertTrue(PageRenderer.matchesProductFilters(
                inactiveProduct, "", List.of("", "", "", "", "", "", "", "INACTIVE", "", "", "", ""), null, null));
        assertTrue(PageRenderer.matchesProductFilters(
                product, "", List.of("", "", "", "", "", "", "No", "", "", "", "", ""), null, null));
        assertFalse(PageRenderer.matchesProductFilters(
                product, "", List.of("", "", "", "", "", "", "Yes", "", "", "", "", ""), null, null));
        assertTrue(PageRenderer.matchesProductFilters(
                product, "THUOC GIAM DAU", List.of("", "", "", "", "", "", "", "", "", "", "", ""),
                null, null));
        assertFalse(PageRenderer.matchesProductFilters(
                product, "hidden ingredient", List.of("", "", "", "", "", "", "", "", "", "", "", ""),
                null, null));
        assertFalse(PageRenderer.matchesProductFilters(
                product, "NCC001=8000", List.of("", "", "", "", "", "", "", "", "", "", "", ""),
                null, null));
        assertTrue(PageRenderer.matchesProductFilters(
                product, "", List.of("", "", "THUỐC GIẢM ĐAU", "", "", "", "", "", "", "", "", ""),
                null, null));
        assertEquals(new BigDecimal("15000"), PageRenderer.parseProductPriceBound("15.000"));
        assertEquals(new BigDecimal("20000"), PageRenderer.parseProductPriceBound("20,000"));
        assertNull(PageRenderer.parseProductPriceBound("-1"));
    }

    @Test
    void trendChartDataGroupsCountsAndFillsMissingPeriodsWithZero() {
        List<ModuleRow> rows = List.of(
                reportRow("2026-Q2", "Ngành A", "2 SP"),
                reportRow("2026-Q1", "Ngành A", "1 SP"),
                reportRow("2026-Q1", "Ngành B", "3 SP"));

        PageRenderer.TrendChartData data = PageRenderer.createTrendChartData(rows, 0, 1);

        assertEquals(List.of("2026-Q1", "2026-Q2"), data.periods());
        assertEquals(List.of("Ngành A", "Ngành B"), data.dimensions());
        assertEquals(List.of(1, 2), data.series().get("Ngành A"));
        assertEquals(List.of(3, 0), data.series().get("Ngành B"));
        assertEquals(List.of(2, 0), data.latestPeriodTotals());
    }

    @Test
    void catalogReportsWriteCsvInTheActiveLanguage(@TempDir Path tempDir) throws Exception {
        ModuleDefinition categoryReport = ModuleCatalog.MODULES.stream()
                .filter(module -> module.id().equals("UC-10")).findFirst().orElseThrow();
        ModuleDefinition supplierReport = ModuleCatalog.MODULES.stream()
                .filter(module -> module.id().equals("UC-11")).findFirst().orElseThrow();
        List<ModuleRow> categoryRows = List.of(
                new ModuleRow(UUID.randomUUID(), List.of(
                        "2026-Q4", "Thuoc khong ke don", "2 SP (1 dạng / 2 NCC)",
                        "20.00%", "Có thể thay thế cơ bản")),
                new ModuleRow(UUID.randomUUID(), List.of(
                        "2026-Q4", "Thực phẩm bổ sung", "5 SP (3 dạng / 2 NCC)",
                        "22,5%", "Nhiều lựa chọn thay thế")),
                new ModuleRow(UUID.randomUUID(), List.of(
                        "2026-Q4", "Cao", "1 SP (1 dạng / 1 NCC)",
                        "7,5%", "Ít mặt hàng - Cần mở rộng")));
        List<ModuleRow> supplierRows = List.of(new ModuleRow(UUID.randomUUID(),
                List.of("2026-11", "Hậu Giang", "2", "50,5%", "Cao")));
        Path categoryCsv = tempDir.resolve("category.csv");
        Path supplierCsv = tempDir.resolve("supplier.csv");
        boolean originalLanguage = Localization.isEnglish();
        try {
            if (!Localization.isEnglish()) {
                Localization.toggleLanguage();
            }
            PageRenderer.writeCsvReport(categoryCsv, Localization.localize(categoryReport), categoryRows);
            assertEquals(List.of(
                    "\uFEFFQuarter,Category,Items (Forms / Suppliers),Share,Substitutability Assessment",
                    "2026-Q4,Over-the-counter medicine,2 items (1 form / 2 suppliers),20.00%,Basic Substitutes Available",
                    "2026-Q4,Supplements,5 items (3 forms / 2 suppliers),22.5%,Many Substitutes",
                    "2026-Q4,Cao,1 item (1 form / 1 supplier),7.5%,Few Items - Expansion Recommended"),
                    Files.readAllLines(categoryCsv));
            PageRenderer.writeCsvReport(supplierCsv, Localization.localize(supplierReport), supplierRows);
            assertEquals(List.of(
                    "\uFEFFPeriod,Supplier,Item Count,Share,Dependency Level",
                    "2026-11,Hậu Giang,2,50.5%,High"),
                    Files.readAllLines(supplierCsv));

            Localization.toggleLanguage();
            PageRenderer.writeCsvReport(categoryCsv, Localization.localize(categoryReport), categoryRows);
            assertEquals("2026-Q4,Cao,1 SP (1 dạng / 1 NCC),\"7,5%\",Ít mặt hàng - Cần mở rộng",
                    Files.readAllLines(categoryCsv).get(3));
            PageRenderer.writeCsvReport(supplierCsv, Localization.localize(supplierReport), supplierRows);
            assertEquals("2026-11,Hậu Giang,2,\"50,5%\",Cao", Files.readAllLines(supplierCsv).get(1));
        } finally {
            if (Localization.isEnglish() != originalLanguage) {
                Localization.toggleLanguage();
            }
        }
    }

    @Test
    void onlyAdminsCanConfirmGoodsReceiptsAndStocktakes() {
        for (String moduleId : List.of("UC-12", "UC-14")) {
            assertTrue(PageRenderer.canConfirmInventoryWorkflow(moduleId, UserRole.ADMIN));
            assertFalse(PageRenderer.canConfirmInventoryWorkflow(moduleId, UserRole.STAFF));
        }
        assertFalse(PageRenderer.canConfirmInventoryWorkflow("UC-15", UserRole.ADMIN));
    }

    @Test
    void staffCanManageCustomersButOnlyAdminsCanArchiveOrConfigureSales() {
        assertTrue(PageRenderer.canWriteModule("UC-16", UserRole.STAFF));
        assertTrue(PageRenderer.canDeleteModule("UC-16", UserRole.ADMIN));
        assertFalse(PageRenderer.canDeleteModule("UC-16", UserRole.STAFF));
        assertFalse(PageRenderer.canWriteModule("UC-17", UserRole.ADMIN));
        assertFalse(PageRenderer.canWriteModule("UC-17", UserRole.STAFF));
        assertTrue(PageRenderer.canWriteModule("UC-18", UserRole.ADMIN));
        assertFalse(PageRenderer.canWriteModule("UC-18", UserRole.STAFF));
        assertFalse(PageRenderer.canWriteModule("UC-19", UserRole.STAFF));
    }

    private ModuleRow reportRow(String period, String dimension, String count) {
        return new ModuleRow(UUID.randomUUID(),
                List.of(period, dimension, count, "50.0%", "Đánh giá"));
    }

    @Test
    void inventoryCsvReportEscapesHeadersAndValues(@TempDir Path tempDir)
            throws Exception {
        ModuleDefinition report = new ModuleDefinition(
                "UC-15", "Inventory", "Inventory", "", "Tạo báo cáo",
                List.of("Thời điểm", "Sản phẩm / lô", "Loại biến động"),
                List.of(), true, true);
        ModuleRow row = new ModuleRow(UUID.randomUUID(),
                List.of("2026-11-23", "Paracetamol, lô \"A\"", "NHAP"));
        Path file = tempDir.resolve("inventory.csv");

        PageRenderer.writeCsvReport(file, report, List.of(row));

        String csv = Files.readString(file);
        assertTrue(csv.contains("Thời điểm,Sản phẩm / lô,Loại biến động"));
        assertTrue(csv.contains("\"Paracetamol, lô \"\"A\"\"\""));
    }

    @Test
    void englishAttendanceCsvTranslatesSystemValuesAndKeepsEmployeeNames(@TempDir Path tempDir)
            throws Exception {
        var module = ModuleCatalog.MODULES.stream()
                .filter(candidate -> candidate.id().equals("UC-06")).findFirst().orElseThrow();
        var rows = List.of(new ModuleRow(UUID.randomUUID(),
                List.of("Nguyễn Thị An", "Ca sang (2026-11-23)", "08:00 - 12:00",
                        "08:09 - Chưa ra", "Đi muộn 9 phút")));
        Path csv = tempDir.resolve("attendance.csv");
        boolean originalLanguage = Localization.isEnglish();
        if (!originalLanguage) {
            Localization.toggleLanguage();
        }
        try {
            PageRenderer.writeCsvReport(csv, Localization.localize(module), rows);
            assertEquals("Nguyễn Thị An,Morning shift (2026-11-23),08:00 - 12:00,08:09 - Not clocked out,9 min late",
                    Files.readAllLines(csv).get(1));
        } finally {
            if (!originalLanguage) {
                Localization.toggleLanguage();
            }
        }
    }

    @Test
    void salesReportCsvKeepsTheSameRowsAndTotalsUsedForPrinting(@TempDir Path tempDir)
            throws Exception {
        LocalDate january = LocalDate.of(2026, 1, 1);
        var report = new SalesReport(SalesReport.Period.QUARTER, january, List.of(
                new SalesReport.Row(january, new SalesReport.Totals(1,
                        new BigDecimal("100.50"), new BigDecimal("5.25"))),
                new SalesReport.Row(january.plusMonths(1), new SalesReport.Totals(2,
                        new BigDecimal("303.25"), new BigDecimal("8.00")))));
        ModuleDefinition module = ModuleCatalog.MODULES.stream()
                .filter(candidate -> candidate.id().equals("UC-19"))
                .findFirst().orElseThrow();
        var printRows = PageRenderer.salesReportOutput(report, report.totals());
        Path file = tempDir.resolve("sales.csv");

        PageRenderer.writeCsvReport(file, module, printRows);

        List<String> csv = Files.readAllLines(file);
        assertEquals(List.of(
                "2026-01,1,100.50,5.25,100.50",
                "2026-02,2,303.25,8.00,151.63",
                Localization.text("Tổng cộng") + ",3,403.75,13.25,134.58"),
                csv.subList(1, csv.size()));
    }

    @Test
    void inventoryMovementTypesFollowTheSelectedLanguage() {
        if (Localization.isEnglish()) {
            Localization.toggleLanguage();
        }
        assertTrue(Localization.movementTypeText("RECEIPT").equals("Nhập hàng"));
        assertTrue(Localization.movementTypeText("ADJUSTMENT").equals("Điều chỉnh"));

        Localization.toggleLanguage();
        assertTrue(Localization.movementTypeText("RECEIPT").equals("Goods Receipt"));
        assertTrue(Localization.movementTypeText("ADJUSTMENT").equals("Adjustment"));
        Localization.toggleLanguage();
    }

    @Test
    void inventoryFiltersMatchVietnameseAndEnglishMovementTypes() {
        List<String> row = List.of(
                "2026-11-23 00:00",
                "Paracetamol / LOT-1",
                "RECEIPT",
                "200",
                "Nhập hàng PN-1",
                "2026-12-01",
                "KE-A1 · Ke A tầng 1");

        assertTrue(PageRenderer.matchesInventoryRow(
                row, "", null, null, "ALL", "ALL", "ALL", LocalDate.of(2026, 11, 23)));
        assertTrue(PageRenderer.matchesInventoryRow(
                row, "", LocalDate.of(2026, 11, 23), LocalDate.of(2026, 11, 23),
                "RECEIPT", "EXPIRING", "KE-A1 · Ke A tầng 1",
                LocalDate.of(2026, 11, 23)));
        assertFalse(PageRenderer.matchesInventoryRow(
                row, "", null, null, "SALE", "ALL", "ALL",
                LocalDate.of(2026, 11, 23)));
    }

    @Test
    void inventorySearchMatchesTheVisibleMovementTypeLabel() {
        List<String> row = List.of(
                "2026-11-23 00:00",
                "Paracetamol / LOT-1",
                "RECEIPT",
                "2",
                "Nhập hàng PN-1",
                "2027-01-01",
                "KE-A1 · Ke A tầng 1");

        assertTrue(PageRenderer.matchesInventoryRow(
                row, Localization.movementTypeText("RECEIPT"), null, null,
                "ALL", "ALL", "ALL", LocalDate.of(2026, 11, 23)));
    }

}
