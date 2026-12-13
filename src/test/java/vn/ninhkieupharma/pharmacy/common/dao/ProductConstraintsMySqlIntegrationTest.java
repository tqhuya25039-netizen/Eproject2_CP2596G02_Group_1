package vn.ninhkieupharma.pharmacy.common.dao;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import vn.ninhkieupharma.pharmacy.common.auth.User;
import vn.ninhkieupharma.pharmacy.common.auth.UserRole;
import vn.ninhkieupharma.pharmacy.common.model.ModuleRow;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@EnabledIfEnvironmentVariable(named = MySqlTestSchema.ENABLED_ENV, matches = "true")
class ProductConstraintsMySqlIntegrationTest {
    @Test
    void preventsNewProductsFromUsingInactiveCategoriesButAllowsExistingLinks() throws Exception {
        try (MySqlTestSchema schema = MySqlTestSchema.withCurrentSchema()) {
            RelationalFeatureModuleDAO dao = new RelationalFeatureModuleDAO(
                    new User(1, "admin_demo", "", UserRole.ADMIN, true));
            ModuleRow existing = dao.create("UC-08", productValues("SP9001", "60000"));

            schema.execute("UPDATE product_categories SET is_active = 0 "
                    + "WHERE category_name = 'Thuoc khong ke don'");

            assertThrows(IllegalArgumentException.class,
                    () -> dao.create("UC-08", productValues("SP9002", "60000")));
            dao.update("UC-08", existing.id(), existing.values());
        }
    }

    @Test
    void preventsNewProductsFromUsingInactiveSuppliersButAllowsExistingLinks() throws Exception {
        try (MySqlTestSchema schema = MySqlTestSchema.withCurrentSchema()) {
            RelationalFeatureModuleDAO dao = new RelationalFeatureModuleDAO(
                    new User(1, "admin_demo", "", UserRole.ADMIN, true));
            ModuleRow existing = dao.create("UC-08", productValues("SP9003", "60000"));

            schema.execute("UPDATE suppliers SET is_active = 0 WHERE supplier_id = 1001");

            assertThrows(IllegalArgumentException.class,
                    () -> dao.create("UC-08", productValues("SP9004", "60000")));
            dao.update("UC-08", existing.id(), existing.values());
        }
    }

    @Test
    void enforcesSupplierScopedProductNamesWithoutRequiringPurchasePrices() throws Exception {
        try (MySqlTestSchema schema = MySqlTestSchema.withCurrentSchema()) {
            RelationalFeatureModuleDAO dao = new RelationalFeatureModuleDAO(
                    new User(1, "admin_demo", "", UserRole.ADMIN, true));

            ModuleRow first = dao.create("UC-08", productValues("SP9010", "60,000"));
            ModuleRow second = dao.create("UC-08", productValues(
                    "SP9011", "65,000", "Another product", "Cong ty CP Duoc An Phat"));
            ModuleRow sameNameDifferentSupplier = dao.create("UC-08", productValues(
                    "SP9012", "70,000", "ĐƯỢC PHẨM 500 MG",
                    "Cong ty TNHH Y te Phuong Dong"));

            ModuleRow noPurchasePrice = dao.create("UC-08", productValues(
                    "SP9013", "70,000", "No purchase price", "Cong ty CP Duoc An Phat"));
            List<String> duplicateNameSupplier = new ArrayList<>(productValues(
                    "SP9014", "70,000", "DƯỢC PHẨM 500 MG",
                    "Cong ty CP Duoc An Phat"));
            assertThrows(IllegalArgumentException.class, () -> dao.create("UC-08", duplicateNameSupplier));
            long firstId = first.id().getLeastSignificantBits();
            long secondId = second.id().getLeastSignificantBits();
            long thirdId = sameNameDifferentSupplier.id().getLeastSignificantBits();
            long noPriceId = noPurchasePrice.id().getLeastSignificantBits();

            assertEquals(2, scalar(schema,
                    "SELECT COUNT(*) FROM supplier_products WHERE supplier_id = 1001 "
                            + "AND product_id IN (" + firstId + ", " + secondId + ")"));
            assertEquals(0, scalar(schema,
                    "SELECT SUM(purchase_price) FROM supplier_products WHERE product_id IN ("
                            + firstId + ", " + secondId + ")"));
            assertEquals(1, scalar(schema,
                    "SELECT COUNT(DISTINCT category_id) FROM products "
                            + "WHERE product_id IN (" + firstId + ", " + secondId + ", " + thirdId + ")"));
            assertEquals(0, scalar(schema,
                    "SELECT COUNT(*) FROM products WHERE product_code = 'SP9014'"));
            assertEquals(2, scalar(schema,
                    "SELECT COUNT(*) FROM products "
                            + "WHERE REPLACE(LOWER(product_name), 'đ', 'd') = 'duoc pham 500 mg'"));
            assertEquals(1, scalar(schema,
                    "SELECT COUNT(*) FROM supplier_products WHERE supplier_id = 1002 AND product_id = " + thirdId));
            assertEquals(0, scalar(schema,
                    "SELECT purchase_price FROM supplier_products WHERE product_id = " + noPriceId));
            assertEquals(2, scalar(schema,
                    "SELECT COUNT(*) FROM product_ingredients WHERE product_id = " + firstId));
            assertEquals(0, scalar(schema,
                    "SELECT COUNT(*) FROM information_schema.columns "
                            + "WHERE table_schema = DATABASE() AND table_name = 'products' "
                            + "AND column_name = 'barcode'"));

            schema.execute("UPDATE supplier_products SET purchase_price = 61000 "
                    + "WHERE supplier_id = 1001 AND product_id = " + firstId);
            List<String> equalPriceUpdate = new ArrayList<>(first.values());
            equalPriceUpdate.set(5, "61000");
            dao.update("UC-08", first.id(), equalPriceUpdate);

            List<String> invalidUpdate = new ArrayList<>(equalPriceUpdate);
            invalidUpdate.set(5, "60000");
            dao.update("UC-08", first.id(), invalidUpdate);
            assertEquals(60000, scalar(schema,
                    "SELECT selling_price FROM products WHERE product_id = " + firstId));
        }
    }

    private static List<String> productValues(String code, String sellingPrice) {
        return productValues(code, sellingPrice, "Dược phẩm 500 mg",
                "Cong ty CP Duoc An Phat");
    }

    private static List<String> productValues(
            String code, String sellingPrice, String productName, String supplierName) {
        return List.of(code, productName, "Thuoc khong ke don", "",
                "Hộp", sellingPrice, "No", "ACTIVE", supplierName, "0",
                "Amoxicillin; Clavulanic acid", "");
    }

    private static long scalar(MySqlTestSchema schema, String sql) throws SQLException {
        try (var connection = schema.connect();
             var statement = connection.createStatement();
             var resultSet = statement.executeQuery(sql)) {
            if (!resultSet.next()) {
                throw new SQLException("Expected a scalar query result.");
            }
            return resultSet.getLong(1);
        }
    }
}
