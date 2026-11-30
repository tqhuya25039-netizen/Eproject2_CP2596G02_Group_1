package vn.ninhkieupharma.pharmacy.common.dao;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.junit.jupiter.api.function.Executable;
import vn.ninhkieupharma.pharmacy.common.auth.User;
import vn.ninhkieupharma.pharmacy.common.auth.UserRole;
import vn.ninhkieupharma.pharmacy.common.model.ModuleRow;
import vn.ninhkieupharma.pharmacy.common.service.Localization;
import vn.ninhkieupharma.pharmacy.common.service.ModuleCatalog;
import vn.ninhkieupharma.pharmacy.common.time.VietnamDate;
import vn.ninhkieupharma.pharmacy.config.DatabaseConnection;
import vn.ninhkieupharma.pharmacy.domain.sales.PromotionStatus;
import vn.ninhkieupharma.pharmacy.domain.sales.PromotionsLoyaltyService;
import vn.ninhkieupharma.pharmacy.domain.sales.SaleLineRequest;
import vn.ninhkieupharma.pharmacy.domain.sales.SaleOrderRequest;
import vn.ninhkieupharma.pharmacy.domain.sales.SaleReceipt;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@EnabledIfEnvironmentVariable(named = MySqlTestSchema.ENABLED_ENV, matches = "true")
class PromotionMySqlIntegrationTest {
    @Test
    void checkoutSelectsEligibleProgramsAndRespectsSeparatePointsWindows() throws Exception {
        try (MySqlTestSchema schema = MySqlTestSchema.withCurrentSchema()) {
            assertSeedSchedulesDoNotOverlap(schema);
            schema.executeScript("""
                    UPDATE promotions SET is_active = FALSE;
                    UPDATE products SET selling_price = 12000 WHERE product_id = 1;
                    UPDATE inventory_batches
                    SET expiry_date = '2099-12-31', quantity_on_hand = 20
                    WHERE product_id = 1;
                    """);
            schema.runInChild(CheckoutScenario.class);
        }
    }

    private static void assertSeedSchedulesDoNotOverlap(MySqlTestSchema schema) throws SQLException {
        try (var connection = schema.connect();
             var statement = connection.createStatement();
             var result = statement.executeQuery("""
                     SELECT
                         (SELECT COUNT(*) FROM promotions a
                          JOIN promotions b ON a.promotion_id < b.promotion_id
                              AND a.starts_at <= b.ends_at AND b.starts_at <= a.ends_at
                          WHERE a.is_active = 1 AND b.is_active = 1),
                         (SELECT COUNT(*) FROM loyalty_programs WHERE is_active = 1)
                     """)) {
            assertTrue(result.next());
            assertEquals(0, result.getInt(1));
            assertEquals(1, result.getInt(2));
        }
    }

    public static final class CheckoutScenario {
        public static void main(String[] args) throws Exception {
            String schema = System.getenv("PHARMACY_DB_NAME");
            if (schema == null || !schema.matches("pharmacy_test_[a-f0-9]{32}")) {
                throw new IllegalStateException("The promotion scenario requires a disposable test database.");
            }
            RelationalFeatureModuleDAO repository =
                    new RelationalFeatureModuleDAO(new User(2, "admin_demo", "", UserRole.ADMIN, true));
            SalesCheckoutDAO sales = new SalesCheckoutDAO();
            LocalDate today = VietnamDate.today();
            LocalDate yesterday = today.minusDays(1);
            LocalDate tomorrow = today.plusDays(1);
            LocalDate end = today.plusDays(3);
            var first = insertLegacyPromotion(repository, promotion(
                    "CURRENT-FIRST", "20", today, tomorrow, tomorrow, end, "1800", "0:0.05;8500:0.1", "ACTIVE"));
            var tied = insertLegacyPromotion(repository, promotion(
                    "CURRENT-TIE", "20", today, today, tomorrow, end, "2000", "0:0.5", "ACTIVE"));
            var completedAccrual = insertLegacyPromotion(repository, promotion(
                    "ACCRUAL-ENDED", "15", yesterday, yesterday, yesterday, end, "1800", "0:0.5", "ACTIVE"));
            var expired = insertLegacyPromotion(repository, promotion(
                    "EXPIRED", "90", yesterday, yesterday, yesterday, yesterday, "2000", "0:0.5", "ACTIVE"));
            var future = insertLegacyPromotion(repository, promotion(
                    "FUTURE", "95", tomorrow, tomorrow, end, end, "2000", "0:0.5", "ACTIVE"));
            var disabled = insertLegacyPromotion(repository, promotion(
                    "DISABLED", "99", tomorrow, tomorrow, end, end, "2000", "0:0.5", "INACTIVE"));
            var pointsOnly = insertLegacyPromotion(repository, promotion(
                    "POINTS-ONLY", "0", today, today, tomorrow, end, "1750", "0:0.2", "ACTIVE"));

            var product = sales.findSaleProducts().stream()
                    .filter(row -> "SP0001".equals(row.code()))
                    .findFirst().orElseThrow();
            var customer = repository.findCustomersAvailableForSale().stream()
                    .filter(row -> row.id().getLeastSignificantBits() == 1)
                    .findFirst().orElseThrow();
            var request = new SaleOrderRequest(Optional.of(customer.id()),
                    List.of(new SaleLineRequest(product.id(), BigDecimal.ONE, "", 1)),
                    "", null, "", "", "", "", 1, List.of());
            var pending = sales.createPendingSale(1, request);
            java.util.function.Supplier<SaleReceipt> quote = () ->
                    sales.quotePendingSale(1, pending.id(), pending.revision(), request).amounts();

            var module = ModuleCatalog.MODULES.stream().filter(row -> row.id().equals("UC-18"))
                    .findFirst().orElseThrow();
            var promotions = new PromotionsLoyaltyService(repository);
            var newProgram = promotion(
                    "PENDING-TODAY", "30", today, today, end, end, "2000", "0:0.5", "ACTIVE");
            var newSchedule = promotion(
                    "SCHEDULED", "85", tomorrow, tomorrow, end, end, "2000", "0:1", "PENDING");

            assertThrows(IllegalArgumentException.class, () -> promotions.create(module, newProgram));
            assertThrows(IllegalArgumentException.class, () -> repository.create("UC-18", newSchedule));
            var conflictingDraft = insertLegacyPromotion(repository, promotion(
                    "LEGACY-DRAFT", "30", today, today, end, end, "2000", "0:0.5", "PENDING"));
            assertThrows(IllegalArgumentException.class, () -> repository.confirmPromotion(conflictingDraft.id()));
            assertStatus(repository, conflictingDraft, today, PromotionStatus.PENDING);
            promotions.delete(module, conflictingDraft.id());
            assertStatus(repository, disabled, today, PromotionStatus.DISABLED);
            assertStatus(repository, expired, today, PromotionStatus.EXPIRED);
            assertThrows(IllegalArgumentException.class, () -> repository.delete("UC-18", disabled.id()));
            assertThrows(IllegalArgumentException.class, () -> repository.delete("UC-18", expired.id()));
            assertThrows(IllegalArgumentException.class, () -> repository.disablePromotion(expired.id()));

            assertQuote(quote.get(), "CURRENT-FIRST", "2400.00", "1000.00", 8);
            promotions.disable(module, first.id());
            assertQuote(quote.get(), "CURRENT-TIE", "2400.00", "2000.00", 38);
            promotions.disable(module, tied.id());
            assertQuote(quote.get(), "ACCRUAL-ENDED", "1800.00", "1800.00", 8);
            promotions.disable(module, completedAccrual.id());
            assertQuote(quote.get(), "POINTS-ONLY", "0.00", "1750.00", 20);
            promotions.disable(module, pointsOnly.id());
            assertThrows(IllegalArgumentException.class, () -> promotions.create(module, newProgram));
            promotions.disable(module, future.id());

            var futureDraft = promotions.create(module, promotion(
                    "DRAFT-TO-DELETE", "80", tomorrow, tomorrow, end, end, "2000", "0:1", "PENDING"));
            assertThrows(IllegalArgumentException.class, () -> promotions.create(module, newSchedule));
            promotions.update(module, futureDraft.id(), promotion(
                    "DRAFT-TO-DELETE", "80", tomorrow, tomorrow, tomorrow, end, "2000", "0:1;100:2", "PENDING"));
            assertStatus(repository, futureDraft, today, PromotionStatus.PENDING);
            assertEquals(new StoredWindow(false, tomorrow.atTime(23, 59, 59), end.atTime(23, 59, 58)),
                    storedWindow(futureDraft).orElseThrow());
            assertEquals(2, tierCount(futureDraft));
            promotions.delete(module, futureDraft.id());
            assertTrue(storedWindow(futureDraft).isEmpty());
            assertEquals(0, tierCount(futureDraft));

            var scheduled = promotions.create(module, newSchedule);
            promotions.confirm(module, scheduled.id());
            assertStatus(repository, scheduled, today, PromotionStatus.CONFIRMED);
            assertThrows(IllegalArgumentException.class, () -> repository.delete("UC-18", scheduled.id()));
            assertThrows(IllegalArgumentException.class, () -> repository.update("UC-18", scheduled.id(),
                    promotion("SCHEDULED", "85", tomorrow, tomorrow, end, end, "2000", "0:1", "PENDING")));
            assertQuote(quote.get(), "", "0.00", "1000.00", 11);
            StoredWindow originalSchedule = storedWindow(scheduled).orElseThrow();
            promotions.disable(module, scheduled.id());
            assertStatus(repository, scheduled, today, PromotionStatus.DISABLED);
            assertEquals(new StoredWindow(false, originalSchedule.earningEndsAt(), originalSchedule.endsAt()),
                    storedWindow(scheduled).orElseThrow());
            assertThrows(IllegalArgumentException.class, () -> promotions.confirm(module, scheduled.id()));

            var pendingProgram = promotions.create(module, newProgram);
            assertStatus(repository, pendingProgram, today, PromotionStatus.PENDING);
            assertEquals(new StoredWindow(false, end.atTime(23, 59, 58), end.atTime(23, 59, 58)),
                    storedWindow(pendingProgram).orElseThrow());
            assertThrows(IllegalArgumentException.class, () -> repository.disablePromotion(pendingProgram.id()));
            assertQuote(quote.get(), "", "0.00", "1000.00", 11);
            promotions.confirm(module, pendingProgram.id());
            assertStatus(repository, pendingProgram, today, PromotionStatus.ACTIVE);
            assertEquals(
                    new StoredWindow(true, end.atTime(23, 59, 59), end.atTime(23, 59, 59)),
                    storedWindow(pendingProgram).orElseThrow());
            assertQuote(quote.get(), "PENDING-TODAY", "3600.00", "2000.00", 32);
            promotions.disable(module, pendingProgram.id());
            assertStatus(repository, pendingProgram, today, PromotionStatus.DISABLED);
            assertQuote(quote.get(), "", "0.00", "1000.00", 11);
            assertOnlyOneConcurrentDraft(repository, tomorrow, end);
            assertNonOverlappingWindows(repository, today, end.plusDays(1));
        }

        private static void assertNonOverlappingWindows(
                RelationalFeatureModuleDAO repository, LocalDate today, LocalDate firstStart) throws SQLException {
            LocalDate firstEnd = firstStart.plusDays(2);
            var first = repository.create("UC-18", promotion("FUTURE-FIRST", "10", firstStart,
                    firstStart, firstStart.plusDays(1), firstEnd, "1000", "0:1", "PENDING"));

            // One campaign's redemption end and another's accrual start share the same day.
            assertOverlap(() -> repository.create("UC-18", promotion("SAME-DAY", "10", firstEnd,
                    firstEnd, firstEnd, firstEnd, "1000", "0:1", "PENDING")),
                    "FUTURE-FIRST", firstStart, firstEnd);
            LocalDate nextStart = firstEnd.plusDays(1);
            LocalDate nextEnd = nextStart.plusDays(1);
            var next = repository.create("UC-18", promotion("FUTURE-NEXT", "10", nextStart,
                    nextStart, nextEnd, nextEnd, "1000", "0:1", "PENDING"));
            repository.confirmPromotion(first.id());
            repository.confirmPromotion(next.id());
            assertStatus(repository, first, today, PromotionStatus.CONFIRMED);
            assertStatus(repository, next, today, PromotionStatus.CONFIRMED);

            LocalDate editableStart = nextEnd.plusDays(1);
            LocalDate editableEnd = editableStart.plusDays(2);
            var editable = repository.create("UC-18", promotion("EDITABLE", "10", editableStart,
                    editableStart, editableEnd, editableEnd, "1000", "0:1", "PENDING"));
            var beforeRejectedUpdate = loadPromotion(repository, editable);
            assertOverlap(() -> repository.update("UC-18", editable.id(), promotion("EDITABLE", "10", nextEnd,
                    nextEnd, editableEnd, editableEnd, "1000", "0:1;100:2", "PENDING")),
                    "FUTURE-NEXT", nextStart, nextEnd);
            assertEquals(beforeRejectedUpdate, loadPromotion(repository, editable));
            repository.update("UC-18", editable.id(), promotion("EDITABLE", "10", editableStart,
                    editableStart, editableEnd, editableEnd, "1000", "0:1;100:2", "PENDING"));
            assertEquals(2, tierCount(editable));

            repository.disablePromotion(next.id());
            var replacement = repository.create("UC-18", promotion("REPLACEMENT", "10", nextStart,
                    nextStart, nextEnd, nextEnd, "1000", "0:1", "PENDING"));
            assertStatus(repository, replacement, today, PromotionStatus.PENDING);

            var disabledImport = repository.create("UC-18", promotion("DISABLED-IMPORT", "10", firstStart,
                    firstStart, firstEnd, firstEnd, "1000", "0:1", "DISABLED"));
            assertStatus(repository, disabledImport, today, PromotionStatus.DISABLED);
            LocalDate yesterday = today.minusDays(1);
            var historicalDraft = repository.create("UC-18", promotion("HISTORICAL-DRAFT", "10", yesterday,
                    yesterday, yesterday, yesterday, "1000", "0:1", "PENDING"));
            assertStatus(repository, historicalDraft, today, PromotionStatus.PENDING);
            assertOverlap(() -> repository.create("UC-18", promotion("HISTORICAL-OVERLAP", "10", yesterday,
                    yesterday, yesterday, yesterday, "1000", "0:1", "PENDING")),
                    "HISTORICAL-DRAFT", yesterday, yesterday);
        }

        private static void assertOverlap(Executable operation, String code, LocalDate start, LocalDate end) {
            var error = assertThrows(IllegalArgumentException.class, operation);
            assertEquals(Localization.text("Khoảng ngày trùng với chương trình")
                    + " " + code + " (" + start + " – " + end + ").", error.getMessage());
        }

        private static ModuleRow insertLegacyPromotion(RelationalFeatureModuleDAO repository, List<String> values)
                throws SQLException {
            boolean pending = "PENDING".equals(values.get(9));
            LocalDate earningEnd = LocalDate.parse(values.get(5));
            LocalDate end = LocalDate.parse(values.get(6));
            try (var connection = DatabaseConnection.getConnection();
                 var statement = connection.prepareStatement("""
                         INSERT INTO promotions (promotion_code, promotion_name, discount_percent, starts_at,
                             points_redemption_starts_at, points_earning_ends_at, ends_at,
                             redemption_vnd_per_point, is_active)
                         VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                         """);
                 var insertTier = connection.prepareStatement("""
                         INSERT INTO promotion_point_tiers
                             (promotion_id, minimum_invoice_total_vnd, points_rate_percent)
                         SELECT promotion_id, ?, ? FROM promotions WHERE promotion_code = ?
                         """)) {
                statement.setString(1, values.get(0));
                statement.setString(2, values.get(1));
                statement.setBigDecimal(3, new BigDecimal(values.get(2)));
                statement.setObject(4, LocalDate.parse(values.get(3)).atStartOfDay());
                statement.setObject(5, LocalDate.parse(values.get(4)).atStartOfDay());
                statement.setObject(6, earningEnd.atTime(23, 59, pending && earningEnd.equals(end) ? 58 : 59));
                statement.setObject(7, end.atTime(23, 59, pending ? 58 : 59));
                statement.setBigDecimal(8, new BigDecimal(values.get(7)));
                statement.setBoolean(9, "ACTIVE".equals(values.get(9)));
                statement.executeUpdate();
                for (String tier : values.get(8).split(";")) {
                    String[] amounts = tier.split(":");
                    insertTier.setBigDecimal(1, new BigDecimal(amounts[0]));
                    insertTier.setBigDecimal(2, new BigDecimal(amounts[1]));
                    insertTier.setString(3, values.get(0));
                    insertTier.executeUpdate();
                }
            }
            return repository.findAll("UC-18").stream()
                    .filter(row -> row.values().getFirst().equals(values.getFirst())).findFirst().orElseThrow();
        }

        private static void assertOnlyOneConcurrentDraft(
                RelationalFeatureModuleDAO repository, LocalDate start, LocalDate end) throws Exception {
            var startTogether = new CyclicBarrier(2);
            try (var workers = Executors.newFixedThreadPool(2)) {
                var first = workers.submit(() -> tryCreateDraft(repository, "CONCURRENT-A", start, end, startTogether));
                var second = workers.submit(() -> tryCreateDraft(repository, "CONCURRENT-B", start, end, startTogether));
                assertEquals(1, first.get(15, TimeUnit.SECONDS) + second.get(15, TimeUnit.SECONDS));
            }
            assertEquals(1, repository.findAll("UC-18").stream()
                    .filter(row -> row.values().getFirst().startsWith("CONCURRENT-")).count());
        }

        private static int tryCreateDraft(RelationalFeatureModuleDAO repository, String code,
                LocalDate start, LocalDate end, CyclicBarrier startTogether) throws Exception {
            startTogether.await(5, TimeUnit.SECONDS);
            try {
                repository.create("UC-18", promotion(code, "5", start, start, end, end, "1000", "0:1", "PENDING"));
                return 1;
            } catch (IllegalArgumentException blocked) {
                assertTrue(blocked.getMessage().startsWith(Localization.text("Khoảng ngày trùng với chương trình")));
                return 0;
            }
        }

        private static void assertStatus(
                RelationalFeatureModuleDAO repository, ModuleRow promotion, LocalDate today, PromotionStatus expected) {
            assertEquals(expected, PromotionStatus.at(loadPromotion(repository, promotion), today));
        }

        private static ModuleRow loadPromotion(RelationalFeatureModuleDAO repository, ModuleRow promotion) {
            return repository.findAll("UC-18").stream()
                    .filter(row -> row.id().equals(promotion.id()))
                    .findFirst().orElseThrow();
        }

        private static Optional<StoredWindow> storedWindow(ModuleRow promotion) throws SQLException {
            try (var connection = DatabaseConnection.getConnection();
                 var statement = connection.prepareStatement("""
                         SELECT is_active, points_earning_ends_at, ends_at FROM promotions WHERE promotion_id = ?
                         """)) {
                statement.setLong(1, promotion.id().getLeastSignificantBits());
                try (var result = statement.executeQuery()) {
                    return result.next() ? Optional.of(new StoredWindow(
                            result.getBoolean(1), result.getObject(2, LocalDateTime.class),
                            result.getObject(3, LocalDateTime.class))) : Optional.empty();
                }
            }
        }

        private static int tierCount(ModuleRow promotion) throws SQLException {
            try (var connection = DatabaseConnection.getConnection();
                 var statement = connection.prepareStatement("""
                         SELECT COUNT(*) FROM promotion_point_tiers WHERE promotion_id = ?
                         """)) {
                statement.setLong(1, promotion.id().getLeastSignificantBits());
                try (var result = statement.executeQuery()) {
                    assertTrue(result.next());
                    return result.getInt(1);
                }
            }
        }

        private record StoredWindow(boolean active, LocalDateTime earningEndsAt, LocalDateTime endsAt) {}

        private static void assertQuote(SaleReceipt receipt, String code, String saleDiscount,
                String pointsDiscount, long pointsEarned) {
            assertEquals(code, receipt.promotionCode());
            assertEquals(new BigDecimal(saleDiscount), receipt.promotionDiscount());
            assertEquals(new BigDecimal(pointsDiscount), receipt.pointsDiscount());
            assertEquals(pointsEarned, receipt.pointsEarned());
        }

        private static List<String> promotion(String code, String discount,
                LocalDate start, LocalDate redemptionStart, LocalDate accrualEnd, LocalDate end,
                String redemptionValue, String tiers, String status) {
            return List.of(code, code, discount, start.toString(), redemptionStart.toString(), accrualEnd.toString(),
                    end.toString(), redemptionValue, tiers, status);
        }
    }
}
