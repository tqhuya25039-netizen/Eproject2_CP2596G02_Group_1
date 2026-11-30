package vn.ninhkieupharma.pharmacy.common.dao;

import vn.ninhkieupharma.pharmacy.common.model.ModuleRow;
import vn.ninhkieupharma.pharmacy.common.service.Localization;
import vn.ninhkieupharma.pharmacy.common.time.VietnamDate;
import vn.ninhkieupharma.pharmacy.domain.hr.AvailabilitySlot;
import vn.ninhkieupharma.pharmacy.domain.sales.PromotionStatus;
import vn.ninhkieupharma.pharmacy.domain.sales.SaleAllergyWarning;
import vn.ninhkieupharma.pharmacy.domain.sales.SaleLineRequest;
import vn.ninhkieupharma.pharmacy.domain.sales.SaleStockPreview;
import vn.ninhkieupharma.pharmacy.domain.sales.SaleStockShortage;
import vn.ninhkieupharma.pharmacy.domain.sales.SaleOrderRequest;
import vn.ninhkieupharma.pharmacy.domain.sales.SaleProduct;
import vn.ninhkieupharma.pharmacy.domain.sales.SalePendingOrder;
import vn.ninhkieupharma.pharmacy.domain.sales.SaleQuote;
import vn.ninhkieupharma.pharmacy.domain.sales.SaleReceipt;
import vn.ninhkieupharma.pharmacy.domain.sales.SalesReport;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface FeatureModuleDAO {
    enum SupplierCoveragePeriod {
        MONTH, QUARTER, YEAR
    }

    List<ModuleRow> findAll(String moduleId);

    default List<ModuleRow> findSupplierCoverageReport(
            LocalDate fromInclusive, LocalDate toExclusive, SupplierCoveragePeriod period) {
        throw new UnsupportedOperationException("Supplier coverage reporting is not available.");
    }

    default List<ModuleRow> findCategoryTrendReport(
            LocalDate fromInclusive, LocalDate toExclusive, SupplierCoveragePeriod period) {
        throw new UnsupportedOperationException("Category trend reporting is not available.");
    }

    default void confirmScheduleWeek(UUID assignmentId) {
        throw new UnsupportedOperationException("Schedule confirmation is not available.");
    }

    default boolean canAdminConfirmScheduleWeek(UUID assignmentId) {
        return false;
    }

    default void confirmEmployeeSchedule(UUID assignmentId) {
        throw new UnsupportedOperationException("Employee schedule confirmation is not available.");
    }

    default boolean canConfirmEmployeeSchedule(UUID assignmentId) {
        return false;
    }

    default ModuleRow clockIn() {
        throw new UnsupportedOperationException("Clock-in is not available.");
    }

    default ModuleRow clockOut() {
        throw new UnsupportedOperationException("Clock-out is not available.");
    }

    default void confirmPromotion(UUID promotionId) {
        ModuleRow row = findPromotion(promotionId);
        LocalDate today = VietnamDate.today();
        LocalDate start = LocalDate.parse(row.values().get(3));
        LocalDate end = LocalDate.parse(row.values().get(6));
        if (PromotionStatus.at(row, today) != PromotionStatus.PENDING
                || today.isAfter(end)) {
            throw new IllegalArgumentException(
                    "Chương trình không còn ở trạng thái chờ xác nhận hoặc đã quá ngày kết thúc.");
        }
        for (ModuleRow other : findAll("UC-18")) {
            if (!other.id().equals(promotionId) && PromotionStatus.reservesDatesIn(other, start, end, today)) {
                throw new IllegalArgumentException(Localization.text("Khoảng ngày trùng với chương trình")
                        + " " + other.values().get(0)
                        + " (" + other.values().get(3) + " – " + other.values().get(6) + ").");
            }
        }
        updatePromotionStatus(row, PromotionStatus.CONFIRMED);
    }

    default void disablePromotion(UUID promotionId) {
        ModuleRow row = findPromotion(promotionId);
        PromotionStatus status = PromotionStatus.at(row, VietnamDate.today());
        if (status != PromotionStatus.CONFIRMED && status != PromotionStatus.ACTIVE) {
            throw new IllegalArgumentException(
                    "Chỉ chương trình đã xác nhận hoặc đang hoạt động mới có thể vô hiệu hóa.");
        }
        updatePromotionStatus(row, PromotionStatus.DISABLED);
    }

    private ModuleRow findPromotion(UUID promotionId) {
        return findAll("UC-18").stream()
                .filter(row -> row.id().equals(promotionId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("The selected program no longer exists."));
    }

    private void updatePromotionStatus(ModuleRow row, PromotionStatus status) {
        List<String> values = new ArrayList<>(row.values());
        values.set(9, status.name());
        update("UC-18", row.id(), values);
    }

    default List<ModuleRow> findCustomerPurchaseHistory(UUID customerId) {
        throw new UnsupportedOperationException("Customer purchase history is not available.");
    }

    default List<ModuleRow> findCustomerLoyaltyHistory(UUID customerId) {
        throw new UnsupportedOperationException("Customer loyalty history is not available.");
    }

    default ModuleRow updateCustomerProfile(UUID customerId, List<String> values) {
        throw new UnsupportedOperationException("Customer profile editing is not available.");
    }

    default void deleteCustomerWithoutSales(UUID customerId) {
        throw new UnsupportedOperationException("Permanent customer deletion is not available.");
    }

    default List<ModuleRow> findCustomersAvailableForSale() {
        throw new UnsupportedOperationException("Customer lookup for sales is not available.");
    }

    default ModuleRow createCustomerFromSale(List<String> values) {
        throw new UnsupportedOperationException("Customer creation from sales is not available.");
    }

    default ModuleRow updateCustomerFromSale(UUID customerId, List<String> values) {
        throw new UnsupportedOperationException("Customer editing from sales is not available.");
    }

    default List<SaleProduct> findSaleProducts() {
        throw new UnsupportedOperationException("Product lookup for sales is not available.");
    }

    default List<SaleStockShortage> previewSaleStock(List<SaleLineRequest> lines) {
        throw new UnsupportedOperationException("Batch stock checks are not available.");
    }

    default SaleStockPreview previewSalePicking(List<SaleLineRequest> lines) {
        return new SaleStockPreview(List.of(), previewSaleStock(lines));
    }

    default List<SaleAllergyWarning> findSaleAllergyWarnings(
            Optional<UUID> customerId, List<UUID> productIds) {
        throw new UnsupportedOperationException("Allergy checks for sales are not available.");
    }

    default SaleReceipt completeSale(long authenticatedUserId, SaleOrderRequest request) {
        throw new UnsupportedOperationException("Sales checkout is not available.");
    }

    default SalePendingOrder createPendingSale(long authenticatedUserId, SaleOrderRequest request) {
        throw new UnsupportedOperationException("Pending sales are not available.");
    }

    default SalePendingOrder updatePendingSale(
            long authenticatedUserId, UUID saleId, long revision, SaleOrderRequest request) {
        throw new UnsupportedOperationException("Pending sales are not available.");
    }

    default SalePendingOrder findPendingSale(UUID saleId) {
        throw new UnsupportedOperationException("Pending sales are not available.");
    }

    default SaleQuote quotePendingSale(
            long authenticatedUserId, UUID saleId, long revision, SaleOrderRequest request) {
        throw new UnsupportedOperationException("Pending sales are not available.");
    }

    default SaleReceipt completePendingSale(
            long authenticatedUserId, UUID saleId, long revision, SaleOrderRequest request, SaleQuote acceptedQuote) {
        throw new UnsupportedOperationException("Pending sales are not available.");
    }

    default void cancelPendingSale(long authenticatedUserId, UUID saleId, long revision) {
        throw new UnsupportedOperationException("Pending sales are not available.");
    }

    default List<ModuleRow> findSaleDetails(UUID saleId) {
        throw new UnsupportedOperationException("Sales details are not available.");
    }

    default boolean supportsNativeReports() {
        return false;
    }

    default List<String> findActiveEmployeeNames() {
        return findAll("UC-01").stream()
                .filter(row -> row.values().size() > 6
                        && ("ACTIVE".equalsIgnoreCase(row.values().get(6))
                        || "Đang hoạt động".equals(row.values().get(6))))
                .map(row -> row.values().get(1))
                .toList();
    }

    default List<String> findActiveStoreScheduleEmployeeNames() {
        throw new UnsupportedOperationException("Store schedule employees are not available.");
    }

    default int createWeeklyStoreSchedule(LocalDate weekStart, List<String> employeeNames) {
        throw new UnsupportedOperationException("Weekly store scheduling is not available.");
    }

    default String findCurrentEmployeeName() {
        throw new UnsupportedOperationException("Current employee lookup is not available.");
    }

    default int createWeeklyAvailability(LocalDate weekStart, List<AvailabilitySlot> slots) {
        throw new UnsupportedOperationException("Weekly availability is not available.");
    }

    default int updateWeeklyAvailability(LocalDate weekStart, List<AvailabilitySlot> slots) {
        throw new UnsupportedOperationException("Weekly availability editing is not available.");
    }

    default void deleteWeeklyAvailability(LocalDate weekStart) {
        throw new UnsupportedOperationException("Weekly availability deletion is not available.");
    }

    /** Returns completed sales totals by day. Omit both bounds to include all dates. */
    default List<SalesReport.Row> findCompletedSalesByDay(
            LocalDate fromInclusive, LocalDate toExclusive) {
        throw new UnsupportedOperationException("Sales reporting is not available.");
    }

    default SalesReport.FilterOptions findSalesReportOptions() {
        return new SalesReport.FilterOptions(List.of(), List.of(), List.of());
    }

    default SalesReport.Rows findSalesReportRows(SalesReport.Filter filter) {
        throw new UnsupportedOperationException("Sales reporting with filters is not available.");
    }

    void replaceAll(String moduleId, List<List<String>> values);

    ModuleRow create(String moduleId, List<String> values);

    ModuleRow update(String moduleId, UUID rowId, List<String> values);

    void delete(String moduleId, UUID rowId);
}
