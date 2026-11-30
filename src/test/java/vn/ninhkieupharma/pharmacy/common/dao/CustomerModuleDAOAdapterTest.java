package vn.ninhkieupharma.pharmacy.common.dao;

import org.junit.jupiter.api.Test;
import vn.ninhkieupharma.pharmacy.common.model.ModuleRow;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CustomerModuleDAOAdapterTest {
    @Test
    void forwardsTheNormalizedCustomerColumnsToTheRelationalDao() {
        InMemoryFeatureModuleDAO relationalDAO = new InMemoryFeatureModuleDAO();
        CustomerModuleDAOAdapter adapter = new CustomerModuleDAOAdapter(relationalDAO);
        List<String> values = List.of(
                "KH9001", "Test Customer", "0900", "test@example.com",
                "Penicillin", "1250", "ACTIVE", "", "2000-01-02");

        ModuleRow created = adapter.create("UC-16", values);
        assertEquals(values, adapter.findAll("UC-16").get(0).values());

        List<String> updatedValues = List.of(
                "KH9001", "Updated Customer", "0901", "updated@example.com",
                "None", "2000", "BLOCKED", "Review required", "2000-01-02");
        ModuleRow updated = adapter.update("UC-16", created.id(), updatedValues);
        assertEquals(created.id(), updated.id());
        assertEquals(updatedValues, adapter.findAll("UC-16").get(0).values());

        adapter.delete("UC-16", created.id());
        assertEquals(List.of(), adapter.findAll("UC-16"));
    }

    @Test
    void rejectsModulesOutsideCustomerUseCase() {
        CustomerModuleDAOAdapter adapter =
                new CustomerModuleDAOAdapter(new InMemoryFeatureModuleDAO());

        assertThrows(IllegalArgumentException.class, () -> adapter.findAll("UC-17"));
    }

    private static final class InMemoryFeatureModuleDAO implements FeatureModuleDAO {
        private final Map<UUID, ModuleRow> customers = new LinkedHashMap<>();

        @Override
        public List<ModuleRow> findAll(String moduleId) {
            requireCustomerModule(moduleId);
            return List.copyOf(customers.values());
        }

        @Override
        public void replaceAll(String moduleId, List<List<String>> values) {
            throw new UnsupportedOperationException();
        }

        @Override
        public ModuleRow create(String moduleId, List<String> values) {
            requireCustomerModule(moduleId);
            requireCustomerValues(values);
            ModuleRow customer = new ModuleRow(UUID.randomUUID(), values);
            customers.put(customer.id(), customer);
            return customer;
        }

        @Override
        public ModuleRow update(String moduleId, UUID rowId, List<String> values) {
            requireCustomerModule(moduleId);
            requireCustomerValues(values);
            ModuleRow customer = new ModuleRow(rowId, values);
            customers.put(rowId, customer);
            return customer;
        }

        @Override
        public void delete(String moduleId, UUID rowId) {
            requireCustomerModule(moduleId);
            customers.remove(rowId);
        }

        private void requireCustomerModule(String moduleId) {
            if (!"UC-16".equals(moduleId)) {
                throw new IllegalArgumentException("Unexpected module: " + moduleId);
            }
        }

        private void requireCustomerValues(List<String> values) {
            if (values.size() != 9) {
                throw new IllegalArgumentException("Expected 9 customer values.");
            }
        }
    }
}
